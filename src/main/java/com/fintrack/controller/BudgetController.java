
package com.fintrack.controller;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import com.fintrack.model.BudgetTracking;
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
            long userId = userSession.getUserId();

            System.out.println("\n===== BUDGET DEBUG =====");
            System.out.println("Logged-in User ID: " + userId);

            var categories = budgetService.getExpenseCategories(userId);

            System.out.println("Categories Found: " + categories.size());

            for (Category category : categories) {
                System.out.println(
                        "ID: " + category.id()
                        + " | Name: " + category.name()
                        + " | Type: " + category.type()
                );
            }

            view.setCategories(categories);

            System.out.println("Categories successfully passed to BudgetView.");

        } catch (Exception e) {
            e.printStackTrace();
            view.showMessage("Category loading failed: " + e.getMessage());
        }

        System.out.println("========================\n");
    }


    
    private void loadBudgets() {

        try {
            List<BudgetTracking> trackingList =
                    budgetService.getBudgetTracking(
                            userSession.getUserId()
                    );

            view.setBudgetTracking(trackingList);

            System.out.println(
                    "Budget tracking records loaded: " + trackingList.size()
            );

        } catch (SQLException | IllegalArgumentException e) {
            e.printStackTrace();
            view.showMessage(
                    "Unable to load budget tracking: " + e.getMessage()
            );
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
