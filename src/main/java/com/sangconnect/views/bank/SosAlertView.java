package com.sangconnect.views.bank;

import com.sangconnect.entity.*;
import com.sangconnect.service.AlertService;
import com.sangconnect.service.BloodBankService;
import com.sangconnect.service.CompatibilityService;
import com.sangconnect.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

import java.time.format.DateTimeFormatter;
import java.time.ZoneId;

@Route(value = "bank/sos", layout = MainLayout.class)
@PageTitle("Alerte SOS | SangConnect")
@RolesAllowed("BANK")
public class SosAlertView extends VerticalLayout {

    private final AlertService alertService;
    private final CompatibilityService compatibilityService;
    private final BloodBankService bankService;
    private BloodBank bank;
    private BloodGroup selectedGroup = BloodGroup.O_NEG;
    private AlertScope scope = AlertScope.GLOBALE;
    private final Span info = new Span();
    private final TextArea messageField = new TextArea("Message envoyé (modifiable)");
    private final TextField zoneField = new TextField("Zone ciblée (optionnel)");
    private final Grid<Alert> lifecycleGrid = new Grid<>(Alert.class, false);

    public SosAlertView(AlertService alertService, CompatibilityService compatibilityService, BloodBankService bankService) {
        this.alertService = alertService;
        this.compatibilityService = compatibilityService;
        this.bankService = bankService;
        this.bank = bankService.findAllSortedByDistance().get(0);

        add(new H1("Alerte SOS donneurs"));
        add(new Paragraph("Sélectionnez un groupe en tension (CGR). SangConnect envoie un email réel " +
                "et trace un SMS (simulé pour l'instant) aux contacts institutionnels + aux donneurs " +
                "compatibles ayant consenti aux alertes."));

        ComboBox<BloodBank> bankPicker = new ComboBox<>("Banque");
        bankPicker.setItems(bankService.findAllSortedByDistance());
        bankPicker.setItemLabelGenerator(BloodBank::getName);
        bankPicker.setValue(bank);
        bankPicker.addValueChangeListener(e -> { if (e.getValue() != null) { bank = e.getValue(); refresh(); } });
        add(bankPicker);

        ComboBox<BloodGroup> groupPicker = new ComboBox<>("Groupe");
        groupPicker.setItems(BloodGroup.values());
        groupPicker.setItemLabelGenerator(BloodGroup::getLabel);
        groupPicker.setValue(selectedGroup);
        groupPicker.addValueChangeListener(e -> { if (e.getValue() != null) { selectedGroup = e.getValue(); refresh(); } });
        add(groupPicker);

        RadioButtonGroup<AlertScope> scopePicker = new RadioButtonGroup<>();
        scopePicker.setLabel("Portée");
        scopePicker.setItems(AlertScope.values());
        scopePicker.setItemLabelGenerator(AlertScope::getLabel);
        scopePicker.setValue(scope);
        scopePicker.addValueChangeListener(e -> {
            scope = e.getValue();
            zoneField.setVisible(scope == AlertScope.CIBLEE);
        });
        add(scopePicker);

        zoneField.setVisible(false);
        zoneField.setHelperText("Laisser vide pour cibler tout le groupe sanguin sans restriction de zone.");
        add(zoneField);

        add(info);

        messageField.setWidthFull();
        messageField.setHeight("140px");
        add(messageField);

        Button launch = new Button("🚨 Déclencher l'alerte et notifier", e -> launch());
        add(launch);

        add(new H3("Mes alertes (cycle de vie)"));
        lifecycleGrid.addColumn(a -> a.getBloodGroup().getLabel()).setHeader("Groupe");
        lifecycleGrid.addColumn(a -> a.getScope().getLabel()).setHeader("Portée");
        lifecycleGrid.addColumn(a -> a.getTargetZone() == null ? "-" : a.getTargetZone()).setHeader("Zone");
        lifecycleGrid.addColumn(a -> a.getStatus().getLabel()).setHeader("Statut");
        lifecycleGrid.addColumn(a -> a.getCreatedAt().atZone(ZoneId.systemDefault())
                .format(DateTimeFormatter.ofPattern("dd/MM HH:mm"))).setHeader("Créée le");
        lifecycleGrid.addComponentColumn(this::actionsFor).setHeader("Actions");
        lifecycleGrid.setAllRowsVisible(true);
        add(lifecycleGrid);

        refresh();
    }

    private HorizontalLayout actionsFor(Alert alert) {
        HorizontalLayout actions = new HorizontalLayout();
        if (alert.getStatus() == AlertStatus.ACTIVE) {
            Button satisfied = new Button("✅ Satisfaite", e -> close(alert, AlertStatus.SATISFAITE));
            Button cancelled = new Button("🚫 Annuler", e -> close(alert, AlertStatus.ANNULEE));
            actions.add(satisfied, cancelled);
        }
        return actions;
    }

    private void close(Alert alert, AlertStatus status) {
        alertService.closeAlert(alert.getId(), status);
        Notification.show("Alerte marquée " + status.getLabel().toLowerCase() +
                " - les donneurs ciblés ont été prévenus qu'ils n'ont plus besoin de se déplacer.");
        refresh();
    }

    private void refresh() {
        bank = bankService.findById(bank.getId());
        int stock = bankService.quantityOf(bank, selectedGroup, ProductType.CGR);
        int notified = compatibilityService.estimateNotifiedCount(selectedGroup);
        info.setText(stock + " poches CGR en stock · ≈ " + notified + " donneurs compatibles à proximité.");
        messageField.setValue(defaultTemplatePreview());
        lifecycleGrid.setItems(alertService.alertsForBank(bank));
    }

    private String defaultTemplatePreview() {
        return "🚨 Appel au don urgent - Groupe " + selectedGroup.getLabel() + "\n" +
                "Banque : " + bank.getName() + " (" + bank.getZone() + ")\n" +
                "Merci de vous présenter dès que possible si vous êtes disponible. Chaque don compte.";
    }

    private void launch() {
        String zone = zoneField.getValue();
        Alert alert = alertService.launchSos(bank, selectedGroup, scope,
                (zone == null || zone.isBlank()) ? null : zone, messageField.getValue());
        if (alert == null) {
            Notification.show("Une alerte est déjà active pour ce groupe sur cette banque.");
        } else {
            Notification.show("Alerte " + selectedGroup.getLabel() + " (" + scope.getLabel() + ") envoyée.");
        }
        refresh();
    }
}
