package com.vaadintest.cardflow.service;

import com.vaadintest.cardflow.model.Card;
import com.vaadintest.cardflow.model.CardStatus;
import com.vaadintest.cardflow.model.CardType;
import com.vaadintest.cardflow.model.Transaction;
import com.vaadintest.cardflow.model.TransactionChannel;
import com.vaadintest.cardflow.model.TransactionStatus;
import com.vaadintest.cardflow.repository.CardRepository;
import com.vaadintest.cardflow.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final CardRepository cardRepository;
    private final FraudDetectionService fraudDetectionService;
    private final FeeService feeService;
    private final Random random = new Random();

    public TransactionService(TransactionRepository transactionRepository, CardRepository cardRepository, FraudDetectionService fraudDetectionService, FeeService feeService) {
        this.transactionRepository = transactionRepository;
        this.cardRepository = cardRepository;
        this.fraudDetectionService = fraudDetectionService;
        this.feeService = feeService;
    }

    public List<Transaction> getTransactions() {
        return transactionRepository.findAll();
    }



    public Transaction simulatePayment(Long cardId, double amount, String merchant, TransactionChannel channel) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card Not Found"));

        TransactionStatus status;

        if (!card.isPaymentAllowed()) {
            status = TransactionStatus.REFUSED;
        } else if (card.isOneTimeUse() && card.isUsed()) {
            status = TransactionStatus.REFUSED;
        } else if (card.isOneTimeUse() && amount > card.getOneTimeAmount()) {
            status = TransactionStatus.REFUSED;
        } else if (amount > card.getLimitAmount()) {
            status = TransactionStatus.REFUSED;
        } else if (fraudDetectionService.isSuspicious(card, amount)) {
            status = TransactionStatus.SUSPICIOUS;
        } else {
            status = TransactionStatus.ACCEPTED;
        }

        double fee = status == TransactionStatus.ACCEPTED ? feeService.calculateFee(amount, feeService.resolveRule(channel)) : 0;
        double netAmount = status == TransactionStatus.ACCEPTED ? feeService.calculateNetAmount(amount, fee) : 0;

        Transaction transaction = Transaction.builder()
                .card(card)
                .amount(amount)
                .merchant(merchant)
                .date(LocalDateTime.now())
                .channel(channel)
                .status(status)
                .fee(fee)
                .netAmount(netAmount)
                .build();
        Transaction saved = transactionRepository.save(transaction);

        if (status == TransactionStatus.ACCEPTED && card.isOneTimeUse()) {
            card.setUsed(true);
            card.setStatus(CardStatus.CANCELLED);
            cardRepository.save(card);
        }

        return saved;
    }

    public long countAll() {
        return transactionRepository.count();

    }


    public long countRefused() {
        return transactionRepository.findAll()
                .stream()
                .filter(transaction -> transaction.getStatus() == TransactionStatus.REFUSED)
                .count();
    }

    public long countSuspicious() {
        return transactionRepository.findAll()
                .stream()
                .filter(transaction -> transaction.getStatus() == TransactionStatus.SUSPICIOUS)
                .count();
    }

    public List<Transaction> latestTransactions() {
        return transactionRepository.findTop10ByOrderByDateDesc();
    }

    public BatchResult generateRandomTransactions(int count) {
        List<Card> cards = new ArrayList<>(cardRepository.findAll());
        if (cards.isEmpty()) {
            cards.add(createSeedCard("Client Test", 1500));
            cards.add(createSeedCard("Carte Standard", 800));
            cards.add(createSeedCard("Carte Premium", 2500));
            cards.add(createSeedCard("Carte Bloquée", 900));
            cards.get(3).setStatus(CardStatus.BLOCKED);
            cardRepository.save(cards.get(3));
        }

        List<Card> activeCards = cards.stream()
                .filter(card -> card.isPaymentAllowed() && !card.isOneTimeUse() && card.getLimitAmount() > 0)
                .toList();
        if (activeCards.isEmpty()) {
            activeCards = List.of(createSeedCard("Client Actif", 1500));
        }

        List<Card> highLimitCards = activeCards.stream()
                .filter(card -> card.getLimitAmount() > FraudDetectionService.SUSPICIOUS_AMOUNT_THRESHOLD + 100)
                .toList();
        if (highLimitCards.isEmpty()) {
            highLimitCards = List.of(createSeedCard("Client Premium", FraudDetectionService.SUSPICIOUS_AMOUNT_THRESHOLD + 500));
        }

        int accepted = 0;
        int refused = 0;
        int suspicious = 0;
        String[] merchants = {"Monoprix", "SNCF Connect", "Apple Store", "Amazon", "Hotel Europe", "ATM Paris"};
        TransactionChannel[] channels = {TransactionChannel.ONLINE, TransactionChannel.POS, TransactionChannel.ONLINE, TransactionChannel.POS, TransactionChannel.ATM};

        for (int index = 0; index < count; index++) {
            int trafficProfile = random.nextInt(100);
            Card card;
            double amount;

            if (trafficProfile < 88) {
                card = activeCards.get(random.nextInt(activeCards.size()));
                amount = randomAcceptedAmount(card);
            } else if (trafficProfile < 95) {
                card = highLimitCards.get(random.nextInt(highLimitCards.size()));
                amount = randomSuspiciousAmount(card);
            } else {
                card = activeCards.get(random.nextInt(activeCards.size()));
                amount = randomOverLimitAmount(card);
            }

            String merchant = merchants[random.nextInt(merchants.length)];
            TransactionChannel channel = channels[random.nextInt(channels.length)];
            Transaction transaction = simulatePayment(card.getId(), amount, merchant, channel);

            if (transaction.getStatus() == TransactionStatus.ACCEPTED) {
                accepted++;
            } else if (transaction.getStatus() == TransactionStatus.REFUSED) {
                refused++;
            } else {
                suspicious++;
            }
        }

        return new BatchResult(count, accepted, refused, suspicious);
    }

    private double randomAcceptedAmount(Card card) {
        double limit = card.getLimitAmount();
        if (limit <= 20) {
            return feeService.round(Math.max(1, limit * 0.8));
        }
        double maxAmount = Math.min(limit * 0.75, 950);
        return feeService.round(10 + random.nextDouble() * (maxAmount - 10));
    }

    private double randomSuspiciousAmount(Card card) {
        double maxAmount = card.getLimitAmount();
        double minAmount = FraudDetectionService.SUSPICIOUS_AMOUNT_THRESHOLD + 1;
        return feeService.round(minAmount + random.nextDouble() * (maxAmount - minAmount));
    }

    private double randomOverLimitAmount(Card card) {
        return feeService.round(card.getLimitAmount() + 10 + random.nextDouble() * 300);
    }

    private Card createSeedCard(String holderName, double limitAmount) {
        LocalDate creationDate = LocalDate.now();
        Card card = Card.builder()
                .holderName(holderName)
                .limitAmount(limitAmount)
                .cardNumber("4970 " + random.nextInt(1000, 9999) + " " + random.nextInt(1000, 9999) + " " + random.nextInt(1000, 9999))
                .cardType(CardType.VIRTUAL)
                .status(CardStatus.ACTIVE)
                .creationDate(creationDate)
                .expiryDate(creationDate.plusYears(5))
                .build();
        return cardRepository.save(card);
    }

    public record BatchResult(int total, int accepted, int refused, int suspicious) {
    }
}
