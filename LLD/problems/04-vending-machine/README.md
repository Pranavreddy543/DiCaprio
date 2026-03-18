# Vending Machine — LLD

## Problem Statement

Design a **vending machine** that dispenses items when the user selects a product and inserts sufficient money. The machine has inventory (items in slots), accepts coins/notes, and returns change.

---

## Requirements

### Functional

- **States**: IDLE → SELECT_ITEM → COLLECTING_MONEY → DISPENSE → (return to IDLE or COLLECTING_MONEY if insufficient).
- **Inventory**: Multiple slots; each slot has a product and quantity.
- **Payment**: Accept coins; support cancel (return inserted money).
- **Dispense**: Eject item and change; update inventory.

### Non-Functional

- **Thread-safe**: Only one user interaction at a time (single machine). Use intrinsic lock (`synchronized`) on the machine so one operation runs at a time.

---

## Design

### Core Entities

- **VendingMachine** — main class; holds state, inventory, inserted amount.
- **VendingMachineState** — interface (State pattern): idle, selectItem, collectMoney, dispense.
- **Inventory** — map of slotId → ProductSlot (product + quantity).
- **Product** — name, price.
- **Coin** — enum or class for accepted denominations.

### Patterns Used

| Pattern | Where | Why |
|---------|--------|-----|
| **State** | IDLE, SELECTING, COLLECTING_MONEY, DISPENSING. | Actions (insertCoin, select, cancel) depend on current state. |
| **Strategy** | Optional: different change algorithms (greedy vs exact). | Encapsulate change calculation. |

---

## Concurrency Handling

- **Single lock**: The vending machine is used by one user at a time. All public methods that change state are `synchronized` on the machine instance. This avoids races between selectItem, insertCoin, dispense, cancel.
- **Inventory**: Updated only inside synchronized methods, so no separate lock needed for inventory.

---

## Files

- `README.md` — this file
- `VendingMachineState.java`, `IdleState.java`, `SelectingState.java`, etc. (or single class with enum state)
- `VendingMachine.java`, `Product.java`, `ProductSlot.java`
