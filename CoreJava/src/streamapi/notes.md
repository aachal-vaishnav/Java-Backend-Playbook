# TOPIC 11: STREAM API IN JAVA
(java.util.stream — filter, map, reduce, distinct, sorted, collect, and more)

---

## ⚠️ CORRECTIONS / CLARIFICATIONS TO MY ORIGINAL NOTES
1. **"Stream value will not affect nums" — correct, and important**: a Stream does NOT modify the original source collection. It reads from `nums`, produces new/transformed values, and the original `List<Integer> nums` stays exactly as it was created. This is why streams are safe with immutable data and in multi-threaded contexts — no shared mutable state gets changed.
2. **"Once used, a stream cannot be reused" — correct.** After a TERMINAL operation runs (like `forEach`, `reduce`, `collect`), the stream is considered CONSUMED. Calling any method on it again throws `IllegalStateException: stream has already been operated upon or closed`.
3. **Your `filter` + `map` + `reduce` line is correct and well written** — I kept its logic exactly, just separated into its own class.
4. **`Arrays.asList()` gotcha**: it returns a FIXED-SIZE list backed by the array. You can `set()` elements, but `add()`/`remove()` throw `UnsupportedOperationException`. Fine for streams (which don't modify the source anyway), but worth knowing.
5. **`.sorted()` without a `Comparator`** uses NATURAL ordering (needs the elements to implement `Comparable`, e.g. Integer does). A custom order needs `.sorted(comparator)` (Topic 10).
6. **`System.out.println(sorted)`** on a Stream prints something like `java.util.stream.ReferencePipeline$3@1b6d3586` — the object's default `toString()` (Topic 5, Object class), NOT the elements. You correctly avoided this and used `forEach` instead.
7. **Predicate and Function are from `java.util.function`** (Topic 6's functional interfaces) — `filter()` needs a `Predicate<T>`, `map()` needs a `Function<T, R>`. Both can be written as anonymous classes or lambdas, exactly as you showed.

---

## 1. WHAT IS THE STREAM API?
- Introduced in **Java 8**, in the package **`java.util.stream`**.
- A **Stream** is a sequence of elements from a source (a List, Set, array...) that supports a PIPELINE of operations (filter, transform, sort, aggregate) written in a compact, functional style — replacing manual loops.
- **A stream is NOT a data structure.** It doesn't store elements; it just describes a computation over the source. The source data is untouched.

### Key properties
| Property | Meaning |
|---|---|
| Does not modify source | `nums.stream()...` never changes `nums` itself |
| Single-use | Once a terminal operation runs, the stream is consumed — reusing it throws `IllegalStateException` |
| Lazy evaluation | Intermediate operations (filter, map, sorted) don't run until a terminal operation is called |
| Can be chained | Methods return a Stream, so calls can be linked in a pipeline: `.filter().map().sorted()` |
| Functional style | Uses lambda expressions and functional interfaces (Predicate, Function, Consumer — Topic 6) instead of writing loops |

### Two types of stream operations
| Type | What it does | Returns | Examples |
|---|---|---|---|
| **Intermediate** | Transforms/filters the stream, produces ANOTHER stream | A Stream (lazy, not executed yet) | filter, map, sorted, distinct, limit, skip, peek |
| **Terminal** | Actually triggers execution and produces a final result | A value, collection, or nothing (void) | forEach, reduce, collect, count, min, max, anyMatch, findFirst |

A pipeline only runs when a TERMINAL operation is called — everything before it is just a "plan" that gets executed in one pass, element by element, at that point.

---

## 2. CLASS 1: Creating and consuming a stream (`stream()`, `forEach()`)

```java
package streamapi;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class StreamBasics {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6);

        // Old ways to loop (still valid, just not stream style)
        for (int i = 0; i < nums.size(); i++) {
            System.out.println(nums.get(i));
        }
        for (int n : nums) {
            System.out.println(n);
        }

        // forEach() is a method of the List/Collection interface itself (Java 8+), no stream needed
        nums.forEach(n -> System.out.println(n));

        // Creating a stream FROM the list
        Stream<Integer> s1 = nums.stream();

        // filter() is an INTERMEDIATE operation — returns a NEW stream, does not touch s1 or nums
        Stream<Integer> s2 = s1.filter(n -> n % 2 == 0);

        // s1.forEach(n -> System.out.println(n));
        // ERROR if uncommented: IllegalStateException: stream has already been operated upon or closed
        // WHY: calling .filter() on s1 already "used up" s1 internally to build s2's pipeline

        s2.forEach(n -> System.out.println(n));   // 4, 2, 6 — this is fine, s2 has NOT been used yet

        System.out.println(nums);                  // [4, 5, 7, 3, 2, 6] — ORIGINAL LIST UNCHANGED
    }
}
```
**Key takeaway**: `s1.filter(...)` doesn't create an independent branch — it consumes `s1` to build `s2`. Once any stream (or the one it was derived from) is linked into a pipeline that runs, you cannot go back and reuse the earlier reference.

---

## 3. CLASS 2: `filter()` — keeping elements that match a condition

### What it needs: `Predicate<T>`
`Predicate<T>` is a functional interface (Topic 6) with one abstract method: `boolean test(T t)`. It answers a yes/no question about each element.

```java
package streamapi;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

public class FilterDemo {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6);

        // Way 1: Predicate as a full anonymous class
        Predicate<Integer> p1 = new Predicate<Integer>() {
            @Override
            public boolean test(Integer n) {
                if (n % 2 == 0) return true;
                return false;
            }
        };

        // Way 2: Predicate as a lambda (same logic, much shorter)
        Predicate<Integer> p2 = n -> n % 2 == 0;

        // Using the Predicate object directly
        nums.stream()
            .filter(p1)
            .forEach(n -> System.out.println("Even (via object): " + n));

        // Passing the lambda straight into filter() — most common real-world style
        nums.stream()
            .filter(n -> n % 2 == 0)
            .forEach(n -> System.out.println("Even (inline): " + n));

        // filter() with a different condition
        nums.stream()
            .filter(n -> n > 4)
            .forEach(n -> System.out.println("Greater than 4: " + n));

        System.out.println(nums);   // [4, 5, 7, 3, 2, 6] — original untouched
    }
}
```
| What | Explanation |
|---|---|
| `filter(Predicate<T> p)` | Keeps only elements for which `p.test(element)` returns `true` |
| Return type | A new `Stream<T>` (intermediate operation) |
| Multiple filters | Can be chained: `.filter(a).filter(b)` — acts like a logical AND |

---

## 4. CLASS 3: `map()` — transforming each element

### What it needs: `Function<T, R>`
`Function<T, R>` is a functional interface with one abstract method: `R apply(T t)`. It takes an input of type T and returns an output of type R (can be the same type or different).

```java
package streamapi;

import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

public class MapDemo {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6);

        // Way 1: Function as a full anonymous class
        Function<Integer, Integer> fun1 = new Function<Integer, Integer>() {
            @Override
            public Integer apply(Integer n) {
                return n * 2;
            }
        };

        // Way 2: Function as a lambda
        Function<Integer, Integer> fun2 = n -> n * 2;

        nums.stream()
            .map(fun1)
            .forEach(n -> System.out.println("Doubled (via object): " + n));

        nums.stream()
            .map(n -> n * 2)
            .forEach(n -> System.out.println("Doubled (inline): " + n));

        // map() can change the TYPE too — Integer -> String
        nums.stream()
            .map(n -> "Number-" + n)
            .forEach(s -> System.out.println(s));   // Number-4, Number-5, ...

        System.out.println(nums);   // [4, 5, 7, 3, 2, 6] — original untouched
    }
}
```
| What | Explanation |
|---|---|
| `map(Function<T, R> f)` | Transforms EVERY element using `f.apply(element)`, producing a new stream |
| Return type | A new `Stream<R>` — R can be a DIFFERENT type than T |
| Common uses | Doubling numbers, converting objects to a specific field (e.g. `students.stream().map(s -> s.name)`), type conversion |

---

## 5. CLASS 4: `reduce()` — combining all elements into ONE result

```java
package streamapi;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class ReduceDemo {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6);

        // reduce(identity, accumulator): identity = starting value, accumulator = combining logic
        int sum = nums.stream()
                      .reduce(0, (c, e) -> c + e);
        //             identity=0  c=carry (running result), e=current element
        System.out.println("Sum: " + sum);              // 27

        int product = nums.stream()
                           .reduce(1, (c, e) -> c * e);   // identity 1 for multiplication
        System.out.println("Product: " + product);       // 5040

        int max = nums.stream()
                      .reduce(Integer.MIN_VALUE, (c, e) -> c > e ? c : e);
        System.out.println("Max via reduce: " + max);     // 7

        // reduce() WITHOUT an identity value returns an Optional<T>
        // (because if the stream is EMPTY, there is no result to return)
        Optional<Integer> sumOpt = nums.stream().reduce((c, e) -> c + e);
        System.out.println(sumOpt.get());                 // 27
        System.out.println(sumOpt.isPresent());            // true

        System.out.println(nums);   // [4, 5, 7, 3, 2, 6] — original untouched
    }
}
```
| Part | Meaning |
|---|---|
| `identity` (e.g. `0`) | The STARTING value, also the result if the stream is empty |
| `accumulator` `(c, e) -> ...` | `c` = carry/running result so far, `e` = current element being processed |
| How it works | `result = identity; for each e: result = accumulator(result, e);` — step by step folding into one value |

**Walkthrough for `reduce(0, (c,e) -> c+e)` on [4,5,7,3,2,6]:**
```
c=0, e=4 -> c=4
c=4, e=5 -> c=9
c=9, e=7 -> c=16
c=16,e=3 -> c=19
c=19,e=2 -> c=21
c=21,e=6 -> c=27   <- final result
```

---

## 6. CLASS 5: filter + map + reduce PIPELINE (your combined example)

```java
package streamapi;

import java.util.Arrays;
import java.util.List;

public class FilterMapReduceDemo {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6);

        int result = nums.stream()
                .filter(n -> n % 2 == 0)    // keep even: 4, 2, 6
                .map(n -> n * 2)            // double them: 8, 4, 12
                .reduce(0, (c, e) -> c + e); // sum them: 0+8=8, 8+4=12, 12+12=24

        System.out.println(result);   // 24

        System.out.println(nums);     // [4, 5, 7, 3, 2, 6] — original list unchanged throughout
    }
}
```
**Why this matters for threads (your earlier note connects here)**: because `filter`, `map`, and `reduce` never mutate `nums`, this pipeline is naturally safe to run from multiple threads at once — there's no shared mutable state being written to, so there's no race condition (Topic 9) to worry about.

---

## 7. CLASS 6: `sorted()` — ordering stream elements

```java
package streamapi;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class SortedDemo {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6);

        // Natural ordering (ascending) — needs Comparable, Integer already has it
        Stream<Integer> sorted = nums.stream()
                .filter(n -> n % 2 == 0)   // 4, 2, 6
                .sorted();                  // 2, 4, 6

        // System.out.println(sorted);  // WRONG: prints object reference, e.g. java.util.stream.SortedOps$...
        sorted.forEach(n -> System.out.println(n));   // 2, 4, 6

        // Custom order using a Comparator (Topic 10) — descending here
        nums.stream()
            .sorted((a, b) -> b - a)
            .forEach(n -> System.out.println("Descending: " + n));   // 7,6,5,4,3,2

        System.out.println(nums);   // [4, 5, 7, 3, 2, 6] — original unchanged
    }
}
```
- `sorted()` (no arguments) → natural order, needs elements to implement `Comparable`.
- `sorted(Comparator)` → custom order, exactly like `Collections.sort(list, comparator)` from Topic 10.
- Printing a Stream directly (`System.out.println(stream)`) shows its default `toString()` from Object (Topic 5) — always use `forEach` or a terminal operation to actually see the elements.

---

## 8. CLASS 7: `distinct()` — removing duplicates

```java
package streamapi;

import java.util.Arrays;
import java.util.List;

public class DistinctDemo {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6, 4, 5, 2);

        nums.stream()
            .distinct()
            .forEach(n -> System.out.println(n));   // 4, 5, 7, 3, 2, 6 (order preserved, duplicates gone)

        // Combined with filter and sorted
        nums.stream()
            .filter(n -> n % 2 == 0)
            .distinct()
            .sorted()
            .forEach(n -> System.out.println("Unique evens sorted: " + n));   // 2, 4, 6

        System.out.println(nums);   // original list, with duplicates, is unchanged
    }
}
```
- `distinct()` uses `equals()` (Topic 5's Object class methods) to decide what counts as a duplicate. For custom objects, override `equals()` (and `hashCode()`) for this to work correctly, exactly like with HashSet in Topic 10.

---

## 9. CLASS 8: `count()`, `min()`, `max()` — simple aggregations

```java
package streamapi;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class CountMinMaxDemo {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6);

        long count = nums.stream()
                          .filter(n -> n % 2 == 0)
                          .count();
        System.out.println("Even count: " + count);          // 3

        Optional<Integer> min = nums.stream().min((a, b) -> a - b);
        Optional<Integer> max = nums.stream().max((a, b) -> a - b);
        System.out.println("Min: " + min.get());              // 2
        System.out.println("Max: " + max.get());               // 7
    }
}
```
- `count()` is a terminal operation, returns `long`.
- `min()`/`max()` need a `Comparator` and return an `Optional<T>` (because the stream could be empty).

---

## 10. CLASS 9: `collect()` — turning a stream back into a collection

Very commonly needed: after filtering/mapping, you usually want a `List`, `Set`, or `Map` back, not just to print values.

```java
package streamapi;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class CollectDemo {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6);

        List<Integer> evenList = nums.stream()
                .filter(n -> n % 2 == 0)
                .collect(Collectors.toList());
        System.out.println(evenList);        // [4, 2, 6]

        Set<Integer> evenSet = nums.stream()
                .filter(n -> n % 2 == 0)
                .collect(Collectors.toSet());
        System.out.println(evenSet);         // [4, 2, 6] (order not guaranteed, Topic 10)

        String joined = nums.stream()
                .map(String::valueOf)         // method reference — same as n -> String.valueOf(n)
                .collect(Collectors.joining(", "));
        System.out.println(joined);          // 4, 5, 7, 3, 2, 6

        System.out.println(nums);            // original unchanged
    }
}
```
- `collect()` is the terminal operation used most often in real projects — it's how a stream pipeline's result becomes a usable collection again.
- `Collectors.toList()`, `Collectors.toSet()`, `Collectors.joining()`, `Collectors.toMap()` are the common ones.

---

## 11. CLASS 10: `anyMatch()`, `allMatch()`, `noneMatch()`, `findFirst()` — searching

```java
package streamapi;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class MatchFindDemo {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6);

        boolean anyEven = nums.stream().anyMatch(n -> n % 2 == 0);
        System.out.println("Any even? " + anyEven);          // true

        boolean allEven = nums.stream().allMatch(n -> n % 2 == 0);
        System.out.println("All even? " + allEven);           // false

        boolean noneNegative = nums.stream().noneMatch(n -> n < 0);
        System.out.println("None negative? " + noneNegative); // true

        Optional<Integer> firstEven = nums.stream()
                .filter(n -> n % 2 == 0)
                .findFirst();
        System.out.println("First even: " + firstEven.get()); // 4
    }
}
```
| Method | Returns | Meaning |
|---|---|---|
| `anyMatch(p)` | boolean | true if AT LEAST ONE element matches |
| `allMatch(p)` | boolean | true if ALL elements match |
| `noneMatch(p)` | boolean | true if NO element matches |
| `findFirst()` | `Optional<T>` | The first element (in encounter order), if any |
| `findAny()` | `Optional<T>` | Any matching element (useful with parallel streams, may be faster than findFirst) |

- All three match methods are **short-circuiting**: they stop as soon as the answer is decided (like `&&`/`||` in Topic 2), not checking every remaining element unnecessarily.

---

## 12. CLASS 11: `limit()`, `skip()`, `peek()` — controlling the pipeline

```java
package streamapi;

import java.util.Arrays;
import java.util.List;

public class LimitSkipPeekDemo {
    public static void main(String[] args) {
        List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6);

        nums.stream()
            .limit(3)                        // take only the FIRST 3 elements
            .forEach(n -> System.out.println("Limited: " + n));   // 4, 5, 7

        nums.stream()
            .skip(3)                         // skip the FIRST 3 elements, take the rest
            .forEach(n -> System.out.println("Skipped: " + n));   // 3, 2, 6

        nums.stream()
            .peek(n -> System.out.println("Peeking at: " + n))   // for debugging, runs for each element
            .filter(n -> n % 2 == 0)
            .forEach(n -> System.out.println("Result: " + n));
    }
}
```
- `limit(n)` — take only the first `n` elements.
- `skip(n)` — skip the first `n` elements.
- `peek()` — lets you "look" at each element as it passes through the pipeline, WITHOUT changing it. Mainly used for debugging a pipeline step by step. Its argument is a `Consumer<T>` (Topic 6's `void accept(T t)`).

---

## 13. INTERMEDIATE vs TERMINAL — full reference table

| Method | Type | Returns | Purpose |
|---|---|---|---|
| `filter(Predicate)` | Intermediate | Stream\<T\> | Keep matching elements |
| `map(Function)` | Intermediate | Stream\<R\> | Transform each element |
| `sorted()` / `sorted(Comparator)` | Intermediate | Stream\<T\> | Order elements |
| `distinct()` | Intermediate | Stream\<T\> | Remove duplicates (via equals()) |
| `limit(n)` | Intermediate | Stream\<T\> | Keep first n elements |
| `skip(n)` | Intermediate | Stream\<T\> | Skip first n elements |
| `peek(Consumer)` | Intermediate | Stream\<T\> | Debug/inspect, no change |
| `forEach(Consumer)` | Terminal | void | Perform an action on each element |
| `reduce(identity, accumulator)` | Terminal | T | Combine all elements into one value |
| `collect(Collector)` | Terminal | List/Set/Map/String | Gather results into a collection |
| `count()` | Terminal | long | Number of elements |
| `min(Comparator)` / `max(Comparator)` | Terminal | Optional\<T\> | Smallest/largest element |
| `anyMatch/allMatch/noneMatch(Predicate)` | Terminal | boolean | Check a condition across elements |
| `findFirst()` / `findAny()` | Terminal | Optional\<T\> | Get one matching element |

---

## 14. INTERVIEW Q&A

### Basic
**Q1. What is the Stream API? When was it introduced?**
An API (java.util.stream, Java 8) for processing sequences of data in a functional, declarative style — filter, transform, aggregate — instead of writing manual loops.

**Q2. Does a stream store data?**
No. A stream is not a data structure — it's a pipeline of computation over a SOURCE (list, array, etc.). It doesn't hold elements itself.

**Q3. Does using a stream change the original collection?**
No. Stream operations like filter/map/sorted never modify the source; they produce new streams/results, leaving the original untouched.

**Q4. Can a stream be reused after a terminal operation?**
No. Once a terminal operation (forEach, reduce, collect...) runs, the stream is "consumed." Using it again throws `IllegalStateException`.

**Q5. Difference between intermediate and terminal operations?**
Intermediate operations (filter, map, sorted) return a new stream and are LAZY — they don't execute until a terminal operation triggers the pipeline. Terminal operations (forEach, reduce, collect) actually run the pipeline and produce a final result.

**Q6. What functional interface does filter() use? map()?**
filter() uses `Predicate<T>` (`boolean test(T t)`). map() uses `Function<T, R>` (`R apply(T t)`).

**Q7. How do you get a stream from a List?**
`list.stream()`.

### Intermediate
**Q8. Explain reduce() with an example.**
`reduce(identity, accumulator)` folds all elements into a single value. `nums.stream().reduce(0, (c, e) -> c + e)` starts with 0 and adds each element in turn to compute the sum.

**Q9. Why does reduce() without an identity return Optional?**
Because if the stream is empty, there is no value to return — Optional safely represents "may or may not have a result" (Topic 7's exception-avoidance idea, without throwing).

**Q10. What is the difference between map() and filter()?**
filter() decides whether to KEEP an element (same type, fewer elements possibly). map() TRANSFORMS every element (can change type, same number of elements).

**Q11. Why is lazy evaluation useful?**
Intermediate operations don't run until needed, so the JVM can process elements one at a time through the WHOLE pipeline (filter -> map -> ...) instead of building intermediate full lists at each step — more memory-efficient, and can short-circuit (e.g. with findFirst() or limit()).

**Q12. How do you get a List back from a stream?**
`stream.collect(Collectors.toList())`.

**Q13. What does distinct() rely on to detect duplicates?**
`equals()` (and consistent `hashCode()`) of the elements, same as HashSet in Topic 10.

**Q14. What's the difference between findFirst() and findAny()?**
findFirst() always returns the first element in encounter order. findAny() may return any matching element — useful with parallel streams where "first" isn't well-defined and finding ANY match faster matters more.

**Q15. Are anyMatch/allMatch/noneMatch short-circuiting? What does that mean?**
Yes. They stop scanning as soon as the answer is determined (e.g. anyMatch stops at the first true), instead of checking every element regardless.

### Tricky
**Q16. What is wrong with this code?**
```java
Stream<Integer> s = nums.stream();
s.forEach(System.out::println);
s.forEach(System.out::println);
```
The second `s.forEach()` throws `IllegalStateException: stream has already been operated upon or closed`. A stream is single-use — create a NEW stream (`nums.stream()` again) for a second pass.

**Q17. What does this print?**
```java
System.out.println(nums.stream().filter(n -> n % 2 == 0));
```
Something like `java.util.stream.ReferencePipeline$2@1b6d3586` — the Stream object's default toString(), NOT the filtered elements. Use `.forEach()` or `.collect()` to actually see values.

**Q18. Will this compile and run without issue?**
```java
List<Integer> nums = Arrays.asList(1, 2, 3);
nums.stream().filter(n -> n > 1);
System.out.println(nums);
```
Yes, it compiles and runs, but nothing is printed from the filter and NOTHING actually gets computed — because `filter()` is intermediate and lazy, and there's no terminal operation to trigger the pipeline. `nums` itself is unaffected, so it prints `[1, 2, 3]`.

**Q19. Why is a stream pipeline considered good for multithreaded contexts?**
Because standard stream operations (filter, map, reduce...) don't mutate shared/source data — they compute new values. With no shared mutable state being written, there's no race condition risk (Topic 9), unlike direct loops that mutate a shared variable.

**Q20. What happens if the accumulator in reduce() is not associative — does order matter?**
For a SEQUENTIAL stream, elements are combined in ENCOUNTER order every time, so results are consistent regardless. It only becomes a real issue with PARALLEL streams, where truly associative operations are required for a correct, order-independent result.

**Q21. Can you chain multiple filter() calls?**
Yes: `.filter(a).filter(b)` behaves like a logical AND — an element must pass BOTH conditions to survive.

**Q22. What is the output?**
```java
List<Integer> nums = Arrays.asList(4, 5, 7, 3, 2, 6);
long c = nums.stream().filter(n -> n > 10).count();
System.out.println(c);
```
0. No elements are greater than 10, so count() correctly returns 0 — no exception, since count() doesn't need Optional (it always has a valid answer, even if 0).

---
## QUICK REVISION
- Stream = pipeline over a source, NOT a data structure, does NOT modify the source
- Single-use: after a terminal operation, the stream is consumed (IllegalStateException if reused)
- Intermediate (lazy, return a Stream): filter, map, sorted, distinct, limit, skip, peek
- Terminal (trigger execution, return a result): forEach, reduce, collect, count, min, max, anyMatch/allMatch/noneMatch, findFirst/findAny
- filter() needs Predicate<T> (test) | map() needs Function<T,R> (apply)
- reduce(identity, (carry, element) -> ...) folds the stream into ONE value
- sorted() needs Comparable or a Comparator (Topic 10) | printing a Stream directly shows its object reference, not elements
- distinct() uses equals()/hashCode() to detect duplicates
- collect(Collectors.toList()/toSet()/joining()) turns the result back into a usable collection
- anyMatch/allMatch/noneMatch/findFirst are short-circuiting
- No mutation anywhere in a standard stream pipeline → naturally thread-safe, connects to Topic 9's race-condition avoidance