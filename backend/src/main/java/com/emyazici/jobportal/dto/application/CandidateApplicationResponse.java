package com.emyazici.jobportal.dto.application;

import com.emyazici.jobportal.entity.Application;
import com.emyazici.jobportal.entity.ApplicationStatus;

import java.time.Instant;

// Adayın "Başvurularım" listesindeki satır
public record CandidateApplicationResponse(
        Long id,
        Long jobId,
        String jobTitle,
        String companyName,
        ApplicationStatus status,
        Instant appliedAt) {

    public static CandidateApplicationResponse from(Application application) {
        return new CandidateApplicationResponse(application.getId(), application.getJob().getId(),
                application.getJob().getTitle(), application.getJob().getCompany().getName(),
                application.getStatus(), application.getAppliedAt());
    }
}
