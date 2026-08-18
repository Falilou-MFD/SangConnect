package com.sangconnect.views.admin;

import com.sangconnect.entity.BloodGroup;
import com.sangconnect.entity.Donor;
import com.sangconnect.repository.DonorRepository;
import com.sangconnect.service.AccountDeletionService;
import com.sangconnect.views.MainLayout;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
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
    private final ComboBox<BloodGroup> groupFilter = new ComboBox<>();
    private final IntegerField ageMin = new IntegerField();
    private final IntegerField ageMax = new IntegerField();

    public AdminDonorManagementView(DonorRepository donorRepository, AccountDeletionService deletionService) {
        this.donorRepository = donorRepository;
        this.deletionService = deletionService;

        add(new H1("Gestion des donneurs"));
        add(new Paragraph("La suppression d'un compte anonymise ses données personnelles " +
                "(nom, email, téléphone...) mais conserve l'identifiant et l'historique des dons " +
                "pour la traçabilité hémovigilance. Action irréversible."));

        search.setLabel("Nom, prénom, email, N° donneur");
        search.setClearButtonVisible(true);
        search.addValueChangeListener(e -> refresh());

        groupFilter.setLabel("Groupe sanguin");
        groupFilter.setItems(BloodGroup.values());
        groupFilter.setItemLabelGenerator(BloodGroup::getLabel);
        groupFilter.setClearButtonVisible(true);
        groupFilter.addValueChangeListener(e -> refresh());

        ageMin.setLabel("Âge min");
        ageMin.setWidth("100px");
        ageMin.addValueChangeListener(e -> refresh());
        ageMax.setLabel("Âge max");
        ageMax.setWidth("100px");
        ageMax.addValueChangeListener(e -> refresh());

        add(new HorizontalLayout(search, groupFilter, ageMin, ageMax));

        grid.addColumn(Donor::getId).setHeader("ID").setWidth("70px").setFlexGrow(0);
        grid.addColumn(Donor::getFirstName).setHeader("Prénom");
        grid.addColumn(Donor::getLastName).setHeader("Nom");
        grid.addColumn(d -> d.getEmail() == null ? "-" : d.getEmail()).setHeader("Email");
        grid.addColumn(d -> d.getBloodGroup() == null ? "-" : d.getBloodGroup().getLabel()).setHeader("Groupe");
        grid.addColumn(d -> d.getAge() == null ? "-" : d.getAge()).setHeader("Âge");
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
        grid.setItems(donorRepository.findAllByOrderByIdAsc().stream()
                .filter(d -> q.isBlank()
                        || safe(d.getFirstName()).contains(q) || safe(d.getLastName()).contains(q)
                        || safe(d.getEmail()).contains(q) || safe(d.getDonorNumber()).contains(q))
                .filter(d -> groupFilter.getValue() == null || groupFilter.getValue() == d.getBloodGroup())
                .filter(d -> ageMin.getValue() == null || (d.getAge() != null && d.getAge() >= ageMin.getValue()))
                .filter(d -> ageMax.getValue() == null || (d.getAge() != null && d.getAge() <= ageMax.getValue()))
                .toList());
    }

    private String safe(String s) { return s == null ? "" : s.toLowerCase(); }
}
