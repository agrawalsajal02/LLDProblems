package tekion.lld.hotelreservation;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Half-open range [checkIn, checkOut): the check-out night is not consumed. */
public record StayPeriod(LocalDate checkIn, LocalDate checkOut) {
    private static final int MAX_NIGHTS = 30;

    public StayPeriod {
        long nights = ChronoUnit.DAYS.between(checkIn, checkOut);
        if (nights < 1 || nights > MAX_NIGHTS) {
            throw new IllegalArgumentException("Stay must be 1 to " + MAX_NIGHTS + " nights: " + nights);
        }
    }

    public List<LocalDate> nights() {
        return checkIn.datesUntil(checkOut).toList();
    }
}
