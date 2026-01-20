package domain.util;

public record Position(int x, int y) {

    public double distanceTo(Position other) {
        return Math.hypot(this.x - other.x, this.y - other.y);
    }

    public Position move(String direction) {
        return switch (direction) {
            case "w" -> new Position(x, y - 1);
            case "s" -> new Position(x, y + 1);
            case "a" -> new Position(x - 1, y);
            case "d" -> new Position(x + 1, y);
            case "q", "e" -> this;
            default -> throw new IllegalArgumentException("Invalid direction");
        };
    }
}
