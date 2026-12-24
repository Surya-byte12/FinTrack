
package com.fintrack.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import com.fintrack.model.Budget;
import com.fintrack.model.BudgetTracking;
import com.fintrack.model.Category;
import com.fintrack.model.TransactionType;
import com.fintrack.repository.BudgetRepository;
import com.fintrack.repository.CategoryRepository;

public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final CategoryRepository categoryRepository;

    public BudgetService() {
        this.budgetRepository = new BudgetRepository();
        this.categoryRepository = new CategoryRepository();
    }

    public long createBudget(
            long userId,
            long categoryId,
            BigDecimal budgetAmount,
            LocalDate budgetMonth
    ) throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException(
                "Invalid user ID."
            );
        }

        if (categoryId <= 0) {
            throw new IllegalArgumentException(
                "Invalid category ID."
            );
        }

        if (budgetAmount == null ||
                budgetAmount.compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                "Budget amount must be greater than zero."
            );
        }

        if (budgetAmount.scale() > 2) {
            throw new IllegalArgumentException(
                "Budget amount cannot have more than 2 decimal places."
            );
        }

        if (budgetAmount.precision() - budgetAmount.scale() > 10) {
            throw new IllegalArgumentException(
                "Budget amount exceeds the maximum allowed value."
            );
        }

        if (budgetMonth == null) {
            throw new IllegalArgumentException(
                "Budget month is required."
            );
        }

        if (budgetMonth.getDayOfMonth() != 1) {
            throw new IllegalArgumentException(
                "Budget month must start on the first day."
            );
        }

        List<Category> categories =
                categoryRepository.findByUserId(userId);

        boolean validCategory = categories.stream()
                .anyMatch(category ->
                    category.id() == categoryId &&
                    category.type() == TransactionType.EXPENSE
                );

        if (!validCategory) {
            throw new IllegalArgumentException(
                "Invalid expense category for this user."
            );
        }

        Budget budget = new Budget(
            0,
            userId,
            categoryId,
            budgetAmount,
            budgetMonth
        );

        return budgetRepository.save(budget);
    }

    public List<Budget> getBudgets(long userId)
            throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException(
                "Invalid user ID."
            );
        }

        return budgetRepository.findAllByUserId(userId);
    }

    public List<Category> getExpenseCategories(long userId) throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        return categoryRepository.findByUserId(userId)
                .stream()
                .filter(category -> category.type() == TransactionType.EXPENSE)
                .toList();
    }

    public List<BudgetTracking> getBudgetTracking(long userId)
            throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        return budgetRepository.findBudgetTrackingByUserId(userId);
    }

}
