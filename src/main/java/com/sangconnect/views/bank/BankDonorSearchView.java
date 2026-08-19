package com.sangconnect.views.bank;

import com.sangconnect.config.CurrentUser;
import com.sangconnect.entity.*;
import com.sangconnect.repository.DonationRepository;
import com.sangconnect.repository.DonorRepository;
import com.sangconnect.service.BloodBankService;
import com.sangconnect.service.DonationResultsService;
import com.sangconnect.views.MainLayout;
import com.sangconnect.views.components.AppPopup;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Renommée "Résultats" côté banque - contrairement à l'ancienne vue "Donneurs", elle ne liste
 * JAMAIS tous les donneurs par défaut (confidentialité) : il faut chercher un donneur précis.
 * Pas de reconfirmation de mot de passe à chaque clic (anti-pattern relevé à raison : la session
 * Spring Security déjà authentifiée + le rôle BANK + la recherche explicite obligatoire suffisent
 * comme garde-fous - redemander le mot de passe de session à chaque fiche n'ajoute pas de vraie
 * sécurité, juste de la friction).
 */
@Route(value = "bank/results", layout = MainLayout.class)
@PageTitle("Résultats | SangConnect")
@RolesAllowed("BANK")
public class BankDonorSearchView extends VerticalLayout {

    private static final List<String> RESULT_OPTIONS = List.of("Négatif", "Positif", "À confirmer");
    private static final List<String> STATUS_OPTIONS = List.of("Validé", "Reporté", "Non conforme");

    private final DonorRepository donorRepository;
    private final DonationRepository donationRepository;
    private final DonationResultsService resultsService;
    private final BloodBankService bankService;
    private final String operatorUsername;
    private final Div results = new Div();
    private final TextField search = new TextField();
    private final BloodBank currentBank;

    public BankDonorSearchView(DonorRepository donorRepository, DonationRepository donationRepository,
                                DonationResultsService resultsService, BloodBankService bankService,
                                CurrentUser currentUser) {
        this.donorRepository = donorRepository;
        this.donationRepository = donationRepository;
        this.resultsService = resultsService;
        this.bankService = bankService;
        this.operatorUsername = currentUser.username().orElse("banque-inconnue");
        this.currentBank = currentUser.bank().orElseGet(() -> bankService.findAllSortedByDistance().get(0));

        add(new H1("Résultats - " + currentBank.getName()));
        add(new Paragraph("Par confidentialité, aucune liste de donneurs ne s'affiche ici. " +
                "Cherchez une personne précise (nom, prénom, numéro donneur ou email) pour accéder à son dossier."));

        Button newWalkIn = new Button("➕ Nouveau donneur (sans compte)", e -> openWalkInForm());
        add(newWalkIn);

        search.setLabel("Rechercher un donneur");
        search.setPlaceholder("Nom, prénom, N° donneur ou email...");
        search.setClearButtonVisible(true);
        search.addValueChangeListener(e -> refreshSearch());
        add(search);

        add(results);
        refreshSearch();
    }

    private void refreshSearch() {
        results.removeAll();
        String q = search.getValue() == null ? "" : search.getValue().trim().toLowerCase();
        if (q.length() < 2) {
            results.add(new Paragraph("Tapez au moins 2 caractères pour lancer une recherche."));
            return;
        }
        List<Donor> matches = donorRepository.findAllByOrderByIdAsc().stream()
                .filter(d -> !d.isDeleted())
                .filter(d -> safe(d.getFirstName()).contains(q) || safe(d.getLastName()).contains(q)
                        || safe(d.getEmail()).contains(q) || safe(d.getDonorNumber()).contains(q))
                .toList();
        if (matches.isEmpty()) {
            results.add(new Paragraph("Aucun donneur ne correspond."));
            return;
        }
        Grid<Donor> grid = new Grid<>(Donor.class, false);
        grid.addColumn(Donor::getName).setHeader("Nom");
        grid.addColumn(d -> d.getDonorNumber() == null ? "-" : d.getDonorNumber()).setHeader("N° donneur");
        grid.addColumn(d -> d.getBloodGroup() == null ? "-" : d.getBloodGroup().getLabel()).setHeader("Groupe");
        grid.addComponentColumn(this::actionsFor).setHeader("Actions");
        grid.setItems(matches);
        grid.setAllRowsVisible(true);
        results.add(grid);
    }

    private String safe(String s) { return s == null ? "" : s.toLowerCase(); }

    private HorizontalLayout actionsFor(Donor donor) {
        HorizontalLayout actions = new HorizontalLayout();
        Button open = new Button("📂 Ouvrir le dossier", e -> openDonorActions(donor));
        actions.add(open);
        return actions;
    }

    private void openDonorActions(Donor donor) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Dossier - " + donor.getName());
        Button history = new Button("📋 Voir historique", e -> { dialog.close(); openHistoryDialog(donor); });
        Button add = new Button("➕ Ajouter résultats", e -> { dialog.close(); openResultsForm(donor); });
        dialog.add(new VerticalLayout(new HorizontalLayout(history, add)));
        dialog.open();
    }

    private void openHistoryDialog(Donor donor) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Historique - " + donor.getName());
        dialog.setWidth("800px");

        Grid<Donation> historyGrid = new Grid<>(Donation.class, false);
        historyGrid.addColumn(d -> d.getDonationDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).setHeader("Date don");
        historyGrid.addColumn(d -> d.getResultsDate() == null ? "-" : d.getResultsDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).setHeader("Date résultats");
        historyGrid.addColumn(Donation::getStatus).setHeader("Statut don");
        historyGrid.addColumn(d -> d.getValidationStatus().getLabel() + (d.isInvalidated() ? " (invalidé)" : "")).setHeader("Validation");
        historyGrid.addComponentColumn(donation -> validationActionsFor(donation, dialog, donor)).setHeader("Actions");
        historyGrid.setAllRowsVisible(true);
        historyGrid.setItems(donationRepository.findByDonorOrderByDonationDateDesc(donor));

        dialog.add(historyGrid);
        dialog.open();
    }

    private HorizontalLayout validationActionsFor(Donation donation, Dialog historyDialog, Donor donor) {
        HorizontalLayout actions = new HorizontalLayout();
        if (donation.getValidationStatus() == ResultValidationStatus.EN_ATTENTE_VALIDATION) {
            Button validate = new Button("✅ Valider", e -> {
                resultsService.validate(donation.getId(), operatorUsername);
                Notification.show("Résultat validé, verrouillé, donneur notifié par email.");
                historyDialog.close();
                openHistoryDialog(donor);
            });
            Button reject = new Button("❌ Rejeter", e -> openRejectReasonDialog(donation, historyDialog, donor));
            actions.add(validate, reject);
        } else if (donation.isLocked()) {
            Button invalidate = new Button("⚠️ Invalider (erreur)", e -> {
                resultsService.invalidate(donation.getId());
                historyDialog.close();
                AppPopup.warning("Résultat invalidé",
                        "Ce résultat a été marqué invalide (conservé pour audit). Utilisez \"Ajouter résultats\" pour saisir la correction.").show();
            });
            invalidate.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            actions.add(invalidate);
        }
        return actions;
    }

    private static final List<String> COMMON_REJECTION_REASONS = List.of(
            "Délai entre 2 dons non respecté",
            "Taux d'hémoglobine trop bas",
            "Malaise / perte de connaissance pendant le don",
            "Résultats sérologiques non concluants",
            "Autre"
    );

    private void openRejectReasonDialog(Donation donation, Dialog historyDialog, Donor donor) {
        Dialog reasonDialog = new Dialog();
        reasonDialog.setHeaderTitle("Motif du rejet");
        reasonDialog.setWidth("420px");

        ComboBox<String> preset = new ComboBox<>("Motif courant");
        preset.setItems(COMMON_REJECTION_REASONS);
        preset.setAllowCustomValue(true);
        preset.addCustomValueSetListener(ev -> preset.setValue(ev.getDetail()));

        TextArea detail = new TextArea("Détail (visible par le donneur)");
        detail.setWidthFull();

        Button confirm = new Button("Confirmer le rejet", e -> {
            String reason = detail.getValue() != null && !detail.getValue().isBlank()
                    ? detail.getValue() : preset.getValue();
            if (reason == null || reason.isBlank()) {
                Notification.show("Merci de préciser un motif.");
                return;
            }
            resultsService.reject(donation.getId(), operatorUsername, reason);
            reasonDialog.close();
            historyDialog.close();
            Notification.show("Résultat rejeté, motif transmis au donneur par email.");
            openHistoryDialog(donor);
        });
        confirm.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_PRIMARY);

        reasonDialog.add(new VerticalLayout(preset, detail, confirm));
        reasonDialog.open();
    }

    // ---------- Formulaire résultats pour un donneur existant ----------
    private void openResultsForm(Donor donor) {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Ajouter des résultats - " + donor.getName());
        dialog.setWidth("600px");

        Span lockedInfo = new Span("Donneur : " + donor.getName() + " · N° " + nullSafe(donor.getDonorNumber()) +
                " · Groupe " + (donor.getBloodGroup() != null ? donor.getBloodGroup().getLabel() : "inconnu") +
                " · Banque : " + currentBank.getName());
        lockedInfo.getStyle().set("display", "block").set("font-weight", "600").set("margin-bottom", "10px");

        ResultsFormFields fields = buildResultsFields();
        VerticalLayout content = new VerticalLayout(lockedInfo, fields.layout());
        content.setPadding(false);

        Button submit = new Button("Enregistrer les résultats", e -> {
            try {
                DonationResultsService.ResultsData data = fields.toData();
                resultsService.addResultsForExistingDonor(donor.getId(), currentBank.getId(), data, operatorUsername, bankService);
                dialog.close();
                AppPopup.success("Résultats enregistrés", "En attente de validation avant verrouillage définitif.").show();
            } catch (IllegalArgumentException ex) {
                AppPopup.error("Données invalides", ex.getMessage()).show();
            }
        });
        content.add(submit);
        dialog.add(content);
        dialog.open();
    }

    // ---------- Formulaire donneur hors-ligne (sans compte) + résultats ----------
    private void openWalkInForm() {
        Dialog dialog = new Dialog();
        dialog.setHeaderTitle("Nouveau donneur sans compte");
        dialog.setWidth("650px");

        TextField firstName = new TextField("Prénom");
        TextField lastName = new TextField("Nom");
        DatePicker birthDate = new DatePicker("Date de naissance");
        RadioButtonGroup<Sexe> sexe = new RadioButtonGroup<>();
        sexe.setLabel("Sexe");
        sexe.setItems(Sexe.values());
        sexe.setItemLabelGenerator(Sexe::getLabel);
        ComboBox<BloodGroup> bloodGroup = new ComboBox<>("Groupe sanguin (si connu)");
        bloodGroup.setItems(BloodGroup.values());
        bloodGroup.setItemLabelGenerator(BloodGroup::getLabel);
        bloodGroup.setClearButtonVisible(true);
        TextField phone = new TextField("Téléphone (optionnel)");
        TextField zone = new TextField("Zone (optionnel)");

        FormLayout identity = new FormLayout(firstName, lastName, birthDate, sexe, bloodGroup, phone, zone);

        Paragraph info = new Paragraph("Un numéro donneur sera généré automatiquement. Remettez-le à la " +
                "personne (SMS/fiche) : elle en aura besoin pour relier cet historique si elle crée un compte plus tard.");

        ResultsFormFields fields = buildResultsFields();
        VerticalLayout content = new VerticalLayout(identity, info, fields.layout());
        content.setPadding(false);

        Button submit = new Button("Créer le profil et enregistrer les résultats", e -> {
            if (firstName.isEmpty() || lastName.isEmpty() || birthDate.isEmpty() || sexe.isEmpty()) {
                Notification.show("Prénom, nom, date de naissance et sexe sont obligatoires.");
                return;
            }
            try {
                DonationResultsService.WalkInIdentity identity2 = new DonationResultsService.WalkInIdentity(
                        firstName.getValue(), lastName.getValue(), birthDate.getValue(), sexe.getValue(),
                        bloodGroup.getValue(), phone.getValue(), zone.getValue());
                DonationResultsService.ResultsData data = fields.toData();
                Donation created = resultsService.addResultsForWalkIn(identity2, currentBank.getId(), data, operatorUsername, bankService);
                dialog.close();
                AppPopup.success("Profil créé", "Numéro donneur généré : " + created.getDonor().getDonorNumber() +
                        ". Communiquez-le à la personne pour qu'elle puisse relier son historique plus tard.").show();
                search.setValue("");
            } catch (IllegalArgumentException ex) {
                AppPopup.error("Données invalides", ex.getMessage()).show();
            }
        });
        content.add(submit);
        dialog.add(content);
        dialog.open();
    }

    // ---------- Champs communs du formulaire de résultats ----------
    private record ResultsFormFields(VerticalLayout layout, DatePicker donationDate, DatePicker resultsDate,
                                       ComboBox<String> status, NumberField hemoglobin, ComboBox<String> vih,
                                       ComboBox<String> ist, ComboBox<String> hepA, ComboBox<String> hepB,
                                       ComboBox<String> hepC, NumberField volume, TextArea notes) {
        DonationResultsService.ResultsData toData() {
            return new DonationResultsService.ResultsData(
                    donationDate.getValue(), resultsDate.getValue(), status.getValue(),
                    hemoglobin.getValue(), vih.getValue(), ist.getValue(), hepA.getValue(),
                    hepB.getValue(), hepC.getValue(),
                    volume.getValue() != null ? volume.getValue().intValue() : 450,
                    notes.getValue()
            );
        }
    }

    private ResultsFormFields buildResultsFields() {
        DatePicker donationDate = new DatePicker("Date du don");
        donationDate.setValue(LocalDate.now());
        DatePicker resultsDate = new DatePicker("Date des résultats");
        resultsDate.setValue(LocalDate.now());
        resultsDate.setHelperText("Ne peut pas être antérieure à la date du don, ni postérieure à aujourd'hui.");

        ComboBox<String> status = new ComboBox<>("Statut du don");
        status.setItems(STATUS_OPTIONS);
        status.setValue("Validé");

        NumberField hemoglobin = new NumberField("Hémoglobine (g/dL)");

        ComboBox<String> vih = resultCombo("VIH");
        ComboBox<String> ist = resultCombo("IST (Syphilis)");
        ComboBox<String> hepA = resultCombo("Hépatite A");
        ComboBox<String> hepB = resultCombo("Hépatite B");
        ComboBox<String> hepC = resultCombo("Hépatite C");

        NumberField volume = new NumberField("Volume prélevé (mL)");
        volume.setValue(450.0);

        TextArea notes = new TextArea("Notes (optionnel)");

        FormLayout form = new FormLayout(donationDate, resultsDate, status, hemoglobin, volume,
                vih, ist, hepA, hepB, hepC);
        VerticalLayout layout = new VerticalLayout(new H3("Résultats"), form, notes);
        layout.setPadding(false);

        return new ResultsFormFields(layout, donationDate, resultsDate, status, hemoglobin, vih, ist, hepA, hepB, hepC, volume, notes);
    }

    private ComboBox<String> resultCombo(String label) {
        ComboBox<String> box = new ComboBox<>(label);
        box.setItems(RESULT_OPTIONS);
        box.setValue("Négatif");
        return box;
    }

    private String nullSafe(String s) { return s == null ? "-" : s; }
}
