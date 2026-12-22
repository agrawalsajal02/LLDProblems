# TTL Cache Follow-ups

Note: original page pe follow-up section locked tha. Ye questions problem statement se nikale hain: thread wala clarifying question, aur jo cheezein base mein explicitly excluded hain (capacity eviction, second tier, persistence).

| Follow-up | Class | Pattern |
|---|---|---|
| 1. Thread safety | `ThreadSafeCache`, `ShardedCache` | Decorator |
| 2. Capacity eviction | `BoundedCache`, `EvictionPolicy` (LRU, LFU) | Strategy + Observer |
| 3. Second tier | `TwoTierCache` | Composition, write-through |
| 4. Persistence | `PersistentCache` | Decorator + append-only log |

## 1. Multiple threads
- Har call do structures (map + TreeSet) saath mein badalti hai, isliye `ConcurrentHashMap` akela kaafi nahi. Ek lock chahiye
- **ReadWriteLock kyun nahi?** `get` aur `size` bhi purge karte hain, yaani woh bhi write hain
- **Clock race**: thread A ne `now=5` liya, thread B ne `now=6` leke lock pehle le liya. A ki call ab "past" mein hai. Fix: lock ke andar `max(lastNow, now)`
- **Contention zyada ho** -> `ShardedCache`: key hash se shard, har shard ka apna lock
- Trade-off: sharded `size` atomic snapshot nahi hai

## 2. Capacity limit
- Order important hai: pehle expired hatao, phir bhi full ho tabhi live key evict karo
- Existing key ka overwrite kabhi evict nahi karta
- `EvictionPolicy` strategy hai: naya policy = nayi class, `BoundedCache` untouched
- Key apne aap expire ho to policy ko batana padta hai, warna woh mari hui key ko victim chun lega. Isliye expiry listener
- LRU O(1), LFU O(log f) jahan f = distinct frequencies

## 3. Second tier
- L1 chhota aur fast (bounded), L2 bada. Write dono mein jaata hai, isliye L2 source of truth hai
- **Main trap**: L2 se L1 mein promote karte waqt *remaining* TTL do, original nahi. Warna read se key ki life badh jaayegi
- Yahan L2 in-memory hai. Real mein Redis hoga: network failure aur multiple app servers ke stale L1 handle karne padenge (short L1 TTL ya invalidation events)

## 4. Persistence
- Har `put` aur successful `remove` log mein append, startup pe replay
- Explicit clock ka fayda: `now` log mein hai, isliye replay deterministic hai aur original expiry wapas aati hai
- `now` restart ke baad bhi aage hi badhna chahiye (epoch seconds, process uptime nahi)
- Crash mid-write -> last adhuri line drop
- Simple rakha hai: har write pe file open hoti hai, `fsync` nahi hai (power loss mein last writes ja sakte hain), aur log compaction nahi hai. Production mein periodic snapshot + log truncate

## Combine kaise karein
Decorators stack hote hain. Lock sabse bahar rakho, taaki log ka order aur memory ka order same rahe:
```java
Cache cache = new ThreadSafeCache(
    new PersistentCache(new BoundedCache(1000, new LRUEvictionPolicy()), logPath));
```
Catch: `get` log nahi hota, isliye restart ke baad LRU/LFU ka access order (aur isliye kaunsi keys bachi hain) thoda alag ho sakta hai.

## Run
Compile command [base README](../README.md) mein hai, phir:
```bash
java -cp /tmp/ttlcache tekion.lld.ttlcache.followup.FollowupMain
```
