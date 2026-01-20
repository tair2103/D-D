package domain.unit.player;

import domain.board.GameBoard;
import domain.unit.HeroicUnit;
import domain.unit.Unit;
import domain.unit.UnitVisitor;
import domain.unit.enemy.Enemy;
import domain.util.Position;
import domain.util.RollDice;
import domain.util.callbacks.EnemyDeathCallback;
import domain.util.callbacks.MessageCallback;


public abstract class Player extends Unit implements HeroicUnit {
    // -------------------------------- Fields --------------------------------
    protected int level;
    protected int experience;
    protected EnemyDeathCallback enemyDeathCallback;

    // -------------------------------- Ctr -----------------------------------
    public Player(String name, int health, int attack, int defense,
                  MessageCallback messageCallback, Position position) {

        super(name, '@', health, attack, defense, messageCallback, position);
        this.level = 1;
        this.experience = 0;

    }

    // -------------------------------- Methods -------------------------------
    public abstract void castAbility(GameBoard board);

    public abstract void onGameTick();

    public void setEnemyDeathCallback (EnemyDeathCallback add) { this.enemyDeathCallback = add;}

    public void acceptVisitor(UnitVisitor visitor) {
        visitor.visit(this);
    }

    public boolean IsAlive() { return currentHealth > 0; }

    public String getName() { return name; }

    public int level() { return level; }

    public int experience() { return experience; }

    public void visit(Enemy enemy) {
        this.fight(enemy);
    }

    public void visit(Player player) {
        throw new IllegalStateException(
                "Unexpected: a player tried to visit another player."
                        + " Only one player should exist."
        );
    }

    public void levelUp() {
        messageCallback.send("LEVEL UP! " + level + " --> " + (level+1));
        experience = experience - (50 * level);
        level++;
        health = health + (10 * level);
        currentHealth = health;
        attack = attack + (4 * level);
        defense = defense + level;
    }

    public void addXP(int xp) {
        messageCallback.send("Gained +" + xp + " experience.");
        experience += xp;
        if (experience >= (level * 50))
            this.levelUp();
    }

    public void fight(Enemy enemy) {
        int attackRoll = RollDice.Roll(this.attack);
        boolean isEnemyKilled = enemy.defenseDynamicDamage(attackRoll);

        if (isEnemyKilled) {
            enemyDeathCallback.OnEnemyDeath(enemy, true);
            addXP(enemy.expValue());
        }
    }

    public void defense(int attackRoll) {
        int defenseRoll = RollDice.Roll(this.defense);
        int damage = attackRoll - defenseRoll;

        if (damage > 0) {
            this.currentHealth = Math.max(0, this.currentHealth - damage);
            messageCallback.send("You've been hit for " + damage + " damage. "
                    + "Health: " + currentHealth + "/" + health);
        } else {
            messageCallback.send("You dodged enemy's attack");
        }
    }

    public String getStats() {
        return String.format(
                "\n%s stats:\nLevel: %d, Exp: %d/%d \n",
                name, level, experience,(level * 50))
                + super.getStats();
    }
}
