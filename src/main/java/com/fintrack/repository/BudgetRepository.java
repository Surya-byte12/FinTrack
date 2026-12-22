
package com.fintrack.repository;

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
}
