
package com.fintrack.view;

import com.fintrack.session.UserSession;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;

public class DashboardView {

    private Button logoutButton;
    private Button transactionsButton;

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
        Button budgetsButton = new Button("Budgets");
        Button analyticsButton = new Button("Analytics");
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

        VBox content = new VBox(20);
        content.setPadding(new Insets(30));

        Label balance = new Label("Total Balance: ₹0.00");
        Label income = new Label("Total Income: ₹0.00");
        Label expenses = new Label("Total Expenses: ₹0.00");

        balance.setStyle("-fx-font-size: 24px;");

        content.getChildren().addAll(
            welcomeLabel,
            title,
            balance,
            income,
            expenses,
            logoutButton
        );

        root.setLeft(sidebar);
        root.setCenter(content);

        return root;
    }

    public Button getLogoutButton() {
        return logoutButton;
    }

    public Button getTransactionsButton() {
        return transactionsButton;
    }
}
