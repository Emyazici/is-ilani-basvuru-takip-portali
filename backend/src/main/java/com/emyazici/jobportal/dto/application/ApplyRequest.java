package com.emyazici.jobportal.dto.application;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ApplyRequest(
        @NotNull(message = "İlan zorunludur")
        Long jobId,

        @Size(max = 5000, message = "Ön yazı en fazla 5000 karakter olabilir")
        String coverLetter) {
}
