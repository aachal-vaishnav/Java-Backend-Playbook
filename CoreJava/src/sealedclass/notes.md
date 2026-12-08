# TOPIC 16: SEALED CLASSES AND INTERFACES
(sealed, non-sealed, permits keywords — Java 17 feature)

---

## ⚠️ CORRECTIONS / CLARIFICATIONS ON YOUR CODE
- Your code is CORRECT and compiles as written — nice example to learn from directly.
- One subtlety worth flagging: `sealed class A extends Thread permits B, C` restricts WHO CAN EXTEND `A` (only B and C), but has nothing to do with `A` itself extending `Thread` (Topic 9) — those are two separate relationships. `sealed` controls the class's OWN subclasses, not its superclass.
- All classes/interfaces permitted in a `permits` clause MUST be in the same package or same module as the sealed type, unless explicitly handled with modules — in your example, A, B, C, D, X, Y are all in package `sealedclass`, so this naturally satisfies the rule.
- `class D extends B` is allowed ONLY because `B` is marked `non-sealed` — if `B` were `sealed` or `final` instead, `D extends B` would be a COMPILE ERROR.

---

## 1. WHAT ARE SEALED CLASSES? (Java 17 feature)

- A **sealed class/interface** RESTRICTS which other classes/interfaces are allowed to extend or implement it.
- Normally in Java, ANY class can extend any non-final class (Topic 5's inheritance). Sealed classes let the AUTHOR of a class explicitly control and LIMIT the complete set of subclasses — a middle ground between:
    - `final` (NO subclasses allowed at all)
    - A normal open class (ANY class can extend it)
    - `sealed` (ONLY a specific, named list of classes can extend it)

### Why would you want this?
- You get a closed, KNOWN set of subtypes — useful for modeling a fixed set of possibilities (e.g., a `Shape` that can ONLY be `Circle`, `Square`, or `Triangle` — nothing else).
- This enables the compiler to do EXHAUSTIVE checks later (e.g., in a `switch` on sealed types, the compiler can confirm you've covered every possible subtype, with no `default` needed).
- It gives better API design control — library authors can prevent unexpected, uncontrolled extension of their classes by outside code.

## 2. THE THREE KEYWORDS

| Keyword | Meaning |
|---|---|
| `sealed` | This class/interface can ONLY be extended/implemented by classes named in its `permits` clause |
| `permits` | Lists the EXACT classes allowed to extend/implement this sealed type |
| `non-sealed` | Used on a PERMITTED SUBCLASS to "re-open" it — removes the restriction, allowing ANY class to extend it further |

### Every direct subclass of a sealed class MUST be exactly one of these three:
| Modifier on the subclass | Meaning |
|---|---|
| `final` | This subclass cannot be extended further — chain of inheritance stops here |
| `sealed` | This subclass is ALSO sealed — it must have its OWN `permits` list for its children |
| `non-sealed` | This subclass REMOVES the restriction — now ANY class can extend it, as normal Java |

This is a COMPILE-TIME rule: Java forces every class listed in `permits` to explicitly pick one of these three, so there's never ambiguity about whether the hierarchy stays closed or opens back up.

## 3. YOUR CODE, EXPLAINED LINE BY LINE

```java
package sealedclass;

sealed class A extends Thread permits B, C {
    // A is sealed: ONLY B and C are allowed to extend A, nobody else
    // A extending Thread (Topic 9) is unrelated to the sealing — that's A's own superclass
}

non-sealed class B extends A {
    // B is one of A's permitted subclasses
    // B is marked non-sealed: this REMOVES the restriction for B's own children
    // -> ANY class can now extend B freely, as normal Java inheritance
}

final class C extends A {
    // C is A's other permitted subclass
    // C is marked final: NO class can extend C — the hierarchy ends here
}

class D extends B {
    // ALLOWED, because B is non-sealed, so B behaves like a normal open class
    // If B were sealed or final instead, this line would be a COMPILE ERROR
}

sealed interface X permits Y {
    // X is a sealed interface: ONLY Y is allowed to implement/extend it
}

non-sealed interface Y extends X {
    // Y is X's permitted sub-interface, marked non-sealed
    // -> ANY interface or class can now extend/implement Y freely
}

public class SealedClass {
    public static void main(String[] args) {
        // empty — this file is purely demonstrating the sealed hierarchy itself
    }
}
```

### The hierarchy this creates
```
             Thread
               |
         sealed class A  (permits B, C)
            /        \
   non-sealed B      final C
      |                 |
   class D          (no further subclasses allowed)
 (and ANY other
  class, since B
  is non-sealed)


sealed interface X  (permits Y)
         |
non-sealed interface Y
         |
   (ANY interface/class can
    extend/implement Y)
```

## 4. RULES SUMMARY

1. A sealed class/interface MUST have a `permits` clause listing its allowed direct subclasses/sub-interfaces (unless all permitted subclasses are defined in the SAME FILE, in which case `permits` can be omitted — Java infers it from the file).
2. Every class/interface named in `permits` MUST be `final`, `sealed`, or `non-sealed` — no exceptions, this is enforced by the compiler.
3. All permitted subclasses must be in the same MODULE (or same PACKAGE, if no module system is used) as the sealed superclass.
4. A `sealed` class can still be `abstract` (Topic 5) — sealing and abstraction are independent concepts; a sealed class controls WHO can extend it, abstract controls whether it can be instantiated.
5. `non-sealed` effectively "opens the door back up" — once a sealed hierarchy reaches a `non-sealed` class, inheritance becomes completely normal and unrestricted again from that point downward.
6. Interfaces follow the exact same rules as classes for sealing (`sealed interface ... permits ...`, implementing types must be `final`, `sealed`, or `non-sealed`).

## 5. REAL-WORLD USE CASE

Sealed classes shine when modeling a FIXED, KNOWN set of types — for example, representing shapes, payment methods, or API response states:

```java
sealed interface Shape permits Circle, Square, Triangle {}

final class Circle implements Shape {
    double radius;
}
final class Square implements Shape {
    double side;
}
final class Triangle implements Shape {
    double base, height;
}
```
With sealed types like this, a `switch` expression (Topic 3) that handles ALL permitted subtypes doesn't even need a `default` case — the compiler KNOWS these are the only possible types and can verify every case is covered:
```java
double area(Shape s) {
    return switch (s) {
        case Circle c -> Math.PI * c.radius * c.radius;
        case Square sq -> sq.side * sq.side;
        case Triangle t -> 0.5 * t.base * t.height;
        // no default needed — compiler knows these 3 are the ONLY possible Shape subtypes
    };
}
```
This is the main practical payoff: safer, more exhaustive code when working with a deliberately closed set of types.

---

## 6. INTERVIEW Q&A

### Basic
**Q1. What is a sealed class? Which Java version introduced it?**
A class that restricts which other classes are allowed to extend it, using the `sealed` modifier and a `permits` clause. Introduced as a standard feature in Java 17.

**Q2. What does the permits clause do?**
It explicitly lists the exact classes/interfaces allowed to extend or implement a sealed class/interface — no other class can extend it.

**Q3. What three options does a permitted subclass have?**
It must be declared `final` (no further subclassing), `sealed` (continues the restriction with its own permits list), or `non-sealed` (removes the restriction, opens it back up to normal inheritance).

**Q4. Can a sealed class be extended by a class not listed in permits?**
No — this is a compile-time error. Only the classes explicitly named in `permits` are allowed.

**Q5. What does non-sealed mean?**
It marks a permitted subclass as "reopened" — from that point, ANY class can extend it, just like normal, unrestricted Java inheritance.

### Intermediate
**Q6. Can sealed classes be used with interfaces too?**
Yes. `sealed interface X permits Y` works exactly the same way — Y must then be `final`, `sealed`, or `non-sealed`.

**Q7. Do all permitted subclasses need to be in the same file as the sealed class?**
Not necessarily in the same FILE, but they must be in the same MODULE (or same PACKAGE without modules) as the sealed type.

**Q8. Can you omit the permits clause?**
Yes, if ALL the permitted subclasses are defined in the SAME source file as the sealed class — the compiler infers the list automatically in that case.

**Q9. Can a sealed class be abstract?**
Yes. Sealing (who can extend) and abstraction (whether it can be instantiated, Topic 5) are independent features and can be combined freely.

**Q10. What is the main benefit of sealed classes in a switch expression?**
The compiler can verify EXHAUSTIVE coverage of all possible subtypes, so a switch over a sealed type's subtypes doesn't need a default case — safer and more maintainable than relying on inheritance alone.

**Q11. If class A is sealed and permits B, and B is final, can a class D extend B?**
No. Since B is final, no class can extend it. Only if B were `non-sealed` would further subclassing like `D extends B` be allowed.

### Tricky
**Q12. Why would you choose sealed over simply making a class final?**
final blocks ALL subclassing completely. sealed allows CONTROLLED subclassing — a known, fixed, named set of subclasses — giving you the benefits of inheritance (polymorphism, Topic 5) while still keeping the hierarchy closed and predictable.

**Q13. Is this valid?**
```java
sealed class A permits B {}
class B extends A {}
```
No — compile error. B is listed in A's permits clause but doesn't declare itself as `final`, `sealed`, or `non-sealed` — this is mandatory for every permitted subclass.

**Q14. In your example, why can D extend B but nothing can extend C?**
Because B is marked `non-sealed` (reopens inheritance for B's children), while C is marked `final` (blocks all further inheritance). Both are valid, different choices for what to do with a permitted subclass.

**Q15. Can an interface be sealed and still be a functional interface (Topic 6)?**
Technically a sealed interface could have one abstract method and thus qualify as functional, but this is an unusual combination in practice — sealing is mainly used for modeling closed hierarchies of distinct types, not for single-method functional interfaces.

---
## QUICK REVISION
- sealed (Java 17): restricts which classes/interfaces can extend/implement a type
- permits: explicitly lists the allowed direct subclasses/sub-interfaces
- Every permitted subclass must be: final (stops here) | sealed (continues restriction) | non-sealed (reopens, normal inheritance from here on)
- permits can be omitted if all subclasses are in the SAME FILE
- All permitted types must be in the same module/package as the sealed type
- sealed and abstract are independent — can combine freely
- Interfaces follow identical rules: sealed interface ... permits ...
- Main real-world benefit: exhaustive switch expressions over a known, closed set of types, no default needed