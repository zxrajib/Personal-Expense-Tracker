package com.razib.expensetracker.service;

import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.razib.expensetracker.entity.Expense;
import com.razib.expensetracker.exception.ResourceNotFoundException;
import com.razib.expensetracker.dto.response.ExpenseResponse;
import com.razib.expensetracker.dto.response.PageResponse;
import com.razib.expensetracker.dto.request.ExpenseRequest;
import com.razib.expensetracker.repository.ExpenseRepository;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    // Constructor Dependency Injection
    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    // Create expense
    public ExpenseResponse createExpense(ExpenseRequest request) {

        Expense expense = new Expense(
            request.getTitle(),
            request.getAmount(),
            request.getCategory(),
            request.getExpenseDate()
        );

        Expense savedExpense = expenseRepository.save(expense);

        return toResponse(savedExpense);
    }

    // Get all expenses or search
    public List<ExpenseResponse> searchExpense(String search) {

        List<Expense> expenses;

        if (search == null || search.isBlank()) {

            expenses = expenseRepository.findAll();

        } else {

            expenses = expenseRepository
                .findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(
                    search.trim(),
                    search.trim()
                );
        }

        return expenses.stream()
            .map(this::toResponse)
            .toList();
    }

    // Get expense by ID
    public ExpenseResponse getExpenseById(Long id) {

        Expense expense = findExpense(id);

        return toResponse(expense);
    }

    // Update expense
    public ExpenseResponse updateExpense(
        Long id,
        ExpenseRequest request
    ) {

        Expense expense = findExpense(id);

        expense.setTitle(request.getTitle());
        expense.setAmount(request.getAmount());
        expense.setCategory(request.getCategory());
        expense.setExpenseDate(request.getExpenseDate());

        Expense updatedExpense = expenseRepository.save(expense);

        return toResponse(updatedExpense);
    }

    // Delete expense
    public void deleteExpense(Long id) {

        Expense expense = findExpense(id);

        expenseRepository.delete(expense);
    }

    // NEW: Pagination, sorting and searching
    public PageResponse<ExpenseResponse> getPaginatedExpenses(
        String search,
        int page,
        int size,
        String sortBy,
        String direction
    ) {

        // Validate pagination parameters
        if (page < 0 || size < 1 || size > 100) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid page or size"
            );
        }

        // Allowed sorting fields
        Set<String> allowedFields = Set.of(
            "id",
            "title",
            "amount",
            "category",
            "expenseDate",
            "createdAt",
            "updatedAt"
        );

        if (!allowedFields.contains(sortBy)) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid sorting field"
            );
        }

        // Validate sorting direction
        if (!direction.equalsIgnoreCase("asc")
            && !direction.equalsIgnoreCase("desc")) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Direction must be asc or desc"
            );
        }

        // Create sorting configuration
        Sort sort = Sort.by(
            Sort.Direction.fromString(direction),
            sortBy
        );

        // Maintain stable sorting
        if (!sortBy.equals("id")) {
            sort = sort.and(Sort.by("id"));
        }

        // Create pagination configuration
        Pageable pageable = PageRequest.of(
            page,
            size,
            sort
        );

        Page<Expense> expensePage;

        // Search with pagination
        if (search == null || search.isBlank()) {

            expensePage = expenseRepository.findAll(pageable);

        } else {

            expensePage = expenseRepository
                .findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(
                    search.trim(),
                    search.trim(),
                    pageable
                );
        }

        // Convert Entity to DTO
        Page<ExpenseResponse> responsePage = expensePage
            .map(this::toResponse);

        // Return pagination response
        return new PageResponse<>(
            responsePage.getContent(),
            responsePage.getNumber(),
            responsePage.getSize(),
            responsePage.getTotalElements(),
            responsePage.getTotalPages(),
            responsePage.isFirst(),
            responsePage.isLast()
        );
    }

    // Common method to find expense
    private Expense findExpense(Long id) {

        return expenseRepository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Expense with ID " + id + " not found"
                )
            );
    }

    // Convert Entity to Response DTO
    private ExpenseResponse toResponse(Expense expense) {

        return new ExpenseResponse(
            expense.getId(),
            expense.getTitle(),
            expense.getAmount(),
            expense.getCategory(),
            expense.getExpenseDate(),
            expense.getCreatedAt(),
            expense.getUpdatedAt()
        );
    }
}