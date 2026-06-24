package com.example.fakebank.entity;

public enum CurrencyCode {
    LUM("Luma"),
    ATHR("Athenor"),
    CSMR("Cosmara");

    private final String displayName;

    CurrencyCode(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
