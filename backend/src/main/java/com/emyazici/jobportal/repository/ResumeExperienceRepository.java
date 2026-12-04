package com.emyazici.jobportal.repository;

import com.emyazici.jobportal.entity.ResumeExperience;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ResumeExperienceRepository extends JpaRepository<ResumeExperience, Long> {

    List<ResumeExperience> findByResumeIdOrderByStartDateDesc(Long resumeId);
}
