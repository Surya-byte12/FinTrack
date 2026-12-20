
package com.fintrack.view;

import java.time.LocalDate;
import java.util.List;

import com.fintrack.model.Category;
import com.fintrack.model.Transaction;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class TransactionView {

    private final ComboBox<String> typeComboBox =
            new ComboBox<>();

    private final ComboBox<Category> categoryComboBox =
            new ComboBox<>();

    private final TextField amountField =
            new TextField();

    private final TextField descriptionField =
            new TextField();

    private final DatePicker datePicker =
            new DatePicker(LocalDate.now());

    private final Button saveButton =
            new Button("Save Transaction");

    private final Button deleteButton =
            new Button("Delete Selected");

    private final Button backButton = 
            new Button("Back to Dashboard");

    private final TableView<Transaction> transactionTable =
            new TableView<>();

    private final Label messageLabel =
            new Label();

    public BorderPane createView() {

        Label title = new Label("Manage Transactions");
        title.setStyle(
            "-fx-font-size: 24px; -fx-font-weight: bold;"
        );

        typeComboBox.getItems().addAll("INCOME", "EXPENSE");
        typeComboBox.setValue("EXPENSE");
        typeComboBox.setMaxWidth(Double.MAX_VALUE);

        categoryComboBox.setMaxWidth(Double.MAX_VALUE);

        amountField.setPromptText("Enter amount");
        descriptionField.setPromptText("Enter description");

        VBox form = new VBox(10);

        form.getChildren().addAll(
            new Label("Transaction Type"),
            typeComboBox,
            new Label("Category"),
            categoryComboBox,
            new Label("Amount"),
            amountField,
            new Label("Description"),
            descriptionField,
            new Label("Transaction Date"),
            datePicker,
            saveButton,
            messageLabel
        );

        form.setPadding(new Insets(20));
        form.setMaxWidth(350);

        createTransactionTable();

        VBox content = new VBox(15);
        content.setPadding(new Insets(20));

        content.getChildren().addAll(
            backButton,
            title,
            form,
            transactionTable,
            deleteButton
        );

        BorderPane root = new BorderPane();
        root.setCenter(content);
        root.setPadding(new Insets(15));

        return root;
    }

    private void createTransactionTable() {

        TableColumn<Transaction, String> typeColumn =
                new TableColumn<>("Type");

        typeColumn.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().type().name()
            )
        );

        TableColumn<Transaction, String> amountColumn =
                new TableColumn<>("Amount");

        amountColumn.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                "₹" + data.getValue().amount().toPlainString()
            )
        );

        TableColumn<Transaction, String> descriptionColumn =
                new TableColumn<>("Description");

        descriptionColumn.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().description() == null
                    ? "-"
                    : data.getValue().description()
            )
        );

        TableColumn<Transaction, String> dateColumn =
                new TableColumn<>("Date");

        dateColumn.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().transactionDate().toString()
            )
        );

        transactionTable.getColumns().addAll(
            typeColumn,
            amountColumn,
            descriptionColumn,
            dateColumn
        );

        transactionTable.setColumnResizePolicy(
            TableView.CONSTRAINED_RESIZE_POLICY
        );

        transactionTable.setPlaceholder(
            new Label("No transactions found")
        );
    }

    public ComboBox<String> getTypeComboBox() {
        return typeComboBox;
    }

    public ComboBox<Category> getCategoryComboBox() {
        return categoryComboBox;
    }

    public TextField getAmountField() {
        return amountField;
    }

    public TextField getDescriptionField() {
        return descriptionField;
    }

    public DatePicker getDatePicker() {
        return datePicker;
    }

    public Button getSaveButton() {
        return saveButton;
    }

    public Button getDeleteButton() {
        return deleteButton;
    }

    public Button getBackButton() {
        return backButton;
    }

    public TableView<Transaction> getTransactionTable() {
        return transactionTable;
    }

    public Label getMessageLabel() {
        return messageLabel;
    }

    public void setCategories(List<Category> categories) {
        categoryComboBox.setItems(
            FXCollections.observableArrayList(categories)
        );

        categoryComboBox.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Category category, boolean empty) {
                super.updateItem(category, empty);

                setText(empty || category == null
                    ? null
                    : category.name());
            }
        });

        categoryComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Category category, boolean empty) {
                super.updateItem(category, empty);

                setText(empty || category == null
                    ? null
                    : category.name());
            }
        });
    }

    public void setTransactions(List<Transaction> transactions) {
        transactionTable.setItems(
            FXCollections.observableArrayList(transactions)
        );
    }

    public Transaction getSelectedTransaction() {
        return transactionTable.getSelectionModel()
                .getSelectedItem();
    }

    public void showMessage(String message, boolean success) {
        messageLabel.setText(message);

        messageLabel.setTextFill(
            success ? Color.GREEN : Color.RED
        );
    }

    public void clearForm() {
        amountField.clear();
        descriptionField.clear();
        datePicker.setValue(LocalDate.now());
    }
}
