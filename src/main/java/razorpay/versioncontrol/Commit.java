package razorpay.versioncontrol;

import java.time.Instant;
import java.util.Collections;
import java.util.Map;
import java.util.TreeMap;

/** An immutable snapshot of every tracked file's content at the moment of commit. */
public class Commit {
    private final String id;
    private final String message;
    private final String parentId; // null for the very first commit
    private final Instant timestamp;
    private final Map<String, String> snapshot; // filename -> content

    public Commit(String id, String message, String parentId, Map<String, String> snapshot) {
        this.id = id;
        this.message = message;
        this.parentId = parentId;
        this.timestamp = Instant.now();
        this.snapshot = Collections.unmodifiableMap(new TreeMap<>(snapshot));
    }

    public String getId() {
        return id;
    }

    public String getMessage() {
        return message;
    }

    public String getParentId() {
        return parentId;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public Map<String, String> getSnapshot() {
        return snapshot;
    }
}
