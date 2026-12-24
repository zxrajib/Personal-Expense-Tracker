package com.razib.expensetracker.modules.expense.mapper;

import org.springframework.stereotype.Component;
import com.razib.expensetracker.modules.expense.dto.response.ExpenseResponse;
import com.razib.expensetracker.modules.expense.entity.Expense;

@Component
public class ExpenseMapper {
    public ExpenseResponse toResponse(Expense expense) {
        return new ExpenseResponse(expense.getId(), expense.getTitle(), expense.getAmount(),
            expense.getCategory(), expense.getExpenseDate(), expense.getCreatedAt(), expense.getUpdatedAt(),
            expense.getCategoryRef() == null ? null : expense.getCategoryRef().getId());
    }
}
