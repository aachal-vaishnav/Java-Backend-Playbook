# TOPIC 3: CONDITIONAL STATEMENTS IN JAVA
(if-else, if-else-if, Ternary operator, Switch)

---

## ⚠️ CORRECTIONS / CLARIFICATIONS TO MY ORIGINAL NOTES
- The ternary operator is the only operator in Java that takes THREE operands. It is a shorthand for a simple if-else that produces a value.
- In switch, without break the program "falls through": once a case matches, it runs that case AND every case below it until a break (or the end). The default case also runs if it is below.
- The switch variable can be byte, short, char, int (and their wrappers), String (Java 7+), and enum. It cannot be long, float, double or boolean.
- Case values must be constants (literals or final variables) and must be unique.
- My switch example uses 1 = Sunday to 7 = Saturday. That is only my own numbering choice, not a Java rule.
- Java 14+ has the modern switch (arrow syntax `->`) with no fall-through. Mentioned in section 4 for interviews.
- The condition inside if() must be boolean. `if (x = 5)` is a compile error in Java.

---

## 1. CONDITIONAL STATEMENTS: WHAT AND WHY
- They let a program make decisions: if a condition is true, do one thing; otherwise, do another.
- The condition is always a boolean expression (uses relational, equality and logical operators from Topic 2).

Types covered:
| Type | Use when |
|---|---|
| if / if-else | Two paths (true / false) |
| if-else-if ladder | Many conditions, first true one runs |
| Ternary ( ? : ) | Short two-way choice that gives a value |
| switch | One variable compared against many fixed values |

## 2. IF, IF-ELSE, IF-ELSE-IF

### Syntax
```java
// if
if (condition) {
    // runs if true
}

// if-else
if (condition) {
    // runs if true
} else {
    // runs if false
}

// if-else-if ladder
if (condition1) {
    // runs if condition1 true
} else if (condition2) {
    // runs if condition1 false AND condition2 true
} else {
    // runs if all above are false
}
```

### Flow rules
- Conditions are checked top to bottom.
- As soon as ONE condition is true, its block runs and the rest of the ladder is skipped.
- else is optional and has no condition. It runs only if nothing above matched.
- Braces { } are optional for a single statement, but always use them to avoid bugs.

### Program
```java
package statements;

public class Conditional {
    public static void main(String[] args) {
        int x = 8;
        if (x > 10) {
            System.out.println("hello");
        } else {
            System.out.println("bye");
        }
        // Output: bye  (8 > 10 is false)

        int a = 10, b = 10;
        if (a > b) {
            System.out.println(a);
        } else if (a < b) {
            System.out.println(b);
        } else {
            System.out.println(a + b);
        }
        // Output: 20  (a == b, so the else block runs: 10 + 10)

        int n1 = 10, n2 = 20;
        if (n1 < n2 && n2 <= 20) {
            System.out.println("Hey");
        } else {
            System.out.println("Bye");
        }
        // Output: Hey  (true && true)
    }
}
```

Common mistakes:
- Writing `if (x = 5)` instead of `if (x == 5)`.
- Putting a semicolon after the condition: `if (x > 5);` makes the if do nothing.
- Wrong order in a ladder: put the most specific condition first (e.g. check marks >= 90 before marks >= 50).

## 3. TERNARY OPERATOR ( ? : )
Shorthand for a simple if-else.

Syntax: `result = condition ? valueIfTrue : valueIfFalse;`

```java
package statements;

public class Ternary {
    public static void main(String[] args) {
        int n = 4;
        int res = 0;

        // using if-else
        if (n % 2 == 0) res = 10;
        else res = 20;
        System.out.println(res);    // 10

        // using ternary
        int res1 = n % 2 == 0 ? 10 : 20;
        System.out.println(res1);   // 10
    }
}
```
- The condition is evaluated first. If true, the value after `?` is used; else the value after `:`.
- Both values should be of compatible types.
- Can be nested, but avoid it because it becomes hard to read:
  `String g = m >= 90 ? "A" : m >= 75 ? "B" : "C";`
- Use it for simple assignments. Use if-else when you need to run multiple statements.

### if-else vs ternary
| | if-else | Ternary |
|---|---|---|
| Returns a value | No | Yes |
| Can run multiple statements | Yes | No (only an expression) |
| Readability for complex logic | Better | Worse |
| Use for | Logic and actions | Simple value choice |

## 4. SWITCH STATEMENT
Best when ONE variable is compared against MANY fixed values.

### Syntax
```java
switch (variable) {
    case value1:
        // code
        break;
    case value2:
        // code
        break;
    default:
        // runs if no case matches
}
```

### How it works
1. The variable's value is compared with each case from the top.
2. On a match, execution starts from that case.
3. break exits the switch. Without break, execution continues into the next cases (fall-through).
4. default runs when no case matches. It is optional and can appear anywhere, but is usually last.

### Program
```java
package statements;

public class Switch {
    public static void main(String[] args) {
        int n = 1;

        switch (n) {
            case 1: System.out.println("Sunday");    break;
            case 2: System.out.println("Monday");    break;
            case 3: System.out.println("Tuesday");   break;
            case 4: System.out.println("Wednesday"); break;
            case 5: System.out.println("Thursday");  break;
            case 6: System.out.println("Friday");    break;
            case 7: System.out.println("Saturday");  break;
            default:
                System.out.println("Invalid");
        }
        // Output: Sunday
    }
}
```

### Fall-through example (no break)
```java
int n = 2;
switch (n) {
    case 1: System.out.println("One");
    case 2: System.out.println("Two");
    case 3: System.out.println("Three");
    default: System.out.println("Default");
}
// Output:
// Two
// Three
// Default
```
Fall-through is sometimes used on purpose to group cases:
```java
switch (day) {
    case 6:
    case 7:
        System.out.println("Weekend");
        break;
    default:
        System.out.println("Weekday");
}
```

### Allowed types in switch
| Allowed | Not allowed |
|---|---|
| byte, short, char, int | long |
| Byte, Short, Character, Integer (wrappers) | float, double |
| String (Java 7+) | boolean |
| enum | |

### Modern switch (Java 14+): arrow syntax, no fall-through
```java
switch (n) {
    case 1 -> System.out.println("Sunday");
    case 2 -> System.out.println("Monday");
    default -> System.out.println("Invalid");
}

// switch as an expression that returns a value
String day = switch (n) {
    case 1 -> "Sunday";
    case 2 -> "Monday";
    default -> "Invalid";
};
```
Since you use Java 21, you can use this style. Learn the classic version first because interviews still ask about it.

### if-else-if vs switch
| | if-else-if | switch |
|---|---|---|
| Condition type | Any boolean (ranges, &&, \|\|) | Only equality with fixed values |
| Data types | All | Limited (see table above) |
| Readability with many values | Gets long | Cleaner |
| Speed | Checks one by one | Can be faster for many constants |
| Use for | Ranges like marks > 50 | Fixed choices like day, menu option |

---

## 5. INTERVIEW Q&A

### Basic
**Q1. What are conditional statements?**
Statements that run different code depending on whether a boolean condition is true or false. Examples: if, if-else, if-else-if, switch, ternary.

**Q2. Difference between if-else and if-else-if?**
if-else handles two paths. if-else-if handles multiple conditions in order, and only the first true block runs.

**Q3. What is the ternary operator? Give syntax.**
A shorthand for if-else that returns a value: `condition ? valueIfTrue : valueIfFalse`. It is the only operator with three operands.

**Q4. What is the purpose of break in switch?**
It stops execution and exits the switch. Without it, execution falls through into the following cases.

**Q5. What is the purpose of default in switch?**
It runs when no case matches. It is optional.

**Q6. Can the if condition be an integer, like `if (1)`?**
No. Java requires a boolean expression. (C and C++ allow it, Java does not.)

**Q7. Which data types can be used in a switch?**
byte, short, char, int (and wrappers), String, and enum. Not long, float, double or boolean.

### Intermediate
**Q8. What is fall-through in switch?**
When break is missing, execution continues from the matched case into all cases below it, regardless of whether they match. It can be used intentionally to group cases.

**Q9. When would you use switch instead of if-else-if?**
When checking one variable against many fixed constant values (day, menu choice, grade letter). Use if-else-if for ranges or complex boolean conditions.

**Q10. Can we use a range or condition in a case, like `case x > 5`?**
No. Case labels must be constants. Use if-else-if for ranges.

**Q11. Can two cases have the same value?**
No. Duplicate case labels give a compile error.

**Q12. Does the default case have to be at the end?**
No, it can be anywhere. But if it is not last and has no break, execution will fall through to the cases below it. Placing it last is the best practice.

**Q13. Can the ternary operator be nested?**
Yes, but it hurts readability. Prefer if-else-if for more than two outcomes.

**Q14. What is the difference between if-else and ternary?**
if-else is a statement and can run multiple statements. Ternary is an expression that produces a value, so it can be assigned or returned directly.

**Q15. What is the new switch in Java 14+?**
It uses arrow syntax (`->`), has no fall-through, needs no break, and can be used as an expression that returns a value.

### Tricky
**Q16. What is the output?**
```java
int n = 2;
switch (n) {
    case 1: System.out.println("A");
    case 2: System.out.println("B");
    case 3: System.out.println("C");
    default: System.out.println("D");
}
```
B, C, D printed on separate lines. It matches case 2, and with no break it falls through to case 3 and default.

**Q17. What is the output?**
```java
int x = 5;
if (x > 3);
{
    System.out.println("Hello");
}
```
"Hello" is printed always. The semicolon after the condition makes the if body empty, and the block below is a separate block that always executes.

**Q18. Why does this fail?**
```java
long n = 5;
switch (n) { case 5: break; }
```
switch does not accept long (or float, double, boolean). Use int or cast: `switch ((int) n)`.

**Q19. In an if-else-if ladder, if two conditions are true, which runs?**
Only the first true one (top to bottom). The rest are skipped.

**Q20. What is the output?**
```java
int a = 10, b = 10;
if (a > b) System.out.println(a);
else if (a < b) System.out.println(b);
else System.out.println(a + b);
```
20. Neither a > b nor a < b is true, so the final else runs: 10 + 10.

**Q21. What does this print?** `System.out.println(true ? 1 : "no");`
1. The ternary here returns Object type (mixed types), and the printed value is 1. Mixing types is legal but usually poor style.

**Q22. Convert to ternary:** `if (n % 2 == 0) res = 10; else res = 20;`
`int res = n % 2 == 0 ? 10 : 20;`

**Q23. Can a String be used in switch? Is it case-sensitive?**
Yes (Java 7+). It is case-sensitive: "Sunday" and "sunday" are different cases. A null string throws NullPointerException.

---
## QUICK REVISION
- if condition must be boolean
- if-else-if: top to bottom, only the first true block runs
- Ternary: `cond ? a : b`, returns a value, three operands
- switch: fixed values only (byte, short, char, int, String, enum)
- No break means fall-through
- default runs when nothing matches
- Range checks need if-else-if, not switch
- Java 14+: `case x ->` has no fall-through and can return a value