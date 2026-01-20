package domain.unit.player.classes;

import domain.board.GameBoard;
import domain.unit.enemy.Enemy;
import domain.unit.player.Player;
import domain.util.Position;
import domain.util.callbacks.MessageCallback;

import java.util.List;

public class Hunter extends Player {

    // -------------------------------- Fields --------------------------------
    private final int range;
    private int arrowsCount;
    private int ticksCount;

    // -------------------------------- Ctr -----------------------------------
    public Hunter(String name, int health, int attack, int defense, MessageCallback messageCallback,
                Position position, int range) {

        super(name, health, attack, defense, messageCallback, position);
        this.range = range;
        arrowsCount = 10;
        ticksCount = 0;

    }

    // -------------------------------- Methods -------------------------------
    public int arrowsCount() { return arrowsCount; }

    public int ticksCount() { return ticksCount; }

    public void onGameTick(){
        if (ticksCount == 10) {
            arrowsCount += level;
            ticksCount = 0;
        } else
            ticksCount++;
    }

    @Override
    public void levelUp() {
        super.levelUp();
        arrowsCount = arrowsCount + (10 * level);
        attack = attack + (2 * level);
        defense = defense + level;
        messageCallback.send(getStats());
    }

    public void castAbility(GameBoard board) {
        if (arrowsCount == 0) {
            messageCallback.send("You don't have arrows");

        } else {
            arrowsCount --;
            messageCallback.send("Casting special ability: Shoot! Arrows after shoot: " + arrowsCount);
            List<Enemy> enemiesInRange = board.enemiesInRange(position, range);

            if (enemiesInRange.isEmpty()) {
                messageCallback.send("No enemies were in range for special ability");
                return;
            }

            Enemy closestEnemy = enemiesInRange.getFirst();
            double closestDistance = position.distanceTo(closestEnemy.Position());

            for (Enemy enemy : enemiesInRange) {
                double temp = position.distanceTo(enemy.Position());
                if (temp < closestDistance) {
                    closestDistance = temp;
                    closestEnemy = enemy;
                }
            }

            boolean enemyKilled = closestEnemy.defenseDynamicDamage(attack);
            if (enemyKilled) {
                enemyDeathCallback.OnEnemyDeath(closestEnemy, false);
                addXP(closestEnemy.expValue());
            }
        }
    }

    @Override
    public String getStats() {
        return super.getStats() + String.format(
                ", Arrows: %d, Ticks Count: %d, Range: %d\n",
                arrowsCount, ticksCount,range
        );
    }
}
