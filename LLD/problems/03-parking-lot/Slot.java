import java.util.concurrent.locks.ReentrantLock;

/**
 * One parking slot. Concurrency: ReentrantLock per slot so park/unpark for this slot are serialized.
 */
public class Slot {
    private final String slotId;
    private final SlotType type;
    private volatile boolean available = true;
    private String vehicleId;  // when occupied
    private final ReentrantLock lock = new ReentrantLock();

    public Slot(String slotId, SlotType type) {
        this.slotId = slotId;
        this.type = type;
    }

    public String getSlotId() { return slotId; }
    public SlotType getType() { return type; }
    public boolean isAvailable() { return available; }
    public String getVehicleId() { return vehicleId; }

    /**
     * Try to occupy this slot. Returns true if successful. Caller must hold lock or use tryPark.
     */
    public boolean park(String vehicleId) {
        if (!available) return false;
        this.vehicleId = vehicleId;
        this.available = false;
        return true;
    }

    public boolean unpark() {
        if (available) return false;
        this.vehicleId = null;
        this.available = true;
        return true;
    }

    public ReentrantLock getLock() { return lock; }

    /** Try to park; acquires lock. Returns true if parked. */
    public boolean tryPark(String vehicleId) {
        lock.lock();
        try {
            return park(vehicleId);
        } finally {
            lock.unlock();
        }
    }

    /** Try to unpark; acquires lock. Returns true if freed. */
    public boolean tryUnpark() {
        lock.lock();
        try {
            return unpark();
        } finally {
            lock.unlock();
        }
    }

    /** Non-blocking: try to acquire lock and park. Returns true if parked, false if lock not available or slot occupied. */
    public boolean tryParkNonBlocking(String vehicleId) {
        if (!lock.tryLock()) return false;
        try {
            return park(vehicleId);
        } finally {
            lock.unlock();
        }
    }
}
