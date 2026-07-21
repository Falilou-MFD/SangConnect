package com.sangconnect.service;

import com.sangconnect.entity.*;
import com.sangconnect.repository.BloodBankRepository;
import com.sangconnect.repository.StockBatchRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

@Service
public class BloodBankService {

    private final BloodBankRepository bankRepository;
    private final StockBatchRepository batchRepository;

    public BloodBankService(BloodBankRepository bankRepository, StockBatchRepository batchRepository) {
        this.bankRepository = bankRepository;
        this.batchRepository = batchRepository;
    }

    public List<BloodBank> findAllSortedByDistance() {
        return bankRepository.findAll().stream()
                .sorted(Comparator.comparing(BloodBank::getDistanceKm))
                .toList();
    }

    public BloodBank findById(Long id) {
        return bankRepository.findById(id).orElseThrow();
    }

    private List<StockBatch> activeBatches(BloodBank bank) {
        return batchRepository.findByBankOrderByExpiresAtAsc(bank).stream()
                .filter(StockBatch::isActive)
                .toList();
    }

    public int quantityOf(BloodBank bank, BloodGroup group, ProductType type) {
        return activeBatches(bank).stream()
                .filter(b -> b.getBloodGroup() == group && b.getProductType() == type)
                .mapToInt(StockBatch::getQuantity).sum();
    }

    public int totalOf(BloodBank bank, ProductType type) {
        return activeBatches(bank).stream()
                .filter(b -> b.getProductType() == type)
                .mapToInt(StockBatch::getQuantity).sum();
    }

    public int totalPoches(BloodBank bank) {
        return activeBatches(bank).stream().mapToInt(StockBatch::getQuantity).sum();
    }

    /** Niveau le plus critique, calculé sur les CGR (produit de référence pour l'urgence transfusionnelle). */
    public StockLevel worstLevel(BloodBank bank) {
        return java.util.Arrays.stream(BloodGroup.values())
                .map(g -> StockLevel.of(quantityOf(bank, g, ProductType.CGR)))
                .min(Comparator.comparing(Enum::ordinal))
                .orElse(StockLevel.SUFFISANT);
    }

    /** Lots qui expirent dans les `withinDays` prochains jours, toutes banques confondues. */
    public List<StockBatch> expiringSoon(int withinDays) {
        LocalDate limit = LocalDate.now().plusDays(withinDays);
        return batchRepository.findAllByOrderByExpiresAtAsc().stream()
                .filter(StockBatch::isActive)
                .filter(b -> !b.getExpiresAt().isAfter(limit))
                .toList();
    }

    @Transactional
    public void receiveBatch(Long bankId, BloodGroup group, ProductType type, int quantity, LocalDate collectedAt) {
        BloodBank bank = findById(bankId);
        batchRepository.save(new StockBatch(bank, group, type, quantity, collectedAt));
    }

    /** Consomme `quantity` poches en FEFO (celles qui expirent le plus tôt en premier). */
    @Transactional
    public void consume(Long bankId, BloodGroup group, ProductType type, int quantity) {
        BloodBank bank = findById(bankId);
        int remaining = quantity;
        List<StockBatch> batches = batchRepository.findByBankOrderByExpiresAtAsc(bank).stream()
                .filter(StockBatch::isActive)
                .filter(b -> b.getBloodGroup() == group && b.getProductType() == type)
                .toList();
        for (StockBatch b : batches) {
            if (remaining <= 0) break;
            int taken = Math.min(remaining, b.getQuantity());
            b.setQuantity(b.getQuantity() - taken);
            remaining -= taken;
            batchRepository.save(b);
        }
    }

    public List<BloodBank> withGroupAvailable(BloodGroup group, ProductType type) {
        return findAllSortedByDistance().stream()
                .filter(b -> quantityOf(b, group, type) > 0)
                .toList();
    }

    public int nationalTotal(ProductType type) {
        return bankRepository.findAll().stream().mapToInt(b -> totalOf(b, type)).sum();
    }

    public int nationalStockFor(BloodGroup g, ProductType type) {
        return bankRepository.findAll().stream().mapToInt(b -> quantityOf(b, g, type)).sum();
    }

    public long criticalBankCount() {
        return bankRepository.findAll().stream().filter(b -> worstLevel(b) == StockLevel.CRITIQUE).count();
    }
}
