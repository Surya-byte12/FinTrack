
package com.fintrack.repository;

import com.fintrack.config.DatabaseConfig;
import com.fintrack.model.AnalyticsSummary;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AnalyticsRepository {

    public AnalyticsSummary getAnalyticsSummary(long userId)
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

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setLong(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    BigDecimal income =
                            resultSet.getBigDecimal("total_income");

                    BigDecimal expenses =
                            resultSet.getBigDecimal("total_expenses");

                    BigDecimal savings = income.subtract(expenses);

                    BigDecimal savingsPercentage =
                            income.compareTo(BigDecimal.ZERO) > 0
                            ? savings.multiply(BigDecimal.valueOf(100))
                                .divide(income, 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;

                    return new AnalyticsSummary(
                            income,
                            expenses,
                            savings,
                            savingsPercentage
                    );
                }
            }
        }

        return new AnalyticsSummary(
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO
        );
    }
}
