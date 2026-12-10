import javax.swing.*;
import java.awt.*;

/**
 * Main class
 * Creates the SwingUtilities invoke later
 * Initializes the GamePanel object and adds sprites
 *
 * @author vu118
 * @version Dec 8, 2026
 */

public class Main {

    // Main method for the program
    public static void main(String[] args) {
        // Run the GUI
        createGUI();
    }

    /*
     * Declares the invokeLater()
     * Sets up the JFrame and GamePanel
     * Adds sprites to the GamePanel
     */
    private static void createGUI() {
        SwingUtilities.invokeLater(() -> {
            // Initialize JFrame
            JFrame frame = new JFrame("Sprite Example");

            // Initialize GamePanel to be a dark green
            GamePanel panel = new GamePanel(Color.decode("#2f7a30"));

            // Set up the frame parameters and make visible
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(panel);
            // Size the window to fit the whole map (22x22 cells of 36px plus the HUD)
            frame.setSize(22 * 36 + 220, 22 * 36);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
