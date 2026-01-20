package domain.unit.player.classes;

import domain.board.GameBoard;
import domain.unit.enemy.Enemy;
import domain.unit.player.Player;
import domain.util.Position;
import domain.util.RollDice;
import domain.util.callbacks.MessageCallback;

import java.util.List;

public class Mage extends Player {
    // -------------------------------- Fields --------------------------------
    private final int manaCost;
    private final int hitCount;
    private final int range;
    private int manaPool;
    private int currentMana;
    private int spellPower;

    // -------------------------------- Ctr -----------------------------------
    public Mage(String name, int health, int attack, int defense, MessageCallback messageCallback,
                Position position, int manaPool, int manaCost, int spellPower, int hitCount, int range) {

        super(name, health, attack, defense, messageCallback, position);
        this.manaPool = manaPool;
        this.currentMana = manaPool/4;
        this.manaCost = manaCost;
        this.spellPower = spellPower;
        this.hitCount = hitCount;
        this.range = range;

    }

    // -------------------------------- Methods -------------------------------

    public int manaPool() { return manaPool; }

    public int currentMana() { return currentMana; }

    public int spellPower() { return spellPower; }

    public void onGameTick() {
        currentMana = Math.min(manaPool, currentMana + level);
    }

    @Override
    public void levelUp() {
        super.levelUp();
        manaPool = manaPool + (level * 25);
        currentMana = Math.min(manaPool, currentMana + (manaPool/4) );
        spellPower = spellPower + (level * 10);
        messageCallback.send(getStats());
    }

    public void castAbility(GameBoard board) {
        if (currentMana < manaCost) {
            messageCallback.send("You don't have enough mana: " + currentMana + "/" + manaPool);
            return;
        }

        currentMana -= manaCost;
        messageCallback.send(
                        "Casting special ability: Blizzard! Mana after spell cast: "
                        + currentMana + "/" + manaPool
        );

        List<Enemy> enemiesInRange = board.enemiesInRange(position, range);
        if (enemiesInRange.isEmpty()) {
            messageCallback.send("No enemies were in range for special ability");
            return;
        }

        int hits = 0;
        while (hits < hitCount && !enemiesInRange.isEmpty()) {

            int index = RollDice.Roll(enemiesInRange.size());
            Enemy enemy = enemiesInRange.get(index);
            if (!enemy.isAlive()) {
                throw new IllegalStateException("Fighting a dead enemy, shouldn't happen");
            }

            boolean enemyKilled = enemy.defenseDynamicDamage(spellPower);
            if (enemyKilled) {
                enemiesInRange.remove(enemy);
                enemyDeathCallback.OnEnemyDeath(enemy, false);
                addXP(enemy.expValue());
            }
            hits++;
        }
    }

    @Override
    public String getStats() {
        return super.getStats() + String.format(
                ", Mana: %d/%d, Mana cost: %d, Spell power: %d, Hit count: %d, Range: %d\n",
                currentMana, manaPool, manaCost, spellPower, hitCount,range
        );
    }
}
