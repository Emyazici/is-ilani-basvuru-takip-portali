package com.emyazici.jobportal.dto.resume;

import com.emyazici.jobportal.entity.Resume;

import java.util.List;

// Deneyim ve eğitimler aynı cevapta gelir: özgeçmiş tek istekle okunur
public record ResumeResponse(
        Long id,
        String title,
        String summary,
        String phone,
        String skills,
        List<ExperienceResponse> experiences) {

    public static ResumeResponse from(Resume resume, List<ExperienceResponse> experiences) {
        return new ResumeResponse(resume.getId(), resume.getTitle(), resume.getSummary(),
                resume.getPhone(), resume.getSkills(), experiences);
    }
}
