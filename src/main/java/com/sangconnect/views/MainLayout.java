package com.sangconnect.views;

import com.sangconnect.config.CurrentUser;
import com.sangconnect.entity.UserRole;
import com.sangconnect.views.admin.AdminDashboardView;
import com.sangconnect.views.admin.AdminDonorManagementView;
import com.sangconnect.views.bank.BankDashboardView;
import com.sangconnect.views.bank.BankDonorSearchView;
import com.sangconnect.views.bank.SosAlertView;
import com.sangconnect.views.bank.StockManagementView;
import com.sangconnect.views.donor.ChatFaqView;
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
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.AfterNavigationEvent;
import com.vaadin.flow.router.AfterNavigationObserver;
import com.vaadin.flow.router.RouteConfiguration;
import com.vaadin.flow.router.RouterLink;

import java.util.LinkedHashMap;
import java.util.Map;

public class MainLayout extends AppLayout implements AfterNavigationObserver {

    private final Tabs tabs = new Tabs();
    private final Map<String, Tab> tabsByRoute = new LinkedHashMap<>();

    public MainLayout(CurrentUser currentUser) {
        addToNavbar(new DrawerToggle());

        Image logoImg = new Image("icons/favicon-32x32.png", "SangConnect");
        logoImg.setHeight("28px");
        logoImg.setWidth("28px");

        H1 logo = new H1("SangConnect");
        logo.getStyle().set("font-size", "1.3rem").set("margin", "0");

        HorizontalLayout brand = new HorizontalLayout(logoImg, logo);
        brand.setAlignItems(FlexComponent.Alignment.CENTER);
        brand.setSpacing(true);

        HorizontalLayout rightSide = new HorizontalLayout(themeToggle(), buildAccountArea(currentUser));
        rightSide.setAlignItems(FlexComponent.Alignment.CENTER);

        HorizontalLayout header = new HorizontalLayout(brand, rightSide);
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        header.getStyle().set("padding", "0 1rem");
        addToNavbar(true, header);

        tabs.setOrientation(Tabs.Orientation.VERTICAL);
        buildTabsForRole(currentUser.role());
        addToDrawer(tabs);
    }

    private Button themeToggle() {
        Button toggle = new Button("🌙");
        toggle.getElement().setProperty("title", "Basculer mode sombre / clair");
        toggle.addClickListener(e -> {
            boolean toDark = "🌙".equals(toggle.getText());
            toggle.setText(toDark ? "☀️" : "🌙");
            UI.getCurrent().getPage().executeJs(
                    "document.documentElement.setAttribute('theme', $0)", toDark ? "dark" : "");
        });
        return toggle;
    }

    private Component buildAccountArea(CurrentUser currentUser) {
        if (currentUser.role() == UserRole.PUBLIC && currentUser.username().isEmpty()) {
            Button login = new Button("Se connecter", e -> UI.getCurrent().navigate("login"));
            return login;
        }
        Span who = new Span(currentUser.username().orElse("") + " · " + currentUser.role().getLabel());
        who.getStyle().set("font-size", "0.85rem").set("color", "var(--lumo-secondary-text-color)");
        Button logout = new Button("Déconnexion", e ->
                UI.getCurrent().getPage().executeJs("window.location.href='/logout'"));
        HorizontalLayout box = new HorizontalLayout(who, logout);
        box.setAlignItems(FlexComponent.Alignment.CENTER);
        return box;
    }

    private void buildTabsForRole(UserRole role) {
        switch (role) {
            case PUBLIC -> {
                addTab("Disponibilité", AvailabilityView.class);
                addTab("Banques", BanksListView.class);
                addTab("Comprendre le don", InfoView.class);
            }
            case DONOR -> {
                addTab("Mon profil", DonorProfileView.class);
                addTab("Disponibilité", AvailabilityView.class);
                addTab("Alertes SOS", DonorAlertsView.class);
                addTab("Comprendre le don", InfoView.class);
                addTab("Chat / FAQ", ChatFaqView.class);
            }
            case BANK -> {
                addTab("Dashboard", BankDashboardView.class);
                addTab("Résultats", BankDonorSearchView.class);
                addTab("Mes stocks", StockManagementView.class);
                addTab("Alerte SOS", SosAlertView.class);
            }
            case ADMIN -> {
                addTab("Vue nationale", AdminDashboardView.class);
                addTab("Donneurs", AdminDonorManagementView.class);
            }
        }
    }

    private void addTab(String label, Class<? extends Component> target) {
        RouterLink link = new RouterLink(label, target);
        Tab tab = new Tab(link);
        tabs.add(tab);
        String path = RouteConfiguration.forApplicationScope().getUrl(target);
        tabsByRoute.put(path, tab);
    }

    /** Synchronise l'onglet mis en évidence avec la route réellement affichée après chaque navigation. */
    @Override
    public void afterNavigation(AfterNavigationEvent event) {
        String path = event.getLocation().getPath();
        Tab match = tabsByRoute.get(path);
        if (match != null) {
            tabs.setSelectedTab(match);
        }
    }
}
