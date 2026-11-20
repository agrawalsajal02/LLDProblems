package aaemergent.routing;

import aaemergent.model.Provider;

import java.util.Optional;

public class PartialDivergenceStrategy implements RoutingStrategy {
    private final Provider primary, secondary;
    private final int probePercent;
    public PartialDivergenceStrategy(Provider primary, Provider secondary, int probePercent) {
        this.primary = primary; this.secondary = secondary; this.probePercent = probePercent;
    }
    public Optional<Provider> route(int bucket) {
        return Optional.of(bucket < probePercent ? primary : secondary);
    }
}
