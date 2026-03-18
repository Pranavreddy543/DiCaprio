# LRU Cache — LLD

## Problem Statement

Design a **thread-safe LRU (Least Recently Used) cache** with a fixed capacity. When the cache is full and a new key is added, evict the least recently used item. Support `get(key)` and `put(key, value)`.

---

## Requirements

### Functional

- **get(key)**: Return value if present; update "recently used" (move to front of LRU order).
- **put(key, value)**: Add or update; if capacity exceeded, evict LRU. Update order.
- **Capacity**: Fixed max size.

### Non-Functional

- **Thread-safe**: Concurrent get/put; use ReadWriteLock (read-heavy) or ConcurrentHashMap + careful ordering. Common approach: ConcurrentHashMap for key→node, and a doubly linked list for order; lock the list updates (or use a single lock for simplicity in interview).

---

## Design

### Data Structures

- **HashMap** (or ConcurrentHashMap): key → Node.
- **Doubly linked list**: Node has prev, next; head = most recent, tail = LRU. On get: move node to head. On put: add to head; if over capacity, remove tail.

### Concurrency Handling

1. **Single ReentrantLock**: Lock for every get and put. Simple and correct.
2. **ReadWriteLock**: Multiple concurrent reads (get); exclusive lock for put and for get when we need to move node (actually get also modifies list, so read lock only if we don't move—complex). Simpler: use one lock for both get and put.
3. **ConcurrentHashMap + synchronized per node**: Complex. Not recommended for interview.

**Recommended for interview**: One `ReentrantLock` guarding the entire get/put and list updates.

---

## Files

- `README.md` — this file
- `LRUCache.java` (with ReentrantLock and doubly linked list)
