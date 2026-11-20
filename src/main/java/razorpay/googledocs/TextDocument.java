package razorpay.googledocs;

import java.util.ArrayList;
import java.util.List;

/**
 * Implements the actual ask: "Append, Replace, Arrow keys, Page Up/Down navigation"
 * (Senior SDE, Oct 2024). The document is a list of lines; the cursor is a (row, col)
 * pair clamped to valid positions after every move, exactly like a real editor.
 */
public class TextDocument {

    private final List<StringBuilder> lines = new ArrayList<>();
    private Cursor cursor = new Cursor(0, 0);
    private final int viewportHeight; // how many lines one "page" covers, for Page Up/Down

    public TextDocument(int viewportHeight) {
        this.viewportHeight = Math.max(1, viewportHeight);
        lines.add(new StringBuilder());
    }

    /** Append text at the end of the document; text containing '\n' creates new lines. */
    public void append(String text) {
        for (char ch : text.toCharArray()) {
            if (ch == '\n') {
                lines.add(new StringBuilder());
            } else {
                lines.get(lines.size() - 1).append(ch);
            }
        }
        cursor = new Cursor(lines.size() - 1, lines.get(lines.size() - 1).length());
    }

    /** Replace every occurrence of {@code target} with {@code replacement}, line by line. */
    public int replace(String target, String replacement) {
        if (target.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (StringBuilder line : lines) {
            String original = line.toString();
            String updated = original.replace(target, replacement);
            if (!updated.equals(original)) {
                count += countOccurrences(original, target);
                line.setLength(0);
                line.append(updated);
            }
        }
        cursor = clamp(cursor.getRow(), cursor.getColumn());
        return count;
    }

    /** Arrow-key navigation: UP/DOWN move between lines (preserving column where possible), LEFT/RIGHT move within/across lines. */
    public Cursor moveCursor(Direction direction) {
        int row = cursor.getRow();
        int col = cursor.getColumn();
        switch (direction) {
            case UP:
                row = Math.max(0, row - 1);
                break;
            case DOWN:
                row = Math.min(lines.size() - 1, row + 1);
                break;
            case LEFT:
                if (col > 0) {
                    col--;
                } else if (row > 0) {
                    row--;
                    col = lines.get(row).length();
                }
                break;
            case RIGHT:
                if (col < lines.get(row).length()) {
                    col++;
                } else if (row < lines.size() - 1) {
                    row++;
                    col = 0;
                }
                break;
        }
        cursor = clamp(row, col);
        return cursor;
    }

    /** Page Up — jumps the cursor up by one viewport's worth of lines. */
    public Cursor pageUp() {
        cursor = clamp(cursor.getRow() - viewportHeight, cursor.getColumn());
        return cursor;
    }

    /** Page Down — jumps the cursor down by one viewport's worth of lines. */
    public Cursor pageDown() {
        cursor = clamp(cursor.getRow() + viewportHeight, cursor.getColumn());
        return cursor;
    }

    public Cursor getCursor() {
        return cursor;
    }

    public List<String> getLines() {
        List<String> snapshot = new ArrayList<>();
        for (StringBuilder line : lines) {
            snapshot.add(line.toString());
        }
        return snapshot;
    }

    private Cursor clamp(int row, int col) {
        int clampedRow = Math.max(0, Math.min(row, lines.size() - 1));
        int clampedCol = Math.max(0, Math.min(col, lines.get(clampedRow).length()));
        return new Cursor(clampedRow, clampedCol);
    }

    private static int countOccurrences(String text, String target) {
        int count = 0;
        int idx = 0;
        while ((idx = text.indexOf(target, idx)) != -1) {
            count++;
            idx += target.length();
        }
        return count;
    }
}
