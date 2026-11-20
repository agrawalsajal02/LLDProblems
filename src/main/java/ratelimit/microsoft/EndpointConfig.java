package ratelimit.microsoft;

public final class EndpointConfig {
    private final String endpoint;
    private final LimiterAlgorithm algorithm;
    private final AlgorithmConfig config;

    public EndpointConfig(String endpoint, LimiterAlgorithm algorithm, AlgorithmConfig config) {
        if (endpoint == null || endpoint.isBlank()) {
            throw new IllegalArgumentException("Endpoint is required");
        }
        if (algorithm == null || config == null) {
            throw new IllegalArgumentException("Algorithm and config are required");
        }
        this.endpoint = endpoint;
        this.algorithm = algorithm;
        this.config = config;
    }

    public String getEndpoint() {
        return endpoint;
    }

    public LimiterAlgorithm getAlgorithm() {
        return algorithm;
    }

    public AlgorithmConfig getConfig() {
        return config;
    }
}
