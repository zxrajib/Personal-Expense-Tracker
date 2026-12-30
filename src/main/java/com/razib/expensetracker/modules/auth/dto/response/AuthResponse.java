
package com.razib.expensetracker.modules.auth.dto.response;

public record AuthResponse(

    String accessToken,
    String tokenType,
    long expiresIn,
    UserResponse user

) {}
