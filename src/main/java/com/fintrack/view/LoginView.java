package com.fintrack.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class LoginView {

    private TextField emailField;
    private PasswordField passwordField;
    private Label messageLabel;

    private Button loginButton;
    private Button registerButton;

    public StackPane createLoginView() {

        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #101D2B;");

        VBox loginCard = new VBox(15);
        loginCard.setAlignment(Pos.CENTER);
        loginCard.setPadding(new Insets(35));
        loginCard.setMaxWidth(420);

        loginCard.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 18;"
        );

        Label title = new Label("FINTRACK");
        title.setStyle(
            "-fx-font-size: 28px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #16324F;"
        );

        Label subtitle = new Label("Welcome Back");
        subtitle.setStyle("-fx-font-size: 20px;");

        Label description = new Label(
            "Sign in to manage your finances."
        );

        emailField = new TextField();
        emailField.setPromptText("Enter your email");
        emailField.setPrefHeight(42);
        emailField.setMaxWidth(Double.MAX_VALUE);

        passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefHeight(42);

        loginButton = new Button("LOGIN");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setPrefHeight(45);

        loginButton.setStyle(
            "-fx-background-color: #20A879;" +
            "-fx-text-fill: white;" +
            "-fx-font-size: 14px;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8;"
        );

        messageLabel = new Label();
        messageLabel.setStyle(
            "-fx-text-fill: #D32F2F;" +
            "-fx-font-size: 12px;"
        );

        registerButton = new Button("Don't have an account? Register");

        registerButton.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #20A879;" +
            "-fx-font-weight: bold;"
        );

        loginCard.getChildren().addAll(
            title,
            subtitle,
            description,
            emailField,
            passwordField,
            loginButton,
            messageLabel,
            registerButton
        );

        root.getChildren().add(loginCard);

        return root;
    }

    public String getEmail() {
        return emailField.getText();
    }

    public String getPassword() {
        return passwordField.getText();
    }

    public void showMessage(String message) {
        messageLabel.setText(message);
    }

    public void clearPassword() {
        passwordField.clear();
    }

    public Button getLoginButton() {
        return loginButton;
    }

    public Button getRegisterButton() {
        return registerButton;
    }
}
