import java.util.Arrays;

/**
 * Guard class
 * Pure data model for the guard (the second hunter) used in level two. The
 * guard patrols by scanning its span of vision; when the player enters that
 * vision the guard remembers the player's position, turns off its vision, and
 * walks toward that grid cell. Upon arrival it re-enables its vision and
 * re-checks. If the player is spotted again it chases anew; otherwise it stays
 * still.
 * <p>
 * Span of vision: identical to the wanderer's. When the guard stands at row y
 * and column x, its vision covers every cell along column x and row y, in both
 * directions, until the line of sight is blocked by a wall. The vision is
 * recomputed whenever the guard's position changes during scanning; it is
 * cleared while chasing.
 * <p>
 * The starting position is the cell marked 'G' in the grid; that cell is
 * converted to floor ('.') so the start no longer occupies a special character.
 * It has no dependency on java.awt or Swing: all coloring lives in GamePanel.
 *
 * @author vu118
 * @version Dec 9, 2026
 */
class Guard {

    // The maze the guard stands on (used for wall lookups in the vision scan)
    private final Grid grid;

    // The guard's current grid coordinates (it does not move yet)
    private int row;
    private int col;

    // The span of vision: true for every cell the guard can currently see
    // (its row and column up to the first wall in each direction).
    private final boolean[][] vision;

    // Chasing state: when true the guard has spotted the player and is walking
    // toward the remembered cell with its span of vision turned off.
    private boolean chasing = false;

    // Set once the player has taken the key: from that point the guard stops
    // chasing entirely (it neither re-detects the player nor walks). This models
    // the rule that taking the key ends the guard's pursuit.
    private boolean stopped = false;

    // The player's position the guard last spotted; the guard walks to reach it.
    private int targetRow;
    private int targetCol;

    /**
     * Creates a guard on the given grid, locating the 'G' start cell and
     * converting it to floor, then seeding its span of vision.
     *
     * @param grid the maze grid the guard inhabits
     */
    public Guard(Grid grid) {
        this.grid = grid;
        this.row = 0;
        this.col = 0;
        this.vision = new boolean[grid.getRows()][grid.getCols()];
        // Find the 'G' start cell and turn it into floor
        outer: for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                if (grid.getCell(r, c) == Grid.GUARD) {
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
     * @return the guard's current row on the grid
     */
    public int getRow() {
        return row;
    }

    /**
     * @return the guard's current column on the grid
     */
    public int getCol() {
        return col;
    }

    /**
     * Permanently stops the guard from chasing. Called once the player takes the
     * key: after this, {@link #step} does nothing, so the guard neither re-detects
     * nor walks toward the player. Calling it repeatedly has no further effect.
     */
    public void stopChasing() {
        stopped = true;
        chasing = false;
    }

    /**
     * Advances the guard by one turn, following the spot-and-chase rule. While
     * scanning (not chasing) the guard only reacts: if the player lies inside
     * the span of vision it remembers the player's current cell, turns its
     * vision off, and switches to chasing; otherwise it does not move. While
     * chasing it walks one cell toward the remembered target (greedily, never
     * entering a wall, in the same one-cell-per-turn style as the wanderer's
     * {@code step}). When it arrives on the target it turns the span of vision
     * back on, returning to scanning so the next call can re-detect the player.
     *
     * @param playerRow the player's current row
     * @param playerCol the player's current column
     */
    public void step(int playerRow, int playerCol) {
        // Once the player has taken the key, the guard stops chasing for good.
        if (stopped) {
            return;
        }
        // Scanning: react only when the player is inside the span of vision.
        if (!chasing) {
            if (isInVision(playerRow, playerCol)) {
                targetRow = playerRow;
                targetCol = playerCol;
                chasing = true;
                // The span of vision is turned off while walking.
                for (boolean[] r : vision) {
                    Arrays.fill(r, false);
                }
            }
            return;
        }

        // Already on the remembered cell: turn vision back on and resume scanning.
        if (row == targetRow && col == targetCol) {
            chasing = false;
            computeVision();
            return;
        }

        // Chasing: move one cell toward the target, preferring the row axis and
        // falling back to the column axis when blocked (walls stop the move).
        int dr = Integer.signum(targetRow - row);
        int dc = Integer.signum(targetCol - col);
        if (dr != 0 && !isBlocked(row + dr, col)) {
            row += dr;
        } else if (dc != 0 && !isBlocked(row, col + dc)) {
            col += dc;
        }

        // Reaching the remembered cell re-enables the span of vision.
        if (row == targetRow && col == targetCol) {
            chasing = false;
            computeVision();
        }
    }

    /**
     * Recomputes the span of vision from the guard's current cell. The vision
     * covers every open cell along the current row and the current column, in
     * both directions, until the line of sight is blocked by a wall. The blocking
     * wall itself is not visible; the guard's own cell is. Clears the whole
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
     * @param r the row index to test
     * @param c the column index to test
     * @return true if the cell is out of range or a wall, so the guard cannot see
     *         past it
     */
    private boolean isBlocked(int r, int c) {
        if (r < 0 || r >= grid.getRows() || c < 0 || c >= grid.getCols()) {
            return true;
        }
        return grid.getCell(r, c) == Grid.WALL;
    }

    /**
     * Reports whether the given cell lies within the guard's current span of
     * vision. Used to color the vision in GamePanel and, later, to decide when
     * the guard is triggered by the player entering its sight.
     *
     * @param r the row index to test
     * @param c the column index to test
     * @return true if the cell is visible to the guard right now
     */
    public boolean isInVision(int r, int c) {
        if (r < 0 || r >= grid.getRows() || c < 0 || c >= grid.getCols()) {
            return false;
        }
        return vision[r][c];
    }
}
