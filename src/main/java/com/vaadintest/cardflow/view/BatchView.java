package com.vaadintest.cardflow.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.IntegerField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadintest.cardflow.model.Transaction;
import com.vaadintest.cardflow.model.TransactionStatus;
import com.vaadintest.cardflow.service.TransactionService;
import com.vaadintest.cardflow.service.TransactionService.BatchResult;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@PageTitle("Batch & Tests")
@Route(value = "batch", layout = MainLayout.class)
public class BatchView extends VerticalLayout {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM HH:mm");
    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(Locale.FRANCE);

    private final TransactionService transactionService;
    private final Grid<Transaction> grid = new Grid<>(Transaction.class, false);
    private final HorizontalLayout resultCards = new HorizontalLayout();

    public BatchView(TransactionService transactionService) {
        this.transactionService = transactionService;
        addClassName("page");
        setSizeFull();

        H1 title = new H1("Batch & Tests");
        title.addClassName("page-title");

        Span subtitle = new Span("Simulation de trafic en volume pour tester les règles métier");
        subtitle.addClassName("page-subtitle");

        IntegerField count = new IntegerField("Volume");
        count.setId("batchCount");
        count.setValue(1000);
        count.setMin(1);
        count.setMax(10000);
        count.setStepButtonsVisible(true);

        Button generate = new Button("Générer les transactions");
        generate.setId("generateBatchButton");
        generate.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        generate.addClickListener(event -> runBatch(count.getValue()));

        HorizontalLayout controls = new HorizontalLayout(count, generate);
        controls.addClassName("form-card");
        controls.setAlignItems(Alignment.END);

        resultCards.addClassName("dashboard-grid");
        resultCards.setWidthFull();

        H2 recentTitle = new H2("Échantillon récent");
        recentTitle.addClassName("section-title");

        configureGrid();
        add(new VerticalLayout(title, subtitle), controls, resultCards, recentTitle, grid);
        refreshGrid();
    }

    private void runBatch(Integer count) {
        if (count == null || count <= 0) {
            Notification.show("Le volume doit être supérieur à 0");
            return;
        }

        BatchResult result = transactionService.generateRandomTransactions(count);
        resultCards.removeAll();
        resultCards.add(
                createResultCard("Total", result.total(), "metric-primary"),
                createResultCard("Acceptées", result.accepted(), "metric-success"),
                createResultCard("Refusées", result.refused(), "metric-error"),
                createResultCard("Suspectes", result.suspicious(), "metric-warning")
        );
        refreshGrid();
        Notification.show(count + " transactions générées");
    }

    private Div createResultCard(String label, int value, String iconClass) {
        Span cardLabel = new Span(label);
        cardLabel.addClassName("metric-label");

        Span number = new Span(String.valueOf(value));
        number.addClassName("stat-number");

        Div card = new Div(cardLabel, number);
        card.addClassNames("dashboard-card", iconClass);
        return card;
    }

    private void configureGrid() {
        grid.addClassName("data-grid");
        grid.addColumn(transaction -> transaction.getDate().format(DATE_FORMAT)).setHeader("Date").setAutoWidth(true);
        grid.addColumn(transaction -> transaction.getCard().getMaskedCardNumber()).setHeader("Carte").setAutoWidth(true);
        grid.addColumn(Transaction::getMerchant).setHeader("Commerçant").setAutoWidth(true);
        grid.addColumn(Transaction::getChannel).setHeader("Canal").setAutoWidth(true);
        grid.addColumn(transaction -> CURRENCY_FORMAT.format(transaction.getAmount())).setHeader("Montant").setAutoWidth(true);
        grid.addComponentColumn(transaction -> statusBadge(transaction.getStatus())).setHeader("Statut").setAutoWidth(true);
    }

    private Span statusBadge(TransactionStatus status) {
        Span badge = new Span(status.name());
        badge.addClassNames("status-badge", "status-" + status.name().toLowerCase(Locale.ROOT));
        return badge;
    }

    private void refreshGrid() {
        grid.setItems(transactionService.latestTransactions());
    }
}
