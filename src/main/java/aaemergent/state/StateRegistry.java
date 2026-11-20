package aaemergent.state;

import aaemergent.model.CircuitConfig;
import aaemergent.model.Provider;
import aaemergent.routing.FullBreakStrategy;
import aaemergent.routing.PartialDivergenceStrategy;
import aaemergent.routing.PrimaryOnlyStrategy;

/** Har state ka ek hi object banta hai, aur yahin se milta hai. */
public record StateRegistry(CircuitState closed, CircuitState partial, CircuitState open) {
    public static StateRegistry create(Provider primary, Provider secondary, CircuitConfig cfg) {
        return new StateRegistry(
            new ClosedState(new PrimaryOnlyStrategy(primary)),
            new PartialOpenState(new PartialDivergenceStrategy(primary, secondary, cfg.probePercent())),
            new OpenState(new FullBreakStrategy(primary, secondary, cfg.probePercent())));
    }
}
