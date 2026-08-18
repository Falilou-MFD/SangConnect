package com.sangconnect.service;

import com.sangconnect.entity.Donor;
import com.sangconnect.repository.DonorRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * Rappel quotidien "vous pouvez donner à nouveau" - répond au besoin "période de don atteinte"
 * du cahier des charges, mais en EMAIL planifié côté serveur, pas en notification push
 * navigateur. Voir le README pour la différence et pourquoi les vraies notifications push PWA
 * ne sont pas encore implémentées (nécessitent un Service Worker + clés VAPID + stockage des
 * abonnements push, un chantier à part entière).
 */
@Component
public class EligibilityReminderScheduler {

    private final DonorRepository donorRepository;
    private final NotificationService notificationService;

    public EligibilityReminderScheduler(DonorRepository donorRepository, NotificationService notificationService) {
        this.donorRepository = donorRepository;
        this.notificationService = notificationService;
    }

    /** Tous les jours à 8h. */
    @Scheduled(cron = "0 0 8 * * *")
    public void sendReminders() {
        LocalDate today = LocalDate.now();
        for (Donor d : donorRepository.findAll()) {
            if (d.isDeleted() || d.getLastDonation() == null || d.getEmail() == null) continue;
            if (d.nextEligibleDate().isEqual(today)) {
                notificationService.notifyEligibilityReached(d);
            }
        }
    }
}
