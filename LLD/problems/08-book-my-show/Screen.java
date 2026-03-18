import java.util.List;

public class Screen {
    private final String screenId;
    private final String theatreId;
    private final List<Seat> seats;

    public Screen(String screenId, String theatreId, List<Seat> seats) {
        this.screenId = screenId;
        this.theatreId = theatreId;
        this.seats = seats;
    }

    public String getScreenId() { return screenId; }
    public String getTheatreId() { return theatreId; }
    public List<Seat> getSeats() { return seats; }
}
