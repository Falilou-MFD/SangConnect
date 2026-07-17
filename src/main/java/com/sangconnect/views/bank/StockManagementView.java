package com.sangconnect.views.bank;

import com.sangconnect.entity.BloodBank;
import com.sangconnect.entity.BloodGroup;
import com.sangconnect.entity.StockLevel;
import com.sangconnect.service.BloodBankService;
import com.sangconnect.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

@Route(value = "bank/stock", layout = MainLayout.class)
@PageTitle("Mes stocks | SangConnect")
public class StockManagementView extends VerticalLayout {

    private final BloodBankService bankService;
    private final Div rows = new Div();
    private BloodBank current;

    public StockManagementView(BloodBankService bankService) {
        this.bankService = bankService;

        add(new H1("Tableau de bord"));

        ComboBox<BloodBank> bankPicker = new ComboBox<>("Banque gérée");
        bankPicker.setItems(bankService.findAllSortedByDistance());
        bankPicker.setItemLabelGenerator(BloodBank::getName);
        current = bankService.findAllSortedByDistance().get(0);
        bankPicker.setValue(current);
        bankPicker.addValueChangeListener(e -> {
            if (e.getValue() != null) { current = e.getValue(); refresh(); }
        });
        add(bankPicker);

        add(new Paragraph("Ajustez les poches disponibles : chaque modification est instantanément visible " +
                "par le grand public et le CNTS national."));
        add(rows);
        refresh();
    }

    private void refresh() {
        rows.removeAll();
        // recharge la banque depuis la base pour avoir les stocks à jour après un adjust()
        current = bankService.findById(current.getId());
        for (BloodGroup g : BloodGroup.values()) {
            int qty = current.quantityOf(g);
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

            Button minus = new Button("–", e -> { adjust(g, -1); });
            Button plus = new Button("+", e -> { adjust(g, 1); });

            HorizontalLayout row = new HorizontalLayout(groupLabel, levelBadge, minus, qtySpan, plus);
            row.getStyle().set("align-items", "center").set("border-bottom", "1px solid var(--lumo-contrast-10pct)").set("padding", "8px 0");
            rows.add(row);
        }
    }

    private void adjust(BloodGroup g, int delta) {
        BloodBank updated = bankService.adjustStock(current.getId(), g, delta);
        current = updated;
        if (delta < 0 && StockLevel.of(updated.quantityOf(g)) == StockLevel.CRITIQUE) {
            Notification.show(g.getLabel() + " en niveau critique — pensez à lancer une alerte SOS.");
        }
        refresh();
    }
}
