import java.util.concurrent.ConcurrentHashMap;

/**
 * Rate limiter: allows or denies requests per client based on a configurable strategy.
 *
 * Patterns: Strategy (algorithm), Facade (simple allowRequest API).
 * Concurrency: ConcurrentHashMap for stateByClient; per-client ReentrantLock inside
 * ClientLimitState so only one thread updates a given client at a time (no global lock).
 */
public class RateLimiter {

    private final RateLimitStrategy strategy;
    private final ConcurrentHashMap<String, ClientLimitState> stateByClient = new ConcurrentHashMap<>();
    private final double initialTokens;  // for token bucket

    public RateLimiter(RateLimitStrategy strategy) {
        this(strategy, 0);
    }

    public RateLimiter(RateLimitStrategy strategy, double initialTokensForTokenBucket) {
        this.strategy = strategy;
        this.initialTokens = initialTokensForTokenBucket;
    }

    /**
     * Thread-safe: per-client locking. Different clients do not block each other.
     */
    public boolean allowRequest(String clientId) {
        ClientLimitState state = stateByClient.computeIfAbsent(clientId, id -> {
            long now = System.currentTimeMillis();
            double tokens = initialTokens > 0 ? initialTokens : 100;
            return new ClientLimitState(tokens, now);
        });

        state.getLock().lock();
        try {
            return strategy.allow(clientId, state);
        } finally {
            state.getLock().unlock();
        }
    }

    // --- Optional: factory (Factory pattern) ---
    public static RateLimiter createTokenBucket(double maxTokens, double refillPerSecond) {
        return new RateLimiter(new TokenBucketStrategy(maxTokens, refillPerSecond), maxTokens);
    }

    public static RateLimiter createFixedWindow(int maxRequests, long windowMs) {
        return new RateLimiter(new FixedWindowStrategy(maxRequests, windowMs));
    }
}
