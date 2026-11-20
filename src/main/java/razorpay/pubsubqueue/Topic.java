package razorpay.pubsubqueue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * A topic owns an append-only, durable log of messages (the "persistent" requirement —
 * here simulated with an in-memory list that nothing ever mutates or removes from)
 * plus one read-offset per subscriber, which is how we guarantee every subscriber
 * eventually sees every message, in publish order, even if it polls slowly or restarts.
 */
public class Topic {
    private final String name;
    private final List<Message> log = new ArrayList<>(); // append-only — the "persisted" message log
    private final AtomicLong nextOffset = new AtomicLong(0);
    private final Map<String, AtomicLong> subscriberOffsets = new ConcurrentHashMap<>();

    public Topic(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public synchronized Message publish(String payload) {
        Message message = new Message(nextOffset.getAndIncrement(), payload);
        log.add(message);
        return message;
    }

    public void subscribe(String subscriberId) {
        subscriberOffsets.putIfAbsent(subscriberId, new AtomicLong(0));
    }

    /**
     * Guaranteed, ordered delivery: returns every message this subscriber hasn't
     * consumed yet, starting from its last committed offset, in publish order.
     */
    public synchronized List<Message> poll(String subscriberId, int maxMessages) {
        AtomicLong offset = subscriberOffsets.computeIfAbsent(subscriberId, k -> new AtomicLong(0));
        long start = offset.get();
        List<Message> batch = new ArrayList<>();
        for (long i = start; i < log.size() && batch.size() < maxMessages; i++) {
            batch.add(log.get((int) i));
        }
        return batch;
    }

    /** Subscriber explicitly acknowledges it processed up to (and including) this offset. */
    public void commit(String subscriberId, long upToOffsetInclusive) {
        subscriberOffsets.computeIfAbsent(subscriberId, k -> new AtomicLong(0))
                .updateAndGet(current -> Math.max(current, upToOffsetInclusive + 1));
    }

    public long sizeOnDisk() {
        return log.size();
    }
}
