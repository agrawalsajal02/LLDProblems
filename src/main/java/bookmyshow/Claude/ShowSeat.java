package bookmyshow.Claude;

import java.math.BigDecimal;

public final class ShowSeat {
    private final String showId;
    private final Seat seat;
    private SeatStatus status;
    private final BigDecimal price;

    public ShowSeat(String showId, Seat seat, BigDecimal price) {
        this.showId = showId;
        this.seat = seat;
        this.price = price;
        this.status = SeatStatus.AVAILABLE;
    }

    public String getShowId() {
        return showId;
    }

    public Seat getSeat() {
        return seat;
    }

    public SeatStatus getStatus() {
        return status;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void lock() {
        if (status != SeatStatus.AVAILABLE) {
            throw new IllegalArgumentException("Seat is not available: " + seat.getSeatId());
        }
        status = SeatStatus.LOCKED;
    }

    public void book() {
        if (status != SeatStatus.LOCKED) {
            throw new IllegalArgumentException("Seat must be locked before booking: " + seat.getSeatId());
        }
        status = SeatStatus.BOOKED;
    }

    public void release() {
        if (status == SeatStatus.LOCKED) {
            status = SeatStatus.AVAILABLE;
        }
    }
}
