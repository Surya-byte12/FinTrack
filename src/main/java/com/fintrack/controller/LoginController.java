
package com.fintrack.controller;

import com.fintrack.service.AuthService;
import com.fintrack.session.UserSession;
import com.fintrack.view.DashboardView;
import com.fintrack.view.LoginView;
import com.fintrack.view.RegistrationView;
import com.fintrack.view.TransactionView;
import com.fintrack.view.AnalyticsView;
import com.fintrack.view.BudgetView;
import com.fintrack.controller.DashboardController;

import javafx.scene.Scene;
import javafx.stage.Stage;

public class LoginController {

    private final LoginView loginView;
    private final AuthService authService;
    private final Stage stage;
    private final UserSession userSession;

    public LoginController(
            LoginView loginView,
            Stage stage,
            UserSession userSession) {

        this.loginView = loginView;
        this.stage = stage;
        this.userSession = userSession;

        this.authService = new AuthService();

        loginView.getLoginButton()
                .setOnAction(event -> handleLogin());

        loginView.getRegisterButton()
                .setOnAction(event -> openRegistrationScreen());
    }

    private void openRegistrationScreen() {

        RegistrationView registrationView =
                new RegistrationView();

        Scene scene = new Scene(
            registrationView.createRegistrationView(),
            1000,
            650
        );

        RegistrationController registrationController =
                new RegistrationController(
            registrationView,
            stage,
            userSession
        );

        stage.setTitle("FinTrack - Registration");
        stage.setScene(scene);
    }

    private void handleLogin() {

        String email = loginView.getEmail().trim();
        String password = loginView.getPassword();

        if (email.isEmpty() || password.isEmpty()) {
            loginView.showMessage(
                "Please enter both email and password."
            );
            return;
        }

        try {

            var user = authService.login(email, password);

            userSession.startSession(user);

            System.out.println(
                "Login successful: " + user.fullName()
            );

            openDashboardScreen();

        } catch (IllegalArgumentException e) {

            loginView.showMessage(e.getMessage());
            loginView.clearPassword();

        } catch (Exception e) {

            loginView.showMessage(
                "Something went wrong. Please try again."
            );

        }
    }

    private void openDashboardScreen() {

        DashboardView dashboard = new DashboardView();

        Scene dashboardScene = new Scene(
            dashboard.createDashboard(userSession),
            1100,
            700
        );

        DashboardController dashboardController =
                new DashboardController(dashboard, userSession);

        dashboardController.loadDashboardSummary();

        dashboard.getLogoutButton().setOnAction(event -> {
            userSession.endSession();
            openLoginScreen();
        });

        dashboard.getTransactionsButton()
                .setOnAction(event -> openTransactionScreen());

        stage.setTitle("FinTrack - Dashboard");
        stage.setScene(dashboardScene);

        dashboard.getBudgetsButton().setOnAction(event -> {
            openBudgetScreen();
        });

        dashboard.getAnalyticsButton().setOnAction(
            event -> openAnalyticsScreen()
        );
    }

    private void openTransactionScreen() {

        TransactionView transactionView =
                new TransactionView();

        Scene transactionScene = new Scene(
            transactionView.createView(),
            1100,
            700
        );

        TransactionController transactionController =
                new TransactionController(
            transactionView,
            userSession,
            this::openDashboardScreen
        );

        stage.setTitle("FinTrack - Transactions");
        stage.setScene(transactionScene);
    }

    private void openLoginScreen() {

        LoginView newLoginView = new LoginView();

        Scene loginScene = new Scene(
            newLoginView.createLoginView(),
            1000,
            650
        );

        LoginController loginController =
                new LoginController(
            newLoginView,
            stage,
            userSession
        );

        stage.setTitle("FinTrack - Login");
        stage.setScene(loginScene);
    }


    private void openBudgetScreen() {

        BudgetView budgetView = new BudgetView();

        Scene scene = new Scene(
                budgetView.createBudgetView(),
                1100,
                700
        );

        new BudgetController(
                budgetView,
                userSession,
                this::openDashboardScreen
        );

        stage.setScene(scene);
        stage.setTitle("FinTrack - Budget Management");
        stage.show();
    }

    private void openAnalyticsScreen() {

        AnalyticsView analyticsView = new AnalyticsView();

        Scene scene = new Scene(
            analyticsView.createAnalyticsView(),
            1100,
            700
        );

        new AnalyticsController(analyticsView, userSession);

        analyticsView.getBackButton().setOnAction(event -> {
            openDashboardScreen();
        });

        stage.setScene(scene);
        stage.setTitle("FinTrack - Financial Analytics");
        stage.show();
    }

}
