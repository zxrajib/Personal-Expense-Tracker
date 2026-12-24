package com.razib.expensetracker.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import com.razib.expensetracker.modules.category.service.CategoryService;
import com.razib.expensetracker.modules.expense.repository.ExpenseRepository;

@Component
@RequiredArgsConstructor
public class LegacyCategoryMigration implements ApplicationRunner {
    private final ExpenseRepository expenseRepository;
    private final CategoryService categoryService;

    // Runs after Hibernate adds category_id. Idempotent: only unlinked rows are processed.
    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        expenseRepository.findByCategoryRefIsNull().forEach(expense ->
            expense.assignCategory(categoryService.findOrCreateLegacy(expense.getCategory())));
    }
}
