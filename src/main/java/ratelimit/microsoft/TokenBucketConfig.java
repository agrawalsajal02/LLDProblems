package ratelimit.microsoft;

import java.util.List;

public final class TokenBucketConfig implements AlgorithmConfig {
    private final List<BandwidthConfig> bandwidths;

    public TokenBucketConfig(List<BandwidthConfig> bandwidths) {
        if (bandwidths == null || bandwidths.isEmpty()) {
            throw new IllegalArgumentException("At least one bandwidth is required");
        }
        this.bandwidths = List.copyOf(bandwidths);
    }

    public List<BandwidthConfig> getBandwidths() {
        return bandwidths;
    }
}
