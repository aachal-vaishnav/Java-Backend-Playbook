# TOPIC 4: LOOPS IN JAVA
(while, do-while, for, nested loops, break, continue)

---

## ⚠️ CORRECTIONS / CLARIFICATIONS TO MY ORIGINAL NOTES
- "for loop is more efficient" is not accurate. All three loops have the same performance. The for loop is preferred because initialisation, condition and update sit in one line, so it is compact and harder to forget the update.
- "while: use when we don't know where to end in advance" is correct. More precisely: use it when the NUMBER of repetitions is unknown and depends on a condition (e.g. read input until the user types "exit").
- do-while needs a semicolon after the condition: `} while (i < 10);`
- do-while is an EXIT-controlled loop (condition checked after the body). while and for are ENTRY-controlled loops (condition checked before the body).
- `while(true){};` creates an infinite loop. It only stops with break, return or an exception. The `;` after the closing brace is an extra empty statement and is harmless.
- A loop needs 3 things: initialisation, condition, update. Forgetting the update is the most common cause of infinite loops.
- In my DoWhile program, output goes from -1 to 9 (11 lines), because the body runs first and the condition is checked after.

---

## 1. WHAT ARE LOOPS?
- Loops repeat a block of code again and again until a condition becomes false.
- If the condition is true, the body runs. When it becomes false, the loop ends.
- Use loops to avoid writing the same code many times.

| Loop | Condition checked | Minimum runs | Use when |
|---|---|---|---|
| while | Before body (entry-controlled) | 0 | Number of repetitions unknown |
| do-while | After body (exit-controlled) | 1 | Must run at least once |
| for | Before body (entry-controlled) | 0 | Number of repetitions known |

## 2. WHILE LOOP

### Syntax
```java
initialisation;
while (condition) {
    // body
    update;
}
```

### Flow
1. Check condition. If false, exit the loop.
2. If true, run the body.
3. Go back to step 1.

### Infinite loop
```java
while (true) {
    // runs forever, until break / return / exception
}
```

### Program
```java
package loops;

public class WhileLoop {
    public static void main(String[] args) {
        int i = 10;
        while (i > 0) {
            System.out.print(i + " ");
            i--;
        }
        System.out.println();
        // Output: 10 9 8 7 6 5 4 3 2 1

        i = 1;
        while (i <= 10) {
            System.out.print(i + " ");
            int j = 1;
            while (j <= 5) {
                System.out.print(j + " ");
                j++;
            }
            System.out.println();
            i++;
        }
        // Output (10 lines):
        // 1 1 2 3 4 5
        // 2 1 2 3 4 5
        // ...
        // 10 1 2 3 4 5
    }
}
```
- The first loop counts down from 10 to 1.
- The second is a NESTED loop: for each value of i, the inner loop prints 1 to 5. (Total inner runs: 10 x 5 = 50.)
- `int j = 1;` is declared inside the outer loop, so it resets to 1 every time. That is why every line prints 1 to 5.

## 3. DO-WHILE LOOP

### Syntax
```java
do {
    // body
    update;
} while (condition);   // semicolon is required
```

### Flow
1. Run the body once (no condition check).
2. Check condition. If true, repeat. If false, exit.

### Program
```java
package loops;

public class DoWhile {
    public static void main(String[] args) {
        int i = -1;
        do {
            System.out.println(i);
            i++;
        } while (i < 10);
        // Output: -1, 0, 1, 2 ... 9 (each on a new line, 11 lines)
    }
}
```

### while vs do-while (condition false from the start)
```java
int x = 20;

while (x < 10) { System.out.println("while"); }       // prints nothing

do { System.out.println("do-while"); } while (x < 10); // prints "do-while" once
```
- Real use cases: menu-driven programs, "try again?" prompts, input validation.

## 4. FOR LOOP

### Syntax
```java
for (initialisation; condition; update) {
    // body
}
```

### Flow
1. Initialisation runs ONCE at the start.
2. Condition is checked. If false, exit.
3. Body runs.
4. Update runs.
5. Go back to step 2.

### Program
```java
package loops;

public class ForLoop {
    public static void main(String[] args) {
        for (int i = 0; i < 10; i++) {
            for (int j = 10; j >= 0; j--) {
                System.out.print(j + " ");
            }
            System.out.println(i);
        }
        // Output (10 lines):
        // 10 9 8 7 6 5 4 3 2 1 0 0
        // 10 9 8 7 6 5 4 3 2 1 0 1
        // ...
        // 10 9 8 7 6 5 4 3 2 1 0 9
    }
}
```
- Outer loop runs 10 times (i = 0 to 9).
- Inner loop runs 11 times (j = 10 down to 0) for each outer run.
- After the inner loop finishes, `println(i)` prints the outer counter and moves to the next line.
- Total inner runs: 10 x 11 = 110.

### Useful points
- Variables declared in the for header (like `int i`) exist only inside the loop.
- Any of the 3 parts can be left empty. `for (;;) { }` is an infinite loop.
- Multiple variables are allowed: `for (int i = 0, j = 10; i < j; i++, j--)`.
- i++ and ++i give the same result in the update part.

## 5. WHICH LOOP TO USE?
| Situation | Best loop |
|---|---|
| Fixed count (print 1 to 100) | for |
| Unknown count (read until "exit") | while |
| Must run at least once (menu, retry) | do-while |
| Traverse array or collection | for-each (covered later) |

## 6. BREAK AND CONTINUE
| Keyword | What it does |
|---|---|
| break | Exits the loop immediately |
| continue | Skips the rest of the current iteration and goes to the next one |

```java
for (int i = 1; i <= 5; i++) {
    if (i == 3) continue;   // skip 3
    if (i == 5) break;      // stop at 5
    System.out.print(i + " ");
}
// Output: 1 2 4
```
- In nested loops, break and continue affect only the INNER (nearest) loop.
- To exit an outer loop, use a label:
```java
outer:
for (int i = 0; i < 3; i++) {
    for (int j = 0; j < 3; j++) {
        if (j == 2) break outer;
        System.out.print(i + "" + j + " ");
    }
}
// Output: 00 01
```
- In a for loop, continue jumps to the update step. In a while loop, continue jumps to the condition. Be careful that the update is not skipped, or you get an infinite loop.

## 7. COMMON MISTAKES
- Forgetting the update: `while (i < 10) { ... }` without `i++` = infinite loop.
- Semicolon after for/while: `for (int i = 0; i < 5; i++);` = empty body, the next block runs only once.
- Off-by-one errors: `<` vs `<=`. `i < 10` runs 10 times from 0; `i <= 10` runs 11 times.
- Using `=` instead of `==` in the condition.
- Missing `;` after do-while.

---

## 8. INTERVIEW Q&A

### Basic
**Q1. What is a loop? Name the types in Java.**
A loop repeats a block of code while a condition is true. Types: while, do-while, for, and for-each (enhanced for).

**Q2. Difference between while and do-while?**
while checks the condition BEFORE the body, so it may run 0 times. do-while checks AFTER the body, so it runs at least once.

**Q3. Write the syntax of a for loop. What are its 3 parts?**
`for (init; condition; update) { body }`. Init runs once, condition is checked before each iteration, update runs after each iteration.

**Q4. When to use for vs while?**
for when the number of iterations is known. while when it depends on a condition not known in advance.

**Q5. What is an entry-controlled and exit-controlled loop?**
Entry-controlled checks the condition before running the body (while, for). Exit-controlled checks it after (do-while).

**Q6. What is an infinite loop? How do you write one?**
A loop whose condition never becomes false. Examples: `while (true) { }` and `for (;;) { }`. Stopped by break, return or an exception.

**Q7. What are break and continue?**
break exits the loop completely. continue skips the current iteration and moves to the next one.

### Intermediate
**Q8. What is a nested loop? How many times does the inner body run?**
A loop inside another loop. Inner body runs (outer count x inner count) times. For example 10 x 5 = 50.

**Q9. Can any of the parts of a for loop be omitted?**
Yes. Any or all can be empty, but the semicolons must stay. `for (;;)` is an infinite loop.

**Q10. What is the scope of a variable declared in the for header?**
Only inside the for loop. Using `i` after the loop gives a compile error.

**Q11. Which loop is faster?**
There is no meaningful performance difference. The choice is about readability and use case.

**Q12. How do you exit from nested loops at once?**
Use a labeled break: `break outer;` where `outer:` labels the outer loop. Or use a flag variable or return from a method.

**Q13. What does continue do in a for loop vs a while loop?**
In for, it jumps to the update statement, then the condition. In while, it jumps directly to the condition, so the update must not be skipped.

**Q14. Can we use a float or double as a loop counter?**
Yes, but avoid it because of precision errors (0.1 added 10 times may not equal exactly 1.0). Use int counters.

### Tricky
**Q15. What is the output?**
```java
for (int i = 0; i < 5; i++);
{
    System.out.println("Hi");
}
```
"Hi" is printed once. The semicolon after the for makes the loop body empty. The block below is a separate block that runs once.

**Q16. What is the output?**
```java
int i = 10;
do {
    System.out.println(i);
    i++;
} while (i < 5);
```
10. The body runs once before the condition (10 < 5 is false) is checked.

**Q17. How many times does this run?** `for (int i = 1; i <= 10; i += 2)`
5 times: i = 1, 3, 5, 7, 9.

**Q18. What is the output?**
```java
for (int i = 1; i <= 5; i++) {
    if (i == 3) continue;
    System.out.print(i + " ");
}
```
1 2 4 5. When i is 3, continue skips the print but the loop carries on.

**Q19. What happens here?**
```java
while (false) {
    System.out.println("Hi");
}
```
Compile error: unreachable statement. Java rejects a loop body that can never run when the condition is the constant `false`.

**Q20. Is this an infinite loop?**
```java
for (byte b = 0; b <= 127; b++) { }
```
Yes. A byte can never exceed 127, so `b <= 127` is always true. After 127 it overflows to -128 and continues.

**Q21. What is the output?**
```java
int i = 0;
while (i < 3) {
    System.out.print(i + " ");
}
```
0 0 0 0 ... forever. There is no update, so i stays 0 and the condition is always true.

**Q22. What is the output?**
```java
for (int i = 0; i < 3; i++) {
    for (int j = 0; j < 3; j++) {
        if (j == 1) break;
        System.out.print(i + "" + j + " ");
    }
}
```
00 10 20. break exits only the inner loop when j is 1, and the outer loop continues.

**Q23. Difference between `for (int i = 0; i < 5; i++)` and `for (int i = 0; i < 5; ++i)`?**
None. The update part is a standalone statement, so pre and post increment behave the same.

**Q24. Can you declare a variable in the loop body with the same name as the loop variable?**
No. `for (int i = 0; ...) { int i = 5; }` is a compile error (variable already defined). Java does not allow shadowing a local variable inside its own scope.

---
## QUICK REVISION
- while: condition first, unknown count | do-while: body first, runs at least once | for: init; condition; update
- do-while ends with a semicolon
- Infinite loops: `while(true)` and `for(;;)`
- break = exit the loop | continue = skip this iteration
- Nested loop total = outer count x inner count
- Semicolon right after for/while = empty body
- No performance difference between loops, only readability
- Labeled break exits an outer loop