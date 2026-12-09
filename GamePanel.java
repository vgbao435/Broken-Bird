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
    // Color for a coin
    private static final Color COIN_COLOR = Color.decode("#f5c542");
    // Number of coins to plant for the level-one win condition
    private static final int COIN_COUNT = 5;

    // Pixel width reserved to the right of the maze for the HUD (health bar and
    // bullet revival bar). The maze itself still draws from x = 0, so the grid's
    // pixel math is untouched.
    private static final int HUD_WIDTH = 220;
    // Inner padding of the HUD panel and the geometry of its progress bars
    private static final int HUD_PAD = 16;
    private static final int BAR_HEIGHT = 18;
    private static final int BAR_GAP = 40;
    // HUD colors
    private static final Color HUD_BG_COLOR = Color.decode("#1e1e24");
    private static final Color HUD_TEXT_COLOR = Color.decode("#ecf0f1");
    private static final Color HUD_TRACK_COLOR = Color.decode("#4a4a52");
    private static final Color HEALTH_COLOR = Color.decode("#2ecc71");
    private static final Color REVIVAL_COLOR = Color.decode("#3498db");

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

    // The planted coins for the level-one win condition (collect all to win)
    private final ArrayList<Coin> coins;

    // Pixel size of the player cell (smaller than a grid cell)
    private static final int PLAYER_SIZE = 30;

    public GamePanel(Color color) {
        sprites = new ArrayList<>();
        grid = new Grid();
        player = new Player(grid);
        wanderer = new Wanderer(grid);
        bullets = new ArrayList<>();
        // Plant 5 coins at random cells (never on a wall, never on the cell the
        // player originally started on) for the level-one win condition.
        coins = Coin.plant(grid, player.getStartRow(), player.getStartCol(),
                COIN_COUNT);
        setFocusable(true);
        setBackground(color);
        setPreferredSize(new Dimension(grid.getCols() * CELL_SIZE + HUD_WIDTH,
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

    // Win condition: the player collects a coin by stepping onto its cell. A
    // coin disappears once picked up and counts only once (collect() flips a
    // flag), so re-entering the same cell does not double-count. When every
    // planted coin has been collected the player wins and the program ends.
    private void checkCoins() {
        int remaining = 0;
        for (Coin coin : coins) {
            if (!coin.isCollected() && coin.getRow() == player.getRow()
                    && coin.getCol() == player.getCol()) {
                coin.collect();
            }
            if (!coin.isCollected()) {
                remaining++;
            }
        }
        if (remaining == 0) {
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
        checkCoins();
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
        // Draw bullets and uncollected coins, then the wanderer and player on
        // top of everything
        drawBullets((Graphics2D) g);
        drawCoins((Graphics2D) g);
        drawWanderer((Graphics2D) g);
        drawPlayer((Graphics2D) g);
        // Draw the HUD (health bar + bullet revival bar) in the right panel
        drawHud((Graphics2D) g);
    }

    // Draws the right-hand HUD: a health progress bar and a bullet revival
    // countdown bar. Both read live from the model, so the 64ms repaint timer
    // keeps them refreshed (the revival value is shown to 0.1s precision).
    private void drawHud(Graphics2D g) {
        int x0 = grid.getCols() * CELL_SIZE;
        int hudH = grid.getRows() * CELL_SIZE;
        // Background panel to the right of the maze
        g.setColor(HUD_BG_COLOR);
        g.fillRect(x0, 0, HUD_WIDTH, hudH);

        int barX = x0 + HUD_PAD;
        int barW = HUD_WIDTH - 2 * HUD_PAD;
        int y = HUD_PAD + 18;
        g.setColor(HUD_TEXT_COLOR);
        g.setFont(getFont().deriveFont(Font.BOLD, 14f));

        // Health bar: filled in proportion to current health (out of 100)
        int health = player.getHealth();
        g.drawString("Health " + health + "/100", barX, y);
        y += 14;
        drawBar(g, barX, y, barW, BAR_HEIGHT, health / 100.0, HEALTH_COLOR);
        y += BAR_HEIGHT + BAR_GAP;

        // Bullet revival bar: full (5/5) right after a shot, counting down to 0
        long total = wanderer.getFireIntervalMs();
        long remaining = wanderer.getBulletCooldownMs();
        double frac = total > 0 ? (double) remaining / total : 0.0;
        String label = String.format("Bullet revival %.1f/%.1f s",
                remaining / 1000.0, total / 1000.0);
        g.setColor(HUD_TEXT_COLOR);
        g.drawString(label, barX, y);
        y += 14;
        drawBar(g, barX, y, barW, BAR_HEIGHT, frac, REVIVAL_COLOR);
    }

    // Draws a rounded progress bar: a track filled by fillColor up to a fraction
    // (clamped to [0,1]) of its width.
    private void drawBar(Graphics2D g, int x, int y, int w, int h,
            double frac, Color fillColor) {
        g.setColor(HUD_TRACK_COLOR);
        g.fillRoundRect(x, y, w, h, 6, 6);
        double clamped = Math.max(0.0, Math.min(1.0, frac));
        int fillW = (int) Math.round(w * clamped);
        g.setColor(fillColor);
        g.fillRoundRect(x, y, fillW, h, 6, 6);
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

    // Draws each uncollected coin as a 10x10 square centered within its grid
    // cell. Collected coins are skipped, so they disappear once picked up.
    private void drawCoins(Graphics2D g) {
        int offset = (CELL_SIZE - Coin.SIZE) / 2;
        g.setColor(COIN_COLOR);
        for (Coin coin : coins) {
            if (coin.isCollected()) {
                continue;
            }
            int px = coin.getCol() * CELL_SIZE + offset;
            int py = coin.getRow() * CELL_SIZE + offset;
            g.fillRect(px, py, Coin.SIZE, Coin.SIZE);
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
