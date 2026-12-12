import java.util.ArrayList;
import java.util.Random;

/**
 * Coin class
 * Pure data model for a collectible coin. A coin is a small 10 x 10 pixel item
 * planted on a single grid cell. Coins are placed at random at the start of a
 * level, obeying two rules: a coin is never placed on the cell the player
 * originally started on, and a coin is never placed on a wall. A coin is
 * collected when the player steps onto its cell; once collected it disappears
 * and counts only once. This class has no dependency on java.awt or Swing: all
 * coloring and timing live in GamePanel.
 *
 * @author vu118
 * @version Dec 11, 2026
 */
class Coin {

    // The coin's size in pixels (20 x 20), matching the scaled coin frames
    public static final int SIZE = 20;

    // The coin's grid coordinates
    private final int row;
    private final int col;

    // False once the player has collected this coin (so it counts only once)
    private boolean collected;

    /**
     * Creates a coin at the given cell.
     *
     * @param row the row the coin sits on
     * @param col the column the coin sits on
     */
    public Coin(int row, int col) {
        this.row = row;
        this.col = col;
        this.collected = false;
    }

    /**
     * @return the coin's row on the grid
     */
    public int getRow() {
        return row;
    }

    /**
     * @return the coin's column on the grid
     */
    public int getCol() {
        return col;
    }

    /**
     * @return true while the coin has not yet been picked up
     */
    public boolean isCollected() {
        return collected;
    }

    /**
     * Marks the coin as collected so it disappears and can no longer count.
     * Calling this repeatedly has no further effect, guaranteeing the coin is
     * only ever counted once.
     */
    public void collect() {
        collected = true;
    }

    /**
     * Plants the given number of coins on distinct, random cells of the grid.
     * A coin is never placed on a wall cell, never on the door cell, and never
     * on the cell the player originally started on (startRow, startCol).
     *
     * @param grid     the maze to plant coins on
     * @param startRow the row the player started on (excluded)
     * @param startCol the column the player started on (excluded)
     * @param count    how many coins to plant
     * @return a list of freshly planted, uncollected coins
     */
    public static ArrayList<Coin> plant(Grid grid, int startRow, int startCol,
            int count) {
        Random rng = new Random();
        ArrayList<Coin> coins = new ArrayList<>();
        while (coins.size() < count) {
            int r = rng.nextInt(grid.getRows());
            int c = rng.nextInt(grid.getCols());
            // Rule: not on a wall, not on the door, and not on the player's
            // original cell.
            if (grid.getCell(r, c) == Grid.WALL) {
                continue;
            }
            if (grid.getCell(r, c) == Grid.DOOR) {
                continue;
            }
            if (r == startRow && c == startCol) {
                continue;
            }
            // Avoid planting two coins on the same cell.
            boolean duplicate = false;
            for (Coin existing : coins) {
                if (existing.getRow() == r && existing.getCol() == c) {
                    duplicate = true;
                    break;
                }
            }
            if (duplicate) {
                continue;
            }
            coins.add(new Coin(r, c));
        }
        return coins;
    }
}
