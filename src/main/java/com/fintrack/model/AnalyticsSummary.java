
package com.fintrack.model;

import java.math.BigDecimal;

public record AnalyticsSummary(
        BigDecimal totalIncome,
        BigDecimal totalExpenses,
        BigDecimal netSavings,
        BigDecimal savingsPercentage
) {}
