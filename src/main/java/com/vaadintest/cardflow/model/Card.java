package com.vaadintest.cardflow.model;


import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PostLoad;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Card {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Customer customer;

    private String holderName;

    private String cardNumber;

    @Enumerated(EnumType.STRING)
    private CardStatus status;

    @Enumerated(EnumType.STRING)
    private CardType cardType;

    private double limitAmount;

    private boolean oneTimeUse;

    private double oneTimeAmount;

    private boolean used;

    private LocalDate creationDate;

    private LocalDate expiryDate;

    @PrePersist
    void initializeDates() {
        initializeDefaults();
    }

    @PreUpdate
    @PostLoad
    void initializeDefaults() {
        if (cardType == null) {
            cardType = CardType.VIRTUAL;
        }
        if (status == null) {
            status = cardType == CardType.PHYSICAL ? CardStatus.INACTIVE : CardStatus.ACTIVE;
        }
        if (creationDate == null) {
            creationDate = LocalDate.now();
        }
        if (expiryDate == null) {
            expiryDate = creationDate.plusYears(5);
        }
    }

    public boolean isPaymentAllowed() {
        return status != null && status.allowsPayment() && (expiryDate == null || !expiryDate.isBefore(LocalDate.now()));
    }

    public String getDisplayHolderName() {
        if (holderName != null && !holderName.isBlank()) {
            return holderName;
        }
        if (customer != null) {
            return customer.getFullName();
        }
        return "-";
    }

    public String getMaskedCardNumber() {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }
        String lastDigits = cardNumber.replace(" ", "");
        return "**** **** **** " + lastDigits.substring(lastDigits.length() - 4);
    }
}
