package tekion.lld.snakeladder;

/** A snake and a ladder behave the same: land on start, go to end. Only direction and text differ. */
record Jump(JumpType type, int start, int end) {
    static Jump snake(int head, int tail) {
        if (head <= tail) {
            throw new IllegalArgumentException("Snake head must be greater than tail: " + head + " -> " + tail);
        }
        return new Jump(JumpType.SNAKE, head, tail);
    }

    static Jump ladder(int start, int end) {
        if (start >= end) {
            throw new IllegalArgumentException("Ladder start must be less than end: " + start + " -> " + end);
        }
        return new Jump(JumpType.LADDER, start, end);
    }
}
