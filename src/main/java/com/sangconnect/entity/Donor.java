package com.sangconnect.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "donor")
public class Donor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private BloodGroup bloodGroup;

    private String zone;
    private String phone;
    private LocalDate lastDonation;
    private int totalDonations;

    @Column(name = "donor_number", unique = true, length = 7)
    private String donorNumber;

    public Donor() {}

    public Donor(String name, BloodGroup bloodGroup, String zone, String phone, LocalDate lastDonation, int totalDonations) {
        this.name = name; this.bloodGroup = bloodGroup; this.zone = zone;
        this.phone = phone; this.lastDonation = lastDonation; this.totalDonations = totalDonations;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public BloodGroup getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(BloodGroup bloodGroup) { this.bloodGroup = bloodGroup; }
    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public LocalDate getLastDonation() { return lastDonation; }
    public void setLastDonation(LocalDate lastDonation) { this.lastDonation = lastDonation; }
    public int getTotalDonations() { return totalDonations; }
    public void setTotalDonations(int totalDonations) { this.totalDonations = totalDonations; }
    public String getDonorNumber() { return donorNumber; }
    public void setDonorNumber(String donorNumber) { this.donorNumber = donorNumber; }
}
