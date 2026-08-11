package com.sangconnect.entity;

public enum Sexe {
    M("Homme"), F("Femme");

    private final String label;
    Sexe(String label) { this.label = label; }
    public String getLabel() { return label; }
}
