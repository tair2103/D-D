package domain.board;

import domain.tile.Empty;
import domain.tile.Tile;
import domain.unit.enemy.Enemy;
import domain.unit.player.Player;
import domain.unit.Unit;
import domain.util.Position;

import java.util.ArrayList;
import java.util.List;

public class GameBoard {
    // -------------------------------- Fields --------------------------------
    private final Player player;
    private final Tile[][] gameTiles;
    private final List<Enemy> enemiesAlive;

    // -------------------------------- Ctr -----------------------------------
    public GameBoard(Tile[][] gameTiles, Player player) {
        this.gameTiles = gameTiles;
        this.player = player;

        enemiesAlive = new ArrayList<>();
        for (Tile[] row: gameTiles) {
            for (Tile tile: row) {
                if (tile instanceof Enemy) {
                    enemiesAlive.add((Enemy) tile);
                }
            }
        }
    }

    // -------------------------------- Methods -------------------------------
    public void move(Unit unit, String direction) {
        Position from = unit.Position();
        Position to = from.move(direction);
        move(unit, to);
    }

    private void move(Unit unit, Position to) {
        Position from = unit.Position();

        if (to.y() < 0 || to.y() >= gameTiles.length || to.x() < 0 || to.x() >= gameTiles[0].length) {
            return; //out of bounds, stay put.
        }

        Tile tile = gameTiles[to.y()][to.x()];
        unit.interact(tile);

        //if unit moved we update the board tiles:
        if (from.x() != unit.Position().x() || from.y() != unit.Position().y()) {
            gameTiles[to.y()][to.x()] = unit;
            gameTiles[from.y()][from.x()] = new Empty(from);
        }
    }

    public void removeEnemy(Enemy enemy, boolean byMeleeCombat) {
        Position p = enemy.Position();
        replaceTile(p, new Empty(p));
        enemiesAlive.remove(enemy);

        if (byMeleeCombat) {
            move(player, p);
        }
    }

    public List<Enemy> enemiesAlive() { return enemiesAlive; }

    public boolean levelCleared() {
        return enemiesAlive.isEmpty();
    }

    private void replaceTile(Position pos, Tile tile){
        gameTiles[pos.y()][pos.x()] = tile;
    }

    public List<Enemy> enemiesInRange(Position position, int range) {
        List<Enemy> enemiesInRange = new ArrayList<>();
        for (Enemy enemy: enemiesAlive) {
            if (position.distanceTo(enemy.Position()) < range) {
                enemiesInRange.add(enemy);
            }
        }
        return enemiesInRange;
    }

    @Override
    public String toString() {
        StringBuilder stringBuilder = new StringBuilder();
        for (Tile[] gameTile : gameTiles) {
            for (Tile tile : gameTile) {
                stringBuilder.append(tile.toString());
            }
            stringBuilder.append('\n');
        }
        return stringBuilder.toString();
    }

    public Position PlayerPosition() { return player.Position(); }

    public Player player() { return this.player;}

    public Tile getTile(int x, int y) { return gameTiles[y][x]; }
}
