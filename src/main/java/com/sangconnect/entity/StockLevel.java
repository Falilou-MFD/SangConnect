package com.sangconnect.entity;

public enum StockLevel {
    CRITIQUE, FAIBLE, SUFFISANT;

    /** Reprend le seuil de l'original : <=3 critique, <=10 faible, sinon suffisant. */
    public static StockLevel of(int quantity) {
        if (quantity <= 3) return CRITIQUE;
        if (quantity <= 10) return FAIBLE;
        return SUFFISANT;
    }
}
