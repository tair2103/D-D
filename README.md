# Dungeon Game

A turn-based dungeon game for the terminal, inspired by D&D and written in Java. You choose a character, explore a board, fight enemies and try to clear every level. Built as a pair project for an object-oriented programming course in the Software Engineering program at Ben-Gurion University.

```
#################################################
#....s...###..........................#.........#
#........#B#....##..........##........#.........#
#........#......##..........##........#.........#
#........#......##s........k##........#.........#
#........#s.................##.......k#.........#
#@...........................Q.................q#
```

*Part of level 1. `@` is the player, `#` is a wall, and letters are enemies and traps.*

## Characters

| Class | Special ability |
|---|---|
| Warrior | Heals and hits a random nearby enemy, then has to cool down |
| Mage | Spends mana to hit random enemies in range several times |
| Rogue | Spends energy to hit every nearby enemy |
| Hunter | Shoots an arrow at the closest enemy in range |

Enemies are monsters that chase the player, bosses with their own ability, and traps that turn invisible.

## Running the game

Requires Java 21. Run from the project's root folder:

```bash
javac -d out src/Launcher.java -sourcepath src
java -cp out Launcher levels_dir
```

| Key | Action |
|---|---|
| `w` `a` `s` `d` | Move up, left, down, right |
| `e` | Use the special ability |
| `q` | Skip a turn |

Press Enter after each key.

## Design

- **Visitor pattern:** a unit that tries to move onto a tile visits it, and handles a wall, an empty tile, an enemy or the player in a separate method.
- **Factories:** players and enemies are created from text files in `entities_dir`, and the board from the files in `levels_dir`. New levels and characters of existing types can be added without changing the code.
- **Separate interface:** the game logic sends and receives text through callbacks, so it does not depend on the terminal.

```
src/domain   tiles, units, combat and the board
src/engine   level loading and the game loop
src/ui       terminal input and output
Tests        JUnit 5 tests
```

## Tests

`Tests` contains 24 JUnit 5 tests for the board, positions and units.
