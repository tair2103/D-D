package domain.unit;

import domain.tile.Empty;
import domain.tile.Wall;
import domain.unit.enemy.Enemy;
import domain.unit.player.Player;

public interface UnitVisitor {
    void visit(Wall wall);
    void visit(Empty empty);
    void visit(Enemy enemy);
    void visit(Player player);
}
