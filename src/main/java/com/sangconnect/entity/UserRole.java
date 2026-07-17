package com.sangconnect.entity;

public enum UserRole {
    PUBLIC("Grand public"),
    DONOR("Donneur"),
    BANK("Banque / CNTS"),
    ADMIN("CNTS national");

    private final String label;
    UserRole(String label) { this.label = label; }
    public String getLabel() { return label; }
}
