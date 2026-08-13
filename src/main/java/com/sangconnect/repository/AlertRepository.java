package com.sangconnect.repository;

import com.sangconnect.entity.Alert;
import com.sangconnect.entity.AlertStatus;
import com.sangconnect.entity.BloodBank;
import com.sangconnect.entity.BloodGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertRepository extends JpaRepository<Alert, Long> {
    List<Alert> findByStatusOrderByCreatedAtDesc(AlertStatus status);
    List<Alert> findByBankOrderByCreatedAtDesc(BloodBank bank);
    boolean existsByBankAndBloodGroupAndStatus(BloodBank bank, BloodGroup bloodGroup, AlertStatus status);
}
