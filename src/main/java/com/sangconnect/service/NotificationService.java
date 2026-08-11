// package com.sangconnect.service;

// import com.sangconnect.entity.Alert;
// import com.sangconnect.entity.Contact;
// import com.sangconnect.entity.NotificationLog;
// import com.sangconnect.repository.ContactRepository;
// import com.sangconnect.repository.NotificationLogRepository;
// import org.springframework.beans.factory.annotation.Value;
// import org.springframework.mail.SimpleMailMessage;
// import org.springframework.mail.MailException;
// import org.springframework.mail.javamail.JavaMailSender;
// import org.springframework.stereotype.Service;

// /**
//  * Diffuse une alerte SOS aux contacts enregistrés en base.
//  * - Email : envoi RÉEL via SMTP (Spring Mail). En dev, brancher sur Mailhog (voir docker-compose)
//  *   pour ne rien envoyer à de vraies adresses pendant les tests.
//  * - SMS : PAS de vrai envoi pour l'instant (aucune API SMS gratuite fiable) -> on trace un
//  *   NotificationLog en statut SIMULATED avec le contenu exact qui aurait été envoyé. Le jour où
//  *   une vraie passerelle SMS est branchée (Twilio, Orange API, etc.), il suffit de remplacer le
//  *   bloc "simulation" ci-dessous par un appel HTTP réel, sans toucher au reste du flux.
//  */
// @Service
// public class NotificationService {

//     private final ContactRepository contactRepository;
//     private final NotificationLogRepository logRepository;
//     private final JavaMailSender mailSender;

//     @Value("${sangconnect.notifications.from:alerte@sangconnect.sn}")
//     private String fromAddress;

//     public NotificationService(ContactRepository contactRepository, NotificationLogRepository logRepository, JavaMailSender mailSender) {
//         this.contactRepository = contactRepository;
//         this.logRepository = logRepository;
//         this.mailSender = mailSender;
//     }

//     public String defaultTemplate(Alert alert) {
//         return "🚨 Appel au don urgent - Groupe " + alert.getBloodGroup().getLabel() + "\n" +
//                 "Banque : " + alert.getBank().getName() + " (" + alert.getBank().getZone() + ")\n" +
//                 "Urgence : " + alert.getUrgency() + "\n" +
//                 "Merci de vous présenter dès que possible si vous êtes disponible. Chaque don compte.";
//     }

//     /** Diffuse à tous les contacts actifs. Le message est déjà personnalisé (groupe/lieu) par l'appelant. */
//     public void broadcast(Alert alert, String message) {
//         for (Contact c : contactRepository.findByActiveTrue()) {
//             if (c.getEmail() != null && !c.getEmail().isBlank()) {
//                 sendEmail(alert, c, message);
//             }
//             if (c.getPhone() != null && !c.getPhone().isBlank()) {
//                 simulateSms(alert, c, message);
//             }
//         }
//     }

//     private void sendEmail(Alert alert, Contact c, String message) {
//         try {
//             SimpleMailMessage mail = new SimpleMailMessage();
//             mail.setFrom(fromAddress);
//             mail.setTo(c.getEmail());
//             mail.setSubject("[SangConnect] Alerte don du sang - " + alert.getBloodGroup().getLabel());
//             mail.setText(message);
//             mailSender.send(mail);
//             logRepository.save(new NotificationLog(alert, c.getName(), c.getEmail(),
//                     NotificationLog.Channel.EMAIL, NotificationLog.Status.SENT, message));
//         } catch (MailException e) {
//             logRepository.save(new NotificationLog(alert, c.getName(), c.getEmail(),
//                     NotificationLog.Channel.EMAIL, NotificationLog.Status.FAILED, message + "\n[erreur: " + e.getMessage() + "]"));
//         }
//     }

//     private void simulateSms(Alert alert, Contact c, String message) {
//         logRepository.save(new NotificationLog(alert, c.getName(), c.getPhone(),
//                 NotificationLog.Channel.SMS, NotificationLog.Status.SIMULATED, message));
//     }
// }


package com.sangconnect.service;

import com.sangconnect.entity.Alert;
import com.sangconnect.entity.Contact;
import com.sangconnect.entity.NotificationLog;
import com.sangconnect.repository.ContactRepository;
import com.sangconnect.repository.NotificationLogRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class NotificationService {

    private final ContactRepository contactRepository;
    private final NotificationLogRepository logRepository;
    private final JavaMailSender mailSender;

    @Value("${sangconnect.notifications.from}")
    private String fromAddress;

    public NotificationService(ContactRepository contactRepository, NotificationLogRepository logRepository, JavaMailSender mailSender) {
        this.contactRepository = contactRepository;
        this.logRepository = logRepository;
        this.mailSender = mailSender;
    }

    public String defaultTemplate(Alert alert) {
        return "🚨 Appel au don urgent - Groupe " + alert.getBloodGroup().getLabel() + "\n" +
                "Banque : " + alert.getBank().getName() + " (" + alert.getBank().getZone() + ")\n" +
                "Urgence : " + alert.getUrgency() + "\n" +
                "Merci de vous présenter dès que possible si vous êtes disponible. Chaque don compte.";
    }

    public void broadcast(Alert alert, String message) {
        for (Contact c : contactRepository.findByActiveTrue()) {
            if (c.getEmail() != null && !c.getEmail().isBlank()) {
                sendEmailAsync(alert, c, message);
            }
            if (c.getPhone() != null && !c.getPhone().isBlank()) {
                simulateSms(alert, c, message);
            }
        }
    }

    @Async
    public void sendEmailAsync(Alert alert, Contact c, String message) {
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(fromAddress);
            mail.setTo(c.getEmail());
            mail.setSubject("[SangConnect] Alerte don du sang - " + alert.getBloodGroup().getLabel());
            mail.setText(message);
            
            mailSender.send(mail);
            
            logRepository.save(new NotificationLog(alert, c.getName(), c.getEmail(),
                    NotificationLog.Channel.EMAIL, NotificationLog.Status.SENT, message));
        } catch (MailException e) {
            logRepository.save(new NotificationLog(alert, c.getName(), c.getEmail(),
                    NotificationLog.Channel.EMAIL, NotificationLog.Status.FAILED, message + "\n[erreur: " + e.getMessage() + "]"));
        }
    }

    private void simulateSms(Alert alert, Contact c, String message) {
        logRepository.save(new NotificationLog(alert, c.getName(), c.getPhone(),
                NotificationLog.Channel.SMS, NotificationLog.Status.SIMULATED, message));
    }
}