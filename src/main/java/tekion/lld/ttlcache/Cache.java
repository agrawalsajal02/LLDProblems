package tekion.lld.ttlcache;

public interface Cache {
    int MISS = -1;

    void put(String key, int value, int ttl, int now);

    int get(String key, int now);

    boolean remove(String key, int now);

    int size(int now);
}
