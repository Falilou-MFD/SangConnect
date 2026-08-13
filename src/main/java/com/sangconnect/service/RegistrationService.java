package com.sangconnect.service;

import com.sangconnect.entity.*;
import com.sangconnect.repository.DonorRepository;
import com.sangconnect.repository.EmailVerificationTokenRepository;
import com.sangconnect.repository.NotificationLogRepository;
import com.sangconnect.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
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
            boolean onTreatment, String treatmentDetails, boolean hasReducedMobility, boolean alertOptIn
    ) {}

    public enum RegistrationError { USERNAME_TAKEN, EMAIL_TAKEN }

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
        return null;
    }

    @Transactional
    public RegistrationResult register(SignupData d) {
        Donor donor = new Donor();
        donor.setFirstName(d.firstName());
        donor.setLastName(d.lastName());
        donor.setName(d.firstName() + " " + d.lastName());
        donor.setBloodGroup(d.bloodGroup()); // peut être null - complété au 1er don
        donor.setSexe(d.sexe());
        donor.setBirthDate(d.birthDate());
        donor.setZone(d.zone());
        donor.setAddress(d.address());
        donor.setProfession(d.profession());
        donor.setPhone(d.phone());
        donor.setEmail(d.email());
        donor.setEmergencyContactName(d.emergencyContactName());
        donor.setEmergencyContactPhone(d.emergencyContactPhone());
        donor.setLastDonation(d.lastDonationDate());
        donor.setLastDonationPlace(d.lastDonationPlace());
        donor.setTotalDonations(0);
        donor.setChronicConditions(d.chronicConditions());
        donor.setOtherConditionText(d.otherConditionText());
        donor.setOnTreatment(d.onTreatment());
        donor.setTreatmentDetails(d.treatmentDetails());
        donor.setHasReducedMobility(d.hasReducedMobility());
        donor.setAlertOptIn(d.alertOptIn());
        donor.setDonorNumber(generateUniqueDonorNumber());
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
        String body = "Bonjour " + firstName + ",\n\n" +
                "Merci de vous être inscrit sur SangConnect. Confirmez la création de votre compte " +
                "en cliquant sur le lien suivant (valable 48h) :\n\n" +
                baseUrl + "/confirm?token=" + token + "\n\n" +
                "Si vous n'êtes pas à l'origine de cette inscription, ignorez simplement cet email.";
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(fromAddress);
            mail.setTo(to);
            mail.setSubject("Confirmez votre compte SangConnect");
            mail.setText(body);
            mailSender.send(mail);

            notificationLogRepository.save(new NotificationLog(null, firstName, to,
                    NotificationLog.Channel.EMAIL, NotificationLog.Status.SENT, body));
            return new RegistrationResult(true, null);
        } catch (MailException e) {
            notificationLogRepository.save(new NotificationLog(null, firstName, to,
                    NotificationLog.Channel.EMAIL, NotificationLog.Status.FAILED, body + "\n[erreur: " + e.getMessage() + "]"));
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
