package domain.tile;

import domain.unit.UnitVisitor;
import domain.util.Position;
import domain.board.GameBoard;

public class Wall extends Tile {
    /*
     * Blocks movement for all Units
     */
    public Wall(Position position) {
        super(position, '#');
    }

    public void acceptVisitor(UnitVisitor unitVisitor) {
        unitVisitor.visit(this);
    }

}
