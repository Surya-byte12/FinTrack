
package com.fintrack;

import java.sql.Connection;

import com.fintrack.config.DatabaseConfig;

public class DatabaseTest {
    public static void main(String[] args) {

        try (Connection connection = DatabaseConfig.getConnection()) {

            if (connection.isValid(5)) {
                System.out.println(
                    "FinTrack database connected successfully!"
                );
            }

        } catch (Exception e) {
            System.out.println("Database connection failed!");
            e.printStackTrace();
        } finally {
            DatabaseConfig.closeDataSource();
        }
    }
}
