package ratelimit.microsoft;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class RateLimiter {
    private final String serviceId;
    private final Map<String, Limiter> endpointLimiters;
    private final Limiter defaultLimiter;

    public RateLimiter(String serviceId, List<EndpointConfig> endpointConfigs, EndpointConfig defaultConfig) {
        if (serviceId == null || serviceId.isBlank()) {
            throw new IllegalArgumentException("Service id is required");
        }
        this.serviceId = serviceId;
        this.endpointLimiters = new HashMap<>();

        LimiterFactory factory = new LimiterFactory();
        for (EndpointConfig endpointConfig : endpointConfigs) {
            endpointLimiters.put(endpointConfig.getEndpoint(), factory.create(endpointConfig));
        }
        this.defaultLimiter = factory.create(defaultConfig);
    }

    public RateLimitResult allow(String clientId, String endpoint) {
        if (clientId == null || clientId.isBlank()) {
            throw new IllegalArgumentException("Client id is required");
        }
        if (endpoint == null || endpoint.isBlank()) {
            throw new IllegalArgumentException("Endpoint is required");
        }

        Limiter limiter = endpointLimiters.getOrDefault(endpoint, defaultLimiter);
        String key = serviceId + "|" + endpoint + "|" + clientId;
        return limiter.allow(key);
    }
}
