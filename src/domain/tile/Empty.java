package domain.tile;

import domain.unit.UnitVisitor;
import domain.util.Position;
import domain.board.GameBoard;

public class Empty extends Tile {
    public Empty(Position position) {
        super(position, '.');
    }

    public void acceptVisitor(UnitVisitor unitVisitor) {
        unitVisitor.visit(this);
    }

}
