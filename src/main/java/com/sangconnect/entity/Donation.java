package com.sangconnect.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "donation")
public class Donation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "donor_id")
    private Donor donor;

    @ManyToOne
    @JoinColumn(name = "bank_id")
    private BloodBank bank;

    private LocalDate donationDate;
    private String status;       // Validé / Reporté / Non conforme
    private Double hemoglobin;   // g/dL
    private String tensionArterielle;  // ex: "12/8" - conservé en base, plus affiché sur le PDF (voir README)
    @Column(name = "ist_syphilis_result")
    private String istSyphilisResult;
    @Column(name = "hepatite_a_result")
    private String hepatiteAResult;
    @Column(name = "hepatite_b_result")
    private String hepatiteBResult;
    @Column(name = "hepatite_c_result")
    private String hepatiteCResult;
    @Column(name = "volume_ml")
    private Integer volumeMl = 450;
    private String vihResult;          // ex: "Négatif"
    private String notes;

    public Donation() {}

    public Long getId() { return id; }
    public Donor getDonor() { return donor; }
    public void setDonor(Donor donor) { this.donor = donor; }
    public BloodBank getBank() { return bank; }
    public void setBank(BloodBank bank) { this.bank = bank; }
    public LocalDate getDonationDate() { return donationDate; }
    public void setDonationDate(LocalDate donationDate) { this.donationDate = donationDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public Double getHemoglobin() { return hemoglobin; }
    public void setHemoglobin(Double hemoglobin) { this.hemoglobin = hemoglobin; }
    public String getTensionArterielle() { return tensionArterielle; }
    public void setTensionArterielle(String tensionArterielle) { this.tensionArterielle = tensionArterielle; }
    public String getIstSyphilisResult() { return istSyphilisResult; }
    public void setIstSyphilisResult(String istSyphilisResult) { this.istSyphilisResult = istSyphilisResult; }
    public String getHepatiteAResult() { return hepatiteAResult; }
    public void setHepatiteAResult(String hepatiteAResult) { this.hepatiteAResult = hepatiteAResult; }
    public String getHepatiteBResult() { return hepatiteBResult; }
    public void setHepatiteBResult(String hepatiteBResult) { this.hepatiteBResult = hepatiteBResult; }
    public String getHepatiteCResult() { return hepatiteCResult; }
    public void setHepatiteCResult(String hepatiteCResult) { this.hepatiteCResult = hepatiteCResult; }
    public Integer getVolumeMl() { return volumeMl; }
    public void setVolumeMl(Integer volumeMl) { this.volumeMl = volumeMl; }
    public String getVihResult() { return vihResult; }
    public void setVihResult(String vihResult) { this.vihResult = vihResult; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
