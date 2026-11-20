package razorpay.googledocs;

import java.util.List;

/**
 * Demo for: "Google Docs implementation — Append, Replace, Arrow keys,
 * Page Up/Down navigation" (Senior SDE, Oct 2024).
 */
public class GoogleDocsDemo {
    public static void main(String[] args) {
        TextDocument doc = new TextDocument(/* viewportHeight = */ 2);

        doc.append("Hello world\nThis is Razorpay\nMachine coding round\nGoogle Docs clone\nLast line");
        System.out.println("Lines after append:");
        printLines(doc.getLines());
        System.out.println("Cursor after append: " + doc.getCursor());

        int replacedCount = doc.replace("Razorpay", "RAZORPAY");
        System.out.println("\nreplace('Razorpay' -> 'RAZORPAY'), occurrences replaced = " + replacedCount);
        printLines(doc.getLines());

        System.out.println("\nArrow-key navigation from " + doc.getCursor() + ":");
        System.out.println("  UP    -> " + doc.moveCursor(Direction.UP));
        System.out.println("  UP    -> " + doc.moveCursor(Direction.UP));
        System.out.println("  LEFT  -> " + doc.moveCursor(Direction.LEFT));
        System.out.println("  RIGHT -> " + doc.moveCursor(Direction.RIGHT));
        System.out.println("  DOWN  -> " + doc.moveCursor(Direction.DOWN));

        System.out.println("\nPage navigation (viewport height = 2):");
        System.out.println("  pageDown -> " + doc.pageDown());
        System.out.println("  pageDown -> " + doc.pageDown());
        System.out.println("  pageUp   -> " + doc.pageUp());
    }

    private static void printLines(List<String> lines) {
        for (int i = 0; i < lines.size(); i++) {
            System.out.println("  [" + i + "] " + lines.get(i));
        }
    }
}
