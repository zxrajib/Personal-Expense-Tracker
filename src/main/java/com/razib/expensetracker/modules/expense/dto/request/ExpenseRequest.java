package com.razib.expensetracker.modules.expense.dto.request;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseRequest {

    @NotBlank(message ="Title is required")
    @Size(
        max = 100,
        message = "Title must not exceed 100 characters"
    )
    private String title;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than zero")
    @Digits(
        integer = 10,
        fraction = 2,
        message = "Amount must have a maximum of 10 integer and 2 decimal digits"
    )
    private BigDecimal amount;

    @Size(
        max = 50,
        message = "Category must not exceed 50 characters"
    )
    private String category;

    @Positive(message = "Category ID must be positive")
    private Long categoryId;

    @jakarta.validation.constraints.AssertTrue(message = "Category or categoryId is required")
    public boolean isCategoryProvided() {
        return categoryId != null || (category != null && !category.isBlank());
    }

    @NotNull(message = "Expense date is required")
    private LocalDate expenseDate;
}
