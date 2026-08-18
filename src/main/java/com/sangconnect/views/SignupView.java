package com.sangconnect.views;

import com.sangconnect.entity.BloodGroup;
import com.sangconnect.entity.Sexe;
import com.sangconnect.service.RegistrationService;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.datepicker.DatePicker;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

import java.time.LocalDate;
import java.util.Set;

@Route("signup")
@PageTitle("Créer un compte | SangConnect")
@AnonymousAllowed
public class SignupView extends VerticalLayout {

    private static final Set<String> CONDITION_OPTIONS = Set.of("Diabète", "HTA", "Asthme", "Autre");

    private final RegistrationService registrationService;

    // Identité
    private final TextField firstName = new TextField("Prénom");
    private final TextField lastName = new TextField("Nom");
    private final DatePicker birthDate = new DatePicker("Date de naissance");
    private final RadioButtonGroup<Sexe> sexe = new RadioButtonGroup<>();
    private final TextField zone = new TextField("Zone / quartier");
    private final TextField address = new TextField("Adresse du domicile");
    private final TextField profession = new TextField("Fonction / profession");

    // Compte
    private final TextField username = new TextField("Nom d'utilisateur");
    private final EmailField email = new EmailField("Adresse email");
    private final PasswordField password = new PasswordField("Mot de passe");
    private final PasswordField passwordConfirm = new PasswordField("Confirmer le mot de passe");

    // Contact
    private final TextField phone = new TextField("Téléphone");
    private final TextField emergencyName = new TextField("Contact d'urgence - nom");
    private final TextField emergencyPhone = new TextField("Contact d'urgence - téléphone");

    // Don
    private final ComboBox<BloodGroup> bloodGroup = new ComboBox<>("Groupe sanguin (si connu)");
    private final DatePicker lastDonationDate = new DatePicker("Date du dernier don (si applicable)");
    private final TextField lastDonationPlace = new TextField("Lieu du dernier don");
    private final TextField claimDonorCode = new TextField("Code donneur (si on vous en a déjà remis un)");

    // Santé
    private final CheckboxGroup<String> conditions = new CheckboxGroup<>();
    private final TextField otherConditionText = new TextField("Précisez (si \"Autre\")");
    private final Checkbox onTreatment = new Checkbox("Sous traitement en cours");
    private final TextArea treatmentDetails = new TextArea("Détails du traitement");
    private final Checkbox reducedMobility = new Checkbox("Situation de handicap / mobilité réduite");
    private final Checkbox alertOptIn = new Checkbox("J'accepte de recevoir des alertes d'urgence par SMS/Notification");

    public SignupView(RegistrationService registrationService) {
        this.registrationService = registrationService;

        add(new H1("Créer un compte donneur"));

        sexe.setLabel("Sexe");
        sexe.setItems(Sexe.values());
        sexe.setItemLabelGenerator(Sexe::getLabel);

        bloodGroup.setItems(BloodGroup.values());
        bloodGroup.setItemLabelGenerator(BloodGroup::getLabel);
        bloodGroup.setClearButtonVisible(true);
        bloodGroup.setHelperText("Vous pouvez laisser vide si vous ne le connaissez pas encore - il faudra le renseigner après votre premier don.");

        conditions.setLabel("Maladies chroniques / antécédents connus");
        conditions.setItems(CONDITION_OPTIONS);
        otherConditionText.setVisible(false);
        conditions.addValueChangeListener(e -> otherConditionText.setVisible(e.getValue().contains("Autre")));

        treatmentDetails.setVisible(false);
        onTreatment.addValueChangeListener(e -> treatmentDetails.setVisible(e.getValue()));

        FormLayout identity = new FormLayout(firstName, lastName, birthDate, sexe, zone, address, profession);
        FormLayout account = new FormLayout(username, email, password, passwordConfirm);
        FormLayout contact = new FormLayout(phone, emergencyName, emergencyPhone);
        FormLayout donation = new FormLayout(bloodGroup, lastDonationDate, lastDonationPlace);
        claimDonorCode.setHelperText("Si un centre vous a déjà remis un numéro donneur (don effectué avant la création de votre compte), " +
                "saisissez-le ici pour relier votre historique. Sans ce code exact, votre historique ne sera JAMAIS relié automatiquement, " +
                "même avec le même nom - c'est volontaire, pour votre sécurité.");
        VerticalLayout health = new VerticalLayout(conditions, otherConditionText, onTreatment, treatmentDetails, reducedMobility);
        health.setPadding(false);

        add(section("Identité", identity));
        add(section("Compte", account));
        add(section("Contact", contact));
        add(section("Historique de don (facultatif)", donation));
        add(section("Relier un historique existant (facultatif)", claimDonorCode));
        add(section("Santé", health));
        add(section("Consentement", alertOptIn));

        Button submit = new Button("Créer mon compte", e -> submit());
        submit.getStyle().set("margin-top", "1rem");
        add(submit);

        add(new RouterLink("J'ai déjà un compte - me connecter", LoginView.class));
    }

    private VerticalLayout section(String title, com.vaadin.flow.component.Component content) {
        VerticalLayout box = new VerticalLayout(new H3(title), content);
        box.setPadding(false);
        return box;
    }

    private void submit() {
        if (firstName.isEmpty() || lastName.isEmpty() || username.isEmpty() || email.isEmpty()
                || password.isEmpty() || sexe.isEmpty() || phone.isEmpty() || birthDate.isEmpty()) {
            Notification.show("Merci de remplir tous les champs obligatoires (identité, compte, sexe, téléphone, date de naissance).");
            return;
        }
        if (!password.getValue().equals(passwordConfirm.getValue())) {
            Notification.show("Les deux mots de passe ne correspondent pas.");
            return;
        }
        if (password.getValue().length() < 8) {
            Notification.show("Le mot de passe doit faire au moins 8 caractères.");
            return;
        }
        if (conditions.getValue().contains("Autre") && otherConditionText.isEmpty()) {
            Notification.show("Merci de préciser la maladie/antécédent \"Autre\".");
            return;
        }

        RegistrationService.SignupData data = new RegistrationService.SignupData(
                firstName.getValue(), lastName.getValue(), username.getValue(), email.getValue(), password.getValue(),
                phone.getValue(), emergencyName.getValue(), emergencyPhone.getValue(),
                bloodGroup.getValue(), sexe.getValue(), birthDate.getValue(), zone.getValue(), address.getValue(),
                profession.getValue(), lastDonationDate.getValue(), lastDonationPlace.getValue(),
                conditions.getValue(), otherConditionText.getValue(),
                onTreatment.getValue(), treatmentDetails.getValue(), reducedMobility.getValue(), alertOptIn.getValue(),
                claimDonorCode.getValue()
        );

        RegistrationService.RegistrationError error = registrationService.validate(data);
        if (error == RegistrationService.RegistrationError.USERNAME_TAKEN) {
            Notification.show("Ce nom d'utilisateur est déjà pris.");
            return;
        }
        if (error == RegistrationService.RegistrationError.EMAIL_TAKEN) {
            Notification.show("Un compte existe déjà avec cette adresse email.");
            return;
        }
        if (error == RegistrationService.RegistrationError.INVALID_CLAIM_CODE) {
            Notification.show("Ce code donneur n'existe pas ou a déjà été relié à un compte. Vérifiez-le, ou laissez le champ vide.");
            return;
        }

        try {
            RegistrationService.RegistrationResult result = registrationService.register(data);
            removeAll();
            if (result.emailSent()) {
                add(new H1("Inscription réussie"));
                add(new Paragraph("Un email de confirmation a été envoyé à " + data.email() + "."));
                com.sangconnect.views.components.AppPopup.success(
                        "Inscription réussie",
                        "Un email de confirmation a été envoyé à " + data.email() +
                                ". Cliquez sur le lien qu'il contient pour activer votre compte (valable 48h)."
                ).show();
            } else {
                add(new H1("Inscription réussie, avec avertissement"));
                add(new Paragraph("Votre compte a été créé, mais l'email de confirmation n'a pas pu être envoyé."));
                com.sangconnect.views.components.AppPopup.warning(
                        "Inscription réussie avec avertissement",
                        "Votre compte est créé, mais l'envoi de l'email de confirmation a échoué (" +
                                result.emailErrorDetail() + "). Contactez le support pour activer votre compte, ou réessayez plus tard."
                ).show();
            }
            add(new RouterLink("Retour à la connexion", LoginView.class));
        } catch (Exception ex) {
            com.sangconnect.views.components.AppPopup.error(
                    "Erreur inattendue",
                    "Une erreur est survenue pendant l'inscription : " + ex.getMessage()
            ).show();
        }
    }
}
