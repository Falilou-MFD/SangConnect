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
    private LocalDate resultsDate;
    private String status;       // Validé / Reporté / Non conforme (statut DU DON, pas des résultats)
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

    /** Statut de validation BIOMÉDICALE des résultats (différent de `status`, qui décrit le don
     * lui-même). Une fois VALIDE, la ligne devient immuable - voir `invalidated`/`correctedFromId`
     * pour le mécanisme de correction. */
    @Enumerated(EnumType.STRING)
    private ResultValidationStatus validationStatus = ResultValidationStatus.EN_ATTENTE_VALIDATION;

    private String enteredByUsername;    // qui a saisi (traçabilité)
    private String validatedByUsername;  // qui a validé/rejeté (traçabilité)
    private String rejectionReason;

    /** true si ce résultat a été invalidé après coup (erreur de saisie) - jamais supprimé ni
     * édité en place, seulement marqué invalide + remplacé par une nouvelle ligne. */
    private boolean invalidated;

    /** Si cette ligne est une correction d'une ligne précédemment invalidée, pointe vers elle. */
    @Column(name = "corrected_from_id")
    private Long correctedFromId;

    public Donation() {}

    public boolean isLocked() {
        return validationStatus == ResultValidationStatus.VALIDE && !invalidated;
    }

    public Long getId() { return id; }
    public Donor getDonor() { return donor; }
    public void setDonor(Donor donor) { this.donor = donor; }
    public BloodBank getBank() { return bank; }
    public void setBank(BloodBank bank) { this.bank = bank; }
    public LocalDate getDonationDate() { return donationDate; }
    public void setDonationDate(LocalDate donationDate) { this.donationDate = donationDate; }
    public LocalDate getResultsDate() { return resultsDate; }
    public void setResultsDate(LocalDate resultsDate) { this.resultsDate = resultsDate; }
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
    public ResultValidationStatus getValidationStatus() { return validationStatus; }
    public void setValidationStatus(ResultValidationStatus validationStatus) { this.validationStatus = validationStatus; }
    public String getEnteredByUsername() { return enteredByUsername; }
    public void setEnteredByUsername(String enteredByUsername) { this.enteredByUsername = enteredByUsername; }
    public String getValidatedByUsername() { return validatedByUsername; }
    public void setValidatedByUsername(String validatedByUsername) { this.validatedByUsername = validatedByUsername; }
    public String getRejectionReason() { return rejectionReason; }
    public void setRejectionReason(String rejectionReason) { this.rejectionReason = rejectionReason; }
    public boolean isInvalidated() { return invalidated; }
    public void setInvalidated(boolean invalidated) { this.invalidated = invalidated; }
    public Long getCorrectedFromId() { return correctedFromId; }
    public void setCorrectedFromId(Long correctedFromId) { this.correctedFromId = correctedFromId; }
}
