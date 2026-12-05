package com.emyazici.jobportal.client;

import com.emyazici.jobportal.dto.remote.RemotiveResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.Duration;

// Remotive API istemcisi. Önbellek RemoteJobService'te; bu sınıf yalnız isteği atar.
// Hata (bağlantı, zaman aşımı, 4xx/5xx) RestClientException olarak servise çıkar.
@Component
public class RemotiveClient {

    private final RestClient restClient;

    public RemotiveClient(RestClient.Builder builder, @Value("${app.remotive.url}") String url) {
        // Remotive yanıt vermezse istek sonsuza kadar beklemesin
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(Duration.ofSeconds(5));
        requestFactory.setReadTimeout(Duration.ofSeconds(10));

        this.restClient = builder
                .baseUrl(url)
                .requestFactory(requestFactory)
                .build();
    }

    public RemotiveResponse fetchJobs() {
        return restClient.get()
                .retrieve()
                .body(RemotiveResponse.class);
    }
}
