import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Memory class
 * Pure-logic holder for the high-score board. It parses "time name" lines
 * (time formatted as "mm:ss.d"), sorts the records from the shortest time to
 * the longest, keeps only the top-N entries, and formats them back into text
 * lines. It performs no file or Swing work; HighScoreTable feeds it lines and
 * writes the result back to HighScore.text.
 *
 * @author vu118
 * @version Dec 11, 2026
 */
class Memory {
    // Maximum number of records kept on the board (fastest times first).
    private static final int MAX_SCORES = 10;

    // One board record: an elapsed time in milliseconds and the player's name.
    private record Entry(long timeMs, String name) {
    }

    // The records currently held on the board.
    private final List<Entry> entries = new ArrayList<>();

    // Parses a single "time name" line and stores it as an entry. Blank lines and
    // lines whose time portion cannot be read are ignored so stray text does not
    // corrupt the board.
    void load(String line) {
        if (line == null || line.isBlank()) {
            return;
        }
        // The first whitespace-separated token is the time; everything after the
        // first run of spaces is the player's name.
        String[] parts = line.trim().split("\\s+", 2);
        long timeMs = parseTime(parts[0]);
        if (timeMs == Long.MAX_VALUE) {
            return;
        }
        String name = parts.length > 1 ? parts[1].trim() : "";
        entries.add(new Entry(timeMs, name));
    }

    // Adds one winning run (elapsed milliseconds + player name) to the board,
    // then re-sorts and trims so the board always holds the fastest entries first.
    void record(long timeMs, String name) {
        entries.add(new Entry(timeMs, (name == null) ? "" : name.trim()));
        sortAndTrim();
    }

    // Sorts the stored entries by time (shortest first); two entries with the same
    // time are ordered alphabetically by name so the board is stable and readable.
    // Then drops everything past the top MAX_SCORES so the board never grows
    // beyond the limit.
    private void sortAndTrim() {
        entries.sort(Comparator.comparingLong(Entry::timeMs)
                .thenComparing(Entry::name, String.CASE_INSENSITIVE_ORDER));
        while (entries.size() > MAX_SCORES) {
            entries.remove(entries.size() - 1);
        }
    }

    // Returns the board as text lines ("time name") in sorted order, ready to be
    // written back to HighScore.text.
    List<String> toLines() {
        List<String> lines = new ArrayList<>();
        for (Entry e : entries) {
            lines.add(formatTime(e.timeMs())
                    + (e.name().isEmpty() ? "" : " " + e.name()));
        }
        return lines;
    }

    // Formats an elapsed time in milliseconds as "mm:ss.d" (minutes, seconds, and
    // tenths of a second).
    private String formatTime(long ms) {
        long tenths = Math.round(ms / 100.0);
        long minutes = tenths / 600;
        long seconds = (tenths / 10) % 60;
        long tenth = tenths % 10;
        return String.format("%02d:%02d.%d", minutes, seconds, tenth);
    }

    // Parses a "mm:ss.d" time token back into milliseconds so records can be
    // sorted numerically. Returns Long.MAX_VALUE for an unparsable token.
    private long parseTime(String token) {
        try {
            String[] hm = token.trim().split(":");
            String[] sc = hm[1].split("\\.");
            long minutes = Long.parseLong(hm[0].trim());
            long seconds = Long.parseLong(sc[0].trim());
            long tenths = sc.length > 1 ? Long.parseLong(sc[1].trim()) : 0;
            return ((minutes * 60 + seconds) * 1000L) + (tenths * 100L);
        } catch (RuntimeException e) {
            return Long.MAX_VALUE;
        }
    }
}
