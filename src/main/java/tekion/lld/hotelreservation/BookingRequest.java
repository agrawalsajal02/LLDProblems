package tekion.lld.hotelreservation;

import java.util.Objects;

/** The client creates one idempotencyKey per booking attempt and sends the same key on every retry. */
public record BookingRequest(
    String idempotencyKey,
    String guestId,
    String hotelId,
    String roomTypeId,
    StayPeriod stay,
    int rooms
) {
    public BookingRequest {
        Objects.requireNonNull(idempotencyKey, "idempotencyKey");
        Objects.requireNonNull(guestId, "guestId");
        Objects.requireNonNull(stay, "stay");
        if (rooms <= 0) {
            throw new IllegalArgumentException("rooms must be positive: " + rooms);
        }
    }
}
