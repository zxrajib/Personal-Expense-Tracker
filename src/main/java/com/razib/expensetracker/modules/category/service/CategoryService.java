package com.razib.expensetracker.modules.category.service;

import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.razib.expensetracker.common.exception.ResourceNotFoundException;
import com.razib.expensetracker.modules.category.dto.request.CategoryRequest;
import com.razib.expensetracker.modules.category.dto.response.CategoryResponse;
import com.razib.expensetracker.modules.category.entity.Category;
import com.razib.expensetracker.modules.category.mapper.CategoryMapper;
import com.razib.expensetracker.modules.category.repository.CategoryRepository;
import com.razib.expensetracker.modules.expense.repository.ExpenseRepository;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryService {
    private final CategoryRepository categoryRepository;
    private final ExpenseRepository expenseRepository;
    private final CategoryMapper categoryMapper;

    public List<CategoryResponse> list(String search) {
        var categories = search == null || search.isBlank()
            ? categoryRepository.findAllByOrderByNameAsc()
            : categoryRepository.findByNormalizedNameContainingOrderByNameAsc(normalize(search));
        return categories.stream().map(categoryMapper::toResponse).toList();
    }

    public CategoryResponse get(Long id) { return categoryMapper.toResponse(find(id)); }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        String name = request.name().strip();
        String key = normalize(name);
        if (categoryRepository.findByNormalizedName(key).isPresent()) throw duplicate();
        Category category = new Category(name, key, request.description(), request.color(), request.icon(),
            request.active() == null || request.active());
        return categoryMapper.toResponse(categoryRepository.saveAndFlush(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = find(id);
        String name = request.name().strip();
        String key = normalize(name);
        categoryRepository.findByNormalizedName(key).ifPresent(existing -> {
            if (!existing.getId().equals(id)) throw duplicate();
        });
        category.update(name, key, request.description(), request.color(), request.icon(),
            request.active() == null ? category.isActive() : request.active());
        // Keep the legacy API's category name and database column synchronized.
        expenseRepository.findByCategoryRef_Id(id).forEach(expense -> expense.assignCategory(category));
        categoryRepository.flush();
        return categoryMapper.toResponse(category);
    }

    @Transactional
    public void delete(Long id) {
        Category category = find(id);
        if (expenseRepository.existsByCategoryRef_Id(id))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Category is used by existing expenses; deactivate it instead");
        categoryRepository.delete(category);
        categoryRepository.flush();
    }

    public Category find(Long id) {
        return categoryRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Category with ID " + id + " not found"));
    }

    // Preserve old clients which send category names, while allowing categoryId.
    @Transactional
    public Category resolve(Long id, String name) {
        Category category;
        if (id != null) {
            category = find(id);
            if (name != null && !name.isBlank() && !category.getNormalizedName().equals(normalize(name)))
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category name and categoryId do not match");
        } else {
            if (name == null || name.isBlank())
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category or categoryId is required");
            category = findOrCreateLegacy(name);
        }
        if (!category.isActive())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category is inactive");
        return category;
    }

    @Transactional
    public Category findOrCreateLegacy(String name) {
        String clean = name.strip();
        // Preserve historical rows with invalid blank categories by grouping them explicitly.
        if (clean.isEmpty()) clean = "Uncategorized";
        final String display = clean;
        String key = normalize(display);
        return categoryRepository.findByNormalizedName(key).orElseGet(() ->
            categoryRepository.save(new Category(display, key, null, null, null, true)));
    }

    private static String normalize(String name) { return name.strip().toLowerCase(Locale.ROOT); }
    private static ResponseStatusException duplicate() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Category name already exists");
    }
}
