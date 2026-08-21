package com.sangconnect.service;

import com.sangconnect.entity.*;
import com.sangconnect.repository.DonorRepository;
import com.sangconnect.repository.EmailVerificationTokenRepository;
import com.sangconnect.repository.NotificationLogRepository;
import com.sangconnect.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.UUID;

@Service
public class RegistrationService {

    public record SignupData(
            String firstName, String lastName, String username, String email, String rawPassword,
            String phone, String emergencyContactName, String emergencyContactPhone,
            BloodGroup bloodGroup, Sexe sexe, LocalDate birthDate, String zone, String address,
            String profession, LocalDate lastDonationDate, String lastDonationPlace,
            Set<String> chronicConditions, String otherConditionText,
            boolean onTreatment, String treatmentDetails, boolean hasReducedMobility, boolean alertOptIn,
            String claimDonorCode
    ) {}

    public enum RegistrationError { USERNAME_TAKEN, EMAIL_TAKEN, INVALID_CLAIM_CODE }

    /** Résultat de l'inscription : le compte peut être créé même si l'email échoue à partir. */
    public record RegistrationResult(boolean emailSent, String emailErrorDetail) {}

    private final DonorRepository donorRepository;
    private final UserRepository userRepository;
    private final EmailVerificationTokenRepository tokenRepository;
    private final NotificationLogRepository notificationLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final JavaMailSender mailSender;

    @Value("${sangconnect.notifications.from}")
    private String fromAddress;

    @Value("${sangconnect.app.base-url:http://localhost:8081}")
    private String baseUrl;

    public RegistrationService(DonorRepository donorRepository, UserRepository userRepository,
                                EmailVerificationTokenRepository tokenRepository,
                                NotificationLogRepository notificationLogRepository,
                                PasswordEncoder passwordEncoder, JavaMailSender mailSender) {
        this.donorRepository = donorRepository;
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.notificationLogRepository = notificationLogRepository;
        this.passwordEncoder = passwordEncoder;
        this.mailSender = mailSender;
    }

    public RegistrationError validate(SignupData d) {
        if (userRepository.findByUsername(d.username()).isPresent()) return RegistrationError.USERNAME_TAKEN;
        if (donorRepository.existsByEmail(d.email())) return RegistrationError.EMAIL_TAKEN;
        if (d.claimDonorCode() != null && !d.claimDonorCode().isBlank()
                && donorRepository.findByDonorNumberAndUnverifiedTrue(d.claimDonorCode().trim()).isEmpty()) {
            return RegistrationError.INVALID_CLAIM_CODE;
        }
        return null;
    }

    @Transactional
    public RegistrationResult register(SignupData d) {
        Donor donor = null;
        if (d.claimDonorCode() != null && !d.claimDonorCode().isBlank()) {
            donor = donorRepository.findByDonorNumberAndUnverifiedTrue(d.claimDonorCode().trim()).orElse(null);
        }

        boolean claiming = donor != null;
        if (donor == null) {
            donor = new Donor();
            donor.setDonorNumber(generateUniqueDonorNumber());
        } else {
            // Le profil hors-ligne existait déjà (créé par une banque) : on complète son dossier
            // avec les infos de l'inscription, mais on GARDE son id/numéro donneur/historique de
            // dons intacts - c'est justement le principe de la revendication par clé stricte.
            donor.setUnverified(false);
        }

        donor.setFirstName(d.firstName());
        donor.setLastName(d.lastName());
        donor.setName(d.firstName() + " " + d.lastName());
        if (d.bloodGroup() != null) donor.setBloodGroup(d.bloodGroup()); // ne pas écraser un groupe déjà connu par une banque
        donor.setSexe(d.sexe());
        donor.setBirthDate(d.birthDate());
        donor.setZone(d.zone());
        donor.setAddress(d.address());
        donor.setProfession(d.profession());
        donor.setPhone(d.phone());
        donor.setEmail(d.email());
        donor.setEmergencyContactName(d.emergencyContactName());
        donor.setEmergencyContactPhone(d.emergencyContactPhone());
        if (!claiming) {
            donor.setLastDonation(d.lastDonationDate());
            donor.setLastDonationPlace(d.lastDonationPlace());
            donor.setTotalDonations(0);
        }
        donor.setChronicConditions(d.chronicConditions());
        donor.setOtherConditionText(d.otherConditionText());
        donor.setOnTreatment(d.onTreatment());
        donor.setTreatmentDetails(d.treatmentDetails());
        donor.setHasReducedMobility(d.hasReducedMobility());
        donor.setAlertOptIn(d.alertOptIn());
        donorRepository.save(donor);

        User user = new User();
        user.setUsername(d.username());
        user.setPasswordHash(passwordEncoder.encode(d.rawPassword()));
        user.setPhone(d.phone());
        user.setRole(UserRole.DONOR);
        user.setDonor(donor);
        user.setEnabled(false); // activé seulement après clic sur le lien de confirmation
        userRepository.save(user);

        String token = UUID.randomUUID().toString();
        tokenRepository.save(new EmailVerificationToken(user, token, Instant.now().plus(48, ChronoUnit.HOURS)));

        // Le compte est créé même si l'email échoue à partir - sinon un souci SMTP transitoire
        // ferait disparaître toute l'inscription sans que la personne comprenne pourquoi.
        return sendConfirmationEmail(d.email(), d.firstName(), token);
    }

    private RegistrationResult sendConfirmationEmail(String to, String firstName, String token) {
        String confirmUrl = baseUrl + "/confirm?token=" + token;
        String plainFallback = "Bonjour " + firstName + ", confirmez votre compte SangConnect : " + confirmUrl;
        String html = EmailTemplates.confirmationEmail(firstName, confirmUrl);
        try {
            jakarta.mail.internet.MimeMessage mime = mailSender.createMimeMessage();
            org.springframework.mail.javamail.MimeMessageHelper helper =
                    new org.springframework.mail.javamail.MimeMessageHelper(mime, true, "UTF-8");
            helper.setFrom(fromAddress);
            helper.setTo(to);
            helper.setSubject("Confirmez votre compte SangConnect");
            helper.setText(plainFallback, html);
            mailSender.send(mime);

            notificationLogRepository.save(new NotificationLog(null, firstName, to,
                    NotificationLog.Channel.EMAIL, NotificationLog.Status.SENT, plainFallback));
            return new RegistrationResult(true, null);
        } catch (MailException | jakarta.mail.MessagingException e) {
            notificationLogRepository.save(new NotificationLog(null, firstName, to,
                    NotificationLog.Channel.EMAIL, NotificationLog.Status.FAILED, plainFallback + "\n[erreur: " + e.getMessage() + "]"));
            return new RegistrationResult(false, e.getMessage());
        }
    }

    /** @return true si le compte a bien été activé, false si le token est invalide ou expiré. */
    @Transactional
    public boolean confirm(String token) {
        return tokenRepository.findByToken(token)
                .filter(t -> t.getExpiresAt().isAfter(Instant.now()))
                .map(t -> {
                    User u = t.getUser();
                    u.setEnabled(true);
                    userRepository.save(u);
                    tokenRepository.delete(t);
                    return true;
                }).orElse(false);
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
