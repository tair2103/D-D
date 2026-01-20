package engine;

import domain.tile.Tile;
import domain.tile.TileFactory;
import domain.unit.player.Player;
import domain.util.Position;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.stream.Stream;
import java.util.Comparator;
import java.util.stream.Collectors;

public class LevelLoader {
    // -------------------------------- Fields --------------------------------
    private final TileFactory tileFactory;
    private final List<Path> levelPaths;

    // -------------------------------- Ctr -----------------------------------
    public LevelLoader(TileFactory tileFactory, String[] args) {
        this.tileFactory = tileFactory;
        this.levelPaths = discoverLevelFiles(Paths.get(args[0]));

    }

    private List<Path> discoverLevelFiles(Path levelsDir) {
        try (Stream<Path> files = Files.list(levelsDir)) {
            return files
                    .filter(p -> p.getFileName().toString().matches("level\\d+\\.txt"))
                    .sorted(Comparator.comparingInt(p -> {
                        String name = p.getFileName().toString();
                        return Integer.parseInt(name.replaceAll("\\D+", ""));
                    }))
                    .collect(Collectors.toList());
        }
        catch (IOException e) {
            System.err.println("Failed to discover level files: " + e.getMessage());
            return List.of();
        }
    }

    // -------------------------------- Methods -------------------------------
    public String getPlayerSelectionList() { return tileFactory.getPlayerSelectionList(); }

    public int getNumOfPlayers() { return tileFactory.getNumOfPlayers(); }

    public int getNumOfLevels() { return levelPaths.size(); }

    public Tile[][] loadLevel(int levelIndex, Player player) {
        List<String> lines = loadFile(levelIndex);
        int rows = lines.size();
        int cols = lines.getFirst().length();

        Tile[][] tiles = new Tile[rows][cols];
        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {

                char tileChar = lines.get(y).charAt(x);
                Position position = new Position(x,y);
                Tile tile;
                if (tileChar == '@') {
                    player.setPosition(position);
                    tile = player;
                } else {
                    tile = tileFactory.generateTile(tileChar + "", position);
                }
                tiles[y][x] = tile;

            }
        }
        return tiles;
    }

    private List<String> loadFile(int levelIndex) {
        try {
            Path path = levelPaths.get(levelIndex);
            List<String> lines = Files.readAllLines(path);
            int cols = lines.getFirst().length();
            if (lines.stream().anyMatch(l -> l.length() != cols))
                throw new IllegalArgumentException(
                        "File for level " + levelIndex + " has inconsistent row lengths"
                );
            return lines;

        } catch (IOException e) {
            System.err.println("Failed to load level " + levelIndex + ": " + e.getMessage());
        } catch (IndexOutOfBoundsException e) {
            System.err.println("Invalid level index: " + levelIndex);
        }
        return List.of();
    }

    public Player loadPlayer(String playerID) {
        Tile tile = tileFactory.generateTile(playerID, new Position(0,0));
        if (tile instanceof Player player) {
            return player;
        } else {
            throw new IllegalArgumentException(
                    "Requested player from TileFactory but received a non-player tile: "
                            + tile.getClass().getSimpleName()
            );
        }
    }



}
