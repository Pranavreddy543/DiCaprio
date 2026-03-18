import java.util.TreeSet;
import java.util.concurrent.locks.ReentrantLock;

/**
 * Single elevator. State: currentFloor, direction. Request queue: floors to serve.
 * Concurrency: ReentrantLock for queue and current floor so request addition and moveOneStep don't race.
 */
public class Elevator {
    private final String id;
    private final int minFloor;
    private final int maxFloor;
    private int currentFloor;
    private Direction direction = Direction.IDLE;
    private final TreeSet<Integer> upQueue = new TreeSet<>();
    private final TreeSet<Integer> downQueue = new TreeSet<>();
    private final ReentrantLock lock = new ReentrantLock();

    public Elevator(String id, int minFloor, int maxFloor) {
        this.id = id;
        this.minFloor = minFloor;
        this.maxFloor = maxFloor;
        this.currentFloor = minFloor;
    }

    /**
     * Thread-safe: add a floor to the appropriate queue.
     */
    public void addRequest(int floor) {
        if (floor < minFloor || floor > maxFloor) return;
        lock.lock();
        try {
            if (floor > currentFloor) upQueue.add(floor);
            else if (floor < currentFloor) downQueue.add(floor);
            // else same floor: no-op
            if (direction == Direction.IDLE) {
                direction = floor > currentFloor ? Direction.UP : Direction.DOWN;
            }
        } finally {
            lock.unlock();
        }
    }

    /**
     * Call from a single movement thread. Moves one floor and serves any request at that floor.
     */
    public void moveOneStep() {
        lock.lock();
        try {
            if (direction == Direction.UP) {
                if (upQueue.isEmpty()) {
                    direction = downQueue.isEmpty() ? Direction.IDLE : Direction.DOWN;
                    return;
                }
                currentFloor = Math.min(currentFloor + 1, maxFloor);
                upQueue.remove(currentFloor);
                if (upQueue.isEmpty() && !downQueue.isEmpty()) direction = Direction.DOWN;
            } else if (direction == Direction.DOWN) {
                if (downQueue.isEmpty()) {
                    direction = upQueue.isEmpty() ? Direction.IDLE : Direction.UP;
                    return;
                }
                currentFloor = Math.max(currentFloor - 1, minFloor);
                downQueue.remove(currentFloor);
                if (downQueue.isEmpty() && !upQueue.isEmpty()) direction = Direction.UP;
            }
        } finally {
            lock.unlock();
        }
    }

    public int getCurrentFloor() { return currentFloor; }
    public Direction getDirection() { return direction; }
    public String getId() { return id; }
    public ReentrantLock getLock() { return lock; }
}
