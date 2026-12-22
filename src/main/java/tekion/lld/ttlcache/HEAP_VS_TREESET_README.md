# Heap vs TreeSet for TTL Cache

- `HeapTTLCache` -> heap + **lazy** deletion
- `TTLCache` -> TreeSet + **eager** deletion

Dono mein `HashMap` lookup ke liye same hai. Farak sirf expiry order rakhne wale structure mein hai.

`Heap: purana node pada rehne do, baad mein dekhenge. TreeSet: purana node abhi hatao.`

## Complexity
P = total puts, L = live keys, H = heap size (live + stale), to `L <= H <= P`.

| | Heap + lazy | TreeSet + eager |
|---|---|---|
| put (nayi key) | O(log H) | O(log L) |
| put (overwrite) | O(log H), sirf naya node add | O(log L), purana delete + naya add |
| remove | **O(1)**, sirf map se | O(log L), map + set dono se |
| get, size | O(1) | O(1) |
| Ek expired node hatana | O(log H) | O(log L) |
| **Space** | O(H), worst case O(P) | **O(L)** |

Har method mein expired nodes hatane ka cost alag se judta hai. Woh amortized hai: har node ek baar add aur zyada se zyada ek baar delete hota hai. Ek single call mehngi ho sakti hai, par P puts ka total O(P log P) hi rehta hai.

## Space ka farak
Ek hi key 1 lakh baar overwrite, bade TTL ke saath (`Main.compareSpace` yahi chalata hai):

| | Nodes | Live keys |
|---|---|---|
| Heap | 100000 (99999 stale) | 1 |
| TreeSet | 1 | 1 |

Stale nodes tab tak memory mein rehte hain jab tak unki apni expiry nahi aati.

## Code ka farak
| | Heap | TreeSet |
|---|---|---|
| put | `heap.add(entry)` | pehle `set.remove(old)`, phir `set.add(entry)` |
| remove | kuch nahi, node stale ho jaata hai | `set.remove(entry)` |
| purge | stale check zaroori | stale check nahi chahiye |
| comparator | sirf expiry | expiry, phir key |

## Common bugs

### Heap
1. **Stale check bhoolna.** `a` ki expiry 5 thi, overwrite se 12 ho gayi. Time 5 pe purana node niklega aur bina check ke nayi value delete kar dega. Isliye `map.get(key) == node` tabhi delete
2. **`size` mein `heap.size()` return karna.** Usme stale nodes bhi hain. Hamesha `map.size()`

### TreeSet
1. **Comparator mein key na daalna.** Same expiry wali do alag keys duplicate maani jaayengi, ek add hi nahi hogi
2. **Pehle add, phir remove.** Agar nayi expiry purani ke barabar hai to add ignore hoga, phir remove purana node bhi hata dega. Key kabhi expire hi nahi hogi

## Kab kya use karein
| Situation | Choice | Kyun |
|---|---|---|
| Overwrite/remove kam, ya TTL chhota | Heap | stale nodes kam, array-based isliye fast |
| Remove bahut zyada, memory ki chinta nahi | Heap | remove O(1) |
| Same keys baar baar overwrite + lamba TTL | TreeSet | heap stale nodes se bharta jaayega |
| Memory live keys tak bounded chahiye | TreeSet | space O(L) |
| Is problem ki limit (10^5 calls) | Dono | heap mein max 10^5 nodes, koi dikkat nahi |

### Rough timing (10 lakh puts, random TTL, ek machine pe)
| Workload | Heap | TreeSet |
|---|---|---|
| 2 lakh keys, chhota TTL (max 20 hazaar) | ~400 ms | ~780 ms |
| 2 lakh keys, lamba TTL (max 10 lakh) | ~740 ms | ~2530 ms |
| 1 hazaar keys, lamba TTL, yaani overwrite heavy | ~540 ms | ~460 ms |

Numbers sirf direction ke liye hain, exact benchmark nahi. Heap aam taur pe fast hai; TreeSet tab barabar ya aage aata hai jab live keys kam aur overwrites bahut hon.

## Interviewer pooche: "Heap ki memory bhi bound kar sakte ho?"
Haan. Jab `heap.size() > 2 * map.size()` ho (aur heap bahut chhota na ho), heap ko sirf live entries se dobara banao. Rebuild O(H) hai, par utne hi stale nodes jama hone ke baad hota hai, isliye amortized O(1). Space O(L) ho jaata hai. Badle mein code thoda badhta hai aur kabhi kabhi ek call slow hoti hai.

## Follow-ups TreeSet version pe kyun hain?
Eager deletion mein set aur map hamesha same entries rakhte hain, isliye expiry listener seedha hai: jo node nikla woh sach mein expire hua. `ThreadSafeCache`, `ShardedCache` aur `PersistentCache` kisi bhi `Cache` ke saath chalte hain, `HeapTTLCache` ke saath bhi.

## Interview line
`Dono mein put O(log n) hai, lekin heap ka space total puts par depend karta hai aur TreeSet ka sirf live keys par. Badle mein TreeSet ka remove O(1) se O(log n) ho jaata hai.`
