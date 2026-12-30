
package com.razib.expensetracker.modules.auth.service;

import java.time.Instant;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;

import com.razib.expensetracker.modules.user.entity.User;
import com.razib.expensetracker.modules.user.repository.UserRepository;

import com.razib.expensetracker.modules.auth.dto.request.RegisterRequest;
import com.razib.expensetracker.modules.auth.dto.request.LoginRequest;

import com.razib.expensetracker.modules.auth.dto.response.AuthResponse;
import com.razib.expensetracker.modules.auth.dto.response.UserResponse;

@Service
@Transactional(readOnly = true)
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final JwtEncoder jwtEncoder;

    private final String dummyHash;

    // 15 minutes
    private static final long TOKEN_EXPIRY = 900;


    // Constructor Dependency Injection
    public AuthService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder,
        JwtEncoder jwtEncoder
    ) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;

        this.dummyHash = passwordEncoder.encode(
            UUID.randomUUID().toString()
        );
    }


    // ========================================
    // PUBLIC METHODS
    // ========================================


    // 1. Registration
    @Transactional
    public UserResponse register(RegisterRequest request) {

        String email = normalizeEmail(request.email());

        // BCrypt password byte limit
        if (tooLong(request.password())) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Password must not exceed 72 UTF-8 bytes"
            );
        }

        // Duplicate email validation
        if (userRepository.existsByEmail(email)) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Email is already registered"
            );
        }

        // Hash password
        String encodedPassword =
            passwordEncoder.encode(request.password());

        // Create user
        User user = new User(
            request.name().strip(),
            email,
            encodedPassword
        );

        // Save user
        User savedUser =
            userRepository.saveAndFlush(user);

        return toResponse(savedUser);
    }


    // 2. Login
    public AuthResponse login(LoginRequest request) {

        if (tooLong(request.password())) {
            throw invalidCredentials();
        }

        // Find user by email
        String email = normalizeEmail(request.email());

        User user = userRepository.findByEmail(email)
            .orElse(null);

        // Verify password
        boolean matches = passwordEncoder.matches(
            request.password(),
            user == null
                ? dummyHash
                : user.getPasswordHash()
        );

        if (user == null || !matches || !user.isActive()) {
            throw invalidCredentials();
        }

        // Generate JWT
        String token = generateToken(user);

        return new AuthResponse(
            token,
            "Bearer",
            TOKEN_EXPIRY,
            toResponse(user)
        );
    }


    // 3. Get current authenticated user
    public UserResponse getCurrentUser(Long id) {

        User user = userRepository.findById(id)
            .orElseThrow(this::invalidCredentials);

        if (!user.isActive()) {
            throw invalidCredentials();
        }

        return toResponse(user);
    }


    // ========================================
    // PRIVATE HELPER METHODS
    // ========================================


    // Generate JWT token
    private String generateToken(User user) {

        Instant now = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer("expense-tracker-api")
            .issuedAt(now)
            .expiresAt(now.plusSeconds(TOKEN_EXPIRY))
            .subject(user.getId().toString())
            .build();

        JwsHeader header = JwsHeader
            .with(MacAlgorithm.HS256)
            .build();

        return jwtEncoder.encode(
            JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }


    // Convert entity to response DTO
    private UserResponse toResponse(User user) {

        return new UserResponse(
            user.getId(),
            user.getName(),
            user.getEmail(),
            user.getCreatedAt()
        );
    }


    // Normalize email
    private static String normalizeEmail(String email) {

        return email.strip()
            .toLowerCase(Locale.ROOT);
    }


    // Check password byte length
    private static boolean tooLong(String password) {

        return password.getBytes(
            StandardCharsets.UTF_8
        ).length > 72;
    }


    // Common authentication exception
    private ResponseStatusException invalidCredentials() {

        return new ResponseStatusException(
            HttpStatus.UNAUTHORIZED,
            "Invalid credentials"
        );
    }
}
