package com.vaadintest.cardflow.view;

import com.codeborne.selenide.Configuration;
import com.vaadintest.cardflow.model.Card;
import com.vaadintest.cardflow.model.TransactionChannel;
import com.vaadintest.cardflow.repository.CardRepository;
import com.vaadintest.cardflow.repository.TransactionRepository;
import com.vaadintest.cardflow.service.CardService;
import com.vaadintest.cardflow.service.TransactionService;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.open;

@EnabledIfSystemProperty(named = "selenide.tests", matches = "true")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CardFlowSelenideTests {

    @LocalServerPort
    private int port;

    @Autowired
    private CardService cardService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @BeforeAll
    static void configureBrowser() {
        Configuration.headless = true;
        Configuration.browserSize = "1440x1000";
    }

    @BeforeEach
    void cleanDatabase() {
        transactionRepository.deleteAll();
        cardRepository.deleteAll();
    }

    @Test
    void createsCardFromCardsPage() {
        open(url("/cards"));

        $("#holderName").setValue("Selenide User");
        $("#limitAmount").setValue("500");
        $("#createCardButton").click();

        $("vaadin-grid").shouldHave(text("Selenide User"));
    }

    @Test
    void showsBlockedCardStatus() {
        Card card = cardService.createCard("Blocked User", 500);
        cardService.blockCard(card.getId());

        open(url("/cards"));

        $("vaadin-grid").shouldHave(text("BLOQUEE"));
    }

    @Test
    void showsAcceptedRefusedAndSuspiciousPayments() {
        Card activeCard = cardService.createCard("Active User", 2000);
        Card limitedCard = cardService.createCard("Limited User", 100);
        transactionService.simulatePayment(activeCard.getId(), 100, "Monoprix", TransactionChannel.ONLINE);
        transactionService.simulatePayment(limitedCard.getId(), 150, "Apple Store", TransactionChannel.ONLINE);
        transactionService.simulatePayment(activeCard.getId(), 1200, "Hotel Europe", TransactionChannel.ONLINE);

        open(url("/transactions"));

        $("vaadin-grid").shouldHave(text("ACCEPTED"));
        $("vaadin-grid").shouldHave(text("REFUSED"));
        $("vaadin-grid").shouldHave(text("SUSPICIOUS"));
    }

    private String url(String path) {
        return "http://localhost:" + port + path;
    }
}
