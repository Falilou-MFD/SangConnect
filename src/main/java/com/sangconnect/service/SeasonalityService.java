package com.sangconnect.service;

import com.sangconnect.entity.MonthlyCollectionHistory;
import com.sangconnect.repository.MonthlyCollectionHistoryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Analyse la saisonnalité des collectes à partir de l'historique mensuel pour anticiper les
 * périodes de tension (ex: creux récurrent en mars).
 *
 * SIMPLIFICATION ASSUMÉE : on regarde le mois calendaire (1-12), pas le calendrier lunaire.
 * Un vrai creux "avant Ramadan" se décale de ~11 jours chaque année ; le modéliser correctement
 * demanderait une table de correspondance Ramadan/année. Pour la démo, on détecte simplement le
 * mois du calendrier grégorien historiquement le plus faible.
 */
@Service
public class SeasonalityService {

    public record Prediction(Month weakestMonth, double avgWeakest, double avgOverall, LocalDate nextOccurrence, long daysUntil) {}

    private final MonthlyCollectionHistoryRepository repository;

    public SeasonalityService(MonthlyCollectionHistoryRepository repository) {
        this.repository = repository;
    }

    public Prediction predictNextDip() {
        var history = repository.findAllByOrderByYearAscMonthAsc();
        if (history.isEmpty()) return null;

        Map<Integer, Double> avgByMonth = history.stream()
                .collect(Collectors.groupingBy(MonthlyCollectionHistory::getMonth,
                        Collectors.averagingInt(MonthlyCollectionHistory::getTotalCollected)));

        int weakestMonthNum = avgByMonth.entrySet().stream()
                .min(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey).orElseThrow();

        double avgOverall = history.stream().mapToInt(MonthlyCollectionHistory::getTotalCollected).average().orElse(0);

        LocalDate today = LocalDate.now();
        LocalDate next = LocalDate.of(today.getYear(), weakestMonthNum, 1);
        if (!next.isAfter(today)) next = next.plusYears(1);

        return new Prediction(Month.of(weakestMonthNum), avgByMonth.get(weakestMonthNum), avgOverall,
                next, ChronoUnit.DAYS.between(today, next));
    }

    public String monthLabel(Month m) {
        return m.getDisplayName(TextStyle.FULL, Locale.FRENCH);
    }
}
