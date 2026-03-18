# Rate Limiting Methods

## What is a Rate Limiter?

A rate limiter **controls how many requests a client can make within a specific timeframe**. It acts like a traffic controller for your API.

**Example:** Allow 100 requests per minute from a user, then reject excess requests with HTTP 429 "Too Many Requests".

### Why Rate Limit?

- Prevent abuse
- Protect servers from traffic bursts
- Ensure fair usage across all users

---

## Placement Options

### ❌ In-Process (Bad)

Each server has its own counters in memory.

**Problem:** Each server only sees its own traffic. With 5 servers, a user could make 100 requests through each = 500 total requests when limit was 100.

### ✅ Dedicated Service (Good)

Rate limiter as its own microservice.

**Pros:**
- Centralized state = precise limits
- Rich context available (user tier, endpoint, etc.)

**Cons:**
- Extra network round-trip per request
- Another point of failure to manage

### ✅✅ API Gateway (Best)

Rate limiter at the edge, before reaching application servers.

**Pros:**
- Blocked requests never reach your servers
- Conceptually simple
- Most popular approach in production

**Cons:**
- Limited context (only HTTP request info)
- Need external storage (Redis) for state

---

## Client Identification

| Method | Use Case |
|--------|----------|
| **User ID** | Authenticated APIs (from JWT token) |
| **IP Address** | Public APIs, anonymous users |
| **API Key** | Developer APIs |

### Layered Rules (Real Systems)

- Global limits: "API handles 50K req/sec total"
- Per-IP limits: "100 requests/minute per IP"
- Per-user limits: "1000 requests/hour per user"
- Endpoint limits: "Search: 10/min, Profile: 100/min"

**Enforce the most restrictive** applicable rule.

---

## Rate Limiting Algorithms

### 1. Fixed Window Counter

**How it works:**
- Divide time into fixed windows (e.g., 1-minute buckets)
- Count requests in each window
- Reset counter at window start

**Pros:** Simple to implement

**Cons:** Boundary effects - user can make 100 requests at 12:00:59, then 100 more at 12:01:00 = 200 in 2 seconds

```
{
  "alice:12:00:00": 100,
  "alice:12:01:00": 5,
}
```

---

### 2. Sliding Window Log

**How it works:**
- Keep log of individual request timestamps
- On new request: remove timestamps older than window
- Check if remaining count exceeds limit

**Pros:** Perfect accuracy, no boundary effects

**Cons:** High memory usage (store timestamp for every request)

---

### 3. Sliding Window Counter

**How it works:**
- Maintain counters for current AND previous window
- Weight previous window based on how far into current window you are
- Example: 30% through current minute → count 70% of previous + 100% of current

**Pros:** Good accuracy with minimal memory (just 2 counters per client)

**Cons:** Approximation, assumes even traffic distribution

---

### 4. Token Bucket ⭐ (Most Common)

**How it works:**
- Each client has a "bucket" holding tokens
- Tokens added at steady rate (refill rate)
- Each request consumes one token
- No tokens = request rejected

**Parameters:**
- **Bucket capacity:** Maximum burst size (e.g., 100 tokens)
- **Refill rate:** Steady rate (e.g., 10 tokens/minute)

**Pros:**
- Handles both sustained load AND bursts
- Simple to implement
- Used by Stripe and many others

**Cons:**
- Need to tune bucket size and refill rate
- "Cold start" - idle clients have full buckets

---

## Implementation with Redis

### Why Redis?

- Fast in-memory storage
- Shared across all gateway instances
- Atomic operations prevent race conditions
- Sub-millisecond responses

### Token Bucket in Redis

```lua
-- Lua script (atomic operation)
1. HMGET alice:bucket tokens last_refill
2. Calculate tokens to add based on elapsed time
3. Check if request can be allowed
4. HSET alice:bucket tokens <new_count>
5. EXPIRE alice:bucket 3600  -- Auto-cleanup
```

**Important:** Use Lua scripts for atomicity - prevents race conditions when multiple gateways access same bucket simultaneously.

---

## Handling Rejected Requests

### Response

```http
HTTP/1.1 429 Too Many Requests
X-RateLimit-Limit: 100
X-RateLimit-Remaining: 0
X-RateLimit-Reset: 1640995200
Retry-After: 60

{
  "error": "Rate limit exceeded",
  "message": "Try again in 60 seconds."
}
```

### Headers to Include

| Header | Purpose |
|--------|---------|
| `X-RateLimit-Limit` | Rate limit ceiling |
| `X-RateLimit-Remaining` | Requests left in window |
| `X-RateLimit-Reset` | When limit resets (Unix timestamp) |
| `Retry-After` | Seconds to wait before retry |

---

## Scaling to 1M Requests/Second

### The Problem

Single Redis: ~100K-200K operations/second
Each rate limit check: multiple Redis operations
**Result:** Single Redis can handle ~50K-100K checks/second

### Solution: Redis Sharding

1. **Hash the client identifier** (user ID, IP, API key)
2. **Route to correct shard** using consistent hashing
3. **Each shard handles ~100K ops/sec**
4. **10 shards = 1M requests/second**

In production, use **Redis Cluster** for automatic sharding.

---

## High Availability

### What If Redis Goes Down?

**Options:**
1. **Fail Open:** Allow all requests (risk overload)
2. **Fail Closed:** Reject all requests (API effectively down)
3. **Local Fallback:** Use in-memory cache temporarily

### Best Practice

- Redis replication across availability zones
- Eventual consistency is acceptable (slight delays in limit enforcement across nodes)
- Client-side rate limiting as backup

---

## Interview Quick Reference

### Functional Requirements

1. Identify clients (user ID, IP, API key)
2. Limit requests based on configurable rules
3. Reject with HTTP 429 and helpful headers

### Non-Functional Requirements

1. Handle 1M+ requests/second
2. Minimal latency (< 10ms overhead)
3. Highly available
4. Eventual consistency acceptable

### Algorithm Comparison

| Algorithm | Memory | Accuracy | Burst Handling |
|-----------|--------|----------|----------------|
| Fixed Window | Low | Low | Poor |
| Sliding Log | High | Perfect | Good |
| Sliding Counter | Low | Good | Good |
| **Token Bucket** | Low | Good | **Excellent** |

### Key Design Decisions

1. **Placement:** API Gateway (most common)
2. **Algorithm:** Token Bucket (handles bursts well)
3. **Storage:** Redis (fast, shared, atomic)
4. **Scaling:** Consistent hashing across Redis shards

### What to Say in Interview

> "I'll implement rate limiting at the API Gateway using the Token Bucket algorithm with Redis for shared state. For scaling, we'll shard Redis using consistent hashing on client identifiers."
