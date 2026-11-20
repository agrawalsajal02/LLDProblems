package aaemergent.health;

import java.util.Arrays;

// Health tracking: last N results ka ring buffer
class SlidingWindow {
    private final boolean[] failures;
    private int index, count, failureCount;
    SlidingWindow(int size) { failures = new boolean[size]; }

    void record(boolean failed) {
        if (count == failures.length) { if (failures[index]) failureCount--; }
        else count++;
        failures[index] = failed;
        if (failed) failureCount++;
        index = (index + 1) % failures.length;
    }
    int failureCount() { return failureCount; }
    int count() { return count; }
    void reset() { Arrays.fill(failures, false); index = count = failureCount = 0; }
}
