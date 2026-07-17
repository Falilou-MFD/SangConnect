package com.sangconnect.views;

import com.sangconnect.config.RoleContext;
import com.sangconnect.entity.UserRole;
import com.sangconnect.views.admin.AdminDashboardView;
import com.sangconnect.views.bank.SosAlertView;
import com.sangconnect.views.bank.StockManagementView;
import com.sangconnect.views.donor.DonorAlertsView;
import com.sangconnect.views.donor.DonorProfileView;
import com.sangconnect.views.pub.AvailabilityView;
import com.sangconnect.views.pub.BanksListView;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.applayout.DrawerToggle;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.router.RouterLink;

public class MainLayout extends AppLayout {

    private final Tabs tabs = new Tabs();

    public MainLayout() {
        addToNavbar(new DrawerToggle());

        H1 logo = new H1("SangConnect");
        logo.getStyle().set("font-size", "1.3rem").set("margin", "0");

        ComboBox<UserRole> roleSelect = new ComboBox<>();
        roleSelect.setItems(UserRole.values());
        roleSelect.setItemLabelGenerator(UserRole::getLabel);
        roleSelect.setValue(RoleContext.getRole());
        roleSelect.setWidth("190px");
        roleSelect.addValueChangeListener(e -> {
            if (e.getValue() != null) {
                RoleContext.setRole(e.getValue());
                buildTabsForRole(e.getValue());
                getUI().ifPresent(ui -> ui.navigate(defaultRouteFor(e.getValue())));
            }
        });

        HorizontalLayout header = new HorizontalLayout(logo, roleSelect);
        header.setWidthFull();
        header.setAlignItems(FlexComponent.Alignment.CENTER);
        header.setJustifyContentMode(FlexComponent.JustifyContentMode.BETWEEN);
        header.getStyle().set("padding", "0 1rem");
        addToNavbar(true, header);

        tabs.setOrientation(Tabs.Orientation.VERTICAL);
        buildTabsForRole(RoleContext.getRole());
        addToDrawer(tabs);
    }

    private void buildTabsForRole(UserRole role) {
        tabs.removeAll();
        switch (role) {
            case PUBLIC -> {
                tabs.add(navTab("Disponibilité", AvailabilityView.class));
                tabs.add(navTab("Banques", BanksListView.class));
            }
            case DONOR -> {
                tabs.add(navTab("Mon profil", DonorProfileView.class));
                tabs.add(navTab("Alertes SOS", DonorAlertsView.class));
            }
            case BANK -> {
                tabs.add(navTab("Mes stocks", StockManagementView.class));
                tabs.add(navTab("Alerte SOS", SosAlertView.class));
            }
            case ADMIN -> tabs.add(navTab("Vue nationale", AdminDashboardView.class));
        }
    }

    private Tab navTab(String label, Class<? extends com.vaadin.flow.component.Component> target) {
        RouterLink link = new RouterLink(label, target);
        return new Tab(link);
    }

    private Class<? extends com.vaadin.flow.component.Component> defaultRouteFor(UserRole role) {
        return switch (role) {
            case PUBLIC -> AvailabilityView.class;
            case DONOR -> DonorProfileView.class;
            case BANK -> StockManagementView.class;
            case ADMIN -> AdminDashboardView.class;
        };
    }
}
