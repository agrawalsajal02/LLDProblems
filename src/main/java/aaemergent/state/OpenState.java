package aaemergent.state;

import aaemergent.health.HealthSnapshot;
import aaemergent.model.CircuitConfig;
import aaemergent.routing.RoutingStrategy;

public class OpenState extends CircuitState {
    public OpenState(RoutingStrategy s) {
        super(s);
    }

    public String name() {
        return "OPEN";
    }

    public CircuitState next(HealthSnapshot h, CircuitConfig cfg, StateRegistry s) {
        if (h.primarySamples() >= cfg.minSamples() && h.primaryRate() < cfg.halfRecoverThreshold())
            return s.partial();
        return this;
    }
}
