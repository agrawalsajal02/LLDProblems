package razorpay.inmemorydb;

import java.util.LinkedHashMap;
import java.util.Map;

public class Row {
    private final long rowId;
    private final Map<String, Object> values;

    public Row(long rowId, Map<String, Object> values) {
        this.rowId = rowId;
        this.values = new LinkedHashMap<>(values);
    }

    public long getRowId() {
        return rowId;
    }

    public Object get(String column) {
        return values.get(column);
    }

    public Map<String, Object> asMap() {
        return values;
    }

    void put(String column, Object value) {
        values.put(column, value);
    }

    @Override
    public String toString() {
        return "Row#" + rowId + values;
    }
}
