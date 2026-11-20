package razorpay.photosharing;

import razorpay.photosharing.model.Photo;

import java.util.List;
import java.util.Set;

/** "C" in MVC — translates user intents into service calls and hands results to the view. */
public class PhotoController {
    private final PhotoSharingService service;
    private final PhotoFeedView view;

    public PhotoController(PhotoSharingService service, PhotoFeedView view) {
        this.service = service;
        this.view = view;
    }

    public Photo upload(String userId, String imageUrl, String caption, Set<String> tags) {
        return service.uploadPhoto(userId, imageUrl, caption, tags);
    }

    public void like(String userId, String photoId) {
        service.likePhoto(userId, photoId);
    }

    public void comment(String userId, String photoId, String text) {
        service.addComment(userId, photoId, text);
    }

    public void follow(String userId, String otherUserId) {
        service.follow(userId, otherUserId);
    }

    public void showFeed(String userId) {
        List<Photo> feed = service.viewFeed(userId);
        view.renderFeed(userId, feed);
    }

    public void search(String tag) {
        view.renderSearchResults(tag, service.searchByTag(tag));
    }
}
