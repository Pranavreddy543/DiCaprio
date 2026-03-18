import java.util.List;

public class Booking {
    private final String bookingId;
    private final String showId;
    private final String userId;
    private final List<String> seatIds;
    private BookingStatus status;

    public Booking(String bookingId, String showId, String userId, List<String> seatIds) {
        this.bookingId = bookingId;
        this.showId = showId;
        this.userId = userId;
        this.seatIds = seatIds;
        this.status = BookingStatus.PENDING_CONFIRMATION;
    }

    public String getBookingId() { return bookingId; }
    public String getShowId() { return showId; }
    public String getUserId() { return userId; }
    public List<String> getSeatIds() { return seatIds; }
    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }
}
