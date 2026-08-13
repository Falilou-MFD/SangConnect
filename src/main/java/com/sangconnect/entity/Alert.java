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

    @Enumerated(EnumType.STRING)
    private AlertScope scope = AlertScope.GLOBALE;

    /** Filtre géographique, seulement pris en compte si scope = CIBLEE. Vide = pas de filtre de zone. */
    private String targetZone;

    @Enumerated(EnumType.STRING)
    private AlertStatus status = AlertStatus.ACTIVE;

    private String urgency;       // Critique / Faible
    private int responders;
    private int notifiedCount;
    private Instant createdAt = Instant.now();

    public Alert() {}

    public Alert(BloodBank bank, BloodGroup bloodGroup, String urgency, int notifiedCount,
                 AlertScope scope, String targetZone) {
        this.bank = bank; this.bloodGroup = bloodGroup;
        this.urgency = urgency; this.notifiedCount = notifiedCount;
        this.scope = scope; this.targetZone = targetZone;
    }

    public void addResponder() { this.responders++; }

    public boolean isActive() { return status == AlertStatus.ACTIVE; }

    public Long getId() { return id; }
    public BloodBank getBank() { return bank; }
    public void setBank(BloodBank bank) { this.bank = bank; }
    public BloodGroup getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(BloodGroup bloodGroup) { this.bloodGroup = bloodGroup; }
    public AlertScope getScope() { return scope; }
    public void setScope(AlertScope scope) { this.scope = scope; }
    public String getTargetZone() { return targetZone; }
    public void setTargetZone(String targetZone) { this.targetZone = targetZone; }
    public AlertStatus getStatus() { return status; }
    public void setStatus(AlertStatus status) { this.status = status; }
    public String getUrgency() { return urgency; }
    public void setUrgency(String urgency) { this.urgency = urgency; }
    public int getResponders() { return responders; }
    public void setResponders(int responders) { this.responders = responders; }
    public int getNotifiedCount() { return notifiedCount; }
    public void setNotifiedCount(int notifiedCount) { this.notifiedCount = notifiedCount; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
