5223. Design an LLM Orchestrator with Multi-Threshold Circuit Breaker
      Low-Level Design (LLD)Object-Oriented DesignDesign PatternsState PatternState PatternCircuit Breakermicroservices / distributed systems
      Medium
      Design and implement a low-level system for an LLM Orchestrator that manages requests across multiple providers (e.g., Claude and OpenAI) based on real-time error rates.

Requirements:
Default Routing: All incoming calls should initially be routed to Provider A (Claude).
Threshold 1 (Partial Divergence): If the error rate from Provider A exceeds 5%, the system must automatically divert 95% of the traffic to Provider B (OpenAI), while continuing to send 5% to Provider A to monitor recovery.
Threshold 2 (Full Circuit Break): If the combined or primary error rate exceeds 90%, the system should respond to clients with a 'Service Unavailable' error. However, it should still allow 5% of traffic to flow to both Provider A and Provider B to check for service restoration.
Routing Logic: Implement a consistent routing mechanism to decide which provider a specific request should be sent to (e.g., based on hashing a Request ID).
Design Constraints:
Use the State Pattern to manage the different operational states of the orchestrator.
Use the Strategy Pattern to define the routing strategies for different thresholds.
The code should be production-level, clearly defining entities such as Orchestrator, Provider, CircuitState, and RoutingStrategy.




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

## Package layout

```
aaemergent/
├── model/          LlmRequest, Provider, CircuitConfig, ServiceUnavailableException
├── routing/        RequestHasher, RoutingStrategy, PrimaryOnlyStrategy,
│                   PartialDivergenceStrategy, FullBreakStrategy
├── health/         SlidingWindow, HealthSnapshot, HealthTracker
├── state/          CircuitState, ClosedState, PartialOpenState, OpenState, StateRegistry
├── orchestrator/   Orchestrator
└── simulation/     FakeProvider, Main
```

| Package        | Role |
|----------------|------|
| `model`        | Request, provider contract, settings, rejection error |
| `routing`      | `RequestHasher` hashes `requestId` to a bucket 0–99 (murmur3 finalizer for good spread; `floorMod` so the result is never negative). The strategies pick a provider for a bucket; empty means reject |
| `health`       | Fixed-size ring buffer of pass/fail per provider; snapshot gives primary and combined error rates. `SlidingWindow` is package-private and only used here |
| `state`        | Each state holds its strategy and decides the next state from a health snapshot |
| `orchestrator` | Routes, calls the provider, records the result, and evaluates transitions |
| `simulation`   | Providers with an adjustable failure rate, plus a four-phase load test |

## Design patterns

- **State:** `CircuitState` subclasses own the transition rules. `Orchestrator` holds the current state and delegates routing to it.
- **Strategy:** each state is given a `RoutingStrategy`, so routing is kept separate from transition logic.
- **Singleton per state (`StateRegistry`):** each state has exactly one instance, so the orchestrator can detect a transition with a simple `next != current` check.

## Single-threaded (for now)

This version runs everything on one thread to keep it easy to follow: the provider is called directly, `current` is a plain field, and the health classes use a `HashMap` with no locking. Thread safety and per-call timeouts are left as a follow-up (see below).

## Running

From `src/main/java`:

```bash
javac -d /tmp/out $(find aaemergent -name "*.java")
java -cp /tmp/out aaemergent.simulation.Main
```

Or run `aaemergent.simulation.Main` directly from IntelliJ.

### Sample output

```
Healthy -> state=CLOSED {claude=2000}
Transition: CLOSED -> PARTIAL_OPEN
Claude 30% errors -> state=PARTIAL_OPEN {claude=208, openai=4712, RuntimeException=80}
Transition: PARTIAL_OPEN -> OPEN
Both down -> state=OPEN {RuntimeException=3480, ServiceUnavailableException=16477, claude=9, openai=34}
Transition: OPEN -> PARTIAL_OPEN
Transition: PARTIAL_OPEN -> CLOSED
Recovered -> state=CLOSED {ServiceUnavailableException=971, claude=18500, openai=529}
```

Counts change from run to run because failures are random. The sequence of states should stay the same.

## Known limitations / follow-ups

- **Not thread-safe:** only call `Orchestrator.handle` from one thread. Making it concurrent needs an `AtomicReference` for the state (with `compareAndSet` so only one thread performs a transition), synchronized or lock-protected windows, and a `ConcurrentHashMap`.
- **No timeout:** a hung provider call blocks the caller forever. Adding a timeout means running calls on an executor and using `Future.get(timeout)`.
- **Count-based window:** the window holds the last N results, not the last N seconds. With low traffic, old results can keep deciding the state for a long time.
- **All failures are treated the same:** rate limits (429) and bad requests (4xx) all count as provider failures. A real system would ignore client errors.
- **No retry or fallback within a request:** if the primary fails a request, that request is not retried on the secondary.
