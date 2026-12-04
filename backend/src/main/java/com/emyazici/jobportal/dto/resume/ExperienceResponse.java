package com.emyazici.jobportal.dto.resume;

import com.emyazici.jobportal.entity.ExperienceType;
import com.emyazici.jobportal.entity.ResumeExperience;

import java.time.LocalDate;

public record ExperienceResponse(
        Long id,
        ExperienceType type,
        String title,
        String organization,
        LocalDate startDate,
        LocalDate endDate,
        String description) {

    public static ExperienceResponse from(ResumeExperience experience) {
        return new ExperienceResponse(experience.getId(), experience.getType(), experience.getTitle(),
                experience.getOrganization(), experience.getStartDate(), experience.getEndDate(),
                experience.getDescription());
    }
}
