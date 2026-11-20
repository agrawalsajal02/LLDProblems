package razorpay.photosharing.model;

import java.util.LinkedHashSet;
import java.util.Set;

public class User {
    private final String id;
    private final String displayName;
    private final Set<String> following = new LinkedHashSet<>();

    public User(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void follow(String otherUserId) {
        if (!otherUserId.equals(id)) {
            following.add(otherUserId);
        }
    }

    public Set<String> getFollowing() {
        return following;
    }
}
