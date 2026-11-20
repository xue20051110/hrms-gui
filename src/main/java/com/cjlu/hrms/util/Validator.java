package com.cjlu.hrms.util;

import com.cjlu.hrms.exception.ValidationException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/** Field-level input rules shared by the dialogs and the services. */
public final class Validator {

    private static final String EMAIL_PATTERN =
            "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
    private static final double MAX_MONEY = 1_000_000.0;

    private Validator() {
    }

    public static String requireText(String value, String field, int maxLength) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(field + " is required.");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new ValidationException(field + " must be at most " + maxLength + " characters.");
        }
        return trimmed;
    }

    public static String optionalText(String value, String field, int maxLength) {
        if (value == null) {
            return "";
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new ValidationException(field + " must be at most " + maxLength + " characters.");
        }
        return trimmed;
    }

    public static String requireEmail(String value) {
        String email = requireText(value, "Email", 80);
        if (!email.matches(EMAIL_PATTERN)) {
            throw new ValidationException("Email format is invalid: " + email);
        }
        return email;
    }

    public static double requireMoney(String raw, String field) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new ValidationException(field + " is required.");
        }
        double amount;
        try {
            amount = Double.parseDouble(raw.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException(field + " must be a number.");
        }
        if (Double.isNaN(amount) || amount < 0) {
            throw new ValidationException(field + " must not be negative.");
        }
        if (amount > MAX_MONEY) {
            throw new ValidationException(field + " is unrealistically large.");
        }
        return amount;
    }

    public static LocalDate parseDate(String raw, String field) {
        if (raw == null || raw.trim().isEmpty()) {
            throw new ValidationException(field + " is required (yyyy-MM-dd).");
        }
        try {
            return LocalDate.parse(raw.trim());
        } catch (DateTimeParseException e) {
            throw new ValidationException(field + " must use the format yyyy-MM-dd.");
        }
    }
}