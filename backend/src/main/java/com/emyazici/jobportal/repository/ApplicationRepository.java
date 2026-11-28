package com.emyazici.jobportal.repository;

import com.emyazici.jobportal.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByJobId(Long jobId);
}
