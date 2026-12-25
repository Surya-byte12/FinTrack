
package com.fintrack.view;

import com.fintrack.model.DashboardSummary;
import com.fintrack.session.UserSession;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class DashboardView {

    private Button logoutButton;
    private Button budgetsButton;
    private Button transactionsButton;
    private final Button analyticsButton =
        new Button("Analytics");

    private Label balanceLabel;
    private Label incomeLabel;
    private Label expensesLabel;
    private Label messageLabel;

    public BorderPane createDashboard(UserSession userSession) {

        Label welcomeLabel = new Label(
            "Welcome, " + userSession.getFullName()
        );

        welcomeLabel.setStyle(
            "-fx-font-size: 18px;" +
            "-fx-text-fill: #2563EB;" +
            "-fx-font-weight: bold;"
        );

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        Label title = new Label("FinTrack Dashboard");

        title.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;"
        );

        VBox sidebar = new VBox(20);
        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(180);

        Button overviewButton = new Button("Overview");
        transactionsButton = new Button("Transactions");
        budgetsButton = new Button("Budgets");
        Button reportsButton = new Button("Reports");

        sidebar.getChildren().addAll(
            overviewButton,
            transactionsButton,
            budgetsButton,
            analyticsButton,
            reportsButton
        );

        logoutButton = new Button("Logout");

        logoutButton.setStyle(
            "-fx-background-color: #DC2626;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-padding: 8 20 8 20;"
        );

        balanceLabel = new Label("Total Balance: Loading...");
        incomeLabel = new Label("Total Income: Loading...");
        expensesLabel = new Label("Total Expenses: Loading...");

        balanceLabel.setStyle(
            "-fx-font-size: 24px;" +
            "-fx-font-weight: bold;"
        );

        incomeLabel.setStyle("-fx-font-size: 18px;");
        expensesLabel.setStyle("-fx-font-size: 18px;");

        messageLabel = new Label();

        VBox content = new VBox(20);
        content.setPadding(new Insets(30));

        content.getChildren().addAll(
            welcomeLabel,
            title,
            balanceLabel,
            incomeLabel,
            expensesLabel,
            messageLabel,
            logoutButton
        );

        root.setLeft(sidebar);
        root.setCenter(content);

        return root;
    }

    public void setSummary(DashboardSummary summary) {

        balanceLabel.setText(
            "Total Balance: ₹" +
            summary.balance().toPlainString()
        );

        incomeLabel.setText(
            "Total Income: ₹" +
            summary.totalIncome().toPlainString()
        );

        expensesLabel.setText(
            "Total Expenses: ₹" +
            summary.totalExpenses().toPlainString()
        );

        messageLabel.setText("");
    }

    public void showMessage(String message) {
        messageLabel.setText(message);
    }

    public Button getLogoutButton() {
        return logoutButton;
    }

    public Button getTransactionsButton() {
        return transactionsButton;
    }

    public Button getBudgetsButton() {
        return budgetsButton;
    }

    public Button getAnalyticsButton() {
        return analyticsButton;
    }
    
}
