package bookmyshow.Claude;

import java.util.Collections;
import java.util.List;

public final class TheatreShows {
    private final Theatre theatre;
    private final List<Show> shows;

    public TheatreShows(Theatre theatre, List<Show> shows) {
        this.theatre = theatre;
        this.shows = List.copyOf(shows);
    }

    public Theatre getTheatre() {
        return theatre;
    }

    public List<Show> getShows() {
        return Collections.unmodifiableList(shows);
    }
}
