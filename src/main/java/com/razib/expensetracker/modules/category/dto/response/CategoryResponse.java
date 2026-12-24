package com.razib.expensetracker.modules.category.dto.response;

import java.time.Instant;

public record CategoryResponse(Long id, String name, String description, String color, String icon, boolean active, Instant createdAt, Instant updatedAt) {}
