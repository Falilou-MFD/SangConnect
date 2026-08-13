package com.sangconnect.entity;

import java.time.LocalDate;

/**
 * Règles métier d'éligibilité au don de sang total (Sénégal). Centralisées ici pour ne jamais
 * être codées en dur dans les vues/services. Si un jour d'autres types de don (plasmaphérèse,
 * aphérèse...) ont des délais différents, c'est ici qu'il faudra étendre la règle.
 */
public final class DonationEligibilityRules {

    private DonationEligibilityRules() {}

    public static final int AGE_MIN = 17;
    public static final int AGE_MAX = 65;

    public static final int DELAY_DAYS_HOMME = 90;
    public static final int DELAY_DAYS_FEMME = 120;

    public static int delayDaysFor(Sexe sexe) {
        return sexe == Sexe.F ? DELAY_DAYS_FEMME : DELAY_DAYS_HOMME;
    }

    /** Calculée à partir de la date réelle du dernier don en base - jamais depuis "aujourd'hui" ou une date d'édition de document. */
    public static LocalDate nextEligibleDate(LocalDate lastDonationDate, Sexe sexe) {
        if (lastDonationDate == null) return LocalDate.now();
        return lastDonationDate.plusDays(delayDaysFor(sexe));
    }

    public static boolean isAgeEligible(Integer age) {
        return age != null && age >= AGE_MIN && age <= AGE_MAX;
    }
}
