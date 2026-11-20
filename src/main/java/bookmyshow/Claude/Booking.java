package bookmyshow.Claude;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

public final class Booking {
    private final String bookingId;
    private final String userId;
    private final String showId;
    private final List<String> seatIds;
    private final BigDecimal amount;
    private BookingStatus status;
    private Ticket ticket;

    public Booking(String bookingId, String userId, String showId, List<String> seatIds, BigDecimal amount) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.showId = showId;
        this.seatIds = List.copyOf(seatIds);
        this.amount = amount;
        this.status = BookingStatus.PENDING;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getUserId() {
        return userId;
    }

    public String getShowId() {
        return showId;
    }

    public List<String> getSeatIds() {
        return Collections.unmodifiableList(seatIds);
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public void confirm(Ticket ticket) {
        if (status != BookingStatus.PENDING) {
            throw new IllegalArgumentException("Only pending bookings can be confirmed");
        }
        this.ticket = ticket;
        this.status = BookingStatus.CONFIRMED;
    }

    public void cancel() {
        if (status == BookingStatus.CONFIRMED) {
            throw new IllegalArgumentException("Confirmed booking cannot be cancelled by this flow");
        }
        status = BookingStatus.CANCELLED;
    }
}
