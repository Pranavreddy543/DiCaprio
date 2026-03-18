# Library Management System — LLD

## Problem Statement

Design a **library management system** where members can borrow books, return them, and pay fines for late returns. Multiple members may query availability and attempt to borrow the same book concurrently.

---

## Requirements

### Functional

- **Books**: Title, author, ISBN; multiple physical **copies** (BookItem).
- **Members**: Register, borrow books, return books.
- **Borrow**: One member can borrow one copy at a time; return by due date.
- **Fines**: Calculate fine for late return (e.g. per-day rate).
- **Reservation**: Optional — reserve a book when all copies are borrowed.

### Non-Functional

- **Thread-safe**: Concurrent borrow/return on different copies and same copy must be consistent.
- **No double assignment**: One copy assigned to at most one member at a time.

---

## Design

### Core Entities

- **Book** — catalog entry (title, author, ISBN).
- **BookItem** — physical copy of a book; has barcode and **state** (AVAILABLE, BORROWED, RESERVED).
- **Member** — id, name; holds list of borrowed BookItems or borrowing records.
- **BorrowingRecord** — member, bookItem, borrowedAt, dueDate, returnedAt (if returned).
- **FineCalculator** — Strategy to compute fine from due date and return date.
- **Library** — facade: registerMember, borrowBook, returnBook, searchByTitle.

### Patterns Used

| Pattern | Where | Why |
|---------|--------|-----|
| **State** | BookItem status: AVAILABLE → BORROWED → AVAILABLE (and optional RESERVED). | Valid transitions and actions depend on current state. |
| **Strategy** | FineCalculator (e.g. FlatDailyFine vs LinearFine). | Different libraries may have different fine policies. |
| **Factory** | BookItemFactory or Library creating BookItems. | Centralized creation of copies with barcode. |

---

## Concurrency Handling

1. **Lock per BookItem**  
   Each `BookItem` has a `ReentrantLock`. To borrow or return, a thread must hold that copy’s lock. This prevents two members from borrowing the same copy at the same time.

2. **Get-or-create records**  
   Use `ConcurrentHashMap` for:  
   - `bookId → List<BookItem>>` (or similar)  
   - `memberId → Member`  
   So that concurrent registration and book addition are safe.

3. **Borrow flow**  
   - Find an available copy (e.g. first with state AVAILABLE).  
   - Lock that copy; double-check state is still AVAILABLE; set state to BORROWED and set current member; create BorrowingRecord; unlock.  
   - If no copy available, return “not available” (or enqueue reservation).

4. **Return flow**  
   - Lock the same BookItem; verify it is BORROWED and (optionally) that the returner is the borrower; set state to AVAILABLE; update BorrowingRecord; compute fine; unlock.

5. **No global lock**  
   Only the specific BookItem is locked, so other books can be borrowed/returned concurrently.

---

## Class Diagram (Sketch)

```
Library (Facade)
  - books: Map<String, Book>
  - bookItems: Map<String, List<BookItem>>
  - members: ConcurrentHashMap<String, Member>
  - fineCalculator: FineCalculator
  + borrow(memberId, bookId): BorrowingRecord | null
  + return(bookItemId): double (fine)

BookItem
  - barcode, bookId
  - state: BookItemState (enum)
  - lock: ReentrantLock
  + borrow(memberId): boolean
  + return(): boolean

FineCalculator (Strategy)
  + compute(dueDate, returnDate): double
FlatDailyFineCalculator implements FineCalculator
```

---

## Files

- `README.md` — this file
- `Book.java`, `BookItem.java`, `BookItemState.java`
- `Member.java`, `BorrowingRecord.java`
- `FineCalculator.java`, `FlatDailyFineCalculator.java`
- `Library.java`
