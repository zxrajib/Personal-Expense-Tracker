package com.razib.expensetracker.module.expense.repository;

import java.math.BigDecimal;
import java.util.List;


import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;

import com.razib.expensetracker.module.expense.entity.Expense;

import org.springframework.data.domain.Pageable;

public interface ExpenseRepository
        extends JpaRepository<Expense, Long> {

    // Find by category
    List<Expense> findByCategoryIgnoreCase(String category);

    // Search by title
    List<Expense> findByTitleContainingIgnoreCase(String title);

    // Search by title or category
    List<Expense> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(
        String title,
        String category
    );

    // Filter by minimum amount
    List<Expense> findByAmountGreaterThanEqual(BigDecimal amount);

    // Filter by amount range
    List<Expense> findByAmountBetween(
        BigDecimal minAmount,
        BigDecimal maxAmount
    );

    // Search with pagination
    Page<Expense> findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(
        String title,
        String category,
        Pageable pageable
    );
}
