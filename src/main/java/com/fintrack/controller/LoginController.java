
package com.fintrack.controller;

import com.fintrack.service.AuthService;
import com.fintrack.view.DashboardView;
import com.fintrack.view.LoginView;

import javafx.scene.Scene;
import javafx.stage.Stage;

public class LoginController {

    private final LoginView loginView;
    private final AuthService authService;
    private final Stage stage;

    public LoginController(LoginView loginView, Stage stage) {

        this.loginView = loginView;
        this.stage = stage;
        this.authService = new AuthService();

        loginView.getLoginButton()
                .setOnAction(event -> handleLogin());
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

            System.out.println(
                "Login successful: " + user.fullName()
            );

            DashboardView dashboard = new DashboardView();

            Scene dashboardScene = new Scene(
                dashboard.createDashboard(),
                1100,
                700
            );

            stage.setTitle("FinTrack - Dashboard");
            stage.setScene(dashboardScene);

        } catch (IllegalArgumentException e) {

            loginView.showMessage(e.getMessage());
            loginView.clearPassword();

        } catch (Exception e) {

            loginView.showMessage(
                "Something went wrong. Please try again."
            );

            e.printStackTrace();
        }
    }
}
