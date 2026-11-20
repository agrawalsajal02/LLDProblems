package ratelimit.microsoft;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class SlidingWindowLogLimiter implements Limiter {
    private final int maxRequests;
    private final long windowMs;
    private final Map<String, Deque<Long>> requestLogs;

    public SlidingWindowLogLimiter(int maxRequests, Duration window) {
        this.maxRequests = maxRequests;
        this.windowMs = window.toMillis();
        this.requestLogs = new ConcurrentHashMap<>();
    }

    @Override
    public RateLimitResult allow(String key) {
        Deque<Long> timestamps = requestLogs.computeIfAbsent(key, ignored -> new ArrayDeque<>());

        synchronized (timestamps) {
            long now = System.currentTimeMillis();
            long windowStart = now - windowMs;

            while (!timestamps.isEmpty() && timestamps.peekFirst() <= windowStart) {
                timestamps.pollFirst();
            }

            if (timestamps.size() < maxRequests) {
                timestamps.addLast(now);
                return RateLimitResult.allowed(maxRequests - timestamps.size());
            }

            long oldestRequest = timestamps.peekFirst();
            return RateLimitResult.denied(oldestRequest + windowMs - now);
        }
    }
}
