# TOPIC 10: COLLECTIONS FRAMEWORK IN JAVA
(Collection API, List, Set, Map, Iterator, Sorting, Comparable vs Comparator)

---

## ⚠️ CORRECTIONS / CLARIFICATIONS TO MY ORIGINAL NOTES
1. **Collection vs Collections — the confusing pair**: `Collection` (singular) is an INTERFACE, the root of List/Set/Queue. `Collections` (plural) is a UTILITY CLASS full of static helper methods (sort, reverse, max, min, synchronizedList...). They are unrelated in the class hierarchy despite the similar name.
2. **Map is correct as you noted**: Map does NOT extend Collection. It is part of the "Collection Framework/API" as a whole, but sits in its own branch (key-value pairs don't fit the single-element `Collection` interface).
3. **Generics**: correct that using generics moves a type-mismatch problem from RUNTIME (`ClassCastException`) to COMPILE time (a clean compiler error), which is much safer and cheaper to fix.
4. **Queue's implementation**: it's spelled **Deque** (Double-Ended Queue), not "Dequeue" (dequeue is an operation name, removing from a queue). `Deque` is implemented by `ArrayDeque` and `LinkedList`.
5. **HashSet/TreeSet ordering**: HashSet order is not just "undefined" — it is based on the hash value's bucket placement, so it can look consistent for the same data but is NOT guaranteed and should never be relied on. `LinkedHashSet` preserves INSERTION order (a middle ground you listed but didn't cover — added below).
6. **TreeSet uses a Red-Black Tree internally** (a self-balancing BST), not a plain BST. Practically, "BST-based, sorted" is close enough for interviews, but Red-Black Tree is the precise, correct answer.
7. **Hashtable vs HashMap — a few more real differences** added beyond synchronization: Hashtable does NOT allow `null` key or null values; HashMap allows ONE null key and multiple null values. Hashtable is a legacy class (since JDK 1.0); HashMap is part of the modern Collections Framework (JDK 1.2+). For new code needing thread-safety, `ConcurrentHashMap` is preferred over `Hashtable` (better performance).
8. **Comparator code logic bug in your example**: `if (i%10 > j%10) return 1; else return -1;` never returns 0 for equal last digits, which technically violates the Comparator contract (should return 0 when equal). Fixed and explained in section 6.
9. **`compareTo` is a method of `Comparable`**, not something you add separately — I've written the full example you asked for with `this.age > that.age` logic.

---

## 1. WHAT IS THE COLLECTION FRAMEWORK?
- A collection is a group of objects treated as a single unit (compare to an array, but resizable and richer in behaviour).
- The **Collection Framework** is a set of interfaces and classes (in `java.util`) that provide ready-made data structures: lists, sets, queues, maps.

### Interface vs Class — the naming trap
| Name | What it is |
|---|---|
| `Collection` | Interface — root of List, Set, Queue |
| `Collections` | Class — utility class with static helper methods (sort, reverse, max, min, etc.) |

### The hierarchy
```
Iterable (interface, has iterator())
   ↑
Collection (interface)
   ├── List   ── ArrayList, LinkedList, Vector, Stack
   ├── Set    ── HashSet, LinkedHashSet, TreeSet
   └── Queue  ── LinkedList, PriorityQueue, ArrayDeque (Deque extends Queue)

Map (separate interface, NOT part of Collection)
   ├── HashMap
   ├── LinkedHashMap
   ├── TreeMap
   └── Hashtable
```

### Why use generics with Collections?
```java
List list = new ArrayList();          // raw type, no generics — BAD
list.add("hello");
list.add(10);
String s = (String) list.get(1);      // ClassCastException at RUNTIME!

List<String> list2 = new ArrayList<>();   // generic type — GOOD
list2.add("hello");
// list2.add(10);                          // COMPILE-TIME error, caught immediately
```
Without generics, a wrong type only surfaces as a `ClassCastException` at RUNTIME (Topic 7), often far from where the bad data was added. With generics, the mismatch is caught at COMPILE time — cheaper and safer.

### Reference type: Collection/List interface vs ArrayList
```java
Collection<Integer> nums = new ArrayList<>();   // fine if you only add/iterate — no index access
List<Integer> nums2 = new ArrayList<>();        // needed if you want get(index), set(index, val)
```
- Rule of thumb: use the most GENERAL interface type that gives you the methods you need (`Collection` if you just add/loop, `List` if you need index-based access). This is called "coding to an interface" (Topic 5's abstraction principle).

---

## 2. LIST INTERFACE

### What is a List?
- An ORDERED collection (maintains insertion order) that allows DUPLICATE elements, and supports INDEX-based access (like an array, but resizable).

### List implementations
| Class | Internal structure | Best for |
|---|---|---|
| ArrayList | Resizable array | Fast random access (get/set by index), slower insert/delete in the middle |
| LinkedList | Doubly linked list | Fast insert/delete at ends or middle, slower random access |
| Vector | Resizable array (synchronized, legacy) | Thread-safe list, rarely used now |
| Stack | Extends Vector, LIFO | Push/pop operations |

### ALL COMMON List INTERFACE METHODS
| Method | Purpose |
|---|---|
| `add(E e)` | Adds element at the end |
| `add(int index, E e)` | Inserts element at a specific index |
| `get(int index)` | Returns the element at that index |
| `set(int index, E e)` | Replaces the element at that index, returns the old value |
| `remove(int index)` | Removes element BY INDEX, returns it |
| `remove(Object o)` | Removes the FIRST occurrence of that value |
| `size()` | Number of elements |
| `isEmpty()` | true if size is 0 |
| `contains(Object o)` | true if the element exists |
| `indexOf(Object o)` | First index of the element, -1 if not found |
| `lastIndexOf(Object o)` | Last index of the element |
| `clear()` | Removes all elements |
| `addAll(Collection c)` | Adds all elements from another collection |
| `removeAll(Collection c)` | Removes all elements that also exist in another collection |
| `retainAll(Collection c)` | Keeps only elements that ALSO exist in another collection |
| `subList(int from, int to)` | Returns a portion of the list (view, from inclusive, to exclusive) |
| `toArray()` | Converts the list to an array |
| `iterator()` | Returns an Iterator to loop manually |
| `sort(Comparator c)` | Sorts the list in place (default method since Java 8) |
| `forEach(Consumer c)` | Runs an action on each element (Java 8+) |
| `replaceAll(UnaryOperator)` | Transforms every element in place (Java 8+) |

### ArrayList-SPECIFIC behaviour (ArrayList implements all the above, plus)
- Default initial capacity: 10. Grows automatically (usually by 1.5x) when full — this resizing has a small performance cost.
- `ArrayList` is NOT synchronized (not thread-safe by default).
- Allows `null` elements and duplicates.

### Program
```java
package collectiontopic;

import java.util.ArrayList;
import java.util.List;

public class ListDemo {
    public static void main(String[] args) {
        List<Integer> nums = new ArrayList<>();
        nums.add(10);
        nums.add(20);
        nums.add(30);
        nums.add(1, 15);            // insert 15 at index 1

        System.out.println(nums);          // [10, 15, 20, 30]
        System.out.println(nums.get(2));   // 20
        nums.set(0, 99);
        System.out.println(nums);          // [99, 15, 20, 30]

        nums.remove(Integer.valueOf(15));  // remove BY VALUE (must wrap int to avoid removing by index)
        System.out.println(nums);          // [99, 20, 30]

        System.out.println(nums.contains(30));    // true
        System.out.println(nums.indexOf(30));      // 1
        System.out.println(nums.size());            // 3

        List<Integer> sub = nums.subList(0, 2);
        System.out.println(sub);           // [99, 20]

        nums.forEach(n -> System.out.println("Value: " + n));
    }
}
```
**Important gotcha**: `list.remove(1)` removes BY INDEX (removes the element at position 1). `list.remove(Integer.valueOf(1))` removes BY VALUE (removes the element equal to 1). This is a very common interview trap.

---

## 3. SET INTERFACE

### What is a Set?
- A collection that stores ONLY UNIQUE elements (no duplicates allowed — adding a duplicate silently does nothing and `add()` returns `false`).
- Does NOT support index-based access (no `get(index)`).

### Set implementations
| Class | Order | Internal structure | Allows null |
|---|---|---|---|
| HashSet | No guaranteed order (based on hash buckets) | Hash table | One null |
| LinkedHashSet | Insertion order preserved | Hash table + linked list | One null |
| TreeSet | Sorted order (ascending by default) | Red-Black Tree (self-balancing BST) | No null (throws NPE) |

### ALL COMMON Set INTERFACE METHODS
| Method | Purpose |
|---|---|
| `add(E e)` | Adds element if not already present; returns false if it's a duplicate |
| `remove(Object o)` | Removes the element if present |
| `contains(Object o)` | true if the element exists |
| `size()` | Number of elements |
| `isEmpty()` | true if empty |
| `clear()` | Removes all elements |
| `addAll(Collection c)` | Union — adds all elements from another collection |
| `retainAll(Collection c)` | Intersection — keeps only common elements |
| `removeAll(Collection c)` | Difference — removes elements also present in another collection |
| `iterator()` | Returns an Iterator |
| `toArray()` | Converts to an array |

### TreeSet-SPECIFIC extra methods (because it's sorted)
| Method | Purpose |
|---|---|
| `first()` | Smallest element |
| `last()` | Largest element |
| `higher(e)` | Smallest element STRICTLY greater than e |
| `lower(e)` | Largest element STRICTLY less than e |
| `ceiling(e)` | Smallest element >= e |
| `floor(e)` | Largest element <= e |
| `pollFirst()` | Removes and returns the smallest element |
| `pollLast()` | Removes and returns the largest element |

### Program
```java
package collectiontopic;

import java.util.*;

public class Demo {
    public static void main(String[] args) {
        Collection<Integer> nums = new ArrayList<>();
        nums.add(10); nums.add(20); nums.add(30); nums.add(40); nums.add(50);
        for (int n : nums) System.out.println(n);
        System.out.println(nums);           // [10, 20, 30, 40, 50]

        Set<Integer> set = new HashSet<>();
        set.add(10); set.add(20); set.add(30); set.add(40); set.add(50);
        for (int n : set) System.out.println(n);
        System.out.println(set);            // order NOT guaranteed (e.g. [50, 20, 40, 10, 30])

        Set<Integer> lSet = new LinkedHashSet<>();
        lSet.add(50); lSet.add(10); lSet.add(30);
        System.out.println(lSet);           // [50, 10, 30] — INSERTION order preserved

        Set<Integer> tSet = new TreeSet<>();
        tSet.add(10); tSet.add(20); tSet.add(30); tSet.add(40); tSet.add(50);
        for (int n : tSet) System.out.println(n);
        System.out.println(tSet);           // [10, 20, 30, 40, 50] — always SORTED

        System.out.println(((TreeSet<Integer>) tSet).first());   // 10
        System.out.println(((TreeSet<Integer>) tSet).last());    // 50

        Iterator<Integer> values = nums.iterator();
        while (values.hasNext()) {
            System.out.println(values.next());
        }
    }
}
```

### List vs Set
| | List | Set |
|---|---|---|
| Duplicates | Allowed | NOT allowed |
| Order | Insertion order (index-based) | Depends on implementation (Hash: none, LinkedHash: insertion, Tree: sorted) |
| Index access | Yes (get/set by index) | No |
| Null elements | Multiple allowed | Depends (HashSet: 1, TreeSet: none) |

---

## 4. ITERABLE AND ITERATOR

- `Iterable` is the interface ABOVE `Collection` — it just declares `iterator()`. Anything Iterable can be used in a for-each loop.
- `Iterator` is the object returned by `iterator()`, used to loop through a collection MANUALLY, and safely REMOVE elements while iterating.

| Method | Purpose |
|---|---|
| `hasNext()` | true if there are more elements |
| `next()` | Returns the next element and moves forward |
| `remove()` | Removes the LAST element returned by next() (safe way to remove during iteration) |

```java
Iterator<Integer> it = nums.iterator();
while (it.hasNext()) {
    int val = it.next();
    if (val == 30) it.remove();   // SAFE removal during iteration
}
```
**Why not use a normal for-each loop to remove?** Modifying a collection directly while iterating it with for-each throws `ConcurrentModificationException`. `Iterator.remove()` is the safe way.

---

## 5. MAP INTERFACE

### What is a Map?
- Stores data as KEY-VALUE pairs (e.g. student name -> marks).
- KEYS must be UNIQUE. VALUES can repeat.
- Map is NOT part of the `Collection` interface hierarchy — it's a separate branch of the Collection Framework/API.

### Map implementations
| Class | Order | Synchronized (thread-safe) | Allows null key/values |
|---|---|---|---|
| HashMap | No guaranteed order | No | One null key, multiple null values |
| LinkedHashMap | Insertion order | No | Same as HashMap |
| TreeMap | Sorted by key | No | No null key |
| Hashtable | No guaranteed order | Yes (legacy, JDK 1.0) | No null key or values |

### Common Map methods
| Method | Purpose |
|---|---|
| `put(K key, V value)` | Adds/updates a key-value pair. If the key exists, the VALUE is overwritten (returns the old value) |
| `get(K key)` | Returns the value for that key, or null if not found |
| `getOrDefault(K key, V default)` | Returns the value, or a default if the key is absent |
| `remove(K key)` | Removes the entry for that key |
| `containsKey(K key)` | true if the key exists |
| `containsValue(V value)` | true if the value exists |
| `keySet()` | Returns a Set of all keys |
| `values()` | Returns a Collection of all values |
| `entrySet()` | Returns a Set of key-value pairs (Map.Entry), useful for looping with both key AND value together |
| `size()` | Number of entries |
| `isEmpty()` | true if empty |
| `clear()` | Removes all entries |
| `putIfAbsent(K, V)` | Adds only if the key doesn't already exist |
| `forEach((k, v) -> ...)` | Loops over all entries (Java 8+) |

### Program
```java
package collectiontopic;

import java.util.HashMap;
import java.util.Hashtable;
import java.util.Map;

public class MapDemo {
    public static void main(String[] args) {
        Map<String, Integer> stud = new HashMap<>();
        stud.put("Sushil", 56);
        stud.put("Navin", 23);
        stud.put("Harsh", 67);
        stud.put("Kiran", 92);

        stud.put("Harsh", 45);           // key exists — VALUE is overwritten (67 -> 45)
        System.out.println(stud);        // {Kiran=92, Navin=23, Harsh=45, Sushil=56} (order not guaranteed)

        System.out.println(stud.keySet());   // [Kiran, Navin, Harsh, Sushil]

        for (String key : stud.keySet()) {
            System.out.println(key + ":" + stud.get(key));
        }

        // Better way to loop: entrySet() avoids calling get() again for each key
        for (Map.Entry<String, Integer> entry : stud.entrySet()) {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }

        Map<String, Integer> stud2 = new Hashtable<>();
        stud2.put("Sushil", 56);
        stud2.put("Navin", 23);
        stud2.put("Harsh", 67);
        stud2.put("Kiran", 92);
        stud2.put("Harsh", 45);
        System.out.println(stud2);
    }
}
```

### HashMap vs Hashtable
| | HashMap | Hashtable |
|---|---|---|
| Synchronization | NOT synchronized | Synchronized (thread-safe) |
| Performance | Faster (no lock overhead) | Slower |
| Null key | One allowed | NOT allowed (NullPointerException) |
| Null values | Multiple allowed | NOT allowed |
| Introduced | Java 1.2 (Collections Framework) | Java 1.0 (legacy class) |
| Preferred modern thread-safe alternative | — | `ConcurrentHashMap` (better performance than Hashtable) |

Use HashMap by default. Use Hashtable only for legacy code. For real multi-threaded needs today, prefer `ConcurrentHashMap`.

### keySet() vs entrySet() vs values()
| Method | Returns | Best when |
|---|---|---|
| `keySet()` | Set of keys | You only need the keys, or need to call get() separately |
| `values()` | Collection of values | You only need the values |
| `entrySet()` | Set of key-value pairs | You need BOTH key and value — more efficient (one lookup instead of get() each time) |

---

## 6. SORTING: Collections.sort(), Comparable, Comparator

### Collections.sort() with natural ordering
```java
package collectiontopic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Sorting {
    public static void main(String[] args) {
        List<Integer> num = new ArrayList<>();
        num.add(100); num.add(23); num.add(123); num.add(88);

        Collections.sort(num);              // uses NATURAL ordering (ascending, built into Integer)
        System.out.println(num);            // [23, 88, 100, 123]
    }
}
```
- `Collections.sort()` works only if the elements' class implements `Comparable` (Integer, String, and most built-in wrapper classes already do this).
- "By default it sorts by in-built logic" — that logic IS the class's `compareTo()` method (from Comparable).

### Sorting by CUSTOM logic — Comparator
When you want a DIFFERENT order than natural ordering (or you're sorting a class with no natural order defined), pass a `Comparator`.

```java
package collectiontopic;

import java.util.*;

public class Sorting {
    public static void main(String[] args) {
        List<Integer> num = new ArrayList<>();
        num.add(100); num.add(23); num.add(123); num.add(88);

        Collections.sort(num);
        System.out.println(num);            // [23, 88, 100, 123]

        // Sort by LAST DIGIT instead of full value (anonymous class)
        Comparator<Integer> comSort = new Comparator<Integer>() {
            @Override
            public int compare(Integer i, Integer j) {
                int lastI = i % 10, lastJ = j % 10;
                if (lastI > lastJ) return 1;
                else if (lastI < lastJ) return -1;
                else return 0;                       // FIXED: must return 0 when equal (contract)
            }
        };
        Collections.sort(num, comSort);
        System.out.println(num);   // sorted by last digit: 100(0), 123(3), 23(3)... etc, tie order stable
    }
}
```
**Fix explained**: a Comparator's `compare()` MUST return 0 for equal elements. My original version returned -1 even when the last digits were EQUAL, which technically violates the Comparator contract (can cause subtle bugs in some sort algorithms, though Java's stable sort is usually forgiving in simple cases). Always write all three branches: `> 0`, `< 0`, `== 0`.

### The compare() return value rule
| Result | Meaning |
|---|---|
| Negative (e.g. -1) | First argument comes BEFORE the second |
| Zero | They are considered EQUAL for sorting |
| Positive (e.g. 1) | First argument comes AFTER the second |

## 7. COMPARABLE vs COMPARATOR (with the Student example you asked for)

### Comparable — "natural ordering", defined INSIDE the class
```java
package collectiontopic;

import java.util.*;

class Student implements Comparable<Student> {
    String name;
    int age;

    Student(String name, int age) {
        this.name = name;
        this.age = age;
    }

    @Override
    public int compareTo(Student that) {
        // sort ascending by age
        if (this.age > that.age) return 1;
        else if (this.age < that.age) return -1;
        else return 0;
    }

    @Override
    public String toString() {
        return name + "(" + age + ")";
    }
}

public class ComparableDemo {
    public static void main(String[] args) {
        List<Student> students = new ArrayList<>();
        students.add(new Student("Sushil", 25));
        students.add(new Student("Navin", 21));
        students.add(new Student("Harsh", 30));

        Collections.sort(students);              // uses compareTo() automatically — natural ordering
        System.out.println(students);             // [Navin(21), Sushil(25), Harsh(30)]
    }
}
```

### compareTo() using TERNARY OPERATOR (as you asked)
```java
@Override
public int compareTo(Student that) {
    return this.age > that.age ? 1 : (this.age < that.age ? -1 : 0);
}
```
Or even simpler, using subtraction (common shortcut for ints, safe here since ages are small positive numbers):
```java
@Override
public int compareTo(Student that) {
    return this.age - that.age;
}
```

### Comparator — "custom ordering", defined OUTSIDE the class
Used when: (1) the class doesn't implement Comparable, (2) you want a DIFFERENT sort order without changing the class, or (3) you need MULTIPLE different sort orders for the same class.

```java
package collectiontopic;

import java.util.*;

public class ComparatorDemo {
    public static void main(String[] args) {
        List<Student> students = new ArrayList<>();
        students.add(new Student("Sushil", 25));
        students.add(new Student("Navin", 21));
        students.add(new Student("Harsh", 30));

        // Anonymous class version
        Comparator<Student> byAge = new Comparator<Student>() {
            @Override
            public int compare(Student s1, Student s2) {
                return s1.age > s2.age ? 1 : (s1.age < s2.age ? -1 : 0);
            }
        };
        Collections.sort(students, byAge);
        System.out.println(students);              // [Navin(21), Sushil(25), Harsh(30)]

        // Sort by NAME instead — a totally different order, same Student class, no edits needed
        Comparator<Student> byName = new Comparator<Student>() {
            @Override
            public int compare(Student s1, Student s2) {
                return s1.name.compareTo(s2.name);   // String already implements Comparable
            }
        };
        Collections.sort(students, byName);
        System.out.println(students);              // [Harsh(30), Navin(21), Sushil(25)]
    }
}
```

### Comparator with LAMBDA EXPRESSION (as you asked)
`Comparator` has exactly one abstract method — `compare()` — so it's a functional interface (Topic 6), usable with a lambda.

```java
package collectiontopic;

import java.util.*;

public class ComparatorLambdaDemo {
    public static void main(String[] args) {
        List<Student> students = new ArrayList<>();
        students.add(new Student("Sushil", 25));
        students.add(new Student("Navin", 21));
        students.add(new Student("Harsh", 30));

        // Lambda + ternary, in one line
        Comparator<Student> byAge = (s1, s2) -> s1.age > s2.age ? 1 : (s1.age < s2.age ? -1 : 0);
        Collections.sort(students, byAge);
        System.out.println(students);              // [Navin(21), Sushil(25), Harsh(30)]

        // Even shorter — inline, no separate variable
        Collections.sort(students, (a, b) -> a.age - b.age);
        System.out.println(students);

        // Modern built-in helper (Java 8+): no manual compare logic needed at all
        students.sort(Comparator.comparingInt(s -> s.age));
        System.out.println(students);

        // Sort by age DESCENDING using the same helper
        students.sort(Comparator.comparingInt((Student s) -> s.age).reversed());
        System.out.println(students);              // [Harsh(30), Sushil(25), Navin(21)]
    }
}
```

### Comparable vs Comparator — full comparison
| | Comparable | Comparator |
|---|---|---|
| Package | java.lang | java.util |
| Method | `compareTo(T o)` | `compare(T o1, T o2)` |
| Where defined | INSIDE the class itself | OUTSIDE, in a separate class/lambda |
| Number of sort orders | Only ONE (the "natural" order) | Many (write as many Comparators as needed) |
| Changes the original class? | Yes, class must implement it | No, class stays untouched |
| Used by | `Collections.sort(list)` | `Collections.sort(list, comparator)` |
| Use when | There's one obvious, natural order (e.g. numbers, alphabetical names) | You need flexible/multiple/situational orders, or can't modify the class |

**One-line memory trick**: Comparable = "I know how to compare MYSELF to another" (compareTo — one argument, called on an object). Comparator = "I am an outside judge comparing TWO OTHER objects" (compare — two arguments, called on neither object).

---

## 8. INTERVIEW Q&A

### Basic
**Q1. Difference between Collection and Collections?**
`Collection` is an interface (root of List, Set, Queue). `Collections` is a utility class with static helper methods like sort(), reverse(), max(), min().

**Q2. Is Map part of the Collection interface?**
No. Map is a separate interface in the Collection Framework, not a child of Collection, because it stores key-value pairs rather than single elements.

**Q3. Why use generics with collections?**
To catch type mismatches at COMPILE time instead of getting a ClassCastException at RUNTIME.

**Q4. Difference between List and Set?**
List allows duplicates and maintains insertion order with index access. Set does not allow duplicates and has no index access.

**Q5. Difference between ArrayList and LinkedList?**
ArrayList uses a resizable array — fast random access (get/set), slower insertion/deletion in the middle. LinkedList uses a doubly linked list — fast insertion/deletion, slower random access.

**Q6. Difference between HashSet, LinkedHashSet, and TreeSet?**
HashSet has no guaranteed order. LinkedHashSet preserves insertion order. TreeSet keeps elements sorted (using a Red-Black Tree internally).

**Q7. Can a Set have duplicate elements?**
No. Adding a duplicate returns false and the set stays unchanged.

**Q8. What is a Map? Give an example.**
A key-value store where keys are unique and values can repeat. Example: a student-name-to-marks mapping.

**Q9. Difference between HashMap and Hashtable?**
HashMap is not synchronized, allows one null key and multiple null values, and is faster. Hashtable is synchronized (thread-safe), allows no nulls at all, and is a legacy class.

**Q10. What is Iterable? What is Iterator?**
Iterable is the interface that declares iterator() and enables for-each loops. Iterator is the object used to manually loop through a collection with hasNext()/next(), and safely remove elements with remove().

### Intermediate
**Q11. Difference between remove(int index) and remove(Object o) in ArrayList?**
remove(int) removes by INDEX. remove(Object) removes the first occurrence of that VALUE. For an `ArrayList<Integer>`, `list.remove(1)` removes the element at index 1, while `list.remove(Integer.valueOf(1))` removes the value 1.

**Q12. Why does modifying a list during a for-each loop throw an exception?**
It throws `ConcurrentModificationException` because for-each uses an internal Iterator that detects the list was structurally changed outside its own remove() method. Use `Iterator.remove()` instead.

**Q13. What is the difference between keySet(), values() and entrySet()?**
keySet() returns just the keys, values() just the values, entrySet() returns key-value pairs together — most efficient when you need both, since it avoids a separate get() call per key.

**Q14. Can a HashMap have a null key? Multiple null values?**
Yes to both — HashMap allows exactly ONE null key and multiple null values. Hashtable allows neither.

**Q15. What does Collections.sort() rely on for a custom class like Student?**
The class must implement `Comparable` and override `compareTo()`, OR you must pass a separate `Comparator` to `Collections.sort(list, comparator)`.

**Q16. Explain the contract of compare()/compareTo() return values.**
Negative = first comes before second, zero = equal, positive = first comes after second.

**Q17. What is the internal structure of TreeSet/TreeMap?**
A Red-Black Tree, a self-balancing binary search tree, which keeps operations at O(log n) and elements always sorted.

**Q18. Is HashMap thread-safe? What should you use instead for multithreading?**
No. Use `ConcurrentHashMap` for a modern, better-performing thread-safe map (preferred over the legacy Hashtable).

### Comparable vs Comparator (frequently asked)
**Q19. What is the key difference between Comparable and Comparator?**
Comparable defines a SINGLE natural ordering INSIDE the class via compareTo(). Comparator defines ordering OUTSIDE the class via compare(), and you can create as many different Comparators as you need without touching the class.

**Q20. Which package do Comparable and Comparator belong to?**
Comparable: java.lang. Comparator: java.util.

**Q21. How many arguments does compareTo() take? How many does compare() take?**
compareTo(T o) takes ONE argument (compares itself to o). compare(T o1, T o2) takes TWO arguments (compares o1 to o2 from outside).

**Q22. If a class already implements Comparable, can you still use a Comparator to sort it differently?**
Yes. `Collections.sort(list)` uses the class's natural order (Comparable). `Collections.sort(list, comparator)` overrides it with the Comparator's order — Comparator always takes priority when explicitly passed.

**Q23. Is Comparator a functional interface? What does that enable?**
Yes, it has one abstract method, compare(). This lets you write it as a lambda instead of an anonymous class, and use built-in helpers like `Comparator.comparingInt()` and `.reversed()`.

**Q24. When would you prefer Comparator over Comparable?**
When you can't or shouldn't modify the class, or you need MULTIPLE sort orders for the same class (e.g., sort Students by age in one place and by name in another).

### Tricky
**Q25. What happens if you call `Collections.sort(list)` on a class that does NOT implement Comparable?**
Compile-time error (or `ClassCastException` at runtime, depending on how it's used) — the compiler requires a `Comparable` type parameter for the no-Comparator `sort()` overload.

**Q26. Will this print duplicates?**
```java
Set<Integer> set = new HashSet<>();
set.add(5); set.add(5); set.add(10);
System.out.println(set.size());
```
2. The second `add(5)` is ignored since 5 already exists.

**Q27. What is the output order guarantee for HashMap vs LinkedHashMap vs TreeMap?**
HashMap: no guarantee. LinkedHashMap: insertion order. TreeMap: sorted by key, ascending by default.

**Q28. Why must compare()/compareTo() return exactly 0 for equal elements, not just any negative/positive value?**
Sorting algorithms (and structures like TreeSet/TreeMap that use compareTo for uniqueness) rely on 0 meaning "equal" — returning a nonzero value for equal elements can cause incorrect sorting or, in a TreeSet, can silently treat two logically equal objects as different (or vice versa) since TreeSet uses compareTo, not equals(), to check duplicates.

**Q29. In a TreeSet, if two objects have compareTo() returning 0, are they treated as duplicates?**
Yes! TreeSet uses `compareTo() == 0` (not `equals()`) to decide uniqueness. So if two different Student objects have the same age and your compareTo only checks age, TreeSet will treat them as "equal" and keep only one.

**Q30. What's the output?**
```java
List<Integer> list = new ArrayList<>(List.of(1, 2, 3));
list.remove(1);
System.out.println(list);
```
`[1, 3]`. `remove(1)` on a `List<Integer>` with an `int` literal argument resolves to remove-BY-INDEX (removes index 1, the value 2), not remove-by-value.

---
## QUICK REVISION
- Collection = interface | Collections = utility class (sort, reverse, max, min)
- Map is separate from Collection, stores key-value pairs, unique keys
- Generics catch type errors at compile time instead of ClassCastException at runtime
- List: ordered, duplicates allowed, index access (ArrayList = array-based, LinkedList = node-based)
- Set: unique only (HashSet = no order, LinkedHashSet = insertion order, TreeSet = sorted, Red-Black Tree)
- Iterable → iterator() → Iterator (hasNext, next, remove — safe removal during loop)
- Map: put/get/keySet/values/entrySet | HashMap not synchronized, allows null | Hashtable synchronized, no nulls, legacy
- Collections.sort(list) needs Comparable (compareTo) | Collections.sort(list, c) uses Comparator (compare)
- Comparable = inside the class, one natural order, java.lang | Comparator = outside, many orders, java.util
- compare()/compareTo(): negative = before, 0 = equal, positive = after — always cover all three cases
- Comparator is a functional interface → lambda usable, plus Comparator.comparingInt().reversed() helpers
- TreeSet/TreeMap use compareTo() == 0 for uniqueness, NOT equals()