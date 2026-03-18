import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Per-show seat status. Concurrency: one ReentrantLock per show so we can atomically
 * "check all seats available then set all to LOCKED" (mimics Redis Lua atomicity).
 * In production this would be Redis + Lua script.
 */
public class ShowSeatMap {
    // showId -> lock for that show's seat map
    private final ConcurrentHashMap<String, ReentrantLock> lockByShow = new ConcurrentHashMap<>();
    // showId -> (seatId -> "AVAILABLE" | "LOCKED:userId" | "BOOKED")
    private final ConcurrentHashMap<String, ConcurrentHashMap<String, String>> seatStatusByShow = new ConcurrentHashMap<>();

    public void initShow(String showId, List<String> seatIds) {
        lockByShow.putIfAbsent(showId, new ReentrantLock());
        seatStatusByShow.computeIfAbsent(showId, k -> new ConcurrentHashMap<>());
        ConcurrentHashMap<String, String> status = seatStatusByShow.get(showId);
        for (String seatId : seatIds) {
            status.putIfAbsent(seatId, "AVAILABLE");
        }
    }

    /**
     * Atomically lock all given seats for userId. Returns true if all were AVAILABLE and are now LOCKED.
     */
    public boolean lockSeats(String showId, List<String> seatIds, String userId) {
        ReentrantLock lock = lockByShow.computeIfAbsent(showId, k -> new ReentrantLock());
        lock.lock();
        try {
            ConcurrentHashMap<String, String> status = seatStatusByShow.get(showId);
            if (status == null) return false;
            for (String seatId : seatIds) {
                String s = status.get(seatId);
                if (s == null || !"AVAILABLE".equals(s)) return false;
            }
            for (String seatId : seatIds) {
                status.put(seatId, "LOCKED:" + userId);
            }
            return true;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Move LOCKED seats to BOOKED (confirm booking). Only if currently LOCKED by this userId.
     */
    public boolean confirmSeats(String showId, List<String> seatIds, String userId) {
        ReentrantLock lock = lockByShow.get(showId);
        if (lock == null) return false;
        lock.lock();
        try {
            ConcurrentHashMap<String, String> status = seatStatusByShow.get(showId);
            if (status == null) return false;
            String lockedValue = "LOCKED:" + userId;
            for (String seatId : seatIds) {
                if (!lockedValue.equals(status.get(seatId))) return false;
            }
            for (String seatId : seatIds) {
                status.put(seatId, "BOOKED");
            }
            return true;
        } finally {
            lock.unlock();
        }
    }

    /**
     * Release lock: set LOCKED:userId back to AVAILABLE.
     */
    public void releaseSeats(String showId, List<String> seatIds, String userId) {
        ReentrantLock lock = lockByShow.get(showId);
        if (lock == null) return;
        lock.lock();
        try {
            ConcurrentHashMap<String, String> status = seatStatusByShow.get(showId);
            if (status == null) return;
            String lockedValue = "LOCKED:" + userId;
            for (String seatId : seatIds) {
                if (lockedValue.equals(status.get(seatId))) {
                    status.put(seatId, "AVAILABLE");
                }
            }
        } finally {
            lock.unlock();
        }
    }

    public Map<String, String> getSeatStatus(String showId) {
        ConcurrentHashMap<String, String> status = seatStatusByShow.get(showId);
        return status == null ? Map.of() : new HashMap<>(status);
    }
}
