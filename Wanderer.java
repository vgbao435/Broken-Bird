import java.util.Random;

/**
 * Wanderer class
 * Pure data model for the wanderer (monster) sprite. Tracks the wanderer's
 * current cell (row, col) on the Grid and exposes its movement behavior. It has
 * no dependency on java.awt or Swing: all coloring and timing live in
 * GamePanel.
 * <p>
 * Movement rule: the wanderer keeps walking in its current direction, one cell
 * per step, until the cell ahead is a wall. When it meets a wall it picks one
 * of
 * the four directions at random (the current direction is a valid choice) and
 * continues from there on the next step.
 * <p>
 * The starting position is the cell marked 'W' in the grid; that cell is
 * converted to floor ('.') so the start no longer occupies a special character.
 *
 * @author vu118
 * @version Dec 8, 2026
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
    }

    /**
     * Advances the wanderer by one step. It walks straight while the cell ahead
     * is open; when the cell ahead is a wall (or out of range) it first picks a
     * new random direction and then attempts the move.
     */
    public void step() {
        // If blocked ahead, choose a random direction (may include the current one)
        if (isBlocked(row + DR[dir], col + DC[dir])) {
            dir = rng.nextInt(NUM_DIRECTIONS);
        }
        // Move one cell in the current direction if it is open
        int nextRow = row + DR[dir];
        int nextCol = col + DC[dir];
        if (!isBlocked(nextRow, nextCol)) {
            row = nextRow;
            col = nextCol;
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
}
