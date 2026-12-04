package com.emyazici.jobportal.dto.application;

import com.emyazici.jobportal.entity.ApplicationStatus;
import com.emyazici.jobportal.entity.ApplicationStatusHistory;

import java.time.Instant;

// oldStatus ilk satırda (başvuru anı) boştur
public record StatusHistoryResponse(
        ApplicationStatus oldStatus,
        ApplicationStatus newStatus,
        String changedByName,
        Instant changedAt) {

    public static StatusHistoryResponse from(ApplicationStatusHistory history) {
        return new StatusHistoryResponse(history.getOldStatus(), history.getNewStatus(),
                history.getChangedBy().getFullName(), history.getChangedAt());
    }
}
