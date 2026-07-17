package com.sangconnect.config;

import com.sangconnect.entity.UserRole;
import com.vaadin.flow.server.VaadinSession;

/**
 * Stocke le rôle actif de l'utilisateur en session Vaadin.
 * NB: pour une vraie mise en prod, remplacer par Spring Security (rôles issus de l'authentification)
 * au lieu d'un simple sélecteur - ici on reproduit fidèlement le comportement du prototype HTML,
 * qui n'a pas d'authentification.
 */
public final class RoleContext {

    private static final String ATTR = "sangconnect.role";

    private RoleContext() {}

    public static UserRole getRole() {
        Object v = VaadinSession.getCurrent().getAttribute(ATTR);
        return v == null ? UserRole.PUBLIC : (UserRole) v;
    }

    public static void setRole(UserRole role) {
        VaadinSession.getCurrent().setAttribute(ATTR, role);
    }
}
