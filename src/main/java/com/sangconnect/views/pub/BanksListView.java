package com.sangconnect.views.pub;

import com.sangconnect.entity.BloodBank;
import com.sangconnect.service.BloodBankService;
import com.sangconnect.views.MainLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "banks", layout = MainLayout.class)
@PageTitle("Banques | SangConnect")
public class BanksListView extends VerticalLayout {

    public BanksListView(BloodBankService bankService) {
        add(new H1(bankService.findAllSortedByDistance().size() + " banques connectées"));

        Grid<BloodBank> grid = new Grid<>(BloodBank.class, false);
        grid.addColumn(BloodBank::getName).setHeader("Banque").setAutoWidth(true);
        grid.addColumn(BloodBank::getType).setHeader("Type");
        grid.addColumn(BloodBank::getZone).setHeader("Zone");
        grid.addColumn(b -> b.getDistanceKm() + " km").setHeader("Distance");
        grid.addColumn(BloodBank::getPhone).setHeader("Téléphone");
        grid.addColumn(BloodBank::totalPoches).setHeader("Total poches");
        grid.addColumn(b -> bankService.worstLevel(b)).setHeader("Niveau");
        grid.setAllRowsVisible(true);
        grid.setItems(bankService.findAllSortedByDistance());
        add(grid);
    }
}
