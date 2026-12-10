import java.util.Random;

/**
 * Key class
 * Pure data model for the key pickup used in level two. The key is planted on a
 * single grid cell at the start of the level and is collected when the player
 * steps onto it; once collected it disappears. The placement follows four
 * rules:
 * the key is never on a wall, never on the door, never on the cell the guard
 * stands on, and never inside the top-left quarter of the map (rows in the
 * upper
 * half and columns in the left half). Taking the key is what later stops the
 * guard from chasing; the coordination lives in GamePanel. This class has no
 * dependency on java.awt or Swing: all coloring lives in GamePanel.
 *
 * @author vu118
 * @version Dec 9, 2026
 */
class Key {

    // The key's size in pixels (10 x 10), drawn like a coin
    public static final int SIZE = 10;

    // The key's grid coordinates
    private final int row;
    private final int col;

    // False once the player has picked up this key (so it counts only once)
    private boolean taken;

    /**
     * Creates a key at the given cell.
     *
     * @param row the row the key sits on
     * @param col the column the key sits on
     */
    public Key(int row, int col) {
        this.row = row;
        this.col = col;
        this.taken = false;
    }

    /**
     * @return the key's row on the grid
     */
    public int getRow() {
        return row;
    }

    /**
     * @return the key's column on the grid
     */
    public int getCol() {
        return col;
    }

    /**
     * @return true while the key has not yet been picked up
     */
    public boolean isTaken() {
        return taken;
    }

    /**
     * Marks the key as taken so it disappears and can no longer count. Calling
     * this repeatedly has no further effect, guaranteeing it is picked up once.
     */
    public void take() {
        taken = true;
    }

    /**
     * Plants the key on a random, valid cell of the grid. The chosen cell obeys
     * four rules: it is not a wall, not the door, not the cell the guard stands
     * on, and not inside the top-left quarter (a cell whose row is in the upper
     * half of the map and whose column is in the left half).
     *
     * @param grid     the maze to plant the key on
     * @param guardRow the row the guard currently stands on (excluded)
     * @param guardCol the column the guard currently stands on (excluded)
     * @return a freshly planted, un-taken key
     */
    public static Key plant(Grid grid, int guardRow, int guardCol) {
        Random rng = new Random();
        int halfRows = grid.getRows() / 2;
        int halfCols = grid.getCols() / 2;
        while (true) {
            int r = rng.nextInt(grid.getRows());
            int c = rng.nextInt(grid.getCols());
            // Rule 2: not on a wall.
            if (grid.getCell(r, c) == Grid.WALL) {
                continue;
            }
            // Rule 3: not on the door.
            if (grid.getCell(r, c) == Grid.DOOR) {
                continue;
            }
            // Rule 1: not on the cell the guard stands on.
            if (r == guardRow && c == guardCol) {
                continue;
            }
            // Rule 4: not in the top-left quarter (upper half rows, left half cols).
            if (r < halfRows && c < halfCols) {
                continue;
            }
            return new Key(r, c);
        }
    }
}
