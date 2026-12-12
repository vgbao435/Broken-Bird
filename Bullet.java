/**
 * Bullet class
 * Pure data model for a bullet fired by the wanderer. A bullet is a small
 * 6 x 6 pixel projectile that travels in a straight line across the grid, one
 * cell per step, until it touches a wall, at which point it disappears. A
 * bullet is only ever fired toward a cell inside the wanderer's span of
 * vision, so it always moves purely horizontally or purely vertically. It has
 * no dependency on java.awt or Swing: all coloring and timing (including the
 * delay between steps) live in GamePanel.
 *
 * @author vu118
 * @version Dec 12, 2026
 */
class Bullet {

    // The bullet's size in pixels (6 x 6 for now)
    public static final int SIZE = 6;

    // The maze the bullet flies across (used for wall lookups)
    private final Grid grid;

    // The bullet's current grid coordinates
    private int row;
    private int col;

    // The bullet's constant travel direction (row delta, column delta)
    private final int dr;
    private final int dc;

    // False once the bullet has touched a wall or left the map
    private boolean alive;

    /**
     * Creates a bullet at the given cell traveling in the given direction.
     *
     * @param grid the maze the bullet flies across
     * @param row  the starting row
     * @param col  the starting column
     * @param dr   the row delta per step (-1, 0, or 1)
     * @param dc   the column delta per step (-1, 0, or 1)
     */
    public Bullet(Grid grid, int row, int col, int dr, int dc) {
        this.grid = grid;
        this.row = row;
        this.col = col;
        this.dr = dr;
        this.dc = dc;
        this.alive = true;
    }

    /**
     * Advances the bullet one cell in its direction. If the cell ahead is a
     * wall or off the map, the bullet touches the wall and disappears. The
     * pace of these steps (the delay between each one) is owned by GamePanel.
     */
    public void step() {
        if (!alive) {
            return;
        }
        int nextRow = row + dr;
        int nextCol = col + dc;
        if (nextRow < 0 || nextRow >= grid.getRows()
                || nextCol < 0 || nextCol >= grid.getCols()
                || grid.getCell(nextRow, nextCol) == Grid.WALL) {
            alive = false;
            return;
        }
        row = nextRow;
        col = nextCol;
    }

    /**
     * @return the bullet's current row on the grid
     */
    public int getRow() {
        return row;
    }

    /**
     * @return the bullet's current column on the grid
     */
    public int getCol() {
        return col;
    }

    /**
     * @return true while the bullet has not touched a wall
     */
    public boolean isAlive() {
        return alive;
    }

    /**
     * Marks the bullet as gone, used when it hits the player. A bullet also
     * disappears on its own when it touches a wall during {@link #step()}.
     */
    public void kill() {
        alive = false;
    }

    /**
     * @return the bullet's row delta per step (-1, 0, or 1)
     */
    public int getDr() {
        return dr;
    }

    /**
     * @return the bullet's column delta per step (-1, 0, or 1)
     */
    public int getDc() {
        return dc;
    }
}
