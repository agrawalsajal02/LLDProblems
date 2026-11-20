package ratelimit.microsoft;

public final class LimiterFactory {
    public Limiter create(EndpointConfig endpointConfig) {
        if (endpointConfig.getAlgorithm() == LimiterAlgorithm.TOKEN_BUCKET) {
            return createTokenBucket(endpointConfig.getConfig());
        }
        return createSlidingWindow(endpointConfig.getConfig());
    }

    private Limiter createTokenBucket(AlgorithmConfig config) {
        if (!(config instanceof TokenBucketConfig)) {
            throw new IllegalArgumentException("TOKEN_BUCKET needs TokenBucketConfig");
        }
        TokenBucketConfig tokenBucketConfig = (TokenBucketConfig) config;
        return new TokenBucketLimiter(tokenBucketConfig.getBandwidths());
    }

    private Limiter createSlidingWindow(AlgorithmConfig config) {
        if (!(config instanceof SlidingWindowConfig)) {
            throw new IllegalArgumentException("SLIDING_WINDOW_LOG needs SlidingWindowConfig");
        }
        SlidingWindowConfig slidingWindowConfig = (SlidingWindowConfig) config;
        return new SlidingWindowLogLimiter(
                slidingWindowConfig.getMaxRequests(),
                slidingWindowConfig.getWindow()
        );
    }
}
