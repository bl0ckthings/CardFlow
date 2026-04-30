package com.vaadintest.cardflow.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.H1;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.PageTitle;
import com.vaadin.flow.router.Route;
import com.vaadintest.cardflow.model.Card;
import com.vaadintest.cardflow.service.CardService;

import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

@PageTitle("Cartes")
@Route(value = "cards", layout = MainLayout.class)
public class CardsView extends VerticalLayout {

    private static final NumberFormat CURRENCY_FORMAT = NumberFormat.getCurrencyInstance(Locale.FRANCE);
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("MM/yyyy");

    private final CardService cardService;
    private final Grid<Card> grid = new Grid<>(Card.class, false);

    public CardsView(CardService cardService) {
        this.cardService = cardService;
        addClassName("page");
        setSizeFull();

        H1 title = new H1("Cartes");
        title.addClassName("page-title");

        Span subtitle = new Span("Création, activation et blocage des cartes émises");
        subtitle.addClassName("page-subtitle");

        TextField holderName = new TextField("Nom du titulaire");
        holderName.setId("holderName");

        NumberField limitAmount = new NumberField("Plafond");
        limitAmount.setId("limitAmount");
        limitAmount.setSuffixComponent(new Span("€"));

        Checkbox oneTimeUse = new Checkbox("Carte à usage unique");
        oneTimeUse.setId("oneTimeUse");

        NumberField oneTimeAmount = new NumberField("Montant autorisé");
        oneTimeAmount.setId("oneTimeAmount");
        oneTimeAmount.setSuffixComponent(new Span("€"));
        oneTimeAmount.setEnabled(false);

        oneTimeUse.addValueChangeListener(event -> oneTimeAmount.setEnabled(event.getValue()));

        Button createButton = new Button("Créer une carte");
        createButton.setId("createCardButton");
        createButton.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        createButton.addClickListener(event -> createCard(holderName, limitAmount, oneTimeUse, oneTimeAmount));

        FormLayout form = new FormLayout(holderName, limitAmount, oneTimeUse, oneTimeAmount, createButton);
        form.addClassName("form-card");
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("700px", 3)
        );

        configureGrid();
        add(new VerticalLayout(title, subtitle), form, grid);
        refreshGrid();
    }

    private void createCard(TextField holderName, NumberField limitAmount, Checkbox oneTimeUse, NumberField oneTimeAmount) {
        String name = holderName.getValue();
        Double limit = limitAmount.getValue();
        Double authorizedAmount = oneTimeAmount.getValue();

        if (name == null || name.isBlank()) {
            Notification.show("Nom obligatoire");
            return;
        }
        if (limit == null || limit <= 0) {
            Notification.show("Le plafond doit être supérieur à 0");
            return;
        }
        if (oneTimeUse.getValue() && (authorizedAmount == null || authorizedAmount <= 0 || authorizedAmount > limit)) {
            Notification.show("Le montant autorisé doit être positif et inférieur au plafond");
            return;
        }

        cardService.createCard(name, limit, oneTimeUse.getValue(), authorizedAmount == null ? 0 : authorizedAmount);

        holderName.clear();
        limitAmount.clear();
        oneTimeUse.clear();
        oneTimeAmount.clear();
        oneTimeAmount.setEnabled(false);

        refreshGrid();
        Notification.show("Carte créée avec succès");
    }

    private void configureGrid() {
        grid.addClassName("data-grid");
        grid.addColumn(Card::getId).setHeader("ID").setAutoWidth(true);
        grid.addColumn(Card::getHolderName).setHeader("Titulaire").setAutoWidth(true);
        grid.addColumn(Card::getMaskedCardNumber).setHeader("Numéro masqué").setAutoWidth(true);
        grid.addColumn(card -> card.getExpiryDate() == null ? "-" : card.getExpiryDate().format(DATE_FORMAT)).setHeader("Expiration").setAutoWidth(true);
        grid.addColumn(card -> CURRENCY_FORMAT.format(card.getLimitAmount())).setHeader("Plafond").setAutoWidth(true);
        grid.addComponentColumn(card -> statusBadge(card.isActive() ? "ACTIVE" : "BLOQUEE", card.isActive() ? "accepted" : "refused")).setHeader("Statut").setAutoWidth(true);
        grid.addComponentColumn(card -> statusBadge(card.isOneTimeUse() ? "USAGE UNIQUE" : "STANDARD", card.isOneTimeUse() ? "suspicious" : "neutral")).setHeader("Type").setAutoWidth(true);
        grid.addComponentColumn(this::actionButton).setHeader("Action").setAutoWidth(true);
    }

    private Button actionButton(Card card) {
        Button button = new Button(card.isActive() ? "Bloquer" : "Activer");
        button.addThemeVariants(card.isActive() ? ButtonVariant.LUMO_ERROR : ButtonVariant.LUMO_SUCCESS);
        button.addClickListener(event -> {
            if (card.isActive()) {
                cardService.blockCard(card.getId());
            } else {
                cardService.unblockCard(card.getId());
            }
            refreshGrid();
        });
        return button;
    }

    private Span statusBadge(String text, String status) {
        Span badge = new Span(text);
        badge.addClassNames("status-badge", "status-" + status);
        return badge;
    }

    private void refreshGrid() {
        grid.setItems(cardService.findAll());
    }
}
