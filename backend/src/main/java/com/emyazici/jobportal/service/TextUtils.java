package com.emyazici.jobportal.service;

// İsteğe bağlı metin alanları: baştaki/sondaki boşluk atılır, boş metin null olarak saklanır
final class TextUtils {

    private TextUtils() {
    }

    static String clean(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
