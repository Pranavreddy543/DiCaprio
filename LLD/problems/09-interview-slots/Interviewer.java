import java.time.Instant;

public class Interviewer {
    private final String id;
    private final Instant availableFrom;
    private final Instant availableTo;

    public Interviewer(String id, Instant availableFrom, Instant availableTo) {
        this.id = id;
        this.availableFrom = availableFrom;
        this.availableTo = availableTo;
    }

    public String getId() { return id; }
    public Instant getAvailableFrom() { return availableFrom; }
    public Instant getAvailableTo() { return availableTo; }
}
