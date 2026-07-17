package com.sangconnect.views.pub;

import com.sangconnect.entity.BloodBank;
import com.sangconnect.entity.BloodGroup;
import com.sangconnect.service.BloodBankService;
import com.sangconnect.service.CompatibilityService;
import com.sangconnect.views.MainLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Disponibilité | SangConnect")
public class AvailabilityView extends VerticalLayout {

    private final BloodBankService bankService;
    private final CompatibilityService compatibilityService;
    private final Grid<BloodBank> grid = new Grid<>(BloodBank.class, false);
    private BloodGroup selected = BloodGroup.O_NEG;

    public AvailabilityView(BloodBankService bankService, CompatibilityService compatibilityService) {
        this.bankService = bankService;
        this.compatibilityService = compatibilityService;

        add(new H1("Quel groupe cherchez-vous ?"));
        add(new Paragraph("Sélectionnez un groupe sanguin pour voir, en temps réel, les banques qui en disposent, triées par proximité."));

        RadioButtonGroup<BloodGroup> groupPicker = new RadioButtonGroup<>();
        groupPicker.setItems(BloodGroup.values());
        groupPicker.setItemLabelGenerator(BloodGroup::getLabel);
        groupPicker.setValue(selected);
        groupPicker.addValueChangeListener(e -> {
            selected = e.getValue();
            refresh();
        });
        add(groupPicker);

        grid.addColumn(BloodBank::getName).setHeader("Banque").setAutoWidth(true);
        grid.addColumn(BloodBank::getZone).setHeader("Zone");
        grid.addColumn(b -> b.getDistanceKm() + " km").setHeader("Distance");
        grid.addColumn(b -> b.quantityOf(selected)).setHeader("Poches disponibles");
        grid.setAllRowsVisible(true);
        add(new H3("Banques disponibles"), grid);

        refresh();
    }

    private void refresh() {
        grid.setItems(bankService.withGroupAvailable(selected));
    }
}
