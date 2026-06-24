package com.example.fakebank.dto;

import java.util.List;

public record ProjectInfoResponse(
        String name,
        String version,
        String shortDescription,
        String story,
        List<CurrencyInfoResponse> currencies,
        List<String> features,
        String swaggerUrl
) {
}
