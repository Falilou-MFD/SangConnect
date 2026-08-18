package com.sangconnect.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "app_user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;      // email ou numéro de donneur à 7 chiffres

    @Column(nullable = false)
    private String passwordHash;  // BCrypt

    private String phone;         // utilisé plus tard pour l'OTP par SMS

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserRole role;

    // Compte donneur -> lié à sa fiche Donor
    @OneToOne
    @JoinColumn(name = "donor_id")
    private Donor donor;

    // Compte banque -> lié à la banque qu'il gère
    @ManyToOne
    @JoinColumn(name = "bank_id")
    private BloodBank bank;

    private boolean enabled = true;
    /** true = doit changer son mot de passe avant d'accéder au reste de l'app (comptes créés
     * en masse avec un mot de passe par défaut - voir migrations V17/V18). */
    private boolean mustChangePassword = false;

    public User() {}

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public UserRole getRole() { return role; }
    public void setRole(UserRole role) { this.role = role; }
    public Donor getDonor() { return donor; }
    public void setDonor(Donor donor) { this.donor = donor; }
    public BloodBank getBank() { return bank; }
    public void setBank(BloodBank bank) { this.bank = bank; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isMustChangePassword() { return mustChangePassword; }
    public void setMustChangePassword(boolean mustChangePassword) { this.mustChangePassword = mustChangePassword; }
}
