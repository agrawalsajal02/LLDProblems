package razorpay.photosharing.model;

import java.time.Instant;

public class Comment {
    private final String authorId;
    private final String text;
    private final Instant postedAt = Instant.now();

    public Comment(String authorId, String text) {
        this.authorId = authorId;
        this.text = text;
    }

    public String getAuthorId() {
        return authorId;
    }

    public String getText() {
        return text;
    }

    @Override
    public String toString() {
        return authorId + ": " + text;
    }
}
