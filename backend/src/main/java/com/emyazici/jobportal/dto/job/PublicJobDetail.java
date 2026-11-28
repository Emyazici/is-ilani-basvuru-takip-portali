package com.emyazici.jobportal.dto.job;

import com.emyazici.jobportal.entity.Company;
import com.emyazici.jobportal.entity.Job;
import com.emyazici.jobportal.entity.WorkType;

import java.time.LocalDate;

// Thymeleaf ilan detayı için; şirket bilgileri de gösterilir
public record PublicJobDetail(
        Long id,
        String title,
        String description,
        String location,
        WorkType workType,
        String salaryRange,
        LocalDate postedOn,
        String companyName,
        String companyDescription,
        String companyWebsite,
        String companyLocation) {

    public static PublicJobDetail from(Job job) {
        Company company = job.getCompany();
        return new PublicJobDetail(job.getId(), job.getTitle(), job.getDescription(), job.getLocation(),
                job.getWorkType(), job.getSalaryRange(), LocalDate.ofInstant(job.getCreatedAt(), PublicJobSummary.ZONE),
                company.getName(), company.getDescription(), company.getWebsite(), company.getLocation());
    }
}
