package com.razib.expensetracker.modules.category.mapper;

import org.springframework.stereotype.Component;
import com.razib.expensetracker.modules.category.entity.Category;
import com.razib.expensetracker.modules.category.dto.response.CategoryResponse;

@Component
public class CategoryMapper {
    public CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName(), category.getDescription(),
            category.getColor(), category.getIcon(), category.isActive(), category.getCreatedAt(), category.getUpdatedAt());
    }
}
