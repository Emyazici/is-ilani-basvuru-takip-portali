package com.emyazici.jobportal.dto.company;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.URL;

public record CompanyRequest(
        @NotBlank(message = "Şirket adı zorunludur")
        @Size(max = 150, message = "Şirket adı en fazla 150 karakter olabilir")
        String name,

        @Size(max = 2000, message = "Açıklama en fazla 2000 karakter olabilir")
        String description,

        // Yalnız http/https: adres herkese açık sayfada bağlantı olarak gösterilir
        @Size(max = 255, message = "Web sitesi en fazla 255 karakter olabilir")
        @URL(regexp = "^https?://.*", message = "Web sitesi http:// veya https:// ile başlayan geçerli bir adres olmalıdır")
        String website,

        @Size(max = 100, message = "Konum en fazla 100 karakter olabilir")
        String location) {
}
