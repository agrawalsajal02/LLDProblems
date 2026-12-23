package tekion.lld.snakeladder;

import java.util.List;

/** Returns the given values in order and starts again after the last one. */
final class SequenceDice implements Dice {
    private final List<Integer> values;
    private int nextIndex = 0;

    SequenceDice(List<Integer> values) {
        if (values.isEmpty()) {
            throw new IllegalArgumentException("Dice values must not be empty");
        }
        for (int value : values) {
            if (value < 1 || value > 6) {
                throw new IllegalArgumentException("Dice value must be between 1 and 6: " + value);
            }
        }
        this.values = List.copyOf(values);
    }

    @Override
    public int roll() {
        int value = values.get(nextIndex);
        nextIndex = (nextIndex + 1) % values.size();
        return value;
    }
}
