package com.razib.expensetracker.dto.response;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

public class ExpenseResponse {

    private final long id;
    private final String title;
    private final BigDecimal amount;
    private final String category;
    private final LocalDate expenseDate;
    private final Instant createdAt;
    private final Instant updatedAt;

    public ExpenseResponse(
        long id,
        String title,
        BigDecimal amount,
        String category,
        LocalDate expenseDate,
        Instant createdAt,
        Instant updatedAt
    ) {
        this.id = id;
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.expenseDate = expenseDate;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCategory() {
        return category;
    }

     public LocalDate getExpenseDate() {
        return expenseDate;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }


    @Override
    public String toString() {
    return "ExpenseResponse{" +
        "id=" + id +
        ", title=" + title +
        ", amount=" + amount +
        ", category=" + category +
        ", expenseDate=" + expenseDate +
        ", createdAt=" + createdAt +
        ", updatedAt=" + updatedAt +
        '}';
    }
}
