import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * GamePanel class
 * The Swing view of the game: it owns the animation timers, all drawing
 * (maze, sprites, pickups, HUD) and the dialogs (end-of-level choices,
 * high-score board, score prompt). Every game rule - world setup, movement,
 * win/lose conditions - lives in GameLogic; this panel drives that logic from
 * its timers and key listener and only reads it through getters while
 * painting.
 *
 * @author vu118
 * @version Dec 12, 2026
 */

class GamePanel extends JPanel {
    // Pixel size of a single grid cell
    public static final int CELL_SIZE = 36;

    // Milliseconds between each wanderer step (controls its walking pace)
    private static final int WANDERER_STEP_DELAY = 250;

    // Milliseconds between each bullet step (one cell of travel per step)
    private static final int BULLET_STEP_DELAY = 120;

    // Milliseconds per coin animation frame (0.5s per frame, looping forever)
    private static final int COIN_FRAME_DELAY = 500;

    // Number of coin frames in 01coin.png (the 960x120 strip holds 8 x 120x120)
    private static final int COIN_FRAME_COUNT = 8;

    // Milliseconds between each attempt by the wanderer to fire. The wanderer
    // still enforces its own minimum 5s interval between real shots.
    private static final int FIRE_CHECK_DELAY = 200;

    // Pixels the key and poison drift up before snapping back to their base cell
    // (the full "hop" amplitude for their jump-up-and-down animation).
    private static final int JUMP_MAX = 6;
    // Pixels the key and poison drift up on each repaint (the hop speed).
    private static final int JUMP_STEP = 1;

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

    // The pure game rules (world, movement, win/lose checks). Every timer and
    // the key listener simply forward here; the panel only draws what it finds
    // through the getters.
    private final GameLogic logic;

    // True while the end-of-level dialog is open, so endLevel() runs exactly
    // once per level end even if already-queued timer events tick during the
    // modal dialog. The logic's own latch (GameLogic.isLevelEnded) stays set
    // the whole time, so movement input is ignored and the outcome cannot be
    // recorded twice before buildWorld() clears it.
    private boolean endDialogOpen = false;

    // The high-level panel state. The game opens on TITLE; pressing Enter moves
    // to DESCRIPTION (the per-level intro screen). Pressing Enter there moves to
    // PLAYING. After every level rebuild (next level or restart) the panel
    // returns to DESCRIPTION for the freshly built level. There is no return to
    // TITLE once the game has started.
    private enum GameState {
        TITLE, DESCRIPTION, PLAYING
    }

    private GameState state = GameState.TITLE;

    // Title-screen colors: a dark backdrop with light centered text.
    private static final Color TITLE_BG_COLOR = Color.decode("#14141a");
    private static final Color TITLE_TEXT_COLOR = Color.decode("#f5f5f5");
    private static final Color TITLE_GOAL_COLOR = Color.decode("#f1c40f");
    private static final Color TITLE_CONTROLS_COLOR = Color.decode("#9aa0a6");

    // Per-level description strings shown on the DESCRIPTION screen before each
    // level starts. Each is revealed one character at a time (typewriter effect).
    private static final String DESC_LEVEL_1 = "In this level, you have to deal with the wanderer. The wanderer is a blind "
            + "character that moves in an unpredictable pattern. However, the wanderer possesses "
            + "one of the modest weapons: an auto-gun that will shoot you directly if you're in "
            + "the span of vision of the gun (that is the same row or the same column unless "
            + "being blocked by the wall). The auto-gun needs 5 seconds to revive before it can "
            + "continue shooting. Moreover, there is an old lady (not shown) guarding the door. "
            + "She will only open the door if you bribe her with 5 golden coins.\n\n"
            + "Be aware, being hit by the bullet costs you 10% health, and being hit by the "
            + "wanderer costs you 100% health.\n\n"
            + "Target: collect 5 coins and don't let your health reach zero.";

    private static final String DESC_LEVEL_2 = "In this level, you have to deal with the guard. The guard is not blind "
            + "like the wanderer, and unlike the wanderer who's going around, the guard will "
            + "deliberately hunt you. The problem is the guard is lazy, so only when you get "
            + "into his vision does his hunting mode is on. Also, he's very proud of his "
            + "balaclava so while he's moving with his balaclava on, he does not know where "
            + "you've moved. So he just stands where you were and continues the cycle.\n\n"
            + "Now, to get through this level, you need to collect a key. This key has a sensor "
            + "on it, that once you pick it up, the guard will know immediately and race you. "
            + "He'll have the same pace as you: you move one step, he moves one step, and if "
            + "you reach the door first or equal to him, congratulations, you've escaped! "
            + "During the race, touching the guard will not kill you.\n\n"
            + "Be aware, being hit by the guard costs you 100% health.\n\n"
            + "Target: collect the key, race the guard and don't let your health reach zero.\n\n"
            + "Hints: you have to lure the guard away.";

    private static final String DESC_LEVEL_3 = "Realizing that working solos cannot prevent you from escaping, the "
            + "guard and the wanderer decide to work together. Moreover, they realize placing "
            + "the key anywhere is not a good strategy so the wanderer keeps the key this "
            + "time.\n\n"
            + "Now, to get through this level, you need to collect six poisons. After you "
            + "gather all six poisons, you can use it to poison the wanderer by hitting the "
            + "wanderer head-on using the poisons. The guard is immortal. Like the previous "
            + "level, the key also has a sensor, so you'll be in a race with the guard again.\n\n"
            + "Be aware, being hit by the guard costs you 100% health, being hit by the bullet "
            + "costs you 10% health, and being hit by the wanderer costs you 100% health.\n\n"
            + "If you want your name on the table of time record, complete it in the shortest "
            + "time possible and ta-da, you're on the golden table with your name! Remember: "
            + "the time only records in level three only. The two prior levels are to help you "
            + "get accustomed to our enemies.\n\n"
            + "Target: collect six poisons, race the guard and don't let your health reach zero.";

    // Milliseconds per character for the typewriter effect (100 chars/sec).
    private static final long DESC_CHAR_INTERVAL_MS = 10;

    // The timestamp (System.currentTimeMillis) when the description screen started,
    // used to compute how many characters are visible at any given repaint.
    private long descStartTime;

    // Tracks which levels' descriptions have already been shown, so replaying
    // the same level (after a loss) or restarting it does not re-show the text.
    // Index 0 = level 1, index 1 = level 2, index 2 = level 3.
    private final boolean[] descShown = { false, false, false };

    // Pixel size of the player cell (smaller than a grid cell)
    private static final int PLAYER_SIZE = 30;

    // Static image assets loaded through PixelSprite. Keys.png and Poison.png
    // draw the key and the currently visible poison. Every level's floor uses the
    // same Tiles12.png art (see tileImg12), so no separate Tiles3.png is needed.
    private PixelSprite tile12Sprite;
    private PixelSprite keySprite;
    private PixelSprite poisonSprite;

    // Bird, guard, and wanderer images: two orientations each (right-facing and
    // left-facing)
    private BufferedImage birdRight;
    private BufferedImage birdLeft;
    private BufferedImage guardRight;
    private BufferedImage guardLeft;
    private BufferedImage wandererRight;
    private BufferedImage wandererLeft;

    // The 8 coin animation frames, each pre-sliced from 01coin.png (a 120x120
    // cell of the 960x120 strip) and scaled down to 20x20. Built once in the
    // constructor; null when the file could not be loaded (drawCoins falls
    // back to the old square).
    private BufferedImage[] coinFrames;

    // Pre-scaled 20x20 copy of Poison.png, built once in the constructor so
    // drawPoison blits a same-size image instead of resizing every frame.
    private BufferedImage poisonImg20;

    // Vertical hop offsets for the key and poison, advanced on each repaint in
    // drawKey/drawPoison and reset to 0 once they reach JUMP_MAX (so the sprite
    // jumps up and down instead of standing still).
    private int keyJumpStep;
    private int poisonJumpStep;

    // Pre-scaled 36x36 copy of the floor art (from the 40x40 Tiles12.png). Built
    // once in the constructor and reused on every level (1-3), so drawGrid just
    // blits a same-size image instead of resizing on every cell every frame.
    private BufferedImage tileImg12;

    // The two door frames sliced from Door.png (a 36x72 vertical strip): the
    // top 36x36 is the closed door and the bottom 36x36 is the open door. Built
    // once in the constructor and already at CELL_SIZE, so drawGrid blits them
    // 1:1. Each is null when the file could not be loaded (drawGrid then falls
    // back to the old colored square).
    private BufferedImage doorClosed;
    private BufferedImage doorOpen;

    // Four bullet images (20x20), one per travel direction:
    // N = up, S = down, W = left, E = right.
    private BufferedImage bulletN;
    private BufferedImage bulletS;
    private BufferedImage bulletW;
    private BufferedImage bulletE;

    public GamePanel(Color color) {
        sprites = new ArrayList<>();
        // Build the first level's world (grid + player + wanderer + coins).
        logic = new GameLogic();
        // Load the static image assets (walls, floors, key, poison) once.
        tile12Sprite = new PixelSprite("Tiles12.png", 0, 0);
        keySprite = new PixelSprite("Keys.png", 0, 0);
        poisonSprite = new PixelSprite("Poison.png", 0, 0);
        // Pre-scale the level 1-2 wall and floor art from 40x40 to the 36x36 cell
        // size once, so drawGrid blits same-size images instead of resizing on
        // every cell on every repaint.
        tileImg12 = tile12Sprite.getScaledImage(CELL_SIZE, CELL_SIZE);
        // Load the coin animation sheet through PixelSprite (8 x 120x120), then
        // scale each frame down to the 20x20 coin size once, so drawCoins blits.
        PixelSprite coinSheet = new PixelSprite("01coin.png", 0, 0);
        coinFrames = loadCoinFrames(coinSheet.getImage());
        // Pre-scale Poison.png to the 20x20 poison size once.
        poisonImg20 = poisonSprite.getScaledImage(Poison.SIZE, Poison.SIZE);
        // Slice Door.png (a 36x72 strip) into its closed (top) and open (bottom)
        // 36x36 door frames, each already at the cell size.
        PixelSprite doorSheet = new PixelSprite("Door.png", 0, 0);
        BufferedImage[] doorFrames = loadDoorFrames(doorSheet.getImage());
        doorClosed = doorFrames[0];
        doorOpen = doorFrames[1];
        // Load bird and guard images (30x30, already scaled on disk)
        PixelSprite birdSpr = new PixelSprite("bird.png", 0, 0);
        PixelSprite bird2Spr = new PixelSprite("bird2.png", 0, 0);
        PixelSprite guardSpr = new PixelSprite("guard.png", 0, 0);
        PixelSprite guard2Spr = new PixelSprite("guard2.png", 0, 0);
        birdRight = birdSpr.getImage();
        birdLeft = bird2Spr.getImage();
        guardRight = guardSpr.getImage();
        guardLeft = guard2Spr.getImage();
        // Load wanderer images, pre-scaled to 30x30 (source images are non-square)
        PixelSprite wandererSpr = new PixelSprite("wanderer.png", 0, 0);
        PixelSprite wanderer2Spr = new PixelSprite("wanderer2.png", 0, 0);
        wandererRight = wandererSpr.getScaledImage(PLAYER_SIZE, PLAYER_SIZE);
        wandererLeft = wanderer2Spr.getScaledImage(PLAYER_SIZE, PLAYER_SIZE);
        // Load the four bullet direction images (20x20, no scaling needed)
        bulletN = new PixelSprite("BulletN.png", 0, 0).getImage();
        bulletS = new PixelSprite("BulletS.png", 0, 0).getImage();
        bulletW = new PixelSprite("BulletW.png", 0, 0).getImage();
        bulletE = new PixelSprite("BulletE.png", 0, 0).getImage();
        setFocusable(true);
        setBackground(color);
        setPreferredSize(new Dimension(
                logic.getGrid().getCols() * CELL_SIZE + HUD_WIDTH,
                logic.getGrid().getRows() * CELL_SIZE));

        // Route arrow-key presses to the game logic
        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                handleKey(e.getKeyCode());
            }
        });

        startTimers();
    }

    // Creates and starts the Swing timers that animate the game. Each timer
    // forwards to the game logic, so a rebuilt world is picked up automatically
    // after a restart (the logic always acts on its current fields).
    private void startTimers() {
        // Repaint loop
        addTimer(new Timer(64, e -> repaint()));

        // Moves the wanderer on its own pace, independent of the player's input.
        // The wanderer only exists on level one and three, so the logic guards
        // against null on other levels (the same timers keep running across
        // level changes). The whole timer is a no-op while the title screen is up.
        addTimer(new Timer(WANDERER_STEP_DELAY, e -> {
            if (state != GameState.PLAYING) {
                return;
            }
            logic.stepWanderer();
            checkEnd();
        }));

        // Moves the guard on the same pace as the wanderer, independent of the
        // player's input, while it is scanning/chasing. The guard only exists on
        // levels two and three, so the logic guards against null elsewhere.
        // During the race-to-door the guard does not advance here (it moves on
        // player key presses instead). No-op on the title screen.
        addTimer(new Timer(WANDERER_STEP_DELAY, e -> {
            if (state != GameState.PLAYING) {
                return;
            }
            logic.stepGuard();
            checkEnd();
        }));

        // The wanderer periodically tries to fire at the player when the player
        // is inside its span of vision (subject to its own 5s minimum interval).
        // No-op on the title screen.
        addTimer(new Timer(FIRE_CHECK_DELAY, e -> {
            if (state == GameState.PLAYING) {
                logic.tryFire();
            }
        }));

        // Advances every bullet one cell per tick, then removes bullets that
        // touched a wall or hit the player. No-op on the title screen.
        addTimer(new Timer(BULLET_STEP_DELAY, e -> {
            if (state != GameState.PLAYING) {
                return;
            }
            logic.stepBullets();
            checkEnd();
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

    // Forwards a key press to the game logic, then resolves anything the move
    // latched: a win/lose condition or (after an S-skip into level three) the
    // pending high-score board. While the TITLE or DESCRIPTION screen is up,
    // only Enter is honored (TITLE→DESCRIPTION, DESCRIPTION→PLAYING); every
    // other key is ignored so the world stays frozen.
    private void handleKey(int keyCode) {
        if (state == GameState.TITLE) {
            if (keyCode == KeyEvent.VK_ENTER) {
                state = GameState.DESCRIPTION;
                descStartTime = System.currentTimeMillis();
                descShown[logic.getCurrentLevel() - 1] = true;
                repaint();
            }
            return;
        }
        if (state == GameState.DESCRIPTION) {
            if (keyCode == KeyEvent.VK_ENTER) {
                state = GameState.PLAYING;
                maybeShowHighScoreTable();
                repaint();
            }
            return;
        }
        // Detect S-skip: the level changes inside logic.handleKey, so compare
        // before and after to catch it.
        int levelBefore = logic.getCurrentLevel();
        logic.handleKey(keyCode);
        checkEnd();
        if (logic.getCurrentLevel() != levelBefore) {
            // A level was skipped (S key): show the new level's description.
            // Defer the high-score table consumption to the DESCRIPTION→PLAYING
            // transition so the level-3 clock doesn't start while the player
            // is still reading.
            state = GameState.DESCRIPTION;
            descStartTime = System.currentTimeMillis();
            descShown[logic.getCurrentLevel() - 1] = true;
        } else {
            maybeShowHighScoreTable();
        }
    }

    // If the game logic has latched a win/lose outcome, run the end-of-level
    // flow exactly once (already-queued timer events see the cleared flag and
    // do nothing).
    private void checkEnd() {
        if (logic.isLevelEnded()) {
            endLevel();
        }
    }

    // If a level-three world was just built, start its run clock. The high-score
    // board is no longer a blocking popup; it is drawn inline in the HUD (see
    // drawHud), so timing begins as soon as the level-three world exists.
    private void maybeShowHighScoreTable() {
        if (logic.consumeHighScoreTableRequest()) {
            logic.beginLevel3Timing();
        }
    }

    // Handles the end of a level. Stops the timers, then shows a button popup.
    // On a win the player can advance to the next level or replay this one, except
    // on the final level three where there is no next level (only a replay). On a
    // loss the only option is to replay. The world is rebuilt and the timers
    // resumed so play can continue instead of the program terminating.
    private void endLevel() {
        // Guard against re-entry while the dialog is already open.
        if (endDialogOpen) {
            return;
        }
        endDialogOpen = true;
        boolean won = logic.isLevelWon();
        stopTimers();

        // True when the player picks "Restart game" in one of the dialogs below.
        // A game restart returns to level one (see GameLogic.restartGame) instead
        // of replaying only the current level.
        boolean gameRestart = false;

        if (won) {
            // A winning level-three run is the only one recorded to the high score.
            // Prompt the player for a name (Swing stays here in GamePanel), then
            // hand the time and name to HighScoreTable, which writes the
            // "[time] [name]" line and lets Memory re-sort the board (fastest first).
            if (logic.getCurrentLevel() == 3) {
                promptAndRecordScore(logic.getElapsedMs());
            }
            // Level three is the last level, so a win there ends the game: offer a
            // replay of this level or a restart from level one, but no "next level".
            if (logic.getCurrentLevel() >= GameLogic.MAX_LEVEL) {
                Object[] options = { "Restart level", "Restart game" };
                int choice = JOptionPane.showOptionDialog(this,
                        "You beat the final level " + logic.getCurrentLevel()
                                + "!\nThanks for playing.",
                        "Level " + logic.getCurrentLevel() + " complete",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                        null, options, options[0]);
                gameRestart = choice == 1;
            } else {
                Object[] options = { "Continue to next level", "Restart level",
                        "Restart game" };
                int choice = JOptionPane.showOptionDialog(this,
                        "You cleared level " + logic.getCurrentLevel() + "!\n"
                                + "Continue to the next level, restart it, or restart "
                                + "the whole game from level one?",
                        "Level " + logic.getCurrentLevel() + " complete",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                        null, options, options[0]);
                if (choice == 0) {
                    logic.advanceLevel();
                }
                gameRestart = choice == 2;
            }
        } else {
            Object[] options = { "Restart level", "Restart game" };
            int choice = JOptionPane.showOptionDialog(this,
                    "You failed level " + logic.getCurrentLevel() + ".\n"
                            + "Would you like to restart the level or the whole game?",
                    "Level " + logic.getCurrentLevel() + " failed",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.PLAIN_MESSAGE,
                    null, options, options[0]);
            gameRestart = choice == 1;
        }

        if (gameRestart) {
            // Restart the whole game: return to level one and reset the per-level
            // description flags so a fresh run shows the intro screens again.
            // restartGame() builds the new world itself.
            logic.restartGame();
            for (int i = 0; i < descShown.length; i++) {
                descShown[i] = false;
            }
        } else {
            // Rebuild the world for the current level (this also clears the logic's
            // latched end-of-level outcome).
            logic.buildWorld();
        }
        // Show the description screen only if it has not been shown yet for
        // this level (so replaying after a loss does not re-show it).
        int lvl = logic.getCurrentLevel();
        if (!descShown[lvl - 1]) {
            state = GameState.DESCRIPTION;
            descStartTime = System.currentTimeMillis();
            descShown[lvl - 1] = true;
        } else {
            state = GameState.PLAYING;
            maybeShowHighScoreTable();
        }
        resumeTimers();
        requestFocusInWindow();
        endDialogOpen = false;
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
        // On the title or description screen nothing in the world is drawn or
        // moving: paint the appropriate backdrop instead, then leave the game
        // world untouched.
        if (state == GameState.TITLE) {
            drawTitleScreen((Graphics2D) g);
            return;
        }
        if (state == GameState.DESCRIPTION) {
            drawDescriptionScreen((Graphics2D) g);
            return;
        }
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

    // Draws the title screen: a dark backdrop with the game title in large
    // centered text and the goal/controls in smaller centered text below it.
    // Nothing in the game world is painted or advanced while this is shown.
    private void drawTitleScreen(Graphics2D g) {
        int w = getWidth();
        int h = getHeight();
        // Dark background fills the whole panel.
        g.setColor(TITLE_BG_COLOR);
        g.fillRect(0, 0, w, h);

        // Vertical layout anchored around the panel's center.
        int cx = w / 2;
        int y = h / 3;

        // Title in large text.
        g.setFont(getFont().deriveFont(Font.BOLD, 64f));
        g.setColor(TITLE_TEXT_COLOR);
        drawCenteredString(g, "BROKEN BIRD", cx, y);

        // Goal line.
        y += 80;
        g.setFont(getFont().deriveFont(Font.BOLD, 22f));
        g.setColor(TITLE_GOAL_COLOR);
        drawCenteredString(g, "COMPLETE 3 LEVELS OF THE GAME", cx, y);

        // Controls block in smaller text, wrapped so the exact wording stays
        // centered and readable across the panel width.
        y += 44;
        g.setFont(getFont().deriveFont(Font.PLAIN, 18f));
        g.setColor(TITLE_CONTROLS_COLOR);
        String[] controls = {
                "PRESS ENTER TO START, PRESS ARROWS TO CONTROL THE PLAYER,",
                "AND PRESS S TO SKIP LEVELS 1 AND 2."
        };
        for (String line : controls) {
            drawCenteredString(g, line, cx, y);
            y += 28;
        }
    }

    // Draws the per-level description screen: a dark backdrop with the level
    // number in large text and the level's description revealed one character
    // at a time (100 chars/sec), left-aligned. Nothing in the game world is
    // painted or advanced while this is shown.
    private void drawDescriptionScreen(Graphics2D g) {
        int w = getWidth();
        int h = getHeight();
        g.setColor(TITLE_BG_COLOR);
        g.fillRect(0, 0, w, h);

        int level = logic.getCurrentLevel();
        int x = 40; // left margin
        int y = 60;

        // Level header in large text.
        g.setFont(getFont().deriveFont(Font.BOLD, 48f));
        g.setColor(TITLE_GOAL_COLOR);
        g.drawString("Level " + level, x, y);
        y += 70;

        // Select the description for the current level.
        String desc;
        if (level == 1) {
            desc = DESC_LEVEL_1;
        } else if (level == 2) {
            desc = DESC_LEVEL_2;
        } else {
            desc = DESC_LEVEL_3;
        }

        // Typewriter: compute how many characters are visible.
        long elapsed = System.currentTimeMillis() - descStartTime;
        int visibleCount = (int) (elapsed / DESC_CHAR_INTERVAL_MS);
        if (visibleCount > desc.length()) {
            visibleCount = desc.length();
        }
        String visibleText = desc.substring(0, visibleCount);

        // Word-wrap the visible text, left-aligned.
        g.setFont(getFont().deriveFont(Font.PLAIN, 16f));
        g.setColor(TITLE_TEXT_COLOR);
        FontMetrics fm = g.getFontMetrics();
        int maxWidth = w - 2 * x; // left and right margins
        String[] lines = wrapText(fm, visibleText, maxWidth);
        int lineHeight = fm.getHeight();
        int maxLines = (h - y - 60) / lineHeight; // leave room for "Press Enter"
        for (int i = 0; i < lines.length && i < maxLines; i++) {
            g.drawString(lines[i], x, y + i * lineHeight);
        }

        // Press Enter prompt at the bottom (only shown after description is complete).
        if (visibleCount >= desc.length()) {
            g.setFont(getFont().deriveFont(Font.BOLD, 18f));
            g.setColor(TITLE_TEXT_COLOR);
            g.drawString("Press Enter to continue.", x, h - 40);
        }
    }

    // Wraps text into lines that fit within maxWidth using the given font metrics.
    private String[] wrapText(FontMetrics fm, String text, int maxWidth) {
        java.util.ArrayList<String> lines = new java.util.ArrayList<>();
        for (String paragraph : text.split("\n")) {
            if (paragraph.isEmpty()) {
                lines.add("");
                continue;
            }
            String[] words = paragraph.split("\\s+");
            StringBuilder current = new StringBuilder();
            for (String word : words) {
                String test = current.isEmpty() ? word : current + " " + word;
                if (fm.stringWidth(test) > maxWidth && !current.isEmpty()) {
                    lines.add(current.toString());
                    current = new StringBuilder(word);
                } else {
                    current = new StringBuilder(test);
                }
            }
            if (!current.isEmpty()) {
                lines.add(current.toString());
            }
        }
        return lines.toArray(new String[0]);
    }

    // Draws a single string horizontally centered on x, using the current font.
    private void drawCenteredString(Graphics2D g, String text, int cx, int y) {
        FontMetrics fm = g.getFontMetrics();
        int x = cx - fm.stringWidth(text) / 2;
        g.drawString(text, x, y);
    }

    // Draws the right-hand HUD: the current level, a health progress bar and a
    // bullet revival countdown bar. All read live from the model, so the 64ms
    // repaint timer keeps them refreshed.
    private void drawHud(Graphics2D g) {
        Grid grid = logic.getGrid();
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
        g.drawString("Level " + logic.getCurrentLevel(), barX, y);
        y += BAR_GAP;

        // Health bar: filled in proportion to current health (out of 100)
        int health = logic.getPlayer().getHealth();
        g.drawString("Health " + health + "/100", barX, y);
        y += 14;
        drawBar(g, barX, y, barW, BAR_HEIGHT, health / 100.0, HEALTH_COLOR);
        y += BAR_HEIGHT + BAR_GAP;

        // Coin progress (level one only): how many of the 5 coins are in.
        // Once all are collected, the hint switches to the door, since the
        // level is won by stepping onto the door after the last coin.
        if (logic.getCurrentLevel() == 1) {
            if (!logic.allCoinsCollected()) {
                int count = logic.getCollectedCoinCount();
                g.setColor(HUD_TEXT_COLOR);
                g.drawString("Coins " + count + "/" + GameLogic.COIN_COUNT, barX, y);
                y += 14;
                drawBar(g, barX, y, barW, BAR_HEIGHT,
                        (double) count / GameLogic.COIN_COUNT, COIN_COLOR);
                y += BAR_HEIGHT + BAR_GAP;
            } else {
                g.setColor(COIN_COLOR);
                g.drawString("All coins:", barX, y);
                y += 16;
                g.drawString("reach the door", barX, y);
                y += 16 + BAR_GAP;
            }
        }

        // Bullet revival bar: full (5/5) right after a shot, counting down to 0.
        // This tracks the wanderer, which only exists on level one, so it is
        // skipped when the wanderer is absent (e.g. on level two with the guard).
        Wanderer wanderer = logic.getWanderer();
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
            y += BAR_HEIGHT + BAR_GAP;
        }

        // Poison collection bar (level three only): every poison picked up moves
        // the bar by one sixth, labeled "(n) / 6". Once all six poisons are in,
        // the bar disappears and a status line explains that the poison can now
        // be activated (by touching the wanderer) to kill it.
        Poison poison = logic.getPoison();
        if (poison != null) {
            if (!poison.isAllCollected()) {
                int count = poison.getCollectedCount();
                g.setColor(HUD_TEXT_COLOR);
                g.drawString("Poison " + count + "/" + Poison.TOTAL, barX, y);
                y += 14;
                drawBar(g, barX, y, barW, BAR_HEIGHT,
                        (double) count / Poison.TOTAL, POISON_COLOR);
            } else {
                g.setColor(POISON_COLOR);
                g.drawString("Poison ready:", barX, y);
                y += 16;
                g.drawString("touch the wanderer", barX, y);
                y += 16;
                g.drawString("to kill it", barX, y);
            }
        }

        // Level-three elapsed timer: shows how long the current level-three run has
        // been going. It refreshes with the repaint loop and is the value recorded
        // to HighScore.text when the level is won.
        if (logic.getCurrentLevel() == 3 && logic.getLevel3StartTime() > 0) {
            y += BAR_GAP;
            long elapsed = logic.getElapsedMs();
            g.setColor(HUD_TEXT_COLOR);
            g.drawString("Time " + formatTime(elapsed), barX, y);
        }

        // High-score board (level three only): drawn inline in the HUD, anchored to
        // its bottom, so it is visible alongside the bars throughout the run rather
        // than as a one-time popup. It re-reads HighScore.text on every repaint, so
        // a newly recorded win appears immediately.
        if (logic.getCurrentLevel() == 3) {
            drawHudHighScores(g, barX, barW, hudH);
        }
    }

    // Draws the high-score board inside the HUD, anchored to the bottom of the
    // panel. The board is read fresh from disk through
    // HighScoreTable.currentBoard()
    // (each line is "mm:ss.d Name", already sorted fastest-first, ties broken by
    // name, by Memory). A compact set of ranked rows is shown so the table fits
    // under the other level-three bars; the table is separated
    // from
    // the bars above it by a horizontal rule. Because this runs from drawHud on
    // every
    // 64ms repaint, the board stays on screen the whole level-three run and updates
    // after every restart without any dialog.
    private void drawHudHighScores(Graphics2D g, int barX, int barW, int hudH) {
        // Compact row count so the board fits under the level-three bars within the
        // maze height without overlapping them.
        final int MAX_ROWS = 11;
        final int ROW_H = 16;
        List<String> board = HighScoreTable.currentBoard();
        int tableH = ROW_H * (MAX_ROWS + 1); // header + rows
        int top = hudH - tableH - HUD_PAD;
        // Separator rule above the board.
        g.setColor(HUD_TRACK_COLOR);
        g.drawLine(barX, top - 8, barX + barW, top - 8);
        // Header row.
        g.setColor(HUD_TEXT_COLOR);
        Font headerFont = getFont().deriveFont(Font.BOLD, 12f);
        Font rowFont = getFont().deriveFont(Font.PLAIN, 11f);
        g.setFont(headerFont);
        int ty = top + ROW_H - 4;
        g.drawString("#", barX, ty);
        g.drawString("Time", barX + 22, ty);
        g.drawString("Name", barX + 90, ty);
        // Data rows (ranks 1..MAX_ROWS), padded with dotted placeholders.
        g.setFont(rowFont);
        for (int i = 0; i < MAX_ROWS; i++) {
            int ry = ty + (i + 1) * ROW_H;
            String time;
            String name;
            if (i < board.size()) {
                String[] parts = board.get(i).trim().split("\\s+", 2);
                time = parts.length > 0 ? parts[0] : "......";
                name = parts.length > 1 ? parts[1] : "";
            } else {
                time = "......";
                name = "";
            }
            g.drawString(String.valueOf(i + 1), barX, ry);
            g.drawString(time, barX + 22, ry);
            g.drawString(name, barX + 90, ry);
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

    // Draws each live bullet as its direction image (20x20) centered within its
    // grid cell. The image chosen depends on the bullet's travel direction:
    // up → BulletN, down → BulletS, left → BulletW, right → BulletE.
    // Falls back to the old 6x6 square if the image could not be loaded.
    private void drawBullets(Graphics2D g) {
        int offset = (CELL_SIZE - Bullet.SIZE) / 2;
        for (Bullet b : logic.getBullets()) {
            int cellX = b.getCol() * CELL_SIZE;
            int cellY = b.getRow() * CELL_SIZE;
            BufferedImage img;
            if (b.getDr() == -1) {
                img = bulletN;
            } else if (b.getDr() == 1) {
                img = bulletS;
            } else if (b.getDc() == -1) {
                img = bulletW;
            } else {
                img = bulletE;
            }
            if (img == null) {
                g.setColor(BULLET_COLOR);
                g.fillRect(cellX + offset, cellY + offset, Bullet.SIZE, Bullet.SIZE);
            } else {
                int ox = cellX + (CELL_SIZE - img.getWidth()) / 2;
                int oy = cellY + (CELL_SIZE - img.getHeight()) / 2;
                g.drawImage(img, ox, oy, null);
            }
        }
    }

    // Draws each uncollected coin using the 8-frame coin animation from
    // 01coin.png. All uncollected coins share the same frame, which advances
    // every COIN_FRAME_DELAY (0.5s) and loops forever. Collected coins are
    // skipped, so they disappear once picked up. Falls back to the old square
    // if the image could not be loaded.
    private void drawCoins(Graphics2D g) {
        int offset = (CELL_SIZE - Coin.SIZE) / 2;
        if (coinFrames == null || coinFrames.length == 0) {
            g.setColor(COIN_COLOR);
            for (Coin coin : logic.getCoins()) {
                if (coin.isCollected()) {
                    continue;
                }
                int px = coin.getCol() * CELL_SIZE + offset;
                int py = coin.getRow() * CELL_SIZE + offset;
                g.fillRect(px, py, Coin.SIZE, Coin.SIZE);
            }
            return;
        }
        // Time-based frame index: advances once per COIN_FRAME_DELAY and wraps
        // around so the animation loops forever.
        int frame = (int) ((System.currentTimeMillis() / COIN_FRAME_DELAY)
                % coinFrames.length);
        BufferedImage img = coinFrames[frame];
        for (Coin coin : logic.getCoins()) {
            if (coin.isCollected()) {
                continue;
            }
            int px = coin.getCol() * CELL_SIZE + offset;
            int py = coin.getRow() * CELL_SIZE + offset;
            g.drawImage(img, px, py, null);
        }
    }

    // Loads 01coin.png (a 960x120 strip of 8 x 120x120 coin frames), slices it
    // into 8 equal 120x120 parts, and scales each one down to the 20x20 coin
    // size with nearest-neighbor interpolation so the pixel art stays crisp.
    // Returns null when the file could not be read.
    private BufferedImage[] loadCoinFrames(BufferedImage sheet) {
        if (sheet == null) {
            return null;
        }
        final int frameW = sheet.getWidth() / COIN_FRAME_COUNT; // 120
        final int frameH = sheet.getHeight(); // 120
        BufferedImage[] frames = new BufferedImage[COIN_FRAME_COUNT];
        for (int i = 0; i < COIN_FRAME_COUNT; i++) {
            BufferedImage cell = new BufferedImage(frameW, frameH,
                    BufferedImage.TYPE_INT_ARGB);
            Graphics2D cg = cell.createGraphics();
            // Destination (0,0..frameW,frameH) <- source column i of the strip.
            cg.drawImage(sheet, 0, 0, frameW, frameH,
                    i * frameW, 0, (i + 1) * frameW, frameH, null);
            cg.dispose();
            frames[i] = new BufferedImage(Coin.SIZE, Coin.SIZE,
                    BufferedImage.TYPE_INT_ARGB);
            Graphics2D sg = frames[i].createGraphics();
            sg.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            sg.drawImage(cell, 0, 0, Coin.SIZE, Coin.SIZE, null);
            sg.dispose();
        }
        return frames;
    }

    // Slices Door.png (a 36x72 vertical strip) into its two 36x36 door frames:
    // index 0 is the closed door (top) and index 1 is the open door (bottom). The
    // frames are already at CELL_SIZE, so drawGrid blits them 1:1 with no per-cell
    // scaling. Returns null when the file could not be read.
    private BufferedImage[] loadDoorFrames(BufferedImage sheet) {
        if (sheet == null) {
            return null;
        }
        final int frameW = sheet.getWidth(); // 36
        final int frameH = sheet.getHeight() / 2; // 36
        BufferedImage[] frames = new BufferedImage[2];
        for (int i = 0; i < 2; i++) {
            BufferedImage cell = new BufferedImage(frameW, frameH,
                    BufferedImage.TYPE_INT_ARGB);
            Graphics2D cg = cell.createGraphics();
            // Destination (0,0..frameW,frameH) <- source band i of the strip.
            cg.drawImage(sheet, 0, 0, frameW, frameH,
                    0, i * frameH, frameW, (i + 1) * frameH, null);
            cg.dispose();
            frames[i] = cell;
        }
        return frames;
    }

    // Draws the key as its Keys.png image centered within its grid cell. A taken
    // key is skipped, so it disappears once picked up. The key is null on other
    // levels, so this is skipped there. Falls back to the old square if the image
    // could not be loaded.
    private void drawKey(Graphics2D g) {
        Key key = logic.getKey();
        if (key == null || key.isTaken()) {
            return;
        }
        BufferedImage img = keySprite.getImage();
        int px = key.getCol() * CELL_SIZE;
        int py = key.getRow() * CELL_SIZE;
        // Advance the hop; reset once past the peak so the key jumps up and down.
        keyJumpStep += JUMP_STEP;
        if (keyJumpStep > JUMP_MAX) {
            keyJumpStep = 0;
        }
        if (img == null) {
            int offset = (CELL_SIZE - Key.SIZE) / 2;
            g.setColor(KEY_COLOR);
            g.fillRect(px + offset, py + offset - keyJumpStep, Key.SIZE, Key.SIZE);
            return;
        }
        // Center the image (kept smaller than the floor cell) within the cell,
        // shifted up by the current hop offset.
        int ox = px + (CELL_SIZE - img.getWidth()) / 2;
        int oy = py + (CELL_SIZE - img.getHeight()) / 2 - keyJumpStep;
        g.drawImage(img, ox, oy, null);
    }

    // Draws the currently visible poison as its Poison.png image centered within
    // its grid cell. Only one poison is shown at a time, and nothing is drawn once
    // all six have been collected. The poison is null on other levels. Falls back
    // to the old square if the image could not be loaded.
    private void drawPoison(Graphics2D g) {
        Poison poison = logic.getPoison();
        if (poison == null || !poison.isShown()) {
            return;
        }
        // The pre-scaled 20x20 poison image (built in the constructor).
        BufferedImage img = poisonImg20;
        int px = poison.getCol() * CELL_SIZE;
        int py = poison.getRow() * CELL_SIZE;
        // Advance the hop; reset once past the peak so the poison jumps up and down.
        poisonJumpStep += JUMP_STEP;
        if (poisonJumpStep > JUMP_MAX) {
            poisonJumpStep = 0;
        }
        if (img == null) {
            int offset = (CELL_SIZE - Poison.SIZE) / 2;
            g.setColor(POISON_COLOR);
            g.fillRect(px + offset, py + offset - poisonJumpStep, Poison.SIZE, Poison.SIZE);
            return;
        }
        // Center the image (kept smaller than the floor cell) within the cell,
        // shifted up by the current hop offset.
        int ox = px + (CELL_SIZE - img.getWidth()) / 2;
        int oy = py + (CELL_SIZE - img.getHeight()) / 2 - poisonJumpStep;
        g.drawImage(img, ox, oy, null);
    }

    // Draws the player as a 30x30 bird image centered within its grid cell.
    // bird.png (right-facing) or bird2.png (left-facing) based on
    // player.getFacing().
    private void drawPlayer(Graphics2D g) {
        Player player = logic.getPlayer();
        int offset = (CELL_SIZE - PLAYER_SIZE) / 2;
        int px = player.getCol() * CELL_SIZE + offset;
        int py = player.getRow() * CELL_SIZE + offset;
        BufferedImage img = (player.getFacing() == 1) ? birdLeft : birdRight;
        if (img == null) {
            g.setColor(PLAYER_COLOR);
            g.fillRect(px, py, PLAYER_SIZE, PLAYER_SIZE);
            return;
        }
        g.drawImage(img, px, py, PLAYER_SIZE, PLAYER_SIZE, null);
    }

    // Draws the wanderer as a 30x30 image centered within its grid cell (levels
    // one and three; the wanderer is null on other levels, so this is skipped).
    // A poisoned (dead) wanderer is no longer drawn.
    // wanderer.png (right-facing) or wanderer2.png (left-facing) based on
    // wanderer.getFacing().
    private void drawWanderer(Graphics2D g) {
        Wanderer wanderer = logic.getWanderer();
        if (wanderer == null || wanderer.isDead()) {
            return;
        }
        int offset = (CELL_SIZE - PLAYER_SIZE) / 2;
        int px = wanderer.getCol() * CELL_SIZE + offset;
        int py = wanderer.getRow() * CELL_SIZE + offset;
        BufferedImage img = (wanderer.getFacing() == 1) ? wandererLeft : wandererRight;
        if (img == null) {
            g.setColor(WANDERER_COLOR);
            g.fillRect(px, py, PLAYER_SIZE, PLAYER_SIZE);
            return;
        }
        g.drawImage(img, px, py, null);
    }

    // Draws the guard as a 30x30 guard image centered within its grid cell
    // (levels two and three; the guard is null on other levels, so this is
    // skipped).
    // guard.png (right-facing) or guard2.png (left-facing) based on
    // guard.getFacing().
    private void drawGuard(Graphics2D g) {
        Guard guard = logic.getGuard();
        if (guard == null) {
            return;
        }
        int offset = (CELL_SIZE - PLAYER_SIZE) / 2;
        int px = guard.getCol() * CELL_SIZE + offset;
        int py = guard.getRow() * CELL_SIZE + offset;
        BufferedImage img = (guard.getFacing() == 1) ? guardLeft : guardRight;
        if (img == null) {
            g.setColor(GUARD_COLOR);
            g.fillRect(px, py, PLAYER_SIZE, PLAYER_SIZE);
            return;
        }
        g.drawImage(img, px, py, PLAYER_SIZE, PLAYER_SIZE, null);
    }

    // Draws the maze from its image assets. Wall cells are painted with the plain
    // solid WALL_COLOR (the original method), not with Wall.png/Wall3.png art; the
    // '#' cells still block movement in the model, so the maze keeps its shape.
    // Every other cell is a floor and uses Tiles12.png (levels 1-2) or Tiles3.png
    // (level 3). Each image is drawn scaled to exactly CELL_SIZE so it lines up
    // with
    // the grid no matter its source pixel size. Floor cells inside a hunter's span
    // of
    // vision get a translucent VISION_COLOR overlay, and the door cell keeps its
    // colored marker on top of the tile. If the tile image could not be loaded, the
    // old solid floor color is used as a fallback.
    private void drawGrid(Graphics2D g) {
        Grid grid = logic.getGrid();
        // Every level (1-3) uses the same pre-scaled 36x36 Tiles12.png floor art.
        BufferedImage tileImg = tileImg12;
        for (int r = 0; r < grid.getRows(); r++) {
            for (int c = 0; c < grid.getCols(); c++) {
                int x = c * CELL_SIZE;
                int y = r * CELL_SIZE;
                char cell = grid.getCell(r, c);
                if (cell == Grid.WALL) {
                    // Original wall look: a flat solid-color block on every level.
                    g.setColor(WALL_COLOR);
                    g.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                    continue;
                }
                // Floor base (also the background under the P/W/G/D markers).
                if (tileImg != null) {
                    g.drawImage(tileImg, x, y, CELL_SIZE, CELL_SIZE, null);
                } else {
                    g.setColor(FLOOR_COLOR);
                    g.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                }
                if (cell == Grid.FLOOR && isInAnyVision(r, c)) {
                    g.setColor(new Color(VISION_COLOR.getRed(),
                            VISION_COLOR.getGreen(), VISION_COLOR.getBlue(), 110));
                    g.fillRect(x, y, CELL_SIZE, CELL_SIZE);
                }
                if (cell == Grid.DOOR) {
                    // The door shows its closed or open art depending on the
                    // level's opening condition (GameLogic.isDoorOpen). It is
                    // drawn full-cell (already at CELL_SIZE) on top of the floor
                    // tile. Falls back to the old colored square when Door.png
                    // could not be loaded.
                    BufferedImage doorImg = logic.isDoorOpen() ? doorOpen : doorClosed;
                    if (doorImg != null) {
                        g.drawImage(doorImg, x, y, CELL_SIZE, CELL_SIZE, null);
                    } else {
                        int off = (CELL_SIZE - 14) / 2;
                        g.setColor(DOOR_COLOR);
                        g.fillRect(x + off, y + off, 14, 14);
                    }
                }
            }
        }
    }

    // True when the cell is inside the span of vision of any hunter present on the
    // current level: the wanderer (levels one and three) and/or the guard (levels
    // two and three). On level three both hunters exist, so the cell is tinted when
    // either one can see it.
    private boolean isInAnyVision(int r, int c) {
        Wanderer wanderer = logic.getWanderer();
        if (wanderer != null && wanderer.isInVision(r, c)) {
            return true;
        }
        Guard guard = logic.getGuard();
        if (guard != null && guard.isInVision(r, c)) {
            return true;
        }
        return false;
    }

    // Formats an elapsed time in milliseconds as "mm:ss.d" (minutes, seconds, and
    // tenths of a second) for both the HUD timer and the HighScore.text records.
    private String formatTime(long ms) {
        long tenths = Math.round(ms / 100.0);
        long minutes = tenths / 600;
        long seconds = (tenths / 10) % 60;
        long tenth = tenths % 10;
        return String.format("%02d:%02d.%d", minutes, seconds, tenth);
    }

    // Prompts a winning level-three player for their name (the Swing dialog stays
    // here in GamePanel) and hands the elapsed time and name to HighScoreTable,
    // which appends the "[time] [name]" line to HighScore.text and keeps the
    // board sorted fastest-first through Memory. A canceled or blank name is
    // stored as empty so a genuine win is never silently dropped; an I/O failure
    // is reported with a dialog but never crashes the game.
    private void promptAndRecordScore(long elapsedMs) {
        String name = JOptionPane.showInputDialog(this,
                "You beat level 3! Enter your name for the high score:",
                "High Score", JOptionPane.PLAIN_MESSAGE);
        if (name == null) {
            name = "";
        }
        if (!HighScoreTable.recordWin(elapsedMs, name)) {
            JOptionPane.showMessageDialog(this,
                    "Could not save the high score.",
                    "High Score Error", JOptionPane.WARNING_MESSAGE);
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
