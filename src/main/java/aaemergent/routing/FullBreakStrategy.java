package aaemergent.routing;

import aaemergent.model.Provider;

import java.util.Optional;

public class FullBreakStrategy implements RoutingStrategy {
    private final Provider primary, secondary;
    private final int probePercent;
    public FullBreakStrategy(Provider primary, Provider secondary, int probePercent) {
        this.primary = primary; this.secondary = secondary; this.probePercent = probePercent;
    }
    public Optional<Provider> route(int bucket) {
        if (bucket < probePercent)     return Optional.of(primary);     // 0-4   -> Claude
        if (bucket < 2 * probePercent) return Optional.of(secondary);   // 5-9   -> OpenAI
        return Optional.empty();                                        // 10-99 -> reject
    }
}
