package razorpay.inmemorydb;

/** A single equality predicate: WHERE column = value. Composable query engines build on top of this. */
public class Condition {
    private final String column;
    private final Object value;

    private Condition(String column, Object value) {
        this.column = column;
        this.value = value;
    }

    public static Condition equals(String column, Object value) {
        return new Condition(column, value);
    }

    public String getColumn() {
        return column;
    }

    public boolean matches(Row row) {
        Object actual = row.get(column);
        return actual == null ? value == null : actual.equals(value);
    }

    public Object getValue() {
        return value;
    }
}
