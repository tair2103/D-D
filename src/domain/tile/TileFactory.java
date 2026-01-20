package domain.tile;

import domain.unit.enemy.EnemyFactory;
import domain.unit.player.PlayerFactory;
import domain.util.Position;
import domain.util.callbacks.MessageCallback;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Set;
import java.util.function.Function;

public class TileFactory {
    // -------------------------------- Fields --------------------------------
    private final EnemyFactory enemyFactory;
    private final PlayerFactory playerFactory;
    private final MessageCallback messageCallback;
    private final HashMap<String, Function<Position, Tile>> tileRegistry;
    private final int numOfPlayers;

    // -------------------------------- Ctr -----------------------------------
    public TileFactory(Path enemyPath, Path playerPath, MessageCallback messageCallback) {
        this.enemyFactory = new EnemyFactory(enemyPath);
        this.playerFactory = new PlayerFactory(playerPath);
        this.tileRegistry = new HashMap<>();
        this.messageCallback = messageCallback;
        this.numOfPlayers = loadTiles();

    }

    private int loadTiles() {
        String[][] players = playerFactory.getAllPlayersInfo();
        if (players.length == 0)
            throw new IllegalStateException("No players registered in PlayerFactory");

        Set<Character> enemyCharSet = enemyFactory.getAllEnemyChars();
        if (enemyCharSet.isEmpty())
            throw new IllegalStateException("No enemies registered in EnemyFactory");

        registerTerrainTiles();
        registerPlayerTiles(players);
        registerEnemyTiles(enemyCharSet);
        return players.length;
    }

    private void registerTerrainTiles() {
        tileRegistry.put("#", Wall::new);
        tileRegistry.put(".", Empty::new);
    }

    private void registerPlayerTiles(String[][] players) {
        for (String[] player : players) {
            String playerClass = player[1];
            String key = player[0];
            int id = Integer.parseInt(key);

            tileRegistry.put(
                    key,
                    position -> playerFactory.createPlayer(playerClass, id, messageCallback, position)
            );
        }
    }

    private void registerEnemyTiles(Set<Character> enemyCharSet) {
        for (char enemyChar : enemyCharSet) {
            String key = String.valueOf(enemyChar);
            tileRegistry.put(
                    key,
                    position -> enemyFactory.createEnemy(enemyChar, messageCallback, position)
            );
        }
    }

    // ----------------------------- Public Methods ---------------------------
    public Tile generateTile(String key, Position position) {
        Function<Position, Tile> function = tileRegistry.get(key);
        if (function == null)
            throw new IllegalArgumentException("Unknown tile key " + key);
        return function.apply(position);
    }

    public String getPlayerSelectionList() { return playerFactory.toString(); }

    public int getNumOfPlayers() { return numOfPlayers; }
}
