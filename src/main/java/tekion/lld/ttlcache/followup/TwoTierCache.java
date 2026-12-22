package tekion.lld.ttlcache.followup;

import tekion.lld.ttlcache.Cache;
import tekion.lld.ttlcache.TTLCache;

/**
 * Small fast L1 in front of a large L2. Writes go to both tiers (write-through),
 * so L2 holds every live key and is the source of truth for remove() and size().
 */
public final class TwoTierCache implements Cache {
    private final Cache l1;
    private final TTLCache l2;

    public TwoTierCache(Cache l1, TTLCache l2) {
        this.l1 = l1;
        this.l2 = l2;
    }

    @Override
    public void put(String key, int value, int ttl, int now) {
        l2.put(key, value, ttl, now);
        l1.put(key, value, ttl, now);
    }

    @Override
    public int get(String key, int now) {
        int value = l1.get(key, now);
        if (value != MISS) {
            return value;
        }
        value = l2.get(key, now);
        if (value != MISS) {
            // Promote with the REMAINING ttl. Using the original ttl would extend the key's life.
            l1.put(key, value, l2.remainingTtl(key, now), now);
        }
        return value;
    }

    @Override
    public boolean remove(String key, int now) {
        l1.remove(key, now);
        return l2.remove(key, now);
    }

    @Override
    public int size(int now) {
        return l2.size(now);
    }
}
