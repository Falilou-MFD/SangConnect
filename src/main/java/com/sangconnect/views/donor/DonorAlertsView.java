package com.sangconnect.views.donor;

import com.sangconnect.config.CurrentUser;
import com.sangconnect.entity.Alert;
import com.sangconnect.entity.Donor;
import com.sangconnect.service.AlertService;
import com.sangconnect.views.MainLayout;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

import java.util.List;

@Route(value = "donor/alerts", layout = MainLayout.class)
@PageTitle("Alertes SOS | SangConnect")
@RolesAllowed("DONOR")
public class DonorAlertsView extends VerticalLayout {

    private final AlertService alertService;
    private final Div grid = new Div();
    private Donor donor;

    public DonorAlertsView(AlertService alertService, CurrentUser currentUser) {
        this.alertService = alertService;
        this.donor = currentUser.get().map(u -> u.getDonor()).orElse(null);
        if (donor == null) {
            add(new Paragraph("Aucune fiche donneur associée à ce compte."));
            return;
        }

        add(new H1("Appels au don"));
        if (donor.getBloodGroup() == null) {
            add(new Paragraph("Votre groupe sanguin n'est pas encore renseigné - complétez votre profil pour " +
                    "recevoir les alertes compatibles avec votre groupe."));
        } else {
            add(new Paragraph("Vous êtes " + donor.getBloodGroup().getLabel()
                    + ". Vous recevez en priorité les alertes compatibles avec votre groupe."));
        }

        // Grille responsive (3-4 cartes par ligne selon la largeur d'écran) plutôt qu'une liste
        // empilée verticalement - beaucoup plus efficace sur grand écran.
        grid.getStyle().set("display", "grid")
                .set("grid-template-columns", "repeat(auto-fill, minmax(260px, 1fr))")
                .set("gap", "12px").set("width", "100%");
        add(grid);
        refresh();
    }

    private void refresh() {
        grid.removeAll();
        if (donor.getBloodGroup() == null) {
            return;
        }
        List<Alert> compatible = alertService.activeAlertsCompatibleWith(donor.getBloodGroup());
        if (compatible.isEmpty()) {
            grid.add(new Paragraph("Aucune alerte compatible pour le moment. Merci de votre disponibilité 🙏"));
            return;
        }
        compatible.forEach(a -> grid.add(alertCard(a)));
    }

    private Component alertCard(Alert a) {
        Div card = new Div();
        card.getStyle().set("border", "1px solid var(--lumo-contrast-20pct)")
                .set("border-radius", "12px").set("padding", "14px");

        Span title = new Span(a.getBloodGroup().getLabel() + " · " + a.getBank().getName() + " · " + a.getUrgency());
        title.getStyle().set("font-weight", "700").set("display", "block");

        Span meta = new Span(a.getNotifiedCount() + " donneurs notifiés · " + a.getResponders() + " en route");
        meta.getStyle().set("color", "var(--lumo-secondary-text-color)").set("font-size", "0.85rem").set("display", "block").set("margin-bottom", "8px");

        Button respond = new Button("🩸 Je réponds", e -> {
            alertService.respond(a.getId());
            Notification.show("Merci ! La banque a été prévenue de votre venue.");
            refresh();
        });

        card.add(title, meta, respond);
        return card;
    }
}
