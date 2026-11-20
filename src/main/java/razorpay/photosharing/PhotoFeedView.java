package razorpay.photosharing;

import razorpay.photosharing.model.Photo;

import java.util.List;

/** "V" in MVC — purely renders data handed to it; never talks to the service directly. */
public class PhotoFeedView {

    public void renderFeed(String forUser, List<Photo> photos) {
        System.out.println("Feed for " + forUser + " (" + photos.size() + " post(s)):");
        if (photos.isEmpty()) {
            System.out.println("  (nothing yet — follow someone!)");
        }
        for (Photo p : photos) {
            System.out.println("  " + p);
            p.getComments().forEach(c -> System.out.println("      comment -> " + c));
        }
    }

    public void renderSearchResults(String tag, List<Photo> photos) {
        System.out.println("Search results for #" + tag + ":");
        photos.forEach(p -> System.out.println("  " + p));
    }
}
