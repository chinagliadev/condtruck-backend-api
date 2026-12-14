package com.chinaglia.condtruck.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class LoginAttemptService {

    private static final int MAX_TRACKED_KEYS = 10_000;

    private final int maxFailures;
    private final Duration blockDuration;
    private final Clock clock;
    private final LinkedHashMap<String, Attempt> attempts = new LinkedHashMap<>(16, 0.75f, true);

    @Autowired
    public LoginAttemptService(
            @Value("${api.security.login.max-failures:5}") int maxFailures,
            @Value("${api.security.login.block-minutes:30}") long blockMinutes) {
        this(maxFailures, Duration.ofMinutes(blockMinutes), Clock.systemUTC());
    }

    LoginAttemptService(int maxFailures, Duration blockDuration, Clock clock) {
        if (maxFailures < 1) {
            throw new IllegalArgumentException("maxFailures must be at least 1");
        }
        if (blockDuration.isZero() || blockDuration.isNegative()) {
            throw new IllegalArgumentException("blockDuration must be positive");
        }
        this.maxFailures = maxFailures;
        this.blockDuration = blockDuration;
        this.clock = Objects.requireNonNull(clock);
    }

    public synchronized boolean isBlocked(String email, String ip) {
        String key = key(email, ip);
        Attempt attempt = attempts.get(key);
        if (attempt == null) {
            return false;
        }

        Instant now = clock.instant();
        if (attempt.lockedUntil != null) {
            if (now.isBefore(attempt.lockedUntil)) {
                return true;
            }
            attempts.remove(key);
            return false;
        }

        if (!now.isBefore(attempt.windowStarted.plus(blockDuration))) {
            attempts.remove(key);
        }
        return false;
    }

    public synchronized void recordFailure(String email, String ip) {
        String key = key(email, ip);
        Instant now = clock.instant();
        Attempt attempt = attempts.get(key);

        if (attempt != null && attempt.lockedUntil != null && now.isBefore(attempt.lockedUntil)) {
            return;
        }
        if (attempt == null || !now.isBefore(attempt.windowStarted.plus(blockDuration))) {
            attempt = new Attempt(now);
        }

        attempt.failures++;
        if (attempt.failures >= maxFailures) {
            attempt.lockedUntil = now.plus(blockDuration);
        }
        attempts.put(key, attempt);
        evictOldestIfNecessary();
    }

    public synchronized void reset(String email, String ip) {
        attempts.remove(key(email, ip));
    }

    private void evictOldestIfNecessary() {
        if (attempts.size() > MAX_TRACKED_KEYS) {
            Iterator<String> keys = attempts.keySet().iterator();
            keys.next();
            keys.remove();
        }
    }

    private String key(String email, String ip) {
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
        return normalizedEmail + "|" + (ip == null ? "" : ip);
    }

    private static final class Attempt {
        private final Instant windowStarted;
        private int failures;
        private Instant lockedUntil;

        private Attempt(Instant windowStarted) {
            this.windowStarted = windowStarted;
        }
    }
}