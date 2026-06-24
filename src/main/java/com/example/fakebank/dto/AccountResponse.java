package com.example.fakebank.dto;

import com.example.fakebank.entity.CurrencyCode;
import java.math.BigDecimal;

public record AccountResponse(
        Long id,
        String accountNumber,
        CurrencyCode currency,
        String currencyName,
        BigDecimal balance
) {
}
