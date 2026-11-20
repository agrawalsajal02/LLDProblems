package razorpay.ratelimiter;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Sliding-window-log rate limiter: each client gets at most {@code maxRequests}
 * within any rolling {@code windowMillis} window.
 *
 * Matches the prompt: "Rate Limiter — implement using the sliding-window algorithm"
 * (Senior Software Engineer, Oct 2024).
 */
public class SlidingWindowRateLimiter {

    private final int maxRequests;
    private final long windowMillis;
    private final ConcurrentHashMap<String, Deque<Long>> requestLog = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, ReentrantLock> locks = new ConcurrentHashMap<>();

    public SlidingWindowRateLimiter(int maxRequests, long windowMillis) {
        if (maxRequests <= 0 || windowMillis <= 0) {
            throw new IllegalArgumentException("maxRequests and windowMillis must be positive");
        }
        this.maxRequests = maxRequests;
        this.windowMillis = windowMillis;
    }

    /** @return true if the request for {@code clientKey} is allowed right now. */
    public boolean allowRequest(String clientKey) {
        return allowRequest(clientKey, System.currentTimeMillis());
    }

    /** Overload that takes an explicit timestamp — makes the algorithm easy to unit test. */
    public boolean allowRequest(String clientKey, long nowMillis) {
        ReentrantLock lock = locks.computeIfAbsent(clientKey, k -> new ReentrantLock());
        lock.lock();
        try {
            Deque<Long> timestamps = requestLog.computeIfAbsent(clientKey, k -> new ArrayDeque<>());
            long windowStart = nowMillis - windowMillis;

            // Drop timestamps that have slid out of the window.
            while (!timestamps.isEmpty() && timestamps.peekFirst() <= windowStart) {
                timestamps.pollFirst();
            }

            if (timestamps.size() < maxRequests) {
                timestamps.addLast(nowMillis);
                return true;
            }
            return false;
        } finally {
            lock.unlock();
        }
    }

    public int currentCount(String clientKey, long nowMillis) {
        Deque<Long> timestamps = requestLog.getOrDefault(clientKey, new ArrayDeque<>());
        long windowStart = nowMillis - windowMillis;
        return (int) timestamps.stream().filter(ts -> ts > windowStart).count();
    }
}
