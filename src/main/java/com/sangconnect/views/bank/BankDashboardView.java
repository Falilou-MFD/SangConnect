package com.sangconnect.views.bank;

import com.sangconnect.entity.*;
import com.sangconnect.repository.MonthlyCollectionHistoryRepository;
import com.sangconnect.service.BloodBankService;
import com.sangconnect.service.SeasonalityService;
import com.sangconnect.service.SvgChartService;
import com.sangconnect.views.MainLayout;
import com.vaadin.flow.component.Html;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

/**
 * Dashboard restreint à UNE banque - pensé pour un compte "banque" qui ne doit voir que ses
 * propres chiffres, contrairement à AdminDashboardView qui agrège tout le réseau.
 *
 * LIMITE ASSUMÉE : la prévision de saisonnalité réutilise l'historique NATIONAL
 * (monthly_collection_history n'est pas encore ventilé par banque, il n'y a pas de vraies
 * données de collecte par établissement). Le bandeau le précise clairement plutôt que de
 * laisser croire à une prévision propre à la banque. Idem pour le lien compte<->banque : tant
 * que la connexion spécifique par banque n'existe pas, n'importe quel compte "banque" peut
 * choisir n'importe quelle banque dans le sélecteur ci-dessous.
 */
@Route(value = "bank/dashboard", layout = MainLayout.class)
@PageTitle("Dashboard banque | SangConnect")
@RolesAllowed("BANK")
public class BankDashboardView extends VerticalLayout {

    private final BloodBankService bankService;
    private final SvgChartService chartService;
    private final SeasonalityService seasonalityService;
    private final Div content = new Div();
    private BloodBank bank;

    public BankDashboardView(BloodBankService bankService, SvgChartService chartService,
                              SeasonalityService seasonalityService) {
        this.bankService = bankService;
        this.chartService = chartService;
        this.seasonalityService = seasonalityService;
        this.bank = bankService.findAllSortedByDistance().get(0);

        add(new H1("Dashboard de ma banque"));

        ComboBox<BloodBank> bankPicker = new ComboBox<>("Banque");
        bankPicker.setItems(bankService.findAllSortedByDistance());
        bankPicker.setItemLabelGenerator(BloodBank::getName);
        bankPicker.setValue(bank);
        bankPicker.addValueChangeListener(e -> { if (e.getValue() != null) { bank = e.getValue(); refresh(); } });
        add(bankPicker);
        add(new Paragraph("⚠️ En attendant la connexion compte↔banque, n'importe quel compte \"banque\" " +
                "peut choisir n'importe quelle banque ici — à verrouiller plus tard."));

        add(content);
        refresh();
    }

    private void refresh() {
        content.removeAll();

        SeasonalityService.Prediction prediction = seasonalityService.predictNextDip();
        if (prediction != null) {
            content.add(seasonalBanner(prediction));
        }

        int total = bankService.totalPoches(bank);
        StockLevel worst = bankService.worstLevel(bank);
        long expiring = bankService.expiringSoon(7).stream()
                .filter(b -> b.getBank().getId().equals(bank.getId())).count();

        HorizontalLayout stats = new HorizontalLayout(
                statCard(String.valueOf(total), "Poches disponibles (tous produits, " + bank.getName() + ")"),
                statCard(worst.name(), "Niveau CGR de la banque"),
                statCard(String.valueOf(expiring), "Lots expirant sous 7 jours")
        );
        content.add(stats);

        content.add(new H3("Stock CGR par groupe - " + bank.getName()));
        List<String> groupLabels = Arrays.stream(BloodGroup.values()).map(BloodGroup::getLabel).toList();
        List<Integer> groupValues = Arrays.stream(BloodGroup.values())
                .map(g -> bankService.quantityOf(bank, g, ProductType.CGR)).toList();
        content.add(new Html("<div>" + chartService.barChart(groupLabels, groupValues, "#B11226", 560, 220) + "</div>"));

        content.add(new H3("Répartition par produit"));
        Grid<ProductType> productGrid = new Grid<>(ProductType.class, false);
        productGrid.addColumn(ProductType::getLabel).setHeader("Produit");
        productGrid.addColumn(ProductType::getShelfLifeDays).setHeader("Durée de vie (jours)");
        productGrid.addColumn(p -> bankService.totalOf(bank, p)).setHeader("Poches disponibles");
        productGrid.setItems(ProductType.values());
        productGrid.setAllRowsVisible(true);
        content.add(productGrid);

        content.add(new H3("Lots proches de péremption (7 jours)"));
        Grid<StockBatch> expiringGrid = new Grid<>(StockBatch.class, false);
        expiringGrid.addColumn(b -> b.getBloodGroup().getLabel()).setHeader("Groupe");
        expiringGrid.addColumn(b -> b.getProductType().getLabel()).setHeader("Produit");
        expiringGrid.addColumn(StockBatch::getQuantity).setHeader("Quantité");
        expiringGrid.addColumn(b -> b.getExpiresAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).setHeader("DLC");
        expiringGrid.setItems(bankService.expiringSoon(7).stream()
                .filter(b -> b.getBank().getId().equals(bank.getId())).toList());
        expiringGrid.setAllRowsVisible(true);
        content.add(expiringGrid);
    }

    private Div seasonalBanner(SeasonalityService.Prediction p) {
        Div banner = new Div();
        boolean urgent = p.daysUntil() <= 45;
        banner.getStyle()
                .set("background", urgent ? "var(--lumo-error-color-10pct)" : "var(--lumo-contrast-5pct)")
                .set("border-left", "4px solid " + (urgent ? "var(--lumo-error-color)" : "var(--lumo-contrast-30pct)"))
                .set("border-radius", "8px").set("padding", "14px 18px").set("margin-bottom", "12px");

        String monthName = seasonalityService.monthLabel(p.weakestMonth());
        Span title = new Span((urgent ? "⚠️ " : "ℹ️ ") + "Tendance nationale : prochaine rupture massive prévue dans " + p.daysUntil() + " jours");
        title.getStyle().set("font-weight", "700").set("display", "block");

        Span detail = new Span("Historiquement, " + monthName + " est un mois de tension au niveau national. " +
                "Cette prévision n'est pas encore spécifique à " + bank.getName() + " (pas d'historique de collecte par banque pour l'instant).");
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
