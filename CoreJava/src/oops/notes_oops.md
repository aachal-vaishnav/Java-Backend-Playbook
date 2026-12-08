# TOPIC 5: OBJECT-ORIENTED PROGRAMMING (OOPs) IN JAVA
(Class, Object, Methods, Overloading, Encapsulation, this, Constructors, static, Inheritance, super, Packages, Access Modifiers, Polymorphism, final, Object class, Type casting, Wrapper classes, Abstract class, Inner classes, Interface)

---

## ⚠️ CORRECTIONS / CLARIFICATIONS TO MY ORIGINAL NOTES
1. **One public class per file**: a .java file can have only ONE public class, and the file name must match it (Classes.java → public class Classes). It does not have to be the class with main(). Other classes in the file must be non-public.
2. **Code error**: `public void playMusic(){44` has a stray `44`. This is a compile error. Remove it.
3. **Constructors**: the DEFAULT constructor is the no-argument constructor the COMPILER adds only if I write no constructor at all. Its access is the same as the class's. Correct categories: default (compiler-made), no-argument (written by me), parameterized. Once I write any constructor, Java stops adding the default one.
4. **main() is static**: it is not a "deadlock". It is a chicken-and-egg problem: to call a non-static main we need an object, but no object exists until some code runs.
5. **Static methods can't use instance variables** because a static method belongs to the class and there is no object (no `this`) when it runs. It is not because "all objects would share the value".
6. **Inheritance creates ONE object, not two**: when `new B()` runs, the parent constructor A() runs first, but there is a single B object (which contains the A part).
7. **"Multilevel by class -> ambiguity"** in my note should be **MULTIPLE inheritance** (a class extending two classes). The problem is called the **diamond problem**. "Simple" inheritance is usually called **single** inheritance.
8. **hashCode() is NOT a cryptographic or alphanumeric hash.** It returns a 32-bit `int`. The hex text in `oops.Exam@5f184fc6` comes from `Integer.toHexString(hashCode())`.
9. **ObjectClass program**: Exam already overrides toString() (returns "hey"), so BOTH println(e) lines print `hey`. The `oops.Exam@...` output only appears when toString() is NOT overridden.
10. **TypeCastOOPs program crashes**: `(B3) new A3()` compiles but throws `ClassCastException` at runtime, because the real object is A3. Correct downcast: create a B3 object, store it in an A3 reference, then cast back (see section 14).
11. **Demo (inheritance) program**: `r4` and `r5` both call `c.div(12,2)`. I probably meant `c.power(12,2)` for r5. Output of my version: 14, 10, 24, 6, 6.
12. **MongoDB**: the artifact is named `mongodb-driver-sync` (with hyphens), not "mongodb.driver-sync". It is added as a dependency (Maven/Gradle), then imported.
13. **Protected**: accessible in the same package AND in subclasses of other packages (not just the other-package subclass).
14. **Abstract class sentence fixed**: an ABSTRACT CLASS can contain both abstract and concrete methods. An abstract method can exist only inside an abstract class (or an interface).
15. **Static nested class**: a top-level (outer) class can never be static. Only a NESTED (inner) class can.
16. **Interface methods**: are public and abstract by default (Java 8+ also allows default, static and private methods).
17. **Same class names in one package**: my versions of A/B (inheritence package), Human2 and Interfaces (oops package) repeat the same class names. Keep one version per package/file, or the compiler reports "duplicate class".
18. **super() / this() must be the FIRST statement** of a constructor, so they cannot be used together in the same constructor.
19. **Objects live in the heap**, and the variable that holds the reference lives in the stack. The JVM creates the object when `new` executes at runtime.

---

## 1. WHAT IS OOP?
- OOP = Object-Oriented Programming: design software as a set of **objects** that interact.
- An object has **properties (data / fields)** and **behaviour (functions / methods)**. "Every object knows something and does something."
- Real-life example: Car → properties: colour, speed | behaviour: drive(), brake().

### The 4 pillars of OOP
| Pillar | One-line meaning | Java tool |
|---|---|---|
| Encapsulation | Hide data, expose it only through controlled methods | private + getters/setters |
| Inheritance | Child class reuses the parent's features | extends |
| Polymorphism | One name, many forms | overloading, overriding |
| Abstraction | Show WHAT it does, hide HOW | abstract class, interface |

## 2. CLASS AND OBJECT
| Class | Object |
|---|---|
| Blueprint / template / design | Actual thing built from the blueprint |
| Logical (no memory for data until used) | Physical (takes memory in the heap) |
| Declared once | Many objects from one class |
| Example: plan of a house | Example: real house |

### How it works in Java
```
Class file (.java) -> javac -> bytecode (.class) -> JVM loads it -> object created in heap memory
```
- The `new` keyword asks the JVM to: (1) allocate memory in the heap, (2) run the constructor, (3) return a reference to the object.

```java
ClassName obj;            // declaration: only a reference variable (points to nothing yet, null)
obj = new ClassName();    // object creation: memory allocated, reference stored in obj
ClassName obj2 = new ClassName();   // both steps together
```

### Anonymous object
`new ClassName();` creates an object with NO reference variable. It can be used only once, right there.
```java
new Calculator().add(2, 3);   // object used once and then becomes garbage
```

### Program
```java
package oops;

class DesignCal {                              // class (blueprint), not public
    public int add(int num1, int num2) {
        return num1 + num2;
    }
}

public class Classes {                         // public class, file name Classes.java
    public static void main(String[] args) {
        DesignCal desObj = new DesignCal();    // object creation
        int a = 4, b = 5;
        int res = desObj.add(a, b);
        System.out.println(res);               // Output: 9
    }
}
```

## 3. METHODS
A method is a block of code that performs a task and can be reused.

Syntax: `accessModifier returnType methodName(parameters) { body }`

| Part | Example | Meaning |
|---|---|---|
| Access modifier | public | Who can call it |
| Return type | int, String, void | What it gives back (void = nothing) |
| Name | add | camelCase |
| Parameters | (int a, int b) | Input |
| return | return a + b; | Sends a value back and ends the method |

```java
package oops;

class Computer {
    public void playMusic() {                   // void: returns nothing
        System.out.println("Music playing");
    }
    public String getMePen(int money) {         // returns a String
        if (money >= 10) return "Pen";
        return "Nothing";
    }
}

public class Methods {
    public static void main(String[] args) {
        Computer c = new Computer();
        c.playMusic();                          // Music playing
        String s = c.getMePen(10);
        System.out.println(s);                  // Pen
    }
}
```
- A method with a return type MUST return a value on every path.
- Java is pass-by-value: a copy of the argument is passed (for objects, a copy of the reference).

## 4. METHOD OVERLOADING
Same method name, DIFFERENT parameter list (number, type or order of parameters) in the same class.
- Return type alone is NOT enough to overload.
- Resolved at COMPILE time (compile-time polymorphism / early binding).

```java
package oops;

class Calculator {
    public int add(int n1, int n2, int n3) { return n1 + n2 + n3; }
    public int add(int n1, int n2)         { return n1 + n2; }
    public double add(double n1, int n2)   { return n1 + n2; }
}

public class MethodOverloading {
    public static void main(String[] args) {
        Calculator ca = new Calculator();
        int a = ca.add(12, 23, 13);      // 3-arg version
        int b = ca.add(12, 32);          // 2-int version
        double c = ca.add(12.223, 12);   // (double, int) version
        System.out.println(a);           // 48
        System.out.println(b);           // 44
        System.out.println(c);           // 24.223
    }
}
```
- Which version runs is decided by the arguments. If there is no exact match, Java tries widening (int -> long -> float -> double).
- Real examples: `System.out.println()` is overloaded for int, String, char, etc.

## 5. ENCAPSULATION
- Binding data and the methods that work on it into one unit (class), and RESTRICTING direct access to the data.
- Analogy: a medicine capsule. The powder (data) is sealed inside. You take it only through the capsule (methods).
- How: make fields **private**, give **public getters** (read) and **setters** (write). Validation rules go inside them.

```java
package oops;

class Human {
    private int age;          // only this class can touch these directly
    private String name;

    public int getAge()  { return age; }
    public String getName() { return name; }

    public void setAge(int age)     { this.age = age; }
    public void setName(String name) { this.name = name; }
}

public class Encapsulation {
    public static void main(String[] args) {
        Human h = new Human();
        // h.age = 22;    // ERROR: age has private access (no security if it was public)
        h.setAge(22);
        h.setName("Aachal");
        System.out.println(h.getAge() + " " + h.getName());   // 22 Aachal
    }
}
```
Benefits: data security, validation control (e.g. reject negative age in setAge), flexibility to change internals, read-only fields (only getter, no setter).

### `this` keyword
- `this` = reference to the CURRENT object (the object that is calling the method).
- Main use: separate the instance variable from a local variable/parameter with the same name.
  In `this.age = age;` the left `age` is the field, the right `age` is the parameter.
- Other uses: `this()` calls another constructor of the same class; `this` can be passed or returned.
- Without `this`, `age = age;` just assigns the parameter to itself and the field stays 0.

## 6. CONSTRUCTORS
A special method that INITIALIZES an object at the time of creation.

Rules:
- Same name as the class.
- NO return type (not even void).
- Runs automatically when `new` is used.
- Can have an access modifier. Can be overloaded.
- Not inherited. Cannot be static, final or abstract.
- If NO constructor is written, the compiler adds a **default constructor** (`public Human(){}`, no arguments, does nothing except call super()).
- Without a constructor, fields get default values: int = 0, double = 0.0, boolean = false, char = '\u0000', reference/String = null.

| Type | Meaning |
|---|---|
| Default | Added by compiler when no constructor exists |
| No-argument | Written by the programmer, takes no parameters |
| Parameterized | Takes parameters to set values during creation |

```java
package oops;

class Human1 {
    private int age;
    private String name;

    Human1() {                                   // no-argument constructor
        System.out.println("Constructor");
    }
    Human1(int age, String name) {               // parameterized (constructor overloading)
        this.age = age;
        this.name = name;
    }
    public int getAge()  { return age; }
    public String getName() { return name; }
}

public class Constructors {
    public static void main(String[] args) {
        Human1 h1 = new Human1();                 // prints: Constructor
        Human1 h2 = new Human1(22, "Aachal");
        System.out.println(h2.getAge());          // 22
        System.out.println(h2.getName());         // Aachal
    }
}
```
- IMPORTANT: if I write only a parameterized constructor, `new Human1()` will NOT compile, because the default one is no longer generated.

## 7. STATIC KEYWORD
- `static` means the member belongs to the CLASS, not to any object. One copy is shared by all objects.
- Can be used on: variables, methods, blocks, nested classes.
- Access it with the CLASS name: `Mobile.name` (using an object works but gives a warning).

| | Instance member | Static member |
|---|---|---|
| Belongs to | Each object | The class |
| Copies | One per object | One in total |
| Access | Through an object | Through the class name |
| Memory | Heap (with the object) | Method area (loaded with class) |

### Rules
| Case | Allowed? | Reason |
|---|---|---|
| Non-static method uses a static variable | Yes | An object exists, and the class exists too |
| Static method uses a non-static variable/method directly | No | No object exists, no `this` |
| Static method uses instance data through an object passed in as a parameter | Yes | The object is provided explicitly |

### Why is main() static?
- The JVM must call main() to START the program, before any object exists.
- If main() were non-static, an object would be needed to call it, but objects are only created by code that runs inside main(). Static removes the need for an object.

### Static block
- `static { ... }` runs ONCE, when the class is loaded, before any object is created and before the constructor.
- Used to initialize static variables. A constructor is not suitable because it runs for EVERY object.

```java
package oops;

class Mobile {
    String brand;
    int price;
    static String name;                 // shared by all Mobile objects

    static {
        name = "Phone";                 // runs once when class loads
    }

    public void show() {
        System.out.println(brand + " " + price + " " + name);
    }

    public static void show1(Mobile obj) {
        // System.out.println(brand + " " + price);   // ERROR: non-static field in static context
        System.out.println(obj.brand + " " + obj.price);   // OK through the object
        System.out.println(name);
        System.out.println("in static method");
    }
}

public class StaticKeyword {
    public static void main(String[] args) {
        Mobile m = new Mobile();
        m.brand = "Apple";  m.price = 1500;

        Mobile m1 = new Mobile();
        m1.brand = "samsung";  m1.price = 1700;

        m.show();            // Apple 1500 Phone
        m1.show();           // samsung 1700 Phone

        Mobile.show1(m);     // Apple 1500 / Phone / in static method
        Mobile.show1(m1);    // samsung 1700 / Phone / in static method
    }
}
```
- If `Mobile.name = "Smartphone";` is set once, it changes for ALL objects.
- Static breaks the "pure OOP" idea because it works without objects.

## 8. INHERITANCE
- One class (child) acquires the fields and methods of another class (parent) using `extends`. Represents an **IS-A** relationship (Laptop IS-A Computer).
- Benefits: code reuse, easier maintenance, enables polymorphism.
- Child defines only the EXTRA features.

| Term | Other names |
|---|---|
| Parent | Super class, Base class |
| Child | Sub class, Derived class |

### Types
| Type | Meaning | Supported with classes? |
|---|---|---|
| Single | B extends A | Yes |
| Multilevel | C extends B extends A | Yes |
| Hierarchical | B and C both extend A | Yes |
| Multiple | C extends A and B | NO (with classes). Yes with interfaces |
| Hybrid | Mix of the above | Only through interfaces |

### Why no multiple inheritance with classes? (Diamond problem)
If A and B both have `show()` and C extends both, then `c.show()` is ambiguous: which one should be used? Java avoids this. Interfaces solve it because they only declare methods and the implementing class writes the one body.

### Program (multilevel: Calc -> AdvCal -> VAdvCal)
```java
package oops.inheritence;
public class Calc {
    public int add(int n1, int n2) { return n1 + n2; }
    public int sub(int n1, int n2) { return n1 - n2; }
}
```
```java
package oops.inheritence;
public class AdvCal extends Calc {
    public int mul(int n1, int n2) { return n1 * n2; }
    public int div(int n1, int n2) { return n1 / n2; }
}
```
```java
package oops.inheritence;
public class VAdvCal extends AdvCal {
    public double power(int n1, int n2) { return Math.pow(n1, n2); }
}
```
```java
package oops.inheritence;
public class Demo {
    public static void main(String[] args) {
        VAdvCal c = new VAdvCal();
        System.out.println(c.add(12, 2));       // 14  (from Calc)
        System.out.println(c.sub(12, 2));       // 10  (from Calc)
        System.out.println(c.mul(12, 2));       // 24  (from AdvCal)
        System.out.println(c.div(12, 2));       // 6   (from AdvCal)
        System.out.println(c.power(12, 2));     // 144.0 (own method)
    }
}
```
- Why not one big class? A user who needs only a basic calculator would still get all advanced features. Inheritance lets each level be used separately.
- Private members are NOT accessible directly in the child. Constructors are NOT inherited.

## 9. super KEYWORD AND this()
### Constructor chaining in inheritance
- Every constructor starts with a hidden call `super();` (calls the parent's no-argument constructor) unless I write `super(args)` or `this(...)` myself.
- So when a child object is created, the PARENT constructor runs FIRST, then the child's.
- Every class ultimately extends `java.lang.Object`, so `super()` in a class with no parent calls Object's constructor.
- `super(5)` selects the parent's parameterized constructor.

```java
package oops.inheritence;

class A {
    public A()      { super(); System.out.println("In A"); }
    public A(int n) { super(); System.out.println("In A int"); }
}
class B extends A {
    public B()      { super(5); System.out.println("In B"); }   // calls A(int)
    public B(int n) { super();  System.out.println("In B int"); } // super() is implicit here
}
public class SuperKeyword {
    public static void main(String[] args) {
        A a = new A();       // In A
        B b = new B();       // In A int / In B
        A a1 = new A(5);     // In A int
        B b1 = new B(5);     // In A / In B int
    }
}
```
Full output:
```
In A
In A int
In B
In A int
In A
In B int
```

### this() : call another constructor of the SAME class
```java
class B extends A {
    public B() {
        this(4);                       // runs B(int) first
        System.out.println("In B");
    }
    public B(int n) {
        super();                       // runs A() first
        System.out.println("In B int");
    }
}
public class SuperThis {
    public static void main(String[] args) {
        A a = new A();       // In A
        B b = new B();       // In A / In B int / In B
        A a1 = new A(5);     // In A int
        B b1 = new B(5);     // In A / In B int
    }
}
```
Full output:
```
In A
In A
In B int
In B
In A int
In A
In B int
```
- `this()` and `super()` cannot be in the same constructor because each must be the FIRST statement.

| this | super |
|---|---|
| Current class object | Parent class part of the object |
| this.field / this.method() | super.field / super.method() |
| this() = same-class constructor | super() = parent constructor |

- IMPORTANT: if the parent has ONLY a parameterized constructor, the child MUST call it with `super(args)`, otherwise compile error.

## 10. PACKAGES
- A package is a folder-like group of related classes/interfaces. It organizes code, avoids name clashes, and controls access.
- Declared with `package` as the first statement. Use `import` to use classes from other packages.

| Kind | Examples |
|---|---|
| Built-in | java.lang (auto-imported: String, Math, Object), java.util, java.io |
| User-defined | oops, oops.inheritence, com.google.calc |
| External libraries | Added as a dependency, e.g. `mongodb-driver-sync` to connect Java with MongoDB |

```java
import java.util.Scanner;   // one class
import java.util.*;         // all classes in java.util (NOT sub-packages)
```
- Naming convention: all lowercase, and UNIQUE across the internet, so use your **reversed domain name**: `com.google.calc`.
- Package folder structure must match the package name.

## 11. ACCESS MODIFIERS
| Modifier | Same class | Same package | Subclass in other package | Any other class (other package) |
|---|---|---|---|---|
| public | Yes | Yes | Yes | Yes |
| protected | Yes | Yes | Yes (through inheritance) | No |
| default (no keyword) | Yes | Yes | No | No |
| private | Yes | No | No | No |

Order from most open to most restricted: public > protected > default > private.

```java
// File: pack1/A.java
package pack1;
public class A {
    public    int a = 1;
    protected int b = 2;
              int c = 3;      // default
    private   int d = 4;
}

// File: pack1/Same.java  (same package, not a subclass)
// can access a, b, c    | cannot access d

// File: pack2/Child.java  (different package, subclass of A)
package pack2;
import pack1.A;
public class Child extends A {
    void test() {
        System.out.println(a);   // OK  public
        System.out.println(b);   // OK  protected (via inheritance)
        // System.out.println(c); // ERROR default
        // System.out.println(d); // ERROR private
    }
}

// File: pack2/Other.java  (different package, not a subclass)
// can access only: a
```
- A top-level class can be only `public` or default. `private`/`protected` are for members and nested classes.

## 12. POLYMORPHISM
Poly = many, morph = forms. The same thing behaves differently in different situations.

| | Compile-time (static / early binding) | Runtime (dynamic / late binding) |
|---|---|---|
| Achieved by | Method OVERLOADING | Method OVERRIDING |
| Decided by | Compiler, from the parameter list | JVM, from the ACTUAL OBJECT type |
| Needs inheritance? | No | Yes |

### Method overriding
Child class provides its own body for a method already defined in the parent (same name, same parameters).

Rules:
- Same name and parameters (signature). Return type same or covariant (a subtype).
- Access modifier cannot be more restrictive than the parent's.
- Cannot override `final`, `static` or `private` methods.
- Use the `@Override` annotation so the compiler checks it.

### Dynamic Method Dispatch
A PARENT reference variable can hold a CHILD object. The method that runs is decided at RUNTIME by the actual object, not by the reference type.

```java
package oops.polymorphism;

class Computer {
    public void show() { System.out.println("in A show"); }
}
class Laptop extends Computer {
    @Override public void show() { System.out.println("in B show"); }
}
class Mobile extends Computer {
    @Override public void show() { System.out.println("in C show"); }
}

public class DynamicMethodDispatch {
    public static void main(String[] args) {
        Computer b2 = new Computer();
        b2.show();               // in A show

        b2 = new Laptop();       // type is still Computer, object is Laptop
        b2.show();               // in B show

        b2 = new Mobile();       // object changed to Mobile
        b2.show();               // in C show
    }
}
```
- Reference type decides WHAT can be called (only Computer's methods). Object type decides WHICH version runs.
- Variables and static methods are NOT polymorphic (they follow the reference type).

### Overloading vs Overriding
| | Overloading | Overriding |
|---|---|---|
| Where | Same class | Parent and child |
| Parameters | Must differ | Must be same |
| Return type | Can differ (not alone) | Same or covariant |
| Binding | Compile time | Runtime |
| static/private/final | Can be overloaded | Cannot be overridden |

## 13. final KEYWORD
`final` = cannot be changed (makes constants).

| Used on | Effect | Example |
|---|---|---|
| Variable | Value cannot be reassigned | `final int a = 10;` |
| Method | Cannot be overridden | `public final void show(){}` |
| Class | Cannot be inherited | `final class A{}` (String, Integer are final) |

- For a final REFERENCE variable, the reference cannot change, but the object's contents can.
  `final Human h = new Human(); h.setAge(5);` is OK, but `h = new Human();` is an error.
- Constant naming: `static final double PI = 3.14;` (UPPER_SNAKE_CASE).
- A `final` instance variable must be assigned once, at declaration or in the constructor.

## 14. OBJECT CLASS (java.lang.Object)
- The root parent of EVERY Java class. If a class has no `extends`, it silently extends Object.
- Important methods:

| Method | Purpose |
|---|---|
| toString() | Text form of the object |
| equals(Object o) | Compares two objects for equality |
| hashCode() | Returns an int used by hash-based collections |
| getClass() | Returns runtime class info |
| clone() | Copies the object |
| wait / notify / notifyAll | Thread communication |

### toString()
- `System.out.println(obj)` automatically calls `obj.toString()`.
- Default: `getClass().getName() + "@" + Integer.toHexString(hashCode())` -> e.g. `oops.Exam@5f184fc6` (not useful).
- Override it to print meaningful data.

### equals()
- Default `equals()` behaves like `==`: it compares REFERENCES (same object?), not content.
- Override it to compare the actual data (fields).

### hashCode()
- Returns an `int` (32-bit) number for the object, used by HashMap, HashSet, etc. to decide which bucket to store it in.
- Contract: (1) if `a.equals(b)` is true, then `a.hashCode() == b.hashCode()` MUST be true. (2) Same hash does not mean equal (collisions are possible). (3) So ALWAYS override equals() and hashCode() TOGETHER.
- `Objects.hash(model, price)` builds the hash from the fields.

```java
package oops;

import java.util.Objects;

class Exam {
    String model;
    int price;

    @Override
    public String toString() { return "hey"; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Exam exam = (Exam) o;
        return price == exam.price && Objects.equals(model, exam.model);
    }

    @Override
    public int hashCode() { return Objects.hash(model, price); }
}

public class ObjectClass {
    public static void main(String[] args) {
        Exam e = new Exam();
        System.out.println(e);              // hey  (toString is overridden)
        System.out.println(e.toString());   // hey

        Exam e1 = new Exam();
        System.out.println(e.equals(e1));   // true (both have model=null, price=0)
        System.out.println(e == e1);        // false (different objects)
    }
}
```
- Without the toString() override, `println(e)` prints `oops.Exam@<hex>`.

## 15. TYPE CASTING IN OOP (UPCASTING AND DOWNCASTING)
| | Upcasting | Downcasting |
|---|---|---|
| Direction | Child -> Parent | Parent -> Child |
| Explicit cast needed? | No (automatic) | Yes `(Child)` |
| Safe? | Always | Only if the object is really that child type |
| Runtime risk | None | ClassCastException |

```java
package oops;

class A3 { public void show1() { System.out.println("in A show"); } }
class B3 extends A3 { public void show2() { System.out.println("in B show"); } }

public class TypeCastOOPs {
    public static void main(String[] args) {
        // Upcast
        A3 a = new B3();
        a.show1();                 // in A show
        // a.show2();              // ERROR: reference type A3 does not know show2()

        // Correct downcast: the real object is B3
        B3 b = (B3) a;
        b.show2();                 // in B show

        // WRONG downcast: the real object is A3 -> ClassCastException at runtime
        // B3 bad = (B3) new A3();

        // Safe check before casting
        A3 x = new A3();
        if (x instanceof B3) { B3 y = (B3) x; }   // skipped, no exception
    }
}
```

## 16. WRAPPER CLASSES
Each primitive type has a matching class (in java.lang) that wraps the value in an object.

| Primitive | Wrapper |
|---|---|
| byte | Byte |
| short | Short |
| int | Integer |
| long | Long |
| float | Float |
| double | Double |
| char | Character |
| boolean | Boolean |

- Why needed: collections (ArrayList, HashMap) and generics work only with OBJECTS. Wrappers also give useful methods (`Integer.parseInt`, `Integer.MAX_VALUE`) and allow null.
- When no such restriction exists, primitives are better (faster, less memory).

```java
package oops;

public class WrapperClasses {
    public static void main(String[] args) {
        int num = 7;
        System.out.println(num);            // 7

        // Integer num1 = new Integer(num);  // deprecated, do not use

        Integer num1 = num;                 // AUTOBOXING (int -> Integer)
        System.out.println(num1);           // 7

        int num2 = num1;                    // AUTO-UNBOXING (Integer -> int)
        System.out.println(num2);           // 7

        String str = "12";
        int n = Integer.parseInt(str);      // String -> int
        System.out.println(n * 4);          // 48
    }
}
```
- Other conversions: `Integer.valueOf("12")`, `String.valueOf(12)`, `Integer.toString(12)`.
- Pitfall: unboxing a null Integer throws NullPointerException.
- Pitfall: `Integer a = 127, b = 127; a == b` -> true, but with 128 -> false (Integer cache covers -128 to 127). Always use `.equals()` for wrapper objects.

## 17. ABSTRACT CLASS (ABSTRACTION)
- **Abstraction** = hide implementation details and show only what is needed.
- An **abstract method** is only DECLARED (no body). The child class must define it.
- An **abstract class** may contain abstract methods AND normal (concrete) methods, fields and constructors.

Rules:
- Cannot create an object of an abstract class (`new Car()` is an error).
- A child class MUST implement ALL abstract methods, or be declared abstract itself.
- A class with at least one abstract method must be abstract.
- Abstract methods cannot be private, static or final. A class cannot be both abstract and final.
- Point of an abstract class: give a common base + a rule (contract) for the children. The reference can be of the abstract type, holding a child object.

```java
package oops;

abstract class Car {
    public abstract void drive();            // only declared
    public void music() {                    // concrete method
        System.out.println("play music");
    }
}
class WagonR extends Car {
    @Override
    public void drive() { System.out.println("Drive"); }   // must define
}

public class AbstractKeyword {
    public static void main(String[] args) {
        Car c = new WagonR();      // abstract type reference, child object
        c.drive();                 // Drive
        c.music();                 // play music
    }
}
```

## 18. INNER (NESTED) CLASSES
A class defined inside another class. Use it when a class is fully dependent on the outer class.

| Type | Description |
|---|---|
| Member inner class | Non-static class inside a class. Needs an outer object |
| Static nested class | `static` class inside a class. No outer object needed |
| Local class | Defined inside a method |
| Anonymous inner class | No name, defined and created in one go |

### Member inner class
```java
package oops;

class Human2 {
    int age;
    public void show() { System.out.println("in show"); }

    class Child2 {                                  // inner class
        public void config() { System.out.println("in config"); }
    }
}

public class InnerClass {
    public static void main(String[] args) {
        Human2 h = new Human2();
        h.show();                                   // in show

        Human2.Child2 b = h.new Child2();           // needs the outer object
        b.config();                                 // in config
    }
}
```

### Static nested class
```java
class Human2 {
    static class Child2 {
        public void config() { System.out.println("in config"); }
    }
}
// Human2.Child2 b = new Human2.Child2();   // no Human2 object needed
```
- Only nested classes can be static, not top-level (outer) classes.
- A static nested class cannot use the outer class's non-static members directly.

### Anonymous inner class
Unnamed subclass, used when you need to override a method only once.
```java
Human2 h2 = new Human2() {
    @Override
    public void show() { System.out.println("hey i am anonymous"); }
};
h2.show();                       // hey i am anonymous
```
Output of the program (Human2 with show(), h1 normal, h2 anonymous, Child2 static nested):
```
in show
hey i am anonymous
in config
```

### Abstract class + anonymous class
```java
abstract class Human2 {
    int age;
    abstract public void show();
    static class Child2 {
        public void config() { System.out.println("in config"); }
    }
}
public class InnerClass {
    public static void main(String[] args) {
        // Human2 h1 = new Human2();   // ERROR: abstract cannot be instantiated

        Human2 h2 = new Human2() {     // anonymous class defines the abstract method
            public void show() { System.out.println("hey i am anonymous"); }
        };
        h2.show();                     // hey i am anonymous

        Human2.Child2 b = new Human2.Child2();
        b.config();                    // in config
    }
}
```
- This is the way to use an abstract class or interface once, without writing a separate named class.

## 19. INTERFACE
- A 100% contract of what a class must do. Not a class. Cannot be instantiated.
- Methods are **public abstract** by default (Java 8+: also `default`, `static` and `private` methods with a body).
- Variables are **public static final** (constants) by default.
- A class uses `implements`. It must implement ALL methods, or be abstract.
- No constructors in interfaces.

| Relationship | Keyword |
|---|---|
| class -> class | extends |
| class -> interface | implements |
| interface -> interface | extends (can extend MANY interfaces) |

### Program 1 (interface + abstract class + class)
```java
package oops;

interface Area {
    double circle(double r);                 // public abstract by default
    double rectangle(double l, double b);
}
abstract class Cir implements Area {         // implements only one method, so abstract
    public double circle(double r) { return Math.PI * r * r; }
}
class Rect extends Cir {                     // implements the rest
    public double rectangle(double l, double b) { return l * b; }
}

public class Interfaces {
    public static void main(String[] args) {
        Rect r = new Rect();
        System.out.println("Circle Area:" + r.circle(2));        // 12.566370614359172
        System.out.println("Rectangle Area:" + r.rectangle(4, 2)); // 8.0
    }
}
```
- Note: methods in an interface have no `public` keyword, but the IMPLEMENTING method MUST be `public` (cannot reduce access).

### Interface variables
```java
interface Area {
    double pi = 3.14;            // same as: public static final double pi = 3.14;
    double circle(double r);
}
```

### Multiple inheritance using interfaces
```java
package oops;

interface Area {
    double pi = 3.14;
    double circleAre(double r);
    double rectangleAre(double l, double b);
}
interface Perimeter {
    double pi = 3.14;
    double circlePer(double r);
    double rectanglePer(double l, double b);
}

class AreaPerimeter implements Area, Perimeter {    // implements TWO interfaces
    public double circleAre(double r)               { return Area.pi * r * r; }    // Area.pi avoids ambiguity
    public double rectangleAre(double l, double b)  { return l * b; }
    public double circlePer(double r)               { return 2 * Area.pi * r; }
    public double rectanglePer(double l, double b)  { return 2 * (l + b); }
}

public class Interfaces {
    public static void main(String[] args) {
        AreaPerimeter ap = new AreaPerimeter();
        System.out.println("Circle Area:" + ap.circleAre(2));            // 12.56
        System.out.println("Rectangle Area:" + ap.rectangleAre(2, 4));   // 8.0
        System.out.println("Circle Perimeter:" + ap.circlePer(2));       // 12.56
        System.out.println("Rectangle Perimeter:" + ap.rectanglePer(2, 4)); // 12.0
    }
}
```
- Both interfaces have `pi`. Writing plain `pi` inside AreaPerimeter would be an "ambiguous reference" error, so `Area.pi` is used.
- Interface extending interface: `interface C extends A, B { }`.
- Good design principle: first GENERALIZE (abstract class / interface), then SPECIALIZE (concrete classes). Prefer coding to an interface: `Area a = new AreaPerimeter();`.

### Abstract class vs Interface
| | Abstract class | Interface |
|---|---|---|
| Keyword | extends | implements |
| Methods | Abstract and concrete | Abstract (plus default/static/private since Java 8/9) |
| Variables | Any kind | public static final only |
| Constructor | Yes | No |
| Multiple inheritance | No (one parent only) | Yes (many interfaces) |
| Access modifiers on members | Any | Public (methods) |
| Use when | Classes are closely related and share code/state (IS-A) | Unrelated classes share a capability/contract (CAN-DO) |

---

## 20. INTERVIEW Q&A

### A. OOP Basics
**Q1. What is OOP? What are its four pillars?**
A programming style where software is built from objects that hold data and behaviour. Pillars: Encapsulation, Inheritance, Polymorphism, Abstraction.

**Q2. Difference between class and object?**
A class is a blueprint (no memory for data). An object is a real instance of the class created with `new`, and it occupies heap memory.

**Q3. What does the `new` keyword do?**
Allocates heap memory for the object, calls the constructor, and returns a reference to the object.

**Q4. What is an anonymous object?**
An object created without a reference variable, like `new Calculator().add(2,3);`. It can be used only once.

**Q5. Where are objects and reference variables stored?**
Objects live in the heap. Local reference variables live in the stack and point to the heap object.

**Q6. Can a file have more than one class? More than one public class?**
Many classes yes, but only ONE public class, and the file name must match it.

**Q7. What is the difference between Java being "object-oriented" and "purely" object-oriented?**
Java is not purely OOP because of primitive types and static members, which do not need objects.

### B. Encapsulation, this, Constructors
**Q8. What is encapsulation? How do you achieve it?**
Wrapping data and methods in a class and restricting direct access. Make fields private, expose public getters/setters (with validation).

**Q9. Benefits of encapsulation?**
Data hiding/security, validation control, flexibility to change the internals, and easy to make fields read-only.

**Q10. What is the `this` keyword? List its uses.**
A reference to the current object. Uses: distinguish field from parameter, call another constructor (`this()`), pass the current object, return the current object.

**Q11. What is a constructor? How is it different from a method?**
A special block used to initialize a new object. Same name as the class, no return type, called automatically by `new`, not inherited. A method has a return type, a free name, and is called explicitly.

**Q12. What is a default constructor? When does Java provide it?**
A no-argument constructor added by the compiler only if the class has NO constructor at all.

**Q13. What happens if I write only a parameterized constructor and call `new Human1()`?**
Compile error. The compiler no longer generates the default constructor.

**Q14. Can a constructor be overloaded? private? inherited?**
Overloaded: yes. Private: yes (used in Singleton pattern). Inherited: no.

**Q15. Can a constructor have a return type or be static/final/abstract?**
No to all. If a return type is added, it becomes a normal method.

**Q16. What are the default values of instance variables?**
int = 0, double = 0.0, boolean = false, char = '\u0000', objects/String = null. Local variables have NO default and must be initialized.

### C. static, final
**Q17. What is `static`? Difference between static and instance variable?**
A static variable has one copy shared by all objects and belongs to the class. An instance variable has a separate copy in each object.

**Q18. Why is main() static?**
The JVM must call it before any object exists. If it were non-static, an object would be needed to call it, but an object can only be created by running code.

**Q19. Can a static method use a non-static variable?**
Not directly, because there is no object (no `this`). It can if an object is passed or created inside the method.

**Q20. What is a static block? When does it run?**
A block `static { }` that runs once when the class is loaded, before any object is created and before main() (for the main class). Used to initialize static variables.

**Q21. Difference between constructor and static block?**
A constructor runs once per object. A static block runs once per class load.

**Q22. Can we override a static method?**
No. If a child defines a static method with the same signature, it is method HIDING, not overriding.

**Q23. What are the uses of `final`?**
Final variable = constant, final method = cannot be overridden, final class = cannot be inherited.

**Q24. If a variable is `final`, can the object it refers to change?**
Yes. Only the reference is fixed. The object's fields can still change (unless they are also final).

### D. Inheritance and super
**Q25. What is inheritance? Types supported in Java?**
A child class reuses the parent's members using `extends`. Single, multilevel, hierarchical for classes. Multiple and hybrid through interfaces.

**Q26. Why doesn't Java support multiple inheritance with classes?**
The diamond problem: if two parents have the same method, the child cannot decide which to use. Interfaces solve this because the implementing class provides the single body.

**Q27. What is `super`? What are its uses?**
A reference to the parent part. `super.method()` calls the parent's method, `super.field` accesses the parent's field, `super()` calls the parent's constructor.

**Q28. In what order do constructors run in inheritance?**
Parent constructor first, then child. `super()` is implicitly the first line of every constructor.

**Q29. Can we use `this()` and `super()` in the same constructor?**
No. Both must be the first statement.

**Q30. What is the parent of all classes?**
`java.lang.Object`.

**Q31. If the parent has only a parameterized constructor, what must the child do?**
Call it explicitly with `super(args)`, or compilation fails (no default super() available).

**Q32. Is inheritance IS-A or HAS-A?**
Inheritance is IS-A (Laptop is a Computer). HAS-A is composition: a class holds another class as a field (Car has an Engine). Prefer composition when the relationship is not truly IS-A.

### E. Access Modifiers and Packages
**Q33. Explain the four access modifiers.**
public: everywhere. protected: same package + subclasses in other packages. default: same package only. private: same class only.

**Q34. What is a package? Why use it?**
A folder-like group of related classes. Organizes code, avoids name conflicts, gives access control.

**Q35. What is the naming convention for packages?**
Lowercase, reversed domain name for uniqueness: `com.google.calc`.

**Q36. Does `import java.util.*;` import sub-packages?**
No. It imports only the classes directly in java.util, not in java.util.concurrent, etc.

**Q37. Which package is imported automatically?**
`java.lang`.

### F. Polymorphism
**Q38. What is polymorphism? Types?**
One name, many forms. Compile-time (overloading) and runtime (overriding).

**Q39. Overloading vs overriding?**
Overloading: same name, different parameters, same class, decided at compile time. Overriding: same signature in child, decided at runtime by the actual object.

**Q40. What is dynamic method dispatch?**
At runtime, the JVM decides which overridden method to run based on the ACTUAL object type held by a parent reference.

**Q41. Can we overload by changing only the return type?**
No. The compiler cannot tell which method to call, so it is a compile error.

**Q42. Can we override private or final methods?**
No. Private methods are not visible to the child, and final methods cannot be overridden.

**Q43. Can we overload main()?**
Yes, but the JVM calls only `public static void main(String[] args)`.

**Q44. Are fields polymorphic?**
No. Fields and static methods follow the reference type, not the object type.

### G. Abstract Class and Interface
**Q45. What is abstraction? How is it achieved in Java?**
Hiding implementation, showing only essential features. Achieved with abstract classes (0-100%) and interfaces.

**Q46. Can we create an object of an abstract class?**
No. But an anonymous subclass or a child class object can be created and held in an abstract reference.

**Q47. Can an abstract class have a constructor? A main method? Concrete methods?**
Yes to all three. The constructor runs when a child object is created.

**Q48. Abstract class vs interface?**
See the comparison table: abstract class is for related classes sharing code/state, single inheritance. Interface is a contract, multiple inheritance, variables are constants.

**Q49. Why can a class implement multiple interfaces but extend only one class?**
Interfaces have no state and (traditionally) no method bodies, so there is no ambiguity. Classes carry state and code, which would cause the diamond problem.

**Q50. What happens if two interfaces have the same constant (like `pi`)?**
Using plain `pi` is an ambiguity error. Qualify it: `Area.pi`.

**Q51. Can an interface extend another interface? Multiple?**
Yes, using `extends`, and it can extend several interfaces.

### H. Object Class, Wrapper, Inner Class
**Q52. What does toString() do by default?**
Returns `ClassName@hexOfHashCode`. Override it to return readable data.

**Q53. Difference between `==` and `equals()`?**
`==` compares references (for objects) or values (for primitives). Default `equals()` also compares references. Override it to compare content (String already does).

**Q54. What is hashCode()? What is the equals-hashCode contract?**
Returns an int used by hash collections. If two objects are equal by equals(), they MUST have the same hashCode. Override both together.

**Q55. What are wrapper classes? Why needed?**
Object versions of primitives (Integer for int). Needed for collections/generics, null values and utility methods.

**Q56. What are autoboxing and unboxing?**
Automatic conversion primitive -> wrapper (int to Integer) and wrapper -> primitive.

**Q57. What is a nested class? Types?**
A class inside another class: member inner, static nested, local, and anonymous.

**Q58. Difference between inner class and static nested class?**
An inner class needs an outer object (`outer.new Inner()`) and can use the outer's instance members. A static nested class needs no outer object (`new Outer.Nested()`) and cannot access the outer's non-static members directly.

**Q59. What is an anonymous inner class? When to use it?**
A nameless class that extends a class/implements an interface and is created in one expression. Use it when you need a one-time override.

### I. Tricky / Output Based
**Q60. Output?**
```java
class A { A() { System.out.println("A"); } }
class B extends A { B() { System.out.println("B"); } }
new B();
```
A then B. `super()` is added automatically, so the parent constructor runs first.

**Q61. Output?**
```java
Computer c = new Laptop();   // Laptop overrides show()
c.show();
```
Laptop's show() runs ("in B show"). Object type decides.

**Q62. What happens?**
```java
A3 a = new A3();
B3 b = (B3) a;
```
Compiles, but throws `ClassCastException` at runtime, because a is really an A3, not a B3. Use `instanceof` first.

**Q63. Output?**
```java
Integer a = 127, b = 127, c = 128, d = 128;
System.out.println(a == b);
System.out.println(c == d);
```
true, false. Integer caching for -128 to 127. For 128 two different objects exist. Use `.equals()`.

**Q64. What does this print?**
```java
class Human { private int age; public void setAge(int age) { age = age; } }
```
`h.setAge(22)` does not change the field (stays 0). `age = age` assigns the parameter to itself. Use `this.age = age;`.

**Q65. Why does this fail?**
```java
class Car { abstract void drive(); }
```
A class with an abstract method must be declared abstract: `abstract class Car`.

**Q66. Will this compile?**
```java
interface Area { double circle(double r); }
class X implements Area { double circle(double r) { return 1; } }
```
No. The interface method is public, and the implementing method has default (weaker) access. Add `public`.

**Q67. What is printed first: static block or constructor?**
Static block, because it runs at class loading, before any object is created.

**Q68. Is this valid?** `final int x; x = 5;` (local variable)
Yes. A blank final can be assigned once later. A second assignment gives an error.

---
## QUICK REVISION
- Class = blueprint, object = real instance in heap, `new` allocates and calls the constructor
- 4 pillars: Encapsulation, Inheritance, Polymorphism, Abstraction
- Encapsulation = private fields + getters/setters | `this` = current object
- Constructor: same name, no return type, not inherited, default one only if none written
- static = belongs to class, shared, accessed by class name | static block runs once at class load
- main is static because no object exists before it runs
- Inheritance: extends, IS-A, no multiple inheritance with classes (diamond problem)
- super() is implicit first line of every constructor: parent runs first | this()/super() cannot be together
- Access: public > protected > default > private
- Overloading = compile time | Overriding = runtime (dynamic method dispatch)
- final: variable constant, method not overridden, class not inherited
- Object class is parent of all: toString, equals, hashCode (override equals + hashCode together)
- Upcast is automatic, downcast is explicit and can throw ClassCastException
- Wrapper classes: autoboxing / unboxing, Integer cache -128 to 127, use equals()
- Abstract class: cannot instantiate, child must implement abstract methods
- Interface: public abstract methods, public static final variables, multiple inheritance possible
- class-class: extends | class-interface: implements | interface-interface: extends
- Inner class needs outer object | static nested class does not | anonymous class = one-time subclass