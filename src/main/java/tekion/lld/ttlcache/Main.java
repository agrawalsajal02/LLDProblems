package tekion.lld.ttlcache;

import java.util.function.Supplier;

public final class Main {
    public static void main(String[] args) {
        runAll("TreeSet + eager deletion", TTLCache::new);
        runAll("Heap + lazy deletion", HeapTTLCache::new);
        compareSpace();
        System.out.println("\nAll checks passed");
    }

    private static void runAll(String approach, Supplier<Cache> newCache) {
        System.out.println("\n===== " + approach + " =====");
        example1(newCache.get());
        example2(newCache.get());
        sameExpiryKeysAreIndependent(newCache.get());
        overwriteWithSameExpiry(newCache.get());
    }

    private static void example1(Cache cache) {
        System.out.println("Example 1");
        cache.put("a", 7, 5, 0);
        cache.put("a", 8, 10, 2);
        check("get(a, 5)", 8, cache.get("a", 5));
        check("get(a, 12)", -1, cache.get("a", 12));
        check("size(12)", 0, cache.size(12));
    }

    private static void example2(Cache cache) {
        System.out.println("\nExample 2");
        cache.put("x", 1, 10, 0);
        cache.put("y", 2, 3, 1);
        check("size(3)", 2, cache.size(3));
        cache.put("x", 5, 2, 3);
        check("remove(y, 4)", false, cache.remove("y", 4));
        check("get(x, 4)", 5, cache.get("x", 4));
        check("get(x, 5)", -1, cache.get("x", 5));
        cache.put("y", 6, 1, 5);
        check("remove(y, 5)", true, cache.remove("y", 5));
        check("size(5)", 0, cache.size(5));
    }

    private static void sameExpiryKeysAreIndependent(Cache cache) {
        System.out.println("\nTwo keys with the same expiry");
        cache.put("a", 1, 5, 0);
        cache.put("b", 2, 5, 0);
        check("remove(a, 1)", true, cache.remove("a", 1));
        check("get(b, 4)", 2, cache.get("b", 4));
        check("size(5)", 0, cache.size(5));
    }

    private static void overwriteWithSameExpiry(Cache cache) {
        System.out.println("\nOverwrite with the same expiry");
        cache.put("a", 1, 5, 0);
        cache.put("a", 2, 4, 1);
        check("get(a, 4)", 2, cache.get("a", 4));
        check("get(a, 5)", -1, cache.get("a", 5));
        check("size(5)", 0, cache.size(5));
    }

    private static void compareSpace() {
        System.out.println("\n===== Space: one key overwritten 100000 times =====");
        TTLCache treeSet = new TTLCache();
        HeapTTLCache heap = new HeapTTLCache();
        for (int i = 0; i < 100_000; i++) {
            treeSet.put("a", i, 1_000_000_000, i);
            heap.put("a", i, 1_000_000_000, i);
        }
        check("TreeSet nodes", 1, treeSet.expiryNodeCount());
        check("Heap nodes", 100_000, heap.expiryNodeCount());
        check("Heap live keys", 1, heap.size(100_000));
    }

    private static void check(String call, Object expected, Object actual) {
        System.out.println(call + " = " + actual);
        if (!expected.equals(actual)) {
            throw new AssertionError(call + ": expected " + expected + " but got " + actual);
        }
    }
}
