
package com.fintrack.repository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.fintrack.config.DatabaseConfig;
import com.fintrack.model.DashboardSummary;

public class DashboardRepository {

    public DashboardSummary getSummary(long userId)
            throws SQLException {

        String sql = """
                SELECT
                    COALESCE(
                        SUM(CASE
                            WHEN transaction_type = 'INCOME'
                            THEN amount ELSE 0
                        END), 0
                    ) AS total_income,

                    COALESCE(
                        SUM(CASE
                            WHEN transaction_type = 'EXPENSE'
                            THEN amount ELSE 0
                        END), 0
                    ) AS total_expenses

                FROM transactions
                WHERE user_id = ?
                """;

        try (Connection connection =
                     DatabaseConfig.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, userId);

            try (ResultSet resultSet =
                         statement.executeQuery()) {

                if (resultSet.next()) {

                    BigDecimal income =
                            resultSet.getBigDecimal("total_income");

                    BigDecimal expenses =
                            resultSet.getBigDecimal("total_expenses");

                    BigDecimal balance =
                            income.subtract(expenses);

                    return new DashboardSummary(
                            income,
                            expenses,
                            balance
                    );
                }
            }
        }

        return new DashboardSummary(
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO
        );
    }
}
