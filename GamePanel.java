import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;

/**
 * GamePanel class
 * A class that extends JPanel
 * Constructor sets background color, initializes the sprite array, and starts
 * an animation timer
 *
 * @author vu118
 * @version Dec 8, 2026
 */

class GamePanel extends JPanel {
    // Pixel size of a single grid cell
    public static final int CELL_SIZE = 40;

    // Milliseconds between each wanderer step (controls its walking pace)
    private static final int WANDERER_STEP_DELAY = 250;

    // Milliseconds between each bullet step (one cell of travel per step)
    private static final int BULLET_STEP_DELAY = 120;

    // Milliseconds between each attempt by the wanderer to fire. The wanderer
    // still enforces its own minimum 5s interval between real shots.
    private static final int FIRE_CHECK_DELAY = 200;

    // Placeholder colors for each kind of cell
    private static final Color WALL_COLOR = Color.decode("#3a3a3a");
    private static final Color FLOOR_COLOR = Color.decode("#8a7a5c");
    private static final Color PLAYER_COLOR = Color.decode("#2ecc71");
    private static final Color WANDERER_COLOR = Color.decode("#e67e22");
    private static final Color GUARD_COLOR = Color.decode("#e74c3c");
    private static final Color DOOR_COLOR = Color.decode("#f1c40f");
    // Color for a floor cell currently inside the wanderer's span of vision
    private static final Color VISION_COLOR = Color.decode("#5c7a8a");
    // Color for a bullet
    private static final Color BULLET_COLOR = Color.decode("#ecf0f1");

    // A list that contains the sprites to be animated
    private final ArrayList<Sprite> sprites;

    // The maze grid drawn behind the sprites
    private final Grid grid;

    // The player moving on the grid
    private final Player player;

    // The wanderer moving on the grid
    private final Wanderer wanderer;

    // The live bullets currently traveling across the grid
    private final ArrayList<Bullet> bullets;

    // Pixel size of the player cell (smaller than a grid cell)
    private static final int PLAYER_SIZE = 30;

    public GamePanel(Color color) {
        sprites = new ArrayList<>();
        grid = new Grid();
        player = new Player(grid);
        wanderer = new Wanderer(grid);
        bullets = new ArrayList<>();
        setFocusable(true);
        setBackground(color);
        setPreferredSize(new Dimension(grid.getCols() * CELL_SIZE,
                grid.getRows() * CELL_SIZE));

        // Route arrow-key presses to the player's move methods
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKey(e.getKeyCode());
            }
        });

        // Sets a basic time that calls repaint on a set interval
        new Timer(64, e -> {
            repaint();
        }).start();

        // Moves the wanderer on its own pace, independent of the player's input.
        // A slower interval keeps it from racing across the maze every frame.
        new Timer(WANDERER_STEP_DELAY, e -> {
            wanderer.step();
            checkTouch();
        }).start();

        // The wanderer periodically tries to fire at the player when the player
        // is inside its span of vision (subject to its own 5s minimum interval).
        new Timer(FIRE_CHECK_DELAY, e -> {
            Bullet b = wanderer.maybeFire(player.getRow(), player.getCol());
            if (b != null) {
                bullets.add(b);
            }
        }).start();

        // Advances every bullet one cell per tick (delay = BULLET_STEP_DELAY),
        // then removes bullets that touched a wall or hit the player.
        new Timer(BULLET_STEP_DELAY, e -> {
            for (Bullet b : bullets) {
                b.step();
                if (b.isAlive() && b.getRow() == player.getRow()
                        && b.getCol() == player.getCol()) {
                    player.hitByBullet();
                    b.kill();
                    checkLose();
                }
            }
            bullets.removeIf(b -> !b.isAlive());
        }).start();
    }

    // If the player is standing on the same cell as the wanderer, the touch
    // instantly drops the player's health to 0.
    private void checkTouch() {
        if (player.getRow() == wanderer.getRow()
                && player.getCol() == wanderer.getCol()) {
            player.touchWanderer();
            checkLose();
        }
    }

    // Lose condition: the player loses when health reaches 0, so stop the whole
    // program (the active Swing timers keep the JVM alive, hence System.exit).
    private void checkLose() {
        if (player.getHealth() <= 0) {
            System.exit(0);
        }
    }

    // Translates an arrow key code into the matching player move
    private void handleKey(int keyCode) {
        switch (keyCode) {
            case KeyEvent.VK_UP:
                player.moveUp();
                break;
            case KeyEvent.VK_DOWN:
                player.moveDown();
                break;
            case KeyEvent.VK_LEFT:
                player.moveLeft();
                break;
            case KeyEvent.VK_RIGHT:
                player.moveRight();
                break;
            default:
                break;
        }
        checkTouch();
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
        // Draw bullets, then the wanderer and player on top of everything
        drawBullets((Graphics2D) g);
        drawWanderer((Graphics2D) g);
        drawPlayer((Graphics2D) g);
    }

    // Draws each live bullet as a 6x6 square centered within its grid cell
    private void drawBullets(Graphics2D g) {
        int offset = (CELL_SIZE - Bullet.SIZE) / 2;
        g.setColor(BULLET_COLOR);
        for (Bullet b : bullets) {
            int px = b.getCol() * CELL_SIZE + offset;
            int py = b.getRow() * CELL_SIZE + offset;
            g.fillRect(px, py, Bullet.SIZE, Bullet.SIZE);
        }
    }

    // Draws the player as a 30x30 square centered within its grid cell
    private void drawPlayer(Graphics2D g) {
        int offset = (CELL_SIZE - PLAYER_SIZE) / 2;
        int px = player.getCol() * CELL_SIZE + offset;
        int py = player.getRow() * CELL_SIZE + offset;
        g.setColor(PLAYER_COLOR);
        g.fillRect(px, py, PLAYER_SIZE, PLAYER_SIZE);
    }

    // Draws the wanderer as a 30x30 square centered within its grid cell
    private void drawWanderer(Graphics2D g) {
        int offset = (CELL_SIZE - PLAYER_SIZE) / 2;
        int px = wanderer.getCol() * CELL_SIZE + offset;
        int py = wanderer.getRow() * CELL_SIZE + offset;
        g.setColor(WANDERER_COLOR);
        g.fillRect(px, py, PLAYER_SIZE, PLAYER_SIZE);
    }

    // Draws every cell of the grid as a solid placeholder colored square. Floor
    // cells inside the wanderer's span of vision are tinted with VISION_COLOR so
    // the visible cross is shown on the map.
    private void drawGrid(Graphics2D g) {
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                if (grid.getCell(r, c) == Grid.FLOOR && wanderer.isInVision(r, c)) {
                    g.setColor(VISION_COLOR);
                } else {
                    g.setColor(colorFor(grid.getCell(r, c)));
                }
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
