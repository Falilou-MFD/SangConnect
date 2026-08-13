package com.sangconnect.entity;

public enum AlertScope {
    CIBLEE("Ciblée (groupe/zone)"),
    GLOBALE("Globale (tous les donneurs consentants)");

    private final String label;
    AlertScope(String label) { this.label = label; }
    public String getLabel() { return label; }
}
