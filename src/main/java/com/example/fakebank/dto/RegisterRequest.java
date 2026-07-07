package com.example.fakebank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(min = 3, max = 80) String username,
        @NotBlank
        @Size(min = 6, max = 100)
        @Pattern(
                regexp = "^(?=.*\\p{L})(?=.*\\d).+$",
                message = "Password must contain at least one letter and one digit"
        )
        String password
) {
}
