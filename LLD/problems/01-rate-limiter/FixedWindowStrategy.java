/**
 * Fixed window: count requests in fixed time windows (e.g. per minute).
 * Pattern: Concrete Strategy.
 */
public class FixedWindowStrategy implements RateLimitStrategy {

    private final int maxRequests;
    private final long windowMs;

    public FixedWindowStrategy(int maxRequests, long windowMs) {
        this.maxRequests = maxRequests;
        this.windowMs = windowMs;
    }

    @Override
    public boolean allow(String clientId, ClientLimitState state) {
        long nowMs = System.currentTimeMillis();
        long windowStart = state.getWindowStartMs();
        int count = state.getRequestCount();

        // New window?
        if (nowMs - windowStart >= windowMs) {
            state.setWindowStartMs(nowMs);
            state.setRequestCount(0);
            count = 0;
        }

        if (count < maxRequests) {
            state.incrementRequestCount();
            return true;
        }
        return false;
    }
}
