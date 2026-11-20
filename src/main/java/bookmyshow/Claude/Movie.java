package bookmyshow.Claude;

public final class Movie {
    private final String movieId;
    private final String title;
    private final int durationInMinutes;
    private final String language;

    public Movie(String movieId, String title, int durationInMinutes, String language) {
        this.movieId = movieId;
        this.title = title;
        this.durationInMinutes = durationInMinutes;
        this.language = language;
    }

    public String getMovieId() {
        return movieId;
    }

    public String getTitle() {
        return title;
    }

    public int getDurationInMinutes() {
        return durationInMinutes;
    }

    public String getLanguage() {
        return language;
    }
}
