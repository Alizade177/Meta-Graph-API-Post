package org.example;

public final class TextUtils {

    private TextUtils() {
        // utility class, instantiasiya olunmur
    }

    public static String truncate(String text, int maxLen) {
        if (text == null) return "";
        return text.length() <= maxLen ? text : text.substring(0, maxLen) + "...";
    }
}