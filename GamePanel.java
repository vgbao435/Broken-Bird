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
 * @version Dec 10, 2026
 */

class GamePanel extends JPanel {
    // Pixel size of a single grid cell
    public static final int CELL_SIZE = 36;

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
    // Color for the key
    private static final Color KEY_COLOR = Color.decode("#9b59b6");
    // Color for a poison
    private static final Color POISON_COLOR = Color.decode("#e91e63");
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

    // The Swing timers that drive the game. They are kept as fields so the panel
    // can pause them while the end-of-level dialog is open and resume them after
    // the world is rebuilt (restart or next level).
    private final ArrayList<Timer> timers = new ArrayList<>();

    // The maze grid drawn behind the sprites. Re-created on every level reset so
    // the 'P' and 'W' start cells (and the planted coins) come back fresh.
    private Grid grid;

    // The player moving on the grid
    private Player player;

    // The wanderer moving on the grid (levels one and three; null on other levels)
    private Wanderer wanderer;

    // The guard standing on the grid (levels two and three; null on other levels).
    // It spots and chases the player; once the key is taken it races to the door.
    private Guard guard;

    // The door cell's coordinates on the grid (level two only; -1 when absent).
    // Used to decide the race-to-door outcome once the key has been taken.
    private int doorRow = -1;
    private int doorCol = -1;

    // The key planted on the grid (level two only; null on other levels). Taking
    // it stops the guard from chasing.
    private Key key;

    // The live bullets currently traveling across the grid
    private ArrayList<Bullet> bullets;

    // The planted coins for the level-one win condition (collect all to win)
    private ArrayList<Coin> coins;

    // The poison sequence for level three: six poisons shown one at a time
    // (null on other levels)
    private Poison poison;

    // The level currently being played (1 = first hunter / coins). Levels 1 and 2
    // share the same maze grid, so advancing simply rebuilds the world and lets
    // the level logic grow later.
    private int currentLevel = 1;

    // True while the end-of-level dialog is open, so the win/lose check only
    // fires once even if several timers tick before the player answers.
    private boolean endDialogOpen = false;

    // Pixel size of the player cell (smaller than a grid cell)
    private static final int PLAYER_SIZE = 30;

    public GamePanel(Color color) {
        sprites = new ArrayList<>();
        // Build the first level's world (grid + player + wanderer + coins).
        buildWorld();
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

        startTimers();
    }

    // Creates a brand-new world for the current level: a fresh grid (so the 'P'
    // and 'W' start markers are present again), the player and wanderer that
    // locate themselves on it, an empty bullet list, and 5 newly planted coins.
    private void buildWorld() {
        grid = new Grid(currentLevel);
        player = new Player(grid);
        bullets = new ArrayList<>();
        coins = new ArrayList<>();
        wanderer = null;
        guard = null;
        key = null;
        poison = null;
        // Level one features the wanderer (the first hunter) plus 5 collectible
        // coins as its win condition.
        if (currentLevel == 1) {
            wanderer = new Wanderer(grid);
            // Plant 5 coins at random cells (never on a wall, never on the door,
            // never on the cell the player originally started on).
            coins = Coin.plant(grid, player.getStartRow(), player.getStartCol(),
                    COIN_COUNT);
        }
        // Level two features the guard (the second hunter). It spots and chases
        // the player until the key is taken; then it races the player to the door.
        else if (currentLevel == 2) {
            guard = new Guard(grid);
            // Plant the key on a random cell that is not a wall, the door, the
            // guard's cell, and not inside the top-left quarter of the map.
            key = Key.plant(grid, guard.getRow(), guard.getCol());
            // Locate the door cell so the race outcome can be checked.
            locateDoor();
        }
        // Level three features both hunters: the wanderer (the first hunter, with
        // its random walk, span of vision, and bullets) and the guard (the second
        // hunter, with its spot-and-chase behavior). They behave exactly as coded in
        // levels one and two. It also introduces the poison sequence: six poisons
        // planted up front but revealed one at a time (the next appears only after
        // the current one is collected).
        else if (currentLevel == 3) {
            wanderer = new Wanderer(grid);
            guard = new Guard(grid);
            poison = new Poison(grid, player.getStartRow(), player.getStartCol());
            // The door race (level three) also needs the door cell located.
            locateDoor();
        }
        endDialogOpen = false;
    }

    // Scans the grid for the door cell ('D') and remembers its coordinates in
    // doorRow/doorCol so the race-to-door outcome can be checked. Sets both to
    // -1 when the maze has no door.
    private void locateDoor() {
        doorRow = -1;
        doorCol = -1;
        outer: for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                if (grid.getCell(r, c) == Grid.DOOR) {
                    doorRow = r;
                    doorCol = c;
                    break outer;
                }
            }
        }
    }

    // Creates and starts the Swing timers that animate the game. Each timer
    // reads the current player/wanderer/bullets fields when it fires, so a
    // rebuilt world is picked up automatically after a restart.
    private void startTimers() {
        // Repaint loop
        addTimer(new Timer(64, e -> repaint()));

        // Moves the wanderer on its own pace, independent of the player's input.
        // The wanderer only exists on level one, so the timers guard against null
        // on other levels (the same timers keep running across level changes).
        addTimer(new Timer(WANDERER_STEP_DELAY, e -> {
            if (wanderer != null) {
                wanderer.step();
                checkTouch();
            }
        }));

        // Moves the guard on the same pace as the wanderer, independent of the
        // player's input, while it is scanning/chasing. The guard only exists on
        // level two, so the timer guards against null on other levels. After it
        // steps, re-check for a touch so a guard that walks onto the player drops
        // health to 0. During the race-to-door the guard's step() is a no-op (it
        // moves on player key presses instead), so the timer never advances it.
        addTimer(new Timer(WANDERER_STEP_DELAY, e -> {
            if (guard != null) {
                guard.step(player.getRow(), player.getCol());
                checkTouch();
            }
        }));

        // The wanderer periodically tries to fire at the player when the player
        // is inside its span of vision (subject to its own 5s minimum interval).
        addTimer(new Timer(FIRE_CHECK_DELAY, e -> {
            if (wanderer == null) {
                return;
            }
            Bullet b = wanderer.maybeFire(player.getRow(), player.getCol());
            if (b != null) {
                bullets.add(b);
            }
        }));

        // Advances every bullet one cell per tick, then removes bullets that
        // touched a wall or hit the player.
        addTimer(new Timer(BULLET_STEP_DELAY, e -> {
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
        }));

        // The repaint timer keeps the window alive, so closing the window must
        // exit; previously System.exit on win/lose ended the JVM, which is why
        // level 2 could never be reached. Now we only stop timers per level.
    }

    // Registers and starts a timer so it can be stopped later when the level ends.
    private void addTimer(Timer t) {
        timers.add(t);
        t.start();
    }

    // Pauses every running timer (used while the end-of-level dialog is open).
    private void stopTimers() {
        for (Timer t : timers) {
            t.stop();
        }
    }

    // Resumes every timer after the world has been rebuilt.
    private void resumeTimers() {
        for (Timer t : timers) {
            t.start();
        }
        repaint();
    }

    // If the player is standing on the same cell as a hunter, the touch instantly
    // drops the player's health to 0. Both hunters are checked because either can
    // occupy the player's cell: the wanderer (levels one and three) and the guard
    // (levels two and three). While the guard is racing to the door its
    // kill-on-touch rule is suspended; the door arrival order decides the outcome
    // instead (see checkDoorRace). A dead wanderer no longer kills anyone. The
    // exception is level three's poison rule: once the player has collected all
    // six poisons, touching the wanderer kills it instead of the player. That
    // kill is also what starts level three's race-to-door: the guard abandons its
    // spot-and-chase routine the moment the wanderer dies (see checkDoorRace).
    private void checkTouch() {
        if (wanderer != null && !wanderer.isDead()
                && player.getRow() == wanderer.getRow()
                && player.getCol() == wanderer.getCol()) {
            if (player.hasPoison()) {
                wanderer.die();
                // The wanderer is poisoned to death: this is the cue for the guard
                // to stop chasing and start the race to the door.
                if (guard != null) {
                    guard.stopChasing();
                }
            } else {
                player.touchWanderer();
                checkLose();
            }
        }
        if (guard != null && !guard.isRacing()
                && player.getRow() == guard.getRow()
                && player.getCol() == guard.getCol()) {
            player.touchGuard();
            checkLose();
        }
    }

    // Race-to-door outcome (levels two and three). After the key is taken (level
    // two) the guard
    // advances one BFS step per player key press. If the player stands on the door
    // the player wins (reaching it at the same time as the guard also counts as a
    // win); if the guard is on the door first the player loses.
    private void checkDoorRace() {
        if (guard == null || !guard.isRacing() || doorRow < 0) {
            return;
        }
        boolean playerAtDoor = player.getRow() == doorRow
                && player.getCol() == doorCol;
        if (playerAtDoor) {
            endLevel(true);
        } else if (guard.atDoor()) {
            endLevel(false);
        }
    }

    // Lose condition: the player loses when health reaches 0. Instead of exiting
    // the program (which prevented reaching later levels), pause the game and
    // ask the player whether to restart this level.
    private void checkLose() {
        if (player.getHealth() <= 0) {
            endLevel(false);
        }
    }

    // Win condition: the player collects a coin by stepping onto its cell. A
    // coin disappears once picked up and counts only once. When every planted
    // coin has been collected the player wins; pause the game and offer to
    // restart the level or continue to the next one. The coin win condition only
    // applies to level one (other levels have no planted coins), so skip it
    // elsewhere to avoid an immediate empty-collection win.
    private void checkCoins() {
        if (currentLevel != 1) {
            return;
        }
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
            endLevel(true);
        }
    }

    // Pickup condition: when the player steps onto the key's cell the key is
    // taken (it disappears from the map) and the guard switches into the
    // race-to-door mode: it stops chasing the player and instead walks the
    // shortest BFS path to the door, advancing one cell per player key press.
    // The key only exists on level two, so this is a no-op when it is absent.
    private void checkKey() {
        if (key == null || key.isTaken()) {
            return;
        }
        if (player.getRow() == key.getRow() && player.getCol() == key.getCol()) {
            key.take();
            player.takeKey();
            if (guard != null) {
                guard.stopChasing();
            }
        }
    }

    // Pickup condition (level three only): when the player steps onto the
    // currently visible poison, it is counted as picked up and the next poison
    // appears. Only one poison is ever on the map at a time, and once all six
    // are collected none appears. The poison is null on other levels, so this
    // is a no-op there. When the sixth poison is collected, the player becomes
    // poisoned: touching the wanderer now kills it. The race-to-door with the
    // guard is NOT started here; it starts only when the wanderer is actually
    // killed by that touch (see checkTouch).
    private void checkPoison() {
        if (poison == null) {
            return;
        }
        poison.update(player.getRow(), player.getCol());
        if (poison.isAllCollected() && !player.hasPoison()) {
            player.takePoison();
        }
    }

    // Handles the end of a level. Stops the timers, then shows a button popup.
    // On a win the player can advance to the next level or replay this one; on a
    // loss the only option is to replay. The world is rebuilt and the timers
    // resumed so play can continue instead of the program terminating.
    private void endLevel(boolean won) {
        // Guard against re-entry while the dialog is already open.
        if (endDialogOpen) {
            return;
        }
        endDialogOpen = true;
        stopTimers();

        if (won) {
            Object[] options = { "Continue to next level", "Restart level" };
            int choice = JOptionPane.showOptionDialog(this,
                    "You cleared level " + currentLevel + "!\n"
                            + "Continue to the next level or restart it?",
                    "Level " + currentLevel + " complete",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, options, options[0]);
            if (choice == 0) {
                currentLevel++;
            }
        } else {
            Object[] options = { "Restart level" };
            JOptionPane.showOptionDialog(this,
                    "You failed level " + currentLevel + ".\n"
                            + "Would you like to restart the level?",
                    "Level " + currentLevel + " failed",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, options, options[0]);
        }

        // Rebuild the world (for the new or replayed level) and resume play.
        buildWorld();
        resumeTimers();
        requestFocusInWindow();
    }

    // Translates an arrow key code into the matching player move
    private void handleKey(int keyCode) {
        // Ignore movement input while the end-of-level dialog is open.
        if (endDialogOpen) {
            return;
        }
        // Remember the player's position and whether the race was already running
        // before this key press, so the guard advances only on a real movement
        // turn that happens after the key has been collected.
        int preRow = player.getRow();
        int preCol = player.getCol();
        boolean wasRacing = guard != null && guard.isRacing();
        boolean arrow = true;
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
            case KeyEvent.VK_S:
                skipLevel();
                arrow = false;
                break;
            default:
                arrow = false;
                break;
        }
        checkTouch();
        checkCoins();
        checkKey();
        checkPoison();
        // Advance the racing guard one BFS cell, then resolve the race outcome,
        // only when this key press was a genuine movement turn:
        // - it was an arrow key,
        // - the player actually changed cell (a bump into a wall is not a move),
        // - the race was already running before this press, so the very move that
        // collects the key does not also move the guard.
        boolean moved = player.getRow() != preRow || player.getCol() != preCol;
        if (arrow && wasRacing && moved && guard != null && guard.isRacing()) {
            guard.raceStep();
            checkDoorRace();
        }
    }

    // Skip feature: pressing S advances from level 1 to 2 or from level 2 to 3.
    // Level 3 is not skippable, so the key is ignored there. buildWorld() rebuilds
    // a fresh world for the new level and the running timers pick it up
    // automatically because they read the current fields each tick.
    private void skipLevel() {
        if (currentLevel < 3) {
            currentLevel++;
            buildWorld();
        }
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
        drawKey((Graphics2D) g);
        drawPoison((Graphics2D) g);
        drawGuard((Graphics2D) g);
        drawPlayer((Graphics2D) g);
        // Draw the HUD (level, health bar + bullet revival bar) in the right panel
        drawHud((Graphics2D) g);
    }

    // Draws the right-hand HUD: the current level, a health progress bar and a
    // bullet revival countdown bar. All read live from the model, so the 64ms
    // repaint timer keeps them refreshed.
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

        // Current level indicator
        g.drawString("Level " + currentLevel, barX, y);
        y += BAR_GAP;

        // Health bar: filled in proportion to current health (out of 100)
        int health = player.getHealth();
        g.drawString("Health " + health + "/100", barX, y);
        y += 14;
        drawBar(g, barX, y, barW, BAR_HEIGHT, health / 100.0, HEALTH_COLOR);
        y += BAR_HEIGHT + BAR_GAP;

        // Bullet revival bar: full (5/5) right after a shot, counting down to 0.
        // This tracks the wanderer, which only exists on level one, so it is
        // skipped when the wanderer is absent (e.g. on level two with the guard).
        if (wanderer != null) {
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

    // Draws the key as a 10x10 square centered within its grid cell. A taken key
    // is skipped, so it disappears once picked up. The key is null on other
    // levels, so this is skipped there.
    private void drawKey(Graphics2D g) {
        if (key == null || key.isTaken()) {
            return;
        }
        int offset = (CELL_SIZE - Key.SIZE) / 2;
        int px = key.getCol() * CELL_SIZE + offset;
        int py = key.getRow() * CELL_SIZE + offset;
        g.setColor(KEY_COLOR);
        g.fillRect(px, py, Key.SIZE, Key.SIZE);
    }

    // Draws the currently visible poison as a 10x10 square centered within its
    // grid cell. Only one poison is shown at a time, and nothing is drawn once
    // all six have been collected. The poison is null on other levels.
    private void drawPoison(Graphics2D g) {
        if (poison == null || !poison.isShown()) {
            return;
        }
        int offset = (CELL_SIZE - Poison.SIZE) / 2;
        int px = poison.getCol() * CELL_SIZE + offset;
        int py = poison.getRow() * CELL_SIZE + offset;
        g.setColor(POISON_COLOR);
        g.fillRect(px, py, Poison.SIZE, Poison.SIZE);
    }

    // Draws the player as a 30x30 square centered within its grid cell
    private void drawPlayer(Graphics2D g) {
        int offset = (CELL_SIZE - PLAYER_SIZE) / 2;
        int px = player.getCol() * CELL_SIZE + offset;
        int py = player.getRow() * CELL_SIZE + offset;
        g.setColor(PLAYER_COLOR);
        g.fillRect(px, py, PLAYER_SIZE, PLAYER_SIZE);
    }

    // Draws the wanderer as a 30x30 square centered within its grid cell (levels
    // one and three; the wanderer is null on other levels, so this is skipped).
    // A poisoned (dead) wanderer is no longer drawn.
    private void drawWanderer(Graphics2D g) {
        if (wanderer == null || wanderer.isDead()) {
            return;
        }
        int offset = (CELL_SIZE - PLAYER_SIZE) / 2;
        int px = wanderer.getCol() * CELL_SIZE + offset;
        int py = wanderer.getRow() * CELL_SIZE + offset;
        g.setColor(WANDERER_COLOR);
        g.fillRect(px, py, PLAYER_SIZE, PLAYER_SIZE);
    }

    // Draws the guard as a 30x30 square centered within its grid cell (level two
    // only; the guard is null on other levels, so this is skipped).
    private void drawGuard(Graphics2D g) {
        if (guard == null) {
            return;
        }
        int offset = (CELL_SIZE - PLAYER_SIZE) / 2;
        int px = guard.getCol() * CELL_SIZE + offset;
        int py = guard.getRow() * CELL_SIZE + offset;
        g.setColor(GUARD_COLOR);
        g.fillRect(px, py, PLAYER_SIZE, PLAYER_SIZE);
    }

    // Draws every cell of the grid as a solid placeholder colored square. Floor
    // cells inside the wanderer's span of vision are tinted with VISION_COLOR so
    // the visible cross is shown on the map.
    private void drawGrid(Graphics2D g) {
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                if (grid.getCell(r, c) == Grid.FLOOR && isInAnyVision(r, c)) {
                    g.setColor(VISION_COLOR);
                } else {
                    g.setColor(colorFor(grid.getCell(r, c)));
                }
                g.fillRect(c * CELL_SIZE, r * CELL_SIZE, CELL_SIZE, CELL_SIZE);
            }
        }
    }

    // True when the cell is inside the span of vision of any hunter present on the
    // current level: the wanderer (levels one and three) and/or the guard (levels
    // two and three). On level three both hunters exist, so the cell is tinted when
    // either one can see it.
    private boolean isInAnyVision(int r, int c) {
        if (wanderer != null && wanderer.isInVision(r, c)) {
            return true;
        }
        if (guard != null && guard.isInVision(r, c)) {
            return true;
        }
        return false;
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
