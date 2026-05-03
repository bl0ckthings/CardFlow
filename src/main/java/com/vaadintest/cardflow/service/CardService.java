package com.vaadintest.cardflow.service;

import com.vaadintest.cardflow.model.Card;
import com.vaadintest.cardflow.model.CardStatus;
import com.vaadintest.cardflow.model.CardType;
import com.vaadintest.cardflow.model.Customer;
import com.vaadintest.cardflow.repository.CardRepository;
import com.vaadintest.cardflow.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;

@Service
public class CardService {


    private final CardRepository cardRepository;
    private final CustomerRepository customerRepository;
    private final Random random = new Random();


    public CardService(CardRepository cardRepository, CustomerRepository customerRepository) {
        this.cardRepository = cardRepository;
        this.customerRepository = customerRepository;
    }

    public Card createCard(String holderName, double limitAmount) {
        return createCard(holderName, limitAmount, false, 0, CardType.VIRTUAL);
    }

    public Card createCard(String holderName, double limitAmount, boolean oneTimeUse, double oneTimeAmount) {
        return createCard(holderName, limitAmount, oneTimeUse, oneTimeAmount, CardType.VIRTUAL);
    }

    public Card createCard(String holderName, double limitAmount, boolean oneTimeUse, double oneTimeAmount, CardType cardType) {
        return createCard(null, holderName, limitAmount, oneTimeUse, oneTimeAmount, cardType);
    }

    public Card createCardForCustomer(Long customerId, double limitAmount, boolean oneTimeUse, double oneTimeAmount, CardType cardType) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new RuntimeException("Customer Not Found"));
        return createCard(customer, customer.getFullName(), limitAmount, oneTimeUse, oneTimeAmount, cardType);
    }

    private Card createCard(Customer customer, String holderName, double limitAmount, boolean oneTimeUse, double oneTimeAmount, CardType cardType) {
        LocalDate creationDate = LocalDate.now();
        CardType resolvedType = cardType == null ? CardType.VIRTUAL : cardType;
        Card card = Card.builder()
                .customer(customer)
                .holderName(holderName)
                .limitAmount(limitAmount)
                .cardNumber(generateCardNumber())
                .cardType(resolvedType)
                .status(resolvedType == CardType.PHYSICAL ? CardStatus.INACTIVE : CardStatus.ACTIVE)
                .oneTimeUse(oneTimeUse)
                .oneTimeAmount(oneTimeUse ? oneTimeAmount : 0)
                .used(false)
                .creationDate(creationDate)
                .expiryDate(creationDate.plusYears(5))
                .build();
        return cardRepository.save(card);
    }

    public List<Card> findAll() {
        return cardRepository.findAll();
    }

    public void blockCard(Long cardId) {
        updateStatus(cardId, CardStatus.BLOCKED);
    }

    public void unblockCard(Long cardId) {
        updateStatus(cardId, CardStatus.ACTIVE);
    }

    public void activateCard(Long cardId) {
        updateStatus(cardId, CardStatus.ACTIVE);
    }

    public void suspendCard(Long cardId) {
        updateStatus(cardId, CardStatus.SUSPENDED);
    }

    public void reactivateCard(Long cardId) {
        updateStatus(cardId, CardStatus.ACTIVE);
    }

    public void cancelCard(Long cardId) {
        updateStatus(cardId, CardStatus.CANCELLED);
    }

    public void expireCard(Long cardId) {
        updateStatus(cardId, CardStatus.EXPIRED);
    }

    private void updateStatus(Long cardId, CardStatus status) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card Not Found"));
        card.setStatus(status);
        cardRepository.save(card);
    }

    public String generateCardNumber() {
        return "4970" + " " +
                random.nextInt(1000, 9999) + " " +
                random.nextInt(1000, 9999) + " " +
                random.nextInt(1000, 9999);
    }

    public long countAll() {
        return cardRepository.count();
    }

    public long countActive() {
        return cardRepository.findAll()
                .stream()
                .filter(card -> card.getStatus() == CardStatus.ACTIVE)
                .count();
    }
}
