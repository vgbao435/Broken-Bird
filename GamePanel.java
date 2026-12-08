import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

/**
 * GamePanel class
 * A class that extends JPanel
 * Constructor sets background color, initializes the sprite array, and starts
 * an animation timer
 *
 * @author Purdue CS
 * @version April 10, 2026
 */

class GamePanel extends JPanel {
    // Pixel size of a single grid cell
    public static final int CELL_SIZE = 40;

    // Placeholder colors for each kind of cell
    private static final Color WALL_COLOR = Color.decode("#3a3a3a");
    private static final Color FLOOR_COLOR = Color.decode("#8a7a5c");
    private static final Color PLAYER_COLOR = Color.decode("#2ecc71");
    private static final Color WANDERER_COLOR = Color.decode("#e67e22");
    private static final Color GUARD_COLOR = Color.decode("#e74c3c");
    private static final Color DOOR_COLOR = Color.decode("#f1c40f");

    // A list that contains the sprites to be animated
    private final ArrayList<Sprite> sprites;

    // The maze grid drawn behind the sprites
    private final Grid grid;

    public GamePanel(Color color) {
        sprites = new ArrayList<>();
        grid = new Grid();
        setFocusable(true);
        setBackground(color);
        setPreferredSize(new Dimension(grid.getCols() * CELL_SIZE,
                grid.getRows() * CELL_SIZE));

        // Sets a basic time that calls repaint on a set interval
        new Timer(64, e -> {
            repaint();
        }).start();
    }

    // Method to add sprites to the game panel
    public void addSprite(Sprite s) {
        this.sprites.add(s);
    }

    // Method that loops through all sprites and draws them every time repaint is
    // called by the timer
    protected void paintComponent(Graphics g) {
        // This super call is required!
        super.paintComponent(g);
        // Draw the grid of placeholder colored cells first, so sprites render on top
        drawGrid((Graphics2D) g);
        // Loop through sprites and call draw on each
        for (Sprite s : sprites) {
            s.draw((Graphics2D) g, s.getX(), s.getY(), getWidth(), getHeight());
        }
    }

    // Draws every cell of the grid as a solid placeholder colored square
    private void drawGrid(Graphics2D g) {
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                g.setColor(colorFor(grid.getCell(r, c)));
                g.fillRect(c * CELL_SIZE, r * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }
        }
    }

    // Maps a cell character to its placeholder color
    private Color colorFor(char cell) {
        switch (cell) {
            case Grid.WALL:
                return WALL_COLOR;
            case Grid.PLAYER:
                return PLAYER_COLOR;
            case Grid.WANDERER:
                return WANDERER_COLOR;
            case Grid.GUARD:
                return GUARD_COLOR;
            case Grid.DOOR:
                return DOOR_COLOR;
            default:
                return FLOOR_COLOR;
        }
    }

}
