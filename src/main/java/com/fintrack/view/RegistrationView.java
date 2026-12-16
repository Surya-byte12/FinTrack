
package com.fintrack.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class RegistrationView {

    private TextField nameField;
    private TextField emailField;
    private PasswordField passwordField;
    private PasswordField confirmPasswordField;

    private Button registerButton;
    private Button backButton;

    private Label messageLabel;

    public StackPane createRegistrationView() {

        StackPane root = new StackPane();
        root.setStyle("-fx-background-color: #101D2B;");

        VBox card = new VBox(13);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(35));
        card.setMaxWidth(430);

        card.setStyle(
            "-fx-background-color: white;" +
            "-fx-background-radius: 18;"
        );

        Label title = new Label("CREATE ACCOUNT");
        title.setStyle(
            "-fx-font-size: 26px;" +
            "-fx-font-weight: bold;" +
            "-fx-text-fill: #16324F;"
        );

        Label subtitle = new Label(
            "Start managing your finances with FinTrack."
        );

        nameField = new TextField();
        nameField.setPromptText("Enter your full name");
        nameField.setPrefHeight(42);

        emailField = new TextField();
        emailField.setPromptText("Enter your email");
        emailField.setPrefHeight(42);

        passwordField = new PasswordField();
        passwordField.setPromptText("Create a password");
        passwordField.setPrefHeight(42);

        confirmPasswordField = new PasswordField();
        confirmPasswordField.setPromptText("Confirm your password");
        confirmPasswordField.setPrefHeight(42);

        registerButton = new Button("CREATE ACCOUNT");
        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.setPrefHeight(45);

        registerButton.setStyle(
            "-fx-background-color: #20A879;" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-background-radius: 8;"
        );

        messageLabel = new Label();
        messageLabel.setWrapText(true);
        messageLabel.setStyle(
            "-fx-text-fill: #D32F2F;" +
            "-fx-font-size: 12px;"
        );

        backButton = new Button("Already have an account? Login");
        backButton.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #20A879;" +
            "-fx-font-weight: bold;"
        );

        card.getChildren().addAll(
            title,
            subtitle,
            nameField,
            emailField,
            passwordField,
            confirmPasswordField,
            registerButton,
            messageLabel,
            backButton
        );

        root.getChildren().add(card);

        return root;
    }

    public String getFullName() {
        return nameField.getText();
    }

    public String getEmail() {
        return emailField.getText();
    }

    public String getPassword() {
        return passwordField.getText();
    }

    public String getConfirmPassword() {
        return confirmPasswordField.getText();
    }

    public Button getRegisterButton() {
        return registerButton;
    }

    public Button getBackButton() {
        return backButton;
    }

    public void showMessage(String message, boolean success) {
        messageLabel.setText(message);

        if (success) {
            messageLabel.setStyle("-fx-text-fill: #16834D;");
        } else {
            messageLabel.setStyle("-fx-text-fill: #D32F2F;");
        }
    }

    public void clearPasswordFields() {
        passwordField.clear();
        confirmPasswordField.clear();
    }
}