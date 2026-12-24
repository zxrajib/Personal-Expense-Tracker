package com.razib.expensetracker.modules.category.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import com.razib.expensetracker.modules.category.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByNormalizedName(String normalizedName);
    List<Category> findByNormalizedNameContainingOrderByNameAsc(String keyword);
    List<Category> findAllByOrderByNameAsc();
}
