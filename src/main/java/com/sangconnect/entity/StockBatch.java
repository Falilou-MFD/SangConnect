package com.sangconnect.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "stock_batch")
public class StockBatch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "bank_id")
    private BloodBank bank;

    @Enumerated(EnumType.STRING)
    @Column(name = "blood_group", nullable = false)
    private BloodGroup bloodGroup;

    @Enumerated(EnumType.STRING)
    @Column(name = "product_type", nullable = false)
    private ProductType productType;

    private int quantity;
    private LocalDate collectedAt;
    private LocalDate expiresAt;

    public StockBatch() {}

    public StockBatch(BloodBank bank, BloodGroup bloodGroup, ProductType productType, int quantity, LocalDate collectedAt) {
        this.bank = bank;
        this.bloodGroup = bloodGroup;
        this.productType = productType;
        this.quantity = quantity;
        this.collectedAt = collectedAt;
        this.expiresAt = collectedAt.plusDays(productType.getShelfLifeDays());
    }

    public boolean isActive() { return !expiresAt.isBefore(LocalDate.now()) && quantity > 0; }

    public long daysUntilExpiry() { return LocalDate.now().until(expiresAt).getDays(); }

    public Long getId() { return id; }
    public BloodBank getBank() { return bank; }
    public void setBank(BloodBank bank) { this.bank = bank; }
    public BloodGroup getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(BloodGroup bloodGroup) { this.bloodGroup = bloodGroup; }
    public ProductType getProductType() { return productType; }
    public void setProductType(ProductType productType) { this.productType = productType; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public LocalDate getCollectedAt() { return collectedAt; }
    public void setCollectedAt(LocalDate collectedAt) { this.collectedAt = collectedAt; }
    public LocalDate getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDate expiresAt) { this.expiresAt = expiresAt; }
}
