package bookmyshow.Claude;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class Main {
    public static void main(String[] args) {
        MovieBookingService service = new MovieBookingService();

        Movie movie = new Movie("M1", "Dune", 166, "English");
        service.addMovie(movie);

        Theatre theatre = new Theatre("TH1", "PVR Orion", City.BANGALORE);
        Screen screen = new Screen("SCR1", "Audi 1");
        for (int row = 1; row <= 2; row++) {
            for (int seatNumber = 1; seatNumber <= 5; seatNumber++) {
                SeatType type = row == 1 ? SeatType.GOLD : SeatType.SILVER;
                screen.addSeat(new Seat("R" + row + "S" + seatNumber, row, seatNumber, type));
            }
        }
        theatre.addScreen(screen);
        service.addTheatre(theatre);

        Show show = new Show("SH1", movie.getMovieId(), theatre.getTheatreId(), screen.getScreenId(),
            LocalDateTime.of(2026, 6, 7, 18, 30));
        service.addShow(show);

        List<TheatreShows> theatres = service.getTheatresAndShows(movie.getMovieId(), City.BANGALORE,
            LocalDate.of(2026, 6, 7));
        System.out.println("Theatres running movie: " + theatres.size());
        System.out.println("Available seats before booking: " + service.getAvailableSeats(show.getShowId()).size());

        Booking booking = service.bookSeats("U1", show.getShowId(), List.of("R1S1", "R1S2"));

        System.out.println("Booking status: " + booking.getStatus());
        System.out.println("Ticket id: " + booking.getTicket().getTicketId());
        System.out.println("Available seats after booking: " + service.getAvailableSeats(show.getShowId()).size());
    }
}
