
package com.razib.expensetracker.modules.income.mapper;

import org.springframework.stereotype.Component;

import com.razib.expensetracker.modules.income.entity.Income;
import com.razib.expensetracker.modules.income.dto.response.IncomeResponse;

@Component
public class IncomeMapper {

    public IncomeResponse toResponse(Income income) {

        return new IncomeResponse(
            income.getId(),
            income.getTitle(),
            income.getAmount(),
            income.getCategory().getId(),
            income.getCategory().getName(),                         
            income.getIncomeDate(),
            income.getDescription(),
            income.getCreatedAt(),
            income.getUpdatedAt()
        );
    }
}
