package tekion.lld.snakeladder;

import java.util.concurrent.ThreadLocalRandom;

final class RandomDice implements Dice {
    @Override
    public int roll() {
        return ThreadLocalRandom.current().nextInt(1, 7);
    }
}
