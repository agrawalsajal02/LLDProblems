package bookmyshow.Claude;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public final class MovieBookingService {
    private final Map<String, Movie> moviesById = new HashMap<>();
    private final Map<String, Theatre> theatresById = new HashMap<>();
    private final Map<String, Show> showsById = new HashMap<>();
    private final Map<String, Map<String, ShowSeat>> showSeatsByShowId = new HashMap<>();
    private final Map<String, Booking> bookingsById = new HashMap<>();
    private final Map<String, Ticket> ticketsById = new HashMap<>();

    public void addMovie(Movie movie) {
        moviesById.put(movie.getMovieId(), movie);
    }

    public void addTheatre(Theatre theatre) {
        theatresById.put(theatre.getTheatreId(), theatre);
    }

    public void addShow(Show show) {
        validateMovieAndScreen(show);
        showsById.put(show.getShowId(), show);
        showSeatsByShowId.put(show.getShowId(), createShowSeats(show));
    }

    public List<Movie> getMoviesByCity(City city) {
        return showsById.values().stream()
            .filter(show -> theatresById.get(show.getTheatreId()).getCity() == city)
            .map(show -> moviesById.get(show.getMovieId()))
            .distinct()
            .collect(Collectors.toList());
    }

    public List<TheatreShows> getTheatresAndShows(String movieId, City city, LocalDate date) {
        Map<String, List<Show>> showsByTheatre = new LinkedHashMap<>();
        for (Show show : showsById.values()) {
            Theatre theatre = theatresById.get(show.getTheatreId());
            boolean sameMovie = show.getMovieId().equals(movieId);
            boolean sameCity = theatre.getCity() == city;
            boolean sameDate = show.getStartTime().toLocalDate().equals(date);
            if (sameMovie && sameCity && sameDate) {
                showsByTheatre.computeIfAbsent(theatre.getTheatreId(), ignored -> new ArrayList<>()).add(show);
            }
        }

        return showsByTheatre.entrySet().stream()
            .map(entry -> new TheatreShows(theatresById.get(entry.getKey()), entry.getValue()))
            .collect(Collectors.toList());
    }

    public List<ShowSeat> getAvailableSeats(String showId) {
        return getShowSeatMap(showId).values().stream()
            .filter(showSeat -> showSeat.getStatus() == SeatStatus.AVAILABLE)
            .collect(Collectors.toList());
    }

    public synchronized Booking createBooking(String userId, String showId, List<String> seatIds) {
        if (seatIds == null || seatIds.isEmpty()) {
            throw new IllegalArgumentException("At least one seat is required");
        }

        Map<String, ShowSeat> showSeats = getShowSeatMap(showId);
        BigDecimal amount = BigDecimal.ZERO;
        for (String seatId : seatIds) {
            ShowSeat showSeat = getShowSeat(showSeats, seatId);
            showSeat.lock();
            amount = amount.add(showSeat.getPrice());
        }

        Booking booking = new Booking(newId("B"), userId, showId, seatIds, amount);
        bookingsById.put(booking.getBookingId(), booking);
        return booking;
    }

    public synchronized Ticket confirmBooking(String bookingId) {
        Booking booking = getBooking(bookingId);
        Map<String, ShowSeat> showSeats = getShowSeatMap(booking.getShowId());
        for (String seatId : booking.getSeatIds()) {
            getShowSeat(showSeats, seatId).book();
        }

        Ticket ticket = new Ticket(newId("T"), booking.getBookingId(), booking.getShowId(), booking.getSeatIds());
        ticketsById.put(ticket.getTicketId(), ticket);
        booking.confirm(ticket);
        return ticket;
    }

    public synchronized Booking bookSeats(String userId, String showId, List<String> seatIds) {
        Booking booking = createBooking(userId, showId, seatIds);
        confirmBooking(booking.getBookingId());
        return booking;
    }

    public synchronized void cancelPendingBooking(String bookingId) {
        Booking booking = getBooking(bookingId);
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalArgumentException("Only pending bookings can be cancelled");
        }

        Map<String, ShowSeat> showSeats = getShowSeatMap(booking.getShowId());
        for (String seatId : booking.getSeatIds()) {
            getShowSeat(showSeats, seatId).release();
        }
        booking.cancel();
    }

    public Map<String, Ticket> getTicketsById() {
        return Collections.unmodifiableMap(ticketsById);
    }

    private void validateMovieAndScreen(Show show) {
        if (!moviesById.containsKey(show.getMovieId())) {
            throw new IllegalArgumentException("Movie not found: " + show.getMovieId());
        }
        Theatre theatre = theatresById.get(show.getTheatreId());
        if (theatre == null) {
            throw new IllegalArgumentException("Theatre not found: " + show.getTheatreId());
        }
        theatre.getScreen(show.getScreenId());
    }

    private Map<String, ShowSeat> createShowSeats(Show show) {
        Theatre theatre = theatresById.get(show.getTheatreId());
        Screen screen = theatre.getScreen(show.getScreenId());
        Map<String, ShowSeat> showSeats = new LinkedHashMap<>();
        for (Seat seat : screen.getSeats()) {
            showSeats.put(seat.getSeatId(), new ShowSeat(show.getShowId(), seat, priceFor(seat.getSeatType())));
        }
        return showSeats;
    }

    private BigDecimal priceFor(SeatType seatType) {
        switch (seatType) {
            case SILVER:
                return BigDecimal.valueOf(180);
            case GOLD:
                return BigDecimal.valueOf(250);
            case PLATINUM:
                return BigDecimal.valueOf(350);
            default:
                throw new IllegalArgumentException("Unsupported seat type: " + seatType);
        }
    }

    private Map<String, ShowSeat> getShowSeatMap(String showId) {
        Map<String, ShowSeat> showSeats = showSeatsByShowId.get(showId);
        if (showSeats == null) {
            throw new IllegalArgumentException("Show not found: " + showId);
        }
        return showSeats;
    }

    private ShowSeat getShowSeat(Map<String, ShowSeat> showSeats, String seatId) {
        ShowSeat showSeat = showSeats.get(seatId);
        if (showSeat == null) {
            throw new IllegalArgumentException("Seat does not exist for selected show: " + seatId);
        }
        return showSeat;
    }

    private Booking getBooking(String bookingId) {
        Booking booking = bookingsById.get(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Booking not found: " + bookingId);
        }
        return booking;
    }

    private String newId(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8);
    }
}
