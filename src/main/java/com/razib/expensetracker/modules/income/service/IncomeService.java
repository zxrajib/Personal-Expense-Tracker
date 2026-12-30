
package com.razib.expensetracker.modules.income.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import com.razib.expensetracker.common.dto.PageResponse;
import com.razib.expensetracker.common.exception.ResourceNotFoundException;

import com.razib.expensetracker.modules.category.service.CategoryService;
import com.razib.expensetracker.modules.income.dto.request.IncomeRequest;
import com.razib.expensetracker.modules.income.dto.response.IncomeResponse;
import com.razib.expensetracker.modules.income.entity.Income;
import com.razib.expensetracker.modules.income.mapper.IncomeMapper;
import com.razib.expensetracker.modules.income.repository.IncomeRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IncomeService {

    private final IncomeRepository incomeRepository;

    private final CategoryService categoryService;

    private final IncomeMapper incomeMapper;

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
        "id",
        "title",
        "amount",
        "incomeDate",
        "createdAt",
        "updatedAt"
    );

    // 1. Create Income
    @Transactional
    public IncomeResponse createIncome(IncomeRequest request) {

        var category = categoryService.resolve(
            request.categoryId(),
            null
        );

        Income income = new Income(
            request.title().strip(),
            request.amount(),
            category,
            request.incomeDate(),
            request.description()
        );

        return incomeMapper.toResponse(
            incomeRepository.saveAndFlush(income)
        );
    }

    // 2. Get Income By ID
    public IncomeResponse getIncomeById(Long id) {

        Income income = findIncome(id);

        return incomeMapper.toResponse(income);
    }

    // 3. Get All Incomes and Search
    public List<IncomeResponse> searchIncome(
        String search,
        Long categoryId,
        LocalDate fromDate,
        LocalDate toDate
    ) {

        return incomeRepository.findAll(
            filters(search, categoryId, fromDate, toDate),
            Sort.by(Sort.Direction.DESC, "incomeDate", "id")
        )
        .stream()
        .map(incomeMapper::toResponse)
        .toList();
    }

    // 4. Pagination and Sorting
    public PageResponse<IncomeResponse> getPaginatedIncomes(
        String search,
        Long categoryId,
        LocalDate fromDate,
        LocalDate toDate,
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

        // Stable sorting
        if (!"id".equals(sortBy)) {
            sort = sort.and(Sort.by("id"));
        }

        PageRequest pageable = PageRequest.of(
            page,
            size,
            sort
        );

        var incomePage = incomeRepository.findAll(
            filters(search, categoryId, fromDate, toDate),
            pageable
        ).map(incomeMapper::toResponse);

        return new PageResponse<>(
            incomePage.getContent(),
            incomePage.getNumber(),
            incomePage.getSize(),
            incomePage.getTotalElements(),
            incomePage.getTotalPages(),
            incomePage.isFirst(),
            incomePage.isLast()
        );
    }

    // Find Income or Throw 404
    private Income findIncome(Long id) {

        return incomeRepository.findById(id)
            .orElseThrow(() ->
                new ResourceNotFoundException(
                    "Income with ID " + id + " not found"
                )
            );
    }

    // Dynamic Search and Filtering
    private Specification<Income> filters(
        String search,
        Long categoryId,
        LocalDate fromDate,
        LocalDate toDate
    ) {

        if (categoryId != null && categoryId <= 0) {
            throw badRequest("Category ID must be positive");
        }

        if (fromDate != null && toDate != null
                && fromDate.isAfter(toDate)) {

            throw badRequest(
                "fromDate must be on or before toDate"
            );
        }

        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();

            // Search by title, category and description
            if (search != null && !search.isBlank()) {

                String keyword = search.strip()
                    .toLowerCase(Locale.ROOT)
                    .replace("!", "!!")
                    .replace("%", "!%")
                    .replace("_", "!_");

                String pattern = "%" + keyword + "%";

                predicates.add(
                    cb.or(
                        cb.like(
                            cb.lower(root.<String>get("title")),
                            pattern, '!'
                        ),
                        cb.like(
                            cb.lower(root.<String>get("description")),
                            pattern, '!'
                        ),
                        cb.like(
                            root.get("category")
                                .<String>get("normalizedName"),
                            pattern, '!'
                        )
                    )
                );
            }

            // Category filter
            if (categoryId != null) {
                predicates.add(
                    cb.equal(
                        root.get("category").get("id"),
                        categoryId
                    )
                );
            }

            // From date filter
            if (fromDate != null) {
                predicates.add(
                    cb.greaterThanOrEqualTo(
                        root.<LocalDate>get("incomeDate"),
                        fromDate
                    )
                );
            }

            // To date filter
            if (toDate != null) {
                predicates.add(
                    cb.lessThanOrEqualTo(
                        root.<LocalDate>get("incomeDate"),
                        toDate
                    )
                );
            }

            return cb.and(
                predicates.toArray(Predicate[]::new)
            );
        };
    }

    // Pagination Validation
    private void validatePagination(
        int page,
        int size,
        String sortBy,
        String direction
    ) {

        if (page < 0) {
            throw badRequest(
                "Page must be zero or greater"
            );
        }

        if (size < 1 || size > 100) {
            throw badRequest(
                "Size must be between 1 and 100"
            );
        }

        if (sortBy == null
                || !ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw badRequest("Invalid sorting field");
        }

        if (!"asc".equalsIgnoreCase(direction)
                && !"desc".equalsIgnoreCase(direction)) {

            throw badRequest(
                "Direction must be asc or desc"
            );
        }
    }

    // Common Bad Request Exception
    private ResponseStatusException badRequest(
        String message
    ) {
        return new ResponseStatusException(
            HttpStatus.BAD_REQUEST,
            message
        );
    }
}
