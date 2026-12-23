package tekion.lld.snakeladder;

final class Player {
    private final String name;
    private int position;

    Player(String name, int position) {
        this.name = name;
        this.position = position;
    }

    void moveTo(int cell) {
        position = cell;
    }

    String name() {
        return name;
    }

    int position() {
        return position;
    }
}
