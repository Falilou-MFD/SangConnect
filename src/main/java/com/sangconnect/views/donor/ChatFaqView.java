package com.sangconnect.views.donor;

import com.sangconnect.views.MainLayout;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import jakarta.annotation.security.RolesAllowed;

/**
 * Placeholder volontaire - la vraie fonctionnalité (chatbot RAG ou fine-tuné répondant aux
 * questions sur le don de sang) n'est pas encore implémentée. Cette page existe pour que
 * l'emplacement soit visible et clairement identifié comme "à venir", pas pour simuler un
 * chatbot qui n'existe pas.
 */
@Route(value = "donor/faq", layout = MainLayout.class)
@PageTitle("Chat / FAQ | SangConnect")
@RolesAllowed("DONOR")
public class ChatFaqView extends VerticalLayout {

    public ChatFaqView() {
        setAlignItems(Alignment.CENTER);
        setJustifyContentMode(JustifyContentMode.CENTER);
        setSizeFull();

        Div icon = new Div();
        icon.setText("🚧");
        icon.getStyle().set("font-size", "3rem").set("text-align", "center");

        H1 title = new H1("Chat / FAQ");
        title.getStyle().set("text-align", "center");

        Span dots = new Span("Bientôt disponible");
        dots.getStyle().set("font-weight", "700").set("font-size", "1.2rem")
                .set("display", "block").set("text-align", "center").set("color", "var(--lumo-primary-color)");

        Paragraph desc = new Paragraph("Un assistant pourra bientôt répondre à vos questions sur le don du sang " +
                "(éligibilité, médicaments, préparation...).");
        desc.getStyle().set("text-align", "center").set("color", "var(--lumo-secondary-text-color)")
                .set("max-width", "420px");

        VerticalLayout content = new VerticalLayout(icon, title, dots, desc);
        content.setAlignItems(Alignment.CENTER);
        add(content);
    }
}
