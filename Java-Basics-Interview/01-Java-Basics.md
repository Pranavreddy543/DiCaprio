# Java Basics — What You Need to Know

## 1. Language fundamentals

- **Platform-independent:** Compiles to bytecode (`.class`), runs on JVM. "Write once, run anywhere."
- **Strongly typed:** Every variable has a declared type.
- **Case-sensitive:** `myVar` and `MyVar` are different.
- **Entry point:** `public static void main(String[] args)`.

### Keywords to know

| Keyword | Use |
|--------|-----|
| `final` | Variable: cannot reassign. Method: cannot override. Class: cannot extend. |
| `static` | Belongs to class, not instance. Shared across all instances. |
| `void` | Method returns nothing. |
| `this` | Reference to current object. |
| `super` | Reference to parent class (constructor, method, or field). |
| `abstract` | Class: cannot instantiate. Method: no body, must be overridden. |
| `interface` | Contract: abstract methods (and from Java 8: default/static methods). |
| `extends` | Single inheritance for classes. |
| `implements` | Class implements one or more interfaces. |
| `synchronized` | One thread at a time for method or block. |
| `volatile` | Variable always read/written from main memory (visibility across threads). |
| `transient` | Field skipped during serialization. |
| `default` (in interface) | Method with body in interface (Java 8+). |

---

## 2. Primitives vs objects

| Primitive | Wrapper | Size / notes |
|-----------|---------|----------------|
| `boolean` | `Boolean` | — |
| `byte` | `Byte` | 8 bits |
| `char` | `Character` | 16 bits, Unicode |
| `short` | `Short` | 16 bits |
| `int` | `Integer` | 32 bits |
| `long` | `Long` | 64 bits |
| `float` | `Float` | 32 bits |
| `double` | `Double` | 64 bits |

- Primitives live on stack (or inside object); wrappers are objects (heap).
- Autoboxing: primitive → wrapper. Unboxing: wrapper → primitive.
- `Integer` cache: -128 to 127 often cached; same reference for same value in that range.

---

## 3. OOP in Java

### Encapsulation

- Hide state; expose via getters/setters or behavior.
- Use `private` fields and public (or package) methods.

### Inheritance

- Single inheritance: one `extends` per class.
- Subclass gets parent’s non-private members; can override methods.
- Constructor: first line can be `super(...)`; if omitted, no-arg `super()` is implied.

### Polymorphism

- **Compile-time:** Overloading (same name, different parameter list).
- **Runtime:** Overriding (same signature in subclass). Which method runs is decided by actual object type.

### Abstraction

- `abstract` class: can have abstract and concrete methods; constructors; state.
- `interface`: contract; from Java 8 can have `default` and `static` methods.

### Important rules

- Override: same name, same parameters, compatible return (covariant allowed). Use `@Override`.
- Overload: same name, different parameters; return type can differ.
- You cannot override `static`, `final`, or `private` methods (they are not polymorphic in the override sense).

---

## 4. `equals` and `hashCode`

- **`equals(Object obj)`:** Define when two objects are logically equal (compare meaningful fields).
- **`hashCode()`:** Must be consistent with `equals`: if `a.equals(b)` then `a.hashCode() == b.hashCode()`.
- Used by `HashMap`, `HashSet`, etc. Unequal `hashCode` can be equal, but equal objects must have same `hashCode`.
- Override both together; use same set of fields for both.

---

## 5. `String`

- **Immutable:** Every "change" creates a new `String`.
- **Pool:** Literals (e.g. `"hello"`) are in the string pool; `new String("hello")` is a new object.
- `==` compares references; `equals()` compares character content.
- `StringBuilder` / `StringBuffer`: mutable; use for many concatenations. `StringBuffer` is thread-safe.

---

## 6. Collections (java.util)

| Interface | Implementations | Ordering | Duplicates | Null | Notes |
|-----------|-----------------|----------|------------|------|--------|
| `List` | `ArrayList`, `LinkedList` | Yes | Yes | Yes* | *ArrayList: yes; LinkedList: yes |
| `Set` | `HashSet`, `LinkedHashSet`, `TreeSet` | HashSet: no; others: yes | No | HashSet: one | TreeSet: sorted |
| `Queue` | `LinkedList`, `PriorityQueue`, `ArrayDeque` | Depends | Yes | Depends | FIFO / priority |
| `Map` | `HashMap`, `LinkedHashMap`, `TreeMap` | HashMap: no; others: yes | Keys unique | HashMap: one null key | TreeMap: sorted keys |

- **ArrayList:** Resizable array; O(1) get/set by index; amortized O(1) add at end.
- **LinkedList:** Doubly linked; O(1) add/remove at ends; O(n) by index.
- **HashMap:** Hash table; O(1) average get/put; keys need `equals` + `hashCode`.
- **HashSet:** Backed by `HashMap` (element as key).
- **TreeMap / TreeSet:** Red-black tree; O(log n); keys/elements must be comparable or provide `Comparator`.

---

## 7. Exceptions

- **Throwable:** `Error` (e.g. OutOfMemoryError) and `Exception`.
- **Exception:** **Checked** (must handle or declare, e.g. `IOException`) and **unchecked** (`RuntimeException`, e.g. `NullPointerException`, `IllegalArgumentException`).
- `try` → `catch` → `finally`. `finally` runs even if `return` or exception (unless JVM exits).
- `try-with-resources` (Java 7+): `try (Resource r = ...) { }` — auto-close for `AutoCloseable`.
- Don’t swallow exceptions; don’t use exceptions for normal control flow.

---

## 8. Access modifiers

| Modifier | Class | Package | Subclass | World |
|----------|-------|---------|----------|--------|
| `public` | ✓ | ✓ | ✓ | ✓ |
| `protected` | ✓ | ✓ | ✓ | ✗ |
| (default/package) | ✓ | ✓ | ✗ | ✗ |
| `private` | ✓ | ✗ | ✗ | ✗ |

- Top-level class: only `public` or package-private.

---

## 9. Concurrency basics

- **Process:** Separate program; own memory. **Thread:** Lightweight unit within a process; shared memory.
- **Ways to create thread:** Extend `Thread` (override `run`) or implement `Runnable`/`Callable` and pass to `new Thread(runnable)` or `ExecutorService`.
- **`synchronized`:** On method or block; one thread at a time (per monitor).
- **`volatile`:** No caching per thread; visibility of writes across threads (no compound atomicity).
- **`wait()` / `notify()` / `notifyAll()`:** On the same object’s monitor; must be in `synchronized` block.
- Prefer **`java.util.concurrent`:** `ExecutorService`, `ConcurrentHashMap`, `CountDownLatch`, `CyclicBarrier`, etc.

---

## 10. Java 8+ highlights

- **Lambdas:** `(a, b) -> a + b`; used with functional interfaces (one abstract method).
- **Stream API:** `list.stream().filter(...).map(...).collect(...)`; lazy; can be parallel (`.parallelStream()`).
- **Optional:** Wrap possibly null value; `ifPresent`, `orElse`, `orElseGet`, `map`, `flatMap`.
- **Interface:** `default` and `static` methods.
- **Date/Time:** `java.time`: `LocalDate`, `LocalDateTime`, `ZonedDateTime`, etc. (prefer over `Date`/`Calendar`).

---

## 11. Other important points

- **Pass by value:** Method arguments are always passed by value. For objects, the reference (value) is copied, so the object content can be changed via that reference.
- **Immutable class:** Make class `final` (or make constructors private and provide factory), all fields `final` and set in constructor, no setters, don’t expose mutable fields (or return copies).
- **Serialization:** Implement `Serializable`; use `serialVersionUID` for versioning; `transient` to skip fields.
- **`Comparable` vs `Comparator`:** `Comparable`: natural order (e.g. `a.compareTo(b)`). `Comparator`: external order (e.g. `Comparator.comparing(Person::getName)`).
- **`clone()`:** Must implement `Cloneable`; override `clone()` and usually call `super.clone()` then copy mutable fields if needed; prefer copy constructors or factories.
