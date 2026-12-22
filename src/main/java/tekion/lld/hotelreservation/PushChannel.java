package tekion.lld.hotelreservation;

/** Stub: a real one would call a push provider. */
public final class PushChannel implements NotificationChannel {
    @Override
    public ChannelType type() {
        return ChannelType.PUSH;
    }

    @Override
    public void send(String guestId, String message) {
        System.out.println("  [PUSH to " + guestId + "] " + message);
    }
}
