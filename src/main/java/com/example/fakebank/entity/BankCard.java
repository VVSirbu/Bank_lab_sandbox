package com.example.fakebank.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;

@Entity
@Table(
        name = "bank_cards",
        uniqueConstraints = @UniqueConstraint(name = "uk_card_number_hash", columnNames = "card_number_hash")
)
public class BankCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "card_number_hash", nullable = false, unique = true, length = 64)
    private String cardNumberHash;

    @Column(nullable = false, length = 4)
    private String last4;

    @Column(nullable = false)
    private LocalDate expiresAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CardStatus status = CardStatus.ACTIVE;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    protected BankCard() {
    }

    public BankCard(String cardNumberHash, String last4, LocalDate expiresAt, Account account) {
        this.cardNumberHash = cardNumberHash;
        this.last4 = last4;
        this.expiresAt = expiresAt;
        this.account = account;
    }

    public Long getId() {
        return id;
    }

    public String getCardNumberHash() {
        return cardNumberHash;
    }

    public String getLast4() {
        return last4;
    }

    public LocalDate getExpiresAt() {
        return expiresAt;
    }

    public CardStatus getStatus() {
        return status;
    }

    public Account getAccount() {
        return account;
    }

    public void block() {
        status = CardStatus.BLOCKED;
    }

    public void unblock() {
        status = CardStatus.ACTIVE;
    }
}
