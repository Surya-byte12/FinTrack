
package com.fintrack.repository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.fintrack.config.DatabaseConfig;
import com.fintrack.model.Budget;
import com.fintrack.model.BudgetTracking;

public class BudgetRepository {

    public long save(Budget budget) throws SQLException {

        String sql = """
                INSERT INTO budgets
                (user_id, category_id, budget_amount, budget_month)
                VALUES (?, ?, ?, ?)
                """;

        try (Connection connection =
                     DatabaseConfig.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(
                         sql, Statement.RETURN_GENERATED_KEYS
                     )) {

            statement.setLong(1, budget.userId());
            statement.setLong(2, budget.categoryId());
            statement.setBigDecimal(3, budget.budgetAmount());
            statement.setDate(
                4, Date.valueOf(budget.budgetMonth())
            );

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {

                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }

        throw new SQLException("Failed to save budget.");
    }

    public List<Budget> findAllByUserId(long userId)
            throws SQLException {

        String sql = """
                SELECT id, user_id, category_id,
                       budget_amount, budget_month
                FROM budgets
                WHERE user_id = ?
                ORDER BY budget_month DESC, id DESC
                """;

        List<Budget> budgets = new ArrayList<>();

        try (Connection connection =
                     DatabaseConfig.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    Budget budget = new Budget(
                        resultSet.getLong("id"),
                        resultSet.getLong("user_id"),
                        resultSet.getLong("category_id"),
                        resultSet.getBigDecimal("budget_amount"),
                        resultSet.getDate("budget_month").toLocalDate()
                    );

                    budgets.add(budget);
                }
            }
        }

        return budgets;
    }

    public List<BudgetTracking> findBudgetTrackingByUserId(long userId)
            throws SQLException {

        String sql = """
                SELECT
                    b.id AS budget_id,
                    b.category_id,
                    c.name AS category_name,
                    b.budget_amount,
                    COALESCE(SUM(t.amount), 0) AS spent_amount
                FROM budgets b
                JOIN categories c
                    ON b.category_id = c.id
                    AND b.user_id = c.user_id
                LEFT JOIN transactions t
                    ON t.user_id = b.user_id
                    AND t.category_id = b.category_id
                    AND t.transaction_type = 'EXPENSE'
                    AND t.transaction_date >= b.budget_month
                    AND t.transaction_date < DATE_ADD(b.budget_month, INTERVAL 1 MONTH)
                WHERE b.user_id = ?
                GROUP BY
                    b.id,
                    b.category_id,
                    c.name,
                    b.budget_amount
                ORDER BY b.budget_month DESC
                """;

        List<BudgetTracking> trackingList = new ArrayList<>();

        try (Connection connection = DatabaseConfig.getConnection();
            PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    BigDecimal budgetAmount =
                            resultSet.getBigDecimal("budget_amount");

                    BigDecimal spentAmount =
                            resultSet.getBigDecimal("spent_amount");

                    BigDecimal remainingAmount =
                            budgetAmount.subtract(spentAmount);

                    BigDecimal percentageUsed =
                            spentAmount.multiply(BigDecimal.valueOf(100))
                                    .divide(budgetAmount, 2,
                                            java.math.RoundingMode.HALF_UP);

                    BudgetTracking tracking = new BudgetTracking(
                            resultSet.getLong("budget_id"),
                            resultSet.getLong("category_id"),
                            resultSet.getString("category_name"),
                            budgetAmount,
                            spentAmount,
                            remainingAmount,
                            percentageUsed
                    );

                    trackingList.add(tracking);
                }
            }
        }

        return trackingList;
    }

}
