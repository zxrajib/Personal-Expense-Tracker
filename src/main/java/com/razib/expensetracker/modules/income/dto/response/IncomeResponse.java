
package com.razib.expensetracker.modules.income.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public record IncomeResponse(

    Long id,

    String title,

    BigDecimal amount,

    Long categoryId,

    String category,

    LocalDate incomeDate,

    String description,

    Instant createdAt,

    Instant updatedAt

) {}
