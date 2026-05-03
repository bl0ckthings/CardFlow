package com.vaadintest.cardflow.model;

public enum CardStatus {
    ACTIVE,
    INACTIVE,
    BLOCKED,
    SUSPENDED,
    CANCELLED,
    EXPIRED;

    public boolean allowsPayment() {
        return this == ACTIVE;
    }
}
