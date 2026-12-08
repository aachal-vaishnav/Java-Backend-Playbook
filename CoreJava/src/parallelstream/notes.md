# TOPIC 12: PARALLEL STREAMS

## ⚠️ CORRECTIONS
- Your timing comments ("diff - 17", "diff - 5") don't match your actual final output. From the real timestamps:
    - Sequential with delay: 1790863402853 - 1790863382838 = **20015 ms** (~20 sec)
    - Parallel with delay: 1790863407886 - 1790863402864 = **5022 ms** (~5 sec)
    - So parallel ran ~4x faster, consistent with a machine having 4+ CPU cores splitting the 10,000 sleeps across threads.
- "Use it when values are dependent" is backwards. Use parallel streams when operations are **independent** of each other (no element's work relies on another's result or on order). If they ARE dependent, parallel streams can give wrong/inconsistent results.
- `ran.nextInt(100)` gives 0 to 99 (upper bound is exclusive).

---

## 1. WHY PARALLEL STREAMS NEED HUGE DATA
A parallel stream splits the data into chunks and processes them on different threads at the same time (using the common ForkJoinPool, sized to the number of CPU cores), then merges results. With a small amount of data or fast operations, the cost of splitting work and coordinating threads is MORE than the time saved — parallel can end up slower. You only see real benefit with a large dataset or a per-element operation that takes actual time.

### Generating the data
```java
package parallelstream;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class StreamEX {
    public static void main(String[] args) {
        int size = 10_000;
        List<Integer> nums = new ArrayList<>(size);
        Random ran = new Random();

        for (int i = 1; i <= size; i++) {
            int n = ran.nextInt(100);   // upper bound 100, exclusive -> values 0 to 99
            nums.add(n);
        }
        System.out.println(nums);
    }
}
```
- `new ArrayList<>(size)` just pre-sizes the internal array's CAPACITY for performance (avoids repeated resizing) — it's still a normal resizable ArrayList, `add()` works fine. Not the same as `Arrays.asList()` (Topic 11), which is fixed-size.

## 2. SEQUENTIAL vs PARALLEL — NO ARTIFICIAL DELAY
```java
package parallelstream;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class StreamEX {
    public static void main(String[] args) {
        int size = 10_000;
        List<Integer> nums = new ArrayList<>(size);
        Random ran = new Random();

        for (int i = 1; i <= size; i++) {
            int n = ran.nextInt(100);
            nums.add(n);
        }

        int sum1 = nums.stream()
                .map(i -> i * 2)
                .reduce(0, (c, e) -> c + e);
        System.out.println(sum1);

        long startSeq = System.currentTimeMillis();
        int sum2 = nums.stream()
                .map(i -> i * 2)
                .mapToInt(i -> i)     // Stream<Integer> -> IntStream, avoids boxing overhead
                .sum();
        System.out.println(sum2);
        long endSeq = System.currentTimeMillis();
        System.out.println(startSeq + " " + endSeq);

        long startPar = System.currentTimeMillis();
        int sum3 = nums.parallelStream()        // only difference: parallelStream() instead of stream()
                .map(i -> i * 2)
                .mapToInt(i -> i)
                .sum();
        System.out.println(sum3);
        long endPar = System.currentTimeMillis();
        System.out.println(startPar + " " + endPar);
    }
}
```
- `sum1` (reduce with boxed Integer) and `sum2`/`sum3` (mapToInt + sum) give the same answer — `mapToInt` is just more efficient since it works on primitive `int`, not boxed `Integer` objects.
- With simple fast math over 10,000 elements, sequential vs parallel time barely differs — the actual work per element is too cheap for parallelism to help much; this is why the next version adds delay to make the difference visible.

## 3. SEQUENTIAL vs PARALLEL — WITH ARTIFICIAL DELAY (Thread.sleep(1) per element)
```java
package parallelstream;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class StreamEX {
    public static void main(String[] args) {
        int size = 10_000;
        List<Integer> nums = new ArrayList<>(size);
        Random ran = new Random();

        for (int i = 1; i <= size; i++) {
            int n = ran.nextInt(100);
            nums.add(n);
        }

        int sum1 = nums.stream()
                .map(i -> i * 2)
                .reduce(0, (c, e) -> c + e);
        System.out.println(sum1);

        long startSeq = System.currentTimeMillis();
        int sum2 = nums.stream()
                .map(i -> {
                    try {
                        Thread.sleep(1);              // simulate a slow per-element operation
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    return i * 2;
                })
                .mapToInt(i -> i)
                .sum();
        System.out.println(sum2);
        long endSeq = System.currentTimeMillis();
        System.out.println(startSeq + " " + endSeq);

        long startPar = System.currentTimeMillis();
        int sum3 = nums.parallelStream()
                .map(i -> {
                    try {
                        Thread.sleep(1);
                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }
                    return i * 2;
                })
                .mapToInt(i -> i)
                .sum();
        System.out.println(sum3);
        long endPar = System.currentTimeMillis();
        System.out.println(startPar + " " + endPar);
    }
}
```

### Actual output and what it means
```
988014                                      <- sum1 (reduce)
988014                                      <- sum2 (sequential, with delay)
1790863382838 1790863402853                 <- sequential: 20015 ms (~20 sec)
988014                                      <- sum3 (parallel, with delay)
1790863402864 1790863407886                 <- parallel: 5022 ms (~5 sec)
```
- All three sums are IDENTICAL (988014) — parallel execution gives the SAME correct result here, only faster, because doubling each number and summing is independent per element (no element's result depends on another's).
- Sequential took ~20 seconds (roughly 10,000 elements x 1ms each, done one after another).
- Parallel took ~5 seconds — multiple elements sleeping and being processed concurrently on different threads (consistent with ~4 CPU cores working in parallel).
- Parallel still has delay (each element still sleeps 1ms somewhere), but because many sleeps happen AT THE SAME TIME on different threads, the total wall-clock time drops significantly.

## 4. WHEN TO USE PARALLEL STREAMS (your rule, corrected)
| Use it when | Avoid it when |
|---|---|
| Dataset is large | Dataset is small (coordination overhead costs more than it saves) |
| Each element's operation is INDEPENDENT of other elements | Operations depend on order or on each other's results |
| Per-element work is genuinely expensive (I/O, computation, delay) | Operation is trivial/fast |
| No shared mutable state touched inside the lambda | You'd be mutating shared state — this risks a race condition (Topic 9) |

**Core rule**: only reach for `.parallelStream()` when the workload actually justifies it — large data AND independent, stateless per-element operations. Using it "just because it's available" adds real risk (thread overhead, unpredictable ordering, potential race conditions on shared state) without any guaranteed benefit.

---

## INTERVIEW Q&A

**Q1. What is a parallel stream?**
A stream that splits its data across multiple threads (using the common ForkJoinPool, sized to available CPU cores) to process chunks concurrently, then merges the results into one.

**Q2. Is parallelStream() always faster than stream()?**
No. For small datasets or cheap operations, the overhead of splitting work and coordinating threads can make it slower. It helps mainly with large datasets or costly per-element work.

**Q3. In the given example, why was parallel ~4x faster?**
Because the machine likely had 4+ CPU cores, allowing multiple elements' 1ms sleeps to happen simultaneously instead of one after another, cutting total time from ~20 sec to ~5 sec.

**Q4. Does using a parallel stream change the result?**
Not if the operation is correctly independent and stateless (like doubling numbers and summing) — same result, just faster. If elements' processing depends on order or shared state, results can become wrong or inconsistent.

**Q5. When should you avoid parallel streams?**
When operations depend on order, depend on each other's results, or mutate shared state — this risks incorrect output or race conditions, not just wasted overhead.

**Q6. Why use mapToInt(i -> i).sum() instead of reduce(0, (c,e) -> c+e)?**
mapToInt() converts to a primitive IntStream, avoiding the overhead of boxing/unboxing Integer objects that reduce() on Stream<Integer> would incur.

**Q7. What thread pool does parallelStream() use by default?**
The common ForkJoinPool, sized by default to the number of available CPU cores.

---
## QUICK REVISION
- parallelStream() splits work across threads (ForkJoinPool); stream() runs sequentially on one thread
- Benefit only shows with large data or real per-element cost — small/fast work can make parallel slower or no different
- Rule: parallelize only INDEPENDENT, stateless operations; avoid when order or shared state matters
- Your test: same result (988014) both ways, but ~20 sec sequential vs ~5 sec parallel with 1ms delay per element
- mapToInt().sum() avoids Integer boxing overhead compared to reduce() on boxed values