package com.razib.expensetracker.modules.category.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CategoryRequest(
    @NotBlank(message = "Name is required") @Size(max = 50) String name,
    @Size(max = 255) String description,
    @Size(max = 20) String color,
    @Size(max = 50) String icon,
    Boolean active
) {}
