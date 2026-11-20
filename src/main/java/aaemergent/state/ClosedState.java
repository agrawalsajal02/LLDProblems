package aaemergent.state;

import aaemergent.health.HealthSnapshot;
import aaemergent.model.CircuitConfig;
import aaemergent.routing.RoutingStrategy;

public class ClosedState extends CircuitState {
    public ClosedState(RoutingStrategy s) { super(s); }
    public String name() { return "CLOSED"; }
    public CircuitState next(HealthSnapshot h, CircuitConfig cfg, StateRegistry s) {
        if (h.primarySamples() < cfg.minSamples()) return this;
        if (h.primaryRate() > cfg.openThreshold())        return s.open();     // seedha 90%+ bhi ho sakta hai
        if (h.primaryRate() > cfg.partialOpenThreshold()) return s.partial();
        return this;
    }
}
