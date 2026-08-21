package com.sangconnect.service;

import com.sangconnect.entity.*;
import com.sangconnect.repository.ContactRepository;
import com.sangconnect.repository.DonorRepository;
import com.sangconnect.repository.NotificationLogRepository;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
public class NotificationService {

    private final ContactRepository contactRepository;
    private final DonorRepository donorRepository;
    private final CompatibilityService compatibilityService;
    private final EmailAsyncSender emailAsyncSender;
    private final SmsAsyncSender smsAsyncSender;
    private final NotificationLogRepository logRepository;

    public NotificationService(ContactRepository contactRepository, DonorRepository donorRepository,
                               CompatibilityService compatibilityService, EmailAsyncSender emailAsyncSender,
                               SmsAsyncSender smsAsyncSender, NotificationLogRepository logRepository) {
        this.contactRepository = contactRepository;
        this.donorRepository = donorRepository;
        this.compatibilityService = compatibilityService;
        this.emailAsyncSender = emailAsyncSender;
        this.smsAsyncSender = smsAsyncSender;
        this.logRepository = logRepository;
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

    // --- Templates spécifiques SMS (sans accents, sans emojis, ultra courts) ---

    public String smsLaunchTemplate(Alert alert) {
        return "Appel don urgent - Groupe " + alert.getBloodGroup().getLabel() + "\n" +
               "Lieu: " + alert.getBank().getName() + " (" + alert.getBank().getZone() + ")\n" +
               "Merci de vous presenter des que possible. Chaque don compte.";
    }

    public String smsClosureTemplate(Alert alert) {
        String etat = alert.getStatus() == AlertStatus.SATISFAITE ? "satisfaite" : "annulee";
        return "L'appel au don " + alert.getBloodGroup().getLabel() + " (" + alert.getBank().getName() + ") est " + etat +
               ". Inutile de vous deplacer. Merci!";
    }

    public void broadcastLaunch(Alert alert, String message) {
        String smsMessage = smsLaunchTemplate(alert); // On génère la version courte

        for (Contact c : contactRepository.findByActiveTrue()) {
            if (c.getEmail() != null && !c.getEmail().isBlank()) {
                dispatchSosEmail(alert, c.getName(), c.getEmail(), message, false);
            }
            if (c.getPhone() != null && !c.getPhone().isBlank()) {
                smsAsyncSender.sendSmsAsync(alert, c.getName(), c.getPhone(), smsMessage);
            }
        }
        for (Donor d : targetedDonors(alert)) {
            dispatchSosEmail(alert, d.getName(), d.getEmail(), message, false);
            
            // Si tu souhaites envoyer des SMS aux donneurs également, décommente ceci :
            // if (d.getPhone() != null && !d.getPhone().isBlank()) {
            //     smsAsyncSender.sendSmsAsync(alert, d.getName(), d.getPhone(), smsMessage);
            // }
        }
    }

    public void broadcastClosure(Alert alert) {
        String message = closureTemplate(alert);
        String smsMessage = smsClosureTemplate(alert);

        for (Donor d : targetedDonors(alert)) {
            dispatchSosEmail(alert, d.getName(), d.getEmail(), message, true);
            
            // Si les SMS de clôture doivent aussi partir vers les donneurs :
            // if (d.getPhone() != null && !d.getPhone().isBlank()) {
            //     smsAsyncSender.sendSmsAsync(alert, d.getName(), d.getPhone(), smsMessage);
            // }
        }
    }

    private void dispatchSosEmail(Alert alert, String recipientName, String recipientEmail, String plainMessage, boolean closure) {
        String subject = closure
                ? "[SangConnect] Mise à jour alerte " + alert.getBloodGroup().getLabel()
                : "[SangConnect] Alerte don du sang - " + alert.getBloodGroup().getLabel();
        String html = closure
                ? EmailTemplates.alertClosureEmail(recipientName, plainMessage, alert.getBank())
                : EmailTemplates.sosAlertEmail(recipientName, alert.getBloodGroup().getLabel(), alert.getUrgency(), plainMessage, alert.getBank());
        emailAsyncSender.sendHtmlAsync(alert, recipientName, recipientEmail, subject, html, plainMessage);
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

    public void notifyResultsAvailable(Donation donation) {
        Donor d = donation.getDonor();
        if (d.getEmail() == null || d.getEmail().isBlank()) return;
        String dateFr = donation.getDonationDate().format(DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale.FRENCH));
        String html = EmailTemplates.resultsAvailableEmail(
                d.getFirstName() != null ? d.getFirstName() : d.getName(), dateFr,
                donation.getValidationStatus().getLabel(), donation.getBank());
        emailAsyncSender.sendHtmlAsync(null, d.getName(), d.getEmail(), "[SangConnect] Vos résultats sont disponibles", html,
                "Résultats du don du " + dateFr + " disponibles dans votre profil.");
    }

    public void notifyEligibilityReached(Donor d) {
        if (d.getEmail() == null || d.getEmail().isBlank()) return;
        String html = EmailTemplates.eligibilityReminderEmail(d.getFirstName() != null ? d.getFirstName() : d.getName());
        emailAsyncSender.sendHtmlAsync(null, d.getName(), d.getEmail(), "[SangConnect] Vous pouvez donner à nouveau", html,
                "Le délai depuis votre dernier don est respecté.");
    }
}