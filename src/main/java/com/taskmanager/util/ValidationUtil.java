package com.taskmanager.util;

public class ValidationUtil {

    public static void validateNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be null or blank");
        }
    }

    public static void validateLength(String value, String fieldName, int minLength, int maxLength) {
        if (value != null) {
            int length = value.length();
            if (length < minLength || length > maxLength) {
                throw new IllegalArgumentException(
                    fieldName + " length must be between " + minLength + " and " + maxLength +
                    " characters (current: " + length + ")"
                );
            }
        }
    }

    public static void validateString(String value, String fieldName, int minLength, int maxLength) {
        validateNotBlank(value, fieldName);
        validateLength(value, fieldName, minLength, maxLength);
    }

    public static void validateNotNull(Object value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException(fieldName + " cannot be null");
        }
    }
}
