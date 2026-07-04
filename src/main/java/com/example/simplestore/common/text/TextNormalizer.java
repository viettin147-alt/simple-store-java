package com.example.simplestore.common.text;

public final class TextNormalizer {

    private TextNormalizer() {
    }

    public static String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    public static String trimToNull(String value) {
        String normalized = trimToEmpty(value);
        return normalized.isEmpty() ? null : normalized;
    }

    public static String normalizeEmail(String email) {
        return trimToEmpty(email).toLowerCase();
    }
}
