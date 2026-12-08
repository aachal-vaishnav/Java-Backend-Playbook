# TOPIC 14: METHOD REFERENCES AND CONSTRUCTOR REFERENCES IN JAVA
(ClassName::methodName, Object::method, ClassName::new)

---

## ⚠️ CORRECTIONS / CLARIFICATIONS TO MY ORIGINAL NOTES
- "we just calling method for a particular variable or object" is the right intuition, but to be precise: a method reference is a SHORTHAND for a lambda expression that does nothing but CALL AN EXISTING METHOD. It only works when the lambda's body is exactly one method call with matching parameters — you can't add extra logic inside a method reference.
- `String::toUpperCase` works even though `toUpperCase()` normally needs an object to call it on (`name.toUpperCase()`), because of a special rule: when used inside `map()`, each stream ELEMENT itself becomes the object the method is called on. Explained properly in section 2.
- `Student1 :: new` (with spaces around `::`) and `Student1::new` are identical — Java ignores the whitespace. Written without spaces is the normal convention.
- Both of your Student/Student1 classes do the exact same thing — I kept them separate as you wrote them (useful to show the "before" and "after" style), but in real code you'd just reuse one class.
- toString() in both classes prints `age` before `name`, even though `name` is listed first in the constructor — this is just a formatting choice in your toString() method, not an error, but worth noting if the field order in output confuses you later.

---

## 1. WHAT IS A METHOD REFERENCE?

- A **method reference** is a shorthand way of writing a lambda expression (Topic 6) when that lambda does NOTHING except call ONE EXISTING method.
- Syntax: `ClassName::methodName` or `objectReference::methodName`.
- The `::` (double colon) operator says "use this method directly as the implementation" instead of wrapping it in a lambda.
- It only works with **functional interfaces** (Topic 6) — same requirement as lambdas, since a method reference IS essentially a lambda in a different form.

### The transformation, step by step
```java
.map(name -> name.toUpperCase())    // lambda: takes "name", calls .toUpperCase() on it
.map(String::toUpperCase)            // method reference: same thing, shorter
```
Both lines mean EXACTLY the same thing to the compiler. The method reference is just more concise — less boilerplate, same behaviour, no performance difference.

### Four types of method references
| Type | Syntax | Example | Equivalent lambda |
|---|---|---|---|
| Static method | `ClassName::staticMethod` | `Math::sqrt` | `n -> Math.sqrt(n)` |
| Instance method of a PARTICULAR object | `object::instanceMethod` | `System.out::println` | `x -> System.out.println(x)` |
| Instance method of an ARBITRARY object (of a given type) | `ClassName::instanceMethod` | `String::toUpperCase` | `str -> str.toUpperCase()` |
| Constructor | `ClassName::new` | `Student::new` | `name -> new Student(name)` |

---

## 2. PROGRAM 1: STATIC-STYLE USAGE — `String::toUpperCase` and `System.out::println`

```java
package methodrefrence;

import java.util.Arrays;
import java.util.List;

public class MethodReferenceDemo {
    public static void main(String[] args) {
        List<String> names = Arrays.asList("Navin", "Hasrs", "John");

        // Original lambda version
        // List<String> uNames = names.stream()
        //         .map(name -> name.toUpperCase())
        //         .toList();

        // Method reference version — "instance method of an arbitrary object" type
        List<String> uNames = names.stream()
                .map(String::toUpperCase)    // each stream element becomes the object .toUpperCase() is called on
                .toList();

        uNames.forEach(System.out::println);  // "instance method of a particular object" type
        // NAVIN
        // HASRS
        // JOHN
    }
}
```

### Why does `String::toUpperCase` work without writing `str ->` first?
- `map()` needs a `Function<T, R>` — something that takes ONE argument and returns a result.
- `String::toUpperCase` refers to the INSTANCE method `toUpperCase()` defined on the `String` class.
- Java's rule for this type of method reference: **the first parameter the functional interface would pass in BECOMES the object the method is called ON.**
```
map(String::toUpperCase)
is equivalent to:
map(str -> str.toUpperCase())
```
- Why `System.out::println` is DIFFERENT: here, `System.out` is a SPECIFIC, already-existing object (Topic 8 — the PrintStream). We're not saying "call println on the stream element" — we're saying "call println on THIS particular object (`System.out`), passing the stream element as the argument." That's the "instance method of a PARTICULAR object" category.
```
forEach(System.out::println)
is equivalent to:
forEach(x -> System.out.println(x))
```

---

## 3. PROGRAM 2: BUILDING OBJECTS WITH A LAMBDA (before method references)

```java
package methodrefrence;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class Student {
    private String name;
    private int age;

    public Student() {}
    public Student(String name) { this.name = name; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    @Override
    public String toString() {
        return "Student{" + "age=" + age + ", name='" + name + '\'' + '}';
    }
}

public class MethodRefEg {
    public static void main(String[] args) {
        List<String> names = Arrays.asList("Navin", "Hasrsh", "John");
        List<Student> stud;

        // Converting a list of Strings into a list of Student objects
        stud = names.stream()
                .map(name -> new Student(name))    // lambda calling the constructor
                .toList();

        System.out.println(stud);
        // [Student{age=0, name='Navin'}, Student{age=0, name='Hasrsh'}, Student{age=0, name='John'}]
    }
}
```
- Here, `map(name -> new Student(name))` takes each String, creates a new `Student` using the single-arg constructor, and collects the results — a very common pattern for converting raw data into proper objects.

---

## 4. PROGRAM 3: CONSTRUCTOR REFERENCE — `ClassName::new`

```java
package methodrefrence;

import java.util.Arrays;
import java.util.List;

class Student1 {
    private String name;
    private int age;

    public Student1() {}
    public Student1(String name) { this.name = name; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    @Override
    public String toString() {
        return "Student{" + "age=" + age + ", name='" + name + '\'' + '}';
    }
}

public class ConstructorReference {
    public static void main(String[] args) {
        List<String> names = Arrays.asList("Navin", "Hasrsh", "John");
        List<Student1> stud;

        // Lambda version
        stud = names.stream()
                .map(name -> new Student1(name))
                .toList();
        System.out.println(stud);
        // [Student{age=0, name='Navin'}, Student{age=0, name='Hasrsh'}, Student{age=0, name='John'}]

        // Constructor reference version — functionally identical, more concise
        stud = names.stream()
                .map(Student1::new)
                .toList();
        System.out.println(stud);
        // [Student{age=0, name='Navin'}, Student{age=0, name='Hasrsh'}, Student{age=0, name='John'}]
    }
}
```

### How `Student1::new` is resolved
- `map()` needs a `Function<String, Student1>` — takes one String, returns one Student1.
- `Student1::new` tells Java: "match this to whichever `Student1` CONSTRUCTOR fits the required shape."
- Since `map` passes exactly one `String` argument, Java automatically picks the matching constructor: `Student1(String name)`.
- If `Student1` had a constructor `Student1(String name, int age)`, that one would only be usable in a context needing TWO arguments (like `BiFunction<String, Integer, Student1>`), not in this single-argument `map()`.

```
map(Student1::new)
is equivalent to:
map(name -> new Student1(name))
```

---

## 5. METHOD REFERENCE vs LAMBDA — WHEN TO USE WHICH

| | Lambda | Method Reference |
|---|---|---|
| Use when | The logic does anything beyond a single method call (extra steps, conditions, multiple statements) | The entire lambda body is JUST calling one existing method or constructor |
| Readability | Can be clearer for small custom logic | Shorter and clearer when it's a pure pass-through call |
| Example that CANNOT become a method reference | `n -> n * 2` (a computed expression, not an existing method call) | — |
| Example that CAN become a method reference | `name -> name.toUpperCase()` | `String::toUpperCase` |

**Rule of thumb**: if you can mentally erase the parameter name and arrow and are just left with "ClassName.methodName" or "object.methodName", it's a candidate for a method reference.

---

## 6. INTERVIEW Q&A

### Basic
**Q1. What is a method reference?**
A shorthand syntax (`::`) for a lambda expression whose entire body is just a call to one existing method or constructor — functionally identical to the equivalent lambda, just more concise.

**Q2. What are the four types of method references?**
Static method (`ClassName::staticMethod`), instance method of a particular object (`object::method`), instance method of an arbitrary object of a type (`ClassName::method`), and constructor reference (`ClassName::new`).

**Q3. Can every lambda be converted into a method reference?**
No. Only lambdas whose body is EXACTLY one existing method/constructor call with matching parameters. A lambda with extra logic (`n -> n * 2`, multiple statements, conditions) cannot become a method reference.

**Q4. Does a method reference work with any interface?**
No — only with functional interfaces (one abstract method), same requirement as lambda expressions (Topic 6).

**Q5. What is a constructor reference? Give its syntax.**
A method reference that points to a constructor instead of a regular method: `ClassName::new`. Java picks the constructor whose parameter list matches what the functional interface requires.

### Intermediate
**Q6. Why does `String::toUpperCase` work with no object written before it?**
Because this is the "instance method of an ARBITRARY object" category — the functional interface's first parameter automatically becomes the object the method is called ON. `map(String::toUpperCase)` is equivalent to `map(str -> str.toUpperCase())`.

**Q7. Why is `System.out::println` different from `String::toUpperCase`?**
`System.out` is already a SPECIFIC, existing object (the "instance method of a PARTICULAR object" category). The stream element becomes the ARGUMENT passed to println, not the object println is called on: equivalent to `x -> System.out.println(x)`.

**Q8. How does Java know which constructor to use with ClassName::new if there are multiple overloaded constructors?**
Java matches it based on the NUMBER and TYPES of arguments the target functional interface expects. `Function<String, Student>` picks the `Student(String)` constructor; `BiFunction<String, Integer, Student>` would pick a `Student(String, int)` constructor.

**Q9. Is there a performance difference between a method reference and the equivalent lambda?**
No meaningful difference — a method reference compiles down to essentially the same bytecode mechanism as a lambda. The benefit is purely readability/conciseness.

**Q10. Give an example of a static method reference.**
`Math::sqrt` used as `.map(Math::sqrt)` instead of `.map(n -> Math.sqrt(n))`.

### Tricky
**Q11. Will this compile?**
```java
List<Integer> doubled = nums.stream()
        .map(n -> n * 2)
        .map(Integer::valueOf)   // ???
        .toList();
```
It would compile only if the previous step's output type needs genuine conversion matching `valueOf`'s signature — but note `n -> n * 2` on `Integer` elements already returns `int`/`Integer` via autoboxing, so chaining `Integer::valueOf` here is usually redundant, not wrong, just unnecessary.

**Q12. What's the equivalent lambda for `list.forEach(System.out::println)`?**
`list.forEach(x -> System.out.println(x))`.

**Q13. Can a method reference be used with a custom class's own method, not just built-in Java classes?**
Yes — any public method on any class works. For example, if `Student` has a method `printInfo()`, you could do `students.forEach(Student::printInfo)` if the context matches correctly (object becomes the implicit `this`), the same rule as `String::toUpperCase`.

**Q14. What happens if you write `Student1::new` but Student1 has NO matching constructor for the required parameter count?**
Compile-time error — Java cannot find a constructor that fits the required functional interface signature.

**Q15. Convert this method reference back into its lambda form: `names.stream().map(Student::new)`**
`names.stream().map(name -> new Student(name))`.

---
## QUICK REVISION
- Method reference = shorthand for a lambda whose body is just one existing method/constructor call
- Syntax: ClassName::staticMethod | object::instanceMethod | ClassName::instanceMethod | ClassName::new
- String::toUpperCase → element itself becomes the object the method is called on
- System.out::println → element becomes the ARGUMENT passed to an already-existing object's method
- ClassName::new → constructor reference, Java matches the constructor by required parameter count/types
- Only works with functional interfaces, same rule as lambdas (Topic 6)
- No performance difference vs the equivalent lambda — purely about conciseness/readability
- Only convertible if the lambda body is EXACTLY one method call — anything extra (math, conditions) can't become a method reference