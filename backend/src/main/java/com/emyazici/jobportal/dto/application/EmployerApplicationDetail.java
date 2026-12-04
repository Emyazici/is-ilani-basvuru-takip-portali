package com.emyazici.jobportal.dto.application;

import com.emyazici.jobportal.dto.resume.ResumeResponse;
import com.emyazici.jobportal.entity.Application;
import com.emyazici.jobportal.entity.ApplicationStatus;

import java.time.Instant;
import java.util.List;

// nextStatuses: ekrandaki aşama seçimi yalnız geçilebilecek aşamaları gösterir
public record EmployerApplicationDetail(
        Long id,
        Long jobId,
        String jobTitle,
        String candidateName,
        String candidateEmail,
        String coverLetter,
        ApplicationStatus status,
        Instant appliedAt,
        ResumeResponse resume,
        List<StatusHistoryResponse> history,
        List<ApplicationStatus> nextStatuses) {

    public static EmployerApplicationDetail from(Application application, ResumeResponse resume,
                                                 List<StatusHistoryResponse> history) {
        return new EmployerApplicationDetail(application.getId(), application.getJob().getId(),
                application.getJob().getTitle(), application.getUser().getFullName(),
                application.getUser().getEmail(), application.getCoverLetter(), application.getStatus(),
                application.getAppliedAt(), resume, history, application.getStatus().nextStatuses());
    }
}
