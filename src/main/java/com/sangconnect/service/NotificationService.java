package com.sangconnect.service;

import com.sangconnect.entity.Alert;
import com.sangconnect.entity.AlertScope;
import com.sangconnect.entity.Contact;
import com.sangconnect.entity.Donor;
import com.sangconnect.entity.NotificationLog;
import com.sangconnect.repository.ContactRepository;
import com.sangconnect.repository.DonorRepository;
import com.sangconnect.repository.NotificationLogRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Diffuse les alertes SOS sur 2 canaux distincts :
 * - Contacts institutionnels (table `contact`, ex: cellule de crise) : toujours notifiés,
 *   indépendamment du groupe/zone - ce ne sont pas des donneurs.
 * - Donneurs ciblés (table `donor`) : uniquement ceux ayant coché le consentement explicite
 *   (`alertOptIn`), compatibles avec le groupe demandé, et - si l'alerte est CIBLEE avec une
 *   zone - dans cette zone. C'est ce canal qui répond au cahier des charges "alertes segmentées".
 *
 * Email : envoi RÉEL via SMTP (Spring Mail), en tâche @Async.
 * SMS : simulé (aucune API gratuite fiable) -> tracé dans notification_log en statut SIMULATED.
 */
@Service
public class NotificationService {

    private final ContactRepository contactRepository;
    private final DonorRepository donorRepository;
    private final NotificationLogRepository logRepository;
    private final JavaMailSender mailSender;
    private final CompatibilityService compatibilityService;

    @Value("${sangconnect.notifications.from}")
    private String fromAddress;

    public NotificationService(ContactRepository contactRepository, DonorRepository donorRepository,
                                NotificationLogRepository logRepository, JavaMailSender mailSender,
                                CompatibilityService compatibilityService) {
        this.contactRepository = contactRepository;
        this.donorRepository = donorRepository;
        this.logRepository = logRepository;
        this.mailSender = mailSender;
        this.compatibilityService = compatibilityService;
    }

    public String defaultTemplate(Alert alert) {
        return "🚨 Appel au don urgent - Groupe " + alert.getBloodGroup().getLabel() + "\n" +
                "Banque : " + alert.getBank().getName() + " (" + alert.getBank().getZone() + ")\n" +
                "Urgence : " + alert.getUrgency() + "\n" +
                "Merci de vous présenter dès que possible si vous êtes disponible. Chaque don compte.";
    }

    public String closureTemplate(Alert alert) {
        String verbe = alert.getStatus() == com.sangconnect.entity.AlertStatus.SATISFAITE
                ? "a été satisfaite" : "a été annulée";
        return "✅ L'appel au don " + alert.getBloodGroup().getLabel() + " chez " + alert.getBank().getName() +
                " " + verbe + ". Inutile de vous déplacer pour cette alerte précise - merci pour votre disponibilité !";
    }

    /** Diffusion au lancement d'une alerte : contacts institutionnels + donneurs ciblés consentants. */
    public void broadcastLaunch(Alert alert, String message) {
        broadcastToContacts(alert, message);
        broadcastToTargetedDonors(alert, message);
    }

    /** Diffusion à la clôture : uniquement les donneurs qui avaient été ciblés (pas les contacts staff). */
    public void broadcastClosure(Alert alert) {
        broadcastToTargetedDonors(alert, closureTemplate(alert));
    }

    private void broadcastToContacts(Alert alert, String message) {
        for (Contact c : contactRepository.findByActiveTrue()) {
            if (c.getEmail() != null && !c.getEmail().isBlank()) {
                sendEmailAsync(alert, c.getName(), c.getEmail(), message);
            }
            if (c.getPhone() != null && !c.getPhone().isBlank()) {
                simulateSms(alert, c.getName(), c.getPhone(), message);
            }
        }
    }

    private void broadcastToTargetedDonors(Alert alert, String message) {
        List<Donor> candidates = donorRepository.findByAlertOptInTrueAndEmailIsNotNull();
        for (Donor d : candidates) {
            if (d.getBloodGroup() == null) continue; // groupe pas encore renseigné -> pas ciblable
            if (!compatibilityService.canDonorGiveTo(d.getBloodGroup(), alert.getBloodGroup())) continue;
            if (alert.getScope() == AlertScope.CIBLEE && alert.getTargetZone() != null && !alert.getTargetZone().isBlank()) {
                if (d.getZone() == null || !d.getZone().equalsIgnoreCase(alert.getTargetZone().trim())) continue;
            }
            sendEmailAsync(alert, d.getName(), d.getEmail(), message);
        }
    }

    @Async
    public void sendEmailAsync(Alert alert, String recipientName, String recipientEmail, String message) {
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(fromAddress);
            mail.setTo(recipientEmail);
            mail.setSubject("[SangConnect] Alerte don du sang - " + alert.getBloodGroup().getLabel());
            mail.setText(message);
            mailSender.send(mail);
            logRepository.save(new NotificationLog(alert, recipientName, recipientEmail,
                    NotificationLog.Channel.EMAIL, NotificationLog.Status.SENT, message));
        } catch (MailException e) {
            logRepository.save(new NotificationLog(alert, recipientName, recipientEmail,
                    NotificationLog.Channel.EMAIL, NotificationLog.Status.FAILED, message + "\n[erreur: " + e.getMessage() + "]"));
        }
    }

    private void simulateSms(Alert alert, String recipientName, String phone, String message) {
        logRepository.save(new NotificationLog(alert, recipientName, phone,
                NotificationLog.Channel.SMS, NotificationLog.Status.SIMULATED, message));
    }
}
