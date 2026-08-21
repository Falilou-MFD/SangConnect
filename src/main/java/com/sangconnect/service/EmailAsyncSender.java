package com.sangconnect.service;

import com.sangconnect.entity.Alert;
import com.sangconnect.repository.NotificationLogRepository;
import com.sangconnect.entity.NotificationLog;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class EmailAsyncSender {

    private static final Logger log = LoggerFactory.getLogger(EmailAsyncSender.class);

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
        log.info("Tentative d'envoi d'email à {}", recipientEmail);
        try {
            MimeMessage mime = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mime,true, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(recipientEmail);
            helper.setSubject(subject);
            helper.setText(plainFallback, html);
            mailSender.send(mime);
            log.info("Email envoyé avec succès à {}", recipientEmail);

            logRepository.save(new NotificationLog(alert, recipientName, recipientEmail,
                    NotificationLog.Channel.EMAIL, NotificationLog.Status.SENT, plainFallback));
        } catch (MessagingException | RuntimeException e) {
            log.error("Erreur critique lors de l'envoi d'email à {}: {}", recipientEmail, e.getMessage(), e);
            try {
                logRepository.save(new NotificationLog(alert, recipientName, recipientEmail,
                        NotificationLog.Channel.EMAIL, NotificationLog.Status.FAILED,
                        plainFallback + "\n[erreur: " + e.getMessage() + "]"));
            } catch (Exception dbEx) {
                log.error("Échec d'enregistrement du log de notification en base : {}", dbEx.getMessage(), dbEx);
            }
        }
    }
}