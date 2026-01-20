package domain.unit.player.classes;

import domain.board.GameBoard;
import domain.unit.enemy.Enemy;
import domain.unit.player.Player;
import domain.util.Position;
import domain.util.callbacks.MessageCallback;

import java.util.List;

public class Rogue extends Player {
    // -------------------------------- Fields --------------------------------
    private final int cost;
    private int currentEnergy;

    // -------------------------------- Ctr -----------------------------------
    public Rogue(String name, int health, int attack, int defense,
                 MessageCallback messageCallback, Position position, int cost) {

        super(name, health, attack, defense, messageCallback, position);
        this.cost = cost;
        this.currentEnergy = 100;

    }

    // -------------------------------- Methods -------------------------------
    public int currentEnergy() { return currentEnergy; }

    public void onGameTick() {
        currentEnergy = Math.min(100, currentEnergy + 10);
    }

    @Override
    public void levelUp() {
        super.levelUp();
        currentEnergy = 100;
        attack += (3 * level);
        messageCallback.send(getStats());
    }

    public void castAbility(GameBoard board) {
        if (currentEnergy < cost) {
            messageCallback.send("You need more energy, current energy: " + currentEnergy);
            return;
        }

        currentEnergy -= cost;
        messageCallback.send(
                "Casting special ability: Fan of Knives! " +
                "\nEnergy changed: " + currentEnergy + "/100"
        );

        List<Enemy> enemiesInRange = board.enemiesInRange(position, 2);
        if (enemiesInRange.isEmpty()) {
            messageCallback.send("No enemies were in range for special ability");
            return;
        }

        for (Enemy enemy : enemiesInRange) {
            if (!enemy.isAlive()) {
                throw new IllegalStateException("Cannot attack a dead enemy");
            }
            boolean enemyKilled = enemy.defenseDynamicDamage(attack);
            if (enemyKilled) {
                enemyDeathCallback.OnEnemyDeath(enemy, false);
                addXP(enemy.expValue());
            }
        }
    }

    @Override
    public String getStats() {
        return super.getStats() + String.format(
                ", Cost: %d, Current energy: %d\n",
                cost, currentEnergy
        );
    }
}
