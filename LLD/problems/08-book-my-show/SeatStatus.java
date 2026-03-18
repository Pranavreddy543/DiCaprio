/**
 * State pattern: seat can be AVAILABLE -> LOCKED (by userId) -> BOOKED.
 */
public enum SeatStatus {
    AVAILABLE,
    LOCKED,   // LOCKED:userId stored separately
    BOOKED
}
