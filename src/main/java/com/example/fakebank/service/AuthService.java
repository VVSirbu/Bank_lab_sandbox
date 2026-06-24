package com.example.fakebank.service;

import com.example.fakebank.dto.AuthResponse;
import com.example.fakebank.dto.LoginRequest;
import com.example.fakebank.dto.RegisterRequest;
import com.example.fakebank.entity.Role;
import com.example.fakebank.entity.User;
import com.example.fakebank.exception.ApiException;
import com.example.fakebank.repository.UserRepository;
import com.example.fakebank.security.AppUserDetails;
import com.example.fakebank.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager,
            JwtService jwtService
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String username = request.username().trim().toLowerCase();
        if (userRepository.existsByUsername(username)) {
            throw new ApiException(HttpStatus.CONFLICT, "Username is already taken");
        }
        User user = userRepository.save(new User(
                username,
                passwordEncoder.encode(request.password()),
                Role.CLIENT
        ));
        AppUserDetails userDetails = new AppUserDetails(user);
        return toResponse(userDetails);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.username().trim().toLowerCase(),
                request.password()
        ));
        User user = userRepository.findByUsername(request.username().trim().toLowerCase())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        return toResponse(new AppUserDetails(user));
    }

    private AuthResponse toResponse(AppUserDetails userDetails) {
        return new AuthResponse(
                jwtService.createToken(userDetails),
                "Bearer",
                userDetails.getId(),
                userDetails.getUsername()
        );
    }
}
