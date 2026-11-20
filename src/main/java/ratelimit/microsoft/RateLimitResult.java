package ratelimit.microsoft;

public final class RateLimitResult {
    private final boolean allowed;
    private final long remaining;
    private final Long retryAfterMs;

    private RateLimitResult(boolean allowed, long remaining, Long retryAfterMs) {
        this.allowed = allowed;
        this.remaining = remaining;
        this.retryAfterMs = retryAfterMs;
    }

    public static RateLimitResult allowed(long remaining) {
        return new RateLimitResult(true, remaining, null);
    }

    public static RateLimitResult denied(long retryAfterMs) {
        return new RateLimitResult(false, 0, Math.max(1, retryAfterMs));
    }

    @Override
    public String toString() {
        return "RateLimitResult{" +
                "allowed=" + allowed +
                ", remaining=" + remaining +
                ", retryAfterMs=" + retryAfterMs +
                '}';
    }
}
