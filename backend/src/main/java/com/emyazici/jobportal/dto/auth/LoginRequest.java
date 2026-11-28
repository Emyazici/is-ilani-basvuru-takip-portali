package com.emyazici.jobportal.dto.auth;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "E-posta zorunludur")
        String email,

        @NotBlank(message = "Şifre zorunludur")
        String password) {
}
