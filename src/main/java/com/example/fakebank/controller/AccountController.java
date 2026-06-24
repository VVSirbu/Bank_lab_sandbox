package com.example.fakebank.controller;

import com.example.fakebank.dto.AccountResponse;
import com.example.fakebank.dto.BalanceResponse;
import com.example.fakebank.dto.CreateAccountRequest;
import com.example.fakebank.dto.MoneyOperationRequest;
import com.example.fakebank.dto.TransactionResponse;
import com.example.fakebank.security.AppUserDetails;
import com.example.fakebank.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/accounts")
@Tag(name = "Accounts", description = "Client account operations")
@SecurityRequirement(name = "bearerAuth")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    @Operation(summary = "Create account", description = "Creates an account for the authenticated client in one of the fictional currencies.")
    public AccountResponse createAccount(
            @AuthenticationPrincipal AppUserDetails userDetails,
            @Valid @RequestBody CreateAccountRequest request
    ) {
        return accountService.createAccount(userDetails.getId(), request);
    }

    @GetMapping
    @Operation(summary = "Get account list", description = "Returns all accounts owned by the authenticated client.")
    public List<AccountResponse> getAccounts(@AuthenticationPrincipal AppUserDetails userDetails) {
        return accountService.getAccounts(userDetails.getId());
    }

    @GetMapping("/{accountId}/balance")
    @Operation(summary = "Get account balance", description = "Returns the balance for one account owned by the authenticated client.")
    public BalanceResponse getBalance(
            @AuthenticationPrincipal AppUserDetails userDetails,
            @PathVariable Long accountId
    ) {
        return accountService.getBalance(userDetails.getId(), accountId);
    }

    @PostMapping("/{accountId}/deposit")
    @Operation(summary = "Deposit money", description = "Adds money to an account owned by the authenticated client.")
    public AccountResponse deposit(
            @AuthenticationPrincipal AppUserDetails userDetails,
            @PathVariable Long accountId,
            @Valid @RequestBody MoneyOperationRequest request
    ) {
        return accountService.deposit(userDetails.getId(), accountId, request);
    }

    @PostMapping("/{accountId}/withdraw")
    @Operation(summary = "Withdraw money", description = "Subtracts money from an account owned by the authenticated client.")
    public AccountResponse withdraw(
            @AuthenticationPrincipal AppUserDetails userDetails,
            @PathVariable Long accountId,
            @Valid @RequestBody MoneyOperationRequest request
    ) {
        return accountService.withdraw(userDetails.getId(), accountId, request);
    }

    @GetMapping("/transactions")
    @Operation(summary = "Get all transaction history", description = "Returns transaction history for all accounts owned by the authenticated client.")
    public List<TransactionResponse> getAllTransactions(@AuthenticationPrincipal AppUserDetails userDetails) {
        return accountService.getTransactions(userDetails.getId(), null);
    }

    @GetMapping("/{accountId}/transactions")
    @Operation(summary = "Get account transaction history", description = "Returns transaction history for one account owned by the authenticated client.")
    public List<TransactionResponse> getAccountTransactions(
            @AuthenticationPrincipal AppUserDetails userDetails,
            @PathVariable Long accountId
    ) {
        return accountService.getTransactions(userDetails.getId(), accountId);
    }
}
