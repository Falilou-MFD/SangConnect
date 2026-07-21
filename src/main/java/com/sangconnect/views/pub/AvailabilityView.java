package com.sangconnect.views.pub;

import com.sangconnect.entity.BloodBank;
import com.sangconnect.entity.BloodGroup;
import com.sangconnect.entity.ProductType;
import com.sangconnect.service.BloodBankService;
import com.sangconnect.views.MainLayout;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.radiobutton.RadioButtonGroup;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route(value = "", layout = MainLayout.class)
@PageTitle("Disponibilité | SangConnect")
@AnonymousAllowed
public class AvailabilityView extends VerticalLayout {

    private final BloodBankService bankService;
    private final Grid<BloodBank> grid = new Grid<>(BloodBank.class, false);
    private BloodGroup selectedGroup = BloodGroup.O_NEG;
    private ProductType selectedProduct = ProductType.CGR;

    public AvailabilityView(BloodBankService bankService) {
        this.bankService = bankService;

        add(new H1("Quel produit cherchez-vous ?"));
        add(new Paragraph("Sélectionnez un produit et un groupe sanguin pour voir, en temps réel, les banques qui en disposent, triées par proximité."));

        ComboBox<ProductType> productPicker = new ComboBox<>("Produit");
        productPicker.setItems(ProductType.values());
        productPicker.setItemLabelGenerator(ProductType::getLabel);
        productPicker.setValue(selectedProduct);
        productPicker.addValueChangeListener(e -> { if (e.getValue() != null) { selectedProduct = e.getValue(); refresh(); } });
        add(productPicker);

        RadioButtonGroup<BloodGroup> groupPicker = new RadioButtonGroup<>();
        groupPicker.setItems(BloodGroup.values());
        groupPicker.setItemLabelGenerator(BloodGroup::getLabel);
        groupPicker.setValue(selectedGroup);
        groupPicker.addValueChangeListener(e -> { selectedGroup = e.getValue(); refresh(); });
        add(groupPicker);

        grid.addColumn(BloodBank::getName).setHeader("Banque").setAutoWidth(true);
        grid.addColumn(BloodBank::getZone).setHeader("Zone");
        grid.addColumn(b -> b.getDistanceKm() + " km").setHeader("Distance");
        grid.addColumn(b -> bankService.quantityOf(b, selectedGroup, selectedProduct)).setHeader("Poches disponibles");
        grid.setAllRowsVisible(true);
        add(new H3("Banques disponibles"), grid);

        refresh();
    }

    private void refresh() {
        grid.setItems(bankService.withGroupAvailable(selectedGroup, selectedProduct));
    }
}
