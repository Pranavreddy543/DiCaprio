# 21–40 Topics × 1 LeetCode Medium

> **20 official LeetCode Medium** problems from **different** patterns. Use after [1–20](20-TOPICS-20-MEDIUMS.md) or to broaden coverage.

**All 20 problems are LeetCode Medium.**  
**How to use:** Solve in order or by weak area. For each: (1) Attempt yourself, (2) Identify pattern, (3) Code clean solution, (4) Note time/space complexity.

---

## The 20 Topics & Questions (21–40)

| # | Topic | Pattern | LeetCode | Why This Problem |
|---|--------|---------|-----------|-------------------|
| 21 | **Merge Intervals** | Sort by start, merge overlapping | [56. Merge Intervals](https://leetcode.com/problems/merge-intervals/) | Classic interval merge; foundation for interval problems |
| 22 | **Greedy (reconstruct)** | Sort + insert by condition | [406. Queue Reconstruction by Height](https://leetcode.com/problems/queue-reconstruction-by-height/) | Greedy order + "insert at index" |
| 23 | **Trie** | Prefix tree, search with wildcard | [211. Design Add and Search Words Data Structure](https://leetcode.com/problems/design-add-and-search-words-data-structure/) | Trie + DFS for "." wildcard |
| 24 | **Union Find** | Disjoint set, connect components | [547. Number of Provinces](https://leetcode.com/problems/number-of-provinces/) | Count connected components with UF |
| 25 | **Bit Manipulation** | Count bits, XOR/mask tricks | [137. Single Number II](https://leetcode.com/problems/single-number-ii/) | One unique among triplets; bit state |
| 26 | **Stack (nested)** | Stack for nesting / brackets | [394. Decode String](https://leetcode.com/problems/decode-string/) | Nested brackets + repeat; two stacks or recursion |
| 27 | **Monotonic Deque** | Deque for max/min in window | [1438. Longest Continuous Subarray With Absolute Diff ≤ Limit](https://leetcode.com/problems/longest-continuous-subarray-with-absolute-diff-less-than-or-equal-to-limit/) | Two deques (min + max) in variable window; classic monotonic deque |
| 28 | **Matrix (traversal)** | Layer-by-layer or direction flip | [54. Spiral Matrix](https://leetcode.com/problems/spiral-matrix/) | Boundaries + direction; avoid re-visit |
| 29 | **String (palindrome)** | Expand or DP for palindromes | [647. Palindromic Substrings](https://leetcode.com/problems/palindromic-substrings/) | Count all palindromic substrings; expand from center |
| 30 | **DP (string)** | Substring/subsequence + dict | [139. Word Break](https://leetcode.com/problems/word-break/) | "Can segment?" — prefix in dict + DP |
| 31 | **Design (LRU)** | Hash map + doubly linked list | [146. LRU Cache](https://leetcode.com/problems/lru-cache/) | O(1) get/put with eviction; classic design |
| 32 | **Math (simulation)** | Division / modulo, detect cycle | [166. Fraction to Recurring Decimal](https://leetcode.com/problems/fraction-to-recurring-decimal/) | Long division + hash for repeating remainder |
| 33 | **Insert Interval** | Merge one new into sorted intervals | [57. Insert Interval](https://leetcode.com/problems/insert-interval/) | Binary search or linear merge |
| 34 | **DP (state machine)** | States for buy/sell/rest | [309. Best Time to Buy and Sell Stock with Cooldown](https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-cooldown/) | Multiple states; transition DP |
| 35 | **DP (0/1 knapsack)** | Subset sum variant | [416. Partition Equal Subset Sum](https://leetcode.com/problems/partition-equal-subset-sum/) | "Can we partition?" = subset sum |
| 36 | **DFS + Memo (matrix)** | Count paths with memo/DP on grid | [576. Out of Boundary Paths](https://leetcode.com/problems/out-of-boundary-paths/) | DFS from cell + memo by (i, j, moves); classic grid memo |
| 37 | **Tree (build)** | Build tree from traversals | [105. Construct Binary Tree from Preorder and Inorder Traversal](https://leetcode.com/problems/construct-binary-tree-from-preorder-and-inorder-traversal/) | Root from preorder; split inorder |
| 38 | **Two Pointers (converge)** | Move left/right by condition | [11. Container With Most Water](https://leetcode.com/problems/container-with-most-water/) | Maximize area; shrink the shorter side |
| 39 | **Design (O(1) random)** | Array + hash for index | [380. Insert Delete GetRandom O(1)](https://leetcode.com/problems/insert-delete-getrandom-o1/) | unordered_map + vector; swap-on-remove |
| 40 | **Graph (cycle / UF)** | Union Find for cycle in edges | [684. Redundant Connection](https://leetcode.com/problems/redundant-connection/) | First edge that forms cycle (UF) |

---

## Quick Reference: Pattern → Question

| Pattern | LeetCode # | Title |
|---------|------------|--------|
| Merge intervals | 56 | Merge Intervals |
| Greedy reconstruct | 406 | Queue Reconstruction by Height |
| Trie + wildcard | 211 | Design Add and Search Words Data Structure |
| Union Find | 547 | Number of Provinces |
| Bit manipulation | 137 | Single Number II |
| Stack (decode) | 394 | Decode String |
| Monotonic deque | 1438 | Longest Continuous Subarray With Absolute Diff ≤ Limit |
| Matrix spiral | 54 | Spiral Matrix |
| String palindrome | 647 | Palindromic Substrings |
| DP word break | 139 | Word Break |
| Design LRU | 146 | LRU Cache |
| Math fraction | 166 | Fraction to Recurring Decimal |
| Insert interval | 57 | Insert Interval |
| DP state machine | 309 | Best Time to Buy and Sell Stock with Cooldown |
| DP knapsack | 416 | Partition Equal Subset Sum |
| DFS + memo matrix | 576 | Out of Boundary Paths |
| Tree build | 105 | Construct Binary Tree from Preorder and Inorder |
| Two pointers (water) | 11 | Container With Most Water |
| Design random O(1) | 380 | Insert Delete GetRandom O(1) |
| Graph redundant edge | 684 | Redundant Connection |

---

## By Difficulty (within Medium)

**Easier Medium:** 56, 54, 11, 57, 547, 406, 139, 380  
**Core Medium:** 211, 137, 394, 1438, 647, 146, 166, 309, 416, 105, 684  
**Trickier Medium:** 576  

---

## Checklist

- [ ] 21. Merge Intervals — 56. Merge Intervals  
- [ ] 22. Greedy — 406. Queue Reconstruction by Height  
- [ ] 23. Trie — 211. Design Add and Search Words Data Structure  
- [ ] 24. Union Find — 547. Number of Provinces  
- [ ] 25. Bit Manipulation — 137. Single Number II  
- [ ] 26. Stack (nested) — 394. Decode String  
- [ ] 27. Monotonic Deque — 1438. Longest Continuous Subarray With Absolute Diff ≤ Limit  
- [ ] 28. Matrix — 54. Spiral Matrix  
- [ ] 29. String (palindrome) — 647. Palindromic Substrings  
- [ ] 30. DP (string) — 139. Word Break  
- [ ] 31. Design (LRU) — 146. LRU Cache  
- [ ] 32. Math — 166. Fraction to Recurring Decimal  
- [ ] 33. Insert Interval — 57. Insert Interval  
- [ ] 34. DP (state machine) — 309. Best Time to Buy and Sell Stock with Cooldown  
- [ ] 35. DP (knapsack) — 416. Partition Equal Subset Sum  
- [ ] 36. DFS + Memo — 576. Out of Boundary Paths  
- [ ] 37. Tree (build) — 105. Construct Binary Tree from Preorder and Inorder  
- [ ] 38. Two Pointers (water) — 11. Container With Most Water  
- [ ] 39. Design (random) — 380. Insert Delete GetRandom O(1)  
- [ ] 40. Graph (redundant) — 684. Redundant Connection  

---

## Links (copy-paste)

```
https://leetcode.com/problems/merge-intervals/
https://leetcode.com/problems/queue-reconstruction-by-height/
https://leetcode.com/problems/design-add-and-search-words-data-structure/
https://leetcode.com/problems/number-of-provinces/
https://leetcode.com/problems/single-number-ii/
https://leetcode.com/problems/decode-string/
https://leetcode.com/problems/longest-continuous-subarray-with-absolute-diff-less-than-or-equal-to-limit/
https://leetcode.com/problems/spiral-matrix/
https://leetcode.com/problems/palindromic-substrings/
https://leetcode.com/problems/word-break/
https://leetcode.com/problems/lru-cache/
https://leetcode.com/problems/fraction-to-recurring-decimal/
https://leetcode.com/problems/insert-interval/
https://leetcode.com/problems/best-time-to-buy-and-sell-stock-with-cooldown/
https://leetcode.com/problems/partition-equal-subset-sum/
https://leetcode.com/problems/out-of-boundary-paths/
https://leetcode.com/problems/construct-binary-tree-from-preorder-and-inorder-traversal/
https://leetcode.com/problems/container-with-most-water/
https://leetcode.com/problems/insert-delete-getrandom-o1/
https://leetcode.com/problems/redundant-connection/
```
