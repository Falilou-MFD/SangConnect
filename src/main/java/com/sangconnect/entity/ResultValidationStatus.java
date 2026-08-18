package com.sangconnect.entity;

public enum ResultValidationStatus {
    EN_ATTENTE_VALIDATION("En attente de validation"),
    VALIDE("Validé"),
    REJETE("Rejeté");

    private final String label;
    ResultValidationStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
