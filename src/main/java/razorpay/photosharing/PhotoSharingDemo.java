package razorpay.photosharing;

import java.util.Set;

/**
 * Demo for: "Photo-sharing app — 6 features + bonus, MVC & Singleton patterns" (SDE-1, Oct 2024, Selected).
 * Features exercised: upload, edit caption/tags, like, comment, follow, feed + bonus tag search.
 */
public class PhotoSharingDemo {
    public static void main(String[] args) {
        PhotoSharingService service = PhotoSharingService.getInstance(); // Singleton
        PhotoController controller = new PhotoController(service, new PhotoFeedView());

        service.registerUser("alice", "Alice");
        service.registerUser("bob", "Bob");
        service.registerUser("carol", "Carol");

        var p1 = controller.upload("bob", "https://img/1.jpg", "Sunset at Marina", Set.of("travel", "sunset"));
        controller.upload("carol", "https://img/2.jpg", "New keyboard day", Set.of("tech", "setup"));

        service.editPhoto(p1.getId(), "Sunset at Marina Beach 🌅", Set.of("photography"));
        controller.like("alice", p1.getId());
        controller.comment("alice", p1.getId(), "Gorgeous shot!");

        controller.follow("alice", "bob");
        controller.follow("alice", "carol");

        controller.showFeed("alice");

        System.out.println();
        controller.search("photography");

        System.out.println("\nSingleton check -> same instance: " + (service == PhotoSharingService.getInstance()));
    }
}
