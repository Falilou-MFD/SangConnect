package com.sangconnect.views.admin;

import com.sangconnect.entity.*;
import com.sangconnect.repository.MonthlyCollectionHistoryRepository;
import com.sangconnect.service.AlertService;
import com.sangconnect.service.BloodBankService;
import com.sangconnect.service.SeasonalityService;
import com.sangconnect.service.SvgChartService;
import com.sangconnect.views.MainLayout;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

@Route(value = "admin", layout = MainLayout.class)
@PageTitle("Vue nationale | SangConnect")
@RolesAllowed("ADMIN")
public class AdminDashboardView extends VerticalLayout {

    private static final int ANNUAL_NEED = 180000;
    private static final int COLLECTED = 136347; // à terme: calculer depuis un historique des dons réel

    public AdminDashboardView(BloodBankService bankService, AlertService alertService,
                               SeasonalityService seasonalityService, SvgChartService chartService,
                               MonthlyCollectionHistoryRepository historyRepository) {
        add(new H1("Vue d'ensemble"));

        // --- Bannière prédictive de saisonnalité ---
        SeasonalityService.Prediction prediction = seasonalityService.predictNextDip();
        if (prediction != null) {
            add(seasonalBanner(prediction, seasonalityService));
        }

        // --- Stats clés ---
        int total = bankService.nationalTotal(ProductType.CGR);
        int gapPct = Math.round((1 - (float) COLLECTED / ANNUAL_NEED) * 100);
        long criticalBanks = bankService.criticalBankCount();
        long expiringSoon = bankService.expiringSoon(7).size();

        HorizontalLayout stats = new HorizontalLayout(
                statCard(String.valueOf(total), "Poches CGR disponibles (réseau)"),
                statCard(gapPct + "%", "Déficit national annuel (objectif OMS : 180 000/an)"),
                statCard(String.valueOf(criticalBanks), "Banques en état critique"),
                statCard(String.valueOf(expiringSoon), "Lots expirant sous 7 jours (tous produits)")
        );
        add(stats);

        // --- Graphique : stock national par groupe (CGR) ---
        add(new H3("Stock national CGR par groupe"));
        List<String> groupLabels = Arrays.stream(BloodGroup.values()).map(BloodGroup::getLabel).toList();
        List<Integer> groupValues = Arrays.stream(BloodGroup.values())
                .map(g -> bankService.nationalStockFor(g, ProductType.CGR)).toList();
        add(new Html("<div>" + chartService.barChart(groupLabels, groupValues, "#B11226", 560, 220) + "</div>"));

        // --- Graphique : saisonnalité des collectes ---
        add(new H3("Tendance des collectes (historique, par mois)"));
        var history = historyRepository.findAllByOrderByYearAscMonthAsc();
        var last24 = history.size() > 24 ? history.subList(history.size() - 24, history.size()) : history;
        List<String> monthLabels = last24.stream().map(h -> h.getMonth() + "/" + (h.getYear() % 100)).toList();
        List<Integer> monthValues = last24.stream().map(h -> h.getTotalCollected()).toList();
        add(new com.vaadin.flow.component.html.Paragraph(
                "Les creux visibles ci-dessous, s'ils se répètent chaque année sur le même mois, alimentent la bannière prédictive ci-dessus."));
        add(new Html("<div>" + chartService.barChart(monthLabels, monthValues, "#BE7A0E", 720, 220) + "</div>"));

        // --- Répartition par produit ---
        add(new H3("Répartition nationale par produit"));
        Grid<ProductType> productGrid = new Grid<>(ProductType.class, false);
        productGrid.addColumn(ProductType::getLabel).setHeader("Produit");
        productGrid.addColumn(ProductType::getShelfLifeDays).setHeader("Durée de vie (jours)");
        productGrid.addColumn(p -> bankService.nationalTotal(p)).setHeader("Poches disponibles");
        productGrid.setItems(ProductType.values());
        productGrid.setAllRowsVisible(true);
        add(productGrid);

        // --- Lots proches de péremption ---
        add(new H3("Lots proches de péremption (7 jours)"));
        Grid<StockBatch> expiringGrid = new Grid<>(StockBatch.class, false);
        expiringGrid.addColumn(b -> b.getBank().getName()).setHeader("Banque");
        expiringGrid.addColumn(b -> b.getBloodGroup().getLabel()).setHeader("Groupe");
        expiringGrid.addColumn(b -> b.getProductType().getLabel()).setHeader("Produit");
        expiringGrid.addColumn(StockBatch::getQuantity).setHeader("Quantité");
        expiringGrid.addColumn(b -> b.getExpiresAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).setHeader("DLC");
        expiringGrid.setItems(bankService.expiringSoon(7));
        expiringGrid.setAllRowsVisible(true);
        add(expiringGrid);

        // --- Alertes actives ---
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

        // --- Banques du réseau ---
        add(new H3("Banques du réseau"));
        Grid<BloodBank> bankGrid = new Grid<>(BloodBank.class, false);
        bankGrid.addColumn(BloodBank::getName).setHeader("Banque");
        bankGrid.addColumn(BloodBank::getZone).setHeader("Zone");
        bankGrid.addColumn(b -> bankService.totalPoches(b)).setHeader("Total poches (tous produits)");
        bankGrid.addColumn(b -> bankService.worstLevel(b)).setHeader("Niveau CGR");
        bankGrid.setItems(bankService.findAllSortedByDistance());
        bankGrid.setAllRowsVisible(true);
        add(bankGrid);
    }

    private Div seasonalBanner(SeasonalityService.Prediction p, SeasonalityService seasonalityService) {
        Div banner = new Div();
        boolean urgent = p.daysUntil() <= 45;
        banner.getStyle()
                .set("background", urgent ? "var(--lumo-error-color-10pct)" : "var(--lumo-contrast-5pct)")
                .set("border-left", "4px solid " + (urgent ? "var(--lumo-error-color)" : "var(--lumo-contrast-30pct)"))
                .set("border-radius", "8px").set("padding", "14px 18px").set("margin-bottom", "12px");

        String monthName = seasonalityService.monthLabel(p.weakestMonth());
        Span title = new Span((urgent ? "⚠️ " : "ℹ️ ") + "Prochaine rupture massive prévue dans " + p.daysUntil() + " jours");
        title.getStyle().set("font-weight", "700").set("display", "block");

        Span detail = new Span("Historiquement, " + monthName + " est un mois de tension (collectes ~"
                + Math.round((1 - p.avgWeakest() / p.avgOverall()) * 100) + "% en dessous de la moyenne annuelle). "
                + "Si la tendance se confirme, une campagne de sensibilisation renforcée est recommandée avant cette échéance.");
        detail.getStyle().set("font-size", "0.9rem").set("color", "var(--lumo-secondary-text-color)");

        banner.add(title, detail);
        return banner;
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
