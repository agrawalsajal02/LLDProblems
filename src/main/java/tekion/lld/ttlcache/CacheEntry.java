package tekion.lld.ttlcache;

final class CacheEntry {
    final String key;
    final int value;
    final long expiry;

    CacheEntry(String key, int value, long expiry) {
        this.key = key;
        this.value = value;
        this.expiry = expiry;
    }
}
