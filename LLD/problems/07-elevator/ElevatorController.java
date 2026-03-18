import java.util.List;

/**
 * Assigns incoming requests to the "best" elevator. Strategy: pick nearest elevator going same direction or idle.
 * Concurrency: request() is thread-safe; it only calls elevator.addRequest() which is locked per elevator.
 */
public class ElevatorController {
    private final List<Elevator> elevators;

    public ElevatorController(List<Elevator> elevators) {
        this.elevators = elevators;
    }

    /**
     * Request pickup at floor for given direction. Thread-safe.
     */
    public void request(int floor, boolean goingUp) {
        Elevator best = null;
        int bestScore = Integer.MAX_VALUE;
        for (Elevator e : elevators) {
            e.getLock().lock();
            try {
                int score = score(e, floor, goingUp);
                if (score >= 0 && score < bestScore) {
                    bestScore = score;
                    best = e;
                }
            } finally {
                e.getLock().unlock();
            }
        }
        if (best != null) best.addRequest(floor);
    }

    /** Lower is better. -1 if elevator should not serve this request. */
    private int score(Elevator e, int floor, boolean goingUp) {
        int cur = e.getCurrentFloor();
        Direction d = e.getDirection();
        if (d == Direction.IDLE) return Math.abs(cur - floor);
        if (goingUp && d == Direction.UP && floor >= cur) return floor - cur;
        if (!goingUp && d == Direction.DOWN && floor <= cur) return cur - floor;
        if (goingUp && d == Direction.DOWN) return cur + floor; // will pass by
        if (!goingUp && d == Direction.UP) return (e.getCurrentFloor() - 0) + (0 - floor); // approximate
        return Integer.MAX_VALUE;
    }
}
