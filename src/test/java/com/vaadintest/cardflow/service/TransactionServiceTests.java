package com.vaadintest.cardflow.service;

import com.vaadintest.cardflow.model.Card;
import com.vaadintest.cardflow.model.Transaction;
import com.vaadintest.cardflow.model.TransactionChannel;
import com.vaadintest.cardflow.model.TransactionStatus;
import com.vaadintest.cardflow.repository.CardRepository;
import com.vaadintest.cardflow.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class TransactionServiceTests {

    @Autowired
    private CardService cardService;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private CardRepository cardRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @BeforeEach
    void cleanDatabase() {
        transactionRepository.deleteAll();
        cardRepository.deleteAll();
    }

    @Test
    void acceptedPaymentCalculatesFeeAndNetAmount() {
        Card card = cardService.createCard("Alice Martin", 500);

        Transaction transaction = transactionService.simulatePayment(card.getId(), 100, "Monoprix", TransactionChannel.ONLINE);

        assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.ACCEPTED);
        assertThat(transaction.getFee()).isEqualTo(1.0);
        assertThat(transaction.getNetAmount()).isEqualTo(99.0);
    }

    @Test
    void createdCardExpiresFiveYearsAfterCreationDate() {
        Card card = cardService.createCard("Alice Martin", 500);

        assertThat(card.getCreationDate()).isEqualTo(LocalDate.now());
        assertThat(card.getExpiryDate()).isEqualTo(card.getCreationDate().plusYears(5));
    }

    @Test
    void inactiveCardIsRefused() {
        Card card = cardService.createCard("Alice Martin", 500);
        cardService.blockCard(card.getId());

        Transaction transaction = transactionService.simulatePayment(card.getId(), 50, "SNCF", TransactionChannel.POS);

        assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.REFUSED);
        assertThat(transaction.getFee()).isZero();
    }

    @Test
    void paymentAboveLimitIsRefused() {
        Card card = cardService.createCard("Alice Martin", 100);

        Transaction transaction = transactionService.simulatePayment(card.getId(), 150, "Apple Store", TransactionChannel.ONLINE);

        assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.REFUSED);
    }

    @Test
    void highAmountPaymentIsSuspicious() {
        Card card = cardService.createCard("Alice Martin", 3000);

        Transaction transaction = transactionService.simulatePayment(card.getId(), 2300, "Hotel Europe", TransactionChannel.ONLINE);

        assertThat(transaction.getStatus()).isEqualTo(TransactionStatus.SUSPICIOUS);
    }

    @Test
    void oneTimeCardIsDisabledAfterOneAcceptedPayment() {
        Card card = cardService.createCard("Alice Martin", 100, true, 80);

        Transaction firstPayment = transactionService.simulatePayment(card.getId(), 70, "Amazon", TransactionChannel.ONLINE);
        Card updatedCard = cardRepository.findById(card.getId()).orElseThrow();
        Transaction secondPayment = transactionService.simulatePayment(card.getId(), 20, "Amazon", TransactionChannel.ONLINE);

        assertThat(firstPayment.getStatus()).isEqualTo(TransactionStatus.ACCEPTED);
        assertThat(updatedCard.isActive()).isFalse();
        assertThat(updatedCard.isUsed()).isTrue();
        assertThat(secondPayment.getStatus()).isEqualTo(TransactionStatus.REFUSED);
    }

    @Test
    void batchTrafficMostlyProducesAcceptedTransactions() {
        TransactionService.BatchResult result = transactionService.generateRandomTransactions(1000);

        assertThat(result.accepted()).isGreaterThan(800);
        assertThat(result.refused()).isLessThan(100);
        assertThat(result.total()).isEqualTo(1000);
    }
}
