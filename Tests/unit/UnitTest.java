package unit;

import domain.tile.Empty;
import domain.tile.Wall;
import domain.unit.enemy.Trap;
import domain.unit.player.classes.Hunter;
import domain.unit.player.classes.Mage;
import domain.unit.player.classes.Rogue;
import domain.unit.player.classes.Warrior;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import domain.unit.enemy.Enemy;
import domain.unit.enemy.EnemyFactory;
import domain.unit.player.Player;
import domain.unit.player.PlayerFactory;
import domain.util.Position;
import ui.CLI;

import java.nio.file.Paths;

public class UnitTest {

    private final PlayerFactory playerFactory = new PlayerFactory(Paths.get("entities_dir", "players.txt"));
    private final EnemyFactory enemyFactory = new EnemyFactory(Paths.get("entities_dir", "enemies.txt"));
    private final CLI cli = new CLI();
    private Player player;
    private Enemy enemy;


    @Test
    public void TestVisitWall(){
        player = playerFactory.createPlayer("Warrior",1,cli.getMessageCallback(),new Position(0,0));
        player.visit(new Wall(new Position(0,1)));
        assertEquals(new Position(0,0), player.Position());

        enemy = enemyFactory.createEnemy('M',cli.getMessageCallback(),new Position(0,0));
        enemy.visit(new Wall(new Position(0,1)));
        assertEquals(new Position(0,0), enemy.Position());
    }

    @Test
    public void TestVisitEmpty(){
        player = playerFactory.createPlayer("Warrior",1,cli.getMessageCallback(),new Position(0,0));
        player.visit(new Empty(new Position(0,1)));
        assertEquals(new Position(0,1), player.Position());

        enemy = enemyFactory.createEnemy('M',cli.getMessageCallback(),new Position(0,0));
        enemy.visit(new Empty(new Position(0,1)));
        assertEquals(new Position(0,1), enemy.Position());
    }

    // Player's tests
    @Test
    public void TestPlayerDefense(){
        player = playerFactory.createPlayer("Warrior",1,cli.getMessageCallback(),new Position(0,0));
        int health = player.currentHealth();
        player.defense(0);
        assertEquals(health, player.currentHealth()); //health will not change after this attack.
    }

    @Test
    public void TestVisitPlayer(){
        player = playerFactory.createPlayer("Warrior",1,cli.getMessageCallback(),new Position(0,0));
        Player visitor = playerFactory.createPlayer("Warrior",1,cli.getMessageCallback(),new Position(1,1));
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> visitor.visit(player), "Expected visit() to throw, but it didn't"
        );
        assertTrue(thrown.getMessage().contains("a player tried to visit another player"));
    }

    // Warrior
    @Test
    public void TestWarriorLevelUp(){
        player = playerFactory.createPlayer("Warrior",1,cli.getMessageCallback(),new Position(0,0));
        Warrior warrior = (Warrior) player;
        int xp = warrior.experience();
        int level = warrior.level();
        int hp = warrior.health();
        int attack = warrior.attack();
        int defense = warrior.defense();
        warrior.levelUp();

        assertEquals(xp - (50 * level), warrior.experience());
        level++;
        assertEquals(level, warrior.level());
        assertEquals(hp + (15 * level), warrior.health());
        assertEquals(hp + (10 * level), warrior.currentHealth());
        assertEquals(attack + (6 * level), warrior.attack());
        assertEquals(defense + (2 * level), warrior.defense());
        assertEquals(0, warrior.remainingCooldown());
    }

    @Test
    public void TestWarriorOnGameTick(){
        player = playerFactory.createPlayer("Warrior",1,cli.getMessageCallback(),new Position(0,0));
        Warrior warrior = (Warrior) player;
        int rcd = warrior.remainingCooldown();
        warrior.onGameTick();
        if(rcd == 0){
            assertEquals(rcd, warrior.remainingCooldown());
        }
        else {
            assertEquals(rcd - 1, warrior.remainingCooldown());
        }
    }

    // Mage
    @Test
    public void TestMageLevelUp(){
        player = playerFactory.createPlayer("Mage",3,cli.getMessageCallback(),new Position(0,0));
        Mage mage = (Mage) player;
        int xp = mage.experience();
        int level = mage.level();
        int hp = mage.health();
        int attack = mage.attack();
        int defense = mage.defense();
        int manaPool = mage.manaPool();
        int currentMana = mage.currentMana();
        int spellPower = mage.spellPower();
        mage.levelUp();

        assertEquals(xp - (50 * level), mage.experience());
        level++;
        assertEquals(level, mage.level());
        assertEquals(hp + (10 * level), mage.health());
        assertEquals(hp + (10 * level), mage.currentHealth());
        assertEquals(attack + (4 * level), mage.attack());
        assertEquals(defense + level, mage.defense());
        manaPool = manaPool + (25 * level);
        assertEquals(manaPool, mage.manaPool());
        assertEquals(Math.min(manaPool, currentMana + (manaPool/4) ), mage.currentMana());
        assertEquals(spellPower + (level * 10), mage.spellPower());
    }

    @Test
    public void TestMageOnGameTick(){
        player = playerFactory.createPlayer("Mage",3,cli.getMessageCallback(),new Position(0,0));
        Mage mage = (Mage) player;
        int currentMana = mage.currentMana();
        int manaPool = mage.manaPool();
        int level = mage.level();
        mage.onGameTick();
        assertEquals(Math.min(manaPool, currentMana + level), mage.currentMana());
    }
    // Rogue
    @Test
    public void TestRogueLevelUp(){
        player = playerFactory.createPlayer("Rogue",5,cli.getMessageCallback(),new Position(0,0));
        Rogue rogue = (Rogue) player;
        int xp = rogue.experience();
        int level = rogue.level();
        int hp = rogue.health();
        int attack = rogue.attack();
        int defense = rogue.defense();
        rogue.levelUp();

        assertEquals(xp - (50 * level), rogue.experience());
        level++;
        assertEquals(level, rogue.level());
        assertEquals(hp + (10 * level), rogue.health());
        assertEquals(hp + (10 * level), rogue.currentHealth());
        assertEquals(attack + (7 * level), rogue.attack());
        assertEquals(defense + level, rogue.defense());
        assertEquals(100, rogue.currentEnergy());
    }

    @Test
    public void TestRogueOnGameTick() {
        player = playerFactory.createPlayer("Rogue",5,cli.getMessageCallback(),new Position(0,0));
        Rogue rogue = (Rogue) player;
        int currentEnergy = rogue.currentEnergy();
        rogue.onGameTick();
        assertEquals(Math.min((currentEnergy + 10), 100), rogue.currentEnergy());
    }

    // Hunter
    @Test
    public void TestHunterLevelUp(){
        player = playerFactory.createPlayer("Hunter",7,cli.getMessageCallback(),new Position(0,0));
        Hunter hunter = (Hunter) player;
        int xp = hunter.experience();
        int level = hunter.level();
        int hp = hunter.health();
        int attack = hunter.attack();
        int defense = hunter.defense();
        int arrowsCount = hunter.arrowsCount();
        hunter.levelUp();

        assertEquals(xp - (50 * level), hunter.experience());
        level++;
        assertEquals(level, hunter.level());
        assertEquals(hp + (10 * level), hunter.health());
        assertEquals(hp + (10 * level), hunter.currentHealth());
        assertEquals(attack + (6 * level), hunter.attack());
        assertEquals(defense + (2 * level), hunter.defense());
        assertEquals(arrowsCount + (10 * level), hunter.arrowsCount());
    }

    @Test
    public void TestHunterOnGameTick() {
        player = playerFactory.createPlayer("Hunter",7,cli.getMessageCallback(),new Position(0,0));
        Hunter hunter = (Hunter) player;
        int arrowsCount = hunter.arrowsCount();
        int tickCount = hunter.ticksCount();
        int level = hunter.level();
        hunter.onGameTick();
        if(tickCount == 10){
            assertEquals(arrowsCount + level, hunter.arrowsCount());
            assertEquals(0, hunter.ticksCount());
        }
        else {
            assertEquals(tickCount + 1, hunter.ticksCount());
        }
    }

    @Test
    public void TestEnemyDefense(){
        enemy = enemyFactory.createEnemy('M',cli.getMessageCallback(),new Position(0,0));
        int health = enemy.currentHealth();
        enemy.defenseFinalDamage(0);
        assertEquals(health, enemy.currentHealth()); //health will not change after this attack.
    }

    @Test
    public void TestVisitEnemy(){
        enemy = enemyFactory.createEnemy('M',cli.getMessageCallback(),new Position(0,0));
        Enemy visitor = enemyFactory.createEnemy('M',cli.getMessageCallback(),new Position(0,1));
        visitor.visit(enemy);
        assertEquals(new Position(0,1), visitor.Position());
    }

    // Trap
    @Test
    public void TestTrapChangeVisability(){
        enemy = enemyFactory.createEnemy('T',cli.getMessageCallback(),new Position(0,0));
        Trap trap = (Trap) enemy;
        boolean visble = trap.isVisible();
        if(visble){
            assertEquals(trap.toString(), "T");
        }
        else {
            assertEquals(trap.toString(), ".");
        }
    }
    //

}
