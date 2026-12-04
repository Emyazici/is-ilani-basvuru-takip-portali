package com.emyazici.jobportal.dto.resume;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ResumeRequest(
        @NotBlank(message = "Başlık zorunludur")
        @Size(max = 150, message = "Başlık en fazla 150 karakter olabilir")
        String title,

        @Size(max = 2000, message = "Özet en fazla 2000 karakter olabilir")
        String summary,

        @Size(max = 20, message = "Telefon en fazla 20 karakter olabilir")
        @Pattern(regexp = "^[0-9+()\\s-]*$", message = "Telefon yalnız rakam, boşluk ve + ( ) - içerebilir")
        String phone,

        // Virgülle ayrılmış liste, ör. "Java, Spring, SQL"
        @Size(max = 1000, message = "Yetenekler en fazla 1000 karakter olabilir")
        String skills) {
}
