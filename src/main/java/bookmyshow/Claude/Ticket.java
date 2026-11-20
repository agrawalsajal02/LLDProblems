package bookmyshow.Claude;

import java.util.Collections;
import java.util.List;

public final class Ticket {
    private final String ticketId;
    private final String bookingId;
    private final String showId;
    private final List<String> seatIds;

    public Ticket(String ticketId, String bookingId, String showId, List<String> seatIds) {
        this.ticketId = ticketId;
        this.bookingId = bookingId;
        this.showId = showId;
        this.seatIds = List.copyOf(seatIds);
    }

    public String getTicketId() {
        return ticketId;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getShowId() {
        return showId;
    }

    public List<String> getSeatIds() {
        return Collections.unmodifiableList(seatIds);
    }
}
