package com.emyazici.jobportal.dto;

import java.time.Instant;
import java.util.Map;

// Tüm API yanıtlarının ortak biçimi. errors yalnızca doğrulama hatalarında dolar.
public record ApiResponse<T>(
        boolean success,
        String message,
        T data,
        Map<String, String> errors,
        Instant timestamp) {

    public static <T> ApiResponse<T> success(T data) {
        return success("İşlem başarılı", data);
    }

    public static <T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<>(true, message, data, null, Instant.now());
    }

    public static <T> ApiResponse<T> error(String message) {
        return error(message, null);
    }

    public static <T> ApiResponse<T> error(String message, Map<String, String> errors) {
        return new ApiResponse<>(false, message, null, errors, Instant.now());
    }
}
