package com.razib.expensetracker.modules.category.entity;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;

@Entity
@Table(name = "categories")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Category {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 50)
    private String name;
    @Column(name = "normalized_name", nullable = false, unique = true, length = 100)
    private String normalizedName;
    @Column(length = 255)
    private String description;
    @Column(length = 20)
    private String color;
    @Column(length = 50)
    private String icon;
    @Column(nullable = false)
    private boolean active = true;
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Category(String name, String normalizedName, String description, String color, String icon, boolean active) {
        update(name, normalizedName, description, color, icon, active);
    }

    public void update(String name, String normalizedName, String description, String color, String icon, boolean active) {
        this.name = name;
        this.normalizedName = normalizedName;
        this.description = description;
        this.color = color;
        this.icon = icon;
        this.active = active;
    }

    @PrePersist
    void onCreate() { createdAt = Instant.now(); updatedAt = createdAt; }
    @PreUpdate
    void onUpdate() { updatedAt = Instant.now(); }
}
