package aaemergent.state;

import aaemergent.health.HealthSnapshot;
import aaemergent.model.CircuitConfig;
import aaemergent.routing.RoutingStrategy;

public class PartialOpenState extends CircuitState {
    public PartialOpenState(RoutingStrategy s) { super(s); }
    public String name() { return "PARTIAL_OPEN"; }
    public CircuitState next(HealthSnapshot h, CircuitConfig cfg, StateRegistry s) {
        boolean primaryBad  = h.primarySamples()  >= cfg.minSamples() && h.primaryRate()  > cfg.openThreshold();
        boolean combinedBad = h.combinedSamples() >= cfg.minSamples() && h.combinedRate() > cfg.openThreshold();
        if (primaryBad || combinedBad) return s.open();
        if (h.primarySamples() >= cfg.minSamples() && h.primaryRate() < cfg.closeThreshold()) return s.closed();
        return this;
    }
}
