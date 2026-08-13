package com.sangconnect.views;

import com.sangconnect.service.RegistrationService;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.BeforeEnterEvent;
import com.vaadin.flow.router.BeforeEnterObserver;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;
import com.vaadin.flow.server.auth.AnonymousAllowed;

@Route("confirm")
@PageTitle("Confirmation de compte | SangConnect")
@AnonymousAllowed
public class ConfirmAccountView extends VerticalLayout implements BeforeEnterObserver {

    private final RegistrationService registrationService;

    public ConfirmAccountView(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @Override
    public void beforeEnter(BeforeEnterEvent event) {
        String token = event.getLocation().getQueryParameters()
                .getParameters().getOrDefault("token", java.util.List.of()).stream().findFirst().orElse(null);

        if (token == null) {
            add(new H1("Lien invalide"));
            add(new Paragraph("Aucun jeton de confirmation trouvé dans ce lien."));
            return;
        }

        boolean ok = registrationService.confirm(token);
        if (ok) {
            add(new H1("Compte activé ✅"));
            add(new Paragraph("Votre compte SangConnect est maintenant actif."));
        } else {
            add(new H1("Lien expiré ou invalide"));
            add(new Paragraph("Ce lien de confirmation n'est plus valable (48h de validité). Contactez le support si besoin."));
        }
        add(new RouterLink("Aller à la connexion", LoginView.class));
    }
}
