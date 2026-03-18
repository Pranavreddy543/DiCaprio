# Parking Lot — LLD

## Problem Statement

Design a **parking lot** that supports multiple floors, different vehicle types (Car, Bike, Truck), and different slot types. Vehicles park in an available slot of the correct type; payment and exit free the slot.

---

## Requirements

### Functional

- **Floors** with **slots**. Each slot has a type (e.g. BIKE, CAR, TRUCK).
- **Park**: Find first available slot for vehicle type, assign vehicle, return ticket.
- **Unpark**: Given ticket (or vehicle id), free the slot.
- **Pricing**: Optional — different rates per slot type (Strategy).

### Non-Functional

- **Thread-safe**: Multiple vehicles can park/unpark concurrently; no double assignment of the same slot.

---

## Design

### Core Entities

- **ParkingLot** — facade; holds floors and slot allocation.
- **Floor** — list of **Slot**s.
- **Slot** — id, type (BIKE/CAR/TRUCK), state (AVAILABLE, OCCUPIED).
- **Vehicle** — id, type (Bike, Car, Truck).
- **Ticket** — ticketId, vehicleId, slotId, floorId, startTime.
- **PricingStrategy** — compute fee from duration and slot type (Strategy).

### Patterns Used

| Pattern | Where | Why |
|---------|--------|-----|
| **Strategy** | PricingStrategy (e.g. FlatRate vs PerHour). | Different pricing policies. |
| **Factory** | VehicleFactory or SlotFactory. | Create vehicles/slots by type. |
| **Observer** | Optional: notify when slot becomes free (for displays). | Decouple slot state from UI. |

---

## Concurrency Handling

1. **Per-slot lock**  
   Each `Slot` has a `ReentrantLock`. To park, find a slot of the right type with state AVAILABLE, then lock that slot, double-check state, set OCCUPIED and vehicleId, create ticket, unlock. To unpark, lock the slot, set AVAILABLE, clear vehicleId, unlock.

2. **Finding a slot**  
   Iterate floors/slots; the first slot where `tryLock()` succeeds and state is AVAILABLE can be used. If we don’t use tryLock, we might deadlock (thread A holds slot1, wants slot2; thread B holds slot2, wants slot1). So: either lock the whole lot briefly to “reserve” a slot (then release global lock and lock only that slot to assign), or use tryLock with retry/backoff.

   Simpler approach: **single lock for allocation** — when finding a slot, take a global lock, find available slot, mark it OCCUPIED, release global lock, then create ticket. Unpark: global lock, mark slot AVAILABLE, release. This serializes park/unpark but is correct and easy to explain.

   Better approach: **tryLock per slot**. To park: iterate slots, tryLock(slot), if acquired check state and assign, else unlock and try next. No global lock; high concurrency.

3. **Slot state**  
   State (AVAILABLE/OCCUPIED) is only updated under that slot’s lock, so no race.

---

## Files

- `README.md` — this file
- `Slot.java`, `SlotType.java`, `Floor.java`
- `Vehicle.java`, `Ticket.java`
- `ParkingLot.java`
- `PricingStrategy.java` (optional)
