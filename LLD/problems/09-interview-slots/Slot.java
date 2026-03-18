import java.time.Instant;
import java.util.concurrent.atomic.AtomicReference;

/**
 * One interview slot. Concurrency: status updated atomically via AtomicReference;
 * SlotService uses a single lock for "find and book" to mimic DB UPDATE ... LIMIT 1.
 */
public class Slot {
    private final String slotId;
    private final String interviewerId;
    private final Instant startTime;
    private final Instant endTime;
    private final AtomicReference<SlotStatus> status = new AtomicReference<>(SlotStatus.AVAILABLE);
    private volatile String bookedByCandidateId;

    public Slot(String slotId, String interviewerId, Instant startTime, Instant endTime) {
        this.slotId = slotId;
        this.interviewerId = interviewerId;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    public String getSlotId() { return slotId; }
    public String getInterviewerId() { return interviewerId; }
    public Instant getStartTime() { return startTime; }
    public Instant getEndTime() { return endTime; }
    public SlotStatus getStatus() { return status.get(); }
    public String getBookedByCandidateId() { return bookedByCandidateId; }

    /**
     * Atomically set to BOOKED if currently AVAILABLE. Returns true if booked.
     */
    public boolean tryBook(String candidateId) {
        if (!status.compareAndSet(SlotStatus.AVAILABLE, SlotStatus.BOOKED)) return false;
        bookedByCandidateId = candidateId;
        return true;
    }
}
