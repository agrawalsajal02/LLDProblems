package aaemergent.routing;

import aaemergent.model.Provider;

import java.util.Optional;

public class PrimaryOnlyStrategy implements RoutingStrategy {
    private final Provider primary;
    public PrimaryOnlyStrategy(Provider primary) { this.primary = primary; }
    public Optional<Provider> route(int bucket) { return Optional.of(primary); }
}
