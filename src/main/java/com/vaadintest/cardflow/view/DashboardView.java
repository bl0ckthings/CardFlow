package com.vaadintest.cardflow.view;

import com.vaadintest.cardflow.model.Transaction;
import com.vaadintest.cardflow.model.TransactionStatus;
import com.vaadintest.cardflow.service.CardService;
import com.vaadintest.cardflow.service.TransactionService;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@PageTitle("Dashboard")
@Route(value = "", layout = MainLayout.class)
public class DashboardView extends VerticalLayout {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM HH:mm");
    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(Locale.FRANCE);

    public DashboardView(CardService cardService, TransactionService transactionService) {
        addClassName("page");
        setSizeFull();

        H1 title = new H1("Dashboard");
        title.addClassName("page-title");

        Span subtitle = new Span("Supervision des cartes, paiements et alertes fraude");
        subtitle.addClassName("page-subtitle");

        Button refresh = new Button("Refresh", VaadinIcon.REFRESH.create());
        refresh.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        refresh.addClickListener(event -> getUI().ifPresent(ui -> ui.getPage().reload()));

        HorizontalLayout header = new HorizontalLayout(new Div(title, subtitle), refresh);
        header.addClassName("page-header");
        header.setWidthFull();
        header.setJustifyContentMode(JustifyContentMode.BETWEEN);
        header.setAlignItems(Alignment.CENTER);

        HorizontalLayout stats = new HorizontalLayout(
                createStatCard("Cartes totales", cardService.countAll(), VaadinIcon.CREDIT_CARD, "metric-primary"),
                createStatCard("Cartes actives", cardService.countActive(), VaadinIcon.CHECK_CIRCLE_O, "metric-success"),
                createStatCard("Transactions", transactionService.countAll(), VaadinIcon.EXCHANGE, "metric-blue"),
                createStatCard("Refus", transactionService.countRefused(), VaadinIcon.BAN, "metric-error"),
                createStatCard("Alertes fraude", transactionService.countSuspicious(), VaadinIcon.WARNING, "metric-warning")
        );
        stats.addClassName("dashboard-grid");
        stats.setWidthFull();

        H2 recentTitle = new H2("Dernières transactions");
        recentTitle.addClassName("section-title");

        Grid<Transaction> recentGrid = new Grid<>(Transaction.class, false);
        recentGrid.addClassName("data-grid");
        recentGrid.addColumn(transaction -> transaction.getDate().format(DATE_FORMAT)).setHeader("Date").setAutoWidth(true);
        recentGrid.addColumn(transaction -> transaction.getCard().getMaskedCardNumber()).setHeader("Carte").setAutoWidth(true);
        recentGrid.addColumn(Transaction::getMerchant).setHeader("Commerçant").setAutoWidth(true);
        recentGrid.addColumn(Transaction::getChannel).setHeader("Canal").setAutoWidth(true);
        recentGrid.addColumn(transaction -> CURRENCY_FORMAT.format(transaction.getAmount())).setHeader("Montant").setAutoWidth(true);
        recentGrid.addComponentColumn(transaction -> statusBadge(transaction.getStatus())).setHeader("Statut").setAutoWidth(true);
        recentGrid.setItems(transactionService.latestTransactions());

        add(header, stats, recentTitle, recentGrid);
    }

    private HorizontalLayout createStatCard(String label, long value, VaadinIcon iconType, String iconClass) {
        Span icon = new Span(iconType.create());
        icon.addClassNames("metric-icon", iconClass);

        Span cardLabel = new Span(label);
        cardLabel.addClassName("metric-label");

        Span number = new Span(String.valueOf(value));
        number.addClassName("stat-number");

        VerticalLayout content = new VerticalLayout(cardLabel, number);
        content.setPadding(false);
        content.setSpacing(false);

        HorizontalLayout card = new HorizontalLayout(icon, content);
        card.addClassName("dashboard-card");
        card.setAlignItems(Alignment.CENTER);
        return card;
    }

    private Span statusBadge(TransactionStatus status) {
        Span badge = new Span(status.name());
        badge.addClassNames("status-badge", "status-" + status.name().toLowerCase(Locale.ROOT));
        return badge;
    }
}
