package com.sangconnect.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "alert")
public class Alert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "bank_id")
    private BloodBank bank;

    @Enumerated(EnumType.STRING)
    private BloodGroup bloodGroup;

    private String urgency;       // Critique / Faible
    private int responders;
    private int notifiedCount;
    private Instant createdAt = Instant.now();
    private boolean active = true;

    public Alert() {}

    public Alert(BloodBank bank, BloodGroup bloodGroup, String urgency, int notifiedCount) {
        this.bank = bank; this.bloodGroup = bloodGroup;
        this.urgency = urgency; this.notifiedCount = notifiedCount;
    }

    public void addResponder() { this.responders++; }

    public Long getId() { return id; }
    public BloodBank getBank() { return bank; }
    public void setBank(BloodBank bank) { this.bank = bank; }
    public BloodGroup getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(BloodGroup bloodGroup) { this.bloodGroup = bloodGroup; }
    public String getUrgency() { return urgency; }
    public void setUrgency(String urgency) { this.urgency = urgency; }
    public int getResponders() { return responders; }
    public void setResponders(int responders) { this.responders = responders; }
    public int getNotifiedCount() { return notifiedCount; }
    public void setNotifiedCount(int notifiedCount) { this.notifiedCount = notifiedCount; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
