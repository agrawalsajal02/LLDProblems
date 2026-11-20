package razorpay.inmemorydb;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;

/**
 * A table: ordered schema, row storage, and optional secondary indexes
 * (column -> value -> matching row ids) for O(1)-ish equality lookups —
 * the "indexing" requirement called out in the prompt.
 */
public class Table {
    private final String name;
    private final List<Column> schema;
    private final Map<Long, Row> rowsById = new LinkedHashMap<>();
    private final AtomicLong rowSequence = new AtomicLong(0);
    private final Map<String, Map<Object, Set<Long>>> indexes = new HashMap<>();

    public Table(String name, List<Column> schema) {
        this.name = name;
        this.schema = schema;
    }

    public String getName() {
        return name;
    }

    public List<Column> getSchema() {
        return schema;
    }

    /** Builds (or rebuilds) a secondary index on the given column for fast equality lookups. */
    public void createIndex(String column) {
        requireColumn(column);
        Map<Object, Set<Long>> index = new HashMap<>();
        for (Row row : rowsById.values()) {
            index.computeIfAbsent(row.get(column), k -> new HashSet<>()).add(row.getRowId());
        }
        indexes.put(column, index);
    }

    public Row insert(Map<String, Object> values) {
        for (Column col : schema) {
            if (!values.containsKey(col.getName())) {
                throw new IllegalArgumentException("Missing value for column '" + col.getName() + "'");
            }
        }
        long id = rowSequence.incrementAndGet();
        Row row = new Row(id, values);
        rowsById.put(id, row);
        indexes.forEach((col, idx) -> idx.computeIfAbsent(row.get(col), k -> new HashSet<>()).add(id));
        return row;
    }

    public int update(Condition where, Map<String, Object> changes) {
        int updated = 0;
        for (Row row : matchingRows(where)) {
            // Keep indexes consistent: remove old entries, apply changes, re-index.
            indexes.forEach((col, idx) -> {
                Set<Long> ids = idx.get(row.get(col));
                if (ids != null) ids.remove(row.getRowId());
            });
            changes.forEach(row::put);
            indexes.forEach((col, idx) -> idx.computeIfAbsent(row.get(col), k -> new HashSet<>()).add(row.getRowId()));
            updated++;
        }
        return updated;
    }

    public int delete(Condition where) {
        List<Row> toDelete = matchingRows(where);
        for (Row row : toDelete) {
            rowsById.remove(row.getRowId());
            indexes.forEach((col, idx) -> {
                Set<Long> ids = idx.get(row.get(col));
                if (ids != null) ids.remove(row.getRowId());
            });
        }
        return toDelete.size();
    }

    /** SELECT * FROM table [WHERE condition] — uses an index when one exists on the filtered column. */
    public List<Row> select(Condition where) {
        return matchingRows(where);
    }

    public List<Row> selectAll() {
        return new ArrayList<>(rowsById.values());
    }

    private List<Row> matchingRows(Condition where) {
        if (where == null) {
            return selectAll();
        }
        Map<Object, Set<Long>> index = indexes.get(where.getColumn());
        List<Row> result = new ArrayList<>();
        if (index != null) {
            // Index hit: O(1) bucket lookup instead of a full scan.
            for (Long id : index.getOrDefault(where.getValue(), Set.of())) {
                Row row = rowsById.get(id);
                if (row != null) result.add(row);
            }
        } else {
            for (Row row : rowsById.values()) {
                if (where.matches(row)) result.add(row);
            }
        }
        return result;
    }

    private void requireColumn(String name) {
        boolean exists = schema.stream().anyMatch(c -> c.getName().equals(name));
        if (!exists) {
            throw new IllegalArgumentException("No such column '" + name + "' on table " + this.name);
        }
    }
}
