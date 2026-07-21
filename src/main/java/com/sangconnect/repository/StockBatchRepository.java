package com.sangconnect.repository;

import com.sangconnect.entity.BloodBank;
import com.sangconnect.entity.StockBatch;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StockBatchRepository extends JpaRepository<StockBatch, Long> {
    List<StockBatch> findByBankOrderByExpiresAtAsc(BloodBank bank);
    List<StockBatch> findAllByOrderByExpiresAtAsc();
}
