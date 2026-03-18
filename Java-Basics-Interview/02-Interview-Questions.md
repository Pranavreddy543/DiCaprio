# Crucial Java Interview Questions

## OOP & basics

### 1. What is the difference between JDK, JRE, and JVM?

- **JVM (Java Virtual Machine):** Runs bytecode. Platform-specific. "Run."
- **JRE (Java Runtime Environment):** JVM + core libraries (e.g. rt.jar). Needed to run Java applications.
- **JDK (Java Development Kit):** JRE + compiler (`javac`), debugger, and dev tools. Needed to develop and compile Java.

---

### 2. Is Java pass-by-value or pass-by-reference?

**Pass-by-value only.** For primitives, the value is copied. For objects, the **reference value** (the "pointer") is copied, not the object itself. So you can modify the object’s state inside the method, but reassigning the parameter does not change the caller’s variable.

```java
void changeRef(List<String> list) {
    list = new ArrayList<>();  // caller's reference unchanged
}
void changeContent(List<String> list) {
    list.add("x");  // caller's list is modified
}
```

---

### 3. Difference between `==` and `equals()`?

- **`==`:** For primitives, compares values. For objects, compares **references** (same object or not).
- **`equals()`:** Method for **logical equality**. Default in `Object` is same as `==`. Classes like `String`, `Integer` override it to compare content. Always use `equals()` for logical comparison of objects unless you explicitly need reference equality.

---

### 4. What is the contract between `equals()` and `hashCode()`?

- If `a.equals(b)` is true, then `a.hashCode() == b.hashCode()` must be true.
- If two objects have the same `hashCode`, they may or may not be `equals`.
- Use the **same set of fields** for both. Required for correct behavior in hash-based collections (`HashMap`, `HashSet`).

---

### 5. Why is String immutable? What are the benefits?

- Design choice: security (e.g. no change after passing to another layer), thread-safety (no sync needed), string pool (literals can be shared), safe use as key in maps.
- "Immutable" means no way to change the character sequence after creation; any "change" creates a new `String`.

---

### 6. Difference between `String`, `StringBuilder`, and `StringBuffer`?

| | String | StringBuilder | StringBuffer |
|---|--------|----------------|--------------|
| Mutable | No | Yes | Yes |
| Thread-safe | Yes (immutable) | No | Yes (synchronized) |
| Use when | Fixed text, few ops | Many in-place edits, single thread | Many in-place edits, multi-threaded |

Use `StringBuilder` for building strings in a loop or many concatenations; avoid repeated `String` concatenation in loops.

---

### 7. Difference between `final`, `finally`, and `finalize`?

- **`final`:** Keyword. Variable = constant; method = cannot override; class = cannot extend.
- **`finally`:** Block after `try-catch`; runs (almost) always; used for cleanup (e.g. closing resources).
- **`finalize()`:** Deprecated method in `Object`; was called by GC before reclaiming object. Do not rely on it; use try-with-resources or explicit cleanup instead.

---

### 8. Can you override a `static` method?

No. Static methods are resolved at compile time (static binding). Subclass can declare a method with the same signature, but it **hides** the parent’s static method, not overrides it. Polymorphism applies to instance methods only.

---

### 9. Can we overload `main()`?

Yes. Overloading is by parameter list. Only `public static void main(String[] args)` is used as the program entry point by the JVM. Other overloaded `main` methods are just normal methods.

---

### 10. Difference between abstract class and interface (pre-Java 8 and Java 8+)?

- **Abstract class:** Single inheritance. Can have constructors, instance state, any access modifiers. Mix abstract and concrete methods.
- **Interface:** Multiple implementation. Before Java 8: only public abstract methods and constants. From Java 8: `default` and `static` methods with bodies; still no instance state (no non-static fields). From Java 9: private methods in interface.

Use interface for "can-do" contracts; abstract class when you share code and state in a single inheritance hierarchy.

---

## Exceptions & IO

### 11. Checked vs unchecked exceptions?

- **Checked:** Subclasses of `Exception` (excluding `RuntimeException`). Must be caught or declared in `throws`. Example: `IOException`, `SQLException`.
- **Unchecked:** `RuntimeException` and its subclasses, and `Error`. Need not be declared or caught. Example: `NullPointerException`, `IllegalArgumentException`.

---

### 12. What is `try-with-resources`?

Introduced in Java 7. `try (ResourceType r = ...) { }`. Resources must implement `AutoCloseable`. `close()` is called automatically when the block exits (normal or exception), and exceptions from `close()` can be suppressed or added to the primary exception. Replaces manual `finally` that closes resources.

---

## Collections & generics

### 13. Difference between `ArrayList` and `LinkedList`?

- **ArrayList:** Backed by array. O(1) get/set by index; amortized O(1) add at end; O(n) add/remove in middle (shifting).
- **LinkedList:** Doubly linked list. O(n) get/set by index; O(1) add/remove at head/tail if you have the node; good for queues/deques, not for random access.

Default choice for "list of items" is usually `ArrayList`.

---

### 14. How does `HashMap` work? What about load factor and collision?

- Stores key-value in buckets by `hashCode()` of key. Index often `hash % capacity` (or similar).
- **Collision:** Two keys with same bucket. Handled by chaining (list/tree in bucket) or open addressing. In Java 8+, long chains in one bucket turn into a tree for performance.
- **Load factor** (default 0.75): When `size/capacity` exceeds it, capacity is roughly doubled and entries rehashed. Balances space and collision rate.

Keys must have consistent `equals()` and `hashCode()`.

---

### 15. Difference between `HashMap` and `Hashtable`?

| | HashMap | Hashtable |
|---|---------|-----------|
| Null key/value | One null key, many null values | No null key or value |
| Thread-safe | No | Yes (synchronized) |
| Legacy | Preferred | Legacy |

For thread-safe maps, prefer `ConcurrentHashMap` over `Hashtable`.

---

### 16. What is the difference between `Comparable` and `Comparator`?

- **Comparable:** Natural order. `compareTo(other)` in the class itself. Used by `Collections.sort(list)`, `TreeSet`, etc.
- **Comparator:** External order. Separate class or lambda: `compare(a, b)`. Used by `Collections.sort(list, comparator)`, `Comparator.comparing(MyClass::getField)`.

---

## Concurrency

### 17. Process vs thread?

- **Process:** Isolated program with its own memory. Heavy.
- **Thread:** Lightweight unit of execution within a process; shares process memory. Multiple threads share heap; each has its own stack and program counter.

---

### 18. How do you create a thread? Which approach is preferred?

- Extend `Thread` and override `run()`.
- Implement `Runnable` (or `Callable`) and pass to `new Thread(runnable)` or to an `ExecutorService`.

Preferred: use **`ExecutorService`** (e.g. `Executors.newFixedThreadPool(n)`) and submit `Runnable`/`Callable` instead of creating raw `Thread` objects. Gives pooling, lifecycle control, and futures.

---

### 19. Difference between `synchronized` and `volatile`?

- **synchronized:** Mutual exclusion (one thread at a time) and visibility. Locks on an object’s monitor.
- **volatile:** Visibility only. No locking; reads/writes go to main memory. No compound atomicity (e.g. `count++` is still read-modify-write); use `AtomicInteger` or synchronized for that.

---

### 20. What is the difference between `wait()` and `sleep()`?

- **`wait()`:** On an object; must be inside `synchronized` on that object. Releases the monitor so other threads can enter. Woken by `notify()`/`notifyAll()` or interrupt.
- **`sleep()`:** Static; on current thread. Does **not** release any lock. Wakes after time or on interrupt.

---

### 21. What is `ConcurrentHashMap`? How is it different from `HashMap`?

- **ConcurrentHashMap:** Thread-safe map without locking the whole map. Uses segment-level or bucket-level locking (or CAS). Allows concurrent reads and some concurrent writes.
- **HashMap:** Not thread-safe. For concurrent use, prefer `ConcurrentHashMap` over `Collections.synchronizedMap(new HashMap<>())` for better concurrency.

---

## Design & best practices

### 22. How do you design an immutable class?

- Make the class `final` (or prevent subclassing).
- Make all fields `private` and `final`; set only in constructor.
- No setters. Don’t expose mutable fields (e.g. return a copy of an internal list, or an unmodifiable view).
- If the class holds references to mutable objects, defensively copy them in and out.

---

### 23. What is the difference between `throw` and `throws`?

- **`throw`:** Statement that throws an exception instance: `throw new IOException("msg");`
- **`throws`:** Declares that a method may throw checked exceptions: `void read() throws IOException { }`

---

### 24. What are the principles of object-oriented programming?

- **Encapsulation:** Bundle data and behavior; hide internal state; expose through methods.
- **Inheritance:** Reuse and extend (subclass) existing types.
- **Polymorphism:** Same interface, different behavior (e.g. overriding, interfaces).
- **Abstraction:** Hide implementation details; expose only what’s needed (abstract classes, interfaces).

(Sometimes "Abstraction" is merged with encapsulation or listed separately.)

---

### 25. What is the diamond problem? How does Java handle it?

- **Diamond problem:** When a class could inherit from two classes that both define the same method (multiple inheritance of implementation).
- **Java:** No multiple inheritance of classes (single `extends`). Multiple inheritance of type is allowed via multiple `implements`. If two interfaces have the same default method, the class must override and choose behavior (or call one with `InterfaceName.super.method()`).

---

## Quick reference: must-know one-liners

- **JVM:** Runs bytecode; makes Java portable.
- **Immutable:** Object state cannot change after creation (e.g. `String`).
- **`final` variable:** Cannot be reassigned; for reference, the reference is constant, not the object.
- **Overloading:** Same method name, different parameters (compile-time).
- **Overriding:** Subclass method same signature as parent (runtime polymorphism).
- **`hashCode` + `equals`:** Same fields; must stay in sync for hash-based collections.
- **`ArrayList` vs `LinkedList`:** ArrayList for random access; LinkedList for frequent insert/remove at ends.
- **`HashMap`:** Hash table; O(1) average; keys need `equals` and `hashCode`.
- **Checked exception:** Must handle or declare; unchecked need not.
- **`synchronized`:** One thread at a time; `volatile`:** visibility across threads only.
