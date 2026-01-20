package domain.unit.enemy;

import domain.board.GameBoard;
import domain.unit.HeroicUnit;
import domain.util.Position;
import domain.util.RollDice;
import domain.util.callbacks.MessageCallback;

public class Boss extends Monster implements HeroicUnit {
    // -------------------------------- Fields --------------------------------
    private final int abilityFrequency;
    private int combatTicks;

    // -------------------------------- Ctr -----------------------------------
    public Boss(String name, char tileChar, int health, int attack, int defense, MessageCallback messageCallback,
                         Position position, int expValue, int visionRange, int abilityFrequency) {

        super(name, tileChar, health, attack, defense, messageCallback, position, expValue, visionRange);
        this.abilityFrequency = abilityFrequency;
        this.combatTicks = 0;

    }

    // -------------------------------- Methods -------------------------------
    public void onGameTick(GameBoard board){
        Position player = board.PlayerPosition();
        if (position.distanceTo(player) < visionRange) {

            if (combatTicks == abilityFrequency) {
                combatTicks = 0;
                castAbility(board);

            } else {
                combatTicks++;
                int dx = position.x() - player.x();
                int dy = position.y() - player.y();

                if (Math.abs(dx) > Math.abs(dy)) {
                    if (dx > 0)
                        board.move(this, "a");
                    else
                        board.move(this, "d");
                } else {
                    if (dy > 0)
                        board.move(this, "w");
                    else
                        board.move(this, "s");
                }
            }

        }
        else {
            combatTicks = 0;
            String[] actionsArray = {"w", "s", "a", "d", "q"};
            int index = RollDice.Roll(4);
            board.move(this, actionsArray[index]);
        }
    }

    public void castAbility(GameBoard board){
        messageCallback.send(name + " is casting his special ability: Shoebodybop!");
        board.player().defense(attack);
    }
}
