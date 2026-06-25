package com.example.fakebank.dto;

import jakarta.validation.constraints.NotNull;

public record CreateCardRequest(
        @NotNull Long accountId
) {
}
