package com.sangconnect.service;

import com.sangconnect.entity.Alert;
import com.sangconnect.entity.BloodBank;
import com.sangconnect.entity.BloodGroup;
import com.sangconnect.entity.ProductType;
import com.sangconnect.entity.StockLevel;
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
        return repository.findByActiveTrueOrderByCreatedAtDesc();
    }

    public List<Alert> activeAlertsCompatibleWith(BloodGroup donorGroup) {
        return activeAlerts().stream()
                .filter(a -> compatibilityService.canDonorGiveTo(donorGroup, a.getBloodGroup()))
                .toList();
    }

    /** @return l'alerte créée, ou null si une alerte identique est déjà active (règle de l'original). */
    @Transactional
    public Alert launchSos(BloodBank bank, BloodGroup group, String customMessage) {
        if (repository.existsByBankAndBloodGroupAndActiveTrue(bank, group)) {
            return null;
        }
        int notified = compatibilityService.estimateNotifiedCount(group);
        String urgency = StockLevel.of(bloodBankService.quantityOf(bank, group, ProductType.CGR)) == StockLevel.CRITIQUE ? "Critique" : "Faible";
        Alert alert = new Alert(bank, group, urgency, notified);
        alert = repository.save(alert);
        String message = (customMessage == null || customMessage.isBlank())
                ? notificationService.defaultTemplate(alert) : customMessage;
        notificationService.broadcast(alert, message);
        return alert;
    }

    @Transactional
    public void respond(Long alertId) {
        Alert alert = repository.findById(alertId).orElseThrow();
        alert.addResponder();
        repository.save(alert);
    }
}
