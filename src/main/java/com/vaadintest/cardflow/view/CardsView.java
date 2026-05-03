package com.vaadintest.cardflow.view;

import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.checkbox.Checkbox;
import com.vaadin.flow.component.combobox.ComboBox;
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
import com.vaadintest.cardflow.model.CardStatus;
import com.vaadintest.cardflow.model.CardType;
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

        ComboBox<CardType> cardType = new ComboBox<>("Type de carte");
        cardType.setId("cardType");
        cardType.setItems(CardType.values());
        cardType.setValue(CardType.VIRTUAL);
        cardType.setItemLabelGenerator(this::formatCardType);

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
        createButton.addClickListener(event -> createCard(holderName, limitAmount, cardType, oneTimeUse, oneTimeAmount));

        FormLayout form = new FormLayout(holderName, limitAmount, cardType, oneTimeUse, oneTimeAmount, createButton);
        form.addClassName("form-card");
        form.setResponsiveSteps(
                new FormLayout.ResponsiveStep("0", 1),
                new FormLayout.ResponsiveStep("700px", 3)
        );

        configureGrid();
        add(new VerticalLayout(title, subtitle), form, grid);
        refreshGrid();
    }

    private void createCard(TextField holderName, NumberField limitAmount, ComboBox<CardType> cardType, Checkbox oneTimeUse, NumberField oneTimeAmount) {
        String name = holderName.getValue();
        Double limit = limitAmount.getValue();
        Double authorizedAmount = oneTimeAmount.getValue();
        CardType selectedType = cardType.getValue() == null ? CardType.VIRTUAL : cardType.getValue();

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

        cardService.createCard(name, limit, oneTimeUse.getValue(), authorizedAmount == null ? 0 : authorizedAmount, selectedType);

        holderName.clear();
        limitAmount.clear();
        cardType.setValue(CardType.VIRTUAL);
        oneTimeUse.clear();
        oneTimeAmount.clear();
        oneTimeAmount.setEnabled(false);

        refreshGrid();
        Notification.show("Carte créée avec succès");
    }

    private void configureGrid() {
        grid.addClassName("data-grid");
        grid.addColumn(Card::getId).setHeader("ID").setAutoWidth(true);
        grid.addColumn(Card::getDisplayHolderName).setHeader("Titulaire").setAutoWidth(true);
        grid.addColumn(Card::getMaskedCardNumber).setHeader("Numéro masqué").setAutoWidth(true);
        grid.addColumn(card -> card.getExpiryDate() == null ? "-" : card.getExpiryDate().format(DATE_FORMAT)).setHeader("Expiration").setAutoWidth(true);
        grid.addColumn(card -> CURRENCY_FORMAT.format(card.getLimitAmount())).setHeader("Plafond").setAutoWidth(true);
        grid.addComponentColumn(card -> statusBadge(card.getStatus().name(), statusClass(card.getStatus()))).setHeader("Statut").setAutoWidth(true);
        grid.addComponentColumn(card -> statusBadge(formatCardType(card.getCardType()).toUpperCase(Locale.ROOT), card.getCardType() == CardType.VIRTUAL ? "accepted" : "neutral")).setHeader("Support").setAutoWidth(true);
        grid.addComponentColumn(card -> statusBadge(card.isOneTimeUse() ? "USAGE UNIQUE" : "STANDARD", card.isOneTimeUse() ? "suspicious" : "neutral")).setHeader("Usage").setAutoWidth(true);
        grid.addComponentColumn(this::actionButtons).setHeader("Actions").setAutoWidth(true);
    }

    private HorizontalLayout actionButtons(Card card) {
        HorizontalLayout actions = new HorizontalLayout();
        actions.setSpacing(true);

        if (card.getStatus() == CardStatus.INACTIVE) {
            actions.add(actionButton("Activer", ButtonVariant.LUMO_SUCCESS, () -> cardService.activateCard(card.getId())));
        }
        if (card.getStatus() == CardStatus.ACTIVE) {
            actions.add(actionButton("Suspendre", ButtonVariant.LUMO_CONTRAST, () -> cardService.suspendCard(card.getId())));
        }
        if (card.getStatus() == CardStatus.SUSPENDED) {
            actions.add(actionButton("Réactiver", ButtonVariant.LUMO_SUCCESS, () -> cardService.reactivateCard(card.getId())));
        }
        if (card.getStatus() == CardStatus.ACTIVE || card.getStatus() == CardStatus.INACTIVE || card.getStatus() == CardStatus.SUSPENDED) {
            actions.add(actionButton("Bloquer", ButtonVariant.LUMO_ERROR, () -> cardService.blockCard(card.getId())));
            actions.add(actionButton("Annuler", ButtonVariant.LUMO_TERTIARY, () -> cardService.cancelCard(card.getId())));
        }

        if (actions.getComponentCount() == 0) {
            actions.add(new Span("-"));
        }
        return actions;
    }

    private Button actionButton(String label, ButtonVariant variant, Runnable action) {
        Button button = new Button(label);
        button.addThemeVariants(variant);
        button.addClickListener(event -> {
            action.run();
            refreshGrid();
        });
        return button;
    }

    private String formatCardType(CardType cardType) {
        if (cardType == CardType.PHYSICAL) {
            return "Physique";
        }
        return "Virtuelle";
    }

    private String statusClass(CardStatus status) {
        return switch (status) {
            case ACTIVE -> "accepted";
            case SUSPENDED, INACTIVE -> "suspicious";
            case BLOCKED, CANCELLED, EXPIRED -> "refused";
        };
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
