package aaemergent.routing;

import aaemergent.model.Provider;

import java.util.Optional;

// Strategy Pattern: routing per threshold
public interface RoutingStrategy {
    /** Empty return = reject (Service Unavailable). */
    Optional<Provider> route(int bucket);
}
