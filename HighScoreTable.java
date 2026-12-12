import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * HighScoreTable class
 * Pure-logic gateway to the HighScore.text file (no Swing or AWT). It only
 * records runs that the caller declares as wins, storing each as a
 * "[time] [name]" line. On every new entry the file is re-parsed into a
 * Memory, which sorts the times shortest-to-longest and trims the board to the
 * top ten; the sorted result is then written back to HighScore.text.
 *
 * @author vu118
 * @version Dec 11, 2026
 */
class HighScoreTable {
    // The file holding one "[time] [name]" record per line.
    private static final String FILE_NAME = "HighScore.text";

    // Records a winning run: appends the entry, lets Memory sort and trim the
    // whole board, and rewrites HighScore.text. Returns false if the file could
    // not be read or written so the caller can surface the failure without the
    // game crashing.
    static boolean recordWin(long timeMs, String name) {
        Memory memory = new Memory();
        Path path = Path.of(FILE_NAME);
        // Load any existing records first so the new entry merges into the board.
        try {
            if (Files.exists(path)) {
                for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                    memory.load(line);
                }
            }
        } catch (IOException e) {
            return false;
        }
        // Add the new win, then sort shortest-first and trim to the top ten.
        memory.record(timeMs, name);
        try {
            List<String> lines = memory.toLines();
            Files.write(path, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return false;
        }
        return true;
    }

    // Reads HighScore.text and returns its records as text lines (already sorted
    // shortest-to-longest by the last write), or an empty list when the file is
    // missing or unreadable. Provided for any future "show the board" view in
    // GamePanel without exposing Memory to the UI layer.
    static List<String> currentBoard() {
        Path path = Path.of(FILE_NAME);
        try {
            if (Files.exists(path)) {
                return Files.readAllLines(path, StandardCharsets.UTF_8).stream()
                        .filter(line -> !line.isBlank())
                        .toList();
            }
        } catch (IOException e) {
            // Treat an unreadable file as an empty board.
        }
        return List.of();
    }
}
