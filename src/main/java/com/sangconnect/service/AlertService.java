package com.sangconnect.service;

import com.sangconnect.entity.Alert;
import com.sangconnect.entity.BloodBank;
import com.sangconnect.entity.BloodGroup;
import com.sangconnect.entity.StockLevel;
import com.sangconnect.repository.AlertRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AlertService {

    private final AlertRepository repository;
    private final CompatibilityService compatibilityService;

    public AlertService(AlertRepository repository, CompatibilityService compatibilityService) {
        this.repository = repository;
        this.compatibilityService = compatibilityService;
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
    public Alert launchSos(BloodBank bank, BloodGroup group) {
        if (repository.existsByBankAndBloodGroupAndActiveTrue(bank, group)) {
            return null;
        }
        int notified = compatibilityService.estimateNotifiedCount(group);
        String urgency = StockLevel.of(bank.quantityOf(group)) == StockLevel.CRITIQUE ? "Critique" : "Faible";
        Alert alert = new Alert(bank, group, urgency, notified);
        return repository.save(alert);
    }

    @Transactional
    public void respond(Long alertId) {
        Alert alert = repository.findById(alertId).orElseThrow();
        alert.addResponder();
        repository.save(alert);
    }
}
