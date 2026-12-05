package com.emyazici.jobportal.service;

import com.emyazici.jobportal.client.RemotiveClient;
import com.emyazici.jobportal.dto.remote.RemoteJobResponse;
import com.emyazici.jobportal.dto.remote.RemoteJobsResponse;
import com.emyazici.jobportal.dto.remote.RemotiveResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

// Remotive günde ~4 istek istiyor: liste bir kez çekilir, bellekte tutulur, arama burada yapılır.
// Yenileme başarısız olursa son başarılı veri gösterilmeye devam eder.
@Service
public class RemoteJobService {

    private static final Logger log = LoggerFactory.getLogger(RemoteJobService.class);
    private static final int MAX_KEYWORD_LENGTH = 100;

    private final RemotiveClient remotiveClient;
    private final Duration cacheTtl;
    private final Duration retryAfterFailure;

    // Son başarılı çekim; null ise henüz hiç veri alınamadı
    private Snapshot snapshot;
    private Instant lastFailureAt;

    public RemoteJobService(RemotiveClient remotiveClient,
                            @Value("${app.remotive.cache-ttl}") Duration cacheTtl,
                            @Value("${app.remotive.retry-after-failure}") Duration retryAfterFailure) {
        this.remotiveClient = remotiveClient;
        this.cacheTtl = cacheTtl;
        this.retryAfterFailure = retryAfterFailure;
    }

    public RemoteJobsResponse search(String q, String category) {
        Snapshot current = currentSnapshot();
        if (current == null) {
            return RemoteJobsResponse.unavailable();
        }

        String keyword = normalizeKeyword(q);
        String selectedCategory = category == null || category.isBlank() ? null : category;
        List<RemoteJobResponse> jobs = current.jobs().stream()
                .filter(job -> selectedCategory == null || selectedCategory.equals(job.category()))
                .filter(job -> keyword == null || matches(job, keyword))
                .toList();
        return new RemoteJobsResponse(true, current.fetchedAt(), current.categories(), jobs);
    }

    // synchronized: aynı anda gelen istekler Remotive'e tek istek atar, diğerleri sonucu bekler
    private synchronized Snapshot currentSnapshot() {
        Instant now = Instant.now();
        boolean fresh = snapshot != null && now.isBefore(snapshot.fetchedAt().plus(cacheTtl));
        boolean waitingAfterFailure = lastFailureAt != null && now.isBefore(lastFailureAt.plus(retryAfterFailure));
        if (fresh || waitingAfterFailure) {
            return snapshot;
        }

        try {
            snapshot = Snapshot.of(remotiveClient.fetchJobs(), now);
            lastFailureAt = null;
            log.info("Remotive'den {} ilan alındı", snapshot.jobs().size());
        } catch (RuntimeException e) {
            lastFailureAt = now;
            log.warn("Remotive ilanları alınamadı ({}): {}",
                    snapshot == null ? "gösterilecek veri yok" : "son başarılı veri gösteriliyor", e.getMessage());
        }
        return snapshot;
    }

    private static boolean matches(RemoteJobResponse job, String keyword) {
        return contains(job.title(), keyword)
                || contains(job.companyName(), keyword)
                || job.tags().stream().anyMatch(tag -> contains(tag, keyword));
    }

    private static boolean contains(String value, String keyword) {
        return value != null && value.toLowerCase(Locale.ROOT).contains(keyword);
    }

    private static String normalizeKeyword(String q) {
        String keyword = TextUtils.clean(q);
        if (keyword == null) {
            return null;
        }
        if (keyword.length() > MAX_KEYWORD_LENGTH) {
            keyword = keyword.substring(0, MAX_KEYWORD_LENGTH);
        }
        return keyword.toLowerCase(Locale.ROOT);
    }

    private record Snapshot(List<RemoteJobResponse> jobs, List<String> categories, Instant fetchedAt) {

        // Boş veya bozuk cevap başarısız sayılır; eski veri korunur
        static Snapshot of(RemotiveResponse response, Instant fetchedAt) {
            if (response == null || response.jobs() == null) {
                throw new IllegalStateException("Remotive cevabında ilan listesi yok");
            }
            List<RemoteJobResponse> jobs = response.jobs().stream()
                    .filter(Objects::nonNull)
                    .map(RemoteJobResponse::from)
                    .toList();
            List<String> categories = jobs.stream()
                    .map(RemoteJobResponse::category)
                    .filter(Objects::nonNull)
                    .distinct()
                    .sorted()
                    .toList();
            return new Snapshot(jobs, categories, fetchedAt);
        }
    }
}
