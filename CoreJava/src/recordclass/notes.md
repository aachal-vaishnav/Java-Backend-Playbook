# TOPIC 17: RECORD CLASSES IN JAVA
(record keyword — Java 16 feature, immutable data carriers)

---

## ⚠️ CORRECTIONS / CLARIFICATIONS ON YOUR CODE
- Your commented-out plain class is an EXCELLENT demonstration of exactly what a record replaces — keep comparing against it, it makes the concept click.
- "this class can not extends any other class as it is already extends record class" — precisely correct: every record IMPLICITLY extends `java.lang.Record` (similar to how every enum implicitly extends `java.lang.Enum`, Topic 6). Since Java allows only single inheritance, a record cannot extend anything else.
- "implement interface is acceptable" — correct, a record CAN implement one or more interfaces, exactly like a normal class or enum.
- "methods - normal, static, static variable, but not instance variable" — correct and important: a record CANNOT declare its own extra INSTANCE fields beyond what's in its header (the id, name part). All the data a record holds must be declared in that header — this is the entire point of a record (a fixed, declared-once data shape).
- Your compact constructor (`public Me { if(id==0) ... }`) is called the **canonical constructor in compact form** — you named it correctly as "canonical constructor." It validates/normalizes fields WITHOUT needing to repeat `this.id = id; this.name = name;` — that assignment still happens automatically, after your validation code runs.

---

## 1. WHAT IS A RECORD? (Java 16 feature, officially standard)

- A **record** is a special kind of class designed PURELY to carry/hold data — nothing more.
- Introduced to eliminate the massive BOILERPLATE needed for a simple data-holding class: private final fields, a constructor, getters, `toString()`, `equals()`, `hashCode()` — all of which you had to hand-write before (as shown in your commented-out plain class).

### The problem records solve
Before records, a simple "data carrier" class like `Me` needed ALL of this, written manually:
```java
class Me {
    private final int id;
    private final String name;

    public Me(int id, String name) {
        this.id = id;
        this.name = name;
    }

    public int getId() { return id; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return "Me{" + "id=" + id + ", name='" + name + '\'' + '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Me me = (Me) o;
        return id == me.id && Objects.equals(name, me.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name);
    }
}
```
A record replaces ALL of this with ONE LINE:
```java
record Me(int id, String name) { }
```
The compiler AUTOMATICALLY generates: private final fields, a constructor, accessor methods, `toString()`, `equals()`, and `hashCode()` — exactly matching the behaviour of the hand-written version above.

## 2. WHAT THE COMPILER GENERATES AUTOMATICALLY

| What record declares | What the compiler generates |
|---|---|
| `record Me(int id, String name)` | Two `private final` fields: `id`, `name` |
| | A **canonical constructor**: `Me(int id, String name)`, assigning both fields |
| | Accessor methods: `id()` and `name()` — NOT `getId()`/`getName()` (different naming convention) |
| | `toString()` — formatted as `Me[id=1, name=Aachal]` |
| | `equals()` — compares ALL fields for equality |
| | `hashCode()` — based on ALL fields |

### Accessor method naming — important difference from normal classes
```java
Me me = new Me(1, "Aachal");
System.out.println(me.id());      // NOT me.getId() — records use the field name directly, no "get" prefix
System.out.println(me.name());    // NOT me.getName()
```
This is a deliberate, different convention from the usual JavaBean-style `getX()`/`setX()` (Topic 5's encapsulation pattern).

## 3. IMMUTABILITY — THE CORE PURPOSE

- Every field in a record is **implicitly `private final`** — you don't write `final` yourself, the compiler adds it.
- Because the fields are final, once a record object is created, its data CANNOT CHANGE — it is fully **immutable** (Topic 9 connects here: immutable objects are naturally thread-safe, since there's no mutable state for threads to race over).
- There are NO setter methods generated — only accessors (getters, without the "get" prefix).
- This makes records ideal for: data transfer objects (DTOs), API response/request bodies, simple value-holding objects (coordinates, money amounts, configuration values) — anything that should just CARRY data without being changed after creation.

```java
Me me = new Me(1, "Aachal");
// me.id = 5;        // COMPILE ERROR — no such field access, and it's final anyway
// there is no me.setId(5) — no setter exists at all
```

## 4. THE CANONICAL CONSTRUCTOR

### Default behaviour (implicit)
If you don't write ANY constructor, the compiler creates one matching the record header exactly, assigning each parameter to its matching field:
```java
record Me(int id, String name) { }
// implicitly generates:
// public Me(int id, String name) {
//     this.id = id;
//     this.name = name;
// }
```

### Compact canonical constructor (your example) — for validation
When you want to VALIDATE or NORMALIZE the incoming values before they're stored, you write a **compact constructor** — notice: NO parameter list, NO `this.id = id;` assignment needed, since that still happens automatically AFTER your code runs.

```java
package newclasses.recordclass;

record Me(int id, String name) {
    // compact canonical constructor
    public Me {
        if (id == 0) throw new IllegalArgumentException("Id can not be 0");
        // after this validation runs, Java automatically does:
        // this.id = id;
        // this.name = name;
    }
}
```
- This is the KEY feature for making records useful beyond trivial data holding — you can ENFORCE rules (non-null checks, range checks, trimming strings) right at construction time, while still keeping all the automatic boilerplate.

### Full (overloaded) canonical constructor — alternative style
You can also write the FULL constructor explicitly (with parameters and manual assignment) if you want more control, though compact form is preferred when you're only adding validation:
```java
record Me(int id, String name) {
    public Me(int id, String name) {        // full form, must assign manually
        if (id == 0) throw new IllegalArgumentException("Id can not be 0");
        this.id = id;
        this.name = name;
    }
}
```

### Additional (non-canonical) constructors
A record can also have EXTRA overloaded constructors, as long as they eventually delegate to the canonical one with `this(...)`:
```java
record Me(int id, String name) {
    public Me(String name) {
        this(1, name);         // must call the canonical constructor
    }
}
```

## 5. PROGRAM, EXPLAINED

```java
package newclasses.recordclass;

record Me(int id, String name) {
    public Me {
        if (id == 0) throw new IllegalArgumentException("Id can not be 0");
    }
}

public class RecordClass {
    public static void main(String[] args) {
        Me me = new Me(1, "Aachal");
        System.out.println(me);              // Me[id=1, name=Aachal]  (auto-generated toString)

        Me mee = new Me(1, "Aachal");
        System.out.println(mee);             // Me[id=1, name=Aachal]

        System.out.println(me.equals(mee));   // true — equals() compares FIELD VALUES, not references

        System.out.println(me.id());          // 1
        System.out.println(me.name());        // Aachal

        // Me bad = new Me(0, "X");    // throws IllegalArgumentException: Id can not be 0
    }
}
```
- `me.equals(mee)` returns `true` even though they are TWO SEPARATE OBJECTS (`me != mee` would be `true`, since `==` compares references, Topic 5) — because the auto-generated `equals()` compares the actual DATA inside (id and name), exactly like your commented-out hand-written version did.
- This is a big advantage over a normal class WITHOUT an overridden `equals()` — there, `equals()` would default to reference comparison (Topic 5's Object class) and incorrectly return `false` for two objects with identical data.

## 6. WHAT A RECORD CAN AND CANNOT DO

| Allowed | Not allowed |
|---|---|
| Implement interfaces (`record Me(...) implements Printable`) | Extend another class (already implicitly extends `java.lang.Record`) |
| Declare static fields | Declare additional INSTANCE fields beyond the header |
| Declare static methods | Declare instance fields in the body outside the header |
| Declare normal instance methods (extra behaviour) | Make the auto-generated fields non-final |
| Override generated methods (toString, equals, hashCode) if needed | — |
| Have a compact or full canonical constructor, plus extra overloaded constructors | — |

```java
record Me(int id, String name) implements Comparable<Me> {
    static int count = 0;                    // static field: allowed

    static void printCount() {                // static method: allowed
        System.out.println(count);
    }

    public String greet() {                   // normal instance method: allowed
        return "Hello, " + name;
    }

    @Override
    public int compareTo(Me other) {           // overriding an interface method: allowed
        return this.id - other.id;
    }

    @Override
    public String toString() {                 // overriding the auto-generated toString: allowed
        return "Custom: " + name;
    }
}
```

## 7. RECORD vs NORMAL CLASS vs ENUM — QUICK COMPARISON

| | Normal class | Record | Enum |
|---|---|---|---|
| Purpose | General-purpose object | Pure data carrier | Fixed set of constants |
| Fields | Mutable or immutable, your choice | Always implicitly private final | Constants are implicitly public static final |
| Boilerplate | You write constructor, getters, toString, equals, hashCode | All auto-generated from the header | You write constructor for fields, if any |
| Can extend a class? | Yes | No (implicitly extends Record) | No (implicitly extends Enum) |
| Can implement interfaces? | Yes | Yes | Yes |
| Instantiation | `new ClassName()` freely | `new RecordName(args)` — immutable once created | Cannot use `new`; only predefined constants exist |

---

## 8. INTERVIEW Q&A

### Basic
**Q1. What is a record? Which Java version introduced it?**
A special class designed purely to hold immutable data, introduced as a standard feature in Java 16. It eliminates boilerplate by auto-generating fields, a constructor, accessors, toString(), equals(), and hashCode().

**Q2. What does the compiler automatically generate for a record?**
Private final fields matching the header, a canonical constructor, accessor methods (named after the fields, no "get" prefix), toString(), equals(), and hashCode().

**Q3. Are record fields mutable?**
No. Every field in a record is implicitly private and final — once created, a record's data cannot change. There are no setters.

**Q4. What is the naming convention for a record's accessor methods?**
Same as the field name, with no "get" prefix: `id()` and `name()`, not `getId()`/`getName()`.

**Q5. Can a record extend another class?**
No. Every record implicitly extends `java.lang.Record`, and since Java allows only single inheritance, it can't extend anything else.

**Q6. Can a record implement an interface?**
Yes, a record can implement one or more interfaces, just like a normal class.

### Intermediate
**Q7. What is a canonical constructor?**
The constructor matching the record's header exactly (same parameters in the same order). If you don't write one, the compiler generates it implicitly, assigning each parameter to its matching field.

**Q8. What is a compact canonical constructor? Why use one?**
A canonical constructor written WITHOUT a parameter list or manual field assignments — used to add validation/normalization logic. The field assignments still happen automatically, right after your custom code runs.

**Q9. Can a record have additional fields beyond its header?**
Not additional INSTANCE fields — only the fields declared in the header exist as instance data. It CAN have additional STATIC fields.

**Q10. Can a record have more than one constructor?**
Yes — extra (non-canonical) constructors are allowed, but they must eventually delegate to the canonical constructor using `this(...)`.

**Q11. Why does `me.equals(mee)` return true for two separately created objects?**
Because the auto-generated `equals()` compares the actual field VALUES (id and name), not object references — unlike the default `Object.equals()` (Topic 5), which compares references.

**Q12. Can you override the auto-generated methods (toString, equals, hashCode) in a record?**
Yes. Writing your own version of any of these in the record body simply replaces the compiler-generated one.

**Q13. Why are records considered good for multithreading?**
Because they are immutable — once created, their data never changes, so there's no shared mutable state for multiple threads to race over (Topic 9's race condition problem simply doesn't apply).

### Tricky
**Q14. Will this compile?**
```java
record Point(int x, int y) {
    private int z;
}
```
No. A record cannot declare additional INSTANCE fields beyond its header — only static fields are allowed in the body.

**Q15. Will this compile?**
```java
record Point(int x, int y) extends Object {
}
```
No. A record cannot have an explicit `extends` clause at all — it already implicitly extends `java.lang.Record`, and this is not something you can override or add to.

**Q16. What's the output?**
```java
record Me(int id, String name) {
    public Me {
        if (id == 0) throw new IllegalArgumentException("Id can not be 0");
    }
}
Me m = new Me(0, "Test");
```
Throws `IllegalArgumentException: Id can not be 0` at the moment of construction — the compact constructor's validation runs before the object is fully created.

**Q17. Is this valid inside a record?**
```java
record Me(int id, String name) {
    public Me(String name) {
        this.name = name;   // without calling this(...) first
    }
}
```
No — compile error. Any additional (non-canonical) constructor in a record MUST call the canonical constructor via `this(...)` as its first statement, it cannot assign fields directly itself.

**Q18. What does toString() print by default for `new Me(1, "Aachal")`?**
`Me[id=1, name=Aachal]` — note the square brackets and the field-name=value format, which is the record's specific auto-generated toString() style (different from a hand-written one like `Me{id=1, name='Aachal'}`).

---
## QUICK REVISION
- record (Java 16): a class purely for holding immutable data, eliminates boilerplate
- Auto-generated: private final fields, canonical constructor, accessors (no "get" prefix), toString(), equals(), hashCode()
- All fields implicitly private final — no setters, fully immutable once created
- Accessor naming: id(), name() — NOT getId(), getName()
- Cannot extend a class (implicitly extends java.lang.Record) | CAN implement interfaces
- Cannot add extra INSTANCE fields beyond the header | CAN add static fields/methods and normal instance methods
- Canonical constructor: matches the header exactly; compact form skips parameter list and manual assignment, used for validation
- Extra constructors must delegate to the canonical one via this(...)
- equals()/hashCode() compare actual field VALUES, not references — unlike default Object behaviour
- Immutability makes records naturally thread-safe — no shared mutable state to race over