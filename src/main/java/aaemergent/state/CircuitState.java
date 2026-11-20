package aaemergent.state;

import aaemergent.health.HealthSnapshot;
import aaemergent.model.CircuitConfig;
import aaemergent.model.Provider;
import aaemergent.routing.RoutingStrategy;

import java.util.Optional;

// State Pattern
public abstract class CircuitState {
    protected final RoutingStrategy strategy;

    protected CircuitState(RoutingStrategy strategy) {
        this.strategy = strategy;
    }

    public abstract String name();

    /**
     * Returns this if no transition.
     */
    public abstract CircuitState next(HealthSnapshot h, CircuitConfig cfg, StateRegistry states);

    public Optional<Provider> route(int bucket) {
        return strategy.route(bucket);
    }
}
