# TOPIC 7: EXCEPTION HANDLING IN JAVA
(Errors vs Exceptions, try-catch-finally, Hierarchy, Checked/Unchecked, throw, throws, Custom Exceptions)

---

## ⚠️ CORRECTIONS / CLARIFICATIONS TO MY ORIGINAL NOTES
1. **Three kinds of problems**: compile-time errors (caught by the compiler, program won't run), runtime problems (happen while running), logical errors (program runs but gives wrong result). Runtime problems come as `Exception` (we can handle) or `Error` (serious JVM-level problems, not meant to be handled).
2. **`Exception` itself is CHECKED, not unchecked.** Unchecked = `RuntimeException` and its children, plus `Error` and its children. Every other `Exception` subclass (IOException, SQLException...) is checked.
3. **Hierarchy fixes**: `OutOfMemoryError` is a child of `VirtualMachineError` (not a sibling). The class is `ThreadDeath` (deprecated). Correct spellings: `NullPointerException`, `ArrayIndexOutOfBoundsException`.
4. **"Print exception by throw keyword" is wrong.** `throw` is used to THROW an exception. To print one, use `System.out.println(e)`, `e.getMessage()` or `e.printStackTrace()`.
5. **Catch order**: write SPECIFIC (child) exceptions first and GENERAL (parent) last. The reverse gives a compile error: "exception X has already been caught".
6. **My 2nd Arithmetic program**: the `throw` inside a catch block is NOT caught by the other catch blocks of the same try. The `finally` block runs (prints 18), then the exception leaves the method and the program crashes with a stack trace. (Details in section 4.)
7. **Duplicate class name**: I have two `Arithmetic` classes in package `exceptions`. Keep one per package, or rename (e.g. `ArithmeticDemo1`, `ArithmeticDemo2`).
8. **finally "runs every time"**: true, except when `System.exit()` is called, the JVM crashes, or the thread is killed / stuck in an infinite loop.
9. **Checked exceptions**: you must either HANDLE them (try-catch) OR DECLARE them (`throws`). If you do neither, the code does not COMPILE (not "never works").
10. **`throw` is not only for "our own" exceptions.** It can throw any Throwable object (built-in or custom).
11. **MyException extends RuntimeException** makes it UNCHECKED. If it extended `Exception` instead, it would be CHECKED.
12. **In ThrowKeyword program**: `18 / 20` is integer division = 0, so `j == 0` is true and the custom exception is thrown.
13. **JVM behaviour**: if nobody handles the exception, the JVM's default handler prints the stack trace and terminates the thread. If that is the main thread, the program ends.
14. **try needs company**: a `try` must be followed by at least one `catch` or a `finally` (or be a try-with-resources).
15. `throw new RuntimeException(e)` in my code is **exception chaining**: it wraps the original exception `e` as the "cause" of the new one.

---

## 1. WHAT IS AN EXCEPTION?
- An **exception** is an unwanted event during program execution that disrupts the normal flow.
- When it occurs, Java creates an **exception object** and **throws** it. If nobody catches it, the program stops at that exact line and the remaining statements are skipped.
- Exception handling = catching the exception so the program can recover or end gracefully.

| Problem type | When | Handled by |
|---|---|---|
| Compile-time error | Before running (syntax, type mismatch) | Fix the code |
| Runtime exception | While running (divide by 0, null, file missing) | try-catch / throws |
| Logical error | Program runs, output is wrong (see @Override, Topic 6) | Testing, debugging |

Real examples: dividing by zero, reading a file that doesn't exist, accessing an array index that doesn't exist, calling a method on null, no network.

### Why handle it?
- Without handling: the program crashes at the error line and the rest never runs.
- With handling: the program shows a friendly message and continues.

## 2. try-catch-finally

### Syntax
```java
try {
    // risky (critical) code
} catch (ExceptionType1 e) {
    // runs only if ExceptionType1 occurs
} catch (ExceptionType2 e) {
    // runs only if ExceptionType2 occurs
} finally {
    // runs whether exception occurs or not
}
```

| Block | Purpose | Rules |
|---|---|---|
| try | Holds code that may throw an exception | Needs catch or finally |
| catch | Handles a specific exception | Runs ONLY if that exception occurs. Can have many |
| finally | Cleanup code (close file, DB, release lock) | Optional. Runs in both cases |

### Flow
1. Statements in `try` run one by one.
2. If an exception occurs on a line, the REST of the try block is SKIPPED and control jumps to the matching catch.
3. After the catch, `finally` runs.
4. Then the program continues with the statements after the whole try-catch-finally.
5. If no exception: catch is skipped, finally still runs.
6. If no catch matches: finally still runs, then the exception goes to the caller (propagates).

Put only the risky statements inside try. Normal statements are allowed, but if the exception occurs before them they will be skipped.

### Program 1: basic try-catch
```java
package exceptions;

public class Arithmetic {
    public static void main(String[] args) {
        int i = 0;
        int j = 0;
        try {
            j = 18 / i;            // throws ArithmeticException: / by zero
        } catch (Exception e) {
            System.out.println("Exception Occur");   // handled here
        }
        System.out.println("Program continues");
        // Output:
        // Exception Occur
        // Program continues
    }
}
```
Without the try-catch, the program would crash at `18 / i` with `Exception in thread "main" java.lang.ArithmeticException: / by zero`.

### Multiple catch blocks
- One try can have many catch blocks. Only ONE matching catch runs.
- ORDER: child (specific) first, parent (general) last.
```java
try {
    // code
} catch (ArithmeticException e) {      // most specific
    ...
} catch (RuntimeException e) {         // parent of ArithmeticException
    ...
} catch (Exception e) {                // most general
    ...
}
```
If `catch (Exception e)` came first, the later ones could never run, so the compiler gives an error.

### Multi-catch (Java 7+)
Handle different exceptions the same way in one block:
```java
catch (ArithmeticException | NullPointerException e) {
    System.out.println("Problem: " + e);
}
```
The types must NOT be parent-child of each other.

## 3. FINALLY BLOCK

- Runs ALWAYS: after try (no exception), after a matching catch, or even if the exception is not caught.
- Runs even if try or catch has a `return`.
- Does NOT run only if: `System.exit(0)` is called, JVM crashes, or the thread dies / loops forever.
- Purpose: **cleanup of resources** that must be released no matter what.

### Real-world examples of finally

**1. Database connection (release the connection)**
```java
import java.sql.*;

Connection con = null;
try {
    con = DriverManager.getConnection(url, user, password);
    // run queries
} catch (SQLException e) {
    System.out.println("DB error: " + e.getMessage());
} finally {
    try {
        if (con != null) con.close();   // ALWAYS close, else connections leak and the DB runs out
    } catch (SQLException e) { }
}
```

**2. File reading (close the file)**
```java
import java.io.*;

BufferedReader br = null;
try {
    br = new BufferedReader(new FileReader("data.txt"));
    System.out.println(br.readLine());
} catch (IOException e) {
    System.out.println("File problem: " + e.getMessage());
} finally {
    try {
        if (br != null) br.close();
    } catch (IOException e) {
        System.out.println("Could not close file");
    }
}
```

**3. Lock release in multi-threading (very common in interviews)**
```java
import java.util.concurrent.locks.ReentrantLock;

ReentrantLock lock = new ReentrantLock();
lock.lock();
try {
    // update shared data (bank balance, inventory)
} finally {
    lock.unlock();     // if this is skipped, other threads wait forever (deadlock)
}
```

**4. Other real cases**
- ATM / payment: close the transaction, show "Thank you" screen whether the payment passed or failed.
- Network: close the socket after a request, success or failure.
- Logging: write "operation finished" in the log in every case.
- Temporary files: delete the temp file after processing.

### Modern alternative: try-with-resources (Java 7+)
Any resource that implements `AutoCloseable` (files, connections, streams) is closed automatically. No finally needed.
```java
try (BufferedReader br = new BufferedReader(new FileReader("data.txt"))) {
    System.out.println(br.readLine());
} catch (IOException e) {
    System.out.println("File problem: " + e.getMessage());
}
// br is closed automatically here
```

### Program 2: multiple catch + finally (my code)
```java
package exceptions;

public class Arithmetic {
    public static void main(String[] args) {
        int i = 18;
        int j = 0;
        try {
            int ans = i / j;                      // ArithmeticException
            System.out.println(ans);
        } catch (ArithmeticException e) {
            throw new ArithmeticException("Denominator is 0:-> we cant divide by 0");
        } catch (RuntimeException e) {
            throw new RuntimeException(e);
        } catch (Exception e) {
            System.out.println("Exception Occur");
        } finally {
            System.out.println(i);                // runs every time
        }
    }
}
```
**What actually happens:**
1. `i / j` throws ArithmeticException, so the first catch runs.
2. The first catch THROWS a new ArithmeticException. The other two catch blocks do NOT catch it (they only guard the try block, not each other).
3. `finally` runs and prints `18`.
4. The new exception leaves main, and the JVM crashes the program with a stack trace:
```
18
Exception in thread "main" java.lang.ArithmeticException: Denominator is 0:-> we cant divide by 0
    at exceptions.Arithmetic.main(Arithmetic.java:..)
```
The 2nd and 3rd catch blocks never run here.

**Version that handles the exception (catch and print instead of re-throwing):**
```java
try {
    int ans = i / j;
    System.out.println(ans);
} catch (ArithmeticException e) {
    System.out.println("Denominator is 0: we can't divide by 0");
} catch (RuntimeException e) {
    System.out.println("Some runtime problem: " + e);
} catch (Exception e) {
    System.out.println("Exception Occur");
} finally {
    System.out.println(i);
}
// Output:
// Denominator is 0: we can't divide by 0
// 18
```

### Useful methods of an exception object
| Method | Gives |
|---|---|
| `e.getMessage()` | Only the message: `/ by zero` |
| `e.toString()` or `println(e)` | Class name + message: `java.lang.ArithmeticException: / by zero` |
| `e.printStackTrace()` | Full details with line numbers (best for debugging) |
| `e.getCause()` | The original exception when chained |

## 4. EXCEPTION HIERARCHY (from top to bottom)

```
java.lang.Object
 └── java.lang.Throwable                      (root of everything that can be thrown)
      │
      ├── Error                                (UNCHECKED, serious, not meant to be handled)
      │    ├── VirtualMachineError
      │    │    ├── OutOfMemoryError           (heap full)
      │    │    ├── StackOverflowError         (infinite recursion)
      │    │    └── InternalError
      │    ├── AssertionError
      │    ├── LinkageError                    (e.g. NoClassDefFoundError)
      │    ├── IOError
      │    └── ThreadDeath                     (deprecated)
      │
      └── Exception                            (CHECKED, we should handle)
           ├── IOException
           │    ├── FileNotFoundException
           │    └── EOFException
           ├── SQLException
           ├── ClassNotFoundException
           ├── InterruptedException
           │
           └── RuntimeException                (UNCHECKED)
                ├── ArithmeticException
                ├── NullPointerException
                ├── ClassCastException
                ├── IllegalArgumentException
                │    └── NumberFormatException
                ├── IllegalStateException
                └── IndexOutOfBoundsException
                     ├── ArrayIndexOutOfBoundsException
                     └── StringIndexOutOfBoundsException
```

### Error vs Exception
| | Error | Exception |
|---|---|---|
| Cause | JVM / system problem (memory, stack) | Program or environment problem (file, input, null) |
| Recoverable? | Usually NO | Usually YES |
| Should we catch it? | No (technically possible, not advised) | Yes |
| Examples | OutOfMemoryError, StackOverflowError | IOException, ArithmeticException |

### Checked vs Unchecked
| | Checked | Unchecked |
|---|---|---|
| Which classes | Exception and its children EXCEPT RuntimeException | RuntimeException, Error and their children |
| Checked by | Compiler at COMPILE time | Not checked by the compiler, occurs at RUNTIME |
| Must handle or declare? | YES (try-catch or throws) | No (optional) |
| Usually caused by | External things: file, network, database | Programming mistakes: null, wrong index, divide by 0 |
| Examples | IOException, SQLException, FileNotFoundException | ArithmeticException, NullPointerException, ArrayIndexOutOfBoundsException |

### Common runtime exceptions and triggers
| Exception | Example |
|---|---|
| ArithmeticException | `10 / 0` |
| NullPointerException | `String s = null; s.length();` |
| ArrayIndexOutOfBoundsException | `int[] a = new int[3]; a[3] = 1;` |
| NumberFormatException | `Integer.parseInt("abc")` |
| ClassCastException | `(B3) new A3()` (from Topic 5) |
| StackOverflowError | method calling itself forever |

## 5. THROW KEYWORD (CUSTOM EXCEPTIONS)

- `throw` is used inside a method/block to explicitly THROW one exception object.
- Syntax: `throw new ExceptionType("message");`
- Used for business rules: e.g. "age < 18", "balance too low", "result is 0".

### Creating a custom exception
1. Create a class that extends `Exception` (checked) or `RuntimeException` (unchecked).
2. Add a constructor that passes the message to `super(message)`.

```java
package exceptions;

class MyException extends RuntimeException {      // unchecked custom exception
    public MyException(String s) {
        super(s);                                  // passes message to the parent
    }
}

public class ThrowKeyword {
    public static void main(String[] args) {
        int i = 20;
        int j = 0;
        try {
            j = 18 / i;                            // 18 / 20 = 0 (integer division)
            if (j == 0) throw new MyException("Dont want to print 0");
        } catch (MyException e) {
            System.out.println("Exception: " + e);
        }
        // Output: Exception: exceptions.MyException: Dont want to print 0
    }
}
```
- Because MyException extends RuntimeException, no `throws` is needed. If it extended `Exception`, it would be checked and would need catch or throws.

## 6. THROWS KEYWORD

### Meaning
- `throws` is written in the METHOD SIGNATURE. It says: "I will NOT handle this exception. I am only WARNING that it may occur. Whoever calls me must handle it."
- It passes the responsibility to the CALLER.
- Required for CHECKED exceptions (if the method doesn't catch them). Optional for unchecked.

### Analogy
A junior employee (method) faces a problem. Instead of solving it, they report it to their manager (caller). If the manager doesn't solve it either, it goes up to the CEO (main). If even the CEO doesn't solve it, the company (JVM) shuts down the project.

### Example 1: a bank withdrawal with a custom checked exception
```java
package exceptions;

class InsufficientBalanceException extends Exception {     // CHECKED (extends Exception)
    public InsufficientBalanceException(String msg) {
        super(msg);
    }
}

class BankAccount {
    private double balance;

    BankAccount(double balance) {
        this.balance = balance;
    }

    // This method does NOT handle the problem. It declares it with throws.
    public void withdraw(double amount) throws InsufficientBalanceException {
        if (amount > balance) {
            throw new InsufficientBalanceException("Balance " + balance + " is less than " + amount);
        }
        balance -= amount;
        System.out.println("Withdrawn: " + amount + ", Remaining: " + balance);
    }
}

public class ThrowsKeyword {
    public static void main(String[] args) {
        BankAccount acc = new BankAccount(5000);
        try {
            acc.withdraw(2000);
            acc.withdraw(4000);                      // fails: balance is only 3000
        } catch (InsufficientBalanceException e) {   // the CALLER handles it
            System.out.println("Transaction failed: " + e.getMessage());
        }
        System.out.println("Program continues...");
    }
}
// Output:
// Withdrawn: 2000.0, Remaining: 3000.0
// Transaction failed: Balance 3000.0 is less than 4000.0
// Program continues...
```
- `withdraw` uses BOTH keywords: `throw` to create the exception, `throws` to warn the caller.
- If `main` calls `acc.withdraw(...)` without try-catch and without its own `throws`, it is a COMPILE ERROR: "unreported exception InsufficientBalanceException; must be caught or declared to be thrown".

### Example 2: exception passed up through many methods
```java
package exceptions;

public class ThrowsChain {
    static void level3() throws Exception {
        throw new Exception("problem in level3");
    }
    static void level2() throws Exception {
        level3();                     // not handled, passed up
    }
    static void level1() {
        try {
            level2();
        } catch (Exception e) {       // finally handled here
            System.out.println("Handled in level1: " + e.getMessage());
        }
    }
    public static void main(String[] args) {
        level1();
        // Output: Handled in level1: problem in level3
    }
}
```
If nobody handles it, even `main` can declare `throws`:
```java
public static void main(String[] args) throws Exception {
    level2();                          // nobody handles it
}
// JVM default handler prints the stack trace and stops the program:
// Exception in thread "main" java.lang.Exception: problem in level3
//     at exceptions.ThrowsChain.level3(...)
//     at exceptions.ThrowsChain.level2(...)
//     at exceptions.ThrowsChain.main(...)
```
This chain of passing the exception upward is called **exception propagation**. The stack trace shows the path it travelled.

### throw vs throws
| | throw | throws |
|---|---|---|
| Purpose | Actually THROWS an exception object | DECLARES that a method may throw |
| Where | Inside a method body | In the method signature |
| Followed by | An object: `throw new X("msg")` | Class name(s): `throws X, Y` |
| Number | One exception at a time | Many, comma-separated |
| Checked exception | Needs throws or catch | Required if not handled |

### Rule for overriding methods with throws
A child's overriding method cannot throw a NEW or BROADER checked exception than the parent's method. It may throw the same, a narrower one, or none.

### final vs finally vs finalize
| | final | finally | finalize() |
|---|---|---|---|
| What | Keyword for constant / no override / no inherit | Block in exception handling | Method of Object called by GC before deleting an object |
| Status | Active | Active | Deprecated, do not use |

---

## 7. INTERVIEW Q&A

### Basic
**Q1. What is an exception?**
An unwanted event at runtime that disrupts the normal flow. Java creates an exception object and throws it. If not handled, the program stops at that point.

**Q2. Difference between Error and Exception?**
Errors are serious JVM/system problems (OutOfMemoryError, StackOverflowError) that we should not handle. Exceptions are problems we can handle and recover from.

**Q3. What is the root class of the exception hierarchy?**
`java.lang.Throwable`. Its two children are `Error` and `Exception`.

**Q4. What are checked and unchecked exceptions?**
Checked exceptions are checked by the compiler and MUST be handled or declared (IOException, SQLException). Unchecked exceptions (RuntimeException and its children, and Errors) are not checked at compile time (NullPointerException, ArithmeticException).

**Q5. Why is exception handling used?**
To stop the program from crashing, to separate error-handling code from normal code, and to give meaningful messages to the user.

**Q6. What are try, catch and finally?**
try holds risky code, catch handles a particular exception, finally holds cleanup code that always runs.

**Q7. Can we have a try block without catch?**
Yes, if it has a finally block (`try-finally`), or if it's a try-with-resources. A try alone is a compile error.

**Q8. Can we have multiple catch blocks for one try?**
Yes. Only the first matching one runs.

**Q9. Does the catch block always run?**
No, only when a matching exception occurs in the try.

**Q10. Name five common exceptions.**
ArithmeticException, NullPointerException, ArrayIndexOutOfBoundsException, NumberFormatException, ClassCastException, IOException.

### Intermediate
**Q11. In what order should catch blocks be written?**
Child (specific) first, then parent (general). Otherwise, a compile error "exception has already been caught".

**Q12. What is the use of the finally block? Give real-world uses.**
Cleanup that must happen always: closing DB connections, files, sockets, releasing locks, deleting temp files.

**Q13. Does finally run if there is a return in try?**
Yes. finally runs before the method actually returns.

**Q14. When does finally NOT run?**
`System.exit()`, JVM crash, power failure, or the thread being killed / stuck in an infinite loop before reaching it.

**Q15. Difference between throw and throws?**
`throw` actually throws an exception object inside a method. `throws` declares in the method signature that the method may throw a checked exception, passing responsibility to the caller.

**Q16. What is a custom (user-defined) exception? How do you create one?**
An exception class made by us for business rules. Extend `Exception` (checked) or `RuntimeException` (unchecked) and call `super(message)` in the constructor.

**Q17. When would you make a custom exception checked vs unchecked?**
Checked if the caller can reasonably recover and must be forced to think about it (InsufficientBalanceException). Unchecked for programming errors (invalid argument).

**Q18. What is exception propagation?**
An uncaught exception moves up the call stack from the method where it occurred to its caller, then to that caller's caller, until someone catches it or it reaches the JVM. Unchecked exceptions propagate automatically. Checked ones need `throws`.

**Q19. What happens if nobody handles an exception?**
The JVM's default exception handler prints the stack trace and terminates the thread. If it's the main thread, the program ends.

**Q20. What is try-with-resources?**
A try that declares resources in parentheses (`try (FileReader fr = ...)`). Any `AutoCloseable` resource is closed automatically, even if an exception occurs. It replaces the manual finally cleanup.

**Q21. What is multi-catch?**
`catch (A | B e)` handles several unrelated exceptions with one block (Java 7+). The types can't be parent and child.

**Q22. Can we catch an Error?**
Technically yes (`catch (Throwable t)`), but it is not recommended because Errors like OutOfMemoryError are not recoverable.

**Q23. What is exception chaining?**
Wrapping a lower-level exception inside a new one: `throw new RuntimeException("msg", e)`. The original is available with `getCause()`.

**Q24. Difference between `e.getMessage()`, `e.toString()` and `e.printStackTrace()`?**
getMessage gives only the message. toString gives class name + message. printStackTrace prints the full trace with line numbers.

**Q25. Can a try block be inside another try block?**
Yes, that's a nested try. An inner exception not handled by the inner catch goes to the outer catch.

### Tricky / Output-based
**Q26. What is the output?**
```java
try {
    System.out.println("A");
    int x = 5 / 0;
    System.out.println("B");
} catch (ArithmeticException e) {
    System.out.println("C");
} finally {
    System.out.println("D");
}
System.out.println("E");
```
A, C, D, E (each on a new line). "B" is skipped because the exception jumps to the catch.

**Q27. What is printed?**
```java
static int m() {
    try { return 1; }
    finally { System.out.println("F"); }
}
System.out.println(m());
```
F, then 1. finally runs before the method returns, and the value 1 was already decided.

**Q28. What does this return?**
```java
static int m() {
    try { return 1; }
    finally { return 2; }
}
```
2. A return in finally overrides the try's return (and even swallows exceptions). Bad practice.

**Q29. Will this compile?**
```java
try { int x = 5 / 0; }
catch (Exception e) { }
catch (ArithmeticException e) { }
```
No. The second catch is unreachable: "exception ArithmeticException has already been caught".

**Q30. Will this compile?**
```java
void read() { throw new IOException("x"); }
```
No. IOException is checked, so we need `throws IOException` or a try-catch. `throw new RuntimeException("x")` would compile without either.

**Q31. Will this compile?**
```java
try { int a = 1; } catch (IOException e) { }
```
No. "exception IOException is never thrown in the body of the try". (`catch (Exception e)` would compile.)

**Q32. What happens if an exception is thrown inside a catch block?**
It is NOT caught by the sibling catch blocks. The finally block runs, then the exception propagates to the caller.

**Q33. What is the output?**
```java
int[] a = new int[3];
a[3] = 10;
```
`ArrayIndexOutOfBoundsException: Index 3 out of bounds for length 3`. Valid indexes are 0 to 2.

**Q34. What is the output of `Integer.parseInt("abc")`?**
`NumberFormatException: For input string: "abc"`.

**Q35. Parent has `void show() throws IOException`. Can the child override it with `throws Exception`?**
No. A broader checked exception is a compile error. The child may throw IOException, FileNotFoundException, no exception, or any unchecked exception.

**Q36. How can StackOverflowError happen?**
Infinite (or very deep) recursion, e.g. a method calling itself without a base case. The call stack fills up.

**Q37. Is the `throws` clause needed for unchecked exceptions?**
No, it is optional. The compiler doesn't force anyone to handle them.

**Q38. Can a finally block exist without a catch?**
Yes: `try { } finally { }`. The exception (if any) continues to propagate after finally runs.

**Q39. Why did the output show `18` before the exception message in Program 2?**
Because finally runs before the exception leaves the method. The stack trace is printed by the JVM after that.

---
## QUICK REVISION
- Exception = runtime event that breaks normal flow. Uncaught, it stops the program at that line
- Hierarchy: Object > Throwable > (Error | Exception). RuntimeException is under Exception
- Checked = Exception (minus RuntimeException) subclasses: handle or declare, else compile error
- Unchecked = RuntimeException + Error: optional
- try needs catch or finally | catch order: child first, parent last
- finally runs always (except System.exit / JVM crash) | used for cleanup: DB, files, locks
- try-with-resources = auto-close, modern replacement for finally cleanup
- throw = throw one object now | throws = declare in signature, pass to the caller
- Custom exception: extends Exception (checked) or RuntimeException (unchecked) + super(message)
- Exception thrown in catch is NOT caught by sibling catches
- Not handled anywhere: JVM prints the stack trace and ends the thread
- Overriding: child can't throw broader checked exceptions than parent