
package com.fintrack.controller;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;

import com.fintrack.model.Category;
import com.fintrack.service.BudgetService;
import com.fintrack.session.UserSession;
import com.fintrack.view.BudgetView;

public class BudgetController {

    private final BudgetView view;
    private final BudgetService budgetService;
    private final UserSession userSession;
    private final Runnable onBack;

    public BudgetController(
            BudgetView view,
            UserSession userSession,
            Runnable onBack
    ) {
        this.view = view;
        this.userSession = userSession;
        this.onBack = onBack;

        this.budgetService = new BudgetService();

        initialize();
    }

    private void initialize() {

        loadCategories();
        loadBudgets();

        view.getSaveButton().setOnAction(event -> saveBudget());

        view.getBackButton().setOnAction(event -> onBack.run());
    }

    private void loadCategories() {

        try {
            view.setCategories(
                    budgetService.getExpenseCategories(
                            userSession.getUserId()
                    )
            );

        } catch (SQLException | IllegalArgumentException e) {
            view.showMessage("Unable to load categories: " + e.getMessage());
        }
    }

    private void loadBudgets() {

        try {
            view.setBudgets(
                    budgetService.getBudgets(
                            userSession.getUserId()
                    )
            );

        } catch (SQLException | IllegalArgumentException e) {
            view.showMessage("Unable to load budgets: " + e.getMessage());
        }
    }

    private void saveBudget() {

        try {
            Category selectedCategory = view.getSelectedCategory();

            if (selectedCategory == null) {
                view.showMessage("Please select an expense category.");
                return;
            }

            String amountText = view.getAmount().trim();

            if (amountText.isEmpty()) {
                view.showMessage("Please enter a budget amount.");
                return;
            }

            BigDecimal amount = new BigDecimal(amountText);

            LocalDate selectedMonth = view.getBudgetMonth();

            if (selectedMonth == null) {
                view.showMessage("Please select a budget month.");
                return;
            }

            LocalDate budgetMonth = selectedMonth.withDayOfMonth(1);

            long budgetId = budgetService.createBudget(
                    userSession.getUserId(),
                    selectedCategory.id(),
                    amount,
                    budgetMonth
            );

            view.showMessage("Budget saved successfully! ID: " + budgetId);

            view.clearForm();

            loadBudgets();

        } catch (NumberFormatException e) {
            view.showMessage("Please enter a valid amount.");

        } catch (IllegalArgumentException e) {
            view.showMessage(e.getMessage());

        } catch (SQLException e) {
            view.showMessage(
                    "Unable to save budget. Check whether a budget already exists for this category and month."
            );
        }
    }
}
