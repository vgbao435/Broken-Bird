import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * GameTest class
 * JUnit tests for the pure game logic of Faulty Flappy Bird. Each test sets up
 * a known situation on a fixed level grid, performs one game action, and checks
 * the resulting state with assertions: the wall-blocked and free player moves
 * through GameLogic, the player's health clamp, the racing guard's arrival at
 * the door, the coin and key placement rules, the poison collection sequence,
 * the high-score board's sorting and trimming (through Memory only, never the
 * file-touching HighScoreTable), and the bullet's death on a wall.
 *
 * @author vu118
 * @version Dec 12, 2026
 */
class GameTest {

    // Test 1 (GameLogic): On level 1 the cell above the player's start (row 1,
    // column 1) is a wall, so pressing Up must leave the player where it is.
    @Test
    void pressingUpAtTheStartIsBlockedByTheWallAbove() {
        GameLogic logic = new GameLogic();
        logic.handleKey(KeyEvent.VK_UP);
        Player player = logic.getPlayer();
        assertEquals(1, player.getRow());
        assertEquals(1, player.getCol());
    }

    // Test 2 (GameLogic): The cell right of the start is floor, so pressing
    // Right moves the player to row 1, column 2.
    @Test
    void pressingRightFromTheStartMovesOneCellToTheRight() {
        GameLogic logic = new GameLogic();
        logic.handleKey(KeyEvent.VK_RIGHT);
        Player player = logic.getPlayer();
        assertEquals(1, player.getRow());
        assertEquals(2, player.getCol());
    }

    // Test 3 (Player): Each bullet hit takes 10 health, so 11 consecutive hits
    // (which would go to -10) must clamp at 0.
    @Test
    void healthClampsAtZeroAfterElevenBulletHits() {
        Player player = new Player(new Grid(1));
        for (int i = 0; i < 11; i++) {
            player.hitByBullet();
        }
        assertEquals(0, player.getHealth());
    }

    // Test 4 (Guard): On the level 2 grid the guard starts at row 9, column 8,
    // directly left of the door at row 9, column 9. Once the race is on, a
    // single raceStep() must put it onto the door.
    @Test
    void racingGuardBesideTheDoorReachesItAfterOneRaceStep() {
        Grid grid = new Grid(2);
        Guard guard = new Guard(grid);
        assertEquals(9, guard.getRow());
        assertEquals(8, guard.getCol());
        guard.stopChasing();
        guard.raceStep();
        assertTrue(guard.atDoor());
        assertEquals(9, guard.getRow());
        assertEquals(9, guard.getCol());
    }

    // Test 5 (Coin): Over 100 plantings of 5 coins on the level 1 grid, no coin
    // may land on a wall, the door, or the player's start cell, and the five
    // coins must always sit on five distinct cells.
    @Test
    void coinsAreNeverOnWallsDoorsOrStartAndAreAlwaysDistinct() {
        Grid grid = new Grid(1);
        for (int run = 0; run < 100; run++) {
            ArrayList<Coin> coins = Coin.plant(grid, 1, 1, 5);
            assertEquals(5, coins.size());
            Set<String> cells = new HashSet<>();
            for (Coin coin : coins) {
                char cell = grid.getCell(coin.getRow(), coin.getCol());
                assertNotEquals(Grid.WALL, cell);
                assertNotEquals(Grid.DOOR, cell);
                assertFalse(coin.getRow() == 1 && coin.getCol() == 1,
                        "a coin was planted on the player's start cell");
                assertTrue(cells.add(coin.getRow() + "," + coin.getCol()),
                        "two coins share the same cell");
            }
        }
    }

    // Test 6 (Poison): Stepping on the wrong cell (the start cell, where a
    // poison is never planted) does not count; stepping on the currently shown
    // poison raises the count and reveals the next one elsewhere; after all six
    // are collected, isAllCollected() is true.
    @Test
    void poisonCountsOnlyTheShownCellAndCompletesAfterSix() {
        Grid grid = new Grid(3);
        Poison poison = new Poison(grid, 1, 1);
        poison.update(1, 1);
        assertEquals(0, poison.getCollectedCount());
        for (int i = 0; i < Poison.TOTAL; i++) {
            assertTrue(poison.isShown());
            int row = poison.getRow();
            int col = poison.getCol();
            poison.update(row, col);
            assertEquals(i + 1, poison.getCollectedCount());
            if (poison.isShown()) {
                assertNotEquals(row + "," + col,
                        poison.getRow() + "," + poison.getCol(),
                        "the next poison did not appear on a new cell");
            }
        }
        assertTrue(poison.isAllCollected());
        assertFalse(poison.isShown());
    }

    // Test 7 (Key): Over 100 plantings on the level 2 grid, the key may never
    // land in the top-left quarter, on a wall, on the door, or on the guard's
    // own cell (the guard is created first so its row/column are known).
    @Test
    void keyIsNeverInTopLeftQuarterOnWallDoorOrGuard() {
        Grid grid = new Grid(2);
        Guard guard = new Guard(grid);
        int halfRows = grid.getRows() / 2;
        int halfCols = grid.getCols() / 2;
        for (int run = 0; run < 100; run++) {
            Key key = Key.plant(grid, guard.getRow(), guard.getCol());
            char cell = grid.getCell(key.getRow(), key.getCol());
            assertNotEquals(Grid.WALL, cell);
            assertNotEquals(Grid.DOOR, cell);
            assertFalse(key.getRow() == guard.getRow()
                    && key.getCol() == guard.getCol(),
                    "the key was planted on the guard");
            assertFalse(key.getRow() < halfRows && key.getCol() < halfCols,
                    "the key was planted in the top-left quarter");
        }
    }

    // Test 8 (Memory): Recorded times come back sorted fastest first.
    @Test
    void memoryOrdersRecordsFastestFirst() {
        Memory memory = new Memory();
        memory.record(3000, "c");
        memory.record(1000, "a");
        memory.record(5000, "e");
        memory.record(2000, "b");
        memory.record(4000, "d");
        List<String> lines = memory.toLines();
        assertEquals(5, lines.size());
        assertEquals("00:01.0 a", lines.get(0));
        assertEquals("00:02.0 b", lines.get(1));
        assertEquals("00:03.0 c", lines.get(2));
        assertEquals("00:04.0 d", lines.get(3));
        assertEquals("00:05.0 e", lines.get(4));
    }

    // Test 9 (Memory): Two (or more) runs with the same time are ordered
    // alphabetically by name, ignoring case.
    @Test
    void equalTimesAreOrderedByName() {
        Memory memory = new Memory();
        memory.record(2000, "Zoe");
        memory.record(2000, "amy");
        memory.record(2000, "Mike");
        List<String> lines = memory.toLines();
        assertEquals("00:02.0 amy", lines.get(0));
        assertEquals("00:02.0 Mike", lines.get(1));
        assertEquals("00:02.0 Zoe", lines.get(2));
    }

    // Test 10 (Memory): The board holds at most 10 rows, so after recording 11
    // runs the slowest one is dropped and the ten fastest remain.
    @Test
    void recordingElevenRunsKeepsOnlyTheTenFastest() {
        Memory memory = new Memory();
        for (int i = 1; i <= 11; i++) {
            memory.record(i * 1000L, "p" + i);
        }
        List<String> lines = memory.toLines();
        assertEquals(10, lines.size());
        assertEquals("00:01.0 p1", lines.get(0));
        assertEquals("00:10.0 p10", lines.get(9));
        assertFalse(lines.contains("00:11.0 p11"));
    }

    // Test 11 (Bullet): On the level 1 grid the cell above (row 1, column 1) is
    // the wall at row 0, column 1, so a bullet flying up from (1, 1) dies on
    // its first step.
    @Test
    void bulletDiesAfterSteppingIntoAWall() {
        Grid grid = new Grid(1);
        Bullet bullet = new Bullet(grid, 1, 1, -1, 0);
        bullet.step();
        assertFalse(bullet.isAlive());
    }

    // Test 12 (Wanderer): On the level 1 grid the wanderer starts at row 8,
    // column 8 with open floor to its left at columns 7 and 6, so a player at
    // (8, 6) is in its line of sight: the first maybeFire() returns a bullet
    // aimed left, and the immediate second call is blocked by the cooldown.
    @Test
    void wandererFiresAtPlayerInLineThenNullOnCooldown() {
        Grid grid = new Grid(1);
        Wanderer wanderer = new Wanderer(grid);
        assertEquals(8, wanderer.getRow());
        assertEquals(8, wanderer.getCol());
        Bullet first = wanderer.maybeFire(8, 6);
        assertNotNull(first);
        assertEquals(0, first.getDr());
        assertEquals(-1, first.getDc());
        assertNull(wanderer.maybeFire(8, 6));
    }
}
