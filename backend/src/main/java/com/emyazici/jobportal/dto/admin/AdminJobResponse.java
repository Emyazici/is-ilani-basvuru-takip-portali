package com.emyazici.jobportal.dto.admin;

import com.emyazici.jobportal.entity.JobStatus;

import java.time.Instant;

// JobRepository.findAllForAdmin sorgusu bu record'u doğrudan üretir (constructor expression)
public record AdminJobResponse(
        Long id,
        String title,
        String companyName,
        JobStatus status,
        Instant createdAt,
        long applicationCount) {
}
