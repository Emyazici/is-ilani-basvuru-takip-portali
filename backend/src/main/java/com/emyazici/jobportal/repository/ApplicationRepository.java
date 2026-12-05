package com.emyazici.jobportal.repository;

import com.emyazici.jobportal.entity.Application;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByJobId(Long jobId);

    long countByJobId(Long jobId);

    boolean existsByUserIdAndJobId(Long userId, Long jobId);

    // Listelerde ilan/şirket ve aday aynı sorguda gelir (N+1 olmasın)

    @EntityGraph(attributePaths = {"job", "job.company"})
    List<Application> findByUserIdOrderByAppliedAtDesc(Long userId);

    @EntityGraph(attributePaths = "user")
    List<Application> findByJobIdOrderByAppliedAtDesc(Long jobId);
}
