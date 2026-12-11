import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

/**
 * Guard class
 * Pure data model for the guard (the second hunter) used in levels two and
 * three. The guard patrols by scanning its span of vision; when the player
 * enters that vision the guard remembers the player's position, turns off its
 * vision, and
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
 * @version Dec 11, 2026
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
    // its normal spot-and-chase behavior. The guard instead enters the
    // race-to-door mode described by {@link #raceToDoor}.
    private boolean stopped = false;

    // The player's position the guard last spotted; the guard walks to reach it.
    private int targetRow;
    private int targetCol;

    // Race-to-door state. Set true once the player picks up the key: from that
    // moment the guard abandons its spot-and-chase routine and walks along a
    // precomputed BFS path from its current cell to the door cell ('D'). It only
    // advances one cell each time the player presses a movement key (driven by
    // GamePanel, not by the timer). The kill-on-touch rule no longer applies
    // while racing; instead whoever reaches the door first decides the outcome.
    private boolean racing = false;

    // The BFS path the guard follows while racing, including the goal cell as
    // its last element. Empty when no path exists (door unreachable).
    private List<int[]> racePath = Collections.emptyList();

    // Index into {@link #racePath} of the cell the guard is currently on. The
    // guard has reached the door when this equals racePath.size() - 1.
    private int raceIndex = 0;

    // Facing direction: 0 = right (guard.png), 1 = left (guard2.png).
    // Up/down moves keep the last horizontal direction. Default is 1 (left).
    private int facing = 1;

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
     * @return the guard's facing direction: 0 = right, 1 = left
     */
    public int getFacing() {
        return facing;
    }

    /**
     * Switches the guard from its normal spot-and-chase routine into the
     * race-to-door mode. Called once the player takes the key: the guard stops
     * reacting to the player's position and instead computes, with a breadth-first
     * search, the shortest path from its current cell to the door cell ('D'). It
     * then only advances along that path when {@link #raceStep()} is called (once
     * per player movement key, driven by GamePanel). While racing the
     * spot-and-chase {@link #step} does nothing and the kill-on-touch rule no
     * longer applies; whoever reaches the door first decides the outcome. Calling
     * this repeatedly has no further effect.
     */
    public void stopChasing() {
        // Already racing (or already stopped): do not recompute the path.
        if (stopped) {
            return;
        }
        stopped = true;
        chasing = false;
        // Turn off the span of vision during the race.
        for (boolean[] r : vision) {
            Arrays.fill(r, false);
        }
        // Plan the shortest route to the door with BFS.
        racePath = findPathToDoor();
        raceIndex = 0;
        racing = true;
    }

    /**
     * Advances the guard one cell along its BFS race path toward the door. Called
     * once per player movement key while the guard is racing. When the path is
     * already at the door (or no path exists) this does nothing, so the guard
     * stays put. Repeated calls move it closer to (and finally onto) the door.
     */
    public void raceStep() {
        if (!racing || raceIndex >= racePath.size() - 1) {
            return;
        }
        raceIndex++;
        int[] cell = racePath.get(raceIndex);
        int prevRow = row;
        int prevCol = col;
        row = cell[0];
        col = cell[1];
        // Update facing based on horizontal movement (up/down keeps last facing)
        if (col < prevCol) {
            facing = 1;
        } else if (col > prevCol) {
            facing = 0;
        }
    }

    /**
     * @return true while the guard is in the race-to-door mode (after the player
     *         took the key)
     */
    public boolean isRacing() {
        return racing;
    }

    /**
     * @return true once the racing guard has walked onto the door cell, which is
     *         the lose condition when the player has not reached it first
     */
    public boolean atDoor() {
        return racing && raceIndex == racePath.size() - 1;
    }

    /**
     * Runs a breadth-first search over open cells from the guard's current
     * position to the door cell ('D') and returns the shortest path, including
     * the door as the final element. Walls block movement; out-of-range cells are
     * treated as walls so the closed maze keeps the search inside it. If no path
     * exists (or there is no door) an empty list is returned.
     *
     * @return the list of [row, col] cells from the guard's start to the door,
     *         or an empty list when unreachable
     */
    private List<int[]> findPathToDoor() {
        int rows = grid.getRows();
        int cols = grid.getCols();
        int[][] prev = new int[rows][cols];
        boolean[][] seen = new boolean[rows][cols];
        for (int[] r : prev) {
            Arrays.fill(r, -1);
        }
        // Locate the door cell.
        int doorRow = -1;
        int doorCol = -1;
        outer: for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (grid.getCell(r, c) == Grid.DOOR) {
                    doorRow = r;
                    doorCol = c;
                    break outer;
                }
            }
        }
        if (doorRow < 0) {
            return Collections.emptyList();
        }
        Queue<int[]> queue = new ArrayDeque<>();
        queue.add(new int[] { row, col });
        seen[row][col] = true;
        int[][] dirs = { { -1, 0 }, { 1, 0 }, { 0, -1 }, { 0, 1 } };
        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            if (cur[0] == doorRow && cur[1] == doorCol) {
                break;
            }
            for (int[] d : dirs) {
                int nr = cur[0] + d[0];
                int nc = cur[1] + d[1];
                if (nr < 0 || nr >= rows || nc < 0 || nc >= cols) {
                    continue;
                }
                if (seen[nr][nc] || grid.getCell(nr, nc) == Grid.WALL) {
                    continue;
                }
                seen[nr][nc] = true;
                prev[nr][nc] = cur[0] * cols + cur[1];
                queue.add(new int[] { nr, nc });
            }
        }
        // Door never reached.
        if (!seen[doorRow][doorCol]) {
            return Collections.emptyList();
        }
        // Reconstruct the path from the door back to the guard's start.
        List<int[]> path = new ArrayList<>();
        int cr = doorRow;
        int cc = doorCol;
        while (cr != row || cc != col) {
            path.add(new int[] { cr, cc });
            int p = prev[cr][cc];
            cr = p / cols;
            cc = p % cols;
        }
        path.add(new int[] { row, col });
        Collections.reverse(path);
        return path;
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
        int prevRow = row;
        int prevCol = col;
        if (dr != 0 && !isBlocked(row + dr, col)) {
            row += dr;
        } else if (dc != 0 && !isBlocked(row, col + dc)) {
            col += dc;
        }
        // Update facing based on horizontal movement (up/down keeps last facing)
        if (col < prevCol) {
            facing = 1;
        } else if (col > prevCol) {
            facing = 0;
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
