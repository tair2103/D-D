package domain.unit.enemy;

import domain.board.GameBoard;
import domain.unit.Unit;
import domain.unit.UnitVisitor;
import domain.unit.player.Player;
import domain.util.Position;
import domain.util.RollDice;
import domain.util.callbacks.MessageCallback;

public abstract class Enemy extends Unit {
    // -------------------------------- Fields --------------------------------
    protected int expValue;

    // -------------------------------- Ctr -----------------------------------
    public Enemy(String name, char tileChar, int health, int attack, int defense,
                 MessageCallback messageCallback, Position position, int expValue) {

        super(name, tileChar, health, attack, defense, messageCallback, position);
        this.expValue = expValue;

    }

    // -------------------------------- Methods -------------------------------
    public abstract void onGameTick(GameBoard board);

    public void acceptVisitor(UnitVisitor visitor) {
        visitor.visit(this);
    }

    public void visit(Enemy enemy) {} //Enemies can't move into another enemy

    public void visit(Player player) {
        this.fight(player);
    }

    public int expValue() { return expValue; }

    public void fight(Player player) {
        int attackRoll = RollDice.Roll(this.attack);
        player.defense(attackRoll);
    }

    public boolean defenseFinalDamage(int damage) {
        this.currentHealth = Math.max(0, this.currentHealth - damage);

        if (this.currentHealth > 0) {
            messageCallback.send(String.format(
                    "You hit %s for %d damage. Remaining enemy health %d/%d",
                    name, damage, currentHealth, health)
            );
            return false;

        } else {
            messageCallback.send(String.format("You have defeated %s!.", name));
            return true;
        }
    }

    public boolean defenseDynamicDamage(int attackRoll) {
        int defenseRoll = RollDice.Roll(this.defense);
        int damage = attackRoll - defenseRoll;
        if (damage > 0)
            return defenseFinalDamage(damage);

        messageCallback.send("Attack had no effect on " + name + ".");
        return false;
    }
}

