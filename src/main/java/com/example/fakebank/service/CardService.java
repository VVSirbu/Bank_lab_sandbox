package com.example.fakebank.service;

import com.example.fakebank.dto.CardPaymentRequest;
import com.example.fakebank.dto.CardResponse;
import com.example.fakebank.dto.CreateCardRequest;
import com.example.fakebank.dto.CreateCardResponse;
import com.example.fakebank.entity.Account;
import com.example.fakebank.entity.BankCard;
import com.example.fakebank.entity.BankTransaction;
import com.example.fakebank.entity.CardStatus;
import com.example.fakebank.entity.TransactionType;
import com.example.fakebank.exception.ApiException;
import com.example.fakebank.repository.AccountRepository;
import com.example.fakebank.repository.CardRepository;
import com.example.fakebank.repository.TransactionRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.HexFormat;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CardService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final CardRepository cardRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;

    public CardService(
            CardRepository cardRepository,
            AccountRepository accountRepository,
            TransactionRepository transactionRepository
    ) {
        this.cardRepository = cardRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public CreateCardResponse createCard(Long ownerId, CreateCardRequest request) {
        Account account = getOwnedAccount(ownerId, request.accountId());
        GeneratedCard generatedCard = generateUniqueCardNumber();
        LocalDate expiresAt = LocalDate.now().plusYears(4).withDayOfMonth(1);

        BankCard card = cardRepository.save(new BankCard(
                generatedCard.hash(),
                generatedCard.number().substring(generatedCard.number().length() - 4),
                expiresAt,
                account
        ));

        return new CreateCardResponse(
                card.getId(),
                account.getId(),
                generatedCard.number(),
                mask(card.getLast4()),
                expiresAt.getMonthValue(),
                expiresAt.getYear(),
                card.getStatus(),
                account.getCurrency()
        );
    }

    @Transactional(readOnly = true)
    public List<CardResponse> getCards(Long ownerId) {
        return cardRepository.findAllByAccountOwnerIdOrderByIdAsc(ownerId)
                .stream()
                .map(this::toCardResponse)
                .toList();
    }

    @Transactional
    public CardResponse blockCard(Long ownerId, Long cardId) {
        BankCard card = getOwnedCard(ownerId, cardId);
        card.block();
        return toCardResponse(card);
    }

    @Transactional
    public CardResponse unblockCard(Long ownerId, Long cardId) {
        BankCard card = getOwnedCard(ownerId, cardId);
        if (card.getStatus() == CardStatus.EXPIRED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Expired card cannot be unblocked");
        }
        card.unblock();
        return toCardResponse(card);
    }

    @Transactional
    public CardResponse pay(Long ownerId, Long cardId, CardPaymentRequest request) {
        BankCard card = getOwnedCard(ownerId, cardId);
        if (card.getStatus() != CardStatus.ACTIVE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Card is not active");
        }
        if (card.getExpiresAt().isBefore(LocalDate.now().withDayOfMonth(1))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Card is expired");
        }

        Account account = card.getAccount();
        BigDecimal amount = request.amount().setScale(2, RoundingMode.HALF_UP);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Not enough money on account");
        }

        account.withdraw(amount);
        transactionRepository.save(new BankTransaction(
                account,
                TransactionType.CARD_PAYMENT,
                amount,
                "Card payment at " + request.merchant()
        ));
        return toCardResponse(card);
    }

    private Account getOwnedAccount(Long ownerId, Long accountId) {
        return accountRepository.findByIdAndOwnerId(accountId, ownerId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Account not found"));
    }

    private BankCard getOwnedCard(Long ownerId, Long cardId) {
        return cardRepository.findByIdAndAccountOwnerId(cardId, ownerId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Card not found"));
    }

    private GeneratedCard generateUniqueCardNumber() {
        String number;
        String hash;
        do {
            number = generateLuhnCardNumber();
            hash = sha256(number);
        } while (cardRepository.existsByCardNumberHash(hash));
        return new GeneratedCard(number, hash);
    }

    private String generateLuhnCardNumber() {
        StringBuilder partial = new StringBuilder("9799");
        while (partial.length() < 15) {
            partial.append(RANDOM.nextInt(10));
        }
        return partial.append(calculateLuhnCheckDigit(partial.toString())).toString();
    }

    private int calculateLuhnCheckDigit(String value) {
        int sum = 0;
        boolean doubleDigit = true;
        for (int i = value.length() - 1; i >= 0; i--) {
            int digit = Character.digit(value.charAt(i), 10);
            if (doubleDigit) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            doubleDigit = !doubleDigit;
        }
        return (10 - (sum % 10)) % 10;
    }

    private String sha256(String value) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception exception) {
            throw new IllegalStateException("Cannot hash card number", exception);
        }
    }

    private CardResponse toCardResponse(BankCard card) {
        return new CardResponse(
                card.getId(),
                card.getAccount().getId(),
                mask(card.getLast4()),
                card.getExpiresAt().getMonthValue(),
                card.getExpiresAt().getYear(),
                card.getStatus(),
                card.getAccount().getCurrency()
        );
    }

    private String mask(String last4) {
        return "**** **** **** " + last4;
    }

    private record GeneratedCard(String number, String hash) {
    }
}
