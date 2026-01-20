package domain.tile;

import domain.board.GameBoard;
import domain.unit.UnitVisitor;
import domain.util.Position;

public abstract class Tile {
    /*
     * Represents a single board cell. Accepts units of any type to step on it.
    */
    protected Position position;
    protected char tileChar;

    protected Tile(Position position, char tileChar) {
        this.position = position;
        this.tileChar = tileChar;
    }

    @Override
    public String toString() { return String.valueOf(tileChar); }

    public abstract void acceptVisitor(UnitVisitor unitVisitor);

    public Position Position() { return position; }

    public void setPosition(Position position) { this.position = position; }

    public char getTileChar() { return tileChar; }

    public void setTileChar(char tileChar) { this.tileChar = tileChar; }
}
