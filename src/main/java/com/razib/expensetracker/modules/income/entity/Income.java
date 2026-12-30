
package com.razib.expensetracker.modules.income.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import jakarta.persistence.*;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import com.razib.expensetracker.modules.category.entity.Category;

@Entity
@Table(name = "incomes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Income {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "category_id",
        nullable = false,
        foreignKey = @ForeignKey(ConstraintMode.NO_CONSTRAINT)
    )
    private Category category;

    @Column(name = "income_date", nullable = false)
    private LocalDate incomeDate;

    @Column(length = 255)
    private String description;

    @Column(
        name = "created_at",
        nullable = false,
        updatable = false
    )
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;


    // Constructor
    public Income(
        String title,
        BigDecimal amount,
        Category category,
        LocalDate incomeDate,
        String description
    ) {
        update(
            title,
            amount,
            category,
            incomeDate,
            description
        );
    }


    // Update Income
    public void update(
        String title,
        BigDecimal amount,
        Category category,
        LocalDate incomeDate,
        String description
    ) {
        this.title = title;
        this.amount = amount;
        this.category = category;
        this.incomeDate = incomeDate;
        this.description = description;
    }


    @PrePersist
    protected void onCreate() {

        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }


    @PreUpdate
    protected void onUpdate() {

        this.updatedAt = Instant.now();
    }
}
