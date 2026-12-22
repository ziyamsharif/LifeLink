package com.mycompany.emergencyblood.util;

import com.mycompany.emergencyblood.exception.InvalidRequestException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class Validation {
    private static final List<String> VALID_BLOOD_GROUPS =
            List.of("A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-");
    private static final String EMAIL_REGEX = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final String PHONE_CHARS_REGEX = "^[+]?[0-9\\s\\-()]{10,18}$";

    public static void validateUnits(int units) throws InvalidRequestException {
        if (units <= 0) {
            throw new InvalidRequestException("Units must be greater than zero.");
        }
    }

    public static void validateText(String text, String field) throws InvalidRequestException {
        if (text == null || text.isBlank()) {
            throw new InvalidRequestException(field + " is required.");
        }
    }

    public static void validateAddress(String address) throws InvalidRequestException {
        validateText(address, "Address");
        String trimmed = address.trim();
        if (trimmed.length() < 3 || !trimmed.matches(".*[A-Za-z].*")) {
            throw new InvalidRequestException("Enter a valid address containing letters (at least 3 characters).");
        }
    }

    public static void validateRadiusKm(double radiusKm) throws InvalidRequestException {
        if (Double.isNaN(radiusKm) || Double.isInfinite(radiusKm) || radiusKm <= 0) {
            throw new InvalidRequestException("Search radius (km) must be greater than zero.");
        }
        if (radiusKm > 10000) {
            throw new InvalidRequestException("Search radius (km) must be 10000 km or less.");
        }
    }

    public static void validateBloodGroup(String group) throws InvalidRequestException {
        validateText(group, "Blood group");
        if (!VALID_BLOOD_GROUPS.contains(group.trim().toUpperCase())) {
            throw new InvalidRequestException("Invalid blood group. Use A+, A-, B+, B-, AB+, AB-, O+, or O-.");
        }
    }

    public static void validateEmail(String email) throws InvalidRequestException {
        validateText(email, "Email");
        String trimmed = email.trim();
        if (!trimmed.matches(EMAIL_REGEX)) {
            throw new InvalidRequestException("Enter a valid email address (e.g., name@example.com).");
        }
    }

    public static void validatePhone(String phone) throws InvalidRequestException {
        validateText(phone, "Phone");
        String trimmed = phone.trim();
        String digits = trimmed.replaceAll("[\\s\\-+()]", "");
        if (!trimmed.matches(PHONE_CHARS_REGEX) || !digits.matches("\\d{10,15}")) {
            throw new InvalidRequestException("Enter a valid phone number (10 to 15 digits, e.g., +923001234567).");
        }
    }

    public static void validatePassword(String password) throws InvalidRequestException {
        validateText(password, "Password");
        if (password.length() < 8) {
            throw new InvalidRequestException("Password must be at least 8 characters long.");
        }
        boolean hasUpper = password.chars().anyMatch(Character::isUpperCase);
        boolean hasLower = password.chars().anyMatch(Character::isLowerCase);
        boolean hasDigit = password.chars().anyMatch(Character::isDigit);
        boolean hasSpecial = password.chars().anyMatch(ch -> !Character.isLetterOrDigit(ch));
        if (!hasUpper || !hasLower || !hasDigit || !hasSpecial) {
            throw new InvalidRequestException(
                    "Password must include uppercase, lowercase, a number, and a special character.");
        }
    }

    public static String hashPassword(String plainPassword) {
        if (plainPassword == null) {
            throw new IllegalArgumentException("Password cannot be null.");
        }
        try {
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            byte[] hash = pbkdf2(plainPassword.toCharArray(), salt);
            return "PBKDF2$" + Base64.getEncoder().encodeToString(salt)
                    + "$" + Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new IllegalStateException("Password hashing failed.", e);
        }
    }

    public static boolean verifyPassword(String plainPassword, String storedPassword) {
        if (plainPassword == null || storedPassword == null) {
            return false;
        }
        if (!storedPassword.startsWith("PBKDF2$")) {
            return storedPassword.equals(plainPassword);
        }
        String[] parts = storedPassword.split("\\$");
        if (parts.length != 3) {
            return false;
        }
        try {
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expected = Base64.getDecoder().decode(parts[2]);
            byte[] actual = pbkdf2(plainPassword.toCharArray(), salt);
            return MessageDigest.isEqual(expected, actual);
        } catch (Exception e) {
            return false;
        }
    }

    private static byte[] pbkdf2(char[] password, byte[] salt) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(password, salt, 65536, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}
