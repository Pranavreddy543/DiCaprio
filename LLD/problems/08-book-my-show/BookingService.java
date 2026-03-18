import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Facade for booking flow: lock seats -> (payment) -> confirm or release.
 * Concurrency: atomicity inside ShowSeatMap (per-show lock); bookings stored in ConcurrentHashMap.
 */
public class BookingService {
    private final ShowSeatMap seatMap;
    private final ConcurrentHashMap<String, Booking> bookingsById = new ConcurrentHashMap<>();
    private final AtomicLong bookingIdGen = new AtomicLong(0);

    public BookingService(ShowSeatMap seatMap) {
        this.seatMap = seatMap;
    }

    /**
     * Lock seats for a show. Returns a Booking in PENDING_CONFIRMATION or null if seats not available.
     */
    public Booking lockSeats(String showId, String userId, List<String> seatIds) {
        if (seatIds == null || seatIds.isEmpty()) return null;
        boolean locked = seatMap.lockSeats(showId, seatIds, userId);
        if (!locked) return null;
        String bookingId = "B" + bookingIdGen.incrementAndGet();
        Booking booking = new Booking(bookingId, showId, userId, seatIds);
        bookingsById.put(bookingId, booking);
        return booking;
    }

    /**
     * Confirm booking after payment. Moves seats from LOCKED to BOOKED.
     */
    public boolean confirmBooking(String bookingId) {
        Booking booking = bookingsById.get(bookingId);
        if (booking == null || booking.getStatus() != BookingStatus.PENDING_CONFIRMATION) return false;
        boolean confirmed = seatMap.confirmSeats(booking.getShowId(), booking.getSeatIds(), booking.getUserId());
        if (confirmed) {
            booking.setStatus(BookingStatus.CONFIRMED);
            return true;
        }
        booking.setStatus(BookingStatus.FAILED);
        return false;
    }

    /**
     * Release seats (e.g. payment failed or user cancelled). Sets seats back to AVAILABLE.
     */
    public void releaseSeats(String bookingId) {
        Booking booking = bookingsById.get(bookingId);
        if (booking == null) return;
        if (booking.getStatus() == BookingStatus.PENDING_CONFIRMATION) {
            seatMap.releaseSeats(booking.getShowId(), booking.getSeatIds(), booking.getUserId());
            booking.setStatus(BookingStatus.CANCELLED);
        }
    }

    public Booking getBooking(String bookingId) {
        return bookingsById.get(bookingId);
    }
}
