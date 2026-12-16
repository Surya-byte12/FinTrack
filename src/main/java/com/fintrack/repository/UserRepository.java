
package com.fintrack.repository;

import com.fintrack.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class UserRepository {

    public long saveUser(
            String fullName,
            String email,
            String passwordHash
    ) throws Exception {

        String sql = """
                INSERT INTO users (full_name, email, password_hash)
                VALUES (?, ?, ?)
                """;

        try (
                Connection connection = DatabaseConfig.getConnection();
                PreparedStatement statement = connection.prepareStatement(
                        sql,
                        Statement.RETURN_GENERATED_KEYS
                )
        ) {

            statement.setString(1, fullName);
            statement.setString(2, email);
            statement.setString(3, passwordHash);

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }

            throw new Exception("User ID was not generated.");
        }
    }

    public UserRecord findByEmail(String email) throws Exception {

        String sql = """
                SELECT id, full_name, email, password_hash
                FROM users
                WHERE email = ?
                """;

        try (
                Connection connection = DatabaseConfig.getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)
        ) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {

                    return new UserRecord(
                            result.getLong("id"),
                            result.getString("full_name"),
                            result.getString("email"),
                            result.getString("password_hash")
                    );
                }
            }
        }

        return null;
    }

    public record UserRecord(
            long id,
            String fullName,
            String email,
            String passwordHash
    ) {}
}
