package tekion.lld.ttlcache.followup;

import tekion.lld.ttlcache.Cache;
import tekion.lld.ttlcache.TTLCache;

/** TTL cache with a maximum number of live keys. Expired keys always go before live ones. */
public final class BoundedCache implements Cache {
    private final int capacity;
    private final EvictionPolicy evictionPolicy;
    private final TTLCache cache;

    public BoundedCache(int capacity, EvictionPolicy evictionPolicy) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive: " + capacity);
        }
        this.capacity = capacity;
        this.evictionPolicy = evictionPolicy;
        // Observer: the policy must forget keys that expire on their own.
        this.cache = new TTLCache(evictionPolicy::onRemove);
    }

    @Override
    public void put(String key, int value, int ttl, int now) {
        if (ttl <= 0) {
            // Checked here too, so that an invalid put cannot evict a live key first.
            throw new IllegalArgumentException("ttl must be positive: " + ttl);
        }
        boolean isNewKey = cache.get(key, now) == MISS;
        if (isNewKey && cache.size(now) >= capacity) {
            remove(evictionPolicy.chooseVictim(), now);
        }
        cache.put(key, value, ttl, now);
        evictionPolicy.onAccess(key);
    }

    @Override
    public int get(String key, int now) {
        int value = cache.get(key, now);
        if (value != MISS) {
            evictionPolicy.onAccess(key);
        }
        return value;
    }

    @Override
    public boolean remove(String key, int now) {
        boolean removed = cache.remove(key, now);
        if (removed) {
            evictionPolicy.onRemove(key);
        }
        return removed;
    }

    @Override
    public int size(int now) {
        return cache.size(now);
    }
}
