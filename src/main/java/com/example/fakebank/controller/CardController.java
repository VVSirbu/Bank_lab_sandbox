package com.example.fakebank.controller;

import com.example.fakebank.dto.CardPaymentRequest;
import com.example.fakebank.dto.CardResponse;
import com.example.fakebank.dto.CreateCardRequest;
import com.example.fakebank.dto.CreateCardResponse;
import com.example.fakebank.security.AppUserDetails;
import com.example.fakebank.service.CardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cards")
@Tag(name = "Cards", description = "Training card operations linked to bank accounts")
@SecurityRequirement(name = "bearerAuth")
public class CardController {

    private final CardService cardService;

    public CardController(CardService cardService) {
        this.cardService = cardService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Issue card", description = "Creates a card linked to one account. The full card number is returned only once.")
    public CreateCardResponse createCard(
            @AuthenticationPrincipal AppUserDetails userDetails,
            @Valid @RequestBody CreateCardRequest request
    ) {
        return cardService.createCard(userDetails.getId(), request);
    }

    @GetMapping
    @Operation(summary = "Get card list", description = "Returns cards owned by the authenticated client. Only masked card numbers are returned.")
    public List<CardResponse> getCards(@AuthenticationPrincipal AppUserDetails userDetails) {
        return cardService.getCards(userDetails.getId());
    }

    @PostMapping("/{cardId}/block")
    @Operation(summary = "Block card", description = "Blocks an active card.")
    public CardResponse blockCard(
            @AuthenticationPrincipal AppUserDetails userDetails,
            @PathVariable Long cardId
    ) {
        return cardService.blockCard(userDetails.getId(), cardId);
    }

    @PostMapping("/{cardId}/unblock")
    @Operation(summary = "Unblock card", description = "Returns a blocked card to active status.")
    public CardResponse unblockCard(
            @AuthenticationPrincipal AppUserDetails userDetails,
            @PathVariable Long cardId
    ) {
        return cardService.unblockCard(userDetails.getId(), cardId);
    }

    @PostMapping("/{cardId}/pay")
    @Operation(summary = "Pay by card", description = "Runs a training card payment and withdraws money from the linked account.")
    public CardResponse pay(
            @AuthenticationPrincipal AppUserDetails userDetails,
            @PathVariable Long cardId,
            @Valid @RequestBody CardPaymentRequest request
    ) {
        return cardService.pay(userDetails.getId(), cardId, request);
    }
}
