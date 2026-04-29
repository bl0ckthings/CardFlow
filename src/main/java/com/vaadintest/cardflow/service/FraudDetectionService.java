package com.vaadintest.cardflow.service;

import com.vaadintest.cardflow.model.Card;
import org.springframework.stereotype.Service;

@Service
public class FraudDetectionService {
    public boolean isSuspicious(Card card, double amount) {
        return amount > 1000;
    }
}
