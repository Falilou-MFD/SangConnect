package com.sangconnect.views.pub;

import com.sangconnect.entity.ProductType;
import com.sangconnect.views.MainLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.*;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route(value = "info", layout = MainLayout.class)
@PageTitle("Comprendre le don | SangConnect")
@AnonymousAllowed
public class InfoView extends VerticalLayout {

    private static final int ANNUAL_NEED = 180000;
    private static final int COLLECTED = 136347;

    public InfoView() {
        add(new H1("Comprendre le don de sang"));

        section("Pourquoi donner ? Qui en profite ?",
                "Le sang ne se fabrique pas en laboratoire — il ne peut venir que d'un don. Chaque poche " +
                "peut servir à des accidentés de la route, des femmes lors d'un accouchement difficile, des " +
                "patients en chirurgie, des personnes atteintes de cancer sous chimiothérapie, ou des enfants " +
                "souffrant de drépanocytose ou d'anémie sévère. Un seul don peut être fractionné en plusieurs " +
                "produits et donc aider plusieurs personnes différentes.");

        section("À quelle fréquence donner ?",
                "Au Sénégal : tous les 3 mois pour les hommes, tous les 4 mois pour les femmes " +
                "(l'écart s'explique par les réserves de fer, généralement plus sollicitées chez la femme).");

        add(new H3("Le parcours du don (environ 30 minutes au total)"));
        add(timeline());

        section("La situation du déficit au Sénégal",
                "Besoin national estimé à " + ANNUAL_NEED + " poches par an. Environ " + COLLECTED +
                " sont collectées aujourd'hui, soit un déficit d'environ " +
                Math.round((1 - (float) COLLECTED / ANNUAL_NEED) * 100) +
                "%. Ce déficit se creuse encore davantage à certaines périodes de l'année " +
                "(voir la vue nationale pour le détail de cette saisonnalité).");

        add(new H3("Les produits extraits de votre don — jusqu'à 3 vies sauvées"));
        add(new Paragraph("Une seule poche de sang total est séparée en plusieurs produits, chacun avec sa " +
                "propre durée de vie et ses propres conditions de conservation :"));
        Grid<ProductType> productGrid = new Grid<>(ProductType.class, false);
        productGrid.addColumn(ProductType::getLabel).setHeader("Produit");
        productGrid.addColumn(ProductType::getShelfLifeDays).setHeader("Durée de vie (jours)");
        productGrid.addColumn(ProductType::getStorageCondition).setHeader("Conservation");
        productGrid.setItems(ProductType.values());
        productGrid.setAllRowsVisible(true);
        add(productGrid);

        section("Les tests réalisés sur votre don",
                "Chaque don est systématiquement analysé : groupe sanguin et rhésus (GsRH), taux " +
                "d'hémoglobine, dépistage des hépatites et du VIH. Ces tests protègent à la fois le donneur " +
                "(qui est informé en cas d'anomalie) et le receveur.");

        section("Quand voir mes résultats ?",
                "Les résultats détaillés sont disponibles environ 2 semaines après le don. Une fois publiés, " +
                "ils sont consultables (PDF) depuis votre profil donneur, protégés par votre mot de passe ou " +
                "un code de vérification.");
    }

    private void section(String title, String text) {
        add(new H3(title));
        add(new Paragraph(text));
    }

    private HorizontalLayout timeline() {
        HorizontalLayout row = new HorizontalLayout(
                step("1", "Consultation médicale", "5 min"),
                step("2", "Entretien confidentiel", "5 min"),
                step("3", "Le don", "15 min"),
                step("4", "Collation", "≤ 10 min")
        );
        row.setWidthFull();
        return row;
    }

    private Div step(String number, String label, String duration) {
        Div box = new Div();
        box.getStyle().set("border", "1px solid var(--lumo-contrast-20pct)").set("border-radius", "10px")
                .set("padding", "12px").set("flex", "1").set("text-align", "center");
        Span num = new Span(number);
        num.getStyle().set("font-weight", "700").set("font-size", "1.4rem").set("color", "var(--lumo-primary-color)")
                .set("display", "block");
        Span lbl = new Span(label);
        lbl.getStyle().set("font-weight", "600").set("display", "block").set("margin", "4px 0");
        Span dur = new Span(duration);
        dur.getStyle().set("color", "var(--lumo-secondary-text-color)").set("font-size", "0.85rem");
        box.add(num, lbl, dur);
        return box;
    }
}
