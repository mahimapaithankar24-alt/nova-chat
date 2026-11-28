package com.novachat.config;

import com.novachat.exception.RateLimitExceededException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * True sliding-window limiter: a user may send at most N messages in any 60-second window.
 * (The reference project resets a fixed window, which allows bursts of 2N across a boundary.)
 */
@Component
public class RateLimiter {

    private static final long WINDOW_MS = 60_000;

    private final int limit;
    private final Map<Long, Deque<Long>> hits = new ConcurrentHashMap<>();

    public RateLimiter(@Value("${app.rate-limit.messages-per-minute}") int limit) {
        this.limit = limit;
    }

    /** Records a hit and returns the remaining allowance, or throws when the user is over the limit. */
    public int acquire(Long userId) {
        return acquire(userId, System.currentTimeMillis());
    }

    int acquire(Long userId, long now) {
        Deque<Long> window = hits.computeIfAbsent(userId, k -> new ArrayDeque<>());
        synchronized (window) {
            while (!window.isEmpty() && now - window.peekFirst() >= WINDOW_MS) {
                window.pollFirst();
            }
            if (window.size() >= limit) {
                long retryAfter = Math.max(1, (WINDOW_MS - (now - window.peekFirst()) + 999) / 1000);
                throw new RateLimitExceededException(retryAfter);
            }
            window.addLast(now);
            return limit - window.size();
        }
    }

    public int limit() {
        return limit;
    }
}
