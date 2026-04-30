package com.vaadintest.cardflow.view;

import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.HighlightConditions;
import com.vaadin.flow.router.RouterLink;

public class MainLayout extends AppLayout {

    public MainLayout() {
        createDrawer();
    }

    private void createDrawer() {
        Icon logoIcon = VaadinIcon.CREDIT_CARD.create();
        logoIcon.addClassName("logo-icon");

        H2 logoText = new H2("CardFlow");
        logoText.addClassName("app-logo");

        HorizontalLayout logo = new HorizontalLayout(logoIcon, logoText);
        logo.addClassName("brand");
        logo.setAlignItems(HorizontalLayout.Alignment.CENTER);

        VerticalLayout menu = new VerticalLayout(
                logo,
                navLink("Dashboard", VaadinIcon.HOME_O, DashboardView.class),
                navLink("Cartes", VaadinIcon.CREDIT_CARD, CardsView.class),
                navLink("Transactions", VaadinIcon.EXCHANGE, TransactionsView.class),
                navLink("Tarification", VaadinIcon.EURO, FeesView.class),
                navLink("Batch & Tests", VaadinIcon.FLASK, BatchView.class)
        );

        Span footer = new Span("CardFlow © 2026");
        footer.addClassName("sidebar-footer");

        VerticalLayout drawer = new VerticalLayout(menu, footer);
        drawer.addClassName("sidebar");
        drawer.setPadding(false);
        drawer.setSpacing(false);
        drawer.setSizeFull();
        drawer.setJustifyContentMode(VerticalLayout.JustifyContentMode.BETWEEN);

        addToDrawer(drawer);
    }

    private RouterLink navLink(String label, VaadinIcon iconType, Class<? extends Component> target) {
        RouterLink link = new RouterLink();
        Icon icon = iconType.create();
        Span text = new Span(label);
        link.add(icon, text);
        link.setRoute(target);
        link.addClassName("nav-link");
        link.setHighlightCondition(HighlightConditions.sameLocation());
        return link;
    }
}
