package ratelimit.microsoft;

import java.time.Duration;

public final class BandwidthConfig {
    private final long capacity;
    private final long refillTokens;
    private final Duration refillPeriod;

    public BandwidthConfig(long capacity, long refillTokens, Duration refillPeriod) {
        if (capacity <= 0 || refillTokens <= 0) {
            throw new IllegalArgumentException("Capacity and refill tokens must be positive");
        }
        if (refillPeriod == null || refillPeriod.isZero() || refillPeriod.isNegative()) {
            throw new IllegalArgumentException("Refill period must be positive");
        }
        this.capacity = capacity;
        this.refillTokens = refillTokens;
        this.refillPeriod = refillPeriod;
    }

    public long getCapacity() {
        return capacity;
    }

    public long getRefillTokens() {
        return refillTokens;
    }

    public Duration getRefillPeriod() {
        return refillPeriod;
    }
}
