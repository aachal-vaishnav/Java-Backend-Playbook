# TOPIC 8: USER INPUT AND OUTPUT IN JAVA
(System.out, System.in, BufferedReader, Scanner, Closing Resources, try-with-resources)

---

## ⚠️ CORRECTIONS / CLARIFICATIONS TO MY ORIGINAL NOTES
1. **System.out declaration**: `System` is a `final` class in `java.lang`. `out` is declared as `public static final PrintStream out`. So `out` is a static final variable that holds a `PrintStream` object, and `println()` is a method of that object.
2. **System.in**: `System.in` is `public static final InputStream in`. It reads raw BYTES from the keyboard. (My note said "InputStream have in object", meaning this.)
3. **BufferedReader constructor takes a `Reader`**, not "any reader object" loosely. `InputStreamReader` IS a Reader, so it can be passed. `InputStreamReader`'s constructor takes an `InputStream`, so we pass `System.in`.
4. **readLine() throws IOException**, which is a CHECKED exception (Topic 7). We must use try-catch or add `throws IOException` to the method. It returns `null` when there is no more input.
5. **"BufferedReader can read from anywhere but Scanner can't"** is not accurate. BOTH can read from keyboard, files and Strings. The real differences are speed, parsing convenience and thread-safety (section 5).
6. **Scanner is slower** because it uses regular expressions to parse tokens and has a smaller buffer (1024 chars vs 8192 for BufferedReader). Correct that it was introduced in Java 5 (1.5).
7. **Why close resources**: an unclosed resource leaks memory, file handles, network sockets or DB connections, and can lock a file so other programs can't use it. It is not a compile-time rule, but it is essential good practice. (Data is not "over-fetched", the leak is of the resource itself.)
8. **try-with-resources code in my note has no catch**: `readLine()` throws IOException, and `close()` also may throw IOException. So either add a catch, or the enclosing method must declare `throws IOException`.
9. **Closing System.in**: closing a BufferedReader/Scanner that wraps `System.in` also closes `System.in` itself, so it can NEVER be read again in that program. Careful with this in real projects.
10. **Chain of types**: `BufferedReader extends Reader`. `Reader` is an abstract class that implements `Readable` and `Closeable`. `Closeable` extends `AutoCloseable`. Only classes that implement `AutoCloseable` can be used in try-with-resources.
11. **finally without catch** is allowed (`try { } finally { }`), as my note said. Correct.

---

## 1. OUTPUT: System.out.println()

### What each part is
```
System . out . println("Hello");
  |      |       |
  |      |       +-- method of the PrintStream class
  |      +---------- static final variable (object) of type PrintStream
  +----------------- final class in java.lang (auto-imported)
```
| Part | Type | Details |
|---|---|---|
| System | final class (java.lang) | Cannot be extended. Cannot be instantiated (private constructor) |
| out | `public static final PrintStream` | Connected to the console (standard output) |
| println() | Instance method of PrintStream | Prints and moves to a new line. Overloaded for int, String, char, double, Object... |

- static, so we use it as `System.out` without creating a System object.
- final, so the variable cannot be reassigned by us.

### Output methods
| Method | What it does |
|---|---|
| print(x) | Prints x, stays on the same line |
| println(x) | Prints x, then a new line |
| printf("%d", x) | Formatted output (C style) |
| System.err.println() | Prints to the error stream (shown in red in many IDEs) |

```java
System.out.printf("Name: %s, Age: %d, Marks: %.2f%n", "Aachal", 22, 88.456);
// Output: Name: Aachal, Age: 22, Marks: 88.46
```
Common format specifiers: %d int, %f decimal, %s String, %c char, %n new line.

## 2. INPUT: HOW DATA FLOWS FROM THE KEYBOARD
```
Keyboard -> System.in (InputStream, raw bytes)
         -> InputStreamReader (bridge: bytes -> characters)
         -> BufferedReader (adds a buffer, reads a whole LINE as a String)
         -> Integer.parseInt() (String -> int)
```
| Class | Role | Constructor needs |
|---|---|---|
| System.in | Raw byte stream from the keyboard | (already an object, `InputStream`) |
| InputStreamReader | Converts bytes to characters | an `InputStream` -> `System.in` |
| BufferedReader | Reads text efficiently, whole lines | a `Reader` -> the InputStreamReader |

Why so many layers? Each class does ONE job (a design idea called decorating/wrapping). The buffer reads a chunk at once instead of one character at a time, so it is faster.

## 3. BufferedReader

### Program
```java
package userinput;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class BufferedReaderDemo {
    public static void main(String[] args) throws IOException {   // readLine() throws a checked exception
        BufferedReader bf = new BufferedReader(new InputStreamReader(System.in));

        System.out.print("Enter a number: ");
        int n = Integer.parseInt(bf.readLine());   // readLine() gives a String, so parse it
        System.out.println("You entered: " + n);

        bf.close();                                // our responsibility
        // Input: 5    Output: You entered: 5
    }
}
```
- `readLine()` ALWAYS returns a String. Convert with `Integer.parseInt()`, `Double.parseDouble()`, etc.
- If the user types text like "abc", `Integer.parseInt` throws `NumberFormatException` (unchecked).
- To read many numbers on one line (for example `5 10 15`), split the string:
```java
String[] parts = bf.readLine().split(" ");
int a = Integer.parseInt(parts[0]);
```
- Reading from a FILE only needs a different object in the same wrapper:
```java
BufferedReader fileReader = new BufferedReader(new FileReader("data.txt"));
```

## 4. Scanner (Java 5+)
Easier: it parses numbers and words for you. No manual `parseInt`. Package: `java.util.Scanner`.

### Program
```java
package userinput;

import java.util.Scanner;

public class ScannerDemo {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter age: ");
        int age = sc.nextInt();
        sc.nextLine();                       // consume the leftover Enter (see pitfall below)

        System.out.print("Enter name: ");
        String name = sc.nextLine();

        System.out.print("Enter marks: ");
        double marks = sc.nextDouble();

        System.out.println(name + " " + age + " " + marks);
        sc.close();
        // Input: 22, Aachal, 88.5    Output: Aachal 22 88.5
    }
}
```

### Scanner methods
| Method | Reads |
|---|---|
| nextInt() | int |
| nextLong() / nextDouble() / nextBoolean() | long / double / boolean |
| next() | One word (stops at space) |
| nextLine() | The whole line (including spaces) |
| hasNext() / hasNextInt() | true if more input / an int is available (used in loops) |

- Scanner does NOT throw a checked exception. Wrong type throws `InputMismatchException` (unchecked).
- A Scanner can also read from a File or a String: `new Scanner(new File("a.txt"))`, `new Scanner("10 20")`.

### Famous Scanner pitfall (nextInt then nextLine)
```java
int n = sc.nextInt();        // user types 5 and presses Enter
String s = sc.nextLine();    // returns "" immediately!
```
`nextInt()` reads only `5`. The Enter (newline) stays in the buffer, and `nextLine()` reads the rest of THAT line, which is empty. Fix: add an extra `sc.nextLine();` after `nextInt()`.

## 5. BufferedReader vs Scanner
| | BufferedReader | Scanner |
|---|---|---|
| Package | java.io | java.util |
| Introduced | Java 1.1 | Java 5 (1.5) |
| Reads | Text only, whole lines (String) | Tokens (int, double, word) and lines |
| Parsing | Manual (parseInt, split) | Built-in (nextInt, nextDouble) |
| Speed | Faster (8192-char buffer, no regex) | Slower (1024-char buffer, uses regex) |
| Exceptions | IOException (checked), must handle | InputMismatchException (unchecked) |
| Thread-safe | Yes (synchronized) | No |
| Best for | Large input, competitive programming, files | Small programs, beginners, mixed types |

Both can read from keyboard, files and strings, by changing the source object.

## 6. WHY CLOSE RESOURCES?
A **resource** = anything that opens a connection outside the program's memory: keyboard/file streams, Scanner, BufferedReader, database connections, network sockets.
- If not closed: memory and file handles leak, the OS may run out of them, a file may stay locked, buffered data may not be written, and connections pile up until the database refuses new ones.
- Closing is not compulsory for the compiler, but it is a **must-do good practice**.
- Close with `resource.close()`.

### Way 1: try-finally (old way)
```java
BufferedReader bf = null;
try {
    bf = new BufferedReader(new InputStreamReader(System.in));
    int n = Integer.parseInt(bf.readLine());
    System.out.println(n);
} catch (IOException e) {
    System.out.println("Input problem: " + e.getMessage());
} finally {
    try {
        if (bf != null) bf.close();     // runs even if an exception occurred
    } catch (IOException e) { }
}
```
- `finally` is allowed with just `try` (no catch needed), but the code is long and easy to get wrong.

### Way 2: try-with-resources (Java 7+, recommended)
```java
package userinput;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class TryWithResources {
    public static void main(String[] args) {
        try (BufferedReader bf = new BufferedReader(new InputStreamReader(System.in))) {
            int n = Integer.parseInt(bf.readLine());
            System.out.println(n);
        } catch (IOException e) {                     // readLine() and close() may throw this
            System.out.println("Input problem: " + e.getMessage());
        }
        // bf is closed automatically here, no finally needed
    }
}
```
Without a catch, the method must declare `throws IOException` (my original note's snippet worked only that way).

### How it works
- The resource is declared in the parentheses after `try`.
- When the try block ends (normally OR by an exception), the resource is closed AUTOMATICALLY.
- It works because the class implements `AutoCloseable`:
```
AutoCloseable  (method: close())
   ^
Closeable      (extends AutoCloseable, close() throws IOException)
   ^
Reader (abstract class, also implements Readable)
   ^
BufferedReader
```
- Scanner also implements `Closeable`, so it works too: `try (Scanner sc = new Scanner(System.in)) { ... }`.

### Rules
- **Multiple resources**: separate with `;`. They close in REVERSE order (last opened, first closed).
```java
try (FileReader fr = new FileReader("a.txt");
     BufferedReader br = new BufferedReader(fr)) {
    System.out.println(br.readLine());
}
// br closes first, then fr
```
- The resource variable is implicitly `final`. You cannot reassign it inside the block.
- Java 9+: an existing effectively-final variable can be used: `try (bf) { ... }`.
- catch and finally are optional after try-with-resources. If present, they run AFTER the resource has been closed.
- If both the try body and close() throw exceptions, the body's exception is thrown and the close exception is attached as a **suppressed exception** (`e.getSuppressed()`).
- You can create your own resource by implementing `AutoCloseable` and overriding `close()`.

### Way 1 vs Way 2
| | try-finally | try-with-resources |
|---|---|---|
| Closing | Manual, in finally | Automatic |
| Code length | Long, nested try-catch | Short, clean |
| Risk of forgetting to close | High | None |
| Java version | Any | 7+ |
| Handles close() exception | Awkward | Handled with suppressed exceptions |

### Caution: System.in
Closing a BufferedReader or Scanner wrapping `System.in` closes `System.in` for the rest of the program. Any later attempt to read gives an error (`NoSuchElementException` for Scanner, or `IOException: Stream closed` for BufferedReader). So in a small program that reads keyboard input in several places, create ONE reader and close it only at the very end.

---

## 7. INTERVIEW Q&A

### Basic
**Q1. Explain `System.out.println()`.**
`System` is a final class in java.lang, `out` is a static final `PrintStream` object inside it, and `println()` is a method of PrintStream that prints and moves to a new line.

**Q2. Difference between print(), println() and printf()?**
print stays on the same line, println adds a new line, printf prints formatted text using specifiers like %d and %s.

**Q3. What is `System.in`?**
A static final `InputStream` connected to the keyboard (standard input). It reads raw bytes.

**Q4. How can you take input from the user in Java?**
Using `Scanner`, `BufferedReader` (with `InputStreamReader`), `Console`, or command-line arguments (`args` in main).

**Q5. Why do we wrap `System.in` in InputStreamReader and BufferedReader?**
System.in gives bytes. InputStreamReader converts bytes to characters. BufferedReader adds a buffer and lets us read a whole line with `readLine()`.

**Q6. What does `readLine()` return? What if there is no more input?**
A String. It returns `null` at the end of the input.

**Q7. Which package is Scanner in? BufferedReader?**
Scanner: `java.util`. BufferedReader: `java.io`.

**Q8. Why must we close resources?**
To release the memory, file handles, locks or connections they hold. Otherwise they leak and can crash a long-running program.

### Intermediate
**Q9. BufferedReader vs Scanner?**
BufferedReader is faster, reads Strings only, thread-safe, and throws a checked IOException. Scanner is slower (regex, smaller buffer), parses numbers directly, not thread-safe, and throws only unchecked exceptions.

**Q10. Why is Scanner slower than BufferedReader?**
It parses input using regular expressions and has a smaller internal buffer (1024 vs 8192 characters), so it does more work per token.

**Q11. Why does `readLine()` force us to handle an exception?**
It throws `IOException`, a checked exception, because reading can fail (stream closed, disk error). We must use try-catch or `throws`.

**Q12. What is try-with-resources? What is the advantage?**
A try that declares resources in parentheses. They are closed automatically when the block ends, even after an exception. It removes the need for a finally block and prevents forgetting to close.

**Q13. Which classes can be used in try-with-resources?**
Any class that implements `AutoCloseable` (or `Closeable`, which extends it): BufferedReader, Scanner, FileReader, Connection, streams.

**Q14. What is the relationship between Reader, Closeable and AutoCloseable?**
`Reader` implements `Closeable` (and `Readable`), and `Closeable` extends `AutoCloseable`. That is why every Reader works in try-with-resources.

**Q15. In what order are multiple resources closed?**
In REVERSE order of declaration (last opened, first closed).

**Q16. Can try-with-resources have catch and finally?**
Yes, both are optional. They run after the resource has been closed.

**Q17. Can we use finally without catch?**
Yes: `try { } finally { }`. The exception, if any, still propagates after finally runs.

**Q18. What is a suppressed exception?**
If the try body and the automatic `close()` both throw, the body's exception is thrown, and the `close()` exception is attached to it and available through `getSuppressed()`.

**Q19. Can we read from a file with BufferedReader?**
Yes. Just change the source: `new BufferedReader(new FileReader("data.txt"))`.

### Tricky
**Q20. What is wrong here?**
```java
int n = sc.nextInt();
String s = sc.nextLine();
```
`nextLine()` returns an empty string because nextInt() leaves the newline in the buffer. Add another `sc.nextLine()` after `nextInt()` to consume it.

**Q21. Will this compile?**
```java
public static void main(String[] args) {
    BufferedReader bf = new BufferedReader(new InputStreamReader(System.in));
    int n = Integer.parseInt(bf.readLine());
}
```
No. `readLine()` throws a checked IOException, which is neither caught nor declared. Add try-catch or `throws IOException`.

**Q22. What happens if we close a Scanner on System.in and then create another Scanner on System.in?**
The new one fails when reading (`NoSuchElementException`), because closing the first Scanner closed `System.in` itself.

**Q23. What happens if the user types "abc" for `Integer.parseInt(bf.readLine())`?**
`NumberFormatException: For input string: "abc"` (unchecked).

**Q24. What happens if the user types "abc" for `sc.nextInt()`?**
`InputMismatchException`. The bad token is NOT consumed, so a loop that retries without clearing it will loop forever. Call `sc.next()` to discard it.

**Q25. Can we reassign the resource variable inside a try-with-resources block?**
No, it is implicitly final.

**Q26. What is the output order here?**
```java
try (A a = new A(); B b = new B()) {
    System.out.println("body");
}
```
If A and B print in their constructors and close(): A opens, B opens, body, B closes, A closes (reverse order).

**Q27. Can we call `new System()`? Can we change `System.out`?**
No to `new System()`, the constructor is private. `out` is final, but `System.setOut(printStream)` can redirect it to a file (it uses native code, not plain reassignment).

**Q28. Does BufferedReader need closing if the program is about to end?**
The OS reclaims everything when the program ends, but in real applications (servers, long-running programs) not closing causes leaks. Always close as a habit.

---
## QUICK REVISION
- System (final class) . out (static final PrintStream) . println() (method)
- System.in = static final InputStream (bytes)
- Flow: System.in -> InputStreamReader -> BufferedReader -> readLine() (String) -> parseInt
- readLine() throws IOException (checked) and returns null at end of input
- Scanner (Java 5): nextInt(), nextLine(), next(), nextDouble(). Slower, easier, unchecked exceptions
- nextInt() then nextLine() pitfall: add an extra nextLine()
- BufferedReader = faster, thread-safe, String only | Scanner = easier, parses types
- Always close resources: leaks of memory, file handles, connections
- try-finally = manual close | try-with-resources = automatic close (Java 7+)
- Works for AutoCloseable: BufferedReader -> Reader -> Closeable -> AutoCloseable
- Multiple resources close in reverse order | resource variable is final
- Closing a reader on System.in closes System.in for the whole program