package ratelimit.microsoft;

import java.time.Duration;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        EndpointConfig searchConfig = new EndpointConfig(
                "/search",
                LimiterAlgorithm.TOKEN_BUCKET,
                new TokenBucketConfig(List.of(
                        new BandwidthConfig(10, 10, Duration.ofMinutes(1)),
                        new BandwidthConfig(100, 100, Duration.ofHours(1))
                ))
        );

        EndpointConfig feedConfig = new EndpointConfig(
                "/feed",
                LimiterAlgorithm.SLIDING_WINDOW_LOG,
                new SlidingWindowConfig(5, Duration.ofMinutes(1))
        );

        EndpointConfig defaultConfig = new EndpointConfig(
                "__default__",
                LimiterAlgorithm.TOKEN_BUCKET,
                new TokenBucketConfig(List.of(new BandwidthConfig(20, 20, Duration.ofMinutes(1))))
        );

        RateLimiter rateLimiter = new RateLimiter(
                "catalog-service",
                List.of(searchConfig, feedConfig),
                defaultConfig
        );

        for (int i = 1; i <= 12; i++) {
            System.out.println("search request " + i + " -> " + rateLimiter.allow("user-1", "/search"));
        }

        for (int i = 1; i <= 7; i++) {
            System.out.println("feed request " + i + " -> " + rateLimiter.allow("user-1", "/feed"));
        }

        System.out.println("different user -> " + rateLimiter.allow("user-2", "/search"));
    }
}
