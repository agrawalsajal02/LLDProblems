package tekion.lld.ttlcache.followup;

/** Strategy: decides which live key goes when the cache is full. */
public interface EvictionPolicy {
    /** Called on every put and every successful get. */
    void onAccess(String key);

    /** Called when a key leaves the cache: removed, expired or evicted. */
    void onRemove(String key);

    /** Only called when at least one key is tracked. */
    String chooseVictim();
}
