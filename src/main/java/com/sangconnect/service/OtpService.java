package com.sangconnect.service;

import org.springframework.stereotype.Service;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Générateur/vérificateur de code OTP à 6 chiffres, valable 5 minutes.
 * SIMULATION pour l'instant : le code n'est pas envoyé par SMS (ça, c'est la phase 4 -
 * notifications), il est juste affiché dans l'UI pour que le flux soit testable dès maintenant.
 * Ne PAS livrer tel quel en prod : brancher un vrai envoi SMS avant mise en production.
 */
@Service
public class OtpService {

    private record OtpEntry(String code, Instant expiresAt) {}

    private final Map<String, OtpEntry> codes = new ConcurrentHashMap<>();
    private final SecureRandom random = new SecureRandom();

    public String generate(String username) {
        String code = String.format("%06d", random.nextInt(1_000_000));
        codes.put(username, new OtpEntry(code, Instant.now().plusSeconds(300)));
        return code;
    }

    public boolean verify(String username, String submittedCode) {
        OtpEntry entry = codes.get(username);
        if (entry == null || Instant.now().isAfter(entry.expiresAt())) {
            return false;
        }
        boolean ok = entry.code().equals(submittedCode);
        if (ok) codes.remove(username);
        return ok;
    }
}
