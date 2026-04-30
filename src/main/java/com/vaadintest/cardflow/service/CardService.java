package com.vaadintest.cardflow.service;

import com.vaadintest.cardflow.model.Card;
import com.vaadintest.cardflow.repository.CardRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Random;

@Service
public class CardService {


    private final CardRepository cardRepository;
    private final Random random = new Random();


    public CardService(CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    public Card createCard(String holderName, double limitAmount) {
        return createCard(holderName, limitAmount, false, 0);
    }

    public Card createCard(String holderName, double limitAmount, boolean oneTimeUse, double oneTimeAmount) {
        LocalDate creationDate = LocalDate.now();
        Card card = Card.builder()
                .holderName(holderName)
                .limitAmount(limitAmount)
                .cardNumber(generateCardNumber())
                .active(true)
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
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card Not Found"));
        card.setActive(false);
        cardRepository.save(card);
    }

    public void unblockCard(Long cardId) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card Not Found"));
        card.setActive(true);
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
                .filter(Card::isActive)
                .count();
    }
}
