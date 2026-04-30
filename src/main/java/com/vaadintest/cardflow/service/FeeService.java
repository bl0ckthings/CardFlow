package com.vaadintest.cardflow.service;

import com.vaadintest.cardflow.model.TransactionChannel;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FeeService {

    public static final double DEFAULT_FIXED_FEE = 0.10;
    public static final double DEFAULT_VARIABLE_RATE = 0.009;

    private static final FeeRule CARD_WALLET_EUROPE_RULE =
            new FeeRule("Frais de transaction par carte et wallets", "Europe", DEFAULT_FIXED_FEE, DEFAULT_VARIABLE_RATE);
    private static final FeeRule ATM_RULE =
            new FeeRule("Retrait ATM", "Europe", 0, 0);

    private final List<FeeRule> rules = List.of(
            CARD_WALLET_EUROPE_RULE,
            new FeeRule("Cartes Entreprise (B2B)", "Europe", DEFAULT_FIXED_FEE, 0.018),
            new FeeRule("Visa, Mastercard", "Hors Europe", DEFAULT_FIXED_FEE, 0.032),
            ATM_RULE
    );

    public double calculateFee(double amount, FeeRule rule) {
        if (amount <= 0 || rule == null) {
            return 0;
        }
        return round(rule.fixedFee() + calculateVariableFee(amount, rule));
    }

    public FeeRule resolveRule(TransactionChannel channel) {
        if (channel == TransactionChannel.ATM) {
            return ATM_RULE;
        }
        return CARD_WALLET_EUROPE_RULE;
    }

    public double calculateVariableFee(double amount, FeeRule rule) {
        if (amount <= 0 || rule == null) {
            return 0;
        }
        return round(amount * rule.variableRate());
    }

    public double calculateNetAmount(double amount, double fee) {
        return round(amount - fee);
    }

    public List<FeeRule> getRules() {
        return rules;
    }

    public double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    public record FeeRule(String product, String zone, double fixedFee, double variableRate) {
        public String variableRateLabel() {
            return String.format("+ %.2f %%", variableRate * 100);
        }
    }
}
