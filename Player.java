/**
 * Player class
 * Pure data model for the player sprite. Tracks the player's current cell
 * (row, col) on the Grid and exposes movement behavior. It has no dependency
 * on java.awt or Swing: all coloring and key interaction live in GamePanel.
 * <p>
 * The player moves one cell at a time in a given direction, but a move into a
 * wall cell ('#') is simply ignored (no crash, no error). The starting position
 * is the cell marked 'P' in the grid; that cell is converted to floor ('.') so
 * the player start no longer occupies a special map character.
 *
 * @author vu118
 * @version Dec 11, 2026
 */
class Player {

    // The maze the player moves on (used for wall lookups)
    private final Grid grid;

    // The player's current grid coordinates
    private int row;
    private int col;

    // The cell the player originally started on (the 'P' cell), remembered so
    // that coins are never planted there.
    private final int startRow;
    private final int startCol;

    // The player's health as a percentage (100 = full, 0 = down)
    private int health = 100;

    // True once the player has taken the key. Taking the key opens the exit and
    // (coordinated in GamePanel) stops the guard from chasing.
    private boolean hasKey = false;

    // Facing direction: 0 = right (bird.png), 1 = left (bird2.png).
    // Up/down moves keep the last horizontal direction. Default is 0 (right).
    private int facing = 0;

    // True once the player has collected all 6 poisons (level three). This lets
    // the player kill the wanderer by touch instead of dying, and starts the
    // race-to-door with the guard.
    private boolean hasPoison = false;

    /**
     * Creates a player on the given grid, locating the 'P' start cell and
     * converting it to floor.
     *
     * @param grid the maze grid the player inhabits
     */
    public Player(Grid grid) {
        this.grid = grid;
        this.row = 0;
        this.col = 0;
        // Find the 'P' start cell and turn it into floor
        outer: for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                if (grid.getCell(r, c) == Grid.PLAYER) {
                    this.row = r;
                    this.col = c;
                    grid.setCell(r, c, Grid.FLOOR);
                    break outer;
                }
            }
        }
        this.startRow = this.row;
        this.startCol = this.col;
    }

    /**
     * @return the row the player originally started on (the 'P' cell)
     */
    public int getStartRow() {
        return startRow;
    }

    /**
     * @return the column the player originally started on (the 'P' cell)
     */
    public int getStartCol() {
        return startCol;
    }

    /**
     * Moves the player up one cell unless blocked by a wall.
     */
    public void moveUp() {
        move(row - 1, col);
    }

    /**
     * Moves the player down one cell unless blocked by a wall.
     */
    public void moveDown() {
        move(row + 1, col);
    }

    /**
     * Moves the player left one cell unless blocked by a wall.
     */
    public void moveLeft() {
        facing = 1;
        move(row, col - 1);
    }

    /**
     * Moves the player right one cell unless blocked by a wall.
     */
    public void moveRight() {
        facing = 0;
        move(row, col + 1);
    }

    /**
     * Attempts to move the player to the given cell. If that cell is a wall,
     * the move is ignored and the player stays put.
     *
     * @param newRow the destination row
     * @param newCol the destination column
     */
    private void move(int newRow, int newCol) {
        // Bounds guard: the maze is fully walled, so this only protects against
        // an out-of-range map; never crash on a blocked move.
        if (newRow < 0 || newRow >= grid.getRows()
                || newCol < 0 || newCol >= grid.getCols()) {
            return;
        }
        if (grid.getCell(newRow, newCol) == Grid.WALL) {
            return;
        }
        this.row = newRow;
        this.col = newCol;
    }

    /**
     * @return the player's current row on the grid
     */
    public int getRow() {
        return row;
    }

    /**
     * @return the player's current column on the grid
     */
    public int getCol() {
        return col;
    }

    /**
     * @return the player's facing direction: 0 = right, 1 = left
     */
    public int getFacing() {
        return facing;
    }

    /**
     * @return the player's current health as a percentage (100 to 0)
     */
    public int getHealth() {
        return health;
    }

    /**
     * Applies the damage of a bullet hit: health drops by 10 percentage
     * points, never below 0.
     */
    public void hitByBullet() {
        health = Math.max(0, health - 10);
    }

    /**
     * Applies the damage of touching the wanderer while moving: health
     * immediately drops to 0.
     */
    public void touchWanderer() {
        health = 0;
    }

    /**
     * Applies the damage of touching the guard while moving: health
     * immediately drops to 0.
     */
    public void touchGuard() {
        health = 0;
    }

    /**
     * Picks up the key: marks the player as holding it. GamePanel calls this the
     * moment the player steps onto the key's cell, which is also the cue to stop
     * the guard from chasing. Calling it repeatedly has no further effect.
     */
    public void takeKey() {
        hasKey = true;
    }

    /**
     * @return true if the player has already taken the key
     */
    public boolean hasKey() {
        return hasKey;
    }

    /**
     * Marks the player as poisoned (level three): after collecting all 6 poisons
     * the player can kill the wanderer by touch instead of dying to it. Calling
     * it repeatedly has no further effect.
     */
    public void takePoison() {
        hasPoison = true;
    }

    /**
     * @return true if the player has collected all the poisons
     */
    public boolean hasPoison() {
        return hasPoison;
    }
}
