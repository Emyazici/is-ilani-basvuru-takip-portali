package com.emyazici.jobportal.dto.remote;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

// Remotive ilanı. description (HTML) ve logo bilerek alınmaz (plan K8).
// Tarih metin olarak alınır: biçimi beklenmedik olursa tüm cevap çöpe gitmesin.
public record RemotiveJob(
        Long id,
        String url,
        String title,
        @JsonProperty("company_name") String companyName,
        String category,
        List<String> tags,
        @JsonProperty("job_type") String jobType,
        @JsonProperty("publication_date") String publicationDate,
        @JsonProperty("candidate_required_location") String candidateRequiredLocation,
        String salary) {
}
