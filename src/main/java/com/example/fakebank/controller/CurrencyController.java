package com.example.fakebank.controller;

import com.example.fakebank.dto.CurrencyInfoResponse;
import com.example.fakebank.entity.CurrencyCode;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Arrays;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/currencies")
@Tag(name = "Currencies", description = "Public list of supported fictional currencies")
public class CurrencyController {

    @GetMapping
    @Operation(summary = "Get supported currencies", description = "Returns currency codes and names supported by Lexora Bank.")
    public List<CurrencyInfoResponse> getCurrencies() {
        return Arrays.stream(CurrencyCode.values())
                .map(currency -> new CurrencyInfoResponse(currency.name(), currency.getDisplayName()))
                .toList();
    }
}
