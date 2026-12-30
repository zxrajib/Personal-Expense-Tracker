
package com.razib.expensetracker.modules.income.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.*;

public record IncomeRequest(

    @NotBlank(message = "Title is required")
    @Size(
        max = 100,
        message = "Title must not exceed 100 characters"
    )
    String title,

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than zero")
    @Digits(integer = 10, fraction = 2)
    BigDecimal amount,

    @NotNull(message = "Category ID is required")
    @Positive(message = "Category ID must be positive")
    Long categoryId,

    @NotNull(message = "Income date is required")
    LocalDate incomeDate,

    @Size(
        max = 255,
        message = "Description must not exceed 255 characters"
    )
    String description

) {}
