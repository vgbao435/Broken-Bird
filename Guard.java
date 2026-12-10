import java.util.Arrays;

/**
 * Guard class
 * Pure data model for the guard (the second hunter) used in level two. The
 * guard
 * stands still on its cell and only reacts when triggered; that trigger logic
 * (touching the key, entering its span of vision) is added in a later step, so
 * for now the guard never moves and never chases.
 * <p>
 * Span of vision: identical to the wanderer's. When the guard stands at row y
 * and column x, its vision covers every cell along column x and row y, in both
 * directions, until the line of sight is blocked by a wall. The vision is
 * recomputed whenever the guard's position changes (currently never, since the
 * guard is stationary). Other code reads it via {@link #isInVision(int, int)};
 * GamePanel only colors it.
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
