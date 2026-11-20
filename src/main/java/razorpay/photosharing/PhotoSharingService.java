package razorpay.photosharing;

import razorpay.photosharing.model.Comment;
import razorpay.photosharing.model.Photo;
import razorpay.photosharing.model.User;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * Singleton "Model" service — the single source of truth for users/photos.
 * (M in MVC: holds and mutates state; Controller calls into it, View only renders.)
 *
 * Implements the 6 core features the prompt asked for, plus the bonus:
 *   1. uploadPhoto       4. addComment
 *   2. editCaptionOrTags 5. followUser
 *   3. likePhoto         6. viewFeed (photos from people you follow, newest first)
 *   bonus. searchByTag
 */
public final class PhotoSharingService {

    private static final PhotoSharingService INSTANCE = new PhotoSharingService();

    private final Map<String, User> users = new LinkedHashMap<>();
    private final Map<String, Photo> photos = new LinkedHashMap<>();
    private final AtomicInteger photoSequence = new AtomicInteger(1);

    private PhotoSharingService() {
    }

    public static PhotoSharingService getInstance() {
        return INSTANCE;
    }

    public User registerUser(String id, String displayName) {
        return users.computeIfAbsent(id, k -> new User(id, displayName));
    }

    /** Feature 1: upload a photo with caption + tags. */
    public Photo uploadPhoto(String ownerId, String imageUrl, String caption, Set<String> tags) {
        requireUser(ownerId);
        Photo photo = new Photo("PH-" + photoSequence.getAndIncrement(), ownerId, imageUrl, caption, tags);
        photos.put(photo.getId(), photo);
        return photo;
    }

    /** Feature 2: edit caption and/or add tags after the fact. */
    public void editPhoto(String photoId, String newCaption, Set<String> extraTags) {
        Photo photo = requirePhoto(photoId);
        if (newCaption != null) photo.setCaption(newCaption);
        if (extraTags != null) photo.addTags(extraTags);
    }

    /** Feature 3: like / unlike a photo. */
    public boolean likePhoto(String userId, String photoId) {
        requireUser(userId);
        return requirePhoto(photoId).like(userId);
    }

    /** Feature 4: comment on a photo. */
    public void addComment(String userId, String photoId, String text) {
        requireUser(userId);
        requirePhoto(photoId).addComment(new Comment(userId, text));
    }

    /** Feature 5: follow another user. */
    public void follow(String userId, String otherUserId) {
        requireUser(userId);
        requireUser(otherUserId);
        users.get(userId).follow(otherUserId);
    }

    /** Feature 6: personalised feed — photos from people you follow, newest first. */
    public List<Photo> viewFeed(String userId) {
        User user = requireUser(userId);
        return photos.values().stream()
                .filter(p -> user.getFollowing().contains(p.getOwnerId()))
                .sorted((a, b) -> b.getUploadedAt().compareTo(a.getUploadedAt()))
                .collect(Collectors.toList());
    }

    /** Bonus feature: search photos by tag. */
    public List<Photo> searchByTag(String tag) {
        String needle = tag.toLowerCase();
        return photos.values().stream()
                .filter(p -> p.getTags().stream().anyMatch(t -> t.equalsIgnoreCase(needle)))
                .collect(Collectors.toList());
    }

    private User requireUser(String userId) {
        User user = users.get(userId);
        if (user == null) throw new IllegalArgumentException("No such user: " + userId);
        return user;
    }

    private Photo requirePhoto(String photoId) {
        Photo photo = photos.get(photoId);
        if (photo == null) throw new IllegalArgumentException("No such photo: " + photoId);
        return photo;
    }

    // Exposed read-only for the View layer.
    List<Photo> allPhotos() {
        return new ArrayList<>(photos.values());
    }
}
