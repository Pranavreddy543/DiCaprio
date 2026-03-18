# DSA — Interview Cheat Sheet

> Quick reference before coding rounds.

---

## Pattern → Approach

| Pattern | When to Use | Example |
|---------|-------------|---------|
| **Two pointers** | Sorted array, pair finding | Two sum, palindrome |
| **Sliding window** | Subarray/substring, contiguous | Max sum, longest substring |
| **Hash map** | O(1) lookup, frequency | Two sum, anagrams |
| **Fast-slow pointer** | Linked list cycle, middle | Cycle detection |
| **Monotonic stack** | Next/prev greater/smaller | Next greater element |
| **BFS** | Shortest path (unweighted), level-order | Word ladder, tree levels |
| **DFS** | Path, cycle, explore all | Islands, graph traversal |
| **Binary search** | Sorted, or search space | Search, capacity |
| **DP** | Overlapping subproblems, optimal | Climbing stairs, LCS |
| **Backtracking** | All combinations/permutations | Subsets, N-Queens |

---

## Complexity

| Sort | O(n log n) |
| Hash | O(1) avg |
| Heap op | O(log n) |
| BST op | O(log n) |
| DFS/BFS | O(V + E) |

---

## C++ Quick Reference

```cpp
#include <vector>
#include <algorithm>
#include <unordered_map>
#include <unordered_set>
#include <queue>
#include <stack>

sort(arr.begin(), arr.end());
sort(v.begin(), v.end());

vector<int> v = {1, 2, 3};

// map: use count(k) or find; default 0 for int if using []
mp[k] = mp.count(k) ? mp[k] + 1 : 1;
// or: unordered_map<int,int> mp; then mp[x]++;

priority_queue<int> pq;                    // max-heap
priority_queue<int, vector<int>, greater<int>> pq_min;  // min-heap

stack<int> st;
queue<int> q;
deque<int> dq;

string s;  s += c;  // or build with stringstream
```

---

## Edge Cases

- Empty input
- Single element
- Two elements
- All same
- Duplicates
- Negative numbers
- Integer overflow (use long long, mid = left + (right-left)/2)
