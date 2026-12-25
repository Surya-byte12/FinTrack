
package com.fintrack.view;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.fintrack.model.BudgetTracking;
import com.fintrack.model.Category;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class BudgetView {

    private ComboBox<Category> categoryComboBox;
    private TextField amountField;
    private DatePicker monthPicker;

    private Button saveButton;
    private Button backButton;

    private TableView<BudgetTracking> budgetTable;
    private Label messageLabel;

    public BorderPane createBudgetView() {

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));

        Label title = new Label("Budget Management");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        categoryComboBox = new ComboBox<>();
        categoryComboBox.setPromptText("Select Expense Category");

        amountField = new TextField();
        amountField.setPromptText("Enter budget amount");

        monthPicker = new DatePicker(LocalDate.now().withDayOfMonth(1));
        monthPicker.setPromptText("Select budget month");

        saveButton = new Button("Save Budget");
        backButton = new Button("Back to Dashboard");

        messageLabel = new Label();

        HBox form = new HBox(10,
                categoryComboBox,
                amountField,
                monthPicker,
                saveButton
        );

        VBox topSection = new VBox(15, title, form, messageLabel);
        topSection.setPadding(new Insets(10));

        createBudgetTable();

        root.setTop(topSection);
        root.setCenter(budgetTable);
        root.setBottom(backButton);

        return root;
    }


    private void createBudgetTable() {

        budgetTable = new TableView<>();

        TableColumn<BudgetTracking, String> categoryColumn =
                new TableColumn<>("Category");

        categoryColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().categoryName()
                )
        );

        TableColumn<BudgetTracking, BigDecimal> budgetColumn =
                new TableColumn<>("Budget Amount");

        budgetColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().budgetAmount()
                )
        );

        TableColumn<BudgetTracking, BigDecimal> spentColumn =
                new TableColumn<>("Spent Amount");

        spentColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().spentAmount()
                )
        );

        TableColumn<BudgetTracking, BigDecimal> remainingColumn =
                new TableColumn<>("Remaining");

        remainingColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().remainingAmount()
                )
        );

        TableColumn<BudgetTracking, BigDecimal> percentageColumn =
                new TableColumn<>("Used (%)");

        percentageColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().percentageUsed()
                )
        );

        TableColumn<BudgetTracking, BigDecimal> progressColumn =
        new TableColumn<>("Progress");

        progressColumn.setCellValueFactory(data ->
                new ReadOnlyObjectWrapper<>(
                        data.getValue().percentageUsed()
                )
        );

        TableColumn<BudgetTracking, String> statusColumn =
        new TableColumn<>("Budget Status");

        statusColumn.setCellValueFactory(data -> {

        BigDecimal percentage = data.getValue().percentageUsed();

        String status;

        if (percentage.compareTo(BigDecimal.valueOf(100)) >= 0) {
                status = "EXCEEDED";
        } else if (percentage.compareTo(BigDecimal.valueOf(80)) >= 0) {
                status = "WARNING";
        } else {
                status = "NORMAL";
        }

        return new ReadOnlyObjectWrapper<>(status);
        });

        progressColumn.setCellFactory(column -> new TableCell<>() {

        private final ProgressBar progressBar = new ProgressBar();

        @Override
        protected void updateItem(BigDecimal percentage, boolean empty) {
                super.updateItem(percentage, empty);

                if (empty || percentage == null) {
                setGraphic(null);
                setText(null);
                return;
                }

                double value = percentage.doubleValue() / 100.0;

                progressBar.setProgress(Math.min(value, 1.0));

                if (percentage.compareTo(BigDecimal.valueOf(100)) >= 0) {
                        progressBar.setStyle(
                                "-fx-accent: #DC2626;"
                        );
                } else if (percentage.compareTo(BigDecimal.valueOf(80)) >= 0) {
                        progressBar.setStyle(
                                "-fx-accent: #D97706;"
                        );
                } else {
                        progressBar.setStyle(
                                "-fx-accent: #16A34A;"
                        );
                }
                progressBar.setMaxWidth(Double.MAX_VALUE);
                progressBar.setPrefWidth(120);

                setGraphic(progressBar);
                setText(null);
        }
        });

        budgetTable.getColumns().addAll(
                categoryColumn,
                budgetColumn,
                spentColumn,
                remainingColumn,
                percentageColumn,
                progressColumn,
                statusColumn
        );

        budgetTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY
        );
    }


    public void setCategories(List<Category> categories) {
        categoryComboBox.setItems(
                FXCollections.observableArrayList(categories)
        );

        categoryComboBox.setCellFactory(list -> new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Category category, boolean empty) {
                super.updateItem(category, empty);
                setText(empty || category == null ? null : category.name());
            }
        });

        categoryComboBox.setButtonCell(new javafx.scene.control.ListCell<>() {
            @Override
            protected void updateItem(Category category, boolean empty) {
                super.updateItem(category, empty);
                setText(empty || category == null ? null : category.name());
            }
        });
    }

    public void setBudgetTracking(List<BudgetTracking> trackingList) {

        budgetTable.setItems(
                FXCollections.observableArrayList(trackingList)
        );
    }

    public Category getSelectedCategory() {
        return categoryComboBox.getValue();
    }

    public String getAmount() {
        return amountField.getText();
    }

    public LocalDate getBudgetMonth() {
        return monthPicker.getValue();
    }

    public Button getSaveButton() {
        return saveButton;
    }

    public Button getBackButton() {
        return backButton;
    }

    public void showMessage(String message) {
        messageLabel.setText(message);
    }

    public void clearForm() {
        amountField.clear();
        categoryComboBox.setValue(null);
        monthPicker.setValue(LocalDate.now().withDayOfMonth(1));
    }
}
