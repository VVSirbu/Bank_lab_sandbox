package com.example.fakebank.controller;

import com.example.fakebank.dto.TransferRequest;
import com.example.fakebank.security.AppUserDetails;
import com.example.fakebank.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transfers")
@Tag(name = "Transfers", description = "Money transfers between bank accounts")
@SecurityRequirement(name = "bearerAuth")
public class TransferController {

    private final AccountService accountService;

    public TransferController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Transfer money", description = "Transfers money from an owned source account to a target account with the same currency.")
    public void transfer(
            @AuthenticationPrincipal AppUserDetails userDetails,
            @Valid @RequestBody TransferRequest request
    ) {
        accountService.transfer(userDetails.getId(), request);
    }
}
