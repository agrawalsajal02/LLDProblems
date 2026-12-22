package tekion.lld.hotelreservation;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import java.util.concurrent.RejectedExecutionException;

/** Sends in the background. A slow or broken channel never delays or fails a booking. */
public final class NotificationService implements ReservationListener {
    private static final Set<ChannelType> DEFAULT_CHANNELS = Set.of(ChannelType.IN_APP, ChannelType.EMAIL);

    private final Map<ChannelType, NotificationChannel> channels = new EnumMap<>(ChannelType.class);
    private final Map<String, Set<ChannelType>> preferences = new ConcurrentHashMap<>();
    private final Executor executor;

    public NotificationService(List<NotificationChannel> channels, Executor executor) {
        for (NotificationChannel channel : channels) {
            this.channels.put(channel.type(), channel);
        }
        this.executor = executor;
    }

    public void setPreferences(String guestId, Set<ChannelType> channelTypes) {
        preferences.put(guestId, Set.copyOf(channelTypes));
    }

    @Override
    public void onConfirmed(Reservation reservation) {
        notifyGuest(reservation, "Booking confirmed");
    }

    @Override
    public void onCancelled(Reservation reservation) {
        notifyGuest(reservation, "Booking cancelled");
    }

    private void notifyGuest(Reservation reservation, String title) {
        String guestId = reservation.guestId();
        String message = title + " [" + reservation.id() + "]: " + reservation.roomTypeName() + " at "
            + reservation.hotelName() + ", " + reservation.stay().checkIn() + " to " + reservation.stay().checkOut();

        for (ChannelType type : preferences.getOrDefault(guestId, DEFAULT_CHANNELS)) {
            NotificationChannel channel = channels.get(type);
            if (channel == null) {
                continue;
            }
            try {
                executor.execute(() -> sendSafely(channel, guestId, message));
            } catch (RejectedExecutionException e) {
                logFailure(type, e);
            }
        }
    }

    private void sendSafely(NotificationChannel channel, String guestId, String message) {
        try {
            channel.send(guestId, message);
        } catch (RuntimeException e) {
            logFailure(channel.type(), e); // production: retry with backoff, then dead-letter queue
        }
    }

    private void logFailure(ChannelType type, RuntimeException e) {
        System.out.println("  " + type + " notification failed: " + e.getMessage());
    }
}
