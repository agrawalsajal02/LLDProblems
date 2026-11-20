package razorpay.photosharing.model;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class Photo {
    private final String id;
    private final String ownerId;
    private final String imageUrl;
    private String caption;
    private final Set<String> tags = new LinkedHashSet<>();
    private final Set<String> likedBy = new LinkedHashSet<>();
    private final List<Comment> comments = new ArrayList<>();
    private final Instant uploadedAt = Instant.now();

    public Photo(String id, String ownerId, String imageUrl, String caption, Set<String> tags) {
        this.id = id;
        this.ownerId = ownerId;
        this.imageUrl = imageUrl;
        this.caption = caption;
        this.tags.addAll(tags);
    }

    public String getId() {
        return id;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public String getCaption() {
        return caption;
    }

    public void setCaption(String caption) {
        this.caption = caption;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void addTags(Set<String> newTags) {
        tags.addAll(newTags);
    }

    public boolean like(String userId) {
        return likedBy.add(userId);
    }

    public boolean unlike(String userId) {
        return likedBy.remove(userId);
    }

    public int likeCount() {
        return likedBy.size();
    }

    public void addComment(Comment comment) {
        comments.add(comment);
    }

    public List<Comment> getComments() {
        return comments;
    }

    public Instant getUploadedAt() {
        return uploadedAt;
    }

    @Override
    public String toString() {
        return String.format("Photo[%s] by %s caption='%s' tags=%s likes=%d comments=%d",
                id, ownerId, caption, tags, likeCount(), comments.size());
    }
}
