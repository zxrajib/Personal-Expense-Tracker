
package com.razib.expensetracker.modules.income.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.razib.expensetracker.modules.income.entity.Income;

public interface IncomeRepository
        extends JpaRepository<Income, Long>,
                JpaSpecificationExecutor<Income> {

    boolean existsByCategory_Id(Long categoryId);

}
