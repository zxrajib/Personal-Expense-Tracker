package com.razib.expensetracker.modules.income.controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.razib.expensetracker.common.dto.PageResponse;
import com.razib.expensetracker.modules.income.dto.request.IncomeRequest;
import com.razib.expensetracker.modules.income.dto.response.IncomeResponse;
import com.razib.expensetracker.modules.income.service.IncomeService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;



@RestController
@RequiredArgsConstructor
@RequestMapping("/api/incomes")
@Tag(
    name = "Income Manager",
    description = "APIs for managing personal income"
)
public class IncomeController {
    private final IncomeService incomeService;
    @Operation(
        summary = "Create a new income",
        description = "Creates and saves income in the database"
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public IncomeResponse createIncome(
        @Valid @RequestBody IncomeRequest request
    ) {
        return incomeService.createIncome(request);
    }

    // 2. Get Income By ID
    @GetMapping("/{id}")
    @Operation(summary =  "Get income by ID")
    public IncomeResponse getIncomeById(
        @PathVariable("id") long id
    ){
        return incomeService.getIncomeById(id);
    }
    
      // 3. Get All Incomes and Search
    @GetMapping
    @Operation(summary = "Get all incomes with filters")
    public List<IncomeResponse> searchIncome(

        @RequestParam(value = "search", required = false)
        String search,

        @RequestParam(value = "categoryId", required = false)
        Long categoryId,

        @RequestParam(value = "fromDate", required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate fromDate,

        @RequestParam(value = "toDate", required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate toDate

    ) {
        return incomeService.searchIncome(
            search,
            categoryId,
            fromDate,
            toDate
        );
    }

    // 4. Pagination and Sorting
    @GetMapping("/page")
    @Operation(summary = "Get paginated incomes")
    public PageResponse<IncomeResponse> getPaginatedIncomes(

        @RequestParam(value = "search", required = false)
        String search,

        @RequestParam(value = "categoryId", required = false)
        Long categoryId,

        @RequestParam(value = "fromDate", required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate fromDate,

        @RequestParam(value = "toDate", required = false)
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate toDate,

        @RequestParam(value = "page", defaultValue = "0")
        int page,

        @RequestParam(value = "size", defaultValue = "10")
        int size,

        @RequestParam(value = "sortBy", defaultValue = "incomeDate")
        String sortBy,

        @RequestParam(value = "direction", defaultValue = "desc")
        String direction

    ) {
        return incomeService.getPaginatedIncomes(
            search,
            categoryId,
            fromDate,
            toDate,
            page,
            size,
            sortBy,
            direction
        );
    }

}
