package com.emyazici.jobportal.dto.job;

import com.emyazici.jobportal.entity.JobStatus;
import jakarta.validation.constraints.NotNull;

public record JobStatusRequest(
        @NotNull(message = "Durum zorunludur")
        JobStatus status) {
}
