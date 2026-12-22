package tekion.lld.ttlcache.followup;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Least frequently used, ties broken by least recently used.
 * A TreeMap instead of the usual minFrequency counter, because expiry can remove any key
 * and the next minimum is then not simply min + 1.
 */
public final class LFUEvictionPolicy implements EvictionPolicy {
    private final Map<String, Integer> frequencyByKey = new HashMap<>();
    private final TreeMap<Integer, Set<String>> keysByFrequency = new TreeMap<>();

    @Override
    public void onAccess(String key) {
        int frequency = frequencyByKey.getOrDefault(key, 0);
        onRemove(key);
        frequencyByKey.put(key, frequency + 1);
        keysByFrequency.computeIfAbsent(frequency + 1, f -> new LinkedHashSet<>()).add(key);
    }

    @Override
    public void onRemove(String key) {
        Integer frequency = frequencyByKey.remove(key);
        if (frequency == null) {
            return;
        }
        Set<String> keys = keysByFrequency.get(frequency);
        keys.remove(key);
        if (keys.isEmpty()) {
            keysByFrequency.remove(frequency);
        }
    }

    @Override
    public String chooseVictim() {
        return keysByFrequency.firstEntry().getValue().iterator().next();
    }
}
