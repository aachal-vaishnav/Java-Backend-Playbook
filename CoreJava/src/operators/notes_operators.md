# TOPIC 2: OPERATORS IN JAVA
(Assignment, Arithmetic, Compound, Increment/Decrement, Relational, Equality, Logical)

---

## ⚠️ CORRECTIONS TO MY ORIGINAL NOTES
- In the || truth table, the last row is F || F = F (written as F&F in my note).
- == and != are called equality operators. <, >, <=, >= are relational operators. Both give a boolean result.
- In my code, add++ and ++sub are standalone statements, so pre and post look identical there. The difference only shows when the value is used in the same expression (see section 4).
- Post-increment means: use the CURRENT value in the expression, then increase the variable. (Not "use previous value then use for next fetching".)
- Integer division 7 / 5 = 1, not 1.4. The decimal part is dropped.
- == on objects (like String) compares references, not content. Use .equals() for content (covered later).

---

## 1. WHAT IS AN OPERATOR?
- A symbol that performs an operation on values (operands) and produces a result.
- Example: in 7 + 5, the + is the operator, and 7 and 5 are operands.

Types covered:
| Type | Operators | Result type |
|---|---|---|
| Assignment | = | assigns value |
| Arithmetic | + - * / % | number |
| Compound assignment | += -= *= /= %= | number |
| Increment / Decrement | ++ -- | number |
| Relational | < > <= >= | boolean |
| Equality (comparison) | == != | boolean |
| Logical | && \|\| ! | boolean |

## 2. ASSIGNMENT OPERATOR ( = )
- Right side value goes into the left side variable.
- int x = 10;  (10 is stored in x)
- It is NOT the same as ==. One assigns, the other compares.

## 3. ARITHMETIC OPERATORS
| Operator | Name | Example (n1=7, n2=5) | Result |
|---|---|---|---|
| + | Addition | n1 + n2 | 12 |
| - | Subtraction | n1 - n2 | 2 |
| * | Multiplication | n1 * n2 | 35 |
| / | Division | n1 / n2 | 1 (int division drops decimal) |
| % | Modulus (remainder) | n1 % n2 | 2 |

Key rules:
- int / int gives int. For a decimal answer, use a double: 7 / 5.0 = 1.4
- % gives the remainder. The sign follows the LEFT operand: -7 % 5 = -2
- Dividing an int by 0 throws ArithmeticException. A double divided by 0.0 gives Infinity.

### Compound assignment operators
Short form of "variable = variable operator value".
| Short | Same as |
|---|---|
| add += 2 | add = add + 2 |
| sub -= 2 | sub = sub - 2 |
| mul *= 2 | mul = mul * 2 |
| div /= 2 | div = div / 2 |
| rem %= 2 | rem = rem % 2 |

Bonus: compound operators do an automatic cast.
```java
byte b = 10;
b += 5;        // OK (auto cast to byte)
// b = b + 5;  // ERROR: b + 5 is int, needs (byte)
```

### Program
```java
package operators;

public class Arithmetic {
    public static void main(String[] args) {
        int n1 = 7;
        int n2 = 5;

        int add = n1 + n2;   // 12
        int sub = n1 - n2;   // 2
        int mul = n1 * n2;   // 35
        int div = n1 / n2;   // 1
        int rem = n1 % n2;   // 2
        System.out.println(add+" "+sub+" "+mul+" "+div+" "+rem);
        // Output: 12 2 35 1 2

        add += 2;   // 14
        sub -= 2;   // 0
        mul *= 2;   // 70
        div /= 2;   // 0  (1/2 = 0 in int division)
        rem %= 2;   // 0  (2 % 2 = 0)
        System.out.println(add+" "+sub+" "+mul+" "+div+" "+rem);
        // Output: 14 0 70 0 0

        add++;      // 15
        System.out.println(add);   // 15
        ++sub;      // 1
        System.out.println(sub);   // 1
        --add;      // 14
        System.out.println(add);   // 14
        sub--;      // 0
        System.out.println(sub);   // 0
    }
}
```

## 4. INCREMENT AND DECREMENT ( ++ and -- )
Increase or decrease a variable by exactly 1.

| Form | Name | Meaning |
|---|---|---|
| x++ | Post-increment | Use current value first, THEN increase |
| ++x | Pre-increment | Increase first, THEN use new value |
| x-- | Post-decrement | Use current value first, THEN decrease |
| --x | Pre-decrement | Decrease first, THEN use new value |

Difference is visible only inside an expression:
```java
int x = 5;
int a = x++;   // a = 5, x = 6   (post: use, then increase)

int y = 5;
int b = ++y;   // b = 6, y = 6   (pre: increase, then use)

int i = 5;
int r = i++ + ++i;   // 5 + 7 = 12   (i++ gives 5, i becomes 6; ++i makes it 7, gives 7)
```
As a standalone statement (x++; or ++x;), both give the same result.

## 5. RELATIONAL AND EQUALITY OPERATORS
Compare two values. The answer is always true or false.

| Operator | Meaning | x=6, y=5 |
|---|---|---|
| < | less than | false |
| > | greater than | true |
| <= | less than or equal | false |
| >= | greater than or equal | true |
| == | equal to | false |
| != | not equal to | true |

```java
package operators;

public class Relational {
    public static void main(String[] args) {
        int x = 6;
        int y = 5;
        System.out.println(x<y);    // false
        System.out.println(x==y);   // false
        System.out.println(x>y);    // true
        System.out.println(x!=y);   // true
        System.out.println(x>=y);   // true
        System.out.println(x<=y);   // false
    }
}
```
Watch out: if (x = 5) is an error in Java (assignment, not comparison). Use if (x == 5).

## 6. LOGICAL OPERATORS
Combine boolean conditions.

| Operator | Name | Meaning |
|---|---|---|
| && | AND | true only if BOTH are true |
| \|\| | OR | true if AT LEAST ONE is true |
| ! | NOT | reverses true/false |

Truth tables:
| A | B | A && B | A \|\| B | !A |
|---|---|---|---|---|
| T | T | T | T | F |
| T | F | F | T | F |
| F | T | F | T | T |
| F | F | F | F | T |

```java
package operators;

public class Logical {
    public static void main(String[] args) {
        int x = 6;
        int y = 5;
        int a = 16;
        int b = 15;

        System.out.println(x>y && a>b);   // true && true  = true
        System.out.println(x<y || a>b);   // false || true = true
        System.out.println(!(x>y));       // !(true)       = false
    }
}
```

### Short-circuit behaviour
- && stops if the left side is false (result must be false).
- || stops if the left side is true (result must be true).
- The right side is then NOT evaluated.
```java
int x = 5;
boolean r = (x < 3) && (++x > 0);
System.out.println(x);   // 5, because ++x never ran
```
- Single & and | (non short-circuit) always evaluate both sides.

## 7. OPERATOR PRECEDENCE (high to low, simplified)
1. ++ -- ! (unary)
2. * / %
3. + -
4. < > <= >=
5. == !=
6. &&
7. ||
8. = += -= etc. (assignment, lowest)

Example: 2 + 3 * 4 = 14 (not 20). Use brackets () to make intent clear.

---

## 8. INTERVIEW Q&A

### Basic
**Q1. What is an operator? Name the types.**
A symbol that performs an operation on operands. Types: assignment, arithmetic, relational, equality, logical, unary (++, --), bitwise, ternary.

**Q2. Difference between = and ==?**
= assigns a value to a variable. == compares two values and returns a boolean.

**Q3. What does the % operator do?**
Returns the remainder after division. 7 % 5 = 2. Common uses: even/odd check (n % 2 == 0), wrapping around, digit extraction.

**Q4. What is 7 / 5 in Java? Why?**
1. Both operands are int, so integer division is used and the decimal part is dropped. Use 7 / 5.0 or (double) 7 / 5 to get 1.4.

**Q5. What are the logical operators and their truth tables?**
&& is true only when both are true. || is true when at least one is true. ! reverses the value.

**Q6. What do relational operators return?**
Always a boolean (true or false).

**Q7. What are compound assignment operators?**
Shortcuts like +=, -=, *=, /=, %= that combine an operation and assignment. x += 2 means x = x + 2.

### Intermediate
**Q8. Difference between pre-increment and post-increment?**
++x increments first and uses the new value. x++ uses the current value first, then increments. Example: int x = 5; y = x++ gives y = 5, x = 6. y = ++x gives y = 6, x = 6.

**Q9. What is short-circuit evaluation?**
In && and ||, the right side is skipped if the left side already decides the result. && stops at false, || stops at true. It avoids unnecessary work and prevents errors like null checks: if (s != null && s.length() > 0).

**Q10. Difference between && and &?**
&& is a short-circuit logical operator (booleans only). & is non-short-circuit (evaluates both sides) and is also a bitwise operator on integers.

**Q11. What happens on int divided by zero? On double divided by zero?**
int: throws ArithmeticException. double: gives Infinity (or NaN for 0.0 / 0.0).

**Q12. What is the sign of -7 % 5?**
-2. The result takes the sign of the left operand (dividend).

**Q13. Can we use == to compare Strings?**
Not for content. == compares references (memory addresses). Use .equals() to compare content.

### Tricky
**Q14. Output of:** `int i = 5; int r = i++ + ++i;`
12. i++ gives 5 (i becomes 6), then ++i makes i 7 and gives 7. So 5 + 7 = 12.

**Q15. Output of:** `int x = 5; boolean r = (x < 3) && (++x > 0); System.out.println(x);`
5. The left side is false, so && short-circuits and ++x is never executed.

**Q16. Why does `byte b = 10; b = b + 5;` fail but `b += 5;` works?**
b + 5 is promoted to int, and int to byte needs a cast. Compound assignment includes an implicit cast automatically.

**Q17. What is the result of 10 / 4 * 2.0?**
4.0. Evaluated left to right: 10 / 4 = 2 (int division), then 2 * 2.0 = 4.0.

**Q18. Is `if (x = 5)` valid in Java?**
No. The condition must be boolean and x = 5 is an int assignment, so it gives a compile error. (In C it is legal, which causes bugs.)

**Q19. What is the value of `5 + 3 * 2 > 10 && 4 % 2 == 0`?**
true. 3*2 = 6, 5+6 = 11 > 10 is true. 4 % 2 = 0 == 0 is true. true && true = true.

**Q20. What is the output of `System.out.println(1 + 2 + "3" + 4 + 5);`?**
"3345". 1 + 2 = 3, then 3 + "3" = "33" (String concatenation), then "334", then "3345".

---
## QUICK REVISION
- = assigns, == compares
- int / int = int (decimal dropped)
- % gives remainder, sign follows the left operand
- x++ : use then increase | ++x : increase then use
- Relational and equality operators return boolean
- && needs both true | || needs one true | ! flips
- && and || are short-circuit
- Compound assignment (+=) auto-casts to the variable's type
- Precedence: unary > * / % > + - > relational > equality > && > || > assignment