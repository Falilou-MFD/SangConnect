package com.sangconnect.entity;

import jakarta.persistence.*;
import java.util.EnumMap;
import java.util.Map;

@Entity
@Table(name = "blood_bank")
public class BloodBank {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String type;      // Centre national, Hôpital, CHU, Régional...
    private String zone;
    private String phone;
    private String hours;
    private Double distanceKm;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "blood_stock", joinColumns = @JoinColumn(name = "bank_id"))
    @MapKeyColumn(name = "blood_group")
    @MapKeyEnumerated(EnumType.STRING)
    @Column(name = "quantity")
    private Map<BloodGroup, Integer> stock = new EnumMap<>(BloodGroup.class);

    public BloodBank() {}

    public BloodBank(String name, String type, String zone, String phone, String hours, Double distanceKm) {
        this.name = name; this.type = type; this.zone = zone;
        this.phone = phone; this.hours = hours; this.distanceKm = distanceKm;
    }

    public int quantityOf(BloodGroup g) { return stock.getOrDefault(g, 0); }

    public int totalPoches() { return stock.values().stream().mapToInt(Integer::intValue).sum(); }

    // Getters / setters
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getHours() { return hours; }
    public void setHours(String hours) { this.hours = hours; }
    public Double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(Double distanceKm) { this.distanceKm = distanceKm; }
    public Map<BloodGroup, Integer> getStock() { return stock; }
    public void setStock(Map<BloodGroup, Integer> stock) { this.stock = stock; }
}
