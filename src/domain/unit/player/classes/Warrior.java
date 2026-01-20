package domain.unit.player.classes;

import domain.board.GameBoard;
import domain.unit.enemy.Enemy;
import domain.unit.player.Player;
import domain.util.Position;
import domain.util.RollDice;
import domain.util.callbacks.MessageCallback;

import java.util.List;

public class Warrior extends Player {
    // -------------------------------- Fields --------------------------------
    private final int abilityCooldown;
    private int remainingCooldown;

    // -------------------------------- Ctr -----------------------------------
    public Warrior(String name, int health, int attack, int defense,
                   MessageCallback messageCallback, Position position, int cooldown) {

        super(name, health, attack, defense, messageCallback, position);
        this.abilityCooldown = cooldown;
        this.remainingCooldown = 0;

    }

    // -------------------------------- Methods -------------------------------
    public int abilityCooldown() { return abilityCooldown; }

    public int remainingCooldown() { return remainingCooldown; }

    public void onGameTick() {
        if (remainingCooldown > 0)
            remainingCooldown--;
    }

    @Override
    public void levelUp() {
        super.levelUp();
        remainingCooldown = 0;
        health =  health + (5 * level);
        attack = attack + (2 * level);
        defense = defense + level;
        messageCallback.send(getStats());
    }

    public void castAbility(GameBoard board) {
        if (remainingCooldown > 0) {
            messageCallback.send("You need to cool down first, cooldown: "
                                + remainingCooldown + "/" + abilityCooldown);
            return;
        }

        remainingCooldown = abilityCooldown;
        currentHealth = Math.min(currentHealth + (10 * defense), health);
        messageCallback.send(
                "Casting special ability: Avenger's Shield!  " +
                "Healed for " + (10 * defense) +
                " HP. Current HP: " + currentHealth + "/" + health +
                ". Cooldown reset to " + remainingCooldown + "."
        );

        List<Enemy> enemiesInRange = board.enemiesInRange(position, 3);
        if (enemiesInRange.isEmpty()) {
            messageCallback.send("No enemies were in range for special ability");
            return;
        }

        Enemy enemy = enemiesInRange.get(RollDice.Roll(enemiesInRange.size()));
        if (!enemy.isAlive()) {
            throw new IllegalStateException("Cannot fight a dead enemy!");
        }

        int damage = (int) Math.ceil(0.1 * health);
        boolean enemyKilled = enemy.defenseFinalDamage(damage);
        if (enemyKilled) {
            enemyDeathCallback.OnEnemyDeath(enemy, false);
            addXP(enemy.expValue());
        }
    }

    @Override
    public String getStats() {
        return super.getStats() + String.format(
                ", Ability cooldown: %d, Remaining cooldown: %d\n",
                abilityCooldown, remainingCooldown
        );

    }
}
