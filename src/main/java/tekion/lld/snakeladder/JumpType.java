package tekion.lld.snakeladder;

enum JumpType {
    SNAKE("Bitten by snake"),
    LADDER("Climbs ladder");

    private final String description;

    JumpType(String description) {
        this.description = description;
    }

    String description() {
        return description;
    }
}
