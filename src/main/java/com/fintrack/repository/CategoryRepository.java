
package com.fintrack.repository;

import com.fintrack.config.DatabaseConfig;
import com.fintrack.model.Category;
import com.fintrack.model.TransactionType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoryRepository {

    public long save(
            long userId,
            String name,
            TransactionType type
    ) throws SQLException {

        String sql = """
            INSERT INTO categories (user_id, name, category_type)
            VALUES (?, ?, ?)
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

            statement.setLong(1, userId);
            statement.setString(2, name);
            statement.setString(3, type.name());

            statement.executeUpdate();

            try (ResultSet keys =
                    statement.getGeneratedKeys()) {

                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }

        throw new SQLException(
            "Creating category failed."
        );
    }

    public List<Category> findByUserId(
            long userId
    ) throws SQLException {

        String sql = """
            SELECT id, user_id, name, category_type
            FROM categories
            WHERE user_id = ?
            ORDER BY name
            """;

        List<Category> categories = new ArrayList<>();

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

                    categories.add(
                        new Category(
                            result.getLong("id"),
                            result.getLong("user_id"),
                            result.getString("name"),
                            TransactionType.valueOf(
                                result.getString("category_type")
                            )
                        )
                    );
                }
            }
        }

        return categories;
    }
}
