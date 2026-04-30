package com.vaadintest.cardflow.model;


import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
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

    private String holderName;

    private String cardNumber;

    private boolean active;

    private double limitAmount;

    private boolean oneTimeUse;

    private double oneTimeAmount;

    private boolean used;

    private LocalDate creationDate;

    private LocalDate expiryDate;

    @PrePersist
    void initializeDates() {
        if (creationDate == null) {
            creationDate = LocalDate.now();
        }
        if (expiryDate == null) {
            expiryDate = creationDate.plusYears(5);
        }
    }

    public String getMaskedCardNumber() {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }
        String lastDigits = cardNumber.replace(" ", "");
        return "**** **** **** " + lastDigits.substring(lastDigits.length() - 4);
    }
}
