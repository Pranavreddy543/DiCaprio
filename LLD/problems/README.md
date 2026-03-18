# LLD Problems — Frequently Asked Interview Questions

> Each problem includes: **requirements**, **design**, **patterns used**, **concurrency handling**, and **implementation**.

---

## Index

| # | Problem | Patterns | Concurrency | Language |
|---|---------|-----------|-------------|----------|
| 1 | [Rate Limiter](./01-rate-limiter/) | Strategy, Factory | Atomic counters, ReentrantLock | Java |
| 2 | [Library Management](./02-library-management/) | State, Strategy, Factory | ReentrantLock, thread-safe collections | Java |
| 3 | [Parking Lot](./03-parking-lot/) | Strategy, Factory, Observer | ReentrantLock, atomic slot allocation | Java |
| 4 | [Vending Machine](./04-vending-machine/) | State, Strategy | Intrinsic lock / synchronized | Java |
| 5 | [Logger](./05-logger/) | Singleton, Strategy (appenders) | Thread-safe writes, ConcurrentHashMap | Java |
| 6 | [LRU Cache](./06-lru-cache/) | — (data structure) | ReadWriteLock or ConcurrentHashMap + doubly linked list | Java |
| 7 | [Elevator System](./07-elevator/) | State, Strategy, Observer | ReentrantLock for request queue | Java |
| 8 | [Book My Show](./08-book-my-show/) | Facade, Repository, State | Per-show ReentrantLock (mimics Redis Lua) | Java |
| 9 | [Interview Slots](./09-interview-slots/) | Factory, Repository | bookingLock + Slot.tryBook (CAS) | Java |

---

## How to Use

1. **Read** the problem's `README.md` (requirements, patterns, concurrency).
2. **Study** the implementation and where patterns are applied.
3. **Practice** implementing from scratch; then compare with the solution.

---

## Pattern Quick Reference

| Pattern | Typical use in these problems |
|---------|-------------------------------|
| **Strategy** | Rate limit algorithm, payment, pricing, slot selection |
| **State** | Seat/booking state, vending machine, elevator, book copy status |
| **Singleton** | Logger, shared cache, shared rate limiter store |
| **Factory / Abstract Factory** | Creating seats, vehicles, slots, limiters |
| **Observer** | Notifications, slot booked, elevator floor reached |
| **Facade** | Book My Show booking flow (hide theatre/show/seat complexity) |

---

## Concurrency Quick Reference

| Technique | When to use |
|-----------|-------------|
| **synchronized / ReentrantLock** | Single shared mutable state (e.g. one cache, one counter) |
| **AtomicInteger / LongAdder** | Counters, rate limit tokens |
| **ConcurrentHashMap** | Per-key state (e.g. rate limit per user, cache entries) |
| **ReadWriteLock** | Read-heavy, write-occasional (e.g. LRU cache) |
| **Atomic conditional update (DB)** | Seat/slot booking — "update where status = available" |
| **Lua script (Redis)** | Multi-key atomic ops (e.g. lock multiple seats at once) |
