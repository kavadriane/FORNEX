package com.fornex.util;

import java.util.regex.Pattern;

/**
 * Validation utility for input sanitization and verification.
 */
public class ValidationUtil {
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$"
    );

    private static final Pattern PHONE_PATTERN = Pattern.compile(
            "^(\\+?[0-9]{1,4}[-\\s]?)?(\\(?[0-9]{2,5}\\)?[-\\s]?)?[0-9]{6,12}$"
    );

    public static boolean isNotEmpty(String text) {
        return text != null && !text.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        if (!isNotEmpty(email)) return false;
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        if (!isNotEmpty(phone)) return false;
        return PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidLength(String text, int minLength, int maxLength) {
        if (text == null) return false;
        int len = text.trim().length();
        return len >= minLength && len <= maxLength;
    }
}
