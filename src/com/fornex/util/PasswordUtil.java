package com.fornex.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Utility for password security.
 * Demonstrates basic cryptographic hashing using SHA-256.
 */
public class PasswordUtil {

    public static String hashPassword(String password) {
        if (password == null) return "";
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (Exception e) {
            // Fallback
            return password;
        }
    }

    public static boolean verifyPassword(String inputPassword, String storedPassword) {
        if (inputPassword == null || storedPassword == null) return false;
        // Check both direct match (for simple demo/testing) and SHA-256 hash match
        if (inputPassword.equals(storedPassword)) {
            return true;
        }
        return hashPassword(inputPassword).equalsIgnoreCase(storedPassword);
    }
}
