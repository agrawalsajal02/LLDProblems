package tekion.lld.snakeladder;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Invariant: jumps never form a loop, so following a chain always ends. */
final class Board {
    private final int size;
    private final Map<Integer, Jump> jumpsByStart = new HashMap<>();

    Board(int size) {
        if (size < 1) {
            throw new IllegalArgumentException("Board size must be at least 1: " + size);
        }
        this.size = size;
    }

    void addJump(Jump jump) {
        checkOnBoard(jump.start());
        checkOnBoard(jump.end());
        if (isFinalCell(jump.start())) {
            throw new IllegalArgumentException("A snake on the final cell would make the game unwinnable");
        }
        if (jumpsByStart.containsKey(jump.start())) {
            throw new IllegalArgumentException("Cell " + jump.start() + " already has a snake or ladder");
        }
        // The board had no loop before, so a new loop must pass through this jump.
        for (Jump next : jumpsFrom(jump.end())) {
            if (next.end() == jump.start()) {
                throw new IllegalArgumentException("Jump " + jump.start() + " -> " + jump.end() + " forms a loop");
            }
        }
        jumpsByStart.put(jump.start(), jump);
    }

    /** All jumps taken, in order, by a player who lands on this cell. */
    List<Jump> jumpsFrom(int cell) {
        List<Jump> chain = new ArrayList<>();
        Jump jump = jumpsByStart.get(cell);
        while (jump != null) {
            chain.add(jump);
            jump = jumpsByStart.get(jump.end());
        }
        return chain;
    }

    boolean isPastEnd(int cell) {
        return cell > size;
    }

    boolean isFinalCell(int cell) {
        return cell == size;
    }

    private void checkOnBoard(int cell) {
        if (cell < 1 || cell > size) {
            throw new IllegalArgumentException("Cell " + cell + " is not on the board 1.." + size);
        }
    }
}
