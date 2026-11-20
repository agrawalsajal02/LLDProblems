package aaemergent.simulation;

import aaemergent.model.LlmRequest;
import aaemergent.model.Provider;

import java.util.Random;

class FakeProvider implements Provider {
    private final String name;
    private final Random random = new Random();
    double failRate;

    FakeProvider(String name, double failRate) {
        this.name = name;
        this.failRate = failRate;
    }

    public String name() {
        return name;
    }

    public String complete(LlmRequest r) throws Exception {
        if (random.nextDouble() < failRate) throw new RuntimeException(name + " error");
        return name;
    }
}
