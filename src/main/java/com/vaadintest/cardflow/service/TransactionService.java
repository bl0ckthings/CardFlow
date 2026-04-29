package com.vaadintest.cardflow.service;

import com.vaadintest.cardflow.model.Card;
import com.vaadintest.cardflow.model.Transaction;
import com.vaadintest.cardflow.model.TransactionStatus;
import com.vaadintest.cardflow.repository.CardRepository;
import com.vaadintest.cardflow.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TransactionService {
    private final TransactionRepository transactionRepository;
    private final CardRepository cardRepository;
    private final FraudDetectionService fraudDetectionService;

    public TransactionService(TransactionRepository transactionRepository, CardRepository cardRepository, FraudDetectionService fraudDetectionService) {
        this.transactionRepository = transactionRepository;
        this.cardRepository = cardRepository;
        this.fraudDetectionService = fraudDetectionService;
    }

    public List<Transaction> getTransactions() {
        return transactionRepository.findAll();
    }

    public Transaction simulatePayment(Long cardId, double amount,String merchant) {
        Card card = cardRepository.findById(cardId)
                .orElseThrow(() -> new RuntimeException("Card Not Found"));

        TransactionStatus status;

        if (!card.isActive()) {
            status = TransactionStatus.REFUSED;
        } else if (amount > card.getLimitAmount()) {
            status = TransactionStatus.REFUSED;
        } else if (fraudDetectionService.isSuspicious(card, amount)) {
            status = TransactionStatus.SUSPICIOUS;
        } else {
            status = TransactionStatus.ACCEPTED;
        }
        Transaction transaction = Transaction.builder()
                .card(card)
                .amount(amount)
                .merchant(merchant)
                .date(LocalDateTime.now())
                .status(status)
                .build();
        return transactionRepository.save(transaction);
    }

    public long countAll() {
        return transactionRepository.count();

    }

    public long countSuspiciousOrRefused() {
        return transactionRepository.findAll()
                .stream()
                .filter(transaction -> transaction.getStatus().name().equals("SUSPICIOUS")  || transaction.getStatus().name().equals("REFUSED"))
                .count();
    }
}
