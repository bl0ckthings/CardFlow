package com.vaadintest.cardflow.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.ComboBox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadintest.cardflow.model.Card;
import com.vaadintest.cardflow.model.Transaction;
import com.vaadintest.cardflow.model.TransactionChannel;
import com.vaadintest.cardflow.model.TransactionStatus;
import com.vaadintest.cardflow.service.CardService;
import com.vaadintest.cardflow.service.TransactionService;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@PageTitle("Transactions")
@Route(value = "transactions", layout = MainLayout.class)
public class TransactionsView extends VerticalLayout {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(Locale.FRANCE);

    private final CardService cardService;
    private final TransactionService transactionService;
    private final Grid<Transaction> grid = new Grid<>(Transaction.class, false);

    public TransactionsView(CardService cardService, TransactionService transactionService) {
        this.cardService = cardService;
        this.transactionService = transactionService;
        addClassName("page");
        setSizeFull();

        H1 title = new H1("Transactions");
        title.addClassName("page-title");

        Span subtitle = new Span("Simulation de paiement et historique des décisions de processing");
        subtitle.addClassName("page-subtitle");

        ComboBox<Card> cardSelector = new ComboBox<>("Carte");
        cardSelector.setId("transactionCard");
        cardSelector.setItems(cardService.findAll());
        cardSelector.setItemLabelGenerator(card -> card.getDisplayHolderName() + " - " + card.getMaskedCardNumber() + " - " + card.getStatus());

        NumberField amount = new NumberField("Montant");
        amount.setId("transactionAmount");
        amount.setSuffixComponent(new Span("€"));

        TextField merchant = new TextField("Commerçant");
        merchant.setId("transactionMerchant");

        ComboBox<TransactionChannel> channel = new ComboBox<>("Canal");
        channel.setId("transactionChannel");
        channel.setItems(TransactionChannel.values());
        channel.setValue(TransactionChannel.ONLINE);

        Button simulate = new Button("Simuler le paiement");
        simulate.setId("simulatePaymentButton");
        simulate.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        simulate.addClickListener(event -> simulatePayment(cardSelector, amount, merchant, channel));

        FormLayout form = new FormLayout(cardSelector, amount, merchant, channel, simulate);
        form.addClassName("form-card");
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("800px", 4)
        );

        configureGrid();
        add(new VerticalLayout(title, subtitle), form, grid);
        refreshGrid();
    }

    private void simulatePayment(ComboBox<Card> cardSelector, NumberField amount, TextField merchant, ComboBox<TransactionChannel> channel) {
        Card card = cardSelector.getValue();
        Double transactionAmount = amount.getValue();
        String merchantName = merchant.getValue();

        if (card == null) {
            Notification.show("Sélectionnez une carte");
            return;
        }
        if (transactionAmount == null || transactionAmount <= 0) {
            Notification.show("Le montant doit être supérieur à 0");
            return;
        }
        if (merchantName == null || merchantName.isBlank()) {
            Notification.show("Commerçant obligatoire");
            return;
        }

        Transaction transaction = transactionService.simulatePayment(card.getId(), transactionAmount, merchantName, channel.getValue());
        amount.clear();
        merchant.clear();
        refreshGrid();
        Notification.show("Paiement " + transaction.getStatus().name().toLowerCase(Locale.ROOT));
    }

    private void configureGrid() {
        grid.addClassName("data-grid");
        grid.addColumn(transaction -> transaction.getDate().format(DATE_FORMAT)).setHeader("Date").setAutoWidth(true);
        grid.addColumn(transaction -> transaction.getCard().getMaskedCardNumber()).setHeader("Carte").setAutoWidth(true);
        grid.addColumn(Transaction::getMerchant).setHeader("Commerçant").setAutoWidth(true);
        grid.addColumn(Transaction::getChannel).setHeader("Canal").setAutoWidth(true);
        grid.addColumn(transaction -> CURRENCY_FORMAT.format(transaction.getAmount())).setHeader("Montant").setAutoWidth(true);
        grid.addColumn(transaction -> CURRENCY_FORMAT.format(transaction.getFee())).setHeader("Frais").setAutoWidth(true);
        grid.addColumn(transaction -> CURRENCY_FORMAT.format(transaction.getNetAmount())).setHeader("Net").setAutoWidth(true);
        grid.addComponentColumn(transaction -> statusBadge(transaction.getStatus())).setHeader("Statut").setAutoWidth(true);
    }

    private Span statusBadge(TransactionStatus status) {
        Span badge = new Span(status.name());
        badge.addClassNames("status-badge", "status-" + status.name().toLowerCase(Locale.ROOT));
        return badge;
    }

    private void refreshGrid() {
        grid.setItems(transactionService.getTransactions());
    }
}
