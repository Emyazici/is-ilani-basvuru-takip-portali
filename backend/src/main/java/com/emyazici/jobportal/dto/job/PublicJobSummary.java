package com.emyazici.jobportal.dto.job;

import com.emyazici.jobportal.entity.Job;
import com.emyazici.jobportal.entity.WorkType;

import java.time.LocalDate;
import java.time.ZoneId;

// Thymeleaf ilan listesi için; tarih Türkiye saatine göre gün olarak verilir
public record PublicJobSummary(
        Long id,
        String title,
        String location,
        WorkType workType,
        String salaryRange,
        String companyName,
        LocalDate postedOn) {

    static final ZoneId ZONE = ZoneId.of("Europe/Istanbul");

    public static PublicJobSummary from(Job job) {
        return new PublicJobSummary(job.getId(), job.getTitle(), job.getLocation(), job.getWorkType(),
                job.getSalaryRange(), job.getCompany().getName(), LocalDate.ofInstant(job.getCreatedAt(), ZONE));
    }
}
