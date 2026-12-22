package tekion.lld.hotelreservation;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/** Stores messages so that the app can show them in the guest's inbox. */
public final class InAppChannel implements NotificationChannel {
    private final Map<String, List<String>> inboxByGuest = new ConcurrentHashMap<>();

    @Override
    public ChannelType type() {
        return ChannelType.IN_APP;
    }

    @Override
    public void send(String guestId, String message) {
        inboxByGuest.computeIfAbsent(guestId, id -> new CopyOnWriteArrayList<>()).add(message);
    }

    public List<String> inbox(String guestId) {
        return List.copyOf(inboxByGuest.getOrDefault(guestId, List.of()));
    }
}
