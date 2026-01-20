package domain.unit.enemy;

import domain.board.GameBoard;
import domain.util.Position;
import domain.util.callbacks.MessageCallback;

public class Trap extends Enemy {

    // -------------------------------- Fields --------------------------------
    private final int visibilityTime;
    private final int invisibilityTime;
    private int ticksCount;
    private boolean visible;

    // -------------------------------- Ctr -----------------------------------
    public Trap(String name, char tileChar, int health, int attack, int defense, MessageCallback messageCallback,
                Position position, int expValue, int visibilityTime, int invisibilityTime) {

        super(name, tileChar, health, attack, defense, messageCallback, position, expValue);
        this.visibilityTime = visibilityTime;
        this.invisibilityTime = invisibilityTime;
        this.ticksCount = 0;
        this.visible = true;

    }

    // -------------------------------- Methods -------------------------------
    public boolean isVisible() { return visible; }

    public void onGameTick(GameBoard board) {
        int cycleDuration = visibilityTime + invisibilityTime;

        ticksCount++;
        if (ticksCount >= cycleDuration)
            ticksCount = 0;

        boolean wasVisible = visible;
        visible = ticksCount < visibilityTime;

        if (wasVisible && !visible)
            messageCallback.send("A trap became invisible.");
        if (!wasVisible && visible)
            messageCallback.send("Trap " + this.tileChar + " became visible again.");

        boolean isAdjacent = position.distanceTo(board.PlayerPosition()) < 2;
        if (isAdjacent)
            fight(board.player());
    }

    @Override
    public boolean defenseFinalDamage(int damage) {
        // invisible traps will not take damage.
        return visible && super.defenseFinalDamage(damage);
    }

    @Override
    public String toString() {
        return visible? super.toString() : ".";
    }
}
