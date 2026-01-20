package board;

import domain.board.GameBoard;
import domain.tile.Empty;
import domain.tile.Tile;
import domain.tile.TileFactory;
import domain.unit.enemy.Enemy;
import domain.unit.player.Player;
import domain.unit.player.PlayerFactory;
import domain.util.Position;
import engine.LevelLoader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ui.CLI;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class GameBoardTest {

    private final CLI cli = new CLI();
    private final PlayerFactory playerFactory = new PlayerFactory(Paths.get("entities_dir", "players.txt"));
    private final Player player = playerFactory.createPlayer("Warrior",1,cli.getMessageCallback(),new Position(1,9));
    private LevelLoader levelLoader;
    private GameBoard gameBoard;


    @BeforeEach
    public void setUp(){
        Path levelsDir = Paths.get("levels_dir");
        String[] args = new String[]{levelsDir.toString()};

        Path enemyPath = Paths.get("entities_dir", "enemies.txt");
        Path playerPath = Paths.get("entities_dir", "players.txt");
        TileFactory tileFactory = new TileFactory(enemyPath, playerPath, cli.getMessageCallback());

        levelLoader = new LevelLoader(tileFactory, args);

        Tile[][] board = levelLoader.loadLevel(1, player);
        gameBoard =  new GameBoard(board, player);
    }

    @Test
    public void TestRemoveEnemy(){
        List<Enemy> enemyList = gameBoard.enemiesAlive();
        Enemy enemy = enemyList.get(0);
        Position p = enemy.Position();
        gameBoard.removeEnemy(enemy, false);
        if(enemyList.contains(enemy))
            assert false;
        assertEquals(new Empty(p).toString(), (gameBoard.getTile(p.x(), p.y()).toString()));
    }

    @Test
    public void TestEnemiesInRange(){
        List<Enemy> enemiesInRange = gameBoard.enemiesInRange(player.Position(),8);
        assertEquals("[s, s]", enemiesInRange.toString());
    }

    @Test
    public void TestWrongMove(){
        Position p = player.Position();
        gameBoard.move(player,"s");
        assertEquals(p, player.Position()); //try to move to a wall
    }

    @Test
    public void TestMove(){
        Position p = new Position(player.Position().x() + 1, player.Position().y());
        gameBoard.move(player,"d");
        assertEquals(p, player.Position());
    }




}




