# TOPIC 6: ENUMS, ANNOTATIONS, FUNCTIONAL INTERFACES, LAMBDA EXPRESSIONS
(Java Features)

---

## ⚠️ CORRECTIONS / CLARIFICATIONS TO MY ORIGINAL NOTES
- `@FunctionalInterface` gives a **compile-time ERROR**, not just a warning, if the interface has more than one abstract method.
- Enum constructors are **implicitly private** (or default-access, never public/protected), because you cannot create enum objects yourself with `new` — only the constants defined inside the enum exist.
- An enum **cannot extend** another class (it already secretly extends `java.lang.Enum`, and Java allows only single inheritance), but an enum **CAN implement one or more interfaces**.
- `ordinal()` returns the POSITION of the constant (starting from 0), based on declaration order — not a fixed "ID" you can rely on if the order changes later. Avoid using it for business logic (e.g. don't store `ordinal()` in a database).
- Serialization/deserialization is not really about "hard-drive" specifically — it means converting an object into a stream of bytes (to save to a file, send over a network, or store in a cache), and reconstructing it back into an object. Saving to disk is just one common use.
- The `s.getClass().getSuperclass()` output is `class java.lang.Enum`, confirming every enum silently extends `Enum`. If an enum constant has its own body (e.g. overrides a method), its actual runtime class is an anonymous subclass, but `getSuperclass()` on that would then give the enum type itself, not `Enum` directly.

---

## 1. ENUM (ENUMERATION)

### What is it?
- A special data type representing a FIXED set of constants. Real-world examples: days of the week, months, status codes (RUNNING, FAILED, SUCCESS).
- Declared with the `enum` keyword. Internally, **an enum is a class** — every enum implicitly extends `java.lang.Enum`.
- Because Java allows only single inheritance, an enum **cannot extend any other class**, but it **can implement interfaces**.
- Enum constants are implicitly `public static final`.

### Basic enum
```java
package javafeatures.enums;

enum Status {
    Running,   // ordinal 0
    Failed,    // ordinal 1
    Pending,   // ordinal 2
    Success    // ordinal 3
}

public class Enums {
    public static void main(String[] args) {
        Status pending = Status.Pending;
        Status failed  = Status.Failed;
        Status running = Status.Running;
        Status success = Status.Success;

        System.out.println(running);   // Running
        System.out.println(failed);    // Failed
        System.out.println(pending);   // Pending
        System.out.println(success);   // Success

        System.out.println(success.ordinal());   // 3

        Status[] value = Status.values();
        for (Status s : value) {
            System.out.println(s);
        }
        // Running
        // Failed
        // Pending
        // Success

        Status s = Status.Success;
        if (s == Status.Running)      System.out.println("All good");
        else if (s == Status.Pending) System.out.println("Please Wait");
        else if (s == Status.Failed)  System.out.println("Try Again");
        else                          System.out.println("Done");
        // Output: Done

        switch (s) {
            case Running -> System.out.println("All good");
            case Pending -> System.out.println("Please Wait");
            case Failed  -> System.out.println("Try Again");
            default      -> System.out.println("Done");
        }
        // Output: Done

        System.out.println(s.getClass().getSuperclass());   // class java.lang.Enum
    }
}
```

### Key enum methods
| Method | Purpose |
|---|---|
| `values()` | Returns an array of all constants, in declaration order |
| `ordinal()` | Returns the index (position) of the constant, starting from 0 |
| `name()` | Returns the constant's name as a String (exactly as declared) |
| `valueOf(String)` | Converts a matching String back into the enum constant (throws exception if not found) |
| `toString()` | Returns the name by default (can be overridden) |

- Comparing enum constants with `==` is safe and preferred over `.equals()`, because each constant is a single, unique object (a kind of built-in Singleton).
- In a `switch`, you write just the constant name (`Running`), NOT `Status.Running`, because Java already knows the type from the switch variable.

### Enum with constructor (enum with data/fields)
An enum can have fields, constructors and methods, just like a class — because it IS a class.

```java
package javafeatures.enums;

enum Laptop {
    MacBook(2000), XPS(2200), Surface, ThinkPad(1800);   // constants must come FIRST, ; required after them

    private int price;

    Laptop() { }                       // no-arg constructor (used by Surface)
    Laptop(int price) {
        this.price = price;
    }

    public int getPrice()        { return price; }
    public void setPrice(int p)  { this.price = p; }
}

public class Demo {
    public static void main(String[] args) {
        Laptop lap = Laptop.MacBook;
        System.out.println(lap + " " + lap.getPrice());
        // MacBook 2000

        for (Laptop laps : Laptop.values()) {
            System.out.println(laps + ":" + laps.getPrice());
        }
        // MacBook:2000
        // XPS:2200
        // Surface:0     (used no-arg constructor, price defaults to 0)
        // ThinkPad:1800
    }
}
```

### Rules to remember
- Enum constants MUST be listed first, before any fields/methods/constructors, and (if anything follows) end with a semicolon `;`.
- Enum constructors are always **private (or default access)** — never public or protected — because constants are the only instances that will ever exist.
- Each constant can optionally call a different constructor (some with price, `Surface` uses the no-arg one).
- An enum CANNOT be instantiated with `new Laptop()` from outside.

### Why use enum instead of `final` constants (like `public static final int RUNNING = 0;`)?
| Plain constants | Enum |
|---|---|
| Just int/String values, no type safety | Its own type, so you can't accidentally pass a wrong value |
| No built-in iteration | `values()` lets you loop over all constants |
| No attached behaviour | Can hold fields, methods, even different behaviour per constant |

---

## 2. ANNOTATIONS

### What is it?
- An annotation is **metadata** (extra information) attached to code, meant for the COMPILER or the RUNTIME — not for changing the program's logic directly.
- Written with `@` before a name: `@Override`, `@Deprecated`, `@FunctionalInterface`, etc.
- Purpose: let the developer tell their INTENTION to the compiler, so the compiler can catch mistakes early.

### The problem it solves
Some bugs are **logical errors** — the code compiles and runs fine, but does not do what you intended, and is hard to spot (e.g. a typo in a method name meant to override a parent method).

```java
package oops;

class An {
    public void showDataBelongToThis() {
        System.out.println("A show");
    }
}
class Bn extends An {
    // Meant to override, but the name has a typo ("Belongs" vs "Belong")
    public void showDataBelongsToThis() {
        System.out.println("B show");
    }
}
public class Annotations {
    public static void main(String[] args) {
        Bn obj = new Bn();
        obj.showDataBelongToThis();   // calls An's version — "B show" NEVER runs
        // Output: A show   (silently wrong, no error at all)
    }
}
```

### The fix: `@Override`
```java
class Bn extends An {
    @Override                              // tells the compiler: "this MUST override a parent method"
    public void showDataBelongToThis() {   // if the name/signature does not match, compiler gives an ERROR
        System.out.println("B show");
    }
}
```
- `@Override` makes a silent logical bug into a loud COMPILE-TIME error — much cheaper to fix than a runtime bug found later.

### Common built-in annotations
| Annotation | Meaning |
|---|---|
| `@Override` | This method must override a method from the parent/interface |
| `@Deprecated` | Marks a method/class as outdated; compiler warns if used |
| `@SuppressWarnings("...")` | Tells the compiler to ignore a specific warning |
| `@FunctionalInterface` | This interface must have exactly ONE abstract method (compile error otherwise) |

- In plain core Java, annotations are used sparingly. In frameworks like **Spring** and **Hibernate**, annotations are used HEAVILY (`@Autowired`, `@Entity`, `@RequestMapping`, etc.) to configure behaviour without writing boilerplate code.
- You can also create your own custom annotations (using `@interface`), typically consumed by frameworks via reflection.

---

## 3. TYPES OF INTERFACES
| Type | Description | Example |
|---|---|---|
| Normal | 2 or more abstract methods | `Comparable`, custom multi-method interfaces |
| Functional (SAM) | Exactly ONE abstract method (Single Abstract Method) | `Runnable`, `Comparator` (has default methods too, but one abstract) |
| Marker | Completely empty — no methods at all. Just "tags" a class for the compiler/JVM | `Serializable`, `Cloneable` |

### Marker interfaces and serialization
- **Serialization**: converting an object's data into a byte stream so it can be saved (to a file, database, or sent over a network).
- **Deserialization**: reconstructing the object back from that byte stream.
- Not every object is allowed to be serialized — a class must explicitly "opt in" by implementing the **marker interface** `Serializable`. Since it has no methods, it works purely as a flag/signal to the JVM: "this class is safe to serialize."

```java
class Employee implements java.io.Serializable {
    // now Employee objects CAN be serialized
}
```

---

## 4. FUNCTIONAL INTERFACES

### Definition
An interface with **exactly one abstract method** (SAM = Single Abstract Method). It can still have `default` and `static` methods with a body (Java 8+) — those don't count against the "one abstract method" rule.

```java
package javafeatures.enums;

@FunctionalInterface     // enforces: only ONE abstract method allowed here
interface A {
    void show();          // if a second abstract method is added, COMPILE ERROR
}

public class FunctionalInterfaces {
    public static void main(String[] args) {
        A obj = new A() {            // anonymous class implementing A
            public void show() {
                System.out.println("In Show");
            }
        };
        obj.show();                  // In Show
    }
}
```

### With a parameter
```java
package javafeatures.enums;

@FunctionalInterface
interface A {
    void show(int i);
}

public class FunctionalInterfaces {
    public static void main(String[] args) {
        A obj = new A() {
            public void show(int i) {
                System.out.println("In Show");
            }
        };

        A obj1 = (int i) -> {
            System.out.println("In Show");
            System.out.println("Multiple line");
        };

        A obj2 = (int i) -> System.out.println(i + 100);

        obj.show(5);    // In Show
        obj1.show(5);   // In Show
                         // Multiple line
        obj2.show(5);   // 105
    }
}
```

### Why `@FunctionalInterface` matters
- It is optional (a single-method interface works without it), but it acts as a SAFETY CHECK: if someone later adds a second abstract method by mistake, the compiler stops them immediately with an error, instead of silently breaking every lambda that uses this interface.

### Common built-in functional interfaces (java.util.function) — good for interviews
| Interface | Abstract method | Purpose |
|---|---|---|
| `Runnable` | `void run()` | No input, no output (a task) |
| `Function<T,R>` | `R apply(T t)` | Takes T, returns R |
| `Predicate<T>` | `boolean test(T t)` | Takes T, returns true/false |
| `Consumer<T>` | `void accept(T t)` | Takes T, returns nothing |
| `Supplier<T>` | `T get()` | Takes nothing, returns T |
| `Comparator<T>` | `int compare(T a, T b)` | Compares two objects |

---

## 5. LAMBDA EXPRESSIONS (Java 8+)

### Why introduced?
- Before Java 8, using a functional interface required a full **anonymous inner class**, which is verbose (a class declaration, method signature, braces) just to write one small piece of logic.
- **Lambda expressions** work ONLY with functional interfaces, and let you write just the logic, skipping the interface/method boilerplate. This also reduces the number of generated `.class` files (no separate anonymous class file).

### Syntax
```java
(parameters) -> expression;
(parameters) -> { statements; }
```

| Style | Example |
|---|---|
| No parameters | `() -> System.out.println("In Show");` |
| Single statement (expression) | `(i, j) -> i + j` |
| Multiple statements (block) | `(int i) -> { line1; line2; }` |
| Explicit parameter type | `(int i) -> ...` |
| Type inferred (common) | `(i) -> ...` or just `i -> ...` for one parameter |

### Basic example
```java
A obj1 = () -> System.out.println("In Show");

A obj1 = () -> {
    System.out.println("In Show");
    System.out.println("Multiple line");
};
```

### Full example: replacing anonymous class with lambda
```java
package javafeatures.enums;

@FunctionalInterface
interface Add {
    int add(int i, int j);
}

public class LambdaExpression {
    public static void main(String[] args) {
        Add obj = (i, j) -> i + j;     // no class, no method signature — just the logic
        int result = obj.add(5, 4);
        System.out.println(result);    // 9
    }
}
```

### Anonymous class vs Lambda
| | Anonymous inner class | Lambda expression |
|---|---|---|
| Works with | Any interface/abstract class | Only functional interfaces (SAM) |
| Verbosity | High (class + method signature) | Very low |
| Extra `.class` file generated | Yes | No (compiled differently, more efficient) |
| Can have multiple methods | Yes (if interface allows) | No — always exactly one method's logic |
| `this` refers to | The anonymous class itself | The enclosing class (lambda has no own `this`) |

---

## 6. INTERVIEW Q&A

### Enum
**Q1. What is an enum? Is it a class?**
A special type representing a fixed set of constants. Yes — internally every enum implicitly extends `java.lang.Enum`.

**Q2. Can an enum extend a class? Can it implement an interface?**
It cannot extend any class (already extends Enum, and Java allows only single inheritance). It CAN implement one or more interfaces.

**Q3. Can we create an object of an enum using `new`?**
No. Enum constants are the only instances, created automatically when the enum is loaded. Enum constructors are always private/default.

**Q4. What does ordinal() return? Is it safe to rely on?**
The zero-based position of a constant in declaration order. Not safe for storage/logic — if the declaration order changes, the ordinal changes too.

**Q5. Difference between name() and toString() for enums?**
name() always returns the exact declared constant name and cannot be overridden. toString() returns the same by default but CAN be overridden for custom display text.

**Q6. Can an enum have fields, constructors and methods?**
Yes. It behaves like a class — each constant can even pass different constructor arguments.

**Q7. Why is `==` safe for comparing enum constants?**
Each enum constant is a single, unique, static, final object (compiler-guaranteed singleton), so reference comparison always works correctly.

**Q8. What is the output of `Status.Success.getClass().getSuperclass()`?**
`class java.lang.Enum` — proving every enum secretly extends Enum.

### Annotations
**Q9. What is an annotation? What problem does it solve?**
Metadata that tells the compiler/runtime your intention. It converts silent logical bugs (like a typo'd override) into visible compile-time errors.

**Q10. What does @Override do?**
Tells the compiler this method is meant to override a parent/interface method. If the signature doesn't actually match anything, compilation fails.

**Q11. Give examples of built-in annotations.**
@Override, @Deprecated, @SuppressWarnings, @FunctionalInterface.

**Q12. Where are annotations used most heavily?**
In frameworks like Spring and Hibernate, for configuration (@Autowired, @Entity, @RequestMapping) instead of verbose XML/manual code.

**Q13. What is a marker interface? Give an example.**
An interface with no methods at all — it just "tags" a class to signal something to the JVM/compiler. Example: `Serializable`, `Cloneable`.

**Q14. What is serialization and deserialization?**
Serialization converts an object into a byte stream (to save or transmit it). Deserialization reconstructs the object from that byte stream.

### Functional Interfaces & Lambda
**Q15. What is a functional interface?**
An interface with exactly ONE abstract method (SAM). Can have default/static methods too. Example: Runnable, Comparator, your own single-method interfaces.

**Q16. What happens if you add a second abstract method to an interface marked @FunctionalInterface?**
Compile-time error — the annotation enforces the SAM rule.

**Q17. Can a lambda expression be used with any interface?**
No, only with a functional interface (single abstract method).

**Q18. What are the benefits of lambda expressions over anonymous classes?**
Less boilerplate, more readable, no extra .class file generated, cleaner code for simple behaviour.

**Q19. Write a lambda for an interface `Add { int add(int i, int j); }`.**
`Add obj = (i, j) -> i + j;`

**Q20. Does `this` inside a lambda refer to the lambda or the enclosing class?**
The enclosing class. Unlike an anonymous class (which has its own `this`), a lambda does not create a new scope for `this`.

**Q21. Name some built-in functional interfaces from java.util.function.**
Function<T,R>, Predicate<T>, Consumer<T>, Supplier<T>, Runnable, Comparator<T>.

### Tricky
**Q22. What is the output?**
```java
enum Status { A, B, C }
System.out.println(Status.B.ordinal());
```
1 (zero-based index; B is the second constant).

**Q23. Why must enum constants be declared before fields/methods, followed by a semicolon?**
Java's syntax requires the constant list first; the semicolon separates it from the rest of the class body (fields, constructors, methods).

**Q24. Is this valid?** `Laptop lap = new Laptop(1000);`
No. Enum constructors cannot be called with `new` from outside — enum instances are only the predefined constants.

**Q25. What is the output?**
```java
interface A { void show(); void run(); }
@FunctionalInterface
```
Compile error — @FunctionalInterface requires exactly one abstract method, but this interface has two.

**Q26. Can a functional interface have multiple default methods?**
Yes. Only the count of ABSTRACT methods must be exactly one; default and static methods don't count.

**Q27. What does the compiler actually check with @Override, and why is it "better to fail at compile time"?**
It checks that the annotated method truly matches a method signature in a parent class or interface. Fixing a compile error is cheap and immediate; a matching runtime bug might only surface in production, much later and more costly to fix.

---
## QUICK REVISION
- enum = fixed set of constants, secretly extends java.lang.Enum, cannot extend another class, can implement interfaces
- Enum constructors: always private/default, called only for the fixed constants
- values() → all constants | ordinal() → index (0-based) | name() → exact constant name
- Annotation = metadata for compiler/runtime, turns silent logic bugs into compile errors
- @Override → checks the method truly overrides something
- Interface types: Normal (2+ methods), Functional/SAM (exactly 1), Marker (0 methods, e.g. Serializable)
- Functional interface = exactly one abstract method, enforced by @FunctionalInterface
- Lambda works only with functional interfaces: (params) -> expression / { statements }
- Lambda vs anonymous class: lambda is shorter, no extra class file, `this` = enclosing class