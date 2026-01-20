package domain.unit.player;

import domain.unit.player.classes.Hunter;
import domain.unit.player.classes.Mage;
import domain.unit.player.classes.Rogue;
import domain.unit.player.classes.Warrior;
import domain.util.Position;
import domain.util.callbacks.MessageCallback;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class PlayerFactory {
    // -------------------------------- Fields --------------------------------
    // HashMap<Warrior/Mage/Rogue, HashMap<name,stats>>
    private final Map<String, HashMap<Integer ,String[]>> players = new HashMap<>();

    // -------------------------------- Ctr -----------------------------------
    public PlayerFactory(Path path) {
        loadPlayers(path);
    }

    // Adding all players from database into final instance of HashMap.
    private void loadPlayers(Path path) {
        try (BufferedReader bfr = Files.newBufferedReader(path)) {
            String row;

            while ((row = bfr.readLine()) != null) {
                if (row.isEmpty() || row.startsWith("#"))
                    continue;

                String[] parts = row.split("\\s*,\\s*");
                String playerClass = parts[1]; //Warrior/Mage/Rogue
                int playerID = Integer.parseInt(parts[0]);

                if (!players.containsKey(playerClass))
                    players.put(playerClass, new HashMap<>());
                players.get(playerClass).put(playerID, parts);
            }

        } catch (IOException ex) {
            throw new ExceptionInInitializerError("Couldn't load players " + ex);
        }
    }

    // ----------------------------- Public Methods ---------------------------
    public Player createPlayer(String playerClass, int playerID,
                               MessageCallback messageCallback, Position position) {

        if (!players.containsKey(playerClass))
            throw new IllegalArgumentException("Player class " + playerClass + " does not exist");
        if (!players.get(playerClass).containsKey(playerID))
            throw new IllegalArgumentException("Player with ID " + playerID + " does not exist");

        String[] stats = players.get(playerClass).get(playerID);
        String name = stats[2];
        int health = Integer.parseInt(stats[3]);
        int attack = Integer.parseInt(stats[4]);
        int defense = Integer.parseInt(stats[5]);

        return switch (playerClass) {

            case "Warrior" -> new Warrior(
                    name, health, attack, defense, messageCallback, position,
                    Integer.parseInt(stats[6]    // cooldown
                    )
            );
            case "Mage" -> new Mage(
                    name, health, attack, defense, messageCallback, position,
                    Integer.parseInt(stats[6]),  // manaPool
                    Integer.parseInt(stats[7]),  // manaCost
                    Integer.parseInt(stats[8]),  // spellPower
                    Integer.parseInt(stats[9]),  // hitCount
                    Integer.parseInt(stats[10]   // range
                    )
            );
            case "Rogue" -> new Rogue(
                    name, health, attack, defense, messageCallback, position,
                    Integer.parseInt(stats[6]    // cost
                    )
            );

            case "Hunter" -> new Hunter(
                    name, health, attack, defense, messageCallback, position,
                    Integer.parseInt(stats[6]    // range
            ));

            default -> throw new IllegalArgumentException("Unknown type of player with ID " + playerID);

        };
    }

    public String[][] getAllPlayersInfo() {
        List<String[]> allStats = new ArrayList<>();
        for (Map<Integer, String[]> byID : players.values())
            allStats.addAll(byID.values());

        allStats.sort(Comparator.comparingInt(a -> Integer.parseInt(a[0])));

        return allStats.toArray(new String[0][]);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        String[][] allPlayersInfo = getAllPlayersInfo();

        for (String[] p : allPlayersInfo) {
            String id = p[0];
            String type = p[1];
            String name = p[2];
            sb.append(id).append(". Class: ").append(type)
                    .append(", Name: ").append(name);

            switch (type) {
                case "Warrior" -> sb
                        .append(", Health: ").append(p[3])
                        .append(", Attack: ").append(p[4])
                        .append(", Defense: ").append(p[5])
                        .append(", Cooldown: ").append(p[6]);

                case "Mage" -> sb
                        .append(", Health: ").append(p[3])
                        .append(", Attack: ").append(p[4])
                        .append(", Defense: ").append(p[5])
                        .append(", ManaPool: ").append(p[6])
                        .append(", ManaCost: ").append(p[7])
                        .append(", SpellPower: ").append(p[8])
                        .append(", HitCount: ").append(p[9])
                        .append(", Range: ").append(p[10]);

                case "Rogue" -> sb
                        .append(", Health: ").append(p[3])
                        .append(", Attack: ").append(p[4])
                        .append(", Defense: ").append(p[5])
                        .append(", Cost: ").append(p[6]);

                case "Hunter" -> sb
                        .append(", Health: ").append(p[3])
                        .append(", Attack: ").append(p[4])
                        .append(", Defense: ").append(p[5])
                        .append(", Range: ").append(p[6]);

                default -> sb.append(", (Unknown class format)");
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
