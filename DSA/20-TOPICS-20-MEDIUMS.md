# 20 Topics × 1 LeetCode Medium

> One representative **official LeetCode Medium** per pattern. Cover these to hit all major DSA topics quickly. Next: [21–40](21-40-TOPICS-20-MEDIUMS.md).

**All 20 problems are LeetCode Medium.**  
**How to use:** Solve in order or by weak area. For each: (1) Attempt yourself, (2) Identify pattern, (3) Code clean solution, (4) Note time/space complexity.

---

## The 20 Topics & Questions

| # | Topic | Pattern | LeetCode | Why This Problem |
|---|--------|---------|-----------|-------------------|
| 1 | **Two Pointers (opposite)** | Sort + two pointers from ends | [15. 3Sum](https://leetcode.com/problems/3sum/) | Classic two-pointer on sorted array; reduces to 2Sum |
| 2 | **Sliding Window (variable)** | Expand/shrink window, maintain invariant | [3. Longest Substring Without Repeating Characters](https://leetcode.com/problems/longest-substring-without-repeating-characters/) | Variable window + hash for "valid window" |
| 3 | **Prefix Sum + Hash** | prefix[j] - prefix[i] = k → count pairs | [560. Subarray Sum Equals K](https://leetcode.com/problems/subarray-sum-equals-k/) | Prefix sum + "complement" in hash |
| 4 | **Hash / Frequency** | Group or count by key | [49. Group Anagrams](https://leetcode.com/problems/group-anagrams/) | Key = normalized form (sort or count array) |
| 5 | **Linked List (dummy)** | Dummy node, one pass | [2. Add Two Numbers](https://leetcode.com/problems/add-two-numbers/) | Dummy head, carry, same-length logic |
| 6 | **Linked List (fast-slow)** | Two pointers, cycle or middle | [142. Linked List Cycle II](https://leetcode.com/problems/linked-list-cycle-ii/) | Cycle detection + cycle start (Floyd) |
| 7 | **Monotonic Stack** | Next greater / previous smaller | [739. Daily Temperatures](https://leetcode.com/problems/daily-temperatures/) | Classic "next greater" with indices |
| 8 | **BFS (grid / level)** | Queue, layers, shortest in unweighted | [994. Rotting Oranges](https://leetcode.com/problems/rotting-oranges/) | Multi-source BFS, level = time |
| 9 | **Heap / Priority Queue** | Top K or Kth largest | [347. Top K Frequent Elements](https://leetcode.com/problems/top-k-frequent-elements/) | Freq map + min-heap of size K |
| 10 | **Binary Tree (DFS)** | Recursion, pass state down/up | [98. Validate Binary Search Tree](https://leetcode.com/problems/validate-binary-search-tree/) | Range (min, max) per node |
| 11 | **Binary Tree (path/sum)** | DFS + backtrack, root-to-leaf path | [113. Path Sum II](https://leetcode.com/problems/path-sum-ii/) | Find all root-to-leaf paths with target sum; classic path backtrack |
| 12 | **BST (inorder / property)** | Inorder = sorted; use BST property | [230. Kth Smallest Element in a BST](https://leetcode.com/problems/kth-smallest-element-in-a-bst/) | Inorder + count to k |
| 13 | **Graph (BFS/DFS)** | Traversal, visited, components | [200. Number of Islands](https://leetcode.com/problems/number-of-islands/) | Grid as graph, count components |
| 14 | **Topological Sort** | DAG ordering, in-degree or DFS | [207. Course Schedule](https://leetcode.com/problems/course-schedule/) | Detect cycle + topological order |
| 15 | **Graph (shortest path)** | BFS unweighted / Dijkstra weighted | [743. Network Delay Time](https://leetcode.com/problems/network-delay-time/) | Single-source shortest path (Dijkstra) |
| 16 | **DP (1D)** | Linear state, recurrence | [198. House Robber](https://leetcode.com/problems/house-robber/) | Classic "take or skip" DP |
| 17 | **DP (2D)** | Grid or two sequences | [1143. Longest Common Subsequence](https://leetcode.com/problems/longest-common-subsequence/) | Classic 2D string DP |
| 18 | **Binary Search (sorted)** | Reduce half, boundary | [33. Search in Rotated Sorted Array](https://leetcode.com/problems/search-in-rotated-sorted-array/) | Sorted + rotated; which half to take |
| 19 | **Binary Search (answer)** | Binary search on value/range | [1011. Capacity To Ship Packages Within D Days](https://leetcode.com/problems/capacity-to-ship-packages-within-d-days/) | "Min capacity" = binary search on answer |
| 20 | **Backtracking** | Choose / explore / undo | [39. Combination Sum](https://leetcode.com/problems/combination-sum/) | Reuse same element; standard backtrack template |

---

## Quick Reference: Pattern → Question

| Pattern | LeetCode # | Title |
|---------|------------|--------|
| Two pointers (3Sum) | 15 | 3Sum |
| Sliding window | 3 | Longest Substring Without Repeating |
| Prefix sum + hash | 560 | Subarray Sum Equals K |
| Hash / grouping | 49 | Group Anagrams |
| Linked list (dummy) | 2 | Add Two Numbers |
| Linked list (cycle) | 142 | Linked List Cycle II |
| Monotonic stack | 739 | Daily Temperatures |
| BFS grid | 994 | Rotting Oranges |
| Heap (top K) | 347 | Top K Frequent Elements |
| Tree (BST validate) | 98 | Validate BST |
| Tree (path sum) | 113 | Path Sum II |
| BST (kth smallest) | 230 | Kth Smallest in BST |
| Graph (islands) | 200 | Number of Islands |
| Topological sort | 207 | Course Schedule |
| Shortest path | 743 | Network Delay Time |
| DP 1D | 198 | House Robber |
| DP 2D | 1143 | Longest Common Subsequence |
| Binary search (rotated) | 33 | Search in Rotated Sorted Array |
| Binary search (answer) | 1011 | Capacity To Ship Packages |
| Backtracking | 39 | Combination Sum |

---

## By Difficulty (within Medium)

**Easier Medium (warm-up):** 49, 2, 739, 98, 230, 198, 39, 113  
**Core Medium:** 15, 3, 560, 142, 994, 347, 200, 207, 1143, 33  
**Trickier Medium:** 743, 1011  

---

## Checklist

- [ ] 1. Two Pointers — 15. 3Sum  
- [ ] 2. Sliding Window — 3. Longest Substring  
- [ ] 3. Prefix Sum + Hash — 560. Subarray Sum Equals K  
- [ ] 4. Hash / Grouping — 49. Group Anagrams  
- [ ] 5. Linked List (dummy) — 2. Add Two Numbers  
- [ ] 6. Linked List (cycle) — 142. Linked List Cycle II  
- [ ] 7. Monotonic Stack — 739. Daily Temperatures  
- [ ] 8. BFS — 994. Rotting Oranges  
- [ ] 9. Heap — 347. Top K Frequent Elements  
- [ ] 10. Tree DFS — 98. Validate BST  
- [ ] 11. Tree Path — 113. Path Sum II  
- [ ] 12. BST — 230. Kth Smallest in BST  
- [ ] 13. Graph BFS/DFS — 200. Number of Islands  
- [ ] 14. Topological Sort — 207. Course Schedule  
- [ ] 15. Shortest Path — 743. Network Delay Time  
- [ ] 16. DP 1D — 198. House Robber  
- [ ] 17. DP 2D — 1143. Longest Common Subsequence  
- [ ] 18. Binary Search — 33. Search in Rotated Sorted Array  
- [ ] 19. Binary Search (answer) — 1011. Capacity To Ship Packages  
- [ ] 20. Backtracking — 39. Combination Sum  

---

## Links (copy-paste)

```
https://leetcode.com/problems/3sum/
https://leetcode.com/problems/longest-substring-without-repeating-characters/
https://leetcode.com/problems/subarray-sum-equals-k/
https://leetcode.com/problems/group-anagrams/
https://leetcode.com/problems/add-two-numbers/
https://leetcode.com/problems/linked-list-cycle-ii/
https://leetcode.com/problems/daily-temperatures/
https://leetcode.com/problems/rotting-oranges/
https://leetcode.com/problems/top-k-frequent-elements/
https://leetcode.com/problems/validate-binary-search-tree/
https://leetcode.com/problems/path-sum-ii/
https://leetcode.com/problems/kth-smallest-element-in-a-bst/
https://leetcode.com/problems/number-of-islands/
https://leetcode.com/problems/course-schedule/
https://leetcode.com/problems/network-delay-time/
https://leetcode.com/problems/house-robber/
https://leetcode.com/problems/longest-common-subsequence/
https://leetcode.com/problems/search-in-rotated-sorted-array/
https://leetcode.com/problems/capacity-to-ship-packages-within-d-days/
https://leetcode.com/problems/combination-sum/
```
