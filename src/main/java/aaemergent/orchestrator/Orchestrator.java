package aaemergent.orchestrator;

import aaemergent.health.HealthTracker;
import aaemergent.model.CircuitConfig;
import aaemergent.model.LlmRequest;
import aaemergent.model.Provider;
import aaemergent.model.ServiceUnavailableException;
import aaemergent.routing.RequestHasher;
import aaemergent.state.CircuitState;
import aaemergent.state.StateRegistry;

// Orchestrator (Context): har request ko current state ke hisaab se provider pe route karta hai, result record karke state transition check karta hai
public class Orchestrator {
    private final StateRegistry states;     // teeno states (CLOSED, PARTIAL_OPEN, OPEN) ke fixed objects
    private final HealthTracker health;     // har provider ki recent success/failure track karta hai
    private final CircuitConfig cfg;        // thresholds aur window settings
    private CircuitState current;           // abhi circuit kis state mein hai

    public Orchestrator(Provider primary, Provider secondary, CircuitConfig cfg) {
        this.cfg = cfg;                                                       // config save karo
        this.states = StateRegistry.create(primary, secondary, cfg);          // teeno states unki routing strategy ke saath banao
        this.current = states.closed();                                       // shuruat CLOSED se: sab traffic primary pe
        this.health = new HealthTracker(primary.name(), cfg.windowSize());    // primary ka naam do taaki uska error rate alag nikle
    }

    public String handle(LlmRequest req) throws Exception {
        // requestId ke bina bucket nahi ban sakta, isliye pehle validate karo
        if (req == null || req.requestId() == null || req.requestId().isBlank())
            throw new IllegalArgumentException("requestId required for routing");

        int bucket = RequestHasher.bucket(req.requestId());                  // requestId -> 0..99 bucket (same id = same bucket)
        Provider provider = current.route(bucket)                             // current state ki strategy se provider chuno
                .orElseThrow(() -> new ServiceUnavailableException("Service Unavailable (state=OPEN)"));   // empty = reject

        boolean failed = true;                      // maan ke chalo fail hoga; success pe hi false karenge
        try {
            String result = provider.complete(req); // actual LLM call
            failed = false;                         // yahan tak pahuche matlab call successful
            return result;                          // response caller ko wapas
        } finally {
            health.record(provider, failed);        // success ho ya exception, result hamesha record karo
            evaluate();                             // naye health data se check karo ki state badalni hai ya nahi
        }
    }

    private void evaluate() {
        CircuitState next = current.next(health.snapshot(), cfg, states);   // current state decide karti hai agli state kya hogi
        if (next != current) {                                              // same object return hua = koi transition nahi
            System.out.println("Transition: " + current.name() + " -> " + next.name());   // transition log karo
            current = next;                                                 // nayi state pe switch
            health.reset();                                                 // nayi state, fresh window
        }
    }

    public String state() { return current.name(); }   // current state ka naam (logging/testing ke liye)
}
