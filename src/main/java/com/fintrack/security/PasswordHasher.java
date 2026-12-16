
package com.fintrack.security;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.util.Base64;

public class PasswordHasher {

    private static final int ITERATIONS = 310_000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_LENGTH = 16;

    public static String hashPassword(char[] password) throws Exception {

        byte[] salt = new byte[SALT_LENGTH];
        new SecureRandom().nextBytes(salt);

        byte[] hash = deriveHash(password, salt, ITERATIONS);

        return "PBKDF2WithHmacSHA256$"
                + ITERATIONS + "$"
                + Base64.getEncoder().encodeToString(salt) + "$"
                + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verifyPassword(
            char[] password,
            String storedHash
    ) throws Exception {

        String[] parts = storedHash.split("\\$");

        if (parts.length != 4 ||
                !parts[0].equals("PBKDF2WithHmacSHA256")) {
            return false;
        }

        int iterations = Integer.parseInt(parts[1]);

        if (iterations < 1 || iterations > 1_000_000) {
            return false;
        }

        byte[] salt = Base64.getDecoder().decode(parts[2]);
        byte[] originalHash = Base64.getDecoder().decode(parts[3]);

        if (salt.length != SALT_LENGTH ||
                originalHash.length != KEY_LENGTH / 8) {
            return false;
        }

        byte[] enteredHash = deriveHash(password, salt, iterations);

        return MessageDigest.isEqual(originalHash, enteredHash);
    }

    private static byte[] deriveHash(
            char[] password,
            byte[] salt,
            int iterations
    ) throws Exception {

        PBEKeySpec spec = new PBEKeySpec(
                password,
                salt,
                iterations,
                KEY_LENGTH
        );

        try {
            SecretKeyFactory factory =
                    SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

            return factory.generateSecret(spec).getEncoded();

        } finally {
            spec.clearPassword();
        }
    }
}
