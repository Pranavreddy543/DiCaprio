# Interview Slots — LLD

## Problem Statement

Design a system for **interview slot management**: interviewers have availability windows; the system creates **slots** of fixed duration, and **candidates** can book an available slot. No double booking; support high concurrency.

---

## Requirements

### Functional

- **Interviewer**: id, availableFrom, availableTo (time window).
- **Slots**: Created from interviewer windows (e.g. 30-min slots). Each slot has interviewerId, start, end, status (AVAILABLE | BOOKED).
- **Candidate**: Books one slot (by time range); system assigns one available slot and marks it BOOKED.

### Non-Functional

- **Concurrency**: Many candidates may book the same time range; only one must get a slot. No in-memory locks required if we use **DB atomic updates**.
- **Consistency**: Store timestamps in UTC; convert to local only at presentation.

---

## Design

### Core Entities

- **Interviewer** — id, availableFrom, availableTo (UTC).
- **Slot** — slotId, interviewerId, startTime, endTime, status.
- **SlotService** — createSlotsFromInterviewers(), getAvailableSlots(), bookSlot(start, end).
- **Candidate** — id (for attribution).

### Patterns Used

| Pattern | Where | Why |
|---------|--------|-----|
| **Factory / Builder** | Slot creation from interviewer windows. | Encapsulate slot generation logic. |
| **Repository** | Slot table in DB; queries for availability and booking. | Persistence and atomic update. |

---

## Concurrency Handling

1. **No application-level lock**  
   We avoid in-memory locks and rely on **atomic conditional updates** in the database.

2. **Booking**  
   - Expose to UI: aggregated available time ranges (e.g. “10:00–10:30 has 5 slots”).  
   - When candidate clicks “Book 10:00–10:30”, backend runs a **single atomic update** that claims one physical slot:
   - `UPDATE slot_table SET status = 'booked' WHERE start_time = ? AND end_time = ? AND status = 'available' LIMIT 1`
   - Only one such update succeeds for a given (start, end); others get 0 rows updated. Return success/failure to the client.

3. **Schema**  
   - **Unique constraint** on (interviewer_id, start_time, end_time) so the same slot cannot be inserted twice.  
   - **Index** on (start_time, end_time, status) for fast “find available slot” and for the UPDATE above.

4. **Cleanup**  
   - Periodic job (cron/Quartz): `DELETE FROM slot_table WHERE end_time < NOW() - INTERVAL 7 DAY` (or similar retention).

5. **Timezone**  
   - Store all times in **UTC** in the DB. Convert to local only when displaying to user. Avoids DST and cross-region bugs.

---

## DB Schema (Summary)

```sql
CREATE TABLE slot_table (
  slot_id INT PRIMARY KEY AUTO_INCREMENT,
  interviewer_id CHAR(10) NOT NULL,
  start_time TIMESTAMP NOT NULL,
  end_time TIMESTAMP NOT NULL,
  status ENUM('available', 'booked') NOT NULL,
  UNIQUE KEY unique_slot (interviewer_id, start_time, end_time),
  KEY availability_idx (start_time, end_time, status)
);
```

### Slot creation (no concurrency issue)

- For each interviewer: for current = availableFrom; while current + duration <= availableTo; create slot (current, current + duration); current += duration.
- Insert slots (batch or one-by-one). Unique key prevents duplicates.

### Book slot (atomic)

```sql
UPDATE slot_table
SET status = 'booked'
WHERE start_time = ? AND end_time = ? AND status = 'available'
LIMIT 1;
-- Check rowCount() > 0 for success
```

---

## Files

| File | Description |
|------|-------------|
| `README.md` | This file (design, patterns, concurrency) |
| `Interviewer.java` | id, availableFrom, availableTo (UTC) |
| `Slot.java` | slotId, interviewerId, startTime, endTime; **AtomicReference&lt;SlotStatus&gt;** and **tryBook()** (CAS) |
| `SlotStatus.java` | AVAILABLE, BOOKED |
| `SlotService.java` | **createSlotsFromInterviewers** (factory), **getAvailableSlots**, **bookSlot** (atomic find-and-mark) |
| `Candidate.java` | id, name |

**Concurrency (in-memory):** `SlotService.bookSlot()` uses a single **ReentrantLock** to atomically find the first available slot with matching (start, end) and call `slot.tryBook(candidateId)` (CAS). This mimics the DB pattern `UPDATE slot_table SET status = 'booked' WHERE ... LIMIT 1`. Slots are stored in **CopyOnWriteArrayList** for thread-safe iteration.
