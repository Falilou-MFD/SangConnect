package com.sangconnect.entity;

public enum AlertStatus {
    ACTIVE("Active"),
    SATISFAITE("Satisfaite"),
    ANNULEE("Annulée");

    private final String label;
    AlertStatus(String label) { this.label = label; }
    public String getLabel() { return label; }
}
