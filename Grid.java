/**
 * Grid class
 * Pure data model for the maze map. Holds a 2D grid of characters and reports
 * its dimensions and cell contents. It has no dependency on java.awt or Swing:
 * all drawing and coloring is handled elsewhere (in GamePanel).
 * <p>
 * Cell meanings: '#' wall, '.' floor, 'P' player start, 'W' wanderer start,
 * 'G' guard start, 'D' door.
 * <p>
 * Each level ships its own map template. Level one uses the wanderer map (the
 * guard cell is a plain floor there, since only the first hunter appears);
 * level two and beyond use the guard map. The chosen template is deep-copied
 * into a fresh working array on construction so that converting the 'P'/'W'/'G'
 * start markers to floor never corrupts the template for the next rebuild.
 *
 * @author vu118
 * @version Dec 9, 2026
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

    // Level one map: the first hunter (wanderer) roams here. The guard cell is a
    // plain floor because the guard is not used until level two.
    private static final char[][] LEVEL_1 = {
            "##########".toCharArray(),
            "#P.......#".toCharArray(),
            "#.###.#..#".toCharArray(),
            "#...#.#..#".toCharArray(),
            "#...#.#..#".toCharArray(),
            "#.......##".toCharArray(),
            "#.####...#".toCharArray(),
            "#....#.###".toCharArray(),
            "#..#.#..W#".toCharArray(),
            "#..#.###.D".toCharArray(),
            "#..#.....#".toCharArray(),
            "#..#.#.#.#".toCharArray(),
            "##...#...#".toCharArray(),
            "##########".toCharArray()
    };

    // Level two map: the second hunter (guard) stands here and the door leads to
    // the exit. There is no wanderer in this maze.
    private static final char[][] LEVEL_2 = {
            "##########".toCharArray(),
            "#P.......#".toCharArray(),
            "#.###.#..#".toCharArray(),
            "#...#.#..#".toCharArray(),
            "#...#.#..#".toCharArray(),
            "#.......##".toCharArray(),
            "#.####...#".toCharArray(),
            "#....#...#".toCharArray(),
            "#..#.#...#".toCharArray(),
            "#..#.###GD".toCharArray(),
            "#..#.....#".toCharArray(),
            "#..#.#.#.#".toCharArray(),
            "##...#...#".toCharArray(),
            "##########".toCharArray()
    };

    // Level three map: a larger maze with both hunters and the poison mechanic.
    private static final char[][] LEVEL_3 = {
            "######################".toCharArray(),
            "#P.....####.....###..#".toCharArray(),
            "#......####..........#".toCharArray(),
            "#.####..##....######.#".toCharArray(),
            "#.###...##......####.#".toCharArray(),
            "#.##..........#.#....#".toCharArray(),
            "#.##..........#......#".toCharArray(),
            "#.......#######......#".toCharArray(),
            "###.##..#.......#.##.#".toCharArray(),
            "###.##..#....##...##.#".toCharArray(),
            "###.##......###...##.#".toCharArray(),
            "###..#####.####.####.#".toCharArray(),
            "###..#####..###.####.#".toCharArray(),
            "###.....#...###...##.#".toCharArray(),
            "###.###.#.#.###...##.#".toCharArray(),
            "###.###...#.......##W#".toCharArray(),
            "###......##....##.##GD".toCharArray(),
            "###.....##..#..##.##.#".toCharArray(),
            "###.##..##....###.##.#".toCharArray(),
            "#...##.##########.##.#".toCharArray(),
            "#......##########....#".toCharArray(),
            "######################".toCharArray()
    };

    // The working cells for this grid, a fresh copy of the chosen template
    private final char[][] cells;

    /**
     * Builds the maze for the given level by deep-copying that level's template.
     *
     * @param level the level number (1 uses the wanderer map, 2 and above use the
     *              guard map)
     */
    public Grid(int level) {
        char[][] template = switch (level) {
            case 1 -> LEVEL_1;
            case 2 -> LEVEL_2;
            default -> LEVEL_3;
        };
        this.cells = new char[template.length][];
        for (int r = 0; r < template.length; r++) {
            this.cells[r] = template[r].clone();
        }
    }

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
