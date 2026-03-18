# Book My Show — LLD

## Problem Statement

Design a **movie ticket booking system** (BookMyShow-style): users browse movies, select a show, choose seats, and book. No double booking under high concurrency; support **seat locking** for a short window (e.g. 2 minutes) while the user pays.

---

## Requirements

### Functional

- Multiple **cities**, **theatres** per city, **screens** per theatre, **seats** per screen.
- **Shows**: movie + screen + start/end time.
- **Book**: Select seats for a show → lock seats → payment → confirm booking (or release lock on timeout/failure).
- **Seat availability**: Real-time; no double booking.

### Non-Functional

- **High concurrency**: Hundreds of users booking the same show.
- **Strong consistency** for seat assignment: only one user gets a seat.
- **No `synchronized`** (interview twist): use external store (Redis/DB) with atomic operations.

---

## Design

### Core Entities

- **User**, **Movie**, **Theatre**, **Screen**, **Seat** — as in the original notes.
- **Show** — screenId, movieId, startTime, endTime (store in UTC).
- **Booking** — bookingId, showId, userId, list of seatIds, status (PENDING_CONFIRMATION, CONFIRMED, FAILED, CANCELLED).
- **BookingService** (Facade) — coordinates: lock seats → payment → confirm or release.

### Patterns Used

| Pattern | Where | Why |
|---------|--------|-----|
| **Facade** | BookingService hides theatre/show/seat/Redis/DB. | Single entry for “book seats” flow. |
| **Repository** | Seat status in Redis; confirmed bookings in DB. | Separate read-optimized (Redis) from durable (DB). |
| **State** | Seat: AVAILABLE → LOCKED:userId → BOOKED (or back to AVAILABLE on timeout). | Valid transitions and who holds the lock. |

---

## Concurrency Handling

1. **No in-process locks**  
   Requirement: no `synchronized`. All consistency is achieved via **atomic operations** in Redis or DB.

2. **Seat locking (Redis)**  
   - Key: `seatmap:{showId}` → hash of seatId → status (`AVAILABLE` | `LOCKED:{userId}` | `BOOKED`).
   - **Lock multiple seats atomically**: Use a **Lua script** that (1) checks all requested seats are AVAILABLE, (2) sets all to LOCKED:userId in one script run. Redis executes Lua atomically, so no double assignment.
   - TTL on key: e.g. 30 minutes past show start so data is auto-cleaned.

3. **Confirm booking (DB)**  
   - After payment success: write to `Booked_Seats` with (show_id, seat_id) as part of primary/unique key. Use **conditional insert** or **unique constraint** so two concurrent confirms for the same seat cannot both succeed.
   - Example: `INSERT INTO Booked_Seats ... ON DUPLICATE KEY UPDATE ...` or `INSERT ... WHERE NOT EXISTS (...)` depending on DB.

4. **Failure handling**  
   - Payment succeeds but booking fails: retry confirm; if seat already taken (constraint violation), refund and notify user.
   - Booking succeeds but payment fails: release lock in Redis (set seat back to AVAILABLE) so another user can book; optionally mark booking as FAILED in DB.

5. **Lock timeout**  
   - When locking, set TTL on the lock (e.g. 2 minutes). Use Redis TTL on the hash field or a separate key per user lock. When TTL expires, consider the lock released (another job or lazy check can set seat back to AVAILABLE if still LOCKED).

---

## Data Model (Summary)

### Redis

- Key: `seatmap:{showId}` (TTL: 30 min after show start).
- Value: Hash — seatId → `AVAILABLE` | `LOCKED:{userId}` | `BOOKED`.
- Lua script: check all seats AVAILABLE → set all to LOCKED:userId (atomic).

### MySQL (confirmed only)

- **Booked_Seats**: (booking_id, show_id, seat_id), with **UNIQUE(show_id, seat_id)** to prevent double booking at DB level.
- **Booking**: booking_id, show_id, user_id, status.

---

## Implementation Notes (Pseudo-code)

### Lock seats (Redis Lua)

```lua
-- KEYS[1] = seatmap:showId
-- ARGV[1] = userId
-- ARGV[2..] = seatIds
for i = 2, #ARGV do
  local status = redis.call('HGET', KEYS[1], ARGV[i])
  if status and status ~= 'AVAILABLE' then
    return 0  -- fail
  end
end
for i = 2, #ARGV do
  redis.call('HSET', KEYS[1], ARGV[i], 'LOCKED:' .. ARGV[1])
end
return 1
```

### Java (calling Redis)

```java
// No synchronized; atomicity in Redis
boolean lockSeats(String showId, List<String> seatIds, String userId) {
  String key = "seatmap:" + showId;
  Object result = redis.eval(LUA_LOCK_SCRIPT, Collections.singletonList(key), seatIds, userId);
  return Boolean.TRUE.equals(result);
}
```

---

## Files

| File | Description |
|------|-------------|
| `README.md` | This file (design, patterns, concurrency) |
| `User.java`, `Movie.java`, `Theatre.java`, `Screen.java`, `Seat.java` | Core entities |
| `Show.java`, `SeatStatus.java`, `BookingStatus.java`, `Booking.java` | Show and booking |
| `ShowSeatMap.java` | Per-show seat status; **per-show ReentrantLock** for atomic lock/confirm/release (mimics Redis Lua) |
| `BookingService.java` | Facade: lockSeats, confirmBooking, releaseSeats |

**Concurrency (in-memory):** One `ReentrantLock` per show in `ShowSeatMap`. Locking/confirming/releasing seats for a show is done under that lock so "check all AVAILABLE then set all LOCKED" is atomic. In production this would be replaced by Redis + Lua script.
