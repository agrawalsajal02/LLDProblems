package tekion.lld.snakeladder;

import java.util.ArrayList;
import java.util.List;

public final class SnakeAndLadderGame {
    private final Board board;
    private final List<Player> players = new ArrayList<>(); // in turn order
    private Dice dice = new RandomDice();
    private int currentPlayerIndex = 0;
    private Player winner;

    public SnakeAndLadderGame(int boardSize) {
        this.board = new Board(boardSize);
    }

    public void addSnake(int head, int tail) {
        board.addJump(Jump.snake(head, tail));
    }

    public void addLadder(int start, int end) {
        board.addJump(Jump.ladder(start, end));
    }

    /** Position 0 means "not on the board yet". */
    public void addPlayer(String name, int position) {
        if (position < 0 || board.isFinalCell(position) || board.isPastEnd(position)) {
            throw new IllegalArgumentException("Invalid start position for " + name + ": " + position);
        }
        if (findPlayer(name) != null) {
            throw new IllegalArgumentException("Player already exists: " + name);
        }
        players.add(new Player(name, position));
    }

    public void setDiceValues(List<Integer> values) {
        dice = new SequenceDice(values);
    }

    public String playTurn() {
        if (winner != null) {
            return "Game already won by " + winner.name();
        }
        if (players.isEmpty()) {
            return "No players";
        }
        Player player = players.get(currentPlayerIndex);
        currentPlayerIndex = (currentPlayerIndex + 1) % players.size();
        return String.join("; ", move(player, dice.roll()));
    }

    public int getPlayerPosition(String name) {
        Player player = findPlayer(name);
        return player == null ? -1 : player.position();
    }

    public String getWinner() {
        return winner == null ? "" : winner.name();
    }

    private List<String> move(Player player, int roll) {
        List<String> events = new ArrayList<>();
        events.add(player.name() + " rolled " + roll);

        int target = player.position() + roll;
        if (board.isPastEnd(target)) {
            events.add(player.name() + " stays at " + player.position());
            return events;
        }

        player.moveTo(target);
        events.add(player.name() + " moved to " + target);
        for (Jump jump : board.jumpsFrom(target)) {
            player.moveTo(jump.end());
            events.add(jump.type().description() + ", goes to " + jump.end());
        }

        // Checked after all jumps, so a ladder to the final cell also wins.
        if (board.isFinalCell(player.position())) {
            winner = player;
            events.add(player.name() + " wins!");
        }
        return events;
    }

    private Player findPlayer(String name) {
        for (Player player : players) {
            if (player.name().equals(name)) {
                return player;
            }
        }
        return null;
    }
}
