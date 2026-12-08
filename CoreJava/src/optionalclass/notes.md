# TOPIC 13: OPTIONAL CLASS IN JAVA
(java.util.Optional — findFirst/findAny, get(), orElse(), avoiding NullPointerException)

---

## ⚠️ CORRECTIONS / CLARIFICATIONS TO MY ORIGINAL NOTES
- `names.stream().filter(...).findFirst()` returning a `String` directly (your very first commented-out attempt) would not even COMPILE — `findFirst()` always returns `Optional<T>`, never `T` itself. You correctly fixed this in the next version by declaring `Optional<String> name`.
- `name.get()` throws `NoSuchElementException`, not `NullPointerException`. This is an important distinction: Optional's whole POINT is to replace the risk of NPE with a controlled, checkable situation. If you still call `.get()` carelessly without checking, you trade one exception for another — the real fix is to use `orElse()`, `isPresent()`, or `ifPresent()` instead of blindly calling `.get()`.
- `findFirst()` vs `findAny()`: for a SEQUENTIAL stream they usually behave the same, returning the first match in encounter order. The real difference shows with PARALLEL streams (Topic 12) — `findAny()` may return any matching element (whichever thread finds one first), while `findFirst()` always returns the one that would come first in the original order, which can require extra coordination across threads.
- `str.contains("x")` is CASE-SENSITIVE. In your list `["Navin", "Lami", "John", "Kishor"]`, NONE of the names contain a lowercase "x" (Navin has no x), so `name` is correctly empty — that's WHY `.get()` throws the exception, demonstrating the exact problem Optional is built to solve.
- In your final version with `["Navin", "Laxmi", "John", "Kishor"]`, "Laxmi" DOES contain "x", so the Optional is NOT empty, and both `orElse()` calls correctly print "Laxmi" (not "Not Found").

---

## 1. WHY OPTIONAL WAS INTRODUCED (Java 8)

### The problem: NullPointerException (NPE)
- Many methods that "might not find a result" traditionally returned `null` to signal "nothing found" (e.g., searching for an element that doesn't exist).
- If the caller FORGETS to check for `null` and tries to use the result directly, Java throws `NullPointerException` at runtime — one of the most common bugs in Java programs.
```java
String name = findSomeName();   // might return null
System.out.println(name.length());   // NullPointerException if name is null — crashes here
```
- The real issue: nothing in the CODE or the METHOD SIGNATURE visibly warns the caller "hey, this might be null, please check." The possibility of null is invisible until it crashes.

### The fix: Optional<T>
- `Optional<T>` is a CONTAINER object that either HOLDS a value, or is EMPTY — it never itself is `null`.
- A method returning `Optional<String>` instead of `String` tells the caller clearly, through the TYPE ITSELF: "this might not have a value — you must handle that case." It makes the possibility of "no result" explicit and forces the caller to think about it instead of accidentally skipping the check.

```java
Optional<String> name = findSomeName();   // the type itself signals: "may be empty"
// you are nudged to check before using it, rather than blindly calling name.length()
```

## 2. THE PROBLEM, DEMONSTRATED (your example)

```java
package optionalclass;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class OptionalDemo {
    public static void main(String[] args) {
        List<String> names = Arrays.asList("Navin", "Lami", "John", "Kishor");

        Optional<String> name = names.stream()
                .filter(str -> str.contains("x"))   // case-sensitive: NONE of these contain "x"
                .findFirst();                         // returns Optional<String>, EMPTY here

        System.out.println(name);          // Optional.empty
        System.out.println(name.get());    // Exception in thread "main" java.util.NoSuchElementException: No value present
    }
}
```
- `findFirst()` ALWAYS returns `Optional<String>`, never a plain `String` — whether or not a match is found.
- Printing an Optional directly (`System.out.println(name)`) shows either `Optional[value]` (if present) or `Optional.empty` (if not) — Optional has a proper `toString()` override, unlike a raw Stream (Topic 11/12).
- `.get()` is the UNSAFE way to read the value: it throws `NoSuchElementException` if the Optional is empty. This defeats the purpose of using Optional if you don't check first — it's really just trading a `NullPointerException` for a different exception.

## 3. SAFE WAYS TO READ AN OPTIONAL

### `orElse(defaultValue)` — give a fallback value
```java
package optionalclass;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class OptionalDemo {
    public static void main(String[] args) {
        List<String> names = Arrays.asList("Navin", "Lami", "John", "Kishor");

        Optional<String> name = names.stream()
                .filter(str -> str.contains("x"))
                .findFirst();

        System.out.println(name);                       // Optional.empty
        System.out.println(name.orElse("Not Found"));    // Not Found — no crash
    }
}
```
- `orElse(default)`: if the Optional HAS a value, return it; otherwise, return the given DEFAULT value. Never throws an exception.

### One-line version — chain `.orElse()` straight onto the stream
```java
package optionalclass;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class OptionalDemo {
    public static void main(String[] args) {
        List<String> names = Arrays.asList("Navin", "Laxmi", "John", "Kishor");   // "Laxmi" HAS an x

        Optional<String> name = names.stream()
                .filter(str -> str.contains("x"))
                .findFirst();
        System.out.println(name);                          // Optional[Laxmi]
        System.out.println(name.orElse("Not Found"));       // Laxmi

        // Second way: skip the Optional variable entirely, go straight to a plain String
        String name1 = names.stream()
                .filter(str -> str.contains("x"))
                .findFirst()
                .orElse("Not Found");                        // unwraps immediately with a fallback
        System.out.println(name1);                           // Laxmi
    }
}
```
- Both approaches give the same result. The second (`name1`) is more common in real code — you often don't need to KEEP the `Optional` object around, you just want the final plain value with a safe fallback in one line.

## 4. OTHER COMMON Optional METHODS

| Method | Purpose | Example |
|---|---|---|
| `isPresent()` | Returns true if a value exists | `if (name.isPresent()) { ... }` |
| `isEmpty()` | Returns true if NO value exists (Java 11+) | `if (name.isEmpty()) { ... }` |
| `get()` | Returns the value, or throws `NoSuchElementException` if empty — use carefully, usually only after checking `isPresent()` | `name.get()` |
| `orElse(T default)` | Returns the value, or the given default if empty | `name.orElse("Not Found")` |
| `orElseGet(Supplier)` | Like orElse, but the default is computed LAZILY (only if actually needed) — better when computing the default is expensive | `name.orElseGet(() -> computeDefault())` |
| `orElseThrow()` | Throws `NoSuchElementException` if empty (same as get(), just clearer intent) | `name.orElseThrow()` |
| `orElseThrow(Supplier)` | Throws a CUSTOM exception if empty | `name.orElseThrow(() -> new RuntimeException("No match"))` |
| `ifPresent(Consumer)` | Runs an action ONLY IF a value is present, does nothing otherwise | `name.ifPresent(n -> System.out.println("Found: " + n))` |
| `ifPresentOrElse(Consumer, Runnable)` | Runs one action if present, another if empty (Java 9+) | `name.ifPresentOrElse(n -> print(n), () -> print("none"))` |
| `map(Function)` | Transforms the value INSIDE the Optional, if present (stays empty if it was empty) | `name.map(String::toUpperCase)` |
| `filter(Predicate)` | Keeps the value only if it matches a condition, else becomes empty | `name.filter(n -> n.length() > 3)` |
| `Optional.of(value)` | Creates an Optional wrapping a NON-NULL value (throws NPE if value is actually null) | `Optional.of("hello")` |
| `Optional.ofNullable(value)` | Creates an Optional that is empty if value is null, or holds it if not — SAFE for unknown values | `Optional.ofNullable(maybeNullValue)` |
| `Optional.empty()` | Creates an explicitly empty Optional | `Optional.empty()` |

### Example using several of these together
```java
Optional<String> name = names.stream()
        .filter(str -> str.contains("x"))
        .findFirst();

if (name.isPresent()) {
    System.out.println("Found: " + name.get());    // safe here, we already checked
} else {
    System.out.println("No match");
}

name.ifPresent(n -> System.out.println("Matched name: " + n));   // cleaner, no manual if-check needed

String upper = name.map(String::toUpperCase).orElse("NONE");     // transform safely, then fallback
System.out.println(upper);
```

### `Optional.of()` vs `Optional.ofNullable()`
```java
String s1 = "hello";
Optional<String> o1 = Optional.of(s1);              // fine, s1 is not null

String s2 = null;
Optional<String> o2 = Optional.of(s2);               // throws NullPointerException immediately!
Optional<String> o3 = Optional.ofNullable(s2);       // SAFE — becomes Optional.empty, no exception
```
- Use `Optional.of()` only when you are CERTAIN the value is not null.
- Use `Optional.ofNullable()` when the value MIGHT be null — this is the typical way to "wrap" an existing value (e.g., a map lookup result) into an Optional at the start of a safer chain.

---

## 5. INTERVIEW Q&A

### Basic
**Q1. What is Optional? When was it introduced?**
A container class (java.util.Optional) introduced in Java 8 that either holds a value or is empty. It is used to avoid NullPointerException by making the possibility of "no value" explicit in the type itself.

**Q2. What problem does Optional solve?**
It prevents accidental NullPointerExceptions by forcing the caller to acknowledge and handle the "no value" case explicitly, instead of silently returning null and hoping callers remember to check.

**Q3. What does findFirst() return?**
`Optional<T>`, never T directly — whether or not a matching element is found.

**Q4. What happens if you call .get() on an empty Optional?**
Throws `NoSuchElementException: No value present`.

**Q5. How do you safely get a value from an Optional with a fallback?**
`optional.orElse(defaultValue)` — returns the value if present, or the given default if empty, without throwing any exception.

**Q6. Difference between findFirst() and findAny()?**
On a sequential stream they typically behave the same. On a parallel stream, findAny() may return any matching element (faster, less coordination needed), while findFirst() always returns the one that would appear first in encounter order.

### Intermediate
**Q7. Difference between Optional.of() and Optional.ofNullable()?**
Optional.of(value) throws NullPointerException immediately if value is null — use only when you're sure it's not null. Optional.ofNullable(value) safely becomes Optional.empty() if value is null — use when the value might be null.

**Q8. What is the difference between orElse() and orElseGet()?**
orElse(x) always evaluates x (even if the Optional has a value). orElseGet(supplier) only calls the supplier if the Optional IS empty — better when computing the default is expensive, since it avoids unnecessary work.

**Q9. What does ifPresent() do? How is it different from checking isPresent() with an if-statement?**
ifPresent(consumer) runs the given action only if a value exists, in one line, avoiding an explicit if-block and a separate get() call.

**Q10. Can you chain map() and filter() on an Optional?**
Yes. map() transforms the value if present (stays empty otherwise). filter() keeps the value only if it matches a condition, otherwise it becomes empty. Both let you build a safe pipeline without manual null checks at each step.

**Q11. Does Optional itself avoid ALL null-related problems?**
Not entirely — you can still write `Optional<String> o = null;` (the Optional REFERENCE itself can be null, Optional doesn't prevent that). The real discipline is: NEVER return a null Optional from a method — always return `Optional.empty()` instead, and always handle the empty case at the point where you unwrap it.

**Q12. Why is calling .get() without checking isPresent() first considered bad practice?**
It just replaces the risk of NullPointerException with the risk of NoSuchElementException — you still haven't actually handled the "no value" case, defeating Optional's purpose. Prefer orElse(), ifPresent(), or orElseThrow() with a clear message instead.

### Tricky
**Q13. What is printed?**
```java
Optional<String> o = Optional.empty();
System.out.println(o);
```
`Optional.empty` — Optional overrides toString() to show its state clearly (Topic 5's Object class methods).

**Q14. What is printed?**
```java
Optional<String> o = Optional.of("Hi");
System.out.println(o);
```
`Optional[Hi]`.

**Q15. What happens here?**
```java
String s = null;
Optional<String> o = Optional.of(s);
```
Throws `NullPointerException` immediately, right at the `Optional.of(s)` call — `of()` does NOT tolerate null, unlike `ofNullable()`.

**Q16. What is the output?**
```java
Optional<String> name = Arrays.asList("Navin", "Lami", "John")
        .stream()
        .filter(s -> s.contains("x"))
        .findFirst();
System.out.println(name.orElse("Not Found"));
```
`Not Found` — none of "Navin", "Lami", "John" contain a lowercase "x", so the Optional is empty and orElse's fallback is used.

**Q17. Is Optional meant to be used as a class FIELD or METHOD PARAMETER?**
No — the common convention is to use Optional only as a RETURN TYPE for methods that may legitimately have no result. Using it as a field or parameter is generally discouraged (adds unnecessary wrapping/unwrapping overhead and isn't its intended use case).

**Q18. What's the difference between `name.get()` after checking `isPresent()` versus just calling `orElseThrow()`?**
Functionally almost identical for the empty case (both can lead to an exception), but `orElseThrow()` is more concise — it combines the check and the unsafe unwrap into one expression, and `orElseThrow(supplier)` lets you throw a MEANINGFUL custom exception instead of the generic NoSuchElementException.

---
## QUICK REVISION
- Optional<T> (Java 8): holds a value OR is empty — introduced to avoid NullPointerException
- findFirst()/findAny() always return Optional<T>, never T directly
- .get() on an empty Optional throws NoSuchElementException — avoid calling it blindly
- orElse(default) = safe unwrap with a fallback, no exception
- orElseGet(supplier) = like orElse but fallback computed lazily, only if needed
- ifPresent(consumer) = run an action only if a value exists
- map()/filter() on Optional = transform/filter safely, stays empty if it was empty
- Optional.of(x) throws NPE if x is null | Optional.ofNullable(x) safely handles null -> empty
- Use Optional mainly as a METHOD RETURN TYPE, not as a field or parameter
- Printing an Optional shows Optional[value] or Optional.empty (overridden toString())