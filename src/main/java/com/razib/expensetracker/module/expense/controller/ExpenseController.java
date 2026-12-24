package com.razib.expensetracker.module.expense.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.razib.expensetracker.module.expense.dto.request.ExpenseRequest;
import com.razib.expensetracker.module.expense.dto.response.ExpenseResponse;
import com.razib.expensetracker.module.expense.dto.response.PageResponse;
import com.razib.expensetracker.module.expense.service.ExpenseService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/expenses")
@Tag(
    name = "Expense Management",
    description = "APIs for creating and managing expenses"
)
public class ExpenseController {

    private final ExpenseService expenseService;

    // Constructor Dependency Injection
    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    // Get expense by ID
    @Operation(
        summary = "Get expense by ID",
        description = "Returns a specific expense by its ID"
    )
    @GetMapping("/{id}")
    public ExpenseResponse getExpenseById(
        @PathVariable("id") Long id
    ) {
        return expenseService.getExpenseById(id);
    }

    // Get all expenses or search
    @Operation(
        summary = "Get all expenses",
        description = "Returns all expenses or searches by title and category"
    )
    @GetMapping
    public List<ExpenseResponse> searchExpense(
        @RequestParam(value = "search", required = false) String search
    ) {
        return expenseService.searchExpense(search);
    }

    @Operation(summary = "Get paginated expenses")
    @GetMapping("/page")
    public PageResponse<ExpenseResponse> getPaginatedExpenses(

        @RequestParam(value = "search", required = false)
        String search,

        @RequestParam(value = "page", defaultValue = "0")
        int page,

        @RequestParam(value = "size", defaultValue = "10")
        int size,

        @RequestParam(value = "sortBy", defaultValue = "id")
        String sortBy,

        @RequestParam(value = "direction", defaultValue = "asc")
        String direction

    ) {
        return expenseService.getPaginatedExpenses(
            search,
            page,
            size,
            sortBy,
            direction
        );
    }

    // Create expense
    @Operation(
        summary = "Create a new expense",
        description = "Creates and saves an expense in the database"
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse createExpense(
        @Valid @RequestBody ExpenseRequest request
    ) {
        return expenseService.createExpense(request);
    }

    // Update expense
    @Operation(
        summary = "Update an existing expense",
        description = "Updates expense details by ID"
    )
    @PutMapping("/{id}")
    public ExpenseResponse updateExpense(
        @PathVariable("id") Long id,
        @Valid @RequestBody ExpenseRequest request
    ) {
        return expenseService.updateExpense(id, request);
    }

    // Delete expense
    @Operation(
        summary = "Delete an expense",
        description = "Deletes an existing expense by ID"
    )
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteExpense(
        @PathVariable("id") Long id
    ) {
        expenseService.deleteExpense(id);
    }
}