package tekion.lld.snakeladder;

import java.util.List;

public final class Main {
    public static void main(String[] args) {
        exampleFromProblem();
        ladderToFinalCellWins();
        diceValuesCycle();
        playerJoinsMidGame();
        noPlayers();
        invalidSetupIsRejected();
        randomDiceGameFinishes();
        System.out.println("\nAll checks passed");
    }

    private static void exampleFromProblem() {
        System.out.println("Example");
        SnakeAndLadderGame game = new SnakeAndLadderGame(10);
        game.addLadder(3, 8);
        game.addSnake(8, 5);
        game.addPlayer("Ana", 0);
        game.addPlayer("Ben", 0);
        game.setDiceValues(List.of(3, 2, 6, 5, 5));
        check("Ana rolled 3; Ana moved to 3; Climbs ladder, goes to 8; Bitten by snake, goes to 5", game.playTurn());
        check("Ben rolled 2; Ben moved to 2", game.playTurn());
        check("Ana rolled 6; Ana stays at 5", game.playTurn());
        check("Ben rolled 5; Ben moved to 7", game.playTurn());
        check("", game.getWinner());
        check("Ana rolled 5; Ana moved to 10; Ana wins!", game.playTurn());
        check("Game already won by Ana", game.playTurn());
        check(7, game.getPlayerPosition("Ben"));
        check(-1, game.getPlayerPosition("Zoe"));
        check("Ana", game.getWinner());
    }

    private static void ladderToFinalCellWins() {
        System.out.println("\nLadder to the final cell");
        SnakeAndLadderGame game = new SnakeAndLadderGame(10);
        game.addLadder(4, 10);
        game.addPlayer("Ana", 0);
        game.setDiceValues(List.of(4));
        check("Ana rolled 4; Ana moved to 4; Climbs ladder, goes to 10; Ana wins!", game.playTurn());
    }

    private static void diceValuesCycle() {
        System.out.println("\nDice values cycle");
        SnakeAndLadderGame game = new SnakeAndLadderGame(20);
        game.addPlayer("Ana", 0);
        game.setDiceValues(List.of(1, 2));
        check("Ana rolled 1; Ana moved to 1", game.playTurn());
        check("Ana rolled 2; Ana moved to 3", game.playTurn());
        check("Ana rolled 1; Ana moved to 4", game.playTurn());
    }

    private static void playerJoinsMidGame() {
        System.out.println("\nNew player joins at the end of the turn order");
        SnakeAndLadderGame game = new SnakeAndLadderGame(20);
        game.addPlayer("Ana", 0);
        game.addPlayer("Ben", 0);
        game.setDiceValues(List.of(1));
        check("Ana rolled 1; Ana moved to 1", game.playTurn());
        game.addPlayer("Cara", 5);
        check("Ben rolled 1; Ben moved to 1", game.playTurn());
        check("Cara rolled 1; Cara moved to 6", game.playTurn());
        check("Ana rolled 1; Ana moved to 2", game.playTurn());
    }

    private static void noPlayers() {
        System.out.println("\nNo players");
        check("No players", new SnakeAndLadderGame(10).playTurn());
    }

    private static void invalidSetupIsRejected() {
        System.out.println("\nInvalid setup");
        SnakeAndLadderGame game = new SnakeAndLadderGame(20);
        game.addLadder(3, 8);
        game.addSnake(8, 5);
        game.addPlayer("Ana", 0);
        checkRejected(() -> game.addSnake(4, 9));
        checkRejected(() -> game.addLadder(9, 4));
        checkRejected(() -> game.addLadder(15, 21));
        checkRejected(() -> game.addSnake(8, 2));
        checkRejected(() -> game.addSnake(20, 2));
        checkRejected(() -> game.addSnake(5, 3)); // 3 -> 8 -> 5 -> 3
        checkRejected(() -> game.addPlayer("Ana", 0));
        checkRejected(() -> game.addPlayer("Ben", 20));
        checkRejected(() -> game.setDiceValues(List.of()));
        checkRejected(() -> game.setDiceValues(List.of(7)));
    }

    private static void randomDiceGameFinishes() {
        System.out.println("\nRandom dice on a 100-cell board");
        SnakeAndLadderGame game = new SnakeAndLadderGame(100);
        game.addLadder(4, 56);
        game.addLadder(28, 84);
        game.addSnake(99, 21);
        game.addSnake(62, 19);
        game.addPlayer("Ana", 0);
        game.addPlayer("Ben", 0);
        int turns = 0;
        while (game.getWinner().isEmpty()) {
            game.playTurn();
            if (++turns > 1_000_000) {
                throw new AssertionError("Game did not finish");
            }
        }
        System.out.println(game.getWinner() + " won after " + turns + " turns");
    }

    private static void check(Object expected, Object actual) {
        System.out.println("  " + actual);
        if (!expected.equals(actual)) {
            throw new AssertionError("expected " + expected + " but got " + actual);
        }
    }

    private static void checkRejected(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException e) {
            System.out.println("  rejected: " + e.getMessage());
            return;
        }
        throw new AssertionError("expected the call to be rejected");
    }
}
