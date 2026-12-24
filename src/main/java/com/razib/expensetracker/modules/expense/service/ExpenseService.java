package com.razib.expensetracker.modules.expense.service;

import java.util.List;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.razib.expensetracker.common.exception.ResourceNotFoundException;
import com.razib.expensetracker.modules.expense.dto.request.ExpenseRequest;
import com.razib.expensetracker.modules.expense.dto.response.ExpenseResponse;
import com.razib.expensetracker.common.dto.PageResponse;
import com.razib.expensetracker.modules.expense.entity.Expense;
import com.razib.expensetracker.modules.expense.repository.ExpenseRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import com.razib.expensetracker.modules.category.service.CategoryService;
import com.razib.expensetracker.modules.expense.mapper.ExpenseMapper;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final CategoryService categoryService;
    private final ExpenseMapper expenseMapper;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
        "id",
        "title",
        "amount",
        "category",
        "expenseDate",
        "createdAt",
        "updatedAt"
    );

    // Create expense
    @Transactional
    public ExpenseResponse createExpense(ExpenseRequest request) {

        var category = categoryService.resolve(request.getCategoryId(), request.getCategory());
        Expense expense = new Expense(
            request.getTitle(),
            request.getAmount(),
            category.getName(),
            request.getExpenseDate()
        );

        expense.assignCategory(category);
        return expenseMapper.toResponse(expenseRepository.saveAndFlush(expense));
    }

    // Get all expenses or search
    public List<ExpenseResponse> searchExpense(String search) {

        List<Expense> expenses;

        if (search == null || search.isBlank()) {

            expenses = expenseRepository.findAll();

        } else {

            String keyword = search.trim();

            expenses = expenseRepository
                .findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(
                    keyword,
                    keyword
                );
        }

        return expenses.stream()
            .map(expenseMapper::toResponse)
            .toList();
    }

    // Get expense by ID
    public ExpenseResponse getExpenseById(Long id) {

        return expenseMapper.toResponse(findExpense(id));
    }

    // Update expense
    @Transactional
    public ExpenseResponse updateExpense(
        Long id,
        ExpenseRequest request
    ) {

        Expense expense = findExpense(id);

        expense.setTitle(request.getTitle());
        expense.setAmount(request.getAmount());
        expense.assignCategory(categoryService.resolve(request.getCategoryId(), request.getCategory()));
        expense.setExpenseDate(request.getExpenseDate());

        return expenseMapper.toResponse(expenseRepository.saveAndFlush(expense));
    }

    // Delete expense
    @Transactional
    public void deleteExpense(Long id) {

        Expense expense = findExpense(id);

        expenseRepository.delete(expense);
    }

    // Pagination, sorting and searching
    public PageResponse<ExpenseResponse> getPaginatedExpenses(
        String search,
        int page,
        int size,
        String sortBy,
        String direction
    ) {

        validatePagination(page, size, sortBy, direction);

        Sort sort = Sort.by(
            Sort.Direction.fromString(direction),
            sortBy
        );

        // Maintain stable sorting
        if (!"id".equals(sortBy)) {
            sort = sort.and(Sort.by("id"));
        }

        Pageable pageable = PageRequest.of(
            page,
            size,
            sort
        );

        Page<Expense> expensePage;

        if (search == null || search.isBlank()) {

            expensePage = expenseRepository.findAll(pageable);

        } else {

            String keyword = search.trim();

            expensePage = expenseRepository
                .findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(
                    keyword,
                    keyword,
                    pageable
                );
        }

        Page<ExpenseResponse> responsePage = expensePage
            .map(expenseMapper::toResponse);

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

    // Validate pagination parameters
    private void validatePagination(
        int page,
        int size,
        String sortBy,
        String direction
    ) {

        if (page < 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Page must be zero or greater"
            );
        }

        if (size < 1 || size > 100) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Size must be between 1 and 100"
            );
        }

        if (sortBy == null || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Invalid sorting field"
            );
        }

        if (!"asc".equalsIgnoreCase(direction)
            && !"desc".equalsIgnoreCase(direction)) {

            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Direction must be asc or desc"
            );
        }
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

}
