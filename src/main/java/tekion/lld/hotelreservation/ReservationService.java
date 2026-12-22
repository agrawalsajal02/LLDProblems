package tekion.lld.hotelreservation;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/** Write path: correctness over speed. */
public final class ReservationService {
    private record RequestKey(String guestId, String idempotencyKey) {
    }

    private final HotelRepository hotels;
    private final ReservationListener listener;
    private final Clock clock;
    private final Map<String, Reservation> reservationsById = new ConcurrentHashMap<>();
    private final Map<RequestKey, Reservation> reservationsByRequest = new ConcurrentHashMap<>();
    private final AtomicLong nextId = new AtomicLong(1);

    public ReservationService(HotelRepository hotels, ReservationListener listener, Clock clock) {
        this.hotels = hotels;
        this.listener = listener;
        this.clock = clock;
    }

    /** Safe to retry: the same key returns the original reservation and consumes nothing more. */
    public Reservation book(BookingRequest request) {
        RequestKey key = new RequestKey(request.guestId(), request.idempotencyKey());
        AtomicBoolean created = new AtomicBoolean();

        // computeIfAbsent runs once per key even if two retries arrive together.
        // If create() throws, nothing is stored, so the guest can try again with the same key.
        Reservation reservation = reservationsByRequest.computeIfAbsent(key, k -> {
            created.set(true);
            return create(request);
        });

        if (!reservation.request().equals(request)) {
            throw new IllegalArgumentException("Idempotency key was already used for a different booking");
        }
        if (created.get()) {
            listener.onConfirmed(reservation);
        }
        return reservation;
    }

    private Reservation create(BookingRequest request) {
        if (request.stay().checkIn().isBefore(LocalDate.now(clock))) {
            throw new IllegalArgumentException("Check-in is in the past: " + request.stay().checkIn());
        }
        Hotel hotel = hotels.get(request.hotelId());
        RoomType roomType = hotel.roomType(request.roomTypeId());
        long totalPrice = roomType.reserve(request.stay(), request.rooms());

        Reservation reservation =
            new Reservation("RES" + nextId.getAndIncrement(), request, hotel, roomType, totalPrice);
        reservationsById.put(reservation.id(), reservation);
        return reservation;
    }

    /** Cancelling twice is allowed: the second call changes nothing and sends no second alert. */
    public Reservation cancel(String reservationId, String guestId) {
        Reservation reservation = get(reservationId, guestId);
        if (reservation.status() == ReservationStatus.CANCELLED) {
            return reservation;
        }
        if (!LocalDate.now(clock).isBefore(reservation.stay().checkIn())) {
            throw new IllegalStateException("Cannot cancel on or after the check-in date");
        }
        if (reservation.markCancelled()) {
            reservation.roomType().release(reservation.stay(), reservation.rooms());
            listener.onCancelled(reservation);
        }
        return reservation;
    }

    public Reservation get(String reservationId, String guestId) {
        Reservation reservation = reservationsById.get(reservationId);
        // Same error for "not yours" and "does not exist", so ids of other guests are not revealed.
        if (reservation == null || !reservation.guestId().equals(guestId)) {
            throw new NoSuchElementException("Reservation not found: " + reservationId);
        }
        return reservation;
    }

    /** Past, upcoming and cancelled reservations, latest check-in first. */
    public List<Reservation> history(String guestId) {
        return reservationsById.values().stream()
            .filter(reservation -> reservation.guestId().equals(guestId))
            .sorted(Comparator.comparing((Reservation r) -> r.stay().checkIn()).reversed())
            .toList();
    }
}
