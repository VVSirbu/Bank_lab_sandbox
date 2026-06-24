package com.example.fakebank.dto;

import com.example.fakebank.entity.CurrencyCode;
import java.math.BigDecimal;

public record BalanceResponse(
        Long accountId,
        CurrencyCode currency,
        BigDecimal balance
) {
}
