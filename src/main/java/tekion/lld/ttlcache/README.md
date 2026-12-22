# TTL Cache with an Explicit Clock (Tekion)

## Problem
In-memory cache jahan har key ka TTL hai, aur time (`now`) caller deta hai.
- `put(key, value, ttl, now)` -> expiry = `now + ttl`, overwrite pe value aur expiry dono replace
- `get(key, now)` -> live value, warna `-1`. TTL refresh nahi hota
- `remove(key, now)` -> `true` sirf agar key live thi
- `size(now)` -> live keys ka count

Key absent hai jab `now >= expiry`.

## Step 1: Clarifying questions
| Question | Assumption |
|---|---|
| Expired key jo kabhi touch na ho, uski memory free karni hai? | Haan, agli kisi bhi call pe |
| `size` har request pe call hoga? | Haan, full scan nahi chalega |
| Multiple threads? | Base mein nahi, follow-up mein |

## Step 2: Approach choose karo
| Approach | put / remove | size | Problem |
|---|---|---|---|
| Sirf HashMap, lazy check | O(1) | O(n) | untouched keys leak hoti hain |
| HashMap + min-heap (`HeapTTLCache`) | put O(log n), remove O(1) | O(1) amortized | overwrite pe purani entry heap mein padi rehti hai |
| **HashMap + TreeSet (`TTLCache`)** | O(log n) | O(1) amortized | thoda bada constant factor |

TreeSet isliye: overwrite/remove pe purani entry turant delete ho jaati hai. Stale entry ka koi case hi nahi, aur memory = live entries + jo last call ke baad expire hui.

Dono approaches ka code hai. Poora comparison aur kab kya use karein: [HEAP_VS_TREESET_README.md](HEAP_VS_TREESET_README.md)

## Step 3: Classes
- `Cache` -> interface (4 methods)
- `CacheEntry` -> immutable `key, value, expiry`
- `TTLCache` -> TreeSet implementation (follow-ups isi pe bane hain)
- `HeapTTLCache` -> heap implementation
- `Main` -> dono implementations pe same checks + space comparison

## Step 4: Core idea (TreeSet version)
Har method pehle `purgeExpired(now)` call karta hai: TreeSet ke front se due entries nikaalo, map se bhi hatao.
Uske baad map mein sirf live keys hain, isliye `size = map.size()`.

`Pehle kachra saaf, phir kaam`

## Complexity (TreeSet version)
Har entry ek baar add aur ek baar delete hoti hai, isliye purge amortized O(log n) hai.
- `put`, `remove`: O(log n)
- `get`, `size`: O(1) + purge
- Ek single call O(k log n) le sakti hai agar k keys ek saath expire hon
- Space: O(n)

## Edge cases jo bolne chahiye
- `now == expiry` -> expired (`<=` in purge)
- Same expiry wali do keys -> comparator mein key tie-breaker hai, warna TreeSet ek ko drop kar dega
- Overwrite se expiry pehle bhi aa sakti hai -> purani entry hatana zaroori
- `now + ttl` -> `long`, overflow safe
- `now` peeche gaya ya `ttl <= 0` -> `IllegalArgumentException`

## Design patterns
- **Observer**: `TTLCache` constructor ek expiry listener leta hai. Base problem ko iski zaroorat nahi, follow-up ke eviction policy ko hai
- Base mein aur koi pattern force nahi kiya. Interface hai, isliye follow-ups Decorator aur Strategy se jud jaate hain
- `remainingTtl` bhi sirf two-tier follow-up ke liye hai. Interview mein base likhte waqt dono skip kar sakte ho

## Run
Repo root se:
```bash
javac -d /tmp/ttlcache $(find src/main/java/tekion -name "*.java")
```
```bash
java -cp /tmp/ttlcache tekion.lld.ttlcache.Main
```

Follow-ups: [followup/README.md](followup/README.md)
