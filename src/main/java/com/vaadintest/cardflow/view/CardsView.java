package com.vaadintest.cardflow.view;

import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.textfield.NumberField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.router.Route;
import com.vaadintest.cardflow.model.Card;
import com.vaadintest.cardflow.service.CardService;


import java.awt.*;

@Route(value = "cards",layout = MainLayout.class)
public class CardsView  extends VerticalLayout {
    private final CardService cardService;
    private final Grid<Card> grid = new Grid<>(Card.class);


    public CardsView(CardService cardService) {
        this.cardService = cardService;

        TextField holderName = new TextField("Nom du titulaire");
        holderName.setId("holderName");

        NumberField limitAmount = new NumberField("Plafond");
        limitAmount.setId("limitAmount");

        Button createButton = new Button("Créer une carte");
        createButton.setId("createCardButton");

        createButton.addBlurListener(event -> {
        String name =  holderName.getValue();
        Double limit = limitAmount.getValue();

        if(name == null || name.isBlank()) {
            Notification.show("Nom obligatoire");
            return;
        }
        if(limit == null || limit <= 0) {
            Notification.show("Plafond doit être supérieur à 0");
        }

        cardService.createCard(name, limit);

        holderName.clear();
        limitAmount.clear();

        refreshGrid();
        Notification.show("Carte créée avec succès");
        }
        );
        HorizontalLayout form = new HorizontalLayout(holderName, limitAmount, createButton);
        grid.setColumns("id", "holderName", "cardNumber", "active", "limitAmount");

        add(form, grid);

        refreshGrid();
    }


    private void refreshGrid() {
        grid.setItems(cardService.findAll());
    }

}
