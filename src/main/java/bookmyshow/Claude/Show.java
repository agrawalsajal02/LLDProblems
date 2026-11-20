package bookmyshow.Claude;

import java.time.LocalDateTime;

public final class Show {
    private final String showId;
    private final String movieId;
    private final String theatreId;
    private final String screenId;
    private final LocalDateTime startTime;

    public Show(String showId, String movieId, String theatreId, String screenId, LocalDateTime startTime) {
        this.showId = showId;
        this.movieId = movieId;
        this.theatreId = theatreId;
        this.screenId = screenId;
        this.startTime = startTime;
    }

    public String getShowId() {
        return showId;
    }

    public String getMovieId() {
        return movieId;
    }

    public String getTheatreId() {
        return theatreId;
    }

    public String getScreenId() {
        return screenId;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }
}
