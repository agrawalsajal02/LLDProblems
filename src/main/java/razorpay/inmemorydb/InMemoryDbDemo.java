package razorpay.inmemorydb;

import java.util.List;
import java.util.Map;

/**
 * Demo for: "Design and code a database" (1.5h round, Sep 2024) /
 * "In-memory relational DB — tables, schema, CRUD, indexing, query execution" (SDE-1, Aug 2024).
 */
public class InMemoryDbDemo {
    public static void main(String[] args) {
        Database db = new Database();
        Table users = db.createTable("users", List.of(
                new Column("id", Long.class),
                new Column("name", String.class),
                new Column("city", String.class)
        ));

        users.insert(Map.of("id", 1L, "name", "Alice", "city", "Bangalore"));
        users.insert(Map.of("id", 2L, "name", "Bob", "city", "Pune"));
        users.insert(Map.of("id", 3L, "name", "Carol", "city", "Bangalore"));

        System.out.println("All rows: " + users.selectAll());

        System.out.println("\nWITHOUT index, WHERE city = 'Bangalore':");
        System.out.println("  " + users.select(Condition.equals("city", "Bangalore")));

        users.createIndex("city");
        System.out.println("\nAfter createIndex(city) — same query now served from the index:");
        System.out.println("  " + users.select(Condition.equals("city", "Bangalore")));

        int updated = users.update(Condition.equals("name", "Bob"), Map.of("city", "Bangalore"));
        System.out.println("\nUpdated " + updated + " row(s); city='Bangalore' now returns:");
        System.out.println("  " + users.select(Condition.equals("city", "Bangalore")));

        int deleted = users.delete(Condition.equals("name", "Carol"));
        System.out.println("\nDeleted " + deleted + " row(s); remaining rows:");
        System.out.println("  " + users.selectAll());
    }
}
