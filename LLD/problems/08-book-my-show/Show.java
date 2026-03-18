import java.time.Instant;

public class Show {
    private final String showId;
    private final String screenId;
    private final String movieId;
    private final Instant startTime;
    private final Instant endTime;

    public Show(String showId, String screenId, String movieId, Instant startTime, Instant endTime) {
        this.showId = showId;
        this.screenId = screenId;
        this.movieId = movieId;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public String getShowId() { return showId; }
    public String getScreenId() { return screenId; }
    public String getMovieId() { return movieId; }
    public Instant getStartTime() { return startTime; }
    public Instant getEndTime() { return endTime; }
}
