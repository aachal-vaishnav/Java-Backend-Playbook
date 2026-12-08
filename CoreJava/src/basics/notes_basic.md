# TOPIC 1: JAVA BASICS
(Setup, JDK/JRE/JVM, Data Types, Literals, Type Casting)

---

## ⚠️ CORRECTIONS TO MY ORIGINAL NOTES
- 0x7E is base 16 (hexadecimal), not base 6. 0x7E = 126.
- Casting syntax is (target type): byte b = (byte) 243; result = -13 (not 243).
- With the cast b = (byte)256, b becomes 0, so a = b gives 0.
- char uses single quotes 'k'. String uses double quotes "k".
- JDK ⊃ JRE ⊃ JVM (nested, not separate boxes).
- Java was started in 1991 (called Oak) and released in 1995.
- Oracle acquired Sun in 2010.
- The JVM starts from the class you launch, which must have main(). Other classes in the app do not need main().
- Implicit conversion also happens outside the same family: int → float, long → double. boolean can never be converted to a number.
- Java uses Unicode (UTF-16) for char. The first 128 characters match ASCII.

---

## 1. WHAT IS JAVA?
- High-level, object-oriented, general-purpose language.
- Follows WORA: Write Once, Run Anywhere.
- Created at Sun Microsystems by James Gosling's team. Released 1995.
- Oracle acquired Sun in 2010 and maintains Java now.
- New version every 6 months (since Java 9): small, feature-based releases.
- LTS (Long-Term Support) versions: 8, 11, 17, 21 (companies prefer these).
- Strongly (statically) typed: every variable must have a declared type.

## 2. SETUP
| Tool | Purpose | Examples |
|---|---|---|
| IDE (Integrated Development Environment) | Editor + debugger + run/compile | IntelliJ IDEA (JetBrains), Eclipse, VS Code |
| JDK (Java Development Kit) | Compiler + tools to build Java apps | Oracle JDK, OpenJDK |

- IntelliJ IDEA is designed for Java. VS Code is lightweight but general-purpose.
- Verify installation in cmd/terminal:
    - java --version  → runtime installed
    - javac --version → compiler installed

## 3. FIRST PROGRAM
```java
package basics;

public class HelloWorld {
    public static void main(String[] args) {
        System.out.println("Hello World");
    }
}
```
| Part | Meaning |
|---|---|
| package basics; | Groups related classes (like a folder) |
| public class HelloWorld | Everything lives in a class. File name = HelloWorld.java |
| public static void main(String[] args) | Entry point. JVM looks for this exact method |
| System.out.println() | Prints and moves to a new line (print() does not) |

## 4. JSHELL (Java 9+)
- A REPL (Read-Eval-Print Loop): test Java line by line, no class or main needed.
- Type jshell in the terminal to get the jshell> prompt.
```
jshell> 2+3
$1 ==> 5
jshell> System.out.print("Hello World");
Hello World
```
- $1, $2 are auto-generated variable names. /exit to quit.

## 5. HOW JAVA RUNS (PLATFORM INDEPENDENCE)
Layers: Hardware → OS → JVM → Java program

Flow:
HelloWorld.java (source) → javac (compiler) → HelloWorld.class (bytecode) → JVM → machine code

- Bytecode is the same on every machine.
- Each OS has its own JVM that translates bytecode for that OS/hardware.
- Java is platform independent, but the JVM is platform dependent.

### JDK vs JRE vs JVM
```
JDK (develop + run)
 └── JRE (run only)
      └── JVM (executes bytecode)
```
| Component | Contains | Purpose |
|---|---|---|
| JDK | Compiler (javac), debugger, tools + JRE | Develop Java apps |
| JRE | Libraries + JVM | Run Java apps |
| JVM | Class loader, Interpreter, JIT compiler, Garbage Collector | Execute bytecode |

- Interpreter: runs bytecode line by line (starts fast, slower for repeated code).
- JIT (Just-In-Time) compiler: converts frequently used ("hot") bytecode into native machine code at runtime, so it is reused and faster.
- Garbage Collector: automatically frees memory of unused objects.
- Client only needs JRE to run your app, not JDK.
  (Note: since Java 11 a separate JRE download is not shipped, but the concept remains.)

## 6. WHY DATA AND VARIABLES?
- We build software to solve real-world problems in the virtual world: banking, finance, healthcare, education, retail, supply chain, etc.
- The most important thing in the virtual world is DATA.
- Flow: Input (user) → Process → Store in database (persistent storage).
- Persistent = data stays after shutdown/restart (it can still be changed).
- To process data we must hold it temporarily in memory → VARIABLE.
- Variable = a named container for data. Different containers for different data types.

Syntax: dataType variableName = value;   (= is the assignment operator; value on the right goes into the variable on the left)

### Naming conventions
| For | Style | Example |
|---|---|---|
| Class, constructor | PascalCase | HelloWorld |
| Variable, method | camelCase | studentName |
| Constants | UPPER_SNAKE_CASE | MAX_SIZE |

## 7. DATA TYPES
Two categories:
1. Primitive: built-in, store the actual value (8 types).
2. Non-primitive (Reference): String, Arrays, Classes, Interfaces. Store a reference to an object (covered later).

### Primitive types (all ranges)
| Type | Size | Range | Default* | Notes |
|---|---|---|---|---|
| byte | 1 byte (8 bits) | -128 to 127 (-2^7 to 2^7-1) | 0 | |
| short | 2 bytes | -32,768 to 32,767 (-2^15 to 2^15-1) | 0 | |
| int | 4 bytes | -2,147,483,648 to 2,147,483,647 (-2^31 to 2^31-1) | 0 | Default for whole numbers |
| long | 8 bytes | -2^63 to 2^63-1 (about ±9.22 × 10^18) | 0L | Add L at the end |
| float | 4 bytes | about ±3.4 × 10^38 (6-7 digits precision) | 0.0f | Add f at the end |
| double | 8 bytes | about ±1.7 × 10^308 (15-16 digits precision) | 0.0 | Default for decimals |
| char | 2 bytes | 0 to 65,535 (Unicode, 16 bits) | '\u0000' | Single quotes: 'k' |
| boolean | JVM dependent | true / false only | false | Not 0/1 in Java |

*Default values apply to class fields only. Local variables must be initialized before use.

Families:
- Integer: byte, short, int, long
- Floating point: float, double
- Character: char
- Boolean: boolean

```java
package basics;

public class Variables {
    public static void main(String[] args) {
        byte num1 = 127;
        int num = 300000000;
        short s = 558;
        long ln = 12324212313898087L;   // L needed

        float f = 12.23f;               // f needed
        double d = 1211.31231;

        char c = 'k';
        boolean b = true;
    }
}
```

## 8. LITERALS
A literal is a fixed value written directly in code.
```java
package basics;

public class Literals {
    public static void main(String[] args) {
        int num  = 555;         // base 10 (decimal)
        int num1 = 0b101;       // base 2  (binary)  = 5
        int num2 = 0x7E;        // base 16 (hex)     = 126
        int num3 = 10_00_00_000; // underscores for readability

        System.out.println(num + " " + num1 + " " + num2 + " " + num3);

        char c = 'a';
        c++;                    // char is numeric internally
        System.out.println(c);  // b
    }
}
```
- Prefixes: 0b = binary, 0 = octal, 0x = hex.
- Underscores are ignored by the compiler; they only help reading.

## 9. TYPE CONVERSION AND CASTING
A variable's type can never change, but its value can be converted to another type.

Size order: byte → short → int → long → float → double
(char → int also works)

### A) Widening (implicit): small → big, automatic, no data loss
```java
byte b = 10;
int a = b;   // OK
```

### B) Narrowing (explicit): big → small, needs a cast, may lose data
```java
int a = 256;
byte b = (byte) a;   // cast to the TARGET type
```

```java
package basics;

public class TypeConversion {
    public static void main(String[] args) {
        byte b = 127;
        int a = 256;
        b = (byte) a;
        System.out.println(b);   // 0 → data loss (256 wraps around in 8 bits)

        a = b;
        System.out.println(a);   // 0 (b is now 0)

        byte n1 = 12;
        byte n2 = 70;
        int result = n1 * n2;    // 840, type promotion
    }
}
```
Extra examples:
- (byte) 243 → -13 (243 - 256)
- (byte) 128 → -128

### C) Type promotion
In expressions, byte/short/char are automatically promoted to int before the operation.
So n1 * n2 (byte * byte) gives an int (840). Assigning it back to a byte needs a cast.

Rules to remember:
- boolean cannot be cast to or from numeric types.
- int → float / long → double is implicit but may lose precision.
- double → int cuts off the decimal part (no rounding): (int) 9.99 = 9.

---

## 10. INTERVIEW Q&A

### Basic
**Q1. What is Java?**
A high-level, object-oriented, platform-independent language created by Sun Microsystems (James Gosling) in 1995, now owned by Oracle.

**Q2. What does WORA mean?**
Write Once, Run Anywhere. Java code compiles to bytecode, which runs on any machine that has a JVM.

**Q3. Difference between JDK, JRE and JVM?**
JDK = tools to develop (compiler, debugger) + JRE. JRE = libraries + JVM, needed to run. JVM = engine that executes bytecode. JDK ⊃ JRE ⊃ JVM.

**Q4. What is bytecode?**
The platform-neutral intermediate code (.class file) produced by javac. The JVM converts it to machine code.

**Q5. Is Java compiled or interpreted?**
Both. javac compiles source to bytecode, then the JVM interprets it and the JIT compiles hot parts to native code.

**Q6. Why is main() public static void?**
public: JVM must access it from outside the class. static: JVM calls it without creating an object. void: it returns nothing. String[] args: takes command-line arguments.

**Q7. What is JShell?**
A REPL tool introduced in Java 9 to run Java snippets interactively without writing a class or main().

**Q8. What are the naming conventions in Java?**
PascalCase for classes, camelCase for variables and methods, UPPER_SNAKE_CASE for constants.

### Data types
**Q9. What are the 8 primitive types?**
byte, short, int, long, float, double, char, boolean.

**Q10. Range of byte, short, int, long?**
byte: -128 to 127. short: -32,768 to 32,767. int: -2^31 to 2^31-1. long: -2^63 to 2^63-1.

**Q11. Default type for whole numbers and decimals?**
int for whole numbers, double for decimals. That is why long needs L and float needs f.

**Q12. Why does char take 2 bytes?**
Java uses Unicode (UTF-16), which supports characters from many languages. C uses 1-byte ASCII.

**Q13. Can boolean be 0 or 1 in Java?**
No. Only true or false.

**Q14. What does "strongly typed" mean?**
Every variable has a declared type that cannot change, and the compiler checks type compatibility.

**Q15. Primitive vs non-primitive types?**
Primitives store actual values (8 built-in, lowercase names). Non-primitives store references to objects (String, arrays, classes) and can have methods.

### Tricky
**Q16. Is Java platform independent? Is the JVM?**
Java (bytecode) is platform independent. The JVM is platform dependent, with a different one for each OS.

**Q17. Why does this fail?** `float f = 12.23;`
12.23 is a double literal. Assigning double to float is narrowing. Use `12.23f` or `(float) 12.23`.

**Q18. Output of:** `byte b = (byte) 256; System.out.println(b);`
0. 256 needs 9 bits, so only the lower 8 bits are kept (all zeros).

**Q19. What is (byte) 243?**
-13. The value wraps around: 243 - 256 = -13.

**Q20. Why does `byte c = a * b;` fail even if both are bytes?**
Type promotion: byte * byte becomes int. Assigning int to byte needs an explicit cast: `byte c = (byte)(a * b);`

**Q21. Can you do `char c = 'a'; c++;`?**
Yes. char is stored as a number, so c becomes 'b'.

**Q22. Why is 0x7E printed as 126?**
0x means hexadecimal: 7×16 + 14 = 126.

**Q23. Do all classes need a main method?**
No. Only the class you start the program from.

**Q24. What is the role of the JIT compiler?**
It compiles frequently executed bytecode into native machine code at runtime, so repeated code runs faster than with interpretation alone.

**Q25. What is the difference between implicit and explicit casting?**
Implicit (widening): automatic, small → large, safe. Explicit (narrowing): manual cast, large → small, may lose data.

---
## QUICK REVISION
- WORA = source → bytecode → any JVM
- JDK ⊃ JRE ⊃ JVM
- int = default whole, double = default decimal
- long needs L, float needs f
- char = 2 bytes, single quotes
- boolean = only true/false
- Widening = automatic, narrowing = cast (may lose data)
- byte * byte → int (type promotion)