public class Seat {
    private final String seatId;
    private final String screenId;

    public Seat(String seatId, String screenId) {
        this.seatId = seatId;
        this.screenId = screenId;
    }

    public String getSeatId() { return seatId; }
    public String getScreenId() { return screenId; }
}
