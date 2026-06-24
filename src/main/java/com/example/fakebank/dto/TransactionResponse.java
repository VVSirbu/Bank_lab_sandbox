package com.example.fakebank.dto;

import com.example.fakebank.entity.CurrencyCode;
import com.example.fakebank.entity.TransactionType;
import java.math.BigDecimal;
import java.time.Instant;

public record TransactionResponse(
        Long id,
        Long accountId,
        TransactionType type,
        BigDecimal amount,
        CurrencyCode currency,
        String description,
        Instant createdAt
) {
}
