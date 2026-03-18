# Rate Limiter — LLD

## Problem Statement

Design a **rate limiter** that limits how many requests a client can make in a given time window. Excess requests should be rejected (e.g. return `false` or HTTP 429).

---

## Requirements

### Functional

- Support **multiple clients** (identified by `clientId` or IP).
- **Configurable limit**: e.g. 100 requests per minute, 10 per second.
- **Algorithm**: Support at least two strategies (e.g. Fixed Window, Token Bucket).
- API: `boolean allowRequest(String clientId)` → `true` if allowed, `false` if rate limited.

### Non-Functional

- **Thread-safe**: Many threads may call `allowRequest` for different (or same) clients.
- **Low overhead**: No global lock; prefer per-client locking or lock-free where possible.

---

## Design

### Core Entities

- **RateLimiter** — facade; holds a **RateLimitStrategy** and a store of per-client state.
- **RateLimitStrategy** — interface (Strategy pattern): `boolean allow(String clientId)`.
- **TokenBucketStrategy** — refill tokens at a fixed rate; each request consumes one token.
- **FixedWindowStrategy** — count requests in fixed time windows (e.g. per minute).
- **ClientLimitState** — holds tokens/count and last update time; one per client.

### Patterns Used

| Pattern | Where | Why |
|---------|--------|-----|
| **Strategy** | `RateLimitStrategy` + `TokenBucketStrategy`, `FixedWindowStrategy` | Swap algorithm without changing client code. |
| **Factory** | Optional: `RateLimiterFactory.createTokenBucket(maxRequests, windowMs)` | Central place to construct limiter with a given strategy. |

---

## Concurrency Handling

1. **Per-client lock**  
   Store a map `clientId → ClientLimitState`. Each `ClientLimitState` has its own `ReentrantLock`. When handling `allowRequest(clientId)`:
   - Get or create state for `clientId` (use `ConcurrentHashMap.computeIfAbsent` for thread-safe get-or-create).
   - Lock only that client’s lock (not the whole map) so other clients are not blocked.

2. **Atomic refill and consume**  
   Inside the lock for that client:
   - Read current tokens (or window count).
   - Refill tokens based on elapsed time (token bucket) or reset window if new window (fixed window).
   - If allowed: decrement token or increment count and update timestamp; return `true`.
   - If not allowed: return `false`.

3. **No global lock**  
   Avoid a single lock for all clients so that one busy client does not throttle others.

4. **Cleanup**  
   Optionally evict old entries from the map (e.g. by TTL or size) to avoid unbounded memory; do cleanup under a separate lock or use a concurrent structure that supports expiration.

---

## Class Diagram (Sketch)

```
RateLimiter
  - strategy: RateLimitStrategy
  - stateByClient: ConcurrentHashMap<String, ClientLimitState>
  + allowRequest(clientId): boolean

RateLimitStrategy (interface)
  + allow(clientId, state): boolean

TokenBucketStrategy implements RateLimitStrategy
  - maxTokens, refillRatePerSec
FixedWindowStrategy implements RateLimitStrategy
  - maxRequests, windowMs

ClientLimitState
  - tokens (double or long)
  - lastRefillTimeMs (long)
  - lock: ReentrantLock
```

---

## Usage Example

```java
RateLimiter limiter = new RateLimiter(
    new TokenBucketStrategy(100, 10)  // 100 max tokens, 10 refill/sec
);
if (limiter.allowRequest("user-123")) {
    // process request
} else {
    // return 429 Too Many Requests
}
```

---

## Files

- `README.md` — this file
- `RateLimiter.java` — interface and main class
- `RateLimitStrategy.java` — strategy interface
- `TokenBucketStrategy.java`, `FixedWindowStrategy.java` — concrete strategies
- `ClientLimitState.java` — per-client state with lock
