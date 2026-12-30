
package com.razib.expensetracker.modules.auth.dto.request;

import jakarta.validation.constraints.*;

public record RegisterRequest(

    @NotBlank(message = "Name is required")
    @Size(max = 100)
    String name,

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email address")
    @Size(max = 255)
    String email,

    @NotBlank(message = "Password is required")
    @Size(min = 12, max = 72)
    String password

) {}
