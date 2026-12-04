package com.emyazici.jobportal.repository;

import com.emyazici.jobportal.entity.ApplicationStatusHistory;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ApplicationStatusHistoryRepository extends JpaRepository<ApplicationStatusHistory, Long> {

    // Eskiden yeniye; aynı anda yazılan satırlarda id sırası belirler
    @EntityGraph(attributePaths = "changedBy")
    List<ApplicationStatusHistory> findByApplicationIdOrderByChangedAtAscIdAsc(Long applicationId);
}
