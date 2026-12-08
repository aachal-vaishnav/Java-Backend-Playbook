# TOPIC 9 (FULL): THREADS, MULTITHREADING, RACE CONDITIONS & SYNCHRONIZATION
(Process vs Thread, CPU Scheduling, Thread Class, Lifecycle, sleep(), Priority, Runnable, Lambda, join(), Race Condition, synchronized)

---

## ⚠️ CORRECTIONS / CLARIFICATIONS TO MY ORIGINAL NOTES
1. **`t1.run()` / `t2.run()` mistake (from earlier program)**: calling `run()` directly does NOT start a new thread — it runs like a normal method call on the current thread. Must use `start()`.
2. **`abort()` is not a real method.** To interrupt a thread, use `interrupt()`. `stop()` exists but is deprecated (unsafe).
3. **Lifecycle has more states** than New -> Runnable <-> Running -> Dead. Correct: New, Runnable, Running, Blocked/Waiting/Timed Waiting, Terminated (Dead).
4. **`join()` throws a CHECKED exception** (`InterruptedException`), not because it's inherently risky, but because the waiting thread could be interrupted while waiting. That's why `main` needed `throws InterruptedException` in your ThreadSafe program.
5. **"join() throws exception" needs more context**: `join()` makes the CALLING thread (main, here) pause until the target thread (t1, then t2) finishes. This is different from `sleep()`, which just pauses for a fixed time regardless of other threads.
6. **Race condition explanation, tightened**: it's not just "mutation with multiple threads" — it specifically happens when multiple threads READ-MODIFY-WRITE the SAME shared variable WITHOUT coordination, and the final result depends on unpredictable timing/interleaving of their operations.
7. **`count++` is NOT one atomic step.** It is actually 3 steps: (1) read count, (2) add 1, (3) write count back. If two threads interleave between these steps, updates get LOST. This is the exact reason your ThreadSafe program prints a different (usually less than 2000) number every time.
8. **`notify()` is not a lifecycle "stopping" method** — it's used to WAKE UP a thread that is waiting (via `wait()`) on the same object's monitor lock, so it can compete for the lock again. It doesn't stop anything.
9. **`stop()` is deprecated** and unsafe — it can release locks at unpredictable points, corrupting shared data. Do not use it in real code.

---

## 1. PROCESS, THREAD, AND CPU SCHEDULING

### The stack
```
Hardware (CPU executes, RAM = temporary/working memory)
   ↑
Operating System (manages multiple programs)
   ↑
Software / Applications
```
- The OS runs many programs seemingly "at the same time" — **multitasking**. On a single core, the CPU switches between tasks very fast (context switching); true simultaneous execution needs multiple cores.
- **CPU scheduling**: the technique the OS uses to decide which task gets the CPU next.

| Algorithm | Full form | Idea |
|---|---|---|
| FCFS | First Come First Serve | Tasks run in the order they arrived |
| SJF | Shortest Job First | Task needing the least CPU time runs first |
| Priority Scheduling | — | Higher-priority task runs first |
| Round Robin | — | Each task gets a fixed small time slice, then moves to the back of the queue |

### Process vs Thread
| | Process | Thread |
|---|---|---|
| Definition | An independent running program (e.g. Chrome, WhatsApp) | A smallest unit of execution INSIDE a process |
| Memory | Own separate memory space | Threads of the same process SHARE memory |
| Creation cost | Heavy | Lightweight |
| Communication | Harder (needs IPC) | Easy (shared memory) — but risky (race conditions!) |
| Example | WhatsApp app itself | Sending a message + uploading a story + playing a voice note, all inside WhatsApp |

- **Multithreading**: breaking one big task into smaller sub-tasks (threads) that run concurrently, so the application feels responsive.
- Shared memory between threads makes multithreading fast and easy to communicate — but it is also exactly why **race conditions** happen (section 8).

## 2. CREATING A THREAD — WAY 1: EXTEND Thread CLASS

```java
class MyThread extends Thread {
    public void run() {          // the task this thread performs
        // code to execute
    }
}
MyThread t = new MyThread();
t.start();                       // starts a NEW thread, which then calls run() internally
```

### Program 1
```java
package threads;

class A extends Thread {
    public void run() {
        for (int i = 1; i <= 1000; i++) {
            System.out.println("Hi");
        }
    }
}
class B extends Thread {
    public void run() {
        for (int i = 1; i <= 1000; i++) {
            System.out.println("Hello");
        }
    }
}
public class Demo {
    public static void main(String[] args) {
        A a = new A();
        B b = new B();
        a.start();   // starts a new thread; JVM calls a.run() on it
        b.start();   // starts another new thread; JVM calls b.run() on it
        // "Hi" and "Hello" print interleaved, unpredictable order
    }
}
```
- `start()` vs `run()`: `start()` creates a new call stack (a real new thread) and the JVM invokes `run()` on it. `run()` alone is just a normal method call — no new thread, no concurrency.

## 3. THREAD LIFECYCLE
```
        NEW
         │  start()
         ▼
      RUNNABLE  ◄────────────────┐
         │  scheduler picks it   │  sleep/wait time over,
         ▼                       │  lock acquired, notified
      RUNNING                    │
    ┌────┼────────────────┐      │
    │    │                │      │
 finishes │           sleep()/wait()/
    │     │           blocked on I/O or lock
    │     │                │
    ▼     │                ▼
TERMINATED│         BLOCKED / WAITING / TIMED WAITING
 (Dead)   │                │
          └────────────────┘
```

| State | Meaning |
|---|---|
| New | Thread object created (`new MyThread()`), but `start()` not yet called |
| Runnable | `start()` called; thread is ready, waiting for the CPU scheduler to pick it |
| Running | The CPU is actually executing this thread's `run()` code |
| Blocked / Waiting / Timed Waiting | Paused — waiting for a lock (blocked), waiting indefinitely for another thread (`wait()`), or waiting for a fixed time (`sleep()`) |
| Terminated (Dead) | `run()` has finished, or the thread was stopped |

### Explaining the lifecycle methods (as you asked)
| Method | State it causes / affects | What it actually does |
|---|---|---|
| **start()** | New → Runnable | Creates a real OS-level thread and puts it in the Runnable state, waiting for the scheduler. Internally calls `run()` once picked. Can be called only ONCE per thread object. |
| **run()** | Runnable → Running (when scheduler picks it) | Contains the actual task/behaviour. If called directly (not via start()), it just executes like a normal method — no new thread created. |
| **sleep(ms)** | Running → Timed Waiting → back to Runnable after time elapses | STATIC method. Pauses the CURRENT thread for a fixed time. Does NOT release any lock it holds. Throws checked `InterruptedException`. |
| **wait()** | Running → Waiting (indefinitely) | INSTANCE method (from Object class). Used inside a `synchronized` block. RELEASES the lock it holds and waits until another thread calls `notify()`/`notifyAll()` on the same object. |
| **notify()** | Wakes ONE waiting thread → moves it to Runnable | Called on the same object a waiting thread called `wait()` on. Does not immediately run it — the woken thread must re-acquire the lock first. `notifyAll()` wakes ALL waiting threads. |
| **stop()** | Running/any → Terminated | DEPRECATED. Kills the thread immediately, at whatever point it happens to be — can release locks mid-operation and leave shared data in a broken/inconsistent state. Never use in real code. |
| **interrupt()** | Signals a sleeping/waiting thread | The modern, safe replacement for stop(). Sets an "interrupted" flag; the thread's code must check/handle it cooperatively. |
| **join()** | Caller thread → Waiting, until target thread → Terminated | Makes the CALLING thread pause until THIS thread finishes execution. Throws checked `InterruptedException`. |

### sleep() vs wait() (classic interview comparison)
| | sleep() | wait() |
|---|---|---|
| Defined in | Thread class (static) | Object class (instance) |
| Releases lock? | No | Yes |
| Needs synchronized block? | No | Yes (must own the monitor) |
| Wakes up by | Time elapsing | `notify()` / `notifyAll()`, or time elapsing (if `wait(ms)` used) |
| Purpose | Simple pause | Coordination/communication between threads |

### Why parallel execution may not be visible
- If each thread's task is tiny, it finishes in microseconds — interleaving happens too fast to notice.
- Long tasks or an added `sleep()` make the switching visible.
- Even with a specified sleep time, the OS scheduler decides actual timing — Java only REQUESTS the pause.

### sleep() and checked exception
```java
try {
    Thread.sleep(10);
} catch (InterruptedException e) {
    throw new RuntimeException(e);
}
```
`InterruptedException` is checked because another thread could interrupt this one while it sleeps.

## 4. THREAD PRIORITY
- Every thread has a priority from **1 (lowest) to 10 (highest)**. Default is **5 (normal)**.
- Only a SUGGESTION/HINT to the scheduler — not guaranteed.

| Constant | Value |
|---|---|
| `Thread.MIN_PRIORITY` | 1 |
| `Thread.NORM_PRIORITY` | 5 (default) |
| `Thread.MAX_PRIORITY` | 10 |

| Method | Purpose |
|---|---|
| `getPriority()` | Returns the current priority |
| `setPriority(int)` | Requests a new priority (1–10) |

### Program 2
```java
package threads;

class A1 extends Thread {
    public void run() {
        for (int i = 1; i <= 1000; i++) {
            System.out.println("Hi");
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
class B1 extends Thread {
    public void run() {
        for (int i = 1; i <= 1000; i++) {
            System.out.println("Hello");
        }
        try {
            Thread.sleep(10);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
public class OptimizeDemo {
    public static void main(String[] args) {
        A1 a = new A1();
        B1 b = new B1();
        System.out.println(a.getPriority());   // 5 (default)

        a.setPriority(Thread.MAX_PRIORITY);
        b.setPriority(1);

        a.start();
        b.start();
    }
}
```
- Note: `A1`'s sleep(10) is inside the loop (pauses after EVERY "Hi"). `B1`'s sleep(10) is outside (runs only once, after all 1000 "Hello"s).

## 5. CREATING A THREAD — WAY 2: IMPLEMENT Runnable INTERFACE

- Java has no multiple inheritance with classes, so if your class must extend something else, `Runnable` is the only option.
- `Runnable` has only `run()`. No thread-management methods of its own. Create a `Runnable` (the task), pass it into a `Thread` (which knows HOW to run it).

```java
Runnable task = new MyRunnable();
Thread t = new Thread(task);
t.start();
```

### Extends Thread vs Implements Runnable
| | extends Thread | implements Runnable |
|---|---|---|
| Inheritance used up | Yes | No |
| Object needed to start | The class itself IS a Thread | Must wrap it: `new Thread(runnableObj)` |
| Recommended? | Simple/quick cases | Generally preferred — separates task from mechanics |
| Sharing one task across threads | Harder | Easy |

### Program 3 (corrected)
```java
package threads;

class A2 implements Runnable {
    public void run() {
        for (int i = 1; i <= 5; i++) {
            System.out.println("Hi");
        }
    }
}
class B2 implements Runnable {
    public void run() {
        for (int i = 1; i <= 5; i++) {
            System.out.println("Hello");
        }
    }
}
public class ThreadInterface {
    public static void main(String[] args) {
        Runnable a = new A2();
        B2 b = new B2();

        Thread t1 = new Thread(a);
        Thread t2 = new Thread(b);

        t1.start();   // FIXED from t1.run()
        t2.start();   // FIXED from t2.run()
    }
}
```

## 6. Runnable WITH LAMBDA EXPRESSION
`Runnable` has exactly one abstract method, so it's a functional interface (Topic 6) — usable with a lambda.

```java
package threads;

public class ThreadLambda {
    public static void main(String[] args) {
        Runnable a = () -> {
            for (int i = 1; i <= 5; i++) System.out.println("Hi");
        };
        Runnable b = () -> {
            for (int i = 1; i <= 5; i++) System.out.println("Hello");
        };

        Thread t1 = new Thread(a);
        Thread t2 = new Thread(b);
        t1.start();
        t2.start();
    }
}
```
Even shorter, inline:
```java
Thread t1 = new Thread(() -> { for (int i=1;i<=5;i++) System.out.println("Hi"); });
Thread t2 = new Thread(() -> { for (int i=1;i<=5;i++) System.out.println("Hello"); });
t1.start();
t2.start();
```

## 7. join()
- `join()` makes the CALLING thread WAIT until the thread it's called on finishes execution.
- Without it, `main` might finish and print results BEFORE the worker threads are done.
- Throws checked `InterruptedException`, so `main` needs `throws InterruptedException` or a try-catch.

```java
Thread t1 = new Thread(a);
Thread t2 = new Thread(b);

t1.start();
t2.start();

t1.join();   // main WAITS here until t1 finishes
t2.join();   // main WAITS here until t2 finishes

System.out.println("Both threads are done");   // guaranteed to print AFTER both finish
```
- Without `join()`, this line could print WHILE t1/t2 are still running, since `start()` returns immediately (it doesn't wait).
- Optional timeout: `t1.join(1000);` waits at most 1000 ms, then continues even if t1 isn't finished.

## 8. RACE CONDITION

### What is it?
A **race condition** happens when:
1. Multiple threads access the SAME shared, MUTABLE (changeable) data, AND
2. At least one thread MODIFIES it, AND
3. There's no coordination between them,

...so the FINAL result depends on the unpredictable TIMING/ORDER in which threads execute — different runs can give different (often wrong) answers.

### Real-world analogy
Two ATM cards linked to ONE bank account with ₹1000 balance. Both cards try to withdraw ₹800 at the EXACT same moment. If both checks ("is balance >= 800?") happen before either withdrawal is recorded, BOTH succeed — the bank loses ₹600 it didn't have. This is a race condition in the real world.

### Why does `count++` cause this? (the actual mechanism)
`count++` LOOKS like one operation, but the JVM actually performs THREE steps:
```
1. READ  count from memory        (e.g. reads 5)
2. ADD   1 to that value          (5 + 1 = 6)
3. WRITE 6 back to memory
```
If Thread A and Thread B interleave BETWEEN these steps, an update gets LOST:
```
Initial count = 5

Thread A: reads count (5)
Thread B: reads count (5)          <-- both read the SAME old value
Thread A: adds 1 -> 6, writes 6
Thread B: adds 1 -> 6, writes 6    <-- B overwrites with 6, NOT 7!

Expected count = 7, Actual count = 6   (one increment was LOST)
```
This is called a **lost update**. With 1000 iterations x 2 threads = 2000 expected increments, but interleaving like this causes some to be lost, so the final count is usually LESS than 2000, and DIFFERENT every run.

### Program (yours) — demonstrating the race condition
```java
package threads;

class Counter {
    int count;
    public void increment() {
        count++;                 // NOT atomic — 3 steps internally
    }
}

public class ThreadSafe {
    public static void main(String[] args) throws InterruptedException {
        Counter c = new Counter();

        Runnable a = () -> {
            for (int i = 1; i <= 1000; i++) {
                c.increment();
            }
        };
        Runnable b = () -> {
            for (int i = 1; i <= 1000; i++) {
                c.increment();
            }
        };

        Thread t1 = new Thread(a);
        Thread t2 = new Thread(b);

        t1.start();
        t2.start();

        t1.join();     // wait for t1 to finish
        t2.join();     // wait for t2 to finish

        System.out.println(c.count);   // expected 2000, but usually LESS, and different each run
    }
}
```
**Why join() is essential here:** without `t1.join()` and `t2.join()`, `main` could print `c.count` WHILE t1/t2 are still mid-loop — giving an even more meaninglessly wrong number. `join()` ensures both threads have FULLY finished before we read the final value — but it does NOT fix the race condition itself (the lost updates during the loop still happen).

### How to avoid race conditions — general principles
1. **Prefer immutable data**: if data never changes after creation, there's nothing to race over.
2. **Make mutation thread-safe**: if a variable must change, control access to it so only ONE thread can modify it at a time.
3. **Thread-safe** means: only one thread is allowed to read/modify a particular shared variable/section at any given moment — others must wait their turn.

## 9. synchronized KEYWORD

### What it does
`synchronized` ensures that only ONE thread can execute a particular method/block on a given object AT A TIME. Other threads trying to enter must WAIT until the current thread exits.
- Works using a **monitor lock** (intrinsic lock) that every Java object has.
- When a thread enters a synchronized method/block, it acquires the lock on that object. Other threads calling any synchronized method on the SAME object must wait until the lock is released.

### Fixing the Counter example
```java
package threads;

class Counter {
    int count;
    public synchronized void increment() {   // only ONE thread can run this at a time
        count++;
    }
}

public class ThreadSafe {
    public static void main(String[] args) throws InterruptedException {
        Counter c = new Counter();

        Runnable a = () -> {
            for (int i = 1; i <= 1000; i++) c.increment();
        };
        Runnable b = () -> {
            for (int i = 1; i <= 1000; i++) c.increment();
        };

        Thread t1 = new Thread(a);
        Thread t2 = new Thread(b);

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        System.out.println(c.count);   // ALWAYS 2000, every single run
    }
}
```
- Now, when t1 is executing `increment()`, t2 must WAIT its turn. No interleaving mid-operation is possible, so no updates are lost. The output is consistently correct (2000) every time.

### Two ways to use synchronized
```java
// 1. Synchronized METHOD — locks on 'this' (the whole object)
public synchronized void increment() {
    count++;
}

// 2. Synchronized BLOCK — locks only the critical section, more fine-grained/efficient
public void increment() {
    // other non-critical code can run freely, unsynchronized
    synchronized (this) {
        count++;             // only this part needs protection
    }
}
```
- Synchronized BLOCKS are generally preferred over synchronized METHODS when only PART of the method touches shared data — locking less code means better performance (other threads aren't blocked unnecessarily).

### Cost of synchronization
- Synchronization prevents race conditions but adds overhead (threads waiting = some concurrency benefit lost).
- Overusing `synchronized` everywhere can make a multithreaded program behave almost like single-threaded (or worse, cause deadlocks — section below).
- Modern alternatives for high-performance code: `java.util.concurrent.atomic.AtomicInteger`, `java.util.concurrent` locks (`ReentrantLock`), thread-safe collections (`ConcurrentHashMap`) — mentioned here for awareness, covered in depth separately.

### Deadlock (related danger — good to know)
A deadlock happens when two threads each hold a lock the OTHER one needs, and both wait forever.
```
Thread 1: holds Lock A, waits for Lock B
Thread 2: holds Lock B, waits for Lock A
--> both wait forever, neither can proceed
```
Avoided by always acquiring multiple locks in the SAME, consistent order across all threads.

---

## 10. INTERVIEW Q&A

### Basic
**Q1. What is a thread?**
The smallest unit of execution within a process. Multiple threads of the same process share memory and run concurrently under CPU scheduling.

**Q2. Difference between process and thread?**
A process is an independent program with its own memory. A thread is a lightweight sub-unit inside a process, sharing memory with siblings.

**Q3. Two ways to create a thread in Java?**
Extend `Thread` and override `run()`, or implement `Runnable` and pass it into a `Thread` object.

**Q4. Difference between start() and run()?**
`start()` creates a NEW thread; the JVM internally calls `run()` on it. `run()` called directly is just a normal method call — no new thread.

**Q5. What is join()? Why is it needed?**
Makes the calling thread wait until the target thread finishes. Needed to ensure a thread's results are ready before the caller uses them (e.g. before printing a shared counter's final value).

**Q6. What is a race condition?**
When multiple threads access and modify the same shared mutable data without coordination, so the result depends on unpredictable timing and can be wrong or inconsistent across runs.

**Q7. What does thread-safe mean?**
Only one thread is allowed to read/modify a particular shared resource at a time, so concurrent access can't corrupt the data.

**Q8. What does synchronized do?**
Ensures only one thread can execute a synchronized method/block on a given object at a time, using the object's intrinsic monitor lock.

### Intermediate
**Q9. Why is `count++` not thread-safe even though it looks like one operation?**
It's actually 3 steps (read, add, write). If two threads interleave between these steps, one thread's update can be overwritten — a "lost update."

**Q10. Difference between sleep() and wait()?**
sleep() is static, doesn't release the lock, just pauses for time. wait() is an Object method, must be called inside synchronized code, releases the lock, and waits for notify()/notifyAll().

**Q11. What is the difference between synchronized method and synchronized block?**
A synchronized method locks the entire method (on `this`). A synchronized block locks only the specific critical section, which is more efficient since other threads can still run the non-critical parts of the method.

**Q12. What is a monitor lock?**
An intrinsic lock every Java object has. A thread must acquire it before entering a synchronized method/block on that object; other threads must wait until it's released.

**Q13. What is a deadlock? How is it avoided?**
Two (or more) threads waiting forever for locks the others hold. Avoided by always acquiring multiple locks in a consistent order across all threads.

**Q14. Does join() fix a race condition?**
No. It only makes the calling thread wait for another thread to FINISH. It does not prevent interleaving DURING execution — synchronization (or another concurrency control) is needed for that.

**Q15. Why does the ThreadSafe program (without synchronized) print a different, usually smaller number each time?**
Because `count++` isn't atomic, and the two threads' read-modify-write cycles interleave unpredictably, causing some increments to be lost. The exact number of losses varies by run, based on OS scheduling.

**Q16. What are some alternatives to synchronized for avoiding race conditions?**
`AtomicInteger` and other atomic classes, `ReentrantLock`, thread-safe collections like `ConcurrentHashMap` (all from `java.util.concurrent`).

**Q17. Can synchronized cause performance issues?**
Yes — threads waiting for a lock lose concurrency benefits. Overuse can make a multithreaded program behave close to single-threaded, and can risk deadlocks if used carelessly with multiple locks.

### Tricky
**Q18. What is the output of the un-synchronized Counter program with 2 threads x 1000 increments each?**
Usually something less than 2000, and DIFFERENT on every run — due to lost updates from the race condition. Never reliably 2000 without synchronization.

**Q19. What happens if you remove t1.join() and t2.join() from the ThreadSafe program?**
`main` may print `c.count` before t1/t2 finish their loops, giving an even more incomplete/wrong value — because `start()` returns immediately without waiting.

**Q20. If increment() is synchronized, will the output always be exactly 2000?**
Yes, always — because only one thread can execute `count++` at a time, so no update is ever lost.

**Q21. Is a local variable inside a method ever subject to a race condition?**
No. Each thread has its own separate stack, so local variables are never shared — only INSTANCE or STATIC (shared) variables are at risk.

**Q22. Two threads call the SAME synchronized method but on TWO DIFFERENT objects. Do they block each other?**
No. The lock is per-OBJECT (unless the method is static, in which case the lock is on the Class object). Different objects have different locks, so both threads can run concurrently.

**Q23. What is the difference between an atomic operation and count++?**
An atomic operation completes as a single, indivisible step that can't be interrupted midway by another thread. `count++` is NOT atomic (3 separate steps), which is exactly why it's unsafe without synchronization.

---
## QUICK REVISION
- Process = independent program, own memory | Thread = smallest execution unit, shares memory with siblings
- Two ways to create a thread: extends Thread (override run()) | implements Runnable (pass into new Thread())
- ALWAYS call start(), never run() directly, for real concurrency
- Lifecycle: New → Runnable → Running → Blocked/Waiting/Timed Waiting → Terminated
- sleep() = static, doesn't release lock | wait() = Object method, releases lock, needs synchronized, woken by notify()/notifyAll()
- stop() is deprecated — never use it | interrupt() is the safe alternative
- join() = calling thread waits for target thread to finish; throws checked InterruptedException
- Priority 1(min)-10(max), default 5 — only a scheduler hint, not guaranteed
- Race condition = multiple threads + shared mutable data + no coordination = unpredictable/wrong results
- count++ is 3 steps (read, add, write) — NOT atomic, so it's unsafe across threads
- Thread-safe = only one thread can touch a shared resource at a time
- synchronized = locks a method/block using the object's monitor lock, forcing one-at-a-time access
- Synchronized block (fine-grained) is usually better than synchronized method (whole-method lock)
- Deadlock = threads waiting forever on each other's locks — avoid by consistent lock ordering
- Modern alternatives: AtomicInteger, ReentrantLock, ConcurrentHashMap