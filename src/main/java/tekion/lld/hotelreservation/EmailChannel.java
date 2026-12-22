package tekion.lld.hotelreservation;

/** Stub: a real one would call an email provider. */
public final class EmailChannel implements NotificationChannel {
    @Override
    public ChannelType type() {
        return ChannelType.EMAIL;
    }

    @Override
    public void send(String guestId, String message) {
        System.out.println("  [EMAIL to " + guestId + "] " + message);
    }
}
