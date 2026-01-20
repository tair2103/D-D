package engine;

import domain.board.GameBoard;
import domain.unit.enemy.Enemy;
import domain.unit.player.Player;
import domain.util.callbacks.EnemyDeathCallback;
import domain.util.callbacks.InputCallback;
import domain.util.callbacks.MessageCallback;

import java.util.Arrays;
import java.util.Set;
import java.util.HashSet;

public class LevelRunner {
    // -------------------------------- Fields --------------------------------
    private final GameBoard board;
    private final InputCallback inputCallback;
    private final MessageCallback messageCallback;
    private final String[] actionsArray = {"w", "s", "a", "d", "q", "e"};
    private final Set<String> actions = new HashSet<>(Arrays.asList(actionsArray));
    private final Player player;

    // -------------------------------- Ctr -----------------------------------
    public LevelRunner(LevelLoader levelLoader, int level, MessageCallback messageCallback,
                       InputCallback inputCallback, Player player) {

        this.board = new GameBoard(levelLoader.loadLevel(level-1, player), player);
        this.messageCallback = messageCallback;
        this.inputCallback = inputCallback;
        this.player = player;

        EnemyDeathCallback enemyDeathCallback = board::removeEnemy;
        player.setEnemyDeathCallback(enemyDeathCallback);

    }

    // ------------------------------- Methods --------------------------------
    public boolean startLevel(int level) {
        messageCallback.send("\nStarting Level " + level + ":\n");
        while (!board.levelCleared() && player.isAlive()) {
            messageCallback.send(board.toString());

            String input;
            do {
                input = inputCallback.receive().trim().toLowerCase();
            } while (!actions.contains(input));

            switch (input) {
                case "e" -> player.castAbility(board);
                case "q" -> { /* player skipped */ }
                case "w", "a", "s", "d" -> board.move(player, input);
            }

            player.onGameTick();
            enemiesTurn();
        }

        if (!player.IsAlive())
            player.setTileChar('X');

        messageCallback.send(board.toString());
        return player.IsAlive() && board.levelCleared();
    }

    private void enemiesTurn() {
        for (Enemy enemy : board.enemiesAlive()){
            enemy.onGameTick(board);
        }
    }
}
