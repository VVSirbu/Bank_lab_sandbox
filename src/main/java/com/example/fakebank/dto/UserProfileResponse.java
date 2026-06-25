package com.example.fakebank.dto;

public record UserProfileResponse(
        Long id,
        String username,
        String role
) {
}
