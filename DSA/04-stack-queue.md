# Stack & Queue

> LIFO vs FIFO. Used in DFS, BFS, parsing, monotonic problems.

---

## Stack

- **Use:** DFS, parenthesis matching, undo, expression evaluation
- **Monotonic stack:** Maintain sorted order; next greater/smaller element

```cpp
// Next Greater Element - monotonic decreasing stack
stack<int> st;
vector<int> result(n, -1);
for (int i = 0; i < n; i++) {
    while (!st.empty() && arr[st.top()] < arr[i]) {
        result[st.top()] = arr[i];
        st.pop();
    }
    st.push(i);
}
```

---

## Queue

- **Use:** BFS, level-order traversal, sliding window (deque)
- **Priority Queue (Heap):** Top K, merge K sorted, Dijkstra

---

## Deque (Double-ended Queue)

- Push/pop from both ends
- **Sliding window max:** Monotonic deque (store indices; front = max)

---

## Common Problems

| Problem | Approach |
|---------|----------|
| Valid Parentheses | Stack |
| Min Stack | Stack + min tracking |
| Next Greater Element | Monotonic stack |
| Sliding Window Maximum | Monotonic deque |
| Implement Queue using Stacks | Two stacks |
| Level Order Traversal | BFS with queue |

---

## Priority Queue

A **Priority Queue** adds and removes elements according to **priority**, not insertion order. The element with highest priority is always removed first.

- **Internally** uses a **heap** data structure (usually a binary heap).
- **Default:** Max-heap behavior — higher value ⇒ higher priority. This can be changed to any scheme (e.g. min-heap, custom object comparison) via a **comparator**.

### Syntax

**C++** — `std::priority_queue` in `<queue>`:

```cpp
priority_queue<T, Container, Compare> pq;
```

| Part | Meaning |
|------|--------|
| **T** | Element type |
| **Container** | Underlying container (default: `vector<T>`) |
| **Compare** | How to compare two elements for priority. Optional; if omitted, `std::less<T>` is used ⇒ **max-heap** (larger value = higher priority). Use `std::greater<T>` for **min-heap**. |

**Max-heap (default):**
```cpp
priority_queue<int> pq;
```

**Min-heap:**
```cpp
priority_queue<int, vector<int>, greater<int>> pq;
```

### Operations

| Operation | C++ | Description |
|-----------|-----|-------------|
| Access top | `pq.top()` | Highest-priority element (no remove) |
| Remove top | `pq.pop()` | Remove highest-priority element |
| Insert | `pq.push(x)` | Add element; heap is reordered |
| Empty? | `pq.empty()` | True if no elements |
| Size | `pq.size()` | Number of elements |

### Time complexity (worst case)

| Operation | Time |
|-----------|------|
| `push` (insert) | **O(log n)** |
| `pop` (remove top) | **O(log n)** |
| `top` (access top) | **O(1)** |
| `size`, `empty` / `isEmpty` | **O(1)** |

**Why O(log n) for insert and remove?** The structure is a binary heap. Insert and remove-top require restoring the heap property by moving the element along a path from root to leaf (or leaf to root), which is at most the height of the tree ⇒ **O(log n)**.

### Space complexity

- **Overall:** **O(n)** — the queue stores all n elements in the underlying container (default: `std::vector`).

### Typical uses

- **Top K** (largest or smallest K elements)
- **Merge K sorted** lists/streams
- **Dijkstra / shortest path** (always expand smallest distance)
- **Median** (two heaps: max-heap for lower half, min-heap for upper half)

---

## Interview Tips

- Stack for DFS, recursion simulation, matching
- Queue for BFS, level-order
- Monotonic stack: "next greater" / "previous smaller" type problems
