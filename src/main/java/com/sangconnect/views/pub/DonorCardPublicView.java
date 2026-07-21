package com.sangconnect.views.pub;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.server.auth.AnonymousAllowed;

/**
 * Page vers laquelle pointe le QR code de la carte donneur.
 * Volontairement vide pour l'instant - à terme : vérification publique du statut d'un donneur.
 */
@Route("card/:number")
@PageTitle("Carte donneur | SangConnect")
@AnonymousAllowed
public class DonorCardPublicView extends VerticalLayout {

    public DonorCardPublicView() {
        add(new H2("Carte donneur SangConnect"));
        add(new Paragraph("Cette page sera bientôt utilisée pour vérifier le statut d'un donneur. Rien à afficher pour le moment."));
    }
}
