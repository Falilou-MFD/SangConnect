package com.sangconnect.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.Period;

@Entity
@Table(name = "donor")
public class Donor {

    /** Règles de gestion (Sénégal) : âge minimum et maximum pour donner. */
    public static final int AGE_MIN = 17;
    public static final int AGE_MAX = 65;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private BloodGroup bloodGroup;

    private String zone;
    private String phone;
    private String email;
    private LocalDate birthDate;

    @Enumerated(EnumType.STRING)
    private Sexe sexe;

    private LocalDate lastDonation;
    private int totalDonations;

    @Column(name = "donor_number", unique = true, length = 7)
    private String donorNumber;

    public Donor() {}

    public Donor(String name, BloodGroup bloodGroup, String zone, String phone, LocalDate lastDonation, int totalDonations) {
        this.name = name; this.bloodGroup = bloodGroup; this.zone = zone;
        this.phone = phone; this.lastDonation = lastDonation; this.totalDonations = totalDonations;
    }

    public Integer getAge() {
        return birthDate == null ? null : Period.between(birthDate, LocalDate.now()).getYears();
    }

    public boolean isAgeEligible() {
        Integer a = getAge();
        return a != null && a >= AGE_MIN && a <= AGE_MAX;
    }

    /** Délai minimum entre 2 dons selon le sexe (3 mois hommes, 4 mois femmes - règle Sénégal). */
    public LocalDate nextEligibleDate() {
        if (lastDonation == null) return LocalDate.now();
        int months = (sexe == Sexe.F) ? 4 : 3; // par défaut on suppose 3 mois si sexe inconnu
        return lastDonation.plusMonths(months);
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
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public Sexe getSexe() { return sexe; }
    public void setSexe(Sexe sexe) { this.sexe = sexe; }
    public LocalDate getLastDonation() { return lastDonation; }
    public void setLastDonation(LocalDate lastDonation) { this.lastDonation = lastDonation; }
    public int getTotalDonations() { return totalDonations; }
    public void setTotalDonations(int totalDonations) { this.totalDonations = totalDonations; }
    public String getDonorNumber() { return donorNumber; }
    public void setDonorNumber(String donorNumber) { this.donorNumber = donorNumber; }
}
