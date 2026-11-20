package razorpay.pubsubqueue;

import java.time.Instant;

public class Message {
    private final long offset;
    private final String payload;
    private final Instant publishedAt;

    public Message(long offset, String payload) {
        this.offset = offset;
        this.payload = payload;
        this.publishedAt = Instant.now();
    }

    public long getOffset() {
        return offset;
    }

    public String getPayload() {
        return payload;
    }

    public Instant getPublishedAt() {
        return publishedAt;
    }

    @Override
    public String toString() {
        return "Message#" + offset + "='" + payload + "'";
    }
}
