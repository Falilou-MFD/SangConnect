package com.sangconnect.views.donor;

import com.sangconnect.entity.Donor;
import com.sangconnect.repository.DonorRepository;
import com.sangconnect.views.MainLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Route(value = "donor", layout = MainLayout.class)
@PageTitle("Mon profil | SangConnect")
public class DonorProfileView extends VerticalLayout {

    // NB: pas d'authentification dans ce prototype -> on prend le 1er donneur en base.
    // A remplacer par l'utilisateur connecté (Spring Security) en production.
    public DonorProfileView(DonorRepository donorRepository) {
        List<Donor> donors = donorRepository.findAll();
        if (donors.isEmpty()) {
            add(new Paragraph("Aucun donneur enregistré."));
            return;
        }
        Donor d = donors.get(0);

        add(new H1("Bonjour, " + d.getName()));
        add(new Span(d.getZone() + " · " + d.getTotalDonations() + " dons · Groupe " + d.getBloodGroup().getLabel()));

        LocalDate nextEligible = d.getLastDonation().plusDays(56);
        boolean eligibleNow = !nextEligible.isAfter(LocalDate.now());
        long daysLeft = LocalDate.now().until(nextEligible).getDays();

        String msg = eligibleNow
                ? "Vous pouvez donner dès maintenant"
                : "Prochain don possible dans " + Math.max(daysLeft, 0) + " jours";
        add(new Paragraph(msg + " (dernier don le "
                + d.getLastDonation().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + ")"));

        if (d.getBloodGroup().getLabel().equals("O-")) add(new Paragraph("🌍 Donneur universel"));
        if (d.getTotalDonations() >= 5) add(new Paragraph("🏅 Sauveur ×" + d.getTotalDonations()));
    }
}
