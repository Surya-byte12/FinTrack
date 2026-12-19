package com.fintrack.controller;

import com.fintrack.service.AuthService;
import com.fintrack.view.LoginView;
import com.fintrack.view.RegistrationView;
import com.fintrack.session.UserSession;

import javafx.scene.Scene;
import javafx.stage.Stage;

public class RegistrationController {

    private final RegistrationView registrationView;
    private final AuthService authService;
    private final Stage stage;
    private final UserSession userSession;

    public RegistrationController(
            RegistrationView registrationView,
            Stage stage,
            UserSession userSession
    ) {

        this.registrationView = registrationView;
        this.stage = stage;
        this.authService = new AuthService();
        this.userSession = userSession;

        registrationView.getRegisterButton()
                .setOnAction(event -> handleRegistration());

        registrationView.getBackButton()
                .setOnAction(event -> openLoginScreen());
    }

    private void handleRegistration() {

        String fullName = registrationView.getFullName().trim();
        String email = registrationView.getEmail().trim();
        String password = registrationView.getPassword();
        String confirmPassword =
                registrationView.getConfirmPassword();

        if (fullName.isEmpty()
                || email.isEmpty()
                || password.isEmpty()
                || confirmPassword.isEmpty()) {

            registrationView.showMessage(
                "Please fill in all fields.",
                false
            );

            return;
        }

        if (!password.equals(confirmPassword)) {

            registrationView.showMessage(
                "Passwords do not match.",
                false
            );

            registrationView.clearPasswordFields();
            return;
        }

        try {

            authService.register(fullName, email, password);

            registrationView.showMessage(
                "Account created successfully! You can now log in.",
                true
            );

            registrationView.clearPasswordFields();

        } catch (IllegalArgumentException e) {

            registrationView.showMessage(
                e.getMessage(),
                false
            );

        } catch (Exception e) {

            registrationView.showMessage(
                "Registration failed. Please try again.",
                false
            );

            e.printStackTrace();
        }
    }

    private void openLoginScreen() {

        LoginView loginView = new LoginView();

        Scene scene = new Scene(
            loginView.createLoginView(),
            1000,
            650
        );

        new LoginController(loginView, stage,userSession);

        stage.setTitle("FinTrack - Login");
        stage.setScene(scene);
    }
}
