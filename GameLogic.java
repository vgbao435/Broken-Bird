import java.awt.event.KeyEvent;
import java.util.ArrayList;

/**
 * GameLogic class
 * Pure game rules for Faulty Flappy Bird: the maze world (grid, player, both
 * hunters, pickups, and live bullets), every movement/lose/win check, and the
 * translation of player key presses into game state changes. It has no
 * dependency on Swing: all drawing, animation timers, and dialogs live in
 * GamePanel. GamePanel drives this class from its timers and key listener and
 * reads its state through the getters.
 * <p>
 * When a win or lose condition is met, this class does not show anything; it
 * simply latches {@code levelEnded}/{@code levelWon} (re-entry safe, exactly
 * like the old endDialogOpen guard) so GamePanel can pause the timers, show
 * its dialog, and then call {@link #advanceLevel()} or just rebuild via
 * {@link #buildWorld()}. Likewise, the level-three high-score table is a Swing
 * concern: buildWorld only raises a request flag that GamePanel consumes, and
 * the level-three run timer starts later (beginLevel3Timing) so reading the
 * board never counts against the player's run time.
 *
 * @author vu118
 * @version Dec 12, 2026
 */
class GameLogic {

    // Number of coins to plant for the level-one win condition
    public static final int COIN_COUNT = 5;

    // The final playable level. There is no level four: winning level three ends
    // the game, and advancing/skipping past this number is not allowed.
    public static final int MAX_LEVEL = 3;

    // The maze grid. Re-created on every level reset so the 'P' and 'W' start
    // cells (and the planted coins) come back fresh.
    private Grid grid;

    // The player moving on the grid
    private Player player;

    // The wanderer moving on the grid (levels one and three; null on other levels)
    private Wanderer wanderer;

    // The guard standing on the grid (levels two and three; null on other levels).
    // It spots and chases the player; once the key is taken it races to the door.
    private Guard guard;

    // The door cell's coordinates on the grid (levels two and three; -1 when
    // absent). Used to decide the race-to-door outcome once the key has been
    // taken.
    private int doorRow = -1;
    private int doorCol = -1;

    // The key planted on the grid (level two only; null on other levels). Taking
    // it stops the guard from chasing.
    private Key key;

    // The live bullets currently traveling across the grid
    private ArrayList<Bullet> bullets;

    // The planted coins for the level-one win condition (collect all to win)
    private ArrayList<Coin> coins;

    // The poison sequence for level three: six poisons shown one at a time
    // (null on other levels)
    private Poison poison;

    // The level currently being played (1 = first hunter / coins). Levels 1 and 2
    // share the same maze grid, so advancing simply rebuilds the world and lets
    // the level logic grow later.
    private int currentLevel = 1;

    // Wall-clock time (in milliseconds) when level three started, so the HUD can
    // show a running timer and a winning run can be recorded to HighScore.text.
    // 0 means level three is not currently being timed (not entered yet, or the
    // high-score board is still being shown).
    private long level3StartTime = 0;

    // True once a win/lose condition has latched and not yet been handled, so
    // the end-of-level check only fires once even if several timers tick before
    // GamePanel responds. Doubles as the old endDialogOpen flag: player input
    // is ignored while it is set.
    private boolean levelEnded = false;

    // The outcome latched with levelEnded: true = the player won the level.
    private boolean levelWon = false;

    // True right after a level-three world is built, until GamePanel shows the
    // high-score board (consumeHighScoreTable). Replaces the old direct call to
    // showHighScoreTable() from buildWorld, which did not belong in pure logic.
    private boolean needsHighScoreTable = false;

    /**
     * Builds the first level's world so the game has a grid and player to draw
     * and move from the moment GamePanel is constructed.
     */
    public GameLogic() {
        buildWorld();
    }

    // Creates a brand-new world for the current level: a fresh grid (so the 'P'
    // and 'W' start markers are present again), the player and wanderer that
    // locate themselves on it, an empty bullet list, and 5 newly planted coins.
    public void buildWorld() {
        grid = new Grid(currentLevel);
        player = new Player(grid);
        bullets = new ArrayList<>();
        coins = new ArrayList<>();
        wanderer = null;
        guard = null;
        key = null;
        poison = null;
        // Level one features the wanderer (the first hunter) plus 5 collectible
        // coins: the level is won only after all coins are collected AND the
        // player steps onto the door (no race on level one).
        if (currentLevel == 1) {
            wanderer = new Wanderer(grid);
            // Plant 5 coins at random cells (never on a wall, never on the door,
            // never on the cell the player originally started on).
            coins = Coin.plant(grid, player.getStartRow(), player.getStartCol(),
                    COIN_COUNT);
            // The win check needs the door cell's coordinates.
            locateDoor();
        }
        // Level two features the guard (the second hunter). It spots and chases
        // the player until the key is taken; then it races the player to the door.
        else if (currentLevel == 2) {
            guard = new Guard(grid);
            // Plant the key on a random cell that is not a wall, the door, the
            // guard's cell, and not inside the top-left quarter of the map.
            key = Key.plant(grid, guard.getRow(), guard.getCol());
            // Locate the door cell so the race outcome can be checked.
            locateDoor();
        }
        // Level three features both hunters: the wanderer (the first hunter, with
        // its random walk, span of vision, and bullets) and the guard (the second
        // hunter, with its spot-and-chase behavior). They behave exactly as coded in
        // levels one and two. It also introduces the poison sequence: six poisons
        // planted up front but revealed one at a time (the next appears only after
        // the current one is collected).
        else if (currentLevel == 3) {
            wanderer = new Wanderer(grid);
            guard = new Guard(grid);
            poison = new Poison(grid, player.getStartRow(), player.getStartCol());
            // The door race (level three) also needs the door cell located.
            locateDoor();
            // The high-score board is shown before the run begins. GamePanel
            // displays it by consuming this request, then starts the run timer
            // (beginLevel3Timing) so reading the board never counts against the
            // player's run time.
            needsHighScoreTable = true;
        }
        // A fresh world is always a fresh start: no latched end-of-level and no
        // running level-three timer (that one begins only after the board is
        // dismissed, see beginLevel3Timing).
        levelEnded = false;
        levelWon = false;
        level3StartTime = 0;
    }

    // Starts the level-three run clock. Called by GamePanel right after the
    // high-score board dialog has been dismissed, so only actual play counts.
    public void beginLevel3Timing() {
        if (currentLevel == 3) {
            level3StartTime = System.currentTimeMillis();
        }
    }

    // Returns true (exactly once) when a level-three world was just built and
    // GamePanel still needs to show the high-score board.
    public boolean consumeHighScoreTableRequest() {
        boolean needed = needsHighScoreTable;
        needsHighScoreTable = false;
        return needed;
    }

    // Scans the grid for the door cell ('D') and remembers its coordinates in
    // doorRow/doorCol so the race-to-door outcome can be checked. Sets both to
    // -1 when the maze has no door.
    private void locateDoor() {
        doorRow = -1;
        doorCol = -1;
        outer: for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                if (grid.getCell(r, c) == Grid.DOOR) {
                    doorRow = r;
                    doorCol = c;
                    break outer;
                }
            }
        }
    }

    /**
     * @return the maze grid currently being drawn and walked on
     */
    public Grid getGrid() {
        return grid;
    }

    /**
     * @return the player moving on the grid
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * @return the wanderer (levels one and three), or null on other levels
     */
    public Wanderer getWanderer() {
        return wanderer;
    }

    /**
     * @return the guard (levels two and three), or null on other levels
     */
    public Guard getGuard() {
        return guard;
    }

    /**
     * @return the planted key (level two only), or null on other levels
     */
    public Key getKey() {
        return key;
    }

    /**
     * @return the poison sequence (level three only), or null on other levels
     */
    public Poison getPoison() {
        return poison;
    }

    /**
     * @return the live bullets currently traveling across the grid
     */
    public ArrayList<Bullet> getBullets() {
        return bullets;
    }

    /**
     * @return the planted coins for the level-one win condition
     */
    public ArrayList<Coin> getCoins() {
        return coins;
    }

    /**
     * @return the number of planted coins the player has already collected
     *         (level one only; 0 on other levels)
     */
    public int getCollectedCoinCount() {
        if (currentLevel != 1) {
            return 0;
        }
        int collected = 0;
        for (Coin coin : coins) {
            if (coin.isCollected()) {
                collected++;
            }
        }
        return collected;
    }

    /**
     * @return true once every planted coin of level one has been collected
     */
    public boolean allCoinsCollected() {
        return currentLevel == 1 && getCollectedCoinCount() == COIN_COUNT;
    }

    /**
     * The door state, read by the view to pick which half of Door.png to draw.
     * The door stays closed until the level's opening condition is met: on level
     * one that is collecting every coin, and on levels two and three it is the
     * race condition (the guard switching to its race-to-door, i.e. the moment
     * the key is taken or the wanderer is poisoned). A maze with no door cell is
     * never open.
     *
     * @return true once the door should be drawn in its open state
     */
    public boolean isDoorOpen() {
        if (doorRow < 0) {
            return false;
        }
        if (currentLevel == 1) {
            return allCoinsCollected();
        }
        // Levels two and three: the race condition is reached once the guard
        // starts racing to the door.
        return guard != null && guard.isRacing();
    }

    /**
     * @return the level currently being played
     */
    public int getCurrentLevel() {
        return currentLevel;
    }

    /**
     * @return wall-clock time (ms) when the level-three run started, 0 when not
     *         currently timed
     */
    public long getLevel3StartTime() {
        return level3StartTime;
    }

    /**
     * @return the level-three run time so far in ms (0 when not currently timed)
     */
    public long getElapsedMs() {
        if (currentLevel == 3 && level3StartTime > 0) {
            return System.currentTimeMillis() - level3StartTime;
        }
        return 0;
    }

    /**
     * @return true once a win/lose condition has latched and awaits GamePanel
     */
    public boolean isLevelEnded() {
        return levelEnded;
    }

    /**
     * @return the outcome latched with isLevelEnded (true = the player won)
     */
    public boolean isLevelWon() {
        return levelWon;
    }

    /**
     * Advances to the next level after a win, up to the final level. GamePanel
     * calls this when the player picks "Continue to next level", then rebuilds the
     * world. Level three is the last, so this never increments past it: a
     * level-three win does not (and should not) reach a non-existent level four.
     */
    public void advanceLevel() {
        if (currentLevel < MAX_LEVEL) {
            currentLevel++;
        }
    }

    /**
     * Restarts the whole game from the beginning: returns to level one and rebuilds
     * its world. GamePanel calls this when the player picks "Restart game" in an
     * end-of-level dialog, so a game can be replayed from level 1 instead of only
     * replaying the current level.
     */
    public void restartGame() {
        currentLevel = 1;
        buildWorld();
    }

    // Timer hook: moves the wanderer one step on its own pace, then re-checks
    // for a touch. A no-op on levels without the wanderer.
    public void stepWanderer() {
        if (wanderer != null) {
            wanderer.step();
            checkTouch();
        }
    }

    // Timer hook: moves the guard one step while it is scanning/chasing, then
    // re-checks for a touch so a guard that walks onto the player drops health
    // to 0. During the race-to-door the guard's step() is a no-op (it moves on
    // player key presses instead), so the timer never advances it.
    public void stepGuard() {
        if (guard != null) {
            guard.step(player.getRow(), player.getCol());
            checkTouch();
        }
    }

    // Timer hook: the wanderer periodically tries to fire at the player when
    // the player is inside its span of vision (subject to its own 5s minimum
    // interval). A no-op on levels without the wanderer.
    public void tryFire() {
        if (wanderer == null) {
            return;
        }
        Bullet b = wanderer.maybeFire(player.getRow(), player.getCol());
        if (b != null) {
            bullets.add(b);
        }
    }

    // Timer hook: advances every bullet one cell, then removes bullets that
    // touched a wall or hit the player.
    public void stepBullets() {
        for (Bullet b : bullets) {
            b.step();
            if (b.isAlive() && b.getRow() == player.getRow()
                    && b.getCol() == player.getCol()) {
                player.hitByBullet();
                b.kill();
                checkLose();
            }
        }
        bullets.removeIf(b -> !b.isAlive());
    }

    // Translates an arrow key code into the matching player move
    public void handleKey(int keyCode) {
        // Ignore movement input while the end-of-level is latched (the dialog is
        // about to open, or the world is about to be rebuilt).
        if (levelEnded) {
            return;
        }
        // Remember the player's position and whether the race was already running
        // before this key press, so the guard advances only on a real movement
        // turn that happens after the key has been collected.
        int preRow = player.getRow();
        int preCol = player.getCol();
        boolean wasRacing = guard != null && guard.isRacing();
        boolean arrow = true;
        switch (keyCode) {
            case KeyEvent.VK_UP:
                player.moveUp();
                break;
            case KeyEvent.VK_DOWN:
                player.moveDown();
                break;
            case KeyEvent.VK_LEFT:
                player.moveLeft();
                break;
            case KeyEvent.VK_RIGHT:
                player.moveRight();
                break;
            case KeyEvent.VK_S:
                skipLevel();
                arrow = false;
                break;
            default:
                arrow = false;
                break;
        }
        checkTouch();
        checkCoins();
        checkKey();
        checkPoison();
        // Advance the racing guard one BFS cell, then resolve the race outcome,
        // only when this key press was a genuine movement turn:
        // - it was an arrow key,
        // - the player actually changed cell (a bump into a wall is not a move),
        // - the race was already running before this press, so the very move that
        // collects the key does not also move the guard.
        boolean moved = player.getRow() != preRow || player.getCol() != preCol;
        if (arrow && wasRacing && moved && guard != null && guard.isRacing()) {
            guard.raceStep();
            checkDoorRace();
        }
    }

    // Skip feature: pressing S advances from level 1 to 2 or from level 2 to 3.
    // Level 3 is not skippable, so the key is ignored there. buildWorld() rebuilds
    // a fresh world for the new level and the running timers pick it up
    // automatically because they call the current logic each tick.
    private void skipLevel() {
        if (currentLevel < MAX_LEVEL) {
            currentLevel++;
            buildWorld();
        }
    }

    // If the player is standing on the same cell as a hunter, the touch instantly
    // drops the player's health to 0. Both hunters are checked because either can
    // occupy the player's cell: the wanderer (levels one and three) and the guard
    // (levels two and three). While the guard is racing to the door its
    // kill-on-touch rule is suspended; the door arrival order decides the outcome
    // instead (see checkDoorRace). A dead wanderer no longer kills anyone. The
    // exception is level three's poison rule: once the player has collected all
    // six poisons, touching the wanderer kills it instead of the player. That
    // kill is also what starts level three's race-to-door: the guard abandons its
    // spot-and-chase routine the moment the wanderer dies (see checkDoorRace).
    private void checkTouch() {
        if (wanderer != null && !wanderer.isDead()
                && player.getRow() == wanderer.getRow()
                && player.getCol() == wanderer.getCol()) {
            if (player.hasPoison()) {
                wanderer.die();
                // The wanderer is poisoned to death: this is the cue for the guard
                // to stop chasing and start the race to the door.
                if (guard != null) {
                    guard.stopChasing();
                }
            } else {
                player.touchWanderer();
                checkLose();
            }
        }
        if (guard != null && !guard.isRacing()
                && player.getRow() == guard.getRow()
                && player.getCol() == guard.getCol()) {
            player.touchGuard();
            checkLose();
        }
    }

    // Race-to-door outcome (levels two and three). After the key is taken (level
    // two) the guard
    // advances one BFS step per player key press. If the player stands on the door
    // the player wins (reaching it at the same time as the guard also counts as a
    // win); if the guard is on the door first the player loses.
    private void checkDoorRace() {
        if (guard == null || !guard.isRacing() || doorRow < 0) {
            return;
        }
        boolean playerAtDoor = player.getRow() == doorRow
                && player.getCol() == doorCol;
        if (playerAtDoor) {
            endLevel(true);
        } else if (guard.atDoor()) {
            endLevel(false);
        }
    }

    // Lose condition: the player loses when health reaches 0. Instead of exiting
    // the program (which prevented reaching later levels), latch the outcome so
    // GamePanel can pause the game and ask the player whether to restart this
    // level.
    private void checkLose() {
        if (player.getHealth() <= 0) {
            endLevel(false);
        }
    }

    // Pickup: the player collects a coin by stepping onto its cell. A coin
    // disappears once picked up and counts only once. Collecting the last coin
    // does NOT end the level by itself: the player must then step onto the
    // door (see checkLevel1Door). Only applies to level one (other levels have
    // no planted coins), so skip it elsewhere.
    private void checkCoins() {
        if (currentLevel != 1) {
            return;
        }
        for (Coin coin : coins) {
            if (!coin.isCollected() && coin.getRow() == player.getRow()
                    && coin.getCol() == player.getCol()) {
                coin.collect();
            }
        }
        checkLevel1Door();
    }

    // Win condition (level one only): once every planted coin has been
    // collected, the level ends (won) when the player steps onto the door
    // cell. There is no race on level one: stepping on the door before all
    // coins are collected does nothing.
    private void checkLevel1Door() {
        if (currentLevel != 1 || doorRow < 0) {
            return;
        }
        if (!allCoinsCollected()) {
            return;
        }
        if (player.getRow() == doorRow && player.getCol() == doorCol) {
            endLevel(true);
        }
    }

    // Pickup condition: when the player steps onto the key's cell the key is
    // taken (it disappears from the map) and the guard switches into the
    // race-to-door mode: it stops chasing the player and instead walks the
    // shortest BFS path to the door, advancing one cell per player key press.
    // The key only exists on level two, so this is a no-op when it is absent.
    private void checkKey() {
        if (key == null || key.isTaken()) {
            return;
        }
        if (player.getRow() == key.getRow() && player.getCol() == key.getCol()) {
            key.take();
            player.takeKey();
            if (guard != null) {
                guard.stopChasing();
            }
        }
    }

    // Pickup condition (level three only): when the player steps onto the
    // currently visible poison, it is counted as picked up and the next poison
    // appears. Only one poison is ever on the map at a time, and once all six
    // are collected none appears. The poison is null on other levels, so this
    // is a no-op there. When the sixth poison is collected, the player becomes
    // poisoned: touching the wanderer now kills it. The race-to-door with the
    // guard is NOT started here; it starts only when the wanderer is actually
    // killed by that touch (see checkTouch).
    private void checkPoison() {
        if (poison == null) {
            return;
        }
        poison.update(player.getRow(), player.getCol());
        if (poison.isAllCollected() && !player.hasPoison()) {
            player.takePoison();
        }
    }

    // Latches the end of a level. Re-entry safe: once a win/lose outcome is
    // recorded, later checks in the same frame (or timer burst) are ignored
    // until GamePanel clears the flag and rebuilds the world.
    private void endLevel(boolean won) {
        if (levelEnded) {
            return;
        }
        levelEnded = true;
        levelWon = won;
    }
}
