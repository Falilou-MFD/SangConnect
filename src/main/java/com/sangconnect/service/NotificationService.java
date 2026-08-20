package com.sangconnect.service;

import com.sangconnect.entity.*;
import com.sangconnect.repository.ContactRepository;
import com.sangconnect.repository.DonorRepository;
import com.sangconnect.repository.NotificationLogRepository;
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
 * L'envoi réel (SMTP) est délégué à EmailAsyncSender, un bean SÉPARÉ - @Async ne fonctionne que
 * sur un appel inter-bean (via le proxy Spring), jamais en auto-invocation. C'est justement ce
 * qui cassait la création des alertes avant : les envois s'exécutaient en synchrone, en pleine
 * transaction @Transactional de AlertService.launchSos().
 */
@Service
public class NotificationService {

    private final ContactRepository contactRepository;
    private final DonorRepository donorRepository;
    private final CompatibilityService compatibilityService;
    private final EmailAsyncSender emailAsyncSender;
    private final NotificationLogRepository logRepository;

    public NotificationService(ContactRepository contactRepository, DonorRepository donorRepository,
                                CompatibilityService compatibilityService, EmailAsyncSender emailAsyncSender,
                                NotificationLogRepository logRepository) {
        this.contactRepository = contactRepository;
        this.donorRepository = donorRepository;
        this.compatibilityService = compatibilityService;
        this.emailAsyncSender = emailAsyncSender;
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

    /** Diffusion au lancement d'une alerte : contacts institutionnels + donneurs ciblés consentants. */
    public void broadcastLaunch(Alert alert, String message) {
        for (Contact c : contactRepository.findByActiveTrue()) {
            if (c.getEmail() != null && !c.getEmail().isBlank()) {
                dispatchSosEmail(alert, c.getName(), c.getEmail(), message, false);
            }
            if (c.getPhone() != null && !c.getPhone().isBlank()) {
                logRepository.save(new NotificationLog(alert, c.getName(), c.getPhone(),
                        NotificationLog.Channel.SMS, NotificationLog.Status.SIMULATED, message));
            }
            // SMS simulé : pas d'appel réseau, aucun risque pour la transaction - reste synchrone ici.
        }
        for (Donor d : targetedDonors(alert)) {
            dispatchSosEmail(alert, d.getName(), d.getEmail(), message, false);
        }
    }

    /** Diffusion à la clôture : uniquement les donneurs qui avaient été ciblés. */
    public void broadcastClosure(Alert alert) {
        String message = closureTemplate(alert);
        for (Donor d : targetedDonors(alert)) {
            dispatchSosEmail(alert, d.getName(), d.getEmail(), message, true);
        }
    }

    private void dispatchSosEmail(Alert alert, String recipientName, String recipientEmail, String plainMessage, boolean closure) {
        String subject = closure
                ? "[SangConnect] Mise à jour alerte " + alert.getBloodGroup().getLabel()
                : "[SangConnect] Alerte don du sang - " + alert.getBloodGroup().getLabel();
        String html = closure
                ? EmailTemplates.alertClosureEmail(recipientName, plainMessage, alert.getBank())
                : EmailTemplates.sosAlertEmail(recipientName, alert.getBloodGroup().getLabel(), alert.getUrgency(), plainMessage, alert.getBank());
        // Appel inter-bean -> passe bien par le proxy Spring -> @Async fonctionne réellement ici.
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

    /** Notifie le donneur que ses résultats (validés ou rejetés) sont consultables dans son profil. */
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

    /** Rappel envoyé quand le délai depuis le dernier don est de nouveau atteint (voir tâche planifiée). */
    public void notifyEligibilityReached(Donor d) {
        if (d.getEmail() == null || d.getEmail().isBlank()) return;
        String html = EmailTemplates.eligibilityReminderEmail(d.getFirstName() != null ? d.getFirstName() : d.getName());
        emailAsyncSender.sendHtmlAsync(null, d.getName(), d.getEmail(), "[SangConnect] Vous pouvez donner à nouveau", html,
                "Le délai depuis votre dernier don est respecté.");
    }
}
