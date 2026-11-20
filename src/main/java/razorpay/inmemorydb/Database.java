package razorpay.inmemorydb;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Implements both prompts that asked for the same thing in different words:
 * "Design and code a database" (1.5h live coding) and "In-memory relational DB —
 * tables, schema, CRUD, indexing, query execution".
 */
public class Database {
    private final Map<String, Table> tables = new ConcurrentHashMap<>();

    public Table createTable(String name, List<Column> schema) {
        Table table = new Table(name, schema);
        if (tables.putIfAbsent(name, table) != null) {
            throw new IllegalArgumentException("Table already exists: " + name);
        }
        return table;
    }

    public Table table(String name) {
        Table table = tables.get(name);
        if (table == null) {
            throw new IllegalArgumentException("No such table: " + name);
        }
        return table;
    }
}
