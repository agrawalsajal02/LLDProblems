package ratelimit.microsoft;

public interface Limiter {
    RateLimitResult allow(String key);
}
