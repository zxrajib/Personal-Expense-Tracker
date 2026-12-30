
package com.razib.expensetracker.modules.auth.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import com.razib.expensetracker.modules.auth.service.AuthService;

import com.razib.expensetracker.modules.auth.dto.request.RegisterRequest;
import com.razib.expensetracker.modules.auth.dto.request.LoginRequest;

import com.razib.expensetracker.modules.auth.dto.response.AuthResponse;
import com.razib.expensetracker.modules.auth.dto.response.UserResponse;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/auth")
@Tag(
    name = "Authentication Management",
    description = "APIs for user registration and login"
)
public class AuthController {

    private final AuthService authService;


    // 1. Registration
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register a new user")
    public UserResponse register(

        @Valid @RequestBody RegisterRequest request

    ) {

        return authService.register(request);
    }


    // 2. Login
    @PostMapping("/login")
    @Operation(summary = "Login with email and password")
    public ResponseEntity<AuthResponse> login(

        @Valid @RequestBody LoginRequest request

    ) {

        return ResponseEntity.ok()
            .cacheControl(CacheControl.noStore())
            .body(authService.login(request));
    }


    // 3. Current User
    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Get authenticated user details")
    public UserResponse me(

        @AuthenticationPrincipal Jwt jwt

    ) {

        Long userId = Long.valueOf(jwt.getSubject());

        return authService.getCurrentUser(userId);
    }
}
