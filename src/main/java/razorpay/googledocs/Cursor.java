package razorpay.googledocs;

/** Immutable (row, column) position — row is a line index, column is a character offset within that line. */
public class Cursor {
    private final int row;
    private final int column;

    public Cursor(int row, int column) {
        this.row = row;
        this.column = column;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }

    @Override
    public String toString() {
        return "(row=" + row + ", col=" + column + ")";
    }
}
