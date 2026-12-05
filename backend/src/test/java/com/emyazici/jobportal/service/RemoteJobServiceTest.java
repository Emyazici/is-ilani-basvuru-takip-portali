package com.emyazici.jobportal.service;

import com.emyazici.jobportal.client.RemotiveClient;
import com.emyazici.jobportal.dto.remote.RemoteJobsResponse;
import com.emyazici.jobportal.dto.remote.RemotiveJob;
import com.emyazici.jobportal.dto.remote.RemotiveResponse;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.ResourceAccessException;

import java.time.Duration;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

// Gerçek Remotive'e istek atılmaz; istemci mock'lanır
class RemoteJobServiceTest {

    private final RemotiveClient client = mock(RemotiveClient.class);

    private static final RemotiveResponse RESPONSE = new RemotiveResponse(List.of(
            job(1L, "Java Developer", "Acme", "Software Development", List.of("spring")),
            job(2L, "UI Designer", "Globex", "Design", List.of("figma"))));

    @Test
    void returnsLastSuccessfulDataWhenRemotiveFails() {
        // Süre 0: her istekte yenileme denenir
        RemoteJobService service = new RemoteJobService(client, Duration.ZERO, Duration.ZERO);
        when(client.fetchJobs())
                .thenReturn(RESPONSE)
                .thenThrow(new ResourceAccessException("bağlantı yok"));

        service.search(null, null);
        RemoteJobsResponse result = service.search(null, null);

        assertThat(result.available()).isTrue();
        assertThat(result.jobs()).hasSize(2);
    }

    @Test
    void reportsUnavailableWhenNoDataWasEverFetched() {
        RemoteJobService service = new RemoteJobService(client, Duration.ZERO, Duration.ZERO);
        when(client.fetchJobs()).thenThrow(new ResourceAccessException("bağlantı yok"));

        RemoteJobsResponse result = service.search(null, null);

        assertThat(result.available()).isFalse();
        assertThat(result.jobs()).isEmpty();
    }

    @Test
    void usesCacheUntilItExpires() {
        RemoteJobService service = new RemoteJobService(client, Duration.ofHours(6), Duration.ZERO);
        when(client.fetchJobs()).thenReturn(RESPONSE);

        service.search(null, null);
        service.search("java", null);

        verify(client, times(1)).fetchJobs();
    }

    @Test
    void filtersByKeywordAndCategory() {
        RemoteJobService service = new RemoteJobService(client, Duration.ofHours(6), Duration.ZERO);
        when(client.fetchJobs()).thenReturn(RESPONSE);

        assertThat(service.search("SPRING", null).jobs()).extracting("id").containsExactly(1L);
        assertThat(service.search(null, "Design").jobs()).extracting("id").containsExactly(2L);
        assertThat(service.search(null, null).categories()).containsExactly("Design", "Software Development");
    }

    private static RemotiveJob job(Long id, String title, String company, String category, List<String> tags) {
        return new RemotiveJob(id, "https://remotive.com/remote-jobs/" + id, title, company, category, tags,
                "full_time", "2026-12-01T10:00:00", "Worldwide", null);
    }
}
