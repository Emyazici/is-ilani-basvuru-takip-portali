package com.emyazici.jobportal.dto.application;

import com.emyazici.jobportal.entity.ApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(
        @NotNull(message = "Aşama zorunludur")
        ApplicationStatus status) {
}
