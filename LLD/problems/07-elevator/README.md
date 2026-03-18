# Elevator System — LLD

## Problem Statement

Design an **elevator controller** for a building with multiple elevators. Users request an elevator from a floor (up/down). The system assigns an elevator and serves requests; elevators move and stop at requested floors.

---

## Requirements

### Functional

- **Elevators**: Each has current floor, direction (UP/DOWN/IDLE), and a list of target floors.
- **Request**: (floor, direction). System picks an elevator and adds the floor to its queue.
- **Movement**: Elevator moves one floor at a time; stops at requested floors; reverses when no more requests in current direction (or use SCAN algorithm).

### Non-Functional

- **Thread-safe**: Multiple request threads and elevator movement thread(s). Use a lock for the request queue and elevator state (e.g. ReentrantLock per elevator for its queue and current floor).

---

## Design

### Core Entities

- **Elevator** — id, currentFloor, direction, queue of floors (or up/down sets). Methods: addRequest(floor), moveOneStep().
- **ElevatorController** — holds elevators; on request(floor, direction), chooses elevator (Strategy: nearest, or direction-based) and adds floor to that elevator's queue.
- **Direction** — UP, DOWN, IDLE.

### Patterns Used

| Pattern | Where | Why |
|---------|--------|-----|
| **State** | Elevator direction (IDLE, UP, DOWN). | Behavior (which floor to serve next) depends on state. |
| **Strategy** | Elevator selection (nearest vs least busy). | Pluggable selection algorithm. |
| **Observer** | Optional: notify when elevator arrives at floor. | UI or request completion. |

---

## Concurrency Handling

1. **Per-elevator lock**: Each elevator has a ReentrantLock. Adding a request (from controller) and moving (from elevator thread) both acquire this lock. So request queue and current floor are updated atomically.
2. **Controller**: When selecting an elevator, it may read elevator states (current floor, queue size) under each elevator's lock, or use a copy. Then it calls elevator.addRequest(floor) which takes that elevator's lock.
3. **Movement thread**: For each elevator, a thread repeatedly takes the elevator's lock, runs moveOneStep() (update current floor, pop served floors from queue), releases lock, then sleeps (e.g. 1 second per floor).

---

## Files

- `README.md` — this file
- `Elevator.java`, `ElevatorController.java`, `Direction.java`
