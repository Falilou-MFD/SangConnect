package com.sangconnect.entity;

import jakarta.persistence.*;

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

    public BloodBank() {}

    public BloodBank(String name, String type, String zone, String phone, String hours, Double distanceKm) {
        this.name = name; this.type = type; this.zone = zone;
        this.phone = phone; this.hours = hours; this.distanceKm = distanceKm;
    }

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
}
