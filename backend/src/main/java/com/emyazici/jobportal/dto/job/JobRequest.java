package com.emyazici.jobportal.dto.job;

import com.emyazici.jobportal.entity.WorkType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record JobRequest(
        @NotBlank(message = "Başlık zorunludur")
        @Size(max = 150, message = "Başlık en fazla 150 karakter olabilir")
        String title,

        @NotBlank(message = "Açıklama zorunludur")
        @Size(max = 5000, message = "Açıklama en fazla 5000 karakter olabilir")
        String description,

        @Size(max = 100, message = "Konum en fazla 100 karakter olabilir")
        String location,

        @NotNull(message = "Çalışma tipi zorunludur")
        WorkType workType,

        @Size(max = 100, message = "Maaş aralığı en fazla 100 karakter olabilir")
        String salaryRange) {
}
