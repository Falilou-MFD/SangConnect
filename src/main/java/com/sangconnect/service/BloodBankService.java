package com.sangconnect.service;

import com.sangconnect.entity.BloodBank;
import com.sangconnect.entity.BloodGroup;
import com.sangconnect.entity.StockLevel;
import com.sangconnect.repository.BloodBankRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
public class BloodBankService {

    private final BloodBankRepository repository;

    public BloodBankService(BloodBankRepository repository) {
        this.repository = repository;
    }

    public List<BloodBank> findAllSortedByDistance() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(BloodBank::getDistanceKm))
                .toList();
    }

    public BloodBank findById(Long id) {
        return repository.findById(id).orElseThrow();
    }

    /** Niveau le plus critique parmi tous les groupes de la banque. */
    public StockLevel worstLevel(BloodBank bank) {
        return bank.getStock().values().stream()
                .map(StockLevel::of)
                .min(Comparator.comparing(Enum::ordinal)) // CRITIQUE(0) < FAIBLE(1) < SUFFISANT(2)
                .orElse(StockLevel.SUFFISANT);
    }

    /** Ajuste le stock d'un groupe (+1/-1 depuis l'UI), jamais en dessous de 0. Persistance immédiate. */
    @Transactional
    public BloodBank adjustStock(Long bankId, BloodGroup group, int delta) {
        BloodBank bank = findById(bankId);
        int current = bank.quantityOf(group);
        bank.getStock().put(group, Math.max(0, current + delta));
        return repository.save(bank);
    }

    public List<BloodBank> withGroupAvailable(BloodGroup group) {
        return findAllSortedByDistance().stream()
                .filter(b -> b.quantityOf(group) > 0)
                .toList();
    }

    public List<BloodBank> withGroupUnavailable(BloodGroup group) {
        return findAllSortedByDistance().stream()
                .filter(b -> b.quantityOf(group) == 0)
                .toList();
    }

    public int nationalTotal() {
        return repository.findAll().stream().mapToInt(BloodBank::totalPoches).sum();
    }

    public int nationalStockFor(BloodGroup g) {
        return repository.findAll().stream().mapToInt(b -> b.quantityOf(g)).sum();
    }

    public long criticalBankCount() {
        return repository.findAll().stream().filter(b -> worstLevel(b) == StockLevel.CRITIQUE).count();
    }
}
