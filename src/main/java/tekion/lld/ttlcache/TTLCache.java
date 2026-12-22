package tekion.lld.ttlcache;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.TreeSet;
import java.util.function.Consumer;

/**
 * TreeSet + eager deletion. See HeapTTLCache for the heap + lazy deletion version.
 * Invariant: entriesByKey and entriesByExpiry always hold exactly the same entries.
 * After purgeExpired(now), both hold only live entries, so size is just map.size().
 */
public final class TTLCache implements Cache {
    private final Map<String, CacheEntry> entriesByKey = new HashMap<>();

    // Key is the tie-breaker: without it, two keys with the same expiry would be treated as duplicates.
    private final TreeSet<CacheEntry> entriesByExpiry = new TreeSet<>(
        Comparator.<CacheEntry>comparingLong(e -> e.expiry).thenComparing(e -> e.key)
    );

    private final Consumer<String> expiryListener;
    private int lastNow = 0;

    public TTLCache() {
        this(key -> { });
    }

    /** The listener is told about keys that expire, not about remove() or overwrite. */
    public TTLCache(Consumer<String> expiryListener) {
        this.expiryListener = expiryListener;
    }

    @Override
    public void put(String key, int value, int ttl, int now) {
        if (ttl <= 0) {
            throw new IllegalArgumentException("ttl must be positive: " + ttl);
        }
        purgeExpired(now);

        CacheEntry entry = new CacheEntry(key, value, (long) now + ttl);
        CacheEntry old = entriesByKey.put(key, entry);
        // Remove before add: if both have the same expiry, the set sees them as equal,
        // so add would be ignored and remove would then drop the key's only node.
        if (old != null) {
            entriesByExpiry.remove(old);
        }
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
        CacheEntry entry = entriesByKey.remove(key);
        if (entry == null) {
            return false;
        }
        entriesByExpiry.remove(entry);
        return true;
    }

    @Override
    public int size(int now) {
        purgeExpired(now);
        return entriesByKey.size();
    }

    /** Remaining TTL of a live key, or MISS. Needed by the two-tier follow-up. */
    public int remainingTtl(String key, int now) {
        purgeExpired(now);
        CacheEntry entry = entriesByKey.get(key);
        return entry == null ? MISS : (int) (entry.expiry - now);
    }

    /** Always equal to the number of live keys. Only for the space comparison. */
    int expiryNodeCount() {
        return entriesByExpiry.size();
    }

    private void purgeExpired(int now) {
        if (now < lastNow) {
            throw new IllegalArgumentException("Clock went backwards: " + lastNow + " -> " + now);
        }
        lastNow = now;

        while (!entriesByExpiry.isEmpty() && entriesByExpiry.first().expiry <= now) {
            CacheEntry expired = entriesByExpiry.pollFirst();
            entriesByKey.remove(expired.key);
            expiryListener.accept(expired.key);
        }
    }
}
