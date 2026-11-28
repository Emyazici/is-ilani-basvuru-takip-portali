package com.emyazici.jobportal.repository;

import com.emyazici.jobportal.entity.Job;
import com.emyazici.jobportal.entity.JobStatus;
import com.emyazici.jobportal.entity.WorkType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface JobRepository extends JpaRepository<Job, Long> {

    List<Job> findByCompanyIdOrderByCreatedAtDesc(Long companyId);

    // Herkese açık sayfalar şirket adını da gösterir. @EntityGraph şirketi aynı sorguda
    // JOIN ile getirir; yoksa her ilan için ayrı bir şirket sorgusu çalışır (N+1).

    @EntityGraph(attributePaths = "company")
    List<Job> findTop5ByStatusOrderByCreatedAtDesc(JobStatus status);

    @EntityGraph(attributePaths = "company")
    Optional<Job> findByIdAndStatus(Long id, JobStatus status);

    // keyword veya workType null ise o filtre uygulanmaz
    @EntityGraph(attributePaths = "company")
    @Query("""
            SELECT j FROM Job j
            WHERE j.status = :status
              AND (:keyword IS NULL OR LOWER(j.title) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:workType IS NULL OR j.workType = :workType)
            ORDER BY j.createdAt DESC
            """)
    List<Job> search(@Param("status") JobStatus status,
                     @Param("keyword") String keyword,
                     @Param("workType") WorkType workType);
}
