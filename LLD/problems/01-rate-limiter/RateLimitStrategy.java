/**
 * Strategy pattern: allows swapping rate-limiting algorithms without changing the client.
 */
public interface RateLimitStrategy {

    /**
     * Returns true if the request is allowed, false if rate limited.
     * Updates internal state (tokens or window count) when allowed.
     */
    boolean allow(String clientId, ClientLimitState state);
}
