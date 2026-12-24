package com.razib.expensetracker.modules.category.controller;

import java.util.List;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.razib.expensetracker.modules.category.dto.request.CategoryRequest;
import com.razib.expensetracker.modules.category.dto.response.CategoryResponse;
import com.razib.expensetracker.modules.category.service.CategoryService;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/categories")
@Tag(name = "Category Management")
public class CategoryController {
    private final CategoryService service;
    @GetMapping
    public List<CategoryResponse> list(@RequestParam(value = "search", required = false) String search) { return service.list(search); }
    @GetMapping("/{id}")
    public CategoryResponse get(@PathVariable("id") Long id) { return service.get(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponse create(@Valid @RequestBody CategoryRequest request) { return service.create(request); }
    @PutMapping("/{id}")
    public CategoryResponse update(@PathVariable("id") Long id, @Valid @RequestBody CategoryRequest request) { return service.update(id, request); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long id) { service.delete(id); }
}
