package com.sangconnect.service;

import com.sangconnect.entity.*;
import com.sangconnect.repository.ContactRepository;
import com.sangconnect.repository.DonorRepository;
import com.sangconnect.repository.NotificationLogRepository;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Diffuse les alertes SOS et les notifications de résultats sur 2 canaux :
 * - Contacts institutionnels (table `contact`, ex: cellule de crise) : toujours notifiés.
 * - Donneurs ciblés (table `donor`) : compatibilité de groupe + consentement opt-in + zone si
 *   alerte ciblée.
 *
 * Email : envoi RÉEL en HTML via SMTP (Spring Mail), en tâche @Async.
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
        String verbe = alert.getStatus() == AlertStatus.SATISFAITE ? "a été satisfaite" : "a été annulée";
        return "✅ L'appel au don " + alert.getBloodGroup().getLabel() + " chez " + alert.getBank().getName() +
                " " + verbe + ". Inutile de vous déplacer pour cette alerte précise - merci pour votre disponibilité !";
    }

    /** Diffusion au lancement d'une alerte : contacts institutionnels + donneurs ciblés consentants. */
    public void broadcastLaunch(Alert alert, String message) {
        for (Contact c : contactRepository.findByActiveTrue()) {
            if (c.getEmail() != null && !c.getEmail().isBlank()) {
                sendSosEmailAsync(alert, c.getName(), c.getEmail(), message, false);
            }
            if (c.getPhone() != null && !c.getPhone().isBlank()) {
                simulateSms(alert, c.getName(), c.getPhone(), message);
            }
        }
        for (Donor d : targetedDonors(alert)) {
            sendSosEmailAsync(alert, d.getName(), d.getEmail(), message, false);
        }
    }

    /** Diffusion à la clôture : uniquement les donneurs qui avaient été ciblés. */
    public void broadcastClosure(Alert alert) {
        String message = closureTemplate(alert);
        for (Donor d : targetedDonors(alert)) {
            sendSosEmailAsync(alert, d.getName(), d.getEmail(), message, true);
        }
    }

    private List<Donor> targetedDonors(Alert alert) {
        return donorRepository.findByAlertOptInTrueAndEmailIsNotNull().stream()
                .filter(d -> d.getBloodGroup() != null)
                .filter(d -> compatibilityService.canDonorGiveTo(d.getBloodGroup(), alert.getBloodGroup()))
                .filter(d -> alert.getScope() != AlertScope.CIBLEE || alert.getTargetZone() == null
                        || alert.getTargetZone().isBlank()
                        || (d.getZone() != null && d.getZone().equalsIgnoreCase(alert.getTargetZone().trim())))
                .toList();
    }

    @Async
    public void sendSosEmailAsync(Alert alert, String recipientName, String recipientEmail, String plainMessage, boolean closure) {
        String subject = closure
                ? "[SangConnect] Mise à jour alerte " + alert.getBloodGroup().getLabel()
                : "[SangConnect] Alerte don du sang - " + alert.getBloodGroup().getLabel();
        String html = closure
                ? EmailTemplates.alertClosureEmail(recipientName, plainMessage, alert.getBank())
                : EmailTemplates.sosAlertEmail(recipientName, alert.getBloodGroup().getLabel(), alert.getUrgency(), plainMessage, alert.getBank());
        sendHtml(alert, recipientName, recipientEmail, subject, html, plainMessage);
    }

    /** Notifie le donneur que ses résultats (validés ou rejetés) sont consultables dans son profil. */
    @Async
    public void notifyResultsAvailable(Donation donation) {
        Donor d = donation.getDonor();
        if (d.getEmail() == null || d.getEmail().isBlank()) return;
        String dateFr = donation.getDonationDate().format(DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.FRENCH));
        String html = EmailTemplates.resultsAvailableEmail(
                d.getFirstName() != null ? d.getFirstName() : d.getName(), dateFr,
                donation.getValidationStatus().getLabel(), donation.getBank());
        sendHtml(null, d.getName(), d.getEmail(), "[SangConnect] Vos résultats sont disponibles", html,
                "Résultats du don du " + dateFr + " disponibles dans votre profil.");
    }

    /** Rappel envoyé quand le délai depuis le dernier don est de nouveau atteint (voir tâche planifiée). */
    @Async
    public void notifyEligibilityReached(Donor d) {
        if (d.getEmail() == null || d.getEmail().isBlank()) return;
        String html = EmailTemplates.eligibilityReminderEmail(d.getFirstName() != null ? d.getFirstName() : d.getName());
        sendHtml(null, d.getName(), d.getEmail(), "[SangConnect] Vous pouvez donner à nouveau", html,
                "Le délai depuis votre dernier don est respecté.");
    }

    private void sendHtml(Alert alert, String recipientName, String recipientEmail, String subject, String html, String plainFallback) {
        try {
            MimeMessage mime = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mime, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(recipientEmail);
            helper.setSubject(subject);
            helper.setText(plainFallback, html);
            mailSender.send(mime);
            logRepository.save(new NotificationLog(alert, recipientName, recipientEmail,
                    NotificationLog.Channel.EMAIL, NotificationLog.Status.SENT, plainFallback));
        } catch (MailException | MessagingException e) {
            logRepository.save(new NotificationLog(alert, recipientName, recipientEmail,
                    NotificationLog.Channel.EMAIL, NotificationLog.Status.FAILED, plainFallback + "\n[erreur: " + e.getMessage() + "]"));
        }
    }

    private void simulateSms(Alert alert, String recipientName, String phone, String message) {
        logRepository.save(new NotificationLog(alert, recipientName, phone,
                NotificationLog.Channel.SMS, NotificationLog.Status.SIMULATED, message));
    }
}
