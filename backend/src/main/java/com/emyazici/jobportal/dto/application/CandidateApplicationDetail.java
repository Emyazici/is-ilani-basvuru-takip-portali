package com.emyazici.jobportal.dto.application;

import com.emyazici.jobportal.entity.Application;
import com.emyazici.jobportal.entity.ApplicationStatus;
import com.emyazici.jobportal.entity.JobStatus;

import java.time.Instant;
import java.util.List;

// Aday kapanmış ilandaki başvurusunu da görür; jobStatus bunu belirtir
public record CandidateApplicationDetail(
        Long id,
        Long jobId,
        String jobTitle,
        String companyName,
        JobStatus jobStatus,
        String coverLetter,
        ApplicationStatus status,
        Instant appliedAt,
        List<StatusHistoryResponse> history) {

    public static CandidateApplicationDetail from(Application application, List<StatusHistoryResponse> history) {
        return new CandidateApplicationDetail(application.getId(), application.getJob().getId(),
                application.getJob().getTitle(), application.getJob().getCompany().getName(),
                application.getJob().getStatus(), application.getCoverLetter(), application.getStatus(),
                application.getAppliedAt(), history);
    }
}
