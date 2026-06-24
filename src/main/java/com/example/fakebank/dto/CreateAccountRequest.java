package com.example.fakebank.dto;

import com.example.fakebank.entity.CurrencyCode;
import jakarta.validation.constraints.NotNull;

public record CreateAccountRequest(
        @NotNull CurrencyCode currency
) {
}
