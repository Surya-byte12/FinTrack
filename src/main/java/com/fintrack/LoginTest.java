
package com.fintrack;

import com.fintrack.config.DatabaseConfig;
import com.fintrack.service.AuthService;
import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;

public class LoginTest {

    public static void main(String[] args) {

        AuthService authService = new AuthService();

        try {
            
            testLogin(authService,
                    "demo@fintrack.local",
                    "DemoPass123");

            
            testLogin(authService,
                    "demo@fintrack.local",
                    "WrongPassword123");

            
            testLogin(authService,
                    "unknown@fintrack.local",
                    "DemoPass123");

        } finally {
            DatabaseConfig.closeDataSource();
            AbandonedConnectionCleanupThread.checkedShutdown();

            System.out.println("MySQL cleanup thread stopped.");
        }
    }

    private static void testLogin(
            AuthService authService,
            String email,
            String password
    ) {
        try {
            var user = authService.login(email, password);

            System.out.println(
                    "LOGIN SUCCESS: Welcome " + user.fullName()
            );

        } catch (Exception e) {
            System.out.println(
                    "LOGIN REJECTED: " + e.getMessage()
            );
        }
    }
}
