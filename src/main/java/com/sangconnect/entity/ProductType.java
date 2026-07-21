package com.sangconnect.entity;

public enum ProductType {
    CGR("Concentré de globules rouges", 42),
    PLAQUETTES("Concentré plaquettaire", 5),
    PLASMA("Plasma frais congelé", 365);

    private final String label;
    private final int shelfLifeDays;

    ProductType(String label, int shelfLifeDays) {
        this.label = label;
        this.shelfLifeDays = shelfLifeDays;
    }

    public String getLabel() { return label; }
    public int getShelfLifeDays() { return shelfLifeDays; }
}
