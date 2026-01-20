package domain.unit;

import domain.tile.Empty;
import domain.tile.Tile;
import domain.tile.Wall;
import domain.unit.enemy.Enemy;
import domain.unit.player.Player;
import domain.util.Position;
import domain.util.callbacks.MessageCallback;

public abstract class Unit extends Tile implements UnitVisitor {

    // -------------------------------- Fields --------------------------------
    protected String name;
    protected int health;
    protected int currentHealth;
    protected int attack;
    protected int defense;
    public MessageCallback messageCallback;

    // -------------------------------- Ctr -----------------------------------
    public Unit(String name, char tileChar, int health, int attack, int defense,
                MessageCallback messageCallback, Position position) {

        super(position, tileChar);
        this.name = name;
        this.health = health;
        this.currentHealth = health;
        this.attack = attack;
        this.defense = defense;
        this.messageCallback = messageCallback;

    }

    // -------------------------------- Methods -------------------------------
    public boolean isAlive() { return currentHealth > 0; }

    public void interact(Tile tile) { tile.acceptVisitor(this); }

    public int health() { return health; }

    public int currentHealth() { return currentHealth; }

    public int attack() { return attack; }

    public int defense() { return defense; }

    public String name() { return name; }

    public MessageCallback messageCallback() { return messageCallback; }

    public String getStats() {
        return String.format(
                "Health: %d/%d, attack %d, defense %d",
                currentHealth, health, attack, defense
        );
    }

    // ---------------------------- Visitor methods ----------------------------
    public void visit(Wall wall) {} // can't move into a wall
    public void visit(Empty empty) { setPosition(empty.Position()); }
    public abstract void visit(Enemy enemy);
    public abstract void visit(Player player);

}
