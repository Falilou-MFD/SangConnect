package com.sangconnect.service;

import com.sangconnect.entity.BloodBank;

/**
 * Construit le contenu HTML des emails envoyés par SangConnect. Centralisé ici pour que
 * l'objet, le "Bonjour {prénom}", et les coordonnées de la banque (localisation, téléphone,
 * horaires) soient cohérents partout, plutôt que dupliqués dans chaque service d'envoi.
 */
final class EmailTemplates {

    private EmailTemplates() {}

    private static String wrapper(String title, String bodyHtml) {
        return "<html><body style=\"font-family:Arial,sans-serif;background:#f5f5f5;padding:20px;margin:0;\">"
                + "<div style=\"max-width:520px;margin:0 auto;background:#ffffff;border-radius:10px;overflow:hidden;border:1px solid #e0e0e0;\">"
                + "<div style=\"background:#B11226;color:#ffffff;padding:16px 24px;\">"
                + "<span style=\"font-size:20px;font-weight:bold;\">SangConnect</span>"
                + "</div>"
                + "<div style=\"padding:24px;color:#222;line-height:1.5;\">"
                + "<h2 style=\"color:#B11226;margin-top:0;\">" + title + "</h2>"
                + bodyHtml
                + "</div>"
                + "<div style=\"background:#f8f8f8;color:#888;font-size:12px;padding:14px 24px;\">"
                + "SangConnect — Système national de gestion des dons de sang, Sénégal."
                + "</div>"
                + "</div></body></html>";
    }

    private static String bankBlock(BloodBank bank) {
        if (bank == null) return "";
        return "<div style=\"background:#fdedee;border-radius:8px;padding:12px 16px;margin-top:16px;\">"
                + "<strong>" + esc(bank.getName()) + "</strong><br>"
                + esc(bank.getZone()) + ", Sénégal<br>"
                + "Téléphone : " + esc(bank.getPhone()) + "<br>"
                + "Horaires : " + esc(bank.getHours())
                + "</div>";
    }

    static String confirmationEmail(String firstName, String confirmUrl) {
        String body = "<p>Bonjour " + esc(firstName) + ",</p>"
                + "<p>Merci de vous être inscrit(e) sur SangConnect. Confirmez la création de votre compte "
                + "en cliquant sur le bouton ci-dessous (lien valable 48h) :</p>"
                + "<p style=\"text-align:center;margin:24px 0;\">"
                + "<a href=\"" + confirmUrl + "\" style=\"background:#B11226;color:#fff;padding:12px 24px;"
                + "border-radius:6px;text-decoration:none;font-weight:bold;\">Confirmer mon compte</a></p>"
                + "<p style=\"font-size:13px;color:#888;\">Si vous n'êtes pas à l'origine de cette inscription, ignorez cet email.</p>";
        return wrapper("Confirmez votre compte", body);
    }

    static String sosAlertEmail(String recipientName, String bloodGroupLabel, String urgency, String message, BloodBank bank) {
        String body = "<p>Bonjour " + esc(recipientName) + ",</p>"
                + "<p><strong style=\"color:#B11226;\">🚨 Appel au don urgent — Groupe " + esc(bloodGroupLabel) + "</strong></p>"
                + "<p>" + esc(message).replace("\n", "<br>") + "</p>"
                + bankBlock(bank);
        return wrapper("Alerte don du sang", body);
    }

    static String alertClosureEmail(String recipientName, String message, BloodBank bank) {
        String body = "<p>Bonjour " + esc(recipientName) + ",</p>"
                + "<p>" + esc(message).replace("\n", "<br>") + "</p>"
                + bankBlock(bank);
        return wrapper("Mise à jour de l'alerte", body);
    }

    static String resultsAvailableEmail(String firstName, String donationDateFr, String status, BloodBank bank) {
        boolean rejected = status != null && status.toLowerCase().contains("rejet");
        String body = "<p>Bonjour " + esc(firstName) + ",</p>"
                + "<p>Les résultats de votre don du " + esc(donationDateFr) + " sont maintenant disponibles "
                + "dans votre espace SangConnect (onglet \"Mon profil\").</p>"
                + (rejected
                    ? "<p>Le motif est précisé directement dans votre historique — n'hésitez pas à en parler avec l'équipe de la banque si besoin.</p>"
                    : "<p>Vous pouvez consulter et télécharger le PDF détaillé depuis votre profil.</p>")
                + bankBlock(bank);
        return wrapper("Vos résultats sont disponibles", body);
    }

    static String eligibilityReminderEmail(String firstName) {
        String body = "<p>Bonjour " + esc(firstName) + ",</p>"
                + "<p>Le délai depuis votre dernier don est maintenant respecté — vous pouvez donner à nouveau dès aujourd'hui si vous le souhaitez.</p>"
                + "<p>Chaque don compte. Merci pour votre engagement ❤️</p>";
        return wrapper("Vous pouvez donner à nouveau", body);
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
