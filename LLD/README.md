# Low Level Design (LLD)

> Interview prep for Senior SDE / SDE2 — Design patterns, OOP, and system design at code level.

---

## Contents

| Topic | Status | Description |
|-------|--------|-------------|
| [Design Patterns](./design-patterns/) | ✅ Ready | Creational, Structural, Behavioral |
| [Multi-threading](./multi-threading/) | ✅ Ready | Threads, Sync, Deadlock, Pools, Concurrent collections |
| [OOP & SOLID](./oop-solid/) | ✅ Ready | Pillars, SOLID, Composition vs Inheritance |
| [**LLD Problems**](./problems/) | ✅ Ready | Rate Limiter, Library, Parking Lot, Vending Machine, Logger, LRU Cache, Elevator, Book My Show, Interview Slots — with patterns and concurrency |

---

## How to Approach LLD Interviews

1. **Clarify requirements** — Ask about scale, constraints, extensibility
2. **Identify entities** — Nouns → Classes; Verbs → Methods
3. **Apply patterns** — Don't force; use when they solve the problem
4. **Code cleanly** — Interfaces, single responsibility, meaningful names
5. **Discuss trade-offs** — "I used X because Y; alternative Z would..."

---

## Common LLD Problems

See **[problems/](./problems/)** for full problem breakdowns, patterns, concurrency handling, and implementations:

| Problem | Patterns | Concurrency |
|---------|----------|-------------|
| [Rate Limiter](./problems/01-rate-limiter/) | Strategy, Factory | Per-client ReentrantLock, atomic counters |
| [Library Management](./problems/02-library-management/) | State, Strategy | Per-BookItem lock, ConcurrentHashMap |
| [Parking Lot](./problems/03-parking-lot/) | Strategy, Factory | Per-slot tryLock |
| [Vending Machine](./problems/04-vending-machine/) | State | synchronized (single user) |
| [Logger](./problems/05-logger/) | Singleton, Strategy | synchronized log(), CopyOnWriteArrayList |
| [LRU Cache](./problems/06-lru-cache/) | — | ReentrantLock |
| [Elevator](./problems/07-elevator/) | State, Strategy | Per-elevator ReentrantLock |
| [Book My Show](./problems/08-book-my-show/) | Facade, Repository | Redis Lua, DB unique constraint |
| [Interview Slots](./problems/09-interview-slots/) | Factory, Repository | DB atomic UPDATE |

*Each problem folder has a README (requirements, patterns, concurrency) and Java implementation where applicable.*
