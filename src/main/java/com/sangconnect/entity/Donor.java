package com.sangconnect.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.Period;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "donor")
public class Donor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String firstName;
    private String lastName;

    @Enumerated(EnumType.STRING)
    private BloodGroup bloodGroup; // nullable : peut être renseigné après coup, au 1er don

    private String zone;
    private String address;
    private String profession;
    private String phone;
    private String email;
    private String emergencyContactName;
    private String emergencyContactPhone;
    private LocalDate birthDate;

    @Enumerated(EnumType.STRING)
    private Sexe sexe;

    private LocalDate lastDonation;       // auto-déclaré à l'inscription, mis à jour ensuite par le système
    private String lastDonationPlace;     // texte libre, auto-déclaré
    private int totalDonations;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "donor_chronic_condition", joinColumns = @JoinColumn(name = "donor_id"))
    @Column(name = "condition_name")
    private Set<String> chronicConditions = new HashSet<>();

    private String otherConditionText;
    private boolean onTreatment;
    private String treatmentDetails;
    private boolean hasReducedMobility;
    private boolean alertOptIn; // consentement explicite à recevoir des alertes d'urgence (SMS/email)

    @Column(name = "donor_number", unique = true, length = 7)
    private String donorNumber;

    /** Anonymisation (RGPD) - jamais de suppression physique. Voir AccountDeletionService. */
    private boolean deleted;

    /** Profil créé par un opérateur banque pour un donneur sans compte (don "hors-ligne").
     * Reste true tant que la personne n'a pas revendiqué son historique avec son numéro donneur
     * à l'inscription (voir RegistrationService) - jamais de réconciliation automatique par nom. */
    private boolean unverified;

    public Donor() {}

    public Donor(String name, BloodGroup bloodGroup, String zone, String phone, LocalDate lastDonation, int totalDonations) {
        this.name = name; this.bloodGroup = bloodGroup; this.zone = zone;
        this.phone = phone; this.lastDonation = lastDonation; this.totalDonations = totalDonations;
    }

    public Integer getAge() {
        return birthDate == null ? null : Period.between(birthDate, LocalDate.now()).getYears();
    }

    public boolean isAgeEligible() {
        return DonationEligibilityRules.isAgeEligible(getAge());
    }

    /** Délai minimum entre 2 dons selon le sexe - voir DonationEligibilityRules. */
    public LocalDate nextEligibleDate() {
        return DonationEligibilityRules.nextEligibleDate(lastDonation, sexe);
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public BloodGroup getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(BloodGroup bloodGroup) { this.bloodGroup = bloodGroup; }
    public String getZone() { return zone; }
    public void setZone(String zone) { this.zone = zone; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getProfession() { return profession; }
    public void setProfession(String profession) { this.profession = profession; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getEmergencyContactName() { return emergencyContactName; }
    public void setEmergencyContactName(String emergencyContactName) { this.emergencyContactName = emergencyContactName; }
    public String getEmergencyContactPhone() { return emergencyContactPhone; }
    public void setEmergencyContactPhone(String emergencyContactPhone) { this.emergencyContactPhone = emergencyContactPhone; }
    public LocalDate getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDate birthDate) { this.birthDate = birthDate; }
    public Sexe getSexe() { return sexe; }
    public void setSexe(Sexe sexe) { this.sexe = sexe; }
    public LocalDate getLastDonation() { return lastDonation; }
    public void setLastDonation(LocalDate lastDonation) { this.lastDonation = lastDonation; }
    public String getLastDonationPlace() { return lastDonationPlace; }
    public void setLastDonationPlace(String lastDonationPlace) { this.lastDonationPlace = lastDonationPlace; }
    public int getTotalDonations() { return totalDonations; }
    public void setTotalDonations(int totalDonations) { this.totalDonations = totalDonations; }
    public Set<String> getChronicConditions() { return chronicConditions; }
    public void setChronicConditions(Set<String> chronicConditions) { this.chronicConditions = chronicConditions; }
    public String getOtherConditionText() { return otherConditionText; }
    public void setOtherConditionText(String otherConditionText) { this.otherConditionText = otherConditionText; }
    public boolean isOnTreatment() { return onTreatment; }
    public void setOnTreatment(boolean onTreatment) { this.onTreatment = onTreatment; }
    public String getTreatmentDetails() { return treatmentDetails; }
    public void setTreatmentDetails(String treatmentDetails) { this.treatmentDetails = treatmentDetails; }
    public boolean isHasReducedMobility() { return hasReducedMobility; }
    public void setHasReducedMobility(boolean hasReducedMobility) { this.hasReducedMobility = hasReducedMobility; }
    public boolean isAlertOptIn() { return alertOptIn; }
    public void setAlertOptIn(boolean alertOptIn) { this.alertOptIn = alertOptIn; }
    public String getDonorNumber() { return donorNumber; }
    public void setDonorNumber(String donorNumber) { this.donorNumber = donorNumber; }
    public boolean isDeleted() { return deleted; }
    public void setDeleted(boolean deleted) { this.deleted = deleted; }
    public boolean isUnverified() { return unverified; }
    public void setUnverified(boolean unverified) { this.unverified = unverified; }
}
