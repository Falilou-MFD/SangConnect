package com.sangconnect.views.admin;

import com.sangconnect.entity.Donor;
import com.sangconnect.repository.DonorRepository;
import com.sangconnect.service.AccountDeletionService;
import com.sangconnect.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

@Route(value = "admin/donors", layout = MainLayout.class)
@PageTitle("Donneurs | SangConnect")
@RolesAllowed("ADMIN")
public class AdminDonorManagementView extends VerticalLayout {

    private final DonorRepository donorRepository;
    private final AccountDeletionService deletionService;
    private final Grid<Donor> grid = new Grid<>(Donor.class, false);
    private final TextField search = new TextField();

    public AdminDonorManagementView(DonorRepository donorRepository, AccountDeletionService deletionService) {
        this.donorRepository = donorRepository;
        this.deletionService = deletionService;

        add(new H1("Gestion des donneurs"));
        add(new Paragraph("La suppression d'un compte anonymise ses données personnelles " +
                "(nom, email, téléphone...) mais conserve l'identifiant et l'historique des dons " +
                "pour la traçabilité hémovigilance. Action irréversible."));

        search.setPlaceholder("Filtrer par nom...");
        search.setClearButtonVisible(true);
        search.addValueChangeListener(e -> refresh());
        add(search);

        grid.addColumn(Donor::getId).setHeader("ID").setWidth("70px").setFlexGrow(0);
        grid.addColumn(Donor::getName).setHeader("Nom");
        grid.addColumn(d -> d.getEmail() == null ? "-" : d.getEmail()).setHeader("Email");
        grid.addColumn(d -> d.getBloodGroup() == null ? "-" : d.getBloodGroup().getLabel()).setHeader("Groupe");
        grid.addColumn(d -> d.getDonorNumber() == null ? "-" : d.getDonorNumber()).setHeader("N° donneur");
        grid.addColumn(d -> d.isDeleted() ? "Anonymisé" : "Actif").setHeader("Statut");
        grid.addComponentColumn(this::actionsFor).setHeader("Actions");
        grid.setAllRowsVisible(true);
        add(grid);

        refresh();
    }

    private HorizontalLayout actionsFor(Donor donor) {
        HorizontalLayout actions = new HorizontalLayout();
        if (!donor.isDeleted()) {
            Button delete = new Button("🗑️ Supprimer (anonymiser)", e -> confirmDelete(donor));
            delete.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_SMALL);
            actions.add(delete);
        }
        return actions;
    }

    /**
     * Confirmation bloquante volontairement distincte d'AppPopup : une popup qui se referme
     * seule au bout de 10s ne convient pas pour une action irréversible - ici on veut que la
     * personne reste devant tant qu'elle n'a pas choisi explicitement.
     */
    private void confirmDelete(Donor donor) {
        Dialog dialog = new Dialog();
        dialog.setCloseOnEsc(true);
        dialog.setCloseOnOutsideClick(true);
        dialog.setHeaderTitle("Confirmer la suppression");

        Span warning = new Span("⚠️ Cette action est irréversible. Les données personnelles de \"" +
                donor.getName() + "\" (nom, email, téléphone, adresse) seront définitivement " +
                "remplacées. Son historique de dons est conservé, anonymisé.");
        warning.getStyle().set("display", "block").set("max-width", "360px");

        Button cancel = new Button("Annuler", e -> dialog.close());
        Button confirm = new Button("Confirmer la suppression", e -> {
            deletionService.anonymizeDonor(donor.getId());
            dialog.close();
            Notification.show("Compte anonymisé.");
            refresh();
        });
        confirm.addThemeVariants(ButtonVariant.LUMO_ERROR, ButtonVariant.LUMO_PRIMARY);

        dialog.add(new VerticalLayout(warning, new HorizontalLayout(cancel, confirm)));
        dialog.open();
    }

    private void refresh() {
        String q = search.getValue() == null ? "" : search.getValue().trim().toLowerCase();
        grid.setItems(donorRepository.findAllByOrderByNameAsc().stream()
                .filter(d -> q.isBlank() || d.getName().toLowerCase().contains(q))
                .toList());
    }
}
