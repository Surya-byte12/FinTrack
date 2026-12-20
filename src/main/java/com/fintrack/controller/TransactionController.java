
package com.fintrack.controller;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import com.fintrack.model.Category;
import com.fintrack.model.Transaction;
import com.fintrack.model.TransactionType;
import com.fintrack.service.TransactionService;
import com.fintrack.session.UserSession;
import com.fintrack.view.DashboardView;
import com.fintrack.view.TransactionView;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class TransactionController {

    private final TransactionView view;
    private final UserSession userSession;
    private final TransactionService transactionService;
    private final Runnable onBack;

    public TransactionController(
            TransactionView view,
            UserSession userSession,
            Runnable onBack) {

        this.view = view;
        this.userSession = userSession;
        this.onBack = onBack;
        this.transactionService = new TransactionService();

        initialize();
    }

    private void initialize() {

        loadCategories();
        loadTransactions();

        view.getTypeComboBox().setOnAction(event -> {
            loadCategories();
        });

        view.getSaveButton().setOnAction(event -> {
            saveTransaction();
        });

        view.getDeleteButton().setOnAction(event -> {
            deleteTransaction();
        });

        view.getBackButton().setOnAction(event -> {
            onBack.run();
        });
    }

    private void loadCategories() {
        try {
            long userId = userSession.getUserId();

            List<Category> categories =
                    transactionService.getCategories(userId);

            String selectedType =
                    view.getTypeComboBox().getValue();

            TransactionType type =
                    TransactionType.valueOf(selectedType);

            List<Category> filteredCategories =
                    categories.stream()
                    .filter(category -> category.type() == type)
                    .toList();

            view.setCategories(filteredCategories);

        } catch (SQLException | IllegalArgumentException e) {
            view.showMessage(
                "Unable to load categories: " + e.getMessage(),
                false
            );
        }
    }

    private void loadTransactions() {
        try {
            long userId = userSession.getUserId();

            List<Transaction> transactions =
                    transactionService.getTransactions(userId);

            view.setTransactions(transactions);

        } catch (SQLException | IllegalArgumentException e) {
            view.showMessage(
                "Unable to load transactions: " + e.getMessage(),
                false
            );
        }
    }

    private void saveTransaction() {

        try {
            long userId = userSession.getUserId();

            Category selectedCategory =
                    view.getCategoryComboBox().getValue();

            if (selectedCategory == null) {
                throw new IllegalArgumentException(
                    "Please select a category."
                );
            }

            TransactionType type =
                    TransactionType.valueOf(
                        view.getTypeComboBox().getValue()
                    );

            BigDecimal amount = new BigDecimal(
                view.getAmountField().getText().trim()
            );

            String description =
                    view.getDescriptionField().getText();

            LocalDate date =
                    view.getDatePicker().getValue();

            transactionService.createTransaction(
                userId,
                selectedCategory.id(),
                type,
                amount,
                description,
                date
            );

            view.showMessage(
                "Transaction saved successfully!",
                true
            );

            view.clearForm();

            loadTransactions();

        } catch (NumberFormatException e) {

            view.showMessage(
                "Please enter a valid amount.",
                false
            );

        } catch (IllegalArgumentException | SQLException e) {

            view.showMessage(
                e.getMessage(),
                false
            );
        }
    }

    private void deleteTransaction() {

        Transaction selected =
                view.getSelectedTransaction();

        if (selected == null) {
            view.showMessage(
                "Please select a transaction to delete.",
                false
            );
            return;
        }

        Alert confirmation = new Alert(
            Alert.AlertType.CONFIRMATION
        );

        confirmation.setTitle("Delete Transaction");
        confirmation.setHeaderText("Confirm deletion");
        confirmation.setContentText(
            "Are you sure you want to delete this transaction?"
        );

        confirmation.showAndWait().ifPresent(response -> {

            if (response == ButtonType.OK) {
                try {
                    boolean deleted =
                        transactionService.deleteTransaction(
                            selected.id(),
                            userSession.getUserId()
                        );

                    if (deleted) {
                        view.showMessage(
                            "Transaction deleted successfully!",
                            true
                        );

                        loadTransactions();
                    } else {
                        view.showMessage(
                            "Transaction was not found.",
                            false
                        );
                    }

                } catch (SQLException | IllegalArgumentException e) {
                    view.showMessage(
                        "Delete failed: " + e.getMessage(),
                        false
                    );
                }
            }
        });
    }

    private void backButton() {
        var scene = view.getBackButton().getScene();

        if (scene != null) {
            DashboardView dashboardView = new DashboardView();
            scene.setRoot(dashboardView.createDashboard(userSession));
        }
    }
}
