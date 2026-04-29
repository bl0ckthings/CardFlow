package com.vaadintest.cardflow.view;

import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadintest.cardflow.service.CardService;
import com.vaadintest.cardflow.service.TransactionService;

@Route(value = "", layout = MainLayout.class)
public class DashboardView extends VerticalLayout {
    public DashboardView(CardService cardService, TransactionService transactionService) {
        H2 title = new H2("Dashboard CardFlow");

        HorizontalLayout stats = new HorizontalLayout(
                createStatCard("Cartes totales",cardService.countAll()),
                createStatCard("Cartes actives", cardService.countActive()),
                createStatCard("Transactions", transactionService.countAll()),
                createStatCard("Alertes", transactionService.countAll())
        );
        stats.setSpacing(true);

        add(title, stats);
    }


    private VerticalLayout createStatCard(String label, long value) {
        Span title = new Span(label);
        Span number = new Span(String.valueOf(value));

        number.getStyle()
                .set("font-size", "32px")
                .set("font-weight", "bold");

        VerticalLayout card = new VerticalLayout(title, number);
        card.getStyle()
                .set("border", "1px solid #ddd")
                .set("border-radius", "12px")
                .set("padding", "20px")
                .set("width", "180px");
        return card;
    }
}
