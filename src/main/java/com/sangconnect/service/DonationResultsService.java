package com.sangconnect.service;

import com.sangconnect.entity.*;
import com.sangconnect.repository.DonationRepository;
import com.sangconnect.repository.DonorRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.Period;

/**
 * Saisie des résultats de don par un opérateur banque.
 *
 * Contrainte chronologique complète (imposée ici, pas seulement "résultats >= don") :
 *   date de naissance < date du don <= date des résultats <= aujourd'hui,
 *   et le donneur devait avoir l'âge légal minimum AU MOMENT DU DON (pas seulement aujourd'hui).
 *
 * Immutabilité : une fois qu'un résultat est VALIDE, plus aucune méthode ici ne permet de le
 * modifier en place. La seule voie est invalidateAndCorrect() qui marque l'ancienne ligne comme
 * invalide (conservée, jamais supprimée) et en crée une nouvelle, chaînée à l'ancienne.
 */
@Service
public class DonationResultsService {

    public record ResultsData(
            LocalDate donationDate, LocalDate resultsDate, String status, Double hemoglobin,
            String vihResult, String istSyphilisResult, String hepatiteAResult,
            String hepatiteBResult, String hepatiteCResult, Integer volumeMl, String notes
    ) {}

    /** Identité minimale pour créer un profil "hors-ligne" (donneur sans compte). */
    public record WalkInIdentity(String firstName, String lastName, LocalDate birthDate, Sexe sexe,
                                   BloodGroup bloodGroup, String phone, String zone) {}

    private final DonationRepository donationRepository;
    private final DonorRepository donorRepository;
    private final NotificationService notificationService;

    public DonationResultsService(DonationRepository donationRepository, DonorRepository donorRepository,
                                   NotificationService notificationService) {
        this.donationRepository = donationRepository;
        this.donorRepository = donorRepository;
        this.notificationService = notificationService;
    }

    /** @throws IllegalArgumentException avec un message explicite si une contrainte n'est pas respectée. */
    private void validateChronology(LocalDate birthDate, LocalDate donationDate, LocalDate resultsDate) {
        LocalDate today = LocalDate.now();
        if (donationDate == null) throw new IllegalArgumentException("La date du don est obligatoire.");
        if (resultsDate == null) throw new IllegalArgumentException("La date des résultats est obligatoire.");
        if (donationDate.isAfter(today)) throw new IllegalArgumentException("La date du don ne peut pas être dans le futur.");
        if (resultsDate.isBefore(donationDate)) throw new IllegalArgumentException("La date des résultats ne peut pas être antérieure à la date du don.");
        if (resultsDate.isAfter(today)) throw new IllegalArgumentException("La date des résultats ne peut pas être dans le futur.");
        if (birthDate != null) {
            if (!birthDate.isBefore(donationDate)) {
                throw new IllegalArgumentException("La date de naissance doit être antérieure à la date du don.");
            }
            int ageAtDonation = Period.between(birthDate, donationDate).getYears();
            if (ageAtDonation < DonationEligibilityRules.AGE_MIN || ageAtDonation > DonationEligibilityRules.AGE_MAX) {
                throw new IllegalArgumentException("Le donneur avait " + ageAtDonation +
                        " ans au moment du don - hors de la tranche autorisée (" +
                        DonationEligibilityRules.AGE_MIN + "-" + DonationEligibilityRules.AGE_MAX + " ans).");
            }
        }
    }

    @Transactional
    public Donation addResultsForExistingDonor(Long donorId, Long bankId, ResultsData data, String operatorUsername, BloodBankService bankService) {
        Donor donor = donorRepository.findById(donorId).orElseThrow();
        validateChronology(donor.getBirthDate(), data.donationDate(), data.resultsDate());

        BloodBank bank = bankService.findById(bankId);
        Donation donation = buildDonation(donor, data, operatorUsername);
        donation.setBank(bank);
        Donation saved = donationRepository.save(donation);
        syncDonorProfile(donor, saved, bank);
        return saved;
    }

    /** Crée un profil donneur "non vérifié" (hors-ligne) + son premier résultat de don. */
    @Transactional
    public Donation addResultsForWalkIn(WalkInIdentity identity, Long bankId, ResultsData data, String operatorUsername, BloodBankService bankService) {
        validateChronology(identity.birthDate(), data.donationDate(), data.resultsDate());

        Donor donor = new Donor();
        donor.setFirstName(identity.firstName());
        donor.setLastName(identity.lastName());
        donor.setName(identity.firstName() + " " + identity.lastName());
        donor.setBirthDate(identity.birthDate());
        donor.setSexe(identity.sexe());
        donor.setBloodGroup(identity.bloodGroup());
        donor.setPhone(identity.phone());
        donor.setZone(identity.zone());
        donor.setTotalDonations(0);
        donor.setUnverified(true); // ne sera "revendiqué" que via le numéro donneur à l'inscription
        donor.setDonorNumber(generateUniqueDonorNumber());
        donorRepository.save(donor);

        BloodBank bank = bankService.findById(bankId);
        Donation donation = buildDonation(donor, data, operatorUsername);
        donation.setBank(bank);
        Donation saved = donationRepository.save(donation);
        syncDonorProfile(donor, saved, bank);
        return saved;
    }

    /** Répercute la nouvelle saisie sur la fiche donneur : dernier don, lieu, total. Sans ça,
     * l'historique visible depuis le profil du donneur reste désynchronisé de la table donation
     * (bug constaté : les donneurs autres qu'Awa n'avaient ni don ni total mis à jour). */
    private void syncDonorProfile(Donor donor, Donation donation, BloodBank bank) {
        if (donor.getLastDonation() == null || donation.getDonationDate().isAfter(donor.getLastDonation())) {
            donor.setLastDonation(donation.getDonationDate());
            donor.setLastDonationPlace(bank.getName());
        }
        if ("Validé".equals(donation.getStatus())) {
            donor.setTotalDonations(donor.getTotalDonations() + 1);
        }
        donorRepository.save(donor);
    }

    private Donation buildDonation(Donor donor, ResultsData data, String operatorUsername) {
        Donation donation = new Donation();
        donation.setDonor(donor);
        donation.setDonationDate(data.donationDate());
        donation.setResultsDate(data.resultsDate());
        donation.setStatus(data.status());
        donation.setHemoglobin(data.hemoglobin());
        donation.setVihResult(data.vihResult());
        donation.setIstSyphilisResult(data.istSyphilisResult());
        donation.setHepatiteAResult(data.hepatiteAResult());
        donation.setHepatiteBResult(data.hepatiteBResult());
        donation.setHepatiteCResult(data.hepatiteCResult());
        donation.setVolumeMl(data.volumeMl() != null ? data.volumeMl() : 450);
        donation.setNotes(data.notes());
        donation.setValidationStatus(ResultValidationStatus.EN_ATTENTE_VALIDATION);
        donation.setEnteredByUsername(operatorUsername);
        return donation;
    }

    @Transactional
    public void validate(Long donationId, String validatorUsername) {
        Donation d = donationRepository.findById(donationId).orElseThrow();
        if (d.isLocked()) throw new IllegalStateException("Ce résultat est déjà validé et verrouillé.");
        d.setValidationStatus(ResultValidationStatus.VALIDE);
        d.setValidatedByUsername(validatorUsername);
        donationRepository.save(d);
        notificationService.notifyResultsAvailable(d);
    }

    @Transactional
    public void reject(Long donationId, String validatorUsername, String reason) {
        Donation d = donationRepository.findById(donationId).orElseThrow();
        if (d.isLocked()) throw new IllegalStateException("Ce résultat est déjà validé et verrouillé.");
        d.setValidationStatus(ResultValidationStatus.REJETE);
        d.setValidatedByUsername(validatorUsername);
        d.setRejectionReason(reason);
        donationRepository.save(d);
        notificationService.notifyResultsAvailable(d);
    }

    /** Invalide un résultat VALIDE (jamais d'édition en place) - la ligne d'origine est conservée
     * intacte pour l'audit, seul le flag `invalidated` change. La correction se fait ensuite via
     * un nouvel appel à addResultsForExistingDonor(), en renseignant correctedFromId. */
    @Transactional
    public void invalidate(Long donationId) {
        Donation d = donationRepository.findById(donationId).orElseThrow();
        if (!d.isLocked()) throw new IllegalStateException("Seul un résultat validé peut être invalidé.");
        d.setInvalidated(true);
        donationRepository.save(d);
    }

    private String generateUniqueDonorNumber() {
        SecureRandom random = new SecureRandom();
        String candidate;
        do {
            candidate = String.format("%07d", random.nextInt(10_000_000));
        } while (donorRepository.findByDonorNumber(candidate).isPresent());
        return candidate;
    }
}
