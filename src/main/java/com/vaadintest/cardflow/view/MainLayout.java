package com.vaadintest.cardflow.view;


import com.vaadin.flow.component.applayout.AppLayout;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.router.RouterLink;

public class MainLayout extends AppLayout {

    public MainLayout() {
        H1 title = new H1("CardFlow");

        RouterLink dashboard = new RouterLink("Dashboard", DashboardView.class);
        RouterLink cards = new RouterLink("Cards", CardsView.class);
        RouterLink transactions = new RouterLink("Transactions", TransactionsView.class);

        HorizontalLayout navbar = new HorizontalLayout(title, dashboard, cards, transactions);
        navbar.setAlignItems(HorizontalLayout.Alignment.CENTER);
        navbar.setSpacing(true);
        navbar.setPadding(true);

        addToNavbar(navbar);

    }
}
