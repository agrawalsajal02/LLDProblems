package ratelimit.microsoft;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class TokenBucketLimiter implements Limiter {
    private final List<BandwidthConfig> bandwidths;
    private final Map<String, ClientBucket> buckets;

    public TokenBucketLimiter(List<BandwidthConfig> bandwidths) {
        this.bandwidths = List.copyOf(bandwidths);
        this.buckets = new ConcurrentHashMap<>();
    }

    @Override
    public RateLimitResult allow(String key) {
        ClientBucket bucket = buckets.computeIfAbsent(key, ignored -> new ClientBucket(bandwidths));

        synchronized (bucket) {
            long now = System.currentTimeMillis();
            for (BandwidthState state : bucket.states) {
                refill(state, now);
            }

            long retryAfterMs = 0;
            for (BandwidthState state : bucket.states) {
                if (state.tokens < 1.0) {
                    retryAfterMs = Math.max(retryAfterMs, retryAfterMs(state));
                }
            }

            if (retryAfterMs > 0) {
                return RateLimitResult.denied(retryAfterMs);
            }

            long remaining = Long.MAX_VALUE;
            for (BandwidthState state : bucket.states) {
                state.tokens -= 1.0;
                remaining = Math.min(remaining, (long) state.tokens);
            }
            return RateLimitResult.allowed(remaining);
        }
    }

    private void refill(BandwidthState state, long now) {
        long elapsedMs = now - state.lastRefillTimeMs;
        if (elapsedMs <= 0) {
            return;
        }

        BandwidthConfig config = state.config;
        double tokensToAdd = (elapsedMs * config.getRefillTokens()) / (double) config.getRefillPeriod().toMillis();
        state.tokens = Math.min(config.getCapacity(), state.tokens + tokensToAdd);
        state.lastRefillTimeMs = now;
    }

    private long retryAfterMs(BandwidthState state) {
        BandwidthConfig config = state.config;
        double missingTokens = 1.0 - state.tokens;
        return (long) Math.ceil((missingTokens * config.getRefillPeriod().toMillis()) / config.getRefillTokens());
    }

    private static final class ClientBucket {
        private final List<BandwidthState> states;

        private ClientBucket(List<BandwidthConfig> configs) {
            this.states = new ArrayList<>();
            long now = System.currentTimeMillis();
            for (BandwidthConfig config : configs) {
                states.add(new BandwidthState(config, config.getCapacity(), now));
            }
        }
    }

    private static final class BandwidthState {
        private final BandwidthConfig config;
        private double tokens;
        private long lastRefillTimeMs;

        private BandwidthState(BandwidthConfig config, double tokens, long lastRefillTimeMs) {
            this.config = config;
            this.tokens = tokens;
            this.lastRefillTimeMs = lastRefillTimeMs;
        }
    }
}
