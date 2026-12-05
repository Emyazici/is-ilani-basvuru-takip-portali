package com.emyazici.jobportal.dto.remote;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

// Uzaktan ilan sayfasının gösterdiği alanlar; metinler kırpılır, boş olanlar null
public record RemoteJobResponse(
        Long id,
        String title,
        String companyName,
        String category,
        List<String> tags,
        String jobType,
        String location,
        String salary,
        LocalDate publishedOn,
        String url) {

    public static RemoteJobResponse from(RemotiveJob job) {
        return new RemoteJobResponse(job.id(), blankToNull(job.title()), blankToNull(job.companyName()),
                blankToNull(job.category()),
                job.tags() == null ? List.of() : job.tags(), blankToNull(job.jobType()),
                blankToNull(job.candidateRequiredLocation()), blankToNull(job.salary()),
                parseDate(job.publicationDate()), job.url());
    }

    // "2026-12-01T10:22:33" → 2026-12-01; okunamazsa tarih gösterilmez
    private static LocalDate parseDate(String value) {
        if (value == null || value.length() < 10) {
            return null;
        }
        try {
            return LocalDate.parse(value.substring(0, 10));
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
