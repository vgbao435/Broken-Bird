import java.util.Random;

/**
 * Poison class
 * Pure data model for the poison pickups used in level three. Six poisons are
 * planted up front at random cells of the maze, obeying three rules: a poison
 * is never placed on a wall, never on the door, and never on the cell the
 * player originally started on. Each poison is a small 10 x 10 pixel item on a
 * single grid cell.
 * <p>
 * Unlike coins, the poisons do not all appear at once. Only one poison is
 * visible on the map at a time (the "active" one). A poison becomes visible
 * only after the previous poison has been picked up: while poison 1 is still on
 * the map, poison 2 stays hidden. When the player steps onto the active
 * poison's cell it is counted as picked up, disappears, and the next poison
 * appears. Once all six have been picked up, no further poison appears.
 * <p>
 * This class has no dependency on java.awt or Swing: all coloring and timing
 * live in GamePanel.
 *
 * @author vu118
 * @version Dec 11, 2026
 */
class Poison {

    // The poison's size in pixels (20 x 20), matching the scaled coin frames
    public static final int SIZE = 20;

    // The number of poisons planted for the level
    public static final int TOTAL = 6;

    // The six pre-planted cells (parallel arrays: index i is poison i)
    private final int[] rows;
    private final int[] cols;

    // True once the player has picked up the poison at the matching index
    private final boolean[] collected;

    // Index of the poison currently shown on the map; equals TOTAL once every
    // poison has been picked up (so no poison is visible anymore).
    private int activeIndex;

    // How many poisons have been picked up so far
    private int collectedCount;

    /**
     * Plants {@link #TOTAL} poisons on distinct, random cells of the grid and
     * makes the first one visible. A poison is never placed on a wall, never on
     * the door, and never on the cell the player originally started on
     * (startRow, startCol).
     *
     * @param grid     the maze to plant poisons on
     * @param startRow the row the player started on (excluded)
     * @param startCol the column the player started on (excluded)
     */
    public Poison(Grid grid, int startRow, int startCol) {
        Random rng = new Random();
        this.rows = new int[TOTAL];
        this.cols = new int[TOTAL];
        this.collected = new boolean[TOTAL];
        this.activeIndex = 0;
        this.collectedCount = 0;

        int planted = 0;
        while (planted < TOTAL) {
            int r = rng.nextInt(grid.getRows());
            int c = rng.nextInt(grid.getCols());
            // Rule: not on a wall.
            if (grid.getCell(r, c) == Grid.WALL) {
                continue;
            }
            // Rule: not on the door.
            if (grid.getCell(r, c) == Grid.DOOR) {
                continue;
            }
            // Rule: not on the cell the player originally started on.
            if (r == startRow && c == startCol) {
                continue;
            }
            // Rule: do not plant two poisons on the same cell.
            boolean duplicate = false;
            for (int i = 0; i < planted; i++) {
                if (rows[i] == r && cols[i] == c) {
                    duplicate = true;
                    break;
                }
            }
            if (duplicate) {
                continue;
            }
            rows[planted] = r;
            cols[planted] = c;
            planted++;
        }
    }

    /**
     * Advances the sequence. If the player is standing on the currently visible
     * poison, that poison is marked picked up (it disappears and counts once)
     * and the next poison becomes visible. If the player is not on the active
     * poison, or every poison has already been picked up, this does nothing.
     *
     * @param playerRow the player's current row
     * @param playerCol the player's current column
     */
    public void update(int playerRow, int playerCol) {
        if (!isShown()) {
            return;
        }
        if (playerRow == rows[activeIndex] && playerCol == cols[activeIndex]) {
            collected[activeIndex] = true;
            collectedCount++;
            // Reveal the next poison (or none, when all six are collected).
            activeIndex++;
        }
    }

    /**
     * @return true while there is a poison currently visible on the map; false
     *         after all {@link #TOTAL} poisons have been picked up.
     */
    public boolean isShown() {
        return activeIndex < TOTAL;
    }

    /**
     * @return the row of the currently visible poison, or -1 when none is shown.
     */
    public int getRow() {
        return isShown() ? rows[activeIndex] : -1;
    }

    /**
     * @return the column of the currently visible poison, or -1 when none is
     *         shown.
     */
    public int getCol() {
        return isShown() ? cols[activeIndex] : -1;
    }

    /**
     * @return how many poisons the player has picked up so far (0 to TOTAL).
     */
    public int getCollectedCount() {
        return collectedCount;
    }

    /**
     * @return true once every planted poison has been picked up.
     */
    public boolean isAllCollected() {
        return !isShown();
    }
}
