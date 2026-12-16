
package com.fintrack;

import com.fintrack.config.DatabaseConfig;
import com.fintrack.service.AuthService;
import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread ;

public class RegistrationTest {

    public static void main(String[] args) {

        AuthService authService = new AuthService();

        try {

            long userId = authService.register(
                    "FinTrack Demo",
                    "demo@fintrack.local",
                    "DemoPass123"
            );

            System.out.println("Registration successful!");
            System.out.println("Generated User ID: " + userId);

        } catch (Exception e) {

            System.out.println("Registration failed!");
            System.out.println(e.getMessage());

        } finally {
            DatabaseConfig.closeDataSource();

            try{
                AbandonedConnectionCleanupThread.checkedShutdown();
                System.out.println("MySQL cleanup thread stopped.");
            } catch (Exception e) {
                System.out.println("MySQL cleanup warning: " + e.getMessage());
            }
        }
    }
}
