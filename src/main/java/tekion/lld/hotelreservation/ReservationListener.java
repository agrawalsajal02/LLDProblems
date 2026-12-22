package tekion.lld.hotelreservation;

/** Observer: booking code does not know who reacts to a reservation change. */
public interface ReservationListener {
    void onConfirmed(Reservation reservation);

    void onCancelled(Reservation reservation);
}
