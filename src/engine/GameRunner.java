package engine;

import domain.tile.TileFactory;
import domain.unit.player.Player;
import domain.util.callbacks.InputCallback;
import domain.util.callbacks.MessageCallback;

import java.nio.file.Path;
import java.nio.file.Paths;

public class GameRunner {
    // -------------------------------- Fields --------------------------------
    private final LevelLoader levelLoader;
    private final MessageCallback messageCallback;
    private final InputCallback inputCallback;

    // -------------------------------- Ctr -----------------------------------
    public GameRunner(String[] args, MessageCallback messageCallback, InputCallback inputCallback) {
        if (args.length == 0)
            throw new IllegalArgumentException("Expected path to levels directory but received empty an path");

        Path enemyPath = Paths.get("entities_dir", "enemies.txt");
        Path playerPath = Paths.get("entities_dir", "players.txt");
        TileFactory tileFactory = new TileFactory(enemyPath, playerPath, messageCallback);

        this.levelLoader = new LevelLoader(tileFactory, args);
        this.messageCallback = messageCallback;
        this.inputCallback = inputCallback;

    }

    // ------------------------------- Methods --------------------------------
    public void launch() {
        do {
            int levels = levelLoader.getNumOfLevels();
            Player player = selectPlayer();
            messageCallback.send(
                    "=========================== Starting a new game ==========================="
            );
            messageCallback.send(
                    """
                            * User input guide *\s
                            Movement: UP = d, DOWN = s, LEFT = a, RIGHT = d\s
                            Special ability: e\s
                            Skip turn: q\s
                            """
            );

            // Actual game loop
            for (int level = 1; level <= levels; level++) {
                LevelRunner levelRunner = new LevelRunner(levelLoader, level, messageCallback, inputCallback, player);
                messageCallback.send(player.getStats());

                if (!levelRunner.startLevel(level)) {
                    messageCallback.send("\nYou have lost :(");
                    break;
                }
            }

            if (player.IsAlive())
                messageCallback.send("\n*** You have won the game! ***");

        } while (toRestart());
    }

    private boolean toRestart() {
        while (true) {
            messageCallback.send(
                    "If you wish to restart the game, press r."
                            + "\n" + "If you wish to quit, press q"
            );
            String nextAction = this.inputCallback.receive().trim().toLowerCase();
            if (nextAction.equals("r"))
                return true; // restart
            else if (nextAction.equals("q"))
                return false; // quit
        }
    }

    private Player selectPlayer() {
        while (true) {
            this.messageCallback.send(levelLoader.getPlayerSelectionList());
            this.messageCallback.send(
                        "Please select a character from the list above, " +
                        "enter a single number between 1 and " + levelLoader.getNumOfPlayers()
            );

            String input = this.inputCallback.receive();
            int playerID;
            try {
                playerID = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                this.messageCallback.send("Invalid input. Please enter a number.");
                continue;
            }

            if (playerID >= 1 && playerID <= levelLoader.getNumOfPlayers()) {
                this.messageCallback.send("You chose character " + playerID + ", if you wish to continue, press c");
                this.messageCallback.send("If you wish to re-select another character, please press r");

                while (true) { // confirm character selection
                    String confirmation = this.inputCallback.receive().trim().toLowerCase();
                    if (confirmation.equals("c"))
                        return levelLoader.loadPlayer(String.valueOf(playerID));
                    else if (confirmation.equals("r"))
                        break; // will re-show selection list
                    else
                        this.messageCallback.send("Invalid user input. Press 'c' to continue or 'r' to re-select");
                }

            } else { // invalid number input
                this.messageCallback.send(
                        "Please choose a character between 1 and " + levelLoader.getNumOfPlayers()
                );
            }
        }
    }

}
