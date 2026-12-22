package tekion.lld.ttlcache;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Heap + lazy deletion. Overwrite and remove leave the old node in the heap as a stale node;
 * it is thrown away when its own expiry arrives.
 * The map is the source of truth: a heap node is live only if the map points to that same object.
 */
public final class HeapTTLCache implements Cache {
    private final Map<String, CacheEntry> entriesByKey = new HashMap<>();

    // No key tie-breaker needed: unlike a TreeSet, a heap keeps nodes that compare as equal.
    private final PriorityQueue<CacheEntry> entriesByExpiry =
        new PriorityQueue<>(Comparator.<CacheEntry>comparingLong(e -> e.expiry));

    private int lastNow = 0;

    @Override
    public void put(String key, int value, int ttl, int now) {
        if (ttl <= 0) {
            throw new IllegalArgumentException("ttl must be positive: " + ttl);
        }
        purgeExpired(now);

        CacheEntry entry = new CacheEntry(key, value, (long) now + ttl);
        entriesByKey.put(key, entry); // the old node, if any, is now stale
        entriesByExpiry.add(entry);
    }

    @Override
    public int get(String key, int now) {
        purgeExpired(now);
        CacheEntry entry = entriesByKey.get(key);
        return entry == null ? MISS : entry.value;
    }

    @Override
    public boolean remove(String key, int now) {
        purgeExpired(now);
        return entriesByKey.remove(key) != null; // its heap node is now stale
    }

    @Override
    public int size(int now) {
        purgeExpired(now);
        return entriesByKey.size(); // never the heap size: that includes stale nodes
    }

    /** Live + stale nodes. Only for the space comparison. */
    int expiryNodeCount() {
        return entriesByExpiry.size();
    }

    private void purgeExpired(int now) {
        if (now < lastNow) {
            throw new IllegalArgumentException("Clock went backwards: " + lastNow + " -> " + now);
        }
        lastNow = now;

        while (!entriesByExpiry.isEmpty() && entriesByExpiry.peek().expiry <= now) {
            CacheEntry expired = entriesByExpiry.poll();
            // Stale check: without it, an old node would delete the newer value of the same key.
            if (entriesByKey.get(expired.key) == expired) {
                entriesByKey.remove(expired.key);
            }
        }
    }
}
