package com.example.fakebank.dto;

import com.example.fakebank.entity.CardStatus;
import com.example.fakebank.entity.CurrencyCode;

public record CreateCardResponse(
        Long id,
        Long accountId,
        String cardNumber,
        String maskedNumber,
        int expiryMonth,
        int expiryYear,
        CardStatus status,
        CurrencyCode currency
) {
}
