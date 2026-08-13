package com.sangconnect.service;

import com.sangconnect.entity.*;
import com.sangconnect.repository.AlertRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AlertService {

    private final AlertRepository repository;
    private final CompatibilityService compatibilityService;
    private final NotificationService notificationService;
    private final BloodBankService bloodBankService;

    public AlertService(AlertRepository repository, CompatibilityService compatibilityService,
                         NotificationService notificationService, BloodBankService bloodBankService) {
        this.repository = repository;
        this.compatibilityService = compatibilityService;
        this.notificationService = notificationService;
        this.bloodBankService = bloodBankService;
    }

    public List<Alert> activeAlerts() {
        return repository.findByStatusOrderByCreatedAtDesc(AlertStatus.ACTIVE);
    }

    public List<Alert> alertsForBank(BloodBank bank) {
        return repository.findByBankOrderByCreatedAtDesc(bank);
    }

    public List<Alert> activeAlertsCompatibleWith(BloodGroup donorGroup) {
        return activeAlerts().stream()
                .filter(a -> compatibilityService.canDonorGiveTo(donorGroup, a.getBloodGroup()))
                .toList();
    }

    /** @return l'alerte créée, ou null si une alerte identique est déjà active. */
    @Transactional
    public Alert launchSos(BloodBank bank, BloodGroup group, AlertScope scope, String targetZone, String customMessage) {
        if (repository.existsByBankAndBloodGroupAndStatus(bank, group, AlertStatus.ACTIVE)) {
            return null;
        }
        int notified = compatibilityService.estimateNotifiedCount(group);
        String urgency = StockLevel.of(bloodBankService.quantityOf(bank, group, ProductType.CGR)) == StockLevel.CRITIQUE ? "Critique" : "Faible";
        Alert alert = new Alert(bank, group, urgency, notified, scope, targetZone);
        alert = repository.save(alert);
        String message = (customMessage == null || customMessage.isBlank())
                ? notificationService.defaultTemplate(alert) : customMessage;
        notificationService.broadcastLaunch(alert, message);
        return alert;
    }

    @Transactional
    public void respond(Long alertId) {
        Alert alert = repository.findById(alertId).orElseThrow();
        alert.addResponder();
        repository.save(alert);
    }

    /** Clôture une alerte (SATISFAITE ou ANNULEE) : elle disparaît des vues actives, et les
     * donneurs qui avaient été ciblés reçoivent une notification pour ne pas se déplacer inutilement. */
    @Transactional
    public void closeAlert(Long alertId, AlertStatus newStatus) {
        if (newStatus == AlertStatus.ACTIVE) {
            throw new IllegalArgumentException("closeAlert ne peut pas remettre une alerte à ACTIVE");
        }
        Alert alert = repository.findById(alertId).orElseThrow();
        alert.setStatus(newStatus);
        repository.save(alert);
        notificationService.broadcastClosure(alert);
    }
}
