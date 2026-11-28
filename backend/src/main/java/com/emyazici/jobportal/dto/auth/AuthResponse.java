package com.emyazici.jobportal.dto.auth;

// Refresh token yanıt gövdesinde değil, HttpOnly cookie'de gider
public record AuthResponse(String accessToken, UserResponse user) {
}
