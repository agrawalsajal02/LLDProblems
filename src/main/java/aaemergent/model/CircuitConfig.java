package aaemergent.model;

public record CircuitConfig(
        double partialOpenThreshold,   // 0.05
        double closeThreshold,         // 0.02  (hysteresis: PARTIAL -> CLOSED)
        double openThreshold,          // 0.90
        double halfRecoverThreshold,   // 0.50  (OPEN -> PARTIAL)
        int probePercent,              // 5
        int windowSize,                // 100
        int minSamples) {}             // 20
