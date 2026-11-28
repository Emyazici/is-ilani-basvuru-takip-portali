package com.emyazici.jobportal.security;

import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

// Bellek içi sayaç: 5 hatalı denemeden sonra 15 dk engel. Uygulama yeniden başlarsa sıfırlanır.
// Anahtar e-posta + IP; AWS'de proxy arkasında gerçek IP için forward-headers ayarı gerekir.
@Service
public class LoginAttemptService {

    private static final int MAX_FAILURES = 5;
    private static final Duration BLOCK_DURATION = Duration.ofMinutes(15);
    private static final int CLEANUP_THRESHOLD = 10_000;

    private record Attempt(int failures, Instant lastFailure) {
    }

    private final Map<String, Attempt> attempts = new ConcurrentHashMap<>();

    public boolean isBlocked(String key) {
        Attempt attempt = attempts.get(key);
        if (attempt == null) {
            return false;
        }
        if (isExpired(attempt)) {
            attempts.remove(key, attempt);
            return false;
        }
        return attempt.failures() >= MAX_FAILURES;
    }

    public void loginFailed(String key) {
        attempts.compute(key, (k, attempt) -> attempt == null || isExpired(attempt)
                ? new Attempt(1, Instant.now())
                : new Attempt(attempt.failures() + 1, Instant.now()));

        // Farklı anahtarlarla doldurulup bellek şişmesin
        if (attempts.size() > CLEANUP_THRESHOLD) {
            attempts.values().removeIf(this::isExpired);
        }
    }

    public void loginSucceeded(String key) {
        attempts.remove(key);
    }

    private boolean isExpired(Attempt attempt) {
        return attempt.lastFailure().plus(BLOCK_DURATION).isBefore(Instant.now());
    }
}
