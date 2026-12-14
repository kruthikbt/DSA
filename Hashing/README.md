
<div align="center">

<img src="assets/banner.svg" alt="Hashing in Java" width="100%">

![Java](https://img.shields.io/badge/Java-17%2B-orange?style=for-the-badge&logo=openjdk&logoColor=white)
![DSA](https://img.shields.io/badge/DSA-Hashing-1f6feb?style=for-the-badge)
![Lookup](https://img.shields.io/badge/Average_Lookup-O(1)-3fb950?style=for-the-badge)

**[Concept](#-what-is-hashing) · [Collisions](#-collisions) · [Collections](#-javas-hashing-toolkit) · [Code](#-build-your-own-hashmap) · [Patterns](#-interview-patterns) · [Practice](#-practice-ladder)**

</div>

---

## 🔍 What is Hashing?

Hashing turns a **key** into an **array index**, so you can jump straight to the data instead of searching for it.

> Think of a library where the book title itself tells you the shelf number.

<img src="assets/hashing-flow.svg" alt="Animation of keys being hashed into buckets" width="100%">

### How `HashMap` picks a bucket

```java
int h     = key.hashCode();
int hash  = h ^ (h >>> 16);        // mix high bits into low bits
int index = hash & (table.length - 1);   // length is always a power of 2
```

A `null` key is allowed and always uses hash `0`.

---

## 💥 Collisions

Two different keys can share a bucket. In Java, `"Aa"` and `"BB"` even have the **same hashCode** (`2112`).

| Strategy | Idea | Trade-off |
|---|---|---|
| **Separate chaining** | Each bucket holds a list or tree | Simple; extra memory per node |
| **Linear probing** | Try the next slot | Cache friendly; forms clusters |
| **Quadratic probing** | Jump 1, 4, 9, … slots | Fewer clusters; may miss free slots |
| **Double hashing** | A second hash sets the step size | Spreads well; costs more to compute |

`HashMap` uses chaining. Since Java 8, a long chain becomes a **red-black tree**:

```mermaid
flowchart LR
    A[Linked list] -->|"chain reaches 8+ and capacity ≥ 64"| B[Red-black tree]
    B -->|"shrinks during resize (≤ 6)"| A
```

If the table has fewer than 64 buckets, it resizes instead of treeifying.

---

## 📈 Load Factor and Resizing

Defaults: capacity **16**, load factor **0.75**, so the first resize happens when the 13th entry is added. The animation uses 8 buckets to keep it readable.

<img src="assets/resize.svg" alt="Animation of a table resizing from 8 to 16" width="100%">

---

## 🧰 Java's Hashing Toolkit

| Class | Order | `null` | Thread-safe | Use it for |
|---|---|---|:---:|---|
| `HashMap` | None | 1 null key, many null values | ❌ | General key → value |
| `LinkedHashMap` | Insertion or access | Same as `HashMap` | ❌ | LRU caches |
| `TreeMap` *(not hashed)* | Sorted | No null keys (natural order) | ❌ | Range queries, O(log n) |
| `HashSet` | None | 1 null | ❌ | Uniqueness checks |
| `LinkedHashSet` | Insertion | 1 null | ❌ | Ordered de-duplication |
| `ConcurrentHashMap` | None | Not allowed | ✅ | Multithreaded code |
| `Hashtable` | None | Not allowed | ✅ | Legacy code only |

### Daily-use methods

```java
map.put(k, v);
map.get(k);                          // null if absent
map.getOrDefault(k, 0);
map.putIfAbsent(k, v);
map.merge(k, 1, Integer::sum);       // frequency counting
map.computeIfAbsent(k, x -> new ArrayList<>()).add(v);   // grouping

for (Map.Entry<String, Integer> e : map.entrySet()) {
    System.out.println(e.getKey() + " = " + e.getValue());
}
```

---

## 🤝 The `equals()` / `hashCode()` Contract

> **Equal objects must have equal hash codes.** The reverse need not be true.

```java
import java.util.Objects;

public final class Student {
    private final int roll;
    private final String name;

    public Student(int roll, String name) {
        this.roll = roll;
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Student s)) return false;
        return roll == s.roll && Objects.equals(name, s.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(roll, name);
    }
}
```

💡 A `record Student(int roll, String name) {}` generates both for you.

⚠️ Never change a field used in `hashCode()` while the object is a key. The map will look in the wrong bucket.

---

## 🛠 Build Your Own HashMap

```java
import java.util.LinkedList;
import java.util.Objects;

public class MyHashMap<K, V> {
    private static class Node<K, V> {
        final K key;
        V value;
        Node(K key, V value) { this.key = key; this.value = value; }
    }

    private LinkedList<Node<K, V>>[] table = newTable(16);
    private int size;

    @SuppressWarnings("unchecked")
    private LinkedList<Node<K, V>>[] newTable(int capacity) {
        LinkedList<Node<K, V>>[] t = new LinkedList[capacity];
        for (int i = 0; i < capacity; i++) t[i] = new LinkedList<>();
        return t;
    }

    private int index(K key, int capacity) {
        int h = Objects.hashCode(key);
        return (h ^ (h >>> 16)) & (capacity - 1);
    }

    private Node<K, V> find(K key) {
        for (Node<K, V> n : table[index(key, table.length)])
            if (Objects.equals(n.key, key)) return n;
        return null;
    }

    public void put(K key, V value) {
        Node<K, V> n = find(key);
        if (n != null) { n.value = value; return; }
        table[index(key, table.length)].add(new Node<>(key, value));
        if (++size > table.length * 0.75) resize();
    }

    public V get(K key) {
        Node<K, V> n = find(key);
        return n == null ? null : n.value;
    }

    public boolean remove(K key) {
        boolean removed = table[index(key, table.length)]
                .removeIf(n -> Objects.equals(n.key, key));
        if (removed) size--;
        return removed;
    }

    public int size() { return size; }

    private void resize() {
        LinkedList<Node<K, V>>[] bigger = newTable(table.length * 2);
        for (LinkedList<Node<K, V>> bucket : table)
            for (Node<K, V> n : bucket)
                bigger[index(n.key, bigger.length)].add(n);
        table = bigger;
    }
}
```

---

## ⏱ Complexity

| Operation | Average | Worst: `HashMap` with `Comparable` keys | Worst: plain chaining |
|---|:---:|:---:|:---:|
| Insert | O(1) | O(log n) | O(n) |
| Search | O(1) | O(log n) | O(n) |
| Delete | O(1) | O(log n) | O(n) |

**Space:** O(n). \*O(1) assumes a good hash function. A single resize costs O(n), but inserts stay amortized O(1).

---

## 🎯 Interview Patterns

<details>
<summary><b>1. Frequency counting</b>: first non-repeating character</summary>

```java
static char firstUnique(String s) {
    Map<Character, Integer> freq = new LinkedHashMap<>();
    for (char c : s.toCharArray()) freq.merge(c, 1, Integer::sum);
    for (var e : freq.entrySet())
        if (e.getValue() == 1) return e.getKey();
    return '_';
}
```
</details>

<details>
<summary><b>2. Complement lookup</b>: Two Sum</summary>

```java
static int[] twoSum(int[] nums, int target) {
    Map<Integer, Integer> seen = new HashMap<>();
    for (int i = 0; i < nums.length; i++) {
        Integer j = seen.get(target - nums[i]);
        if (j != null) return new int[]{j, i};
        seen.put(nums[i], i);
    }
    return new int[0];
}
```
</details>

<details>
<summary><b>3. Prefix sum + map</b>: count subarrays with sum k</summary>

```java
static int subarraySum(int[] nums, int k) {
    Map<Integer, Integer> count = new HashMap<>();
    count.put(0, 1);
    int sum = 0, result = 0;
    for (int x : nums) {
        sum += x;
        result += count.getOrDefault(sum - k, 0);
        count.merge(sum, 1, Integer::sum);
    }
    return result;
}
```
</details>

<details>
<summary><b>4. Canonical key</b>: group anagrams</summary>

```java
static List<List<String>> groupAnagrams(String[] words) {
    Map<String, List<String>> groups = new HashMap<>();
    for (String w : words) {
        char[] c = w.toCharArray();
        Arrays.sort(c);
        groups.computeIfAbsent(new String(c), x -> new ArrayList<>()).add(w);
    }
    return new ArrayList<>(groups.values());
}
```
</details>

<details>
<summary><b>5. Set membership</b>: longest consecutive sequence</summary>

```java
static int longestConsecutive(int[] nums) {
    Set<Integer> set = new HashSet<>();
    for (int x : nums) set.add(x);
    int best = 0;
    for (int x : set) {
        if (set.contains(x - 1)) continue;   // start only at the head
        int len = 1;
        while (set.contains(x + len)) len++;
        best = Math.max(best, len);
    }
    return best;
}
```
</details>

---

## 🪜 Practice Ladder

**🟢 Easy**
- [ ] [Two Sum](https://leetcode.com/problems/two-sum/)
- [ ] [Contains Duplicate](https://leetcode.com/problems/contains-duplicate/)
- [ ] [Valid Anagram](https://leetcode.com/problems/valid-anagram/)

**🟡 Medium**
- [ ] [Group Anagrams](https://leetcode.com/problems/group-anagrams/)
- [ ] [Subarray Sum Equals K](https://leetcode.com/problems/subarray-sum-equals-k/)
- [ ] [Longest Consecutive Sequence](https://leetcode.com/problems/longest-consecutive-sequence/)
- [ ] [LRU Cache](https://leetcode.com/problems/lru-cache/)

**🔴 Hard**
- [ ] [Minimum Window Substring](https://leetcode.com/problems/minimum-window-substring/)
- [ ] [Substring with Concatenation of All Words](https://leetcode.com/problems/substring-with-concatenation-of-all-words/)

---

<div align="center">

### 🧠 Remember
**Need fast lookup, counting or de-duplication? Think hashing.**

⭐ Star this repo if it helped you learn.

</div>
