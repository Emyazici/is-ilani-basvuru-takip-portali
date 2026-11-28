package com.emyazici.jobportal.dto.auth;

import com.emyazici.jobportal.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank(message = "E-posta zorunludur")
        @Email(message = "Geçerli bir e-posta girin")
        @Size(max = 255, message = "E-posta en fazla 255 karakter olabilir")
        String email,

        // BCrypt en fazla 72 bayt işler; çok baytlı karakterler service'te ayrıca kontrol edilir
        @NotBlank(message = "Şifre zorunludur")
        @Size(min = 8, max = 72, message = "Şifre 8-72 karakter olmalıdır")
        String password,

        @NotBlank(message = "Ad soyad zorunludur")
        @Size(max = 100, message = "Ad soyad en fazla 100 karakter olabilir")
        String fullName,

        @NotNull(message = "Rol zorunludur")
        Role role) {
}
