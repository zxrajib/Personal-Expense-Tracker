package com.razib.expensetracker.modules.expense.repository;

import java.math.BigDecimal;
import java.util.List;


import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;

import com.razib.expensetracker.modules.expense.entity.Expense;

import org.springframework.data.domain.Pageable;

public interface ExpenseRepository
        extends JpaRepository<Expense, Long> {

    List<Expense> findByCategoryRefIsNull();
    List<Expense> findByCategoryRef_Id(Long categoryId);
    boolean existsByCategoryRef_Id(Long categoryId);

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
