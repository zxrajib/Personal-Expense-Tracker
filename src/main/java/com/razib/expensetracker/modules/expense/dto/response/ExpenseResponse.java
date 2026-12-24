package com.razib.expensetracker.modules.expense.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.ToString;

@Getter
@AllArgsConstructor
@ToString
public class ExpenseResponse {

    private final long id;
    private final String title;
    private final BigDecimal amount;
    private final String category;
    private final LocalDate expenseDate;
    private final Instant createdAt;
    private final Instant updatedAt;
    private final Long categoryId;

}
