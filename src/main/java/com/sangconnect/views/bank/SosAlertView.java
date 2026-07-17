package com.sangconnect.views.bank;

import com.sangconnect.entity.Alert;
import com.sangconnect.entity.BloodBank;
import com.sangconnect.entity.BloodGroup;
import com.sangconnect.service.BloodBankService;
import com.sangconnect.service.CompatibilityService;
import com.sangconnect.service.AlertService;
import com.sangconnect.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "bank/sos", layout = MainLayout.class)
@PageTitle("Alerte SOS | SangConnect")
public class SosAlertView extends VerticalLayout {

    private final AlertService alertService;
    private final CompatibilityService compatibilityService;
    private final BloodBankService bankService;
    private BloodBank bank;
    private BloodGroup selectedGroup = BloodGroup.O_NEG;
    private final Span info = new Span();

    public SosAlertView(AlertService alertService, CompatibilityService compatibilityService, BloodBankService bankService) {
        this.alertService = alertService;
        this.compatibilityService = compatibilityService;
        this.bankService = bankService;
        this.bank = bankService.findAllSortedByDistance().get(0);

        add(new H1("Alerte SOS donneurs"));
        add(new Paragraph("Sélectionnez un groupe en tension. SangConnect notifie automatiquement les " +
                "donneurs compatibles à proximité (push + SMS)."));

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

        Button launch = new Button("🚨 Déclencher l'alerte maintenant", e -> launch());
        add(launch);

        refresh();
    }

    private void refresh() {
        bank = bankService.findById(bank.getId());
        int stock = bank.quantityOf(selectedGroup);
        int notified = compatibilityService.estimateNotifiedCount(selectedGroup);
        info.setText(stock + " poches en stock · ≈ " + notified + " donneurs compatibles seront notifiés.");
    }

    private void launch() {
        Alert alert = alertService.launchSos(bank, selectedGroup);
        if (alert == null) {
            Notification.show("Une alerte est déjà active pour ce groupe.");
        } else {
            Notification.show("Alerte " + selectedGroup.getLabel() + " envoyée à ≈ " + alert.getNotifiedCount() + " donneurs.");
        }
    }
}
