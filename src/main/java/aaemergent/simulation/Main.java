package aaemergent.simulation;

import aaemergent.model.CircuitConfig;
import aaemergent.model.LlmRequest;
import aaemergent.orchestrator.Orchestrator;

import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

public class Main {
    public static void main(String[] args) {
        CircuitConfig cfg = new CircuitConfig(0.05, 0.02, 0.90, 0.50, 5, 100, 20);
        FakeProvider claude = new FakeProvider("claude", 0.0);
        FakeProvider openai = new FakeProvider("openai", 0.0);
        Orchestrator orch = new Orchestrator(claude, openai, cfg);

        phase(orch, 2000, "Healthy");


        claude.failRate = 0.30;
        phase(orch, 5000, "Claude 30% errors");

        claude.failRate = 0.99;
        openai.failRate = 0.99;
        phase(orch, 20000, "Both down");

        claude.failRate = 0.0;
        openai.failRate = 0.0;
        phase(orch, 20000, "Recovered");
    }

    static void phase(Orchestrator orch, int n, String label) {
        Map<String, Integer> stats = new TreeMap<>();
        for (int i = 0; i < n; i++) {
            String key;
            try {
                key = orch.handle(new LlmRequest(UUID.randomUUID().toString(), "hi"));
            } catch (Exception e) {
                key = e.getClass().getSimpleName();
            }
            stats.merge(key, 1, Integer::sum);
        }
        System.out.println(label + " -> state=" + orch.state() + " " + stats);
    }
}
