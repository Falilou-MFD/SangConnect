package com.sangconnect.service;

import com.sangconnect.entity.Alert;
import com.sangconnect.entity.NotificationLog;
import com.sangconnect.repository.NotificationLogRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Map;

@Service
public class SmsAsyncSender {

    private static final Logger log = LoggerFactory.getLogger(SmsAsyncSender.class);

    private final NotificationLogRepository logRepository;
    private final RestClient restClient;

    @Value("${sangconnect.sms.sender-name:SangConnect}")
    private String senderName;

    public SmsAsyncSender(NotificationLogRepository logRepository,
                          @Value("${sangconnect.sms.api-key:}") String apiKey) {
        this.logRepository = logRepository;
        this.restClient = RestClient.builder()
                .baseUrl("https://api.brevo.com/v3/transactionalSMS/send")
                .defaultHeader("api-key", apiKey)
                .defaultHeader("Content-Type", MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Async
    public void sendSmsAsync(Alert alert, String recipientName, String rawPhoneNumber, String message) {
        String formattedPhone = formatToE164(rawPhoneNumber);
        
        if (formattedPhone == null) {
            log.warn("Numéro de téléphone invalide ou vide pour {}, annulation de l'envoi SMS.", recipientName);
            return;
        }

        log.info("Tentative d'envoi de SMS au {}", formattedPhone);
        
        try {
            Map<String, Object> payload = Map.of(
                    "sender", senderName,
                    "recipient", formattedPhone,
                    "content", message,
                    "type", "transactional"
            );

            restClient.post()
                    .body(payload)
                    .retrieve()
                    .toBodilessEntity();

            log.info("SMS envoyé avec succès au {}", formattedPhone);

            logRepository.save(new NotificationLog(alert, recipientName, formattedPhone,
                    NotificationLog.Channel.SMS, NotificationLog.Status.SENT, message));

        } catch (Exception e) {
            log.error("Erreur lors de l'envoi de SMS au {}: {}", formattedPhone, e.getMessage(), e);
            try {
                logRepository.save(new NotificationLog(alert, recipientName, formattedPhone,
                        NotificationLog.Channel.SMS, NotificationLog.Status.FAILED,
                        message + "\n[erreur: " + e.getMessage() + "]"));
            } catch (Exception dbEx) {
                log.error("Échec d'enregistrement du log SMS en base: {}", dbEx.getMessage(), dbEx);
            }
        }
    }

    /**
     * Nettoie le numéro de la base de données pour garantir un format E.164 valide pour le Sénégal.
     */
    private String formatToE164(String phone) {
        if (phone == null || phone.isBlank()) return null;
        
        // Supprime tous les espaces, tirets ou points
        String clean = phone.replaceAll("[\\s\\-.]+", "");
        
        if (clean.startsWith("+221")) {
            return clean;
        } else if (clean.startsWith("00221")) {
            return "+" + clean.substring(2);
        } else if (clean.length() == 9) { // Format local Sénégal classique type 770000000
            return "+221" + clean;
        }
        
        // Retour de sécurité si le format est exotique, on laisse l'API Brevo juger
        return clean.startsWith("+") ? clean : "+" + clean;
    }
}