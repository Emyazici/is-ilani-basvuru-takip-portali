package com.emyazici.jobportal.repository;

import com.emyazici.jobportal.entity.Resume;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ResumeRepository extends JpaRepository<Resume, Long> {
}
