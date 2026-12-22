package tekion.lld.ttlcache.followup;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import tekion.lld.ttlcache.Cache;
import tekion.lld.ttlcache.TTLCache;

public final class FollowupMain {
    public static void main(String[] args) throws Exception {
        concurrency("single lock", new ThreadSafeCache(new TTLCache()));
        concurrency("sharded", new ShardedCache(8, TTLCache::new));
        lruEviction();
        lfuEviction();
        twoTier();
        persistence();
        System.out.println("\nAll checks passed");
    }

    private static void concurrency(String name, Cache cache) throws Exception {
        System.out.println("\nFollow-up 1: concurrency, " + name);
        int threads = 8;
        int keysPerThread = 2000;
        AtomicInteger clock = new AtomicInteger();
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        List<Future<?>> futures = new ArrayList<>();
        for (int t = 0; t < threads; t++) {
            String prefix = "thread" + (char) ('a' + t);
            futures.add(pool.submit(() -> {
                for (int i = 0; i < keysPerThread; i++) {
                    cache.put(prefix + i, i, 1_000_000, clock.incrementAndGet());
                    if (i % 2 == 0) {
                        cache.remove(prefix + i, clock.incrementAndGet());
                    }
                }
            }));
        }
        for (Future<?> future : futures) {
            future.get(); // rethrows any failure from the worker
        }
        pool.shutdown();
        check("live keys", threads * keysPerThread / 2, cache.size(clock.get()));
        check("after expiry", 0, cache.size(clock.get() + 1_000_000));
    }

    private static void lruEviction() {
        System.out.println("\nFollow-up 2: capacity 2, LRU");
        Cache cache = new BoundedCache(2, new LRUEvictionPolicy());
        cache.put("a", 1, 100, 0);
        cache.put("b", 2, 5, 1);
        cache.get("a", 2);
        cache.put("c", 3, 100, 3);
        check("b was least recent, evicted", -1, cache.get("b", 3));
        check("a survives", 1, cache.get("a", 3));

        cache = new BoundedCache(2, new LRUEvictionPolicy());
        cache.put("a", 1, 100, 0);
        cache.put("b", 2, 5, 1);
        cache.put("c", 3, 100, 6);
        check("b expired at 6, so LRU key a is not evicted", 1, cache.get("a", 6));
        check("size", 2, cache.size(6));
    }

    private static void lfuEviction() {
        System.out.println("\nFollow-up 2: capacity 2, LFU");
        Cache cache = new BoundedCache(2, new LFUEvictionPolicy());
        cache.put("a", 1, 100, 0);
        cache.get("a", 1);
        cache.put("b", 2, 100, 2);
        cache.put("c", 3, 100, 3);
        check("a has more hits, survives", 1, cache.get("a", 3));
        check("b evicted", -1, cache.get("b", 3));
    }

    private static void twoTier() {
        System.out.println("\nFollow-up 3: two tiers, L1 capacity 1");
        Cache cache = new TwoTierCache(new BoundedCache(1, new LRUEvictionPolicy()), new TTLCache());
        cache.put("a", 1, 10, 0);
        cache.put("b", 2, 100, 0);
        check("a comes from L2 and is promoted", 1, cache.get("a", 8));
        check("promotion did not extend a's life", -1, cache.get("a", 10));
        check("size", 1, cache.size(10));
    }

    private static void persistence() throws IOException {
        System.out.println("\nFollow-up 4: restart from log");
        Path log = Files.createTempFile("ttlcache", ".log");
        try {
            Cache cache = new PersistentCache(new TTLCache(), log);
            cache.put("a", 1, 10, 0);
            cache.put("b", 2, 100, 1);
            cache.put("c", 3, 100, 2);
            cache.remove("c", 3);
            Files.write(log, "PUT d 4".getBytes(StandardCharsets.UTF_8), StandardOpenOption.APPEND);

            Cache restarted = new PersistentCache(new TTLCache(), log);
            check("a keeps its original expiry (live)", 1, restarted.get("a", 9));
            check("a keeps its original expiry (gone)", -1, restarted.get("a", 10));
            check("b restored", 2, restarted.get("b", 10));
            check("size: c removed, half-written d dropped", 1, restarted.size(10));

            restarted.put("e", 5, 100, 11);
            check("log is still usable", 2, new PersistentCache(new TTLCache(), log).size(11));
        } finally {
            Files.deleteIfExists(log);
        }
    }

    private static void check(String label, int expected, int actual) {
        System.out.println(label + " = " + actual);
        if (expected != actual) {
            throw new AssertionError(label + ": expected " + expected + " but got " + actual);
        }
    }
}
