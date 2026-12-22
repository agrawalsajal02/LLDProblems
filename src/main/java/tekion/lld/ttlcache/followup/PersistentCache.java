package tekion.lld.ttlcache.followup;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import tekion.lld.ttlcache.Cache;

/**
 * Decorator: appends every state change to a log and replays it on startup.
 * Time is an argument, not a system call, so replaying the same calls rebuilds the same state.
 */
public final class PersistentCache implements Cache {
    private final Cache delegate;
    private final Path log;

    /** The delegate must be empty; its content is restored from the log. */
    public PersistentCache(Cache delegate, Path log) {
        this.delegate = delegate;
        this.log = log;
        try {
            recover();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void put(String key, int value, int ttl, int now) {
        // Apply first: a call rejected by validation must never reach the log.
        delegate.put(key, value, ttl, now);
        append("PUT " + key + " " + value + " " + ttl + " " + now);
    }

    @Override
    public int get(String key, int now) {
        return delegate.get(key, now);
    }

    @Override
    public boolean remove(String key, int now) {
        boolean removed = delegate.remove(key, now);
        if (removed) {
            append("REMOVE " + key + " " + now);
        }
        return removed;
    }

    @Override
    public int size(int now) {
        return delegate.size(now);
    }

    private void append(String record) {
        try {
            Files.write(log, (record + "\n").getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void recover() throws IOException {
        if (!Files.exists(log)) {
            return;
        }
        String content = new String(Files.readAllBytes(log), StandardCharsets.UTF_8);
        // A crash in the middle of a write leaves a last line without '\n': drop it.
        String complete = content.substring(0, content.lastIndexOf('\n') + 1);
        if (complete.length() < content.length()) {
            Files.write(log, complete.getBytes(StandardCharsets.UTF_8));
        }
        for (String line : complete.split("\n")) {
            if (!line.isEmpty()) {
                replay(line.split(" "));
            }
        }
    }

    private void replay(String[] record) {
        if (record[0].equals("PUT")) {
            delegate.put(record[1], Integer.parseInt(record[2]),
                Integer.parseInt(record[3]), Integer.parseInt(record[4]));
        } else {
            delegate.remove(record[1], Integer.parseInt(record[2]));
        }
    }
}
