/**
 * Grid class
 * Pure data model for the maze map. Holds a 2D grid of characters and reports
 * its dimensions and cell contents. It has no dependency on java.awt or Swing:
 * all drawing and coloring is handled elsewhere (in GamePanel).
 * <p>
 * Cell meanings: '#' wall, '.' floor, 'P' player start, 'W' wanderer start,
 * 'G' guard start, 'D' door. P, W, G, D do not have behavior yet.
 *
 * @author vu118
 * @version Dec 8, 2026
 */
class Grid {

    // Wall character
    public static final char WALL = '#';
    // Floor character
    public static final char FLOOR = '.';
    // Player start character
    public static final char PLAYER = 'P';
    // Wanderer start character
    public static final char WANDERER = 'W';
    // Guard start character
    public static final char GUARD = 'G';
    // Door character
    public static final char DOOR = 'D';

    // The maze layout: 14 rows, 10 columns
    private final char[][] cells = {
            "##########".toCharArray(),
            "#P.......#".toCharArray(),
            "#.###.#..#".toCharArray(),
            "#...#.#..#".toCharArray(),
            "#...#.#..#".toCharArray(),
            "#.......##".toCharArray(),
            "#.####...#".toCharArray(),
            "#....#.###".toCharArray(),
            "#..#.#..W#".toCharArray(),
            "#..#.###GD".toCharArray(),
            "#..#.....#".toCharArray(),
            "#..#.#.#.#".toCharArray(),
            "##...#...#".toCharArray(),
            "##########".toCharArray()
    };

    /**
     * @return the number of rows in the grid
     */
    public int getRows() {
        return cells.length;
    }

    /**
     * @return the number of columns in the grid
     */
    public int getCols() {
        return cells[0].length;
    }

    /**
     * @param row the row index
     * @param col the column index
     * @return the character stored at the given cell
     */
    public char getCell(int row, int col) {
        return cells[row][col];
    }

    /**
     * @param row   the row index
     * @param col   the column index
     * @param value the character to store at the given cell
     */
    public void setCell(int row, int col, char value) {
        cells[row][col] = value;
    }
}
