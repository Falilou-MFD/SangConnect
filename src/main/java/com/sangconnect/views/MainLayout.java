package com.sangconnect.views;

import com.sangconnect.config.CurrentUser;
import com.sangconnect.entity.UserRole;
import com.sangconnect.views.admin.AdminDashboardView;
import com.sangconnect.views.bank.BankDashboardView;
import com.sangconnect.views.bank.SosAlertView;
import com.sangconnect.views.bank.StockManagementView;
import com.sangconnect.views.donor.DonorAlertsView;
import com.sangconnect.views.donor.DonorProfileView;
import com.sangconnect.views.pub.AvailabilityView;
import com.sangconnect.views.pub.BanksListView;
import com.sangconnect.views.pub.InfoView;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.RouterLink;

public class MainLayout extends AppLayout {

    public MainLayout(CurrentUser currentUser) {
        addToNavbar(new DrawerToggle());

        H1 logo = new H1("SangConnect");
        logo.getStyle().set("font-size", "1.3rem").set("margin", "0");

        HorizontalLayout header = new HorizontalLayout(logo, buildAccountArea(currentUser));
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        header.getStyle().set("padding", "0 1rem");
        addToNavbar(true, header);

        Tabs tabs = new Tabs();
        tabs.setOrientation(Tabs.Orientation.VERTICAL);
        buildTabsForRole(tabs, currentUser.role());
        addToDrawer(tabs);
    }

    private Component buildAccountArea(CurrentUser currentUser) {
        if (currentUser.role() == UserRole.PUBLIC && currentUser.username().isEmpty()) {
            Button login = new Button("Se connecter", e -> UI.getCurrent().navigate("login"));
            return login;
        }
        Span who = new Span(currentUser.username().orElse("") + " · " + currentUser.role().getLabel());
        who.getStyle().set("font-size", "0.85rem").set("color", "var(--lumo-secondary-text-color)");
        Button logout = new Button("Déconnexion", e ->
                UI.getCurrent().getPage().executeJs("window.location.href='/login?logout'"));
        HorizontalLayout box = new HorizontalLayout(who, logout);
        box.setAlignItems(FlexComponent.Alignment.CENTER);
        return box;
    }

    private void buildTabsForRole(Tabs tabs, UserRole role) {
        switch (role) {
            case PUBLIC -> {
                tabs.add(navTab("Disponibilité", AvailabilityView.class));
                tabs.add(navTab("Banques", BanksListView.class));
                tabs.add(navTab("Comprendre le don", InfoView.class));
            }
            case DONOR -> {
                tabs.add(navTab("Disponibilité", AvailabilityView.class));
                tabs.add(navTab("Mon profil", DonorProfileView.class));
                tabs.add(navTab("Alertes SOS", DonorAlertsView.class));
                tabs.add(navTab("Comprendre le don", InfoView.class));
            }
            case BANK -> {
                tabs.add(navTab("Dashboard", BankDashboardView.class));
                tabs.add(navTab("Mes stocks", StockManagementView.class));
                tabs.add(navTab("Alerte SOS", SosAlertView.class));
            }
            case ADMIN -> tabs.add(navTab("Vue nationale", AdminDashboardView.class));
        }
    }

    private Tab navTab(String label, Class<? extends Component> target) {
        RouterLink link = new RouterLink(label, target);
        return new Tab(link);
    }
}
