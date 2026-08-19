package com.sangconnect.views.donor;

import com.sangconnect.config.CurrentUser;
import com.sangconnect.entity.BloodGroup;
import com.sangconnect.entity.Donor;
import com.sangconnect.repository.DonorRepository;
import com.sangconnect.views.MainLayout;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.checkbox.CheckboxGroup;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.FormLayout;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import jakarta.annotation.security.RolesAllowed;

import java.util.Set;

@Route(value = "donor/edit-profile", layout = MainLayout.class)
@PageTitle("Modifier mon profil | SangConnect")
@RolesAllowed("DONOR")
public class DonorEditProfileView extends VerticalLayout {

    private static final Set<String> CONDITION_OPTIONS = Set.of("Diabète", "HTA", "Asthme", "Autre");

    public DonorEditProfileView(CurrentUser currentUser, DonorRepository donorRepository) {
        Donor donor = currentUser.get().map(u -> u.getDonor()).orElse(null);
        if (donor == null) {
            add(new Paragraph("Aucune fiche donneur associée à ce compte."));
            return;
        }

        add(new H1("Modifier mon profil"));

        TextField phone = new TextField("Téléphone");
        phone.setValue(nullSafe(donor.getPhone()));
        TextField address = new TextField("Adresse du domicile");
        address.setValue(nullSafe(donor.getAddress()));
        TextField zone = new TextField("Zone / quartier");
        zone.setValue(nullSafe(donor.getZone()));
        TextField profession = new TextField("Fonction / profession");
        profession.setValue(nullSafe(donor.getProfession()));
        TextField emergencyName = new TextField("Contact d'urgence - nom");
        emergencyName.setValue(nullSafe(donor.getEmergencyContactName()));
        TextField emergencyPhone = new TextField("Contact d'urgence - téléphone");
        emergencyPhone.setValue(nullSafe(donor.getEmergencyContactPhone()));

        ComboBox<BloodGroup> bloodGroup = new ComboBox<>("Groupe sanguin");
        bloodGroup.setItems(BloodGroup.values());
        bloodGroup.setItemLabelGenerator(BloodGroup::getLabel);
        bloodGroup.setValue(donor.getBloodGroup());
        if (donor.getBloodGroup() != null) {
            bloodGroup.setReadOnly(true);
            bloodGroup.setHelperText("Déjà renseigné - contactez une banque pour le faire corriger si besoin.");
        } else {
            bloodGroup.setHelperText("Vous pouvez le renseigner maintenant si vous le connaissez.");
        }

        CheckboxGroup<String> conditions = new CheckboxGroup<>();
        conditions.setLabel("Maladies chroniques / antécédents connus");
        conditions.setItems(CONDITION_OPTIONS);
        conditions.setValue(donor.getChronicConditions());
        TextField otherCondition = new TextField("Précisez (si \"Autre\")");
        otherCondition.setValue(nullSafe(donor.getOtherConditionText()));
        otherCondition.setVisible(conditions.getValue().contains("Autre"));
        conditions.addValueChangeListener(e -> otherCondition.setVisible(e.getValue().contains("Autre")));

        Checkbox onTreatment = new Checkbox("Sous traitement en cours");
        onTreatment.setValue(donor.isOnTreatment());
        TextArea treatmentDetails = new TextArea("Détails du traitement");
        treatmentDetails.setValue(nullSafe(donor.getTreatmentDetails()));
        treatmentDetails.setVisible(donor.isOnTreatment());
        onTreatment.addValueChangeListener(e -> treatmentDetails.setVisible(e.getValue()));

        Checkbox reducedMobility = new Checkbox("Situation de handicap / mobilité réduite");
        reducedMobility.setValue(donor.isHasReducedMobility());

        Checkbox alertOptIn = new Checkbox("J'accepte de recevoir des alertes d'urgence par SMS/Notification");
        alertOptIn.setValue(donor.isAlertOptIn());

        FormLayout form = new FormLayout(phone, address, zone, profession, emergencyName, emergencyPhone, bloodGroup);
        add(form, conditions, otherCondition, onTreatment, treatmentDetails, reducedMobility, alertOptIn);

        Button save = new Button("Enregistrer", e -> {
            donor.setPhone(phone.getValue());
            donor.setAddress(address.getValue());
            donor.setZone(zone.getValue());
            donor.setProfession(profession.getValue());
            donor.setEmergencyContactName(emergencyName.getValue());
            donor.setEmergencyContactPhone(emergencyPhone.getValue());
            if (donor.getBloodGroup() == null) donor.setBloodGroup(bloodGroup.getValue());
            donor.setChronicConditions(conditions.getValue());
            donor.setOtherConditionText(otherCondition.getValue());
            donor.setOnTreatment(onTreatment.getValue());
            donor.setTreatmentDetails(treatmentDetails.getValue());
            donor.setHasReducedMobility(reducedMobility.getValue());
            donor.setAlertOptIn(alertOptIn.getValue());
            donorRepository.save(donor);
            Notification.show("Profil mis à jour.");
            UI.getCurrent().navigate(DonorProfileView.class);
        });

        add(new HorizontalLayout(save, new RouterLink("Annuler / retour au profil", DonorProfileView.class)));
    }

    private String nullSafe(String s) { return s == null ? "" : s; }
}
