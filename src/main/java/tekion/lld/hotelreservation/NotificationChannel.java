package tekion.lld.hotelreservation;

/** Strategy: one implementation per way of reaching a guest. */
public interface NotificationChannel {
    ChannelType type();

    void send(String guestId, String message);
}
