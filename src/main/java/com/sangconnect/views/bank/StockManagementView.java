package com.sangconnect.views.bank;

import com.sangconnect.entity.*;
import com.sangconnect.service.BloodBankService;
import com.sangconnect.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Route(value = "bank/stock", layout = MainLayout.class)
@PageTitle("Mes stocks | SangConnect")
@RolesAllowed("BANK")
public class StockManagementView extends VerticalLayout {

    private final BloodBankService bankService;
    private final Div rows = new Div();
    private final Grid<StockBatch> batchGrid = new Grid<>(StockBatch.class, false);
    private BloodBank current;
    private ProductType selectedProduct = ProductType.CGR;

    public StockManagementView(BloodBankService bankService) {
        this.bankService = bankService;

        add(new H1("Tableau de bord"));

        ComboBox<BloodBank> bankPicker = new ComboBox<>("Banque gérée");
        bankPicker.setItems(bankService.findAllSortedByDistance());
        bankPicker.setItemLabelGenerator(BloodBank::getName);
        current = bankService.findAllSortedByDistance().get(0);
        bankPicker.setValue(current);
        bankPicker.addValueChangeListener(e -> { if (e.getValue() != null) { current = e.getValue(); refresh(); } });

        ComboBox<ProductType> productPicker = new ComboBox<>("Produit");
        productPicker.setItems(ProductType.values());
        productPicker.setItemLabelGenerator(ProductType::getLabel);
        productPicker.setValue(selectedProduct);
        productPicker.addValueChangeListener(e -> { if (e.getValue() != null) { selectedProduct = e.getValue(); refresh(); } });

        add(new HorizontalLayout(bankPicker, productPicker));
        add(new Paragraph("Chaque réception crée un nouveau lot daté (DLC calculée automatiquement selon le produit). " +
                "Chaque sortie consomme en priorité les lots qui expirent le plus tôt (FEFO)."));
        add(rows);

        add(new H3("Lots actifs (triés par péremption)"));
        batchGrid.addColumn(b -> b.getBloodGroup().getLabel()).setHeader("Groupe");
        batchGrid.addColumn(b -> b.getProductType().getLabel()).setHeader("Produit");
        batchGrid.addColumn(StockBatch::getQuantity).setHeader("Quantité");
        batchGrid.addColumn(b -> b.getCollectedAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).setHeader("Collecté le");
        batchGrid.addColumn(b -> b.getExpiresAt().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).setHeader("DLC");
        batchGrid.setAllRowsVisible(true);
        add(batchGrid);

        refresh();
    }

    private void refresh() {
        rows.removeAll();
        for (BloodGroup g : BloodGroup.values()) {
            int qty = bankService.quantityOf(current, g, selectedProduct);
            StockLevel level = StockLevel.of(qty);

            Span groupLabel = new Span(g.getLabel());
            groupLabel.getStyle().set("font-weight", "700").set("width", "48px").set("display", "inline-block");

            Span levelBadge = new Span(level.name());
            levelBadge.getStyle().set("color", switch (level) {
                case CRITIQUE -> "var(--lumo-error-color)";
                case FAIBLE -> "var(--lumo-warning-color)";
                case SUFFISANT -> "var(--lumo-success-color)";
            }).set("font-weight", "600").set("width", "100px").set("display", "inline-block");

            Span qtySpan = new Span(String.valueOf(qty));
            qtySpan.getStyle().set("font-weight", "700").set("width", "34px").set("display", "inline-block").set("text-align", "center");

            Button minus = new Button("–", e -> adjust(g, -1));
            Button plus = new Button("+", e -> adjust(g, 1));

            HorizontalLayout row = new HorizontalLayout(groupLabel, levelBadge, minus, qtySpan, plus);
            row.getStyle().set("align-items", "center").set("border-bottom", "1px solid var(--lumo-contrast-10pct)").set("padding", "8px 0");
            rows.add(row);
        }
        batchGrid.setItems(bankService.expiringSoon(3650).stream()
                .filter(b -> b.getBank().getId().equals(current.getId())).toList());
    }

    private void adjust(BloodGroup g, int delta) {
        if (delta > 0) {
            bankService.receiveBatch(current.getId(), g, selectedProduct, 1, LocalDate.now());
        } else {
            bankService.consume(current.getId(), g, selectedProduct, 1);
        }
        if (StockLevel.of(bankService.quantityOf(current, g, selectedProduct)) == StockLevel.CRITIQUE) {
            Notification.show(g.getLabel() + " (" + selectedProduct.getLabel() + ") en niveau critique — pensez à lancer une alerte SOS.");
        }
        refresh();
    }
}
