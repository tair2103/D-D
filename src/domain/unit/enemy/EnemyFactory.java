package domain.unit.enemy;

import domain.util.Position;
import domain.util.callbacks.MessageCallback;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Set;

public class EnemyFactory {
    // -------------------------------- Fields --------------------------------
    private final HashMap<Character, String[]> enemies = new HashMap<>();

    // -------------------------------- Ctr -----------------------------------
    public EnemyFactory(Path path) {
        loadEnemies(path);
    }

    // Adding all enemies from database into final instance of HashMap.
    private void loadEnemies(Path path) {
        try (BufferedReader bfr = Files.newBufferedReader(path)) {
            String row;
            while ((row = bfr.readLine()) != null) {
                if (row.isEmpty() || row.startsWith("#")) {
                    continue;
                }

                if (row.charAt(0) == 'M' || row.charAt(0) == 'B' ||row.charAt(0) == 'T') {
                    String[] parts = row.split("\\s*,\\s*");
                    char tileChar = parts[2].charAt(0);
                    enemies.put(tileChar, parts);
                }
            }
        } catch (IOException ex) {
            throw new ExceptionInInitializerError("Couldn't load enemies " + ex);
        }
    }

    // ----------------------------- Public Methods ---------------------------
    public Enemy createEnemy(char tileChar, MessageCallback messageCallback, Position position) {

        if (!enemies.containsKey(tileChar))
            throw new IllegalArgumentException("No enemy or trap found for tile character: '" + tileChar + "'");

        String[] stats = enemies.get(tileChar);
        if (stats[2].charAt(0) != tileChar)
            throw new IllegalArgumentException("key " + tileChar + " resulted in enemy with tileChar " + stats[2].charAt(0));

        String name = stats[1];
        int health = Integer.parseInt(stats[3]);
        int attack = Integer.parseInt(stats[4]);
        int defense = Integer.parseInt(stats[5]);
        char type = stats[0].charAt(0);

        return switch (type) {

            case 'M' -> new Monster(
                    name, tileChar, health, attack, defense, messageCallback, position,
                    Integer.parseInt(stats[6]),  // expValue
                    Integer.parseInt(stats[7]    // visionRange
                    )
            );
            case 'B' -> new Boss(
                    name, tileChar, health, attack, defense, messageCallback, position,
                    Integer.parseInt(stats[6]),  // expValue
                    Integer.parseInt(stats[7]),  // visionRange
                    Integer.parseInt(stats[8]    // abilityFrequency
                    )
            );
            case 'T' -> new Trap(
                    name, tileChar, health, attack, defense, messageCallback, position,
                    Integer.parseInt(stats[6]),  // expValue
                    Integer.parseInt(stats[7]),  // visibilityTime
                    Integer.parseInt(stats[8]    // invisibilityTime
                    )
            );
            default -> throw new IllegalArgumentException("Unknown type of enemy " + tileChar);

        };
    }
    public Set<Character> getAllEnemyChars() { return enemies.keySet(); }
}
