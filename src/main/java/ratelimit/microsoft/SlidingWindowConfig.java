package ratelimit.microsoft;

import java.time.Duration;

public final class SlidingWindowConfig implements AlgorithmConfig {
    private final int maxRequests;
    private final Duration window;

    public SlidingWindowConfig(int maxRequests, Duration window) {
        if (maxRequests <= 0) {
            throw new IllegalArgumentException("Max requests must be positive");
        }
        if (window == null || window.isZero() || window.isNegative()) {
            throw new IllegalArgumentException("Window must be positive");
        }
        this.maxRequests = maxRequests;
        this.window = window;
    }

    public int getMaxRequests() {
        return maxRequests;
    }

    public Duration getWindow() {
        return window;
    }
}
