
package com.fintrack.view;

import com.fintrack.model.AnalyticsSummary;

import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

public class AnalyticsView {

    private final Label incomeLabel = new Label("₹0.00");
    private final Label expensesLabel = new Label("₹0.00");
    private final Label savingsLabel = new Label("₹0.00");
    private final Label percentageLabel = new Label("0.00%");

    private final Label messageLabel = new Label();

    private final Button backButton =
            new Button("Back to Dashboard");

    private final BarChart<String, Number> barChart;
    private final PieChart pieChart;

    private final NumberFormat currencyFormat =
            NumberFormat.getCurrencyInstance(
                    new Locale("en", "IN")
            );

    public AnalyticsView() {

        CategoryAxis xAxis = new CategoryAxis();
        xAxis.setLabel("Financial Category");

        NumberAxis yAxis = new NumberAxis();
        yAxis.setLabel("Amount (₹)");

        barChart = new BarChart<>(xAxis, yAxis);
        barChart.setTitle("Income vs Expenses");
        barChart.setAnimated(false);
        barChart.setLegendVisible(false);

        pieChart = new PieChart();
        pieChart.setTitle("Financial Distribution");
        pieChart.setAnimated(false);
    }

    public BorderPane createAnalyticsView() {

        BorderPane root = new BorderPane();

        root.setPadding(new Insets(20));
        root.setStyle("-fx-background-color: #F5F7FB;");

        Label heading = new Label("Financial Analytics");
        heading.setStyle(
                "-fx-font-size: 26px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #1E293B;"
        );

        HBox header = new HBox(heading, backButton);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setSpacing(20);
        HBox.setHgrow(heading,
                javafx.scene.layout.Priority.ALWAYS);

        HBox summaryCards = new HBox(15);

        summaryCards.getChildren().addAll(
                createCard("Total Income", incomeLabel, "#16A34A"),
                createCard("Total Expenses", expensesLabel, "#DC2626"),
                createCard("Net Savings", savingsLabel, "#2563EB"),
                createCard("Savings Rate", percentageLabel, "#7C3AED")
        );

        summaryCards.setAlignment(Pos.CENTER);
        summaryCards.setPadding(new Insets(25, 0, 25, 0));

        HBox charts = new HBox(20);
        charts.getChildren().addAll(barChart, pieChart);

        HBox.setHgrow(barChart,
                javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(pieChart,
                javafx.scene.layout.Priority.ALWAYS);

        barChart.setPrefSize(550, 400);
        pieChart.setPrefSize(450, 400);

        messageLabel.setStyle(
                "-fx-text-fill: #DC2626;" +
                "-fx-font-size: 13px;"
        );

        VBox content = new VBox(15);
        content.getChildren().addAll(
                summaryCards,
                charts,
                messageLabel
        );

        root.setTop(header);
        root.setCenter(content);

        return root;
    }

    private VBox createCard(
            String title,
            Label valueLabel,
            String color) {

        Label titleLabel = new Label(title);

        titleLabel.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-text-fill: #64748B;"
        );

        valueLabel.setStyle(
                "-fx-font-size: 20px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: " + color + ";"
        );

        VBox card = new VBox(12);
        card.getChildren().addAll(titleLabel, valueLabel);

        card.setAlignment(Pos.CENTER_LEFT);
        card.setPadding(new Insets(20));
        card.setPrefWidth(230);
        card.setStyle(
                "-fx-background-color: white;" +
                "-fx-background-radius: 12;" +
                "-fx-border-color: #E2E8F0;" +
                "-fx-border-radius: 12;"
        );

        return card;
    }

    public void setAnalyticsSummary(
            AnalyticsSummary summary) {

        BigDecimal income = summary.totalIncome();
        BigDecimal expenses = summary.totalExpenses();
        BigDecimal savings = summary.netSavings();

        incomeLabel.setText(currencyFormat.format(income));
        expensesLabel.setText(currencyFormat.format(expenses));
        savingsLabel.setText(currencyFormat.format(savings));

        percentageLabel.setText(
                summary.savingsPercentage().toPlainString() + "%"
        );

        updateCharts(income, expenses);
    }

    private void updateCharts(
            BigDecimal income,
            BigDecimal expenses) {

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        series.setName("Amount");

        series.getData().add(
                new XYChart.Data<>("Income", income.doubleValue())
        );

        series.getData().add(
                new XYChart.Data<>("Expenses", expenses.doubleValue())
        );

        barChart.setData(
                FXCollections.observableArrayList(series)
        );

        pieChart.setData(
                FXCollections.observableArrayList(
                        new PieChart.Data(
                                "Income",
                                income.doubleValue()
                        ),
                        new PieChart.Data(
                                "Expenses",
                                expenses.doubleValue()
                        )
                )
        );
    }

    public void showMessage(String message) {
        messageLabel.setText(message);
    }

    public Button getBackButton() {
        return backButton;
    }
}
