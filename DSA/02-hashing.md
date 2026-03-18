# Hashing

> O(1) average lookup. Use for frequency, existence checks, grouping.

---

## Key Use Cases

| Use Case | Data Structure | Example |
|----------|----------------|---------|
| **Existence check** | unordered_set | Contains duplicate? |
| **Frequency count** | unordered_map<K, int> | Top K frequent |
| **Index mapping** | unordered_map<K, vector<int>> | Group anagrams |
| **Two Sum / Complement** | unordered_map<value, index> | Pair with sum = target |
| **Caching** | unordered_map | Memoization, LRU |

---

## Common Patterns

### 1. Two Sum (Complement)

```cpp
unordered_map<int, int> map;
for (int i = 0; i < (int)nums.size(); i++) {
    int complement = target - nums[i];
    if (map.count(complement))
        return {map[complement], i};
    map[nums[i]] = i;
}
```

### 2. Group by Key

```cpp
unordered_map<string, vector<string>> groups;
for (const auto& s : strs) {
    string key = s;
    sort(key.begin(), key.end());  // or other grouping logic
    groups[key].push_back(s);
}
```

### 3. Frequency Count

```cpp
unordered_map<int, int> freq;
for (int n : nums) freq[n]++;
```

---

## Common Problems

| Problem | Approach |
|---------|----------|
| Two Sum | Complement in hash |
| Group Anagrams | Key = sorted string or char count |
| Top K Frequent | Freq map + bucket sort or heap |
| Longest Consecutive Sequence | Put in set, expand from starts |
| Subarray Sum Equals K | Prefix sum + hash (prefix[j]-prefix[i]=k) |
| Valid Anagram | Freq count or sort |

---

## Interview Tips

- **Collision:** Hash map handles; discuss load factor
- **Order:** unordered_map unordered; use map for sorted keys, or preserve order with vector of pairs if needed
- **Space:** O(n) for hash; sometimes O(1) with array if key range small (e.g., 26 chars)
