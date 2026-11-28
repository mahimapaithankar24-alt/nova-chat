package com.novachat.config;

import com.novachat.exception.RateLimitExceededException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class RateLimiterTest {

    @Test
    void allowsUpToLimitThenRejectsWithRetryAfter() {
        RateLimiter limiter = new RateLimiter(3);
        assertThat(limiter.acquire(1L, 0)).isEqualTo(2);
        assertThat(limiter.acquire(1L, 1_000)).isEqualTo(1);
        assertThat(limiter.acquire(1L, 2_000)).isEqualTo(0);
        assertThatThrownBy(() -> limiter.acquire(1L, 10_000))
                .isInstanceOf(RateLimitExceededException.class)
                .extracting(e -> ((RateLimitExceededException) e).getRetryAfterSeconds())
                .isEqualTo(50L);
    }

    @Test
    void windowSlidesInsteadOfResetting() {
        RateLimiter limiter = new RateLimiter(2);
        limiter.acquire(1L, 0);
        limiter.acquire(1L, 50_000);
        // first hit has expired, second is still inside the window
        assertThat(limiter.acquire(1L, 60_000)).isEqualTo(0);
        assertThatThrownBy(() -> limiter.acquire(1L, 61_000)).isInstanceOf(RateLimitExceededException.class);
    }

    @Test
    void usersAreIndependent() {
        RateLimiter limiter = new RateLimiter(1);
        limiter.acquire(1L, 0);
        assertThat(limiter.acquire(2L, 0)).isEqualTo(0);
    }
}
