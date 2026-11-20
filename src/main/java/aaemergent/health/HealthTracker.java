package aaemergent.health;

import aaemergent.model.Provider;

import java.util.HashMap;
import java.util.Map;

public class HealthTracker {
    private final Map<String, SlidingWindow> windows = new HashMap<>();
    private final String primaryName;
    private final int windowSize;

    public HealthTracker(String primaryName, int windowSize) {
        this.primaryName = primaryName; this.windowSize = windowSize;
    }

    public void record(Provider p, boolean failed) {
        windows.computeIfAbsent(p.name(), k -> new SlidingWindow(windowSize)).record(failed);
    }

    public HealthSnapshot snapshot() {
        int pf = 0, pc = 0, cf = 0, cc = 0;
        for (var e : windows.entrySet()) {
            SlidingWindow w = e.getValue();
            cf += w.failureCount(); cc += w.count();
            if (e.getKey().equals(primaryName)) { pf = w.failureCount(); pc = w.count(); }
        }
        return new HealthSnapshot(pc == 0 ? 0 : (double) pf / pc, pc,
                                  cc == 0 ? 0 : (double) cf / cc, cc);
    }

    public void reset() { windows.values().forEach(SlidingWindow::reset); }
}
