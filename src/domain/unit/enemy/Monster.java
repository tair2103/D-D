package domain.unit.enemy;

import domain.board.GameBoard;
import domain.util.Position;
import domain.util.RollDice;
import domain.util.callbacks.MessageCallback;

public class Monster extends Enemy {
    // -------------------------------- Fields --------------------------------
    protected int visionRange;

    // -------------------------------- Ctr -----------------------------------
    public Monster(String name, char tileChar, int health, int attack, int defense,
                   MessageCallback messageCallback, Position position, int expValue, int visionRange) {

        super(name, tileChar, health, attack, defense, messageCallback, position, expValue);
        this.visionRange = visionRange;

    }

    // -------------------------------- Methods -------------------------------
    public void onGameTick(GameBoard board) {
        Position player = board.PlayerPosition();
        if (position.distanceTo(player) < visionRange) {
            int dx = position.x() - player.x();
            int dy = position.y() - player.y();
            if (Math.abs(dx) > Math.abs(dy)) {
                if(dx > 0)
                    board.move(this, "a");
                else
                    board.move(this, "d");
            } else {
                if (dy > 0)
                    board.move(this, "w");
                else
                    board.move(this, "s");
            }

        } else {
            String[] actionsArray = {"w", "s", "a", "d", "q"};
            int index = RollDice.Roll(4);
            board.move(this, actionsArray[index]);
        }
    }
}
