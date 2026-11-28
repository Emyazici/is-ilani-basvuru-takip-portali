package com.emyazici.jobportal.dto.job;

import com.emyazici.jobportal.entity.Job;
import com.emyazici.jobportal.entity.JobStatus;
import com.emyazici.jobportal.entity.WorkType;

import java.time.Instant;

// companyName LAZY ilişkiden okunur; from() transaction içinde çağrılmalı
public record JobResponse(
        Long id,
        String title,
        String description,
        String location,
        WorkType workType,
        String salaryRange,
        JobStatus status,
        Instant createdAt,
        String companyName) {

    public static JobResponse from(Job job) {
        return new JobResponse(job.getId(), job.getTitle(), job.getDescription(), job.getLocation(),
                job.getWorkType(), job.getSalaryRange(), job.getStatus(), job.getCreatedAt(),
                job.getCompany().getName());
    }
}
