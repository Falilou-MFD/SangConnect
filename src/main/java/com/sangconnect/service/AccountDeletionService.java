package com.sangconnect.service;

import com.sangconnect.entity.Donor;
import com.sangconnect.entity.User;
import com.sangconnect.repository.DonorRepository;
import com.sangconnect.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Suppression = anonymisation, jamais de DELETE physique.
 *
 * Conservé (traçabilité hémovigilance) : id, groupe sanguin, historique de la table `donation`
 * (avec les résultats sérologiques) - la ligne `donation` reste liée au même `donor.id`.
 *
 * Anonymisé : nom/prénom, email, téléphone, adresse, contact d'urgence. Le compte de connexion
 * lié (`app_user`) est désactivé et son identifiant est aussi anonymisé pour ne pas laisser
 * traîner un login/email reconnaissable, tout en gardant la ligne (jamais de DELETE non plus
 * côté app_user - conserver le lien historique avec les futures créations de notification_log
 * qui référencent parfois un compte).
 *
 * Restriction d'accès : réservé à l'admin (voir AdminDonorManagementView, @RolesAllowed("ADMIN")).
 */
@Service
public class AccountDeletionService {

    private final DonorRepository donorRepository;
    private final UserRepository userRepository;

    public AccountDeletionService(DonorRepository donorRepository, UserRepository userRepository) {
        this.donorRepository = donorRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void anonymizeDonor(Long donorId) {
        Donor donor = donorRepository.findById(donorId).orElseThrow();
        if (donor.isDeleted()) return; // déjà anonymisé, idempotent

        donor.setName("ANONYME");
        donor.setFirstName("ANONYME");
        donor.setLastName("");
        donor.setEmail(null);
        donor.setPhone(null);
        donor.setAddress(null);
        donor.setEmergencyContactName(null);
        donor.setEmergencyContactPhone(null);
        donor.setAlertOptIn(false); // plus de consentement possible pour un compte anonymisé
        donor.getChronicConditions().clear(); // vide la table de collection donor_chronic_condition
        donor.setOtherConditionText(null);
        donor.setTreatmentDetails(null);
        donor.setDeleted(true);
        donorRepository.save(donor);

        userRepository.findByDonor(donor).ifPresent(user -> {
            user.setEnabled(false);
            user.setUsername("anonymise-" + UUID.randomUUID().toString().substring(0, 8));
            userRepository.save(user);
        });
    }
}
