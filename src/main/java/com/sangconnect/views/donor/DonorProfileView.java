package com.sangconnect.views.donor;

import com.sangconnect.config.CurrentUser;
import com.sangconnect.entity.Donation;
import com.sangconnect.entity.Donor;
import com.sangconnect.entity.User;
import com.sangconnect.repository.DonationRepository;
import com.sangconnect.service.DonationPdfService;
import com.sangconnect.service.OtpService;
import com.sangconnect.service.QrCodeService;
import com.sangconnect.views.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.StreamResource;
import jakarta.annotation.security.RolesAllowed;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Route(value = "donor", layout = MainLayout.class)
@PageTitle("Mon profil | SangConnect")
@RolesAllowed("DONOR")
public class DonorProfileView extends VerticalLayout {

    private final QrCodeService qrCodeService;
    private final OtpService otpService;
    private final PasswordEncoder passwordEncoder;
    private final DonationRepository donationRepository;
    private final DonationPdfService pdfService;
    private final Div historySection = new Div();
    private Donor donor;
    private User user;

    public DonorProfileView(CurrentUser currentUser, QrCodeService qrCodeService, OtpService otpService,
                             PasswordEncoder passwordEncoder, DonationRepository donationRepository,
                             DonationPdfService pdfService) {
        this.qrCodeService = qrCodeService;
        this.otpService = otpService;
        this.passwordEncoder = passwordEncoder;
        this.donationRepository = donationRepository;
        this.pdfService = pdfService;

        this.user = currentUser.get().orElse(null);
        this.donor = user == null ? null : user.getDonor();
        if (donor == null) {
            add(new Paragraph("Aucune fiche donneur associée à ce compte."));
            return;
        }

        add(new H1("Bonjour, " + donor.getName()));
        add(new Span(donor.getZone() + " · " + donor.getTotalDonations() + " dons · Groupe " + donor.getBloodGroup().getLabel()));

        LocalDate nextEligible = donor.nextEligibleDate();
        boolean delayOk = !nextEligible.isAfter(LocalDate.now());
        long daysLeft = LocalDate.now().until(nextEligible).getDays();
        String delayMsg = delayOk
                ? "Le délai depuis votre dernier don est respecté"
                : "Prochain don possible dans " + Math.max(daysLeft, 0) + " jours";
        add(new Paragraph(delayMsg + " (dernier don le "
                + donor.getLastDonation().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ")"));

        if (donor.getAge() != null) {
            add(new Paragraph("Âge : " + donor.getAge() + " ans"));
        }
        if (!donor.isAgeEligible()) {
            add(new Paragraph("⚠️ Hors de la tranche d'âge autorisée pour le don ("
                    + com.sangconnect.entity.DonationEligibilityRules.AGE_MIN + "-" + com.sangconnect.entity.DonationEligibilityRules.AGE_MAX + " ans)."));
        } else if (delayOk) {
            add(new Paragraph("✅ Vous pouvez donner dès maintenant"));
        }

        if (donor.getBloodGroup().getLabel().equals("O-")) add(new Paragraph("🌍 Donneur universel"));
        if (donor.getTotalDonations() >= 5) add(new Paragraph("🏅 Sauveur ×" + donor.getTotalDonations()));

        add(new H3("Ma carte donneur"));
        add(buildDonorCard());

        add(new H3("Historique de mes dons"));
        historySection.add(lockedMessage());
        add(historySection);
    }

    private Component buildDonorCard() {
        byte[] png = qrCodeService.generatePng("/card/" + donor.getDonorNumber(), 160);
        Image qr = new Image(new StreamResource("carte-" + donor.getDonorNumber() + ".png",
                () -> new ByteArrayInputStream(png)), "QR code carte donneur");
        qr.setWidth("140px");
        qr.setHeight("140px");

        Div infos = new Div();
        infos.add(bold("N° donneur : " + donor.getDonorNumber()));
        infos.add(bold("Groupe : " + donor.getBloodGroup().getLabel()));
        infos.add(new Span(donor.getName()));

        Div card = new Div(qr, infos);
        card.getStyle().set("display", "flex").set("gap", "20px").set("align-items", "center")
                .set("border", "1px solid var(--lumo-contrast-20pct)").set("border-radius", "14px")
                .set("padding", "16px").set("max-width", "420px");
        return card;
    }

    private Span bold(String text) {
        Span s = new Span(text);
        s.getStyle().set("font-weight", "700").set("display", "block");
        return s;
    }

    private Component lockedMessage() {
        Paragraph info = new Paragraph("Vos résultats de dons sont protégés. Confirmez votre identité pour les consulter.");
        Button unlock = new Button("🔒 Déverrouiller", e -> openUnlockDialog());
        VerticalLayout box = new VerticalLayout(info, unlock);
        box.setPadding(false);
        return box;
    }

    private void openUnlockDialog() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Confirmer votre identité");

        PasswordField password = new PasswordField("Mot de passe");
        Button byPassword = new Button("Valider par mot de passe", e -> {
            if (passwordEncoder.matches(password.getValue(), user.getPasswordHash())) {
                dialog.close();
                unlockHistory();
            } else {
                Notification.show("Mot de passe incorrect.");
            }
        });

        Span otpInfo = new Span("Ou recevez un code à usage unique par SMS.");
        TextField otpCode = new TextField("Code reçu");
        otpCode.setVisible(false);
        Button sendOtp = new Button("Recevoir un code", e -> {
            // SIMULATION : le SMS réel sera branché en phase 4 (notifications). Pour l'instant,
            // le code est affiché directement pour que le flux soit testable.
            String code = otpService.generate(user.getUsername());
            Notification.show("[SIMULATION SMS] Votre code : " + code, 8000, Notification.Position.MIDDLE);
            otpCode.setVisible(true);
        });
        Button verifyOtp = new Button("Valider le code", e -> {
            if (otpService.verify(user.getUsername(), otpCode.getValue())) {
                dialog.close();
                unlockHistory();
            } else {
                Notification.show("Code invalide ou expiré.");
            }
        });
        verifyOtp.setVisible(false);
        otpCode.addValueChangeListener(e -> verifyOtp.setVisible(!e.getValue().isBlank()));

        VerticalLayout content = new VerticalLayout(
                password, byPassword,
                new Div(), otpInfo, sendOtp, otpCode, verifyOtp
        );
        content.setPadding(false);
        dialog.add(content);
        dialog.open();
    }

    private void unlockHistory() {
        historySection.removeAll();
        List<Donation> donations = donationRepository.findByDonorOrderByDonationDateDesc(donor);
        if (donations.isEmpty()) {
            historySection.add(new Paragraph("Aucun don enregistré pour le moment."));
            return;
        }
        Grid<Donation> grid = new Grid<>(Donation.class, false);
        grid.addColumn(d -> d.getDonationDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).setHeader("Date");
        grid.addColumn(Donation::getStatus).setHeader("Statut");
        grid.addColumn(d -> d.getHemoglobin() == null ? "-" : d.getHemoglobin() + " g/dL").setHeader("Hémoglobine");
        grid.addColumn(d -> d.getNotes() == null ? "" : d.getNotes()).setHeader("Notes");
        grid.addComponentColumn(this::pdfLink).setHeader("Résultats");
        grid.setItems(donations);
        grid.setAllRowsVisible(true);
        historySection.add(grid);
    }

    private Component pdfLink(Donation d) {
        byte[] pdf = pdfService.generate(d);
        StreamResource resource = new StreamResource("resultats-don-"
                + d.getDonationDate() + ".pdf", () -> new ByteArrayInputStream(pdf));
        resource.setContentType("application/pdf");
        Anchor link = new Anchor(resource, "📄 Voir le PDF");
        link.setTarget("_blank");
        return link;
    }
}
