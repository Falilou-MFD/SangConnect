package com.sangconnect.entity;

public enum ProductType {
    CGR("Concentré de globules rouges", 42, "Conservé entre 2°C et 6°C (chaîne du froid continue)"),
    PLAQUETTES("Concentré plaquettaire", 5, "Conservé entre 20°C et 24°C, sous agitation continue"),
    PLASMA("Plasma frais congelé", 365, "Congelé à -25°C ou moins");

    private final String label;
    private final int shelfLifeDays;
    private final String storageCondition;

    ProductType(String label, int shelfLifeDays, String storageCondition) {
        this.label = label;
        this.shelfLifeDays = shelfLifeDays;
        this.storageCondition = storageCondition;
    }

    public String getLabel() { return label; }
    public int getShelfLifeDays() { return shelfLifeDays; }
    public String getStorageCondition() { return storageCondition; }
}
