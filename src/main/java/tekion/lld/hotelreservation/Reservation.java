package tekion.lld.hotelreservation;

import java.util.concurrent.atomic.AtomicReference;

public final class Reservation {
    private final String id;
    private final BookingRequest request;
    private final Hotel hotel;
    private final RoomType roomType;
    private final long totalPrice; // fixed at booking time, later price changes do not affect it
    private final AtomicReference<ReservationStatus> status = new AtomicReference<>(ReservationStatus.CONFIRMED);

    Reservation(String id, BookingRequest request, Hotel hotel, RoomType roomType, long totalPrice) {
        this.id = id;
        this.request = request;
        this.hotel = hotel;
        this.roomType = roomType;
        this.totalPrice = totalPrice;
    }

    /** True for exactly one caller, so the rooms are released only once. */
    boolean markCancelled() {
        return status.compareAndSet(ReservationStatus.CONFIRMED, ReservationStatus.CANCELLED);
    }

    BookingRequest request() {
        return request;
    }

    RoomType roomType() {
        return roomType;
    }

    public String id() {
        return id;
    }

    public String guestId() {
        return request.guestId();
    }

    public StayPeriod stay() {
        return request.stay();
    }

    public int rooms() {
        return request.rooms();
    }

    public String hotelName() {
        return hotel.name();
    }

    public String roomTypeName() {
        return roomType.name();
    }

    public long totalPrice() {
        return totalPrice;
    }

    public ReservationStatus status() {
        return status.get();
    }

    @Override
    public String toString() {
        return id + ": " + rooms() + " x " + roomTypeName() + " at " + hotelName() + ", "
            + stay().checkIn() + " to " + stay().checkOut() + ", total " + totalPrice + ", " + status();
    }
}
