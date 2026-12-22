package tekion.lld.ttlcache.followup;

import java.util.LinkedHashSet;
import java.util.Set;

/** All operations O(1). */
public final class LRUEvictionPolicy implements EvictionPolicy {
    // Oldest access first.
    private final Set<String> keysByRecency = new LinkedHashSet<>();

    @Override
    public void onAccess(String key) {
        keysByRecency.remove(key);
        keysByRecency.add(key);
    }

    @Override
    public void onRemove(String key) {
        keysByRecency.remove(key);
    }

    @Override
    public String chooseVictim() {
        return keysByRecency.iterator().next();
    }
}
