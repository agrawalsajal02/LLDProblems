package tekion.lld.ttlcache.followup;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import tekion.lld.ttlcache.Cache;

/** Reduces lock contention: each key belongs to one shard, and each shard has its own lock. */
public final class ShardedCache implements Cache {
    private final List<Cache> shards = new ArrayList<>();

    public ShardedCache(int shardCount, Supplier<Cache> shardFactory) {
        if (shardCount <= 0) {
            throw new IllegalArgumentException("shardCount must be positive: " + shardCount);
        }
        for (int i = 0; i < shardCount; i++) {
            shards.add(new ThreadSafeCache(shardFactory.get()));
        }
    }

    @Override
    public void put(String key, int value, int ttl, int now) {
        shardFor(key).put(key, value, ttl, now);
    }

    @Override
    public int get(String key, int now) {
        return shardFor(key).get(key, now);
    }

    @Override
    public boolean remove(String key, int now) {
        return shardFor(key).remove(key, now);
    }

    /** Shards are locked one by one, so under concurrent writes this is not an atomic snapshot. */
    @Override
    public int size(int now) {
        int total = 0;
        for (Cache shard : shards) {
            total += shard.size(now);
        }
        return total;
    }

    private Cache shardFor(String key) {
        return shards.get(Math.floorMod(key.hashCode(), shards.size()));
    }
}
