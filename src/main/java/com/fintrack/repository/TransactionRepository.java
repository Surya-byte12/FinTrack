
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
import com.fintrack.model.Transaction;
import com.fintrack.model.TransactionType;

public class TransactionRepository {

    public long save(Transaction transaction)
            throws SQLException {

        String sql = """
            INSERT INTO transactions (
                user_id,
                category_id,
                transaction_type,
                amount,
                description,
                transaction_date
            )
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        try (
            Connection connection =
                DatabaseConfig.getConnection();

            PreparedStatement statement =
                connection.prepareStatement(
                    sql,
                    Statement.RETURN_GENERATED_KEYS
                )
        ) {

            statement.setLong(1, transaction.userId());
            statement.setLong(2, transaction.categoryId());
            statement.setString(3, transaction.type().name());
            statement.setBigDecimal(4, transaction.amount());
            statement.setString(5, transaction.description());
            statement.setDate(
                6,
                Date.valueOf(transaction.transactionDate())
            );

            statement.executeUpdate();

            try (ResultSet keys =
                    statement.getGeneratedKeys()) {

                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }

        throw new SQLException(
            "Creating transaction failed."
        );
    }

    public List<Transaction> findAllByUserId(
            long userId
    ) throws SQLException {

        String sql = """
            SELECT
                id,
                user_id,
                category_id,
                transaction_type,
                amount,
                description,
                transaction_date
            FROM transactions
            WHERE user_id = ?
            ORDER BY transaction_date DESC, id DESC
            """;

        List<Transaction> transactions =
            new ArrayList<>();

        try (
            Connection connection =
                DatabaseConfig.getConnection();

            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setLong(1, userId);

            try (ResultSet result =
                    statement.executeQuery()) {

                while (result.next()) {

                    transactions.add(
                        new Transaction(
                            result.getLong("id"),
                            result.getLong("user_id"),
                            result.getLong("category_id"),
                            TransactionType.valueOf(
                                result.getString("transaction_type")
                            ),
                            result.getBigDecimal("amount"),
                            result.getString("description"),
                            result.getDate(
                                "transaction_date"
                            ).toLocalDate()
                        )
                    );
                }
            }
        }

        return transactions;
    }

    public boolean update(Transaction transaction)
            throws SQLException {

        String sql = """
            UPDATE transactions
            SET
                category_id = ?,
                transaction_type = ?,
                amount = ?,
                description = ?,
                transaction_date = ?
            WHERE id = ?
              AND user_id = ?
            """;

        try (
            Connection connection =
                DatabaseConfig.getConnection();

            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setLong(1, transaction.categoryId());
            statement.setString(2, transaction.type().name());
            statement.setBigDecimal(3, transaction.amount());
            statement.setString(4, transaction.description());

            statement.setDate(
                5,
                Date.valueOf(transaction.transactionDate())
            );

            statement.setLong(6, transaction.id());
            statement.setLong(7, transaction.userId());

            return statement.executeUpdate() > 0;
        }
    }

    public boolean delete(
            long transactionId,
            long userId
    ) throws SQLException {

        String sql = """
            DELETE FROM transactions
            WHERE id = ?
              AND user_id = ?
            """;

        try (
            Connection connection =
                DatabaseConfig.getConnection();

            PreparedStatement statement =
                connection.prepareStatement(sql)
        ) {

            statement.setLong(1, transactionId);
            statement.setLong(2, userId);

            return statement.executeUpdate() > 0;
        }
    }
}
