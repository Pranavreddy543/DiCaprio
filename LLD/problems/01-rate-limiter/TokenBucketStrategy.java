/**
 * Token Bucket algorithm: refill tokens at a fixed rate; each request consumes one token.
 * Pattern: Concrete Strategy.
 */
public class TokenBucketStrategy implements RateLimitStrategy {

    private final double maxTokens;
    private final double refillRatePerSecond;

    public TokenBucketStrategy(double maxTokens, double refillRatePerSecond) {
        this.maxTokens = maxTokens;
        this.refillRatePerSecond = refillRatePerSecond;
    }

    @Override
    public boolean allow(String clientId, ClientLimitState state) {
        long nowMs = System.currentTimeMillis();
        double tokens = state.getTokens();
        long lastRefillMs = state.getWindowStartMs(); // reuse field for last refill time

        // Refill based on elapsed time
        double elapsedSec = (nowMs - lastRefillMs) / 1000.0;
        tokens = Math.min(maxTokens, tokens + elapsedSec * refillRatePerSecond);
        state.setWindowStartMs(nowMs);
        state.setTokens(tokens);

        if (tokens >= 1) {
            state.setTokens(tokens - 1);
            return true;
        }
        return false;
    }
}
