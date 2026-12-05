package com.emyazici.jobportal.dto.remote;

import java.time.Instant;
import java.util.List;

// available=false: Remotive'den hiç veri alınamadı (hata değil, sayfa uyarı gösterir)
public record RemoteJobsResponse(
        boolean available,
        Instant fetchedAt,
        List<String> categories,
        List<RemoteJobResponse> jobs) {

    public static RemoteJobsResponse unavailable() {
        return new RemoteJobsResponse(false, null, List.of(), List.of());
    }
}
