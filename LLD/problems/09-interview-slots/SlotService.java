import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Factory: creates slots from interviewer windows. Repository-style: in-memory slot store.
 * Concurrency: bookSlot uses a single lock to "find first available slot with (start,end) and mark BOOKED"
 * — mimics DB "UPDATE ... WHERE ... LIMIT 1".
 */
public class SlotService {
    private final List<Slot> allSlots = new CopyOnWriteArrayList<>();
    private final ReentrantLock bookingLock = new ReentrantLock();
    private final AtomicLong slotIdGen = new AtomicLong(0);

    /**
     * Factory: create slots of given duration from each interviewer's window.
     */
    public void createSlotsFromInterviewers(List<Interviewer> interviewers, int slotDurationMinutes) {
        for (Interviewer iv : interviewers) {
            Instant current = iv.getAvailableFrom();
            while (!current.plusSeconds(slotDurationMinutes * 60L).isAfter(iv.getAvailableTo())) {
                Instant end = current.plusSeconds(slotDurationMinutes * 60L);
                String slotId = "S" + slotIdGen.incrementAndGet();
                allSlots.add(new Slot(slotId, iv.getId(), current, end));
                current = end;
            }
        }
    }

    /**
     * Get slots that are available in the given time range (for display).
     */
    public List<Slot> getAvailableSlots(Instant start, Instant end) {
        List<Slot> result = new ArrayList<>();
        for (Slot s : allSlots) {
            if (s.getStatus() == SlotStatus.AVAILABLE
                && !s.getStartTime().isBefore(start) && !s.getEndTime().isAfter(end)) {
                result.add(s);
            }
        }
        return result;
    }

    /**
     * Book one slot with the given start/end. Atomically finds first available matching slot and marks BOOKED.
     * Only one caller succeeds for a given (start, end) when slots are contended.
     */
    public Slot bookSlot(Instant start, Instant end, String candidateId) {
        bookingLock.lock();
        try {
            for (Slot slot : allSlots) {
                if (slot.getStartTime().equals(start) && slot.getEndTime().equals(end)
                    && slot.tryBook(candidateId)) {
                    return slot;
                }
            }
            return null;
        } finally {
            bookingLock.unlock();
        }
    }

    public List<Slot> getAllSlots() {
        return new ArrayList<>(allSlots);
    }
}
