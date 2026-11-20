# LLM Provider Orchestrator with a Three-State Circuit Breaker

Requests go to a **primary** LLM provider (e.g. Claude). If the primary's error rate rises, traffic moves to a **secondary** provider (e.g. OpenAI). A small probe slice of traffic keeps going to the primary so the system can tell when it has recovered. If both providers are failing, most traffic is rejected quickly with `ServiceUnavailableException`.

## States and routing

Each request's `requestId` is hashed to a bucket from 0 to 99 (`RequestHasher`). The same id always lands in the same bucket, so routing is consistent per request.

| State          | Routing strategy            | Buckets 0–4 | Buckets 5–9 | Buckets 10–99 |
|----------------|-----------------------------|-------------|-------------|---------------|
| `CLOSED`       | `PrimaryOnlyStrategy`       | primary     | primary     | primary       |
| `PARTIAL_OPEN` | `PartialDivergenceStrategy` | primary     | secondary   | secondary     |
| `OPEN`         | `FullBreakStrategy`         | primary     | secondary   | **reject**    |

(`probePercent = 5`, so 5% probes the primary. In `OPEN`, another 5% probes the secondary.)

## Transitions

```
            primary > 5%                       primary > 90%  OR  combined > 90%
  CLOSED ─────────────────▶ PARTIAL_OPEN ─────────────────────────────────────▶ OPEN
     ▲                         │    ▲                                              │
     │      primary < 2%       │    │              primary < 50%                   │
     └─────────────────────────┘    └──────────────────────────────────────────────┘

  CLOSED ──── primary > 90% ────▶ OPEN   (jumps straight there on a sudden outage)
```

- A transition only happens once a window has at least `minSamples` (20) results, so a few early failures can't trip the breaker.
- **Hysteresis:** the breaker opens partially above 5% errors but only closes again below 2%, so it doesn't flap around a single threshold.
- After every transition the health windows are reset, so the new state is judged only on its own traffic.

## Configuration (`CircuitConfig`)

| Field                  | Default | Meaning                                             |
|------------------------|---------|-----------------------------------------------------|
| `partialOpenThreshold` | 0.05    | CLOSED → PARTIAL_OPEN when primary error rate is above this |
| `closeThreshold`       | 0.02    | PARTIAL_OPEN → CLOSED when primary error rate is below this |
| `openThreshold`        | 0.90    | → OPEN when primary (or combined) error rate is above this  |
| `halfRecoverThreshold` | 0.50    | OPEN → PARTIAL_OPEN when primary error rate is below this   |
| `probePercent`         | 5       | % of buckets used as probe traffic                 |
| `windowSize`           | 100     | Number of recent results kept per provider          |
| `minSamples`           | 20      | Results needed before any transition                |
| `timeoutMs`            | 2000    | Per-call timeout; a timeout counts as a failure     |

## Classes

| Group      | Classes | Role |
|------------|---------|------|
| Entities   | `LlmRequest`, `Provider`, `CircuitConfig`, `ServiceUnavailableException` | Request, provider contract, settings, rejection error |
| Routing    | `RequestHasher` | Hashes `requestId` to a bucket 0–99 (murmur3 finalizer for good spread; `floorMod` so the result is never negative) |
| Strategy   | `RoutingStrategy`, `PrimaryOnlyStrategy`, `PartialDivergenceStrategy`, `FullBreakStrategy` | Picks a provider for a bucket; empty means reject |
| Health     | `SlidingWindow`, `HealthTracker`, `HealthSnapshot` | Fixed-size ring buffer of pass/fail per provider; snapshot gives primary and combined error rates |
| State      | `CircuitState`, `ClosedState`, `PartialOpenState`, `OpenState`, `StateRegistry` | Each state holds its strategy and decides the next state from a health snapshot |
| Context    | `Orchestrator` | Routes, calls the provider with a timeout, records the result, and evaluates transitions |
| Simulation | `FakeProvider`, `Main` | Providers with an adjustable failure rate, plus a four-phase load test |

## Design patterns

- **State:** `CircuitState` subclasses own the transition rules. `Orchestrator` holds the current state and delegates routing to it.
- **Strategy:** each state is given a `RoutingStrategy`, so routing is kept separate from transition logic.
- **Singleton per state (`StateRegistry`):** each state has exactly one instance. That lets `AtomicReference.compareAndSet` compare states by identity.

## Concurrency

- `current` is an `AtomicReference<CircuitState>`. Each request reads the state once (`observed`). After the call it tries `compareAndSet(observed, next)`, so when many threads see the same trigger, only one of them performs the transition.
- `SlidingWindow` methods are `synchronized`, so `snapshot()` returns failure count and total count from the same moment.
- `HealthTracker` stores windows in a `ConcurrentHashMap`.
- Provider calls run on a separate `providerPool` with `Future.get(timeout)`. On timeout the future is cancelled so the stuck thread is freed.

## Running

From `src/main/java`:

```bash
javac -d /tmp/out aaemergent/*.java
java -cp /tmp/out aaemergent.Main
```

Or run `aaemergent.Main` directly from IntelliJ.

### Sample output

```
Healthy -> state=CLOSED {claude=2000}
Transition: CLOSED -> PARTIAL_OPEN
Claude 30% errors -> state=PARTIAL_OPEN {claude=217, openai=4707, ExecutionException=76}
Transition: PARTIAL_OPEN -> OPEN
Both down -> state=OPEN {openai=24, claude=14, ServiceUnavailableException=17063, ExecutionException=2899}
Transition: OPEN -> PARTIAL_OPEN
Transition: PARTIAL_OPEN -> CLOSED
Recovered -> state=CLOSED {claude=18582, openai=516, ServiceUnavailableException=902}
```

Counts change from run to run because failures are random. The sequence of states should stay the same.

## Known limitations / follow-ups

- **Stale results after a transition:** a request that started under the old state can still record its result after the windows are reset. Its `compareAndSet` then fails, so it can't trigger a wrong transition, but its result still lands in the new window.
- **Count-based window:** the window holds the last N results, not the last N seconds. With low traffic, old results can keep deciding the state for a long time.
- **All failures are treated the same:** timeouts, rate limits (429) and bad requests (4xx) all count as provider failures. A real system would ignore client errors.
- **No retry or fallback within a request:** if the primary fails a request, that request is not retried on the secondary.
