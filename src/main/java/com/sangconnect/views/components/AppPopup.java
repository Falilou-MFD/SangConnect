package com.sangconnect.views.components;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.dialog.Dialog;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H3;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;

/**
 * Popup de notification réutilisable, dans l'esprit du cahier des charges :
 * - Centré, fond assombri + flouté (voir la règle CSS ::part(backdrop) dans styles.css).
 * - Fermeture par bouton "Fermer", clic sur l'overlay, ou touche Echap (comportements natifs
 *   de vaadin-dialog, rien à recoder à la main).
 * - Jauge de progression 10s qui se vide, colorée selon la sévérité (vert/orange/rouge).
 * - Auto-fermeture à la fin des 10s.
 *
 * Le cahier des charges d'origine parlait de HTML/CSS/JS ou React/Vue ; ce projet est en Vaadin
 * Flow (Java côté serveur), donc ce Dialog en est l'équivalent direct dans notre stack.
 *
 * Usage : AppPopup.warning("Titre", "Message").show();
 */
public class AppPopup extends Dialog {

    public enum Severity { SUCCESS, WARNING, ERROR }

    private AppPopup(Severity severity, String title, String message) {
        setModal(true);
        setCloseOnEsc(true);
        setCloseOnOutsideClick(true);
        setDraggable(false);
        setResizable(false);
        addClassName("app-popup");

        String color = switch (severity) {
            case SUCCESS -> "var(--lumo-success-color)";
            case WARNING -> "var(--lumo-warning-color)";
            case ERROR -> "var(--lumo-error-color)";
        };
        String icon = switch (severity) {
            case SUCCESS -> "✅";
            case WARNING -> "⚠️";
            case ERROR -> "❌";
        };

        Span iconSpan = new Span(icon);
        iconSpan.getStyle().set("font-size", "2.5rem").set("display", "block").set("text-align", "center");

        H3 titleEl = new H3(title);
        titleEl.getStyle().set("text-align", "center").set("margin", "8px 0");

        Paragraph messageEl = new Paragraph(message);
        messageEl.getStyle().set("text-align", "center").set("color", "var(--lumo-secondary-text-color)");

        Button close = new Button("Fermer", e -> close());
        close.getStyle().set("display", "block").set("margin", "12px auto 0");

        Div progressTrack = new Div();
        progressTrack.getStyle().set("height", "4px").set("background", "var(--lumo-contrast-10pct)")
                .set("border-radius", "2px").set("margin-top", "16px").set("overflow", "hidden")
                .set("width", "100%");
        Div progressBar = new Div();
        progressBar.getStyle().set("height", "100%").set("width", "100%").set("background", color);
        progressTrack.add(progressBar);

        VerticalLayout content = new VerticalLayout(iconSpan, titleEl, messageEl, close, progressTrack);
        content.setPadding(true);
        content.setWidth("340px");
        add(content);

        // Jauge + auto-fermeture : tout côté client, pas d'aller-retour serveur nécessaire.
        progressBar.getElement().executeJs(
                "var el = this;" +
                "el.style.transition = 'none'; el.style.width = '100%';" +
                "el.offsetHeight;" +  // force le reflow pour que la transition suivante s'anime bien
                "el.style.transition = 'width 10s linear'; el.style.width = '0%';"
        );
        getElement().executeJs(
                "var dialog = this;" +
                "setTimeout(function(){ dialog.opened = false; }, 10000);"
        );
    }

    public static AppPopup success(String title, String message) { return new AppPopup(Severity.SUCCESS, title, message); }
    public static AppPopup warning(String title, String message) { return new AppPopup(Severity.WARNING, title, message); }
    public static AppPopup error(String title, String message) { return new AppPopup(Severity.ERROR, title, message); }

    public void show() { open(); }
}
