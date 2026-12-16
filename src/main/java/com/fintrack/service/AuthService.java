
package com.fintrack.service;

import com.fintrack.repository.UserRepository;
import com.fintrack.security.PasswordHasher;

import java.sql.SQLException;
import java.util.Arrays;

public class AuthService {

    private final UserRepository userRepository;

    public AuthService() {
        this.userRepository = new UserRepository();
    }

    public long register(
            String fullName,
            String email,
            String password
    ) throws Exception {

        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Name is required.");
        }

        if (email == null ||
                !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException("Enter a valid email.");
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }

        char[] passwordChars = password.toCharArray();

        try {
            String passwordHash =
                    PasswordHasher.hashPassword(passwordChars);

            return userRepository.saveUser(
                    fullName.trim(),
                    email.trim().toLowerCase(),
                    passwordHash
            );

        } catch (SQLException e) {

            if ("23000".equals(e.getSQLState())) {
                throw new IllegalArgumentException(
                        "An account with this email may already exist."
                );
            }

            throw e;

        } finally {
            Arrays.fill(passwordChars, '\0');
        }
    }

    public UserRepository.UserRecord login(
            String email,
            String password
    ) throws Exception {

        if (email == null || email.isBlank() ||
                password == null || password.isEmpty()) {
            throw new IllegalArgumentException("Invalid email or password.");
        }

        char[] passwordChars = password.toCharArray();

        try {
            UserRepository.UserRecord user =
                    userRepository.findByEmail(email.trim().toLowerCase());

            if (user == null) {
                throw new IllegalArgumentException(
                        "Invalid email or password."
                );
            }

            boolean valid = PasswordHasher.verifyPassword(
                    passwordChars,
                    user.passwordHash()
            );

            if (!valid) {
                throw new IllegalArgumentException(
                        "Invalid email or password."
                );
            }

            return user;

        } finally {
            Arrays.fill(passwordChars, '\0');
        }
    }
}
