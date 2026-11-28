package com.emyazici.jobportal.repository;

import com.emyazici.jobportal.entity.Job;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByCompanyIdOrderByCreatedAtDesc(Long companyId);
}
