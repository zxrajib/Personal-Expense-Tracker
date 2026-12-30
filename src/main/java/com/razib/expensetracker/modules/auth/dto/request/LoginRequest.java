
package com.razib.expensetracker.modules.auth.dto.request;

import jakarta.validation.constraints.*;

public record LoginRequest(

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email address")
    @Size(max = 255)
    String email,

    @NotBlank(message = "Password is required")
    @Size(max = 72)
    String password

) {}
