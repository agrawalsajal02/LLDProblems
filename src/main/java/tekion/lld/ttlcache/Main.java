package tekion.lld.ttlcache;

public final class Main {
    public static void main(String[] args) {
        example1();
        example2();
        sameExpiryKeysAreIndependent();
        System.out.println("\nAll checks passed");
    }

    private static void example1() {
        System.out.println("Example 1");
        Cache cache = new TTLCache();
        cache.put("a", 7, 5, 0);
        cache.put("a", 8, 10, 2);
        check("get(a, 5)", 8, cache.get("a", 5));
        check("get(a, 12)", -1, cache.get("a", 12));
        check("size(12)", 0, cache.size(12));
    }

    private static void example2() {
        System.out.println("\nExample 2");
        Cache cache = new TTLCache();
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

    private static void sameExpiryKeysAreIndependent() {
        System.out.println("\nTwo keys with the same expiry");
        Cache cache = new TTLCache();
        cache.put("a", 1, 5, 0);
        cache.put("b", 2, 5, 0);
        check("remove(a, 1)", true, cache.remove("a", 1));
        check("get(b, 4)", 2, cache.get("b", 4));
        check("size(5)", 0, cache.size(5));
    }

    private static void check(String call, Object expected, Object actual) {
        System.out.println(call + " = " + actual);
        if (!expected.equals(actual)) {
            throw new AssertionError(call + ": expected " + expected + " but got " + actual);
        }
    }
}
