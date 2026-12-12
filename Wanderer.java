import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

/**
 * Wanderer class
 * Pure data model for the wanderer (monster) sprite. Tracks the wanderer's
 * current cell (row, col) on the Grid and exposes its movement behavior. It has
 * no dependency on java.awt or Swing: all coloring and timing live in
 * GamePanel.
 * <p>
 * Movement rule: the wanderer keeps walking in its current direction, one cell
 * per step. It only changes direction at a junction — a cell where at least
 * one side (relative to its facing) is open. At a junction it picks a random
 * valid direction: forward, left, right, and turn-back (turn-back is only
 * allowed when forward is a wall). On a straight corridor it keeps going
 * forward; at a dead end it turns back.
 * <p>
 * Span of vision: when the wanderer stands at row y and column x, its vision
 * covers every cell along column x and row y, in both directions, until the
 * line of sight is blocked by a wall. The vision is recomputed each time the
 * wanderer moves to a new cell. Other code (the bullet feature) reads it via
 * {@link #isInVision(int, int)}; GamePanel only colors it.
 * <p>
 * The starting position is the cell marked 'W' in the grid; that cell is
 * converted to floor ('.') so the start no longer occupies a special character.
 *
 * @author vu118
 * @version Dec 12, 2026
 */
class Wanderer {

    // The four directions: row delta and column delta per direction index.
    // Index 0 = up, 1 = down, 2 = left, 3 = right.
    private static final int[] DR = { -1, 1, 0, 0 };
    private static final int[] DC = { 0, 0, -1, 1 };
    private static final int NUM_DIRECTIONS = 4;

    // The maze the wanderer moves on (used for wall lookups)
    private final Grid grid;

    // Shared random source for choosing a new direction when blocked
    private final Random rng = new Random();

    // The wanderer's current grid coordinates
    private int row;
    private int col;

    // The wanderer's current direction index (starts moving right)
    private int dir;

    // Facing direction for display: 0 = right (wanderer.png), 1 = left
    // (wanderer2.png).
    // Up/down moves keep the last horizontal direction. Default is 0 (right).
    private int facing = 0;

    // The span of vision: true for every cell the wanderer can currently see
    // (its row and column up to the first wall in each direction).
    private final boolean[][] vision;

    // Minimum interval, in milliseconds, between two consecutive shots
    private static final long FIRE_INTERVAL_MS = 5000;

    // Wall-clock time (ms) of the most recent shot; 0 means never fired yet
    private long lastShotAt = 0;

    // True once the poisoned player has touched the wanderer: the wanderer dies,
    // so it stops walking, stops firing, and its span of vision goes dark.
    private boolean dead = false;

    /**
     * Creates a wanderer on the given grid, locating the 'W' start cell and
     * converting it to floor.
     *
     * @param grid the maze grid the wanderer inhabits
     */
    public Wanderer(Grid grid) {
        this.grid = grid;
        this.row = 0;
        this.col = 0;
        this.dir = 3; // default: move right
        this.vision = new boolean[grid.getRows()][grid.getCols()];
        // Find the 'W' start cell and turn it into floor
        outer: for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                if (grid.getCell(r, c) == Grid.WANDERER) {
                    this.row = r;
                    this.col = c;
                    grid.setCell(r, c, Grid.FLOOR);
                    break outer;
                }
            }
        }
        // Seed the initial span of vision from the start cell
        computeVision();
    }

    /**
     * Advances the wanderer by one step. The decision is made from the current
     * cell, relative to the wanderer's facing direction:
     * <ul>
     * <li>A <b>junction</b> (at least one side open) triggers a random choice
     * among the valid directions: forward, left, right, and — only when
     * forward is a wall — turn back.</li>
     * <li>A <b>straight corridor</b> (both sides closed, forward open) simply
     * continues forward.</li>
     * <li>A <b>dead end</b> (both sides closed, forward a wall) turns back.</li>
     * </ul>
     */
    public void step() {
        // A dead wanderer no longer moves.
        if (dead) {
            return;
        }
        // Directions relative to the current facing: forward = dir,
        // back = (dir + 2) % 4, left = (dir + 3) % 4, right = (dir + 1) % 4.
        int back = (dir + 2) % NUM_DIRECTIONS;
        int left = (dir + 3) % NUM_DIRECTIONS;
        int right = (dir + 1) % NUM_DIRECTIONS;

        boolean forwardOpen = !isBlocked(row + DR[dir], col + DC[dir]);
        boolean leftOpen = !isBlocked(row + DR[left], col + DC[left]);
        boolean rightOpen = !isBlocked(row + DR[right], col + DC[right]);

        if (leftOpen || rightOpen) {
            // Junction: gather the valid directions and pick one at random.
            // Turn back is offered only when forward is a wall.
            ArrayList<Integer> options = new ArrayList<>();
            if (forwardOpen) {
                options.add(dir);
            }
            if (leftOpen) {
                options.add(left);
            }
            if (rightOpen) {
                options.add(right);
            }
            if (!forwardOpen) {
                options.add(back);
            }
            dir = options.get(rng.nextInt(options.size()));
        } else if (!forwardOpen) {
            // Dead end: the only open cell is behind, so turn back.
            dir = back;
        }
        // Straight corridor: keep the current direction and walk forward.

        // Move one cell in the current direction if it is open
        int nextRow = row + DR[dir];
        int nextCol = col + DC[dir];
        if (!isBlocked(nextRow, nextCol)) {
            row = nextRow;
            col = nextCol;
            // Update facing based on horizontal movement (up/down keeps last facing)
            if (dir == 2) {
                facing = 1; // left
            } else if (dir == 3) {
                facing = 0; // right
            }
            // The wanderer entered a new cell, so its span of vision shifts with it
            computeVision();
        }
    }

    /**
     * @param r the row index to test
     * @param c the column index to test
     * @return true if the cell is out of range or a wall, so the wanderer cannot
     *         enter it
     */
    private boolean isBlocked(int r, int c) {
        if (r < 0 || r >= grid.getRows() || c < 0 || c >= grid.getCols()) {
            return true;
        }
        return grid.getCell(r, c) == Grid.WALL;
    }

    /**
     * @return the wanderer's current row on the grid
     */
    public int getRow() {
        return row;
    }

    /**
     * @return the wanderer's current column on the grid
     */
    public int getCol() {
        return col;
    }

    /**
     * @return the wanderer's facing direction: 0 = right, 1 = left
     */
    public int getFacing() {
        return facing;
    }

    /**
     * Recomputes the span of vision from the wanderer's current cell. The vision
     * covers every open cell along the current row and the current column, in
     * both directions, until the line of sight is blocked by a wall. The blocking
     * wall itself is not visible; the wanderer's own cell is. Clears the whole
     * array first so stale cells from the previous position are forgotten.
     */
    private void computeVision() {
        // Forget the previous span, then redraw the cross centered on this cell
        for (boolean[] r : vision) {
            Arrays.fill(r, false);
        }
        vision[row][col] = true;
        // Scan up then down along the current column
        for (int r = row - 1; r >= 0 && !isBlocked(r, col); r--) {
            vision[r][col] = true;
        }
        for (int r = row + 1; r < grid.getRows() && !isBlocked(r, col); r++) {
            vision[r][col] = true;
        }
        // Scan left then right along the current row
        for (int c = col - 1; c >= 0 && !isBlocked(row, c); c--) {
            vision[row][c] = true;
        }
        for (int c = col + 1; c < grid.getCols() && !isBlocked(row, c); c++) {
            vision[row][c] = true;
        }
    }

    /**
     * Reports whether the given cell lies within the wanderer's current span of
     * vision. Used to color the vision in GamePanel and, later, to decide when to
     * fire a bullet at the player.
     *
     * @param r the row index to test
     * @param c the column index to test
     * @return true if the cell is visible to the wanderer right now
     */
    public boolean isInVision(int r, int c) {
        if (dead) {
            return false;
        }
        if (r < 0 || r >= grid.getRows() || c < 0 || c >= grid.getCols()) {
            return false;
        }
        return vision[r][c];
    }

    /**
     * Kills the wanderer. Called when the poisoned player (who has collected all
     * six poisons) touches it: the wanderer stops moving, stops firing, and its
     * span of vision goes dark.
     */
    public void die() {
        dead = true;
        clearVision();
    }

    /**
     * @return true once the wanderer has been poisoned to death by the player
     */
    public boolean isDead() {
        return dead;
    }

    // Clears the span of vision (used when the wanderer dies).
    private void clearVision() {
        for (boolean[] r : vision) {
            Arrays.fill(r, false);
        }
    }

    /**
     * @return the minimum interval between two consecutive shots, in milliseconds
     */
    public long getFireIntervalMs() {
        return FIRE_INTERVAL_MS;
    }

    /**
     * Reports how much time is left, in milliseconds, before the wanderer may
     * fire its next bullet. Used by the GUI to render the bullet revival bar.
     * After a shot it returns the remaining cooldown (counting down from
     * {@value #FIRE_INTERVAL_MS}); before the first shot (or once the cooldown
     * has elapsed) it returns 0, meaning the bullet is ready.
     *
     * @return remaining cooldown in milliseconds (0 when ready to fire)
     */
    public long getBulletCooldownMs() {
        if (lastShotAt == 0) {
            return 0;
        }
        long remaining = FIRE_INTERVAL_MS - (System.currentTimeMillis() - lastShotAt);
        return Math.max(0, remaining);
    }

    /**
     * Attempts to fire a bullet at the player. A bullet is created only when
     * the player is inside the wanderer's current span of vision AND at least
     * {@value #FIRE_INTERVAL_MS} milliseconds have elapsed since the previous
     * shot. The bullet travels in the direction the player was seen; because
     * the vision runs along a single row or column, that direction is purely
     * horizontal or vertical. Firing never changes the wanderer's own random
     * movement.
     *
     * @param playerRow the player's current row
     * @param playerCol the player's current column
     * @return a new Bullet aimed at the player, or null if no shot was fired
     */
    public Bullet maybeFire(int playerRow, int playerCol) {
        if (dead) {
            return null;
        }
        if (!isInVision(playerRow, playerCol)) {
            return null;
        }
        int dr = Integer.signum(playerRow - row);
        int dc = Integer.signum(playerCol - col);
        // The player on the wanderer's own cell gives no travel direction (and
        // is already handled as a touch), so there is nothing to shoot.
        if (dr == 0 && dc == 0) {
            return null;
        }
        long now = System.currentTimeMillis();
        if (lastShotAt != 0 && now - lastShotAt < FIRE_INTERVAL_MS) {
            return null;
        }
        lastShotAt = now;
        return new Bullet(grid, row, col, dr, dc);
    }
}
