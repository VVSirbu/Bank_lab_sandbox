package com.example.fakebank.controller;

import com.example.fakebank.dto.UserProfileResponse;
import com.example.fakebank.security.AppUserDetails;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@Tag(name = "Users", description = "Authenticated user profile operations")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    @GetMapping("/me")
    @Operation(summary = "Get current user", description = "Returns profile data for the authenticated user.")
    public UserProfileResponse getCurrentUser(@AuthenticationPrincipal AppUserDetails userDetails) {
        return new UserProfileResponse(
                userDetails.getId(),
                userDetails.getUsername(),
                userDetails.getRole()
        );
    }
}
