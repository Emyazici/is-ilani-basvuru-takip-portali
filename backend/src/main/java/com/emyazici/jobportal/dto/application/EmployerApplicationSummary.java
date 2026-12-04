package com.emyazici.jobportal.dto.application;

import com.emyazici.jobportal.entity.Application;
import com.emyazici.jobportal.entity.ApplicationStatus;

import java.time.Instant;

// İşverenin ilan bazlı başvuru listesindeki satır
public record EmployerApplicationSummary(
        Long id,
        String candidateName,
        ApplicationStatus status,
        Instant appliedAt) {

    public static EmployerApplicationSummary from(Application application) {
        return new EmployerApplicationSummary(application.getId(), application.getUser().getFullName(),
                application.getStatus(), application.getAppliedAt());
    }
}
