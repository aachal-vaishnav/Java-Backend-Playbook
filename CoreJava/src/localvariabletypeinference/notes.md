# TOPIC 15: LOCAL VARIABLE TYPE INFERENCE (LVTI) — `var` KEYWORD
(Java 10 feature)

---

## ⚠️ CORRECTIONS / CLARIFICATIONS TO MY ORIGINAL NOTES
- "in java 8 we use lambda expression we specifying variable without specify the type" — slightly loosely worded. What Java 8 actually allows is omitting the parameter TYPE in a lambda, because the compiler infers it from the functional interface's method signature: `(a, b) -> a + b` instead of `(int a, int b) -> a + b`. This is a related but SEPARATE feature from `var` (which came in Java 10 for regular local variable declarations, not lambda parameters). Java 11 later extended `var` so it can ALSO be used for lambda parameters: `(var a, var b) -> a + b`.
- "var is not allowed as an instance/field variable" is correct — but the REASON is simpler than "it's meant for processing purposes." `var` is restricted to LOCAL variables (inside methods, constructors, blocks, for-loops, try-with-resources) because type inference needs an immediate, visible initializer value to infer the type FROM — a class field is often initialized later (in a constructor, or not at all, relying on defaults from Topic 2), so there's nothing concrete to infer from at the point of declaration.
- `var a = 10;` as a FIELD (outside any method, directly in the class body) does NOT compile — confirmed correctly by your commented-out line.
- `var d;` (declared with no initializer) does NOT throw an error "at runtime" — it fails to COMPILE. The compiler needs the initializer value right there to infer the type; without it, there's nothing to infer from, so this is caught immediately at compile time, before the program ever runs.
- `int c;` (no initializer) compiles fine because `int` is an EXPLICIT type — Java already knows the type, it just doesn't have a value yet (must be assigned before use, or you get a compile error at the point of USE, not declaration — Topic 1).
- Java remains statically-typed with `var` because the type is still fixed ONCE, at COMPILE time, based on the initializer — it is inferred, not skipped. It cannot change later: `var a = 10; a = "hello";` is still a compile error, exactly like `int a = 10; a = "hello";` would be.

---

## 1. WHAT IS LVTI?

- **LVTI (Local Variable Type Inference)** is a Java 10 feature that lets you declare a LOCAL variable using the `var` keyword instead of writing out its explicit type, and the compiler INFERS the type from the value assigned on the right-hand side.

```java
int a = 9;        // explicit type
var a = 9;        // same result — compiler infers 'a' is of type int, from the value 9
```

- Both lines produce an identical `int` variable at compile time. `var` is purely a SYNTAX convenience — it changes nothing about how Java actually treats the variable afterward.

## 2. WHY WAS IT INTRODUCED?

### The core motivation: readability
- Code is WRITTEN once, but READ many times — by other developers, teammates, your future self, during code reviews, while debugging.
- Verbose, long type declarations (especially with generics) can clutter the actual LOGIC of the code:
```java
Map<String, List<Student>> studentsByCity = new HashMap<String, List<Student>>();
// vs
var studentsByCity = new HashMap<String, List<Student>>();
```
- The quote referenced is genuinely from **Martin Fowler**: *"Any fool can write code that a computer can understand. Good programmers write code that humans can understand."* — this is the underlying philosophy `var` leans on: reduce unnecessary repetition so the meaningful PART of the code (what the variable actually holds and does) stands out more clearly.

### Does this contradict "Java is statically-typed"?
- No. The type is still determined, fixed, and checked by the compiler — just AUTOMATICALLY, instead of manually typed out by the programmer.
- "Statically-typed" means the type is known and enforced at COMPILE time (as opposed to dynamically-typed languages like Python/JavaScript, where a variable's type can change at RUNTIME).
- With `var`, the type is still decided ONCE, at compile time — it just doesn't require you to WRITE it explicitly. The compiler effectively writes it for you.

## 3. RULES OF `var`

### Rule 1: Local variables ONLY
`var` can be used for:
- Local variables inside a method
- Variables inside a constructor
- Variables inside any block (if, for, while, try-with-resources)
- The enhanced for-loop variable
- (Java 11+) Lambda expression parameters

`var` CANNOT be used for:
- Class fields (instance or static variables)
- Method parameters (in a normal method declaration)
- Method return types
- Generic type parameters (`class Box<var T>` is invalid)

```java
public class Demo {
    // var a = 10;     // NOT ALLOWED — this is a field, not a local variable

    public static void main(String[] args) {
        var a = 9;      // ALLOWED — local variable inside a method
        var b = 10;
        System.out.println(a + " " + b);   // 9 10
    }
}
```

### Rule 2: MUST be initialized at the point of declaration
The compiler needs a value right there to infer the type FROM. No value means no type to infer, which is a COMPILE error (not a runtime error).

```java
int c;          // OK — explicit type, no error. c just can't be USED until assigned (Topic 1)
// var d;       // COMPILE ERROR: cannot infer type for local variable d (no initializer)
var e = 10;     // OK — inferred as int, from the value 10
```

### Rule 3: The type is FIXED after inference — cannot change later
```java
var a = 10;
// a = "hello";     // COMPILE ERROR — a was inferred as int, cannot now hold a String
a = 20;              // fine — still assigning an int
```
This proves `var` is NOT like a dynamically-typed variable — once inferred, the type behaves exactly like it was explicitly declared.

### Rule 4: `var` is a "reserved type name", not a full keyword
- Unlike true keywords (`int`, `class`, `if`...), `var` can still be used as a VARIABLE NAME, method name, or package name — this was intentionally done so existing code using "var" as an identifier (common before Java 10) wouldn't suddenly break.
```java
int var = 10;        // legal! "var" used as a variable name here
var var = 10;         // also legal (confusing, but compiles) — var used as both keyword and name
```
This is why `var` is technically called a "reserved type name" rather than a "keyword" — it only has special meaning in the specific POSITION where a type would normally go.

## 4. PROGRAM
```java
package localvariabletypeinference;

import java.util.ArrayList;

public class Demo {
    // var a = 10;   // NOT ALLOWED — fields can't use var

    public static void main(String[] args) {
        // int a = 9;
        var a = 9;          // inferred as int
        var b = 10;         // inferred as int
        int c;              // explicit type, uninitialized — OK, no error
        // var d;           // NOT OK — no initializer, no type to infer from, COMPILE error

        System.out.println(a + " " + b);   // 9 10
    }
}
```

### A few more practical examples
```java
var list = new ArrayList<String>();     // inferred as ArrayList<String>
list.add("Hello");

var name = "Aachal";                    // inferred as String
var price = 99.99;                      // inferred as double
var isActive = true;                    // inferred as boolean

for (var i = 0; i < 10; i++) {          // inferred as int, works great in for-loops too
    System.out.println(i);
}

for (var item : list) {                  // inferred as String, from list's element type
    System.out.println(item);
}
```

### Where `var` genuinely helps vs where it can hurt readability
| Helps readability | Can hurt readability |
|---|---|
| `var studentsByCity = new HashMap<String, List<Student>>();` (long generic type, obvious from the right side) | `var x = getValue();` (unclear what type `x` actually is, if the method name doesn't make it obvious) |
| `for (var entry : map.entrySet())` | `var result = someAmbiguousHelperMethod();` where the type isn't clear from context |

- Best practice: use `var` when the type is OBVIOUS from the right-hand side (constructor calls, literals). Avoid it when the right-hand side is a method call whose return type isn't clear just from reading the line — in that case, an explicit type helps the reader.

---

## 5. INTERVIEW Q&A

### Basic
**Q1. What is LVTI? Which Java version introduced it?**
Local Variable Type Inference — using the `var` keyword to declare a local variable without writing its explicit type, letting the compiler infer it from the initializer. Introduced in Java 10.

**Q2. Does var make Java dynamically-typed?**
No. The type is still determined and fixed at COMPILE time, exactly as with explicit types — `var` just lets the compiler infer it automatically instead of requiring you to write it.

**Q3. Where can var be used?**
Only for LOCAL variables: inside methods, constructors, blocks, for-loops, try-with-resources, and (Java 11+) lambda parameters.

**Q4. Where can var NOT be used?**
Class fields (instance/static variables), method parameters (in normal declarations), method return types, and generic type parameters.

**Q5. Must a var variable be initialized immediately?**
Yes — the compiler needs the initializer value to infer the type from. `var d;` with no value is a compile error.

### Intermediate
**Q6. Can you reassign a var variable to a different type later?**
No. Once inferred, the type is fixed, just like an explicitly declared variable — `var a = 10; a = "hi";` is a compile error.

**Q7. Why is var restricted to local variables only?**
Because type inference needs an immediate, visible value to infer from at the declaration point. Class fields are often initialized later (in a constructor) or rely on default values, so there's nothing concrete to infer from right there.

**Q8. Is var a reserved keyword in Java?**
Not a full keyword — it's a "reserved type name." It can still be used as a variable, method, or package name, for backward compatibility with existing code written before Java 10.

**Q9. Why was var introduced? What's the main motivation?**
To improve code readability and reduce verbosity, especially with long generic types, following the principle that code is read far more often than it's written.

**Q10. Does using var affect performance?**
No. The compiler resolves the actual type at compile time, and the compiled bytecode is identical to what you'd get with an explicit type declaration — var is purely a source-code convenience.

### Tricky
**Q11. Will this compile?**
```java
public class Demo {
    var count = 5;
}
```
No. `var` cannot be used for a class field — only for local variables inside methods/blocks/constructors.

**Q12. Will this compile?**
```java
var x;
x = 10;
```
No. `var` requires the initializer on the SAME line as the declaration (`var x = 10;`). Declaring it first and assigning later is not allowed, even though this pattern is perfectly fine for explicitly-typed variables (`int x; x = 10;`).

**Q13. Will this compile?**
```java
var var = 100;
System.out.println(var);
```
Yes — `var` is only a reserved TYPE name, not a full keyword, so it can still be used as an identifier (variable name) in the same line. Confusing style, but legal.

**Q14. What type does the compiler infer here?**
```java
var list = new ArrayList<Integer>();
```
`ArrayList<Integer>` — the FULL generic type is inferred, including the type parameter, not just `ArrayList` or `List`.

**Q15. Is this good practice?**
```java
var result = process();
```
Depends entirely on whether `process()`'s return type is obvious from context/naming. If not, an explicit type (`SomeResultType result = process();`) is better for readability — `var` should be used where it helps a reader, not everywhere by default.

**Q16. Can var be used for a method's return type, like `public var getName() { ... }`?**
No. `var` is only valid for LOCAL variable declarations, not method signatures (parameters or return types).

---
## QUICK REVISION
- LVTI = Local Variable Type Inference, Java 10, uses the `var` keyword
- var only works for LOCAL variables: methods, constructors, blocks, for-loops, try-with-resources (Java 11+: lambda params too)
- NOT allowed for: fields, method parameters, return types, generic type parameters
- Must be initialized on the SAME line as declaration — no initializer = compile error
- Type is inferred ONCE at compile time and then FIXED — cannot be reassigned to a different type
- Java remains statically-typed: var is a convenience, not a change in typing behavior
- var is a "reserved type name", not a full keyword — can still be used as an identifier
- Main motivation: readability (Martin Fowler's quote) — reduces verbosity, especially with long generic types
- Best practice: use when the type is obvious from the right side, avoid when it would obscure meaning