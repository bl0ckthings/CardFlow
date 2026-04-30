package com.vaadintest.cardflow.service;

import com.vaadintest.cardflow.model.Card;
import org.springframework.stereotype.Service;

@Service
public class FraudDetectionService {
    public static final double SUSPICIOUS_AMOUNT_THRESHOLD = 2200;

    public boolean isSuspicious(Card card, double amount) {
        return amount > SUSPICIOUS_AMOUNT_THRESHOLD;
    }
}
