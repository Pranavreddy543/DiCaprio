import java.util.concurrent.locks.ReentrantLock;

/**
 * Per-client state for rate limiting.
 * Concurrency: each client has its own lock to avoid blocking other clients.
 */
public class ClientLimitState {

    private double tokens;           // token bucket: current tokens
    private long windowStartMs;      // fixed window: start of current window
    private int requestCount;        // fixed window: requests in current window
    private final ReentrantLock lock = new ReentrantLock();

    public ClientLimitState(double initialTokens, long nowMs) {
        this.tokens = initialTokens;
        this.windowStartMs = nowMs;
        this.requestCount = 0;
    }

    public ReentrantLock getLock() {
        return lock;
    }

    public double getTokens() {
        return tokens;
    }

    public void setTokens(double tokens) {
        this.tokens = tokens;
    }

    public long getWindowStartMs() {
        return windowStartMs;
    }

    public void setWindowStartMs(long windowStartMs) {
        this.windowStartMs = windowStartMs;
    }

    public int getRequestCount() {
        return requestCount;
    }

    public void setRequestCount(int requestCount) {
        this.requestCount = requestCount;
    }

    public void incrementRequestCount() {
        this.requestCount++;
    }
}
