
package com.fintrack.model;

import java.math.BigDecimal;

public record BudgetTracking(
        long budgetId,
        long categoryId,
        String categoryName,
        BigDecimal budgetAmount,
        BigDecimal spentAmount,
        BigDecimal remainingAmount,
        BigDecimal percentageUsed
) {}
