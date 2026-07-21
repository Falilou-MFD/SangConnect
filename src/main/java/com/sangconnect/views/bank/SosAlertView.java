package com.sangconnect.views.bank;

import com.sangconnect.entity.Alert;
import com.sangconnect.entity.BloodBank;
import com.sangconnect.entity.BloodGroup;
import com.sangconnect.entity.ProductType;
import com.sangconnect.service.AlertService;
import com.sangconnect.service.BloodBankService;
import com.sangconnect.service.CompatibilityService;
import com.sangconnect.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "bank/sos", layout = MainLayout.class)
@PageTitle("Alerte SOS | SangConnect")
@RolesAllowed("BANK")
public class SosAlertView extends VerticalLayout {

    private final AlertService alertService;
    private final CompatibilityService compatibilityService;
    private final BloodBankService bankService;
    private BloodBank bank;
    private BloodGroup selectedGroup = BloodGroup.O_NEG;
    private final Span info = new Span();
    private final TextArea messageField = new TextArea("Message envoyé aux contacts (modifiable)");

    public SosAlertView(AlertService alertService, CompatibilityService compatibilityService, BloodBankService bankService) {
        this.alertService = alertService;
        this.compatibilityService = compatibilityService;
        this.bankService = bankService;
        this.bank = bankService.findAllSortedByDistance().get(0);

        add(new H1("Alerte SOS donneurs"));
        add(new Paragraph("Sélectionnez un groupe en tension (CGR). SangConnect envoie un email réel " +
                "et trace un SMS (simulé pour l'instant) à chaque contact enregistré."));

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

        add(info);

        messageField.setWidthFull();
        messageField.setHeight("140px");
        add(messageField);

        Button launch = new Button("🚨 Déclencher l'alerte et notifier", e -> launch());
        add(launch);

        refresh();
    }

    private void refresh() {
        bank = bankService.findById(bank.getId());
        int stock = bankService.quantityOf(bank, selectedGroup, ProductType.CGR);
        int notified = compatibilityService.estimateNotifiedCount(selectedGroup);
        info.setText(stock + " poches CGR en stock · ≈ " + notified + " donneurs compatibles à proximité.");
        messageField.setValue(defaultTemplatePreview());
    }

    private String defaultTemplatePreview() {
        return "🚨 Appel au don urgent - Groupe " + selectedGroup.getLabel() + "\n" +
                "Banque : " + bank.getName() + " (" + bank.getZone() + ")\n" +
                "Merci de vous présenter dès que possible si vous êtes disponible. Chaque don compte.";
    }

    private void launch() {
        Alert alert = alertService.launchSos(bank, selectedGroup, messageField.getValue());
        if (alert == null) {
            Notification.show("Une alerte est déjà active pour ce groupe.");
        } else {
            Notification.show("Alerte " + selectedGroup.getLabel() + " envoyée (email réel + SMS simulé) à " +
                    "tous les contacts actifs.");
        }
    }
}
