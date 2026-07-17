package com.sangconnect.views.admin;

import com.sangconnect.entity.Alert;
import com.sangconnect.entity.BloodBank;
import com.sangconnect.entity.BloodGroup;
import com.sangconnect.service.AlertService;
import com.sangconnect.service.BloodBankService;
import com.sangconnect.views.MainLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "admin", layout = MainLayout.class)
@PageTitle("Vue nationale | SangConnect")
public class AdminDashboardView extends VerticalLayout {

    private static final int ANNUAL_NEED = 180000;
    private static final int COLLECTED = 136347; // à terme: calculer depuis un historique des dons réel

    public AdminDashboardView(BloodBankService bankService, AlertService alertService) {
        add(new H1("Vue d'ensemble"));

        int total = bankService.nationalTotal();
        int gapPct = Math.round((1 - (float) COLLECTED / ANNUAL_NEED) * 100);
        long criticalBanks = bankService.criticalBankCount();

        HorizontalLayout stats = new HorizontalLayout(
                statCard(String.valueOf(total), "Poches disponibles (réseau)"),
                statCard(gapPct + "%", "Déficit national annuel (objectif OMS : 180 000/an)"),
                statCard(String.valueOf(criticalBanks), "Banques en état critique")
        );
        add(stats);

        add(new H3("Stock national par groupe"));
        Grid<BloodGroup> groupGrid = new Grid<>(BloodGroup.class, false);
        groupGrid.addColumn(BloodGroup::getLabel).setHeader("Groupe");
        groupGrid.addColumn(g -> bankService.nationalStockFor(g)).setHeader("Poches");
        groupGrid.setItems(BloodGroup.values());
        groupGrid.setAllRowsVisible(true);
        add(groupGrid);

        add(new H3("Alertes actives"));
        Grid<Alert> alertGrid = new Grid<>(Alert.class, false);
        alertGrid.addColumn(a -> a.getBloodGroup().getLabel()).setHeader("Groupe");
        alertGrid.addColumn(a -> a.getBank().getName()).setHeader("Banque");
        alertGrid.addColumn(Alert::getUrgency).setHeader("Urgence");
        alertGrid.addColumn(Alert::getResponders).setHeader("Répondants");
        alertGrid.addColumn(Alert::getNotifiedCount).setHeader("Notifiés");
        alertGrid.setItems(alertService.activeAlerts());
        alertGrid.setAllRowsVisible(true);
        add(alertGrid);

        add(new H3("Banques du réseau"));
        Grid<BloodBank> bankGrid = new Grid<>(BloodBank.class, false);
        bankGrid.addColumn(BloodBank::getName).setHeader("Banque");
        bankGrid.addColumn(BloodBank::getZone).setHeader("Zone");
        bankGrid.addColumn(BloodBank::totalPoches).setHeader("Total poches");
        bankGrid.addColumn(b -> bankService.worstLevel(b)).setHeader("Niveau");
        bankGrid.setItems(bankService.findAllSortedByDistance());
        bankGrid.setAllRowsVisible(true);
        add(bankGrid);
    }

    private Div statCard(String number, String label) {
        Div card = new Div();
        card.getStyle().set("border", "1px solid var(--lumo-contrast-20pct)")
                .set("border-radius", "12px").set("padding", "16px").set("min-width", "180px");
        Span n = new Span(number);
        n.getStyle().set("font-size", "1.8rem").set("font-weight", "700").set("display", "block");
        Span l = new Span(label);
        l.getStyle().set("color", "var(--lumo-secondary-text-color)").set("font-size", "0.8rem");
        card.add(n, l);
        return card;
    }
}
