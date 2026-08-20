package com.sangconnect.service;

import com.sangconnect.entity.Alert;
import com.sangconnect.repository.NotificationLogRepository;
import com.sangconnect.entity.NotificationLog;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * Isolé de NotificationService à dessein : @Async ne fonctionne QUE si la méthode est appelée
 * depuis un AUTRE bean (le proxy Spring intercepte l'appel). Un appel interne du type
 * this.sendXxx(...) au sein de NotificationService ignore @Async silencieusement et exécute
 * l'envoi SMTP en synchrone, en pleine transaction - ce qui a cassé la création des alertes.
 */
@Service
public class EmailAsyncSender {

    private final JavaMailSender mailSender;
    private final NotificationLogRepository logRepository;

    @Value("${sangconnect.notifications.from}")
    private String fromAddress;

    public EmailAsyncSender(JavaMailSender mailSender, NotificationLogRepository logRepository) {
        this.mailSender = mailSender;
        this.logRepository = logRepository;
    }

    @Async
    public void sendHtmlAsync(Alert alert, String recipientName, String recipientEmail,
                               String subject, String html, String plainFallback) {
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
        } catch (MailException | MessagingException | RuntimeException e) {
            // RuntimeException incluse volontairement : un timeout réseau ou une erreur JavaMail
            // mal typée ne doit JAMAIS remonter jusqu'à la transaction appelante.
            logRepository.save(new NotificationLog(alert, recipientName, recipientEmail,
                    NotificationLog.Channel.EMAIL, NotificationLog.Status.FAILED,
                    plainFallback + "\n[erreur: " + e.getMessage() + "]"));
        }
    }
}
