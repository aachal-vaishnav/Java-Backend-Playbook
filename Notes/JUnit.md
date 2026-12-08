# JUNIT 5 — Unit Testing in Java (Complete Notes)

---

```
   IDE / Maven (Surefire) / Gradle
              │
              ▼
      ┌─────────────────────┐
      │   JUNIT PLATFORM    │   (Launcher + TestEngine API)
      └──────┬───────┬──────┘
             │       │          (3rd-party engines can plug in too)
      Jupiter Engine  Vintage Engine
      (JUnit 5 tests) (JUnit 3/4 tests)
          ▲
          └── Extension model (@ExtendWith) lives inside Jupiter
```
---

## 1. Testing vs Unit Testing (and where it fits in SDLC)

```
Requirement → Design → Develop → Test → Deploy → Maintain
                          │        │
                  unit tests       system / integration /
                  (developer)      acceptance tests (QA / testers)
```

- **Unit** = smallest testable piece of the application, usually **one method** (it has one behaviour).
- An application has many classes → each class has many methods → each method gets one or more tests.
- Workflow: write the test (the expectation) → write the code → run the test → **pass** = unit done, **fail** = modify the code.
- Tests are **permanent assets**. They keep protecting the code in the future (**regression safety**: if someone later breaks it, the test fails).

---

## 2. Unit Testing WITHOUT a Framework (the manual way)

```java
package trial;

public class Calc {
    public int divide(int num1, int num2) { return num1 / num2; }
    public int multiply(int num1, int num2) { return num1 * num2; }
}
```

```java
package org.example;

import trial.Calc;

public class Main {
    public static void main(String[] args) {
        Calc c = new Calc();
        int result = c.divide(10, 5);

        if (result == 2) System.out.println("Test Passed");   // Output: Test Passed
        else System.out.println("Test Case failed");
    }
}
```

**Problems with this approach**
- Test code is mixed with `main`; you must read the console yourself.
- One exception (e.g., `divide(10, 0)`) **crashes the whole run**, so later checks never execute.
- No reports, no "run all tests" button, no CI integration.
- Every check needs hand-written `if/else` boilerplate.

---

## 3. What a Testing Framework Does for You

| Step | Who does it |
|---|---|
| Prepare / set up test environment, write the test | **You** |
| Provide test input | **You** |
| Provide expected output | **You** |
| Run the tests | **JUnit** |
| Perform the assertion (compare expected vs actual) | **JUnit** |
| Report pass/fail (and where/why) | **JUnit** |

You supply *input + expected output*; JUnit does the rest.

---

## 4. JUnit 5 Architecture

> **JUnit 5 = JUnit Platform + JUnit Jupiter + JUnit Vintage**

| Part | Role |
|---|---|
| **Platform** | Foundation. Launches test engines; IDEs/Maven/Gradle talk to it. Defines the TestEngine API |
| **Jupiter** | The new programming model (annotations like `@Test`, `Assertions` class) **plus** its TestEngine that runs those tests |
| **Vintage** | TestEngine that runs **old JUnit 3/4** tests on the Platform |
| **Extension model** | Part of Jupiter. `@ExtendWith(...)` adds capabilities (Spring, Mockito, custom logic) |

Key facts:
- JUnit 5 is **not "JUnit 4 + new features"**. It is a re-architecture (modular; Java 8+).
- Packages: Jupiter → `org.junit.jupiter.api`; Platform → `org.junit.platform`; JUnit 4 → `org.junit`.
- Typical Maven artifacts:
    - `junit-jupiter` (aggregator = api + engine + params) ← use this one
    - `junit-vintage-engine` (only if you must run JUnit 4 tests)
- All major IDEs (IntelliJ, Eclipse, VS Code) integrate with the **Platform**.

---

## 5. Your First JUnit 5 Test

### Dependency (plain Maven project)
```xml
<dependencies>
    <dependency>
        <groupId>org.junit.jupiter</groupId>
        <artifactId>junit-jupiter</artifactId>
        <version>5.10.2</version>
        <scope>test</scope>
    </dependency>
</dependencies>

<build>
  <plugins>
    <plugin>
      <artifactId>maven-surefire-plugin</artifactId>
      <version>3.2.5</version>   <!-- must be 2.22.0+ for JUnit 5 -->
    </plugin>
  </plugins>
</build>
```
> **Spring Boot projects:** `spring-boot-starter-test` (scope `test`) already brings JUnit Jupiter + Mockito + AssertJ + Hamcrest, and the Boot parent POM manages the versions. Since Spring Boot 2.4 it no longer includes Vintage.

### Class under test
```java
package org.project.junit5learning;

public class Calc {
    public int divide(int num1, int num2) { return num1 / num2; }
}
```

### Test (`src/test/java/org/project/junit5learning/CalcTest.java`)
```java
package org.project.junit5learning;

import org.junit.jupiter.api.Test;                                    // ✅ JUnit 5 (not org.junit.Test)
import static org.junit.jupiter.api.Assertions.assertEquals;          // ✅ (not org.junit.Assert)

class CalcTest {                  // class and methods need not be public in JUnit 5

    @Test
    void testDivide() {
        Calc calc = new Calc();
        int actualRes = calc.divide(10, 2);
        int expectRes = 5;
        assertEquals(expectRes, actualRes);   // order: (expected, actual)
    }
}
// Result: 1 test passed ✅
```

### `@Test` rules
- Marks a method as a test so the engine runs it.
- Method must be **non-private, non-static, return `void`**.
- A test with an empty body **passes** (nothing failed).
- A test fails when it throws an exception or assertion error (`AssertionFailedError`).
- One class can hold many `@Test` methods, and each runs independently.

---

## 6. The Assertions Class (`org.junit.jupiter.api.Assertions`)

Assertion = verifying **expected vs reality**. All methods are `static`.

| Method | Passes when… |
|---|---|
| `assertEquals(expected, actual)` | `expected.equals(actual)` (or primitives equal) |
| `assertNotEquals(unexpected, actual)` | the values are **NOT** equal |
| `assertArrayEquals(expectedArr, actualArr)` | same length and same elements in the same order |
| `assertTrue(condition)` / `assertFalse(condition)` | condition is true / false |
| `assertNull(x)` / `assertNotNull(x)` | x is null / not null |
| `assertSame(a, b)` / `assertNotSame(a, b)` | same / different **object reference** (`==`) |
| `assertThrows(Type.class, executable)` | code throws that exception type (or subclass) |
| `assertDoesNotThrow(executable)` | code throws nothing |
| `assertTimeout(Duration, executable)` | finishes within the time limit |
| `assertAll(...)` | **all** grouped assertions pass (reports every failure, not just the first) |
| `fail()` | never. Fails the test explicitly |

### 6.1 `assertNotEquals` explained
`assertNotEquals(unexpected, actual)` passes only if the two values are **different**. Use it to say "this must not happen" (e.g., a hashed password must not equal the plain password; a reversed string must not equal the original).

```java
@Test
void notEqualsDemo() {
    assertNotEquals(5, 2 + 2);                       // ✅ 5 != 4
    assertNotEquals("java", "Java");                 // ✅ different case
    assertNotEquals("abc", "abc");                   // ❌ AssertionFailedError: expected: not equal but was: <abc>
}
```
Fixing my broken test:
```java
@Test
void test_MultiWord_N() {
    ReverseString rs = new ReverseString();
    // reverse of "java is easy" IS "ysae si avaj", so asserting NOT equal to that fails.
    assertNotEquals("java is easy", rs.reverseString("java is easy"));   // ✅ passes
}
```
Notes:
- Uses `equals()`, so it compares *content* for Strings and wrapper objects.
- Floating-point overload with delta exists: `assertNotEquals(a, b, delta)`.
- Don't overuse it. A weak check ("something other than X") can hide bugs, so prefer asserting the exact expected value.

### 6.2 `assertEquals` vs `assertArrayEquals`
```java
int[] exp = {1, 2, 3, 4};
int[] act = {1, 2, 3, 4};

assertEquals(exp, act);          // ❌ FAILS: compares references (arrays don't override equals)
assertArrayEquals(exp, act);     // ✅ compares length + each element
```
Related: `assertIterableEquals` (for `List`/`Set`/any `Iterable`). For collections of objects, `assertEquals(list1, list2)` also works because `List.equals()` compares elements.

### 6.3 Optional failure message (JUnit 5 puts it LAST)
```java
assertEquals(5, actual, "divide(10,2) should be 5");                 // JUnit 5: message is the LAST argument
assertEquals(5, actual, () -> "built lazily, only if the test fails"); // Supplier<String>: lazy message
// JUnit 4 was the opposite: assertEquals("message", expected, actual)  ← message FIRST
```

### 6.4 Floating-point comparison
```java
assertEquals(0.3, 0.1 + 0.2, 0.0001);   // ✅ delta (tolerance) version, the correct way
assertEquals(0.3, 0.1 + 0.2);           // ❌ 0.30000000000000004 != 0.3
```

### 6.5 `assertAll`: group assertions
```java
@Test
void groupedAssertions() {
    ReverseString rs = new ReverseString();
    assertAll("reverse checks",
        () -> assertEquals("avaj", rs.reverseString("java")),
        () -> assertEquals("ysae si avaj", rs.reverseString("java is easy")),
        () -> assertEquals("", rs.reverseString(""))
    );  // all three are evaluated; every failure is reported together
}
```

---

## 7. Test Class Examples (from my project, corrected + commented)

### 7.1 `ReverseStringTest` (fixed to JUnit 5)
```java
package org.project.junit5learning;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ReverseStringTest {

    @Test
    void test() {
        ReverseString rs = new ReverseString();
        assertEquals("avaj", rs.reverseString("java"));                  // ✅ pass
    }

    @Test
    void test_MultiWord() {
        ReverseString rs = new ReverseString();
        assertEquals("ysae si avaj", rs.reverseString("java is easy"));  // ✅ pass
    }

    @Test
    void test_MultiWord_N() {
        ReverseString rs = new ReverseString();
        assertNotEquals("java is easy", rs.reverseString("java is easy")); // ✅ pass (fixed)
        // ORIGINAL: assertNotEquals("ysae si avaj", ...) ❌ FAILS: values ARE equal
    }

    @Test
    void test_true() {
        assertTrue("Java".equals("Java"));                               // ✅ pass
    }

    @Test
    void test_false() {
        assertFalse("Java".equals("java"));                              // ✅ pass (equals is case-sensitive)
    }
}
```

### 7.2 `ShapesTest` (fixed)
```java
class ShapesTest {
    @Test
    void testAreaSquare() {
        Shapes shape = new Shapes();
        assertEquals(576.0, shape.areaSquare(24), 0.0001);   // ✅ always use delta for double
        // JUnit 4's assertEquals(576, areaSquare(24)) → ❌ fails: "Use assertEquals(expected, actual, delta)"
    }
}
```

### 7.3 `SortArrayTest`
```java
class SortArrayTest {
    @Test
    void sortArray() {
        SortArray sort = new SortArray();
        int[] exp = {1, 2, 3, 4};
        int[] act = {2, 3, 1, 4};
        sort.sortArray(act);               // Arrays.sort() sorts IN PLACE (act itself is modified)
        assertArrayEquals(exp, act);       // ✅ pass
    }
}
```

### 7.4 `PurchaseCourseTest` (behaviour of failing assertions)
```java
class PurchaseCourseTest {

    @Test
    void proceedWithCourse() {
        PurchaseCourse purchaseCourse = new PurchaseCourse();
        boolean status = purchaseCourse.proceedWithCourse(new JavaCourse());  // prints: Java Course Purchased
        assertTrue(status);    // ✅ passes
        assertFalse(status);   // ❌ throws AssertionFailedError → test FAILS (expected: <false> but was: <true>)
    }

    @Test
    void proceedWithCourseFalse() {
        PurchaseCourse purchaseCourse = new PurchaseCourse();
        boolean status = purchaseCourse.proceedWithCourse(new JavaCourse());
        assertFalse(status);   // ❌ status is true → FAILS
    }
}
```
> Why code after a failed assertion never runs: `AssertionFailedError` extends `AssertionError` (an **Error**, not an `Exception`). It is **thrown** and propagates out of the test method. The next line is never reached, and JUnit catches it at the top and marks the test failed. This is the same exception propagation you already know.

### 7.5 `JUnit5ApplicationTests` (Spring Boot)
```java
@SpringBootTest        // starts the FULL Spring context. Slow, so use only when you need Spring
class JUnit5ApplicationTests {
    @Test
    void contextLoads() { }   // empty body, but passes only if the Spring context starts without error
}
```
For plain logic like `Calc`, use a normal JUnit test (fast, no Spring).

---

## 8. Testing Exceptions and Performance

### 8.1 Exceptions: old way vs `assertThrows`
```java
// Old manual way (what I had commented out)
try {
    sort.sortArray(null);
    fail("Expected NullPointerException");     // reached only if NO exception was thrown
} catch (NullPointerException e) {
    // expected → test passes
}

// ✅ Modern way
@Test
void testSortArr_Exception() {
    SortArray sort = new SortArray();
    int[] unsort = null;
    NullPointerException ex =
        assertThrows(NullPointerException.class, () -> sort.sortArray(unsort));
    // assertThrows RETURNS the exception, so you can also assert on its message
}
```
How `assertThrows` behaves:
| Situation | Result |
|---|---|
| Code throws the expected type (or a **subclass**) | ✅ pass |
| Code throws a *different* type | ❌ fail ("Unexpected exception type thrown"; the real one is attached as cause) |
| Code throws nothing | ❌ fail ("Expected … to be thrown, but nothing was thrown") |
| Need the **exact** type, no subclasses | use `assertThrowsExactly` |

> **Trap in the manual way:** if you write `catch (Throwable t)` (or `catch (Error e)`) around `fail()`, you will swallow the `AssertionFailedError` that `fail()` throws, and the test will **pass wrongly**. `catch (Exception e)` is safe because assertion errors are `Error`s, not `Exception`s.

### 8.2 Performance: `assertTimeout`
```java
@Test
void sortArray1() {
    SortArrayPerform sort = new SortArrayPerform();
    int[] unsort = {3, 12, 45, 1, 6, 8};
    assertTimeout(Duration.ofMillis(10), () -> sort.sortArray1(unsort));
    // passes if the code finishes within 10 ms, else fails.
    // ⚠️ flaky: depends on CPU/JIT. Don't use tight timeouts in real projects.
}
```
| | `assertTimeout` | `assertTimeoutPreemptively` |
|---|---|---|
| Thread | runs in the **same thread** as the test | runs in a **different thread** |
| When time is exceeded | lets the code **finish**, then fails | **aborts** the code immediately, then fails |
| Gotcha | a hanging code blocks the test forever | thread-local state (e.g., Spring transaction/security context) is **not visible** in the other thread |

---

## 9. Test Lifecycle Annotations

> `init()` / `destroy()` in my notes are just *names*. The **annotations** below do the real work (names are free).

| JUnit 5 | JUnit 4 equivalent | Runs | Must be static? |
|---|---|---|---|
| `@BeforeAll` | `@BeforeClass` | **once** before all tests in the class | **Yes** (unless `PER_CLASS`) |
| `@BeforeEach` | `@Before` | before **every** test | No |
| `@AfterEach` | `@After` | after **every** test | No |
| `@AfterAll` | `@AfterClass` | **once** after all tests | **Yes** (unless `PER_CLASS`) |

```java
class LifecycleDemoTest {

    @BeforeAll  static void beforeAll()  { System.out.println("BeforeAll"); }
    @BeforeEach void beforeEach()        { System.out.println("  BeforeEach"); }

    @Test void testA() { System.out.println("    testA"); }
    @Test void testB() { System.out.println("    testB"); }

    @AfterEach  void afterEach()         { System.out.println("  AfterEach"); }
    @AfterAll   static void afterAll()   { System.out.println("AfterAll"); }
}
/* Output (testA/testB order is NOT guaranteed):
BeforeAll
  BeforeEach
    testA
  AfterEach
  BeforeEach
    testB
  AfterEach
AfterAll
*/
```

### Why it matters: DB connection and resource cleanup
```java
class OrderRepositoryTest {
    static Connection conn;                                   // expensive resource → share it

    @BeforeAll static void openConnection() throws SQLException {
        conn = DriverManager.getConnection(url);              // open ONCE (expensive)
    }
    @BeforeEach void startTransaction() throws SQLException {
        conn.setAutoCommit(false);                            // fresh state for each test
    }
    @AfterEach void rollback() throws SQLException {
        conn.rollback();                                      // undo test data (runs even if the test FAILED)
    }
    @AfterAll static void closeConnection() throws SQLException {
        conn.close();                                         // release the resource ONCE
    }
}
```
Rule of thumb: **expensive/shared setup → `@BeforeAll`/`@AfterAll`; per-test fresh state and cleanup → `@BeforeEach`/`@AfterEach`.** Tests should never depend on each other's leftovers.

> Test **method order** is deterministic but intentionally not obvious. Never rely on it. Use `@TestMethodOrder` only if you truly need an order.

---

## 10. `@TestInstance`: Test Instance Lifecycle

By default JUnit creates a **new instance of the test class for every test method**.

| Mode | Meaning |
|---|---|
| `Lifecycle.PER_METHOD` (**default**) | New test-class object per test → instance fields **reset** each time → tests are isolated |
| `Lifecycle.PER_CLASS` | **One** object for all tests in the class → instance fields **persist** between tests; `@BeforeAll`/`@AfterAll` may be **non-static** |

```java
class PerMethodDemo {                       // default = PER_METHOD
    int count = 0;
    @Test void t1() { count++; System.out.println("t1 count=" + count); }   // t1 count=1
    @Test void t2() { count++; System.out.println("t2 count=" + count); }   // t2 count=1  (fresh object)
}

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class PerClassDemo {
    int count = 0;
    @BeforeAll void init() { System.out.println("non-static BeforeAll is allowed"); }
    @Test void t1() { count++; System.out.println("t1 count=" + count); }
    @Test void t2() { count++; System.out.println("t2 count=" + count); }
    // One test prints count=1 and the other count=2 (which is which depends on run order → fragile!)
}
```
Use `PER_CLASS` when: you want non-static `@BeforeAll` (e.g., to use instance fields or injected fields), or setup is expensive and the state is read-only.
Avoid it when tests mutate shared fields, because that creates hidden order dependency. With **parallel execution** (`junit.jupiter.execution.parallel.enabled=true`) shared mutable fields become a **race condition**, so you need thread-safe state or `PER_METHOD`.

---

## 11. Running Tests via Maven (CI/CD): Surefire Plugin

- In the IDE you click ▶. On a **CI/CD server** (Jenkins, GitHub Actions…) there is **no IDE**, so tests run through the build tool.
- **maven-surefire-plugin** is bound to the `test` phase (goal `surefire:test`). It uses the JUnit Platform Launcher to find and run tests.

```bash
mvn test                  # or: mvn clean test
./mvnw clean test         # Linux/Mac using the wrapper
mvnw.cmd clean test       # Windows using the wrapper
```
- Default test discovery patterns: `**/Test*.java`, `**/*Test.java`, `**/*Tests.java`, `**/*TestCase.java`.
- Reports: `target/surefire-reports/`.
- A failing test → **BUILD FAILURE** → the pipeline stops, so no `package`/`deploy`.
- (Surefire = unit tests. **Failsafe** plugin = integration tests, named `*IT`, run at `verify`.)

### Expected result of my project's tests (if run as JUnit 5)
| Test | Result |
|---|---|
| `CalcTest.testDivide` | ✅ pass |
| `ReverseStringTest` `test`, `test_MultiWord`, `test_true`, `test_false` | ✅ pass |
| `ReverseStringTest.test_MultiWord_N` (original) | ❌ fail (values are equal) |
| `ShapesTest.testAreaSquare` | ✅ pass in JUnit 5 / ❌ fail in JUnit 4 (`int` vs `double` overload) |
| `SortArrayTest.sortArray` | ✅ pass |
| `TestException.testSortArr_Exception` | ✅ pass |
| `SortArrayPerformTest` | ⚠️ flaky (10 ms limit) |
| `PurchaseCourseTest` (both tests) | ❌ fail (contradictory assertions) |
| `JUnit5ApplicationTests.contextLoads` | ✅ pass (if context starts) |

---

## 12. Maven Wrapper vs Bundled Maven (translated and corrected from my Hinglish notes)

**1. Maven Wrapper (`mvnw`)**
- The Maven version is configured **inside the project**.
- All team members and the CI server use the **same Maven version**.
- No separate Maven installation needed.
- Windows: `mvnw.cmd clean test` | Mac/Linux: `./mvnw clean test`

**2. Bundled Maven (IntelliJ)**
- IntelliJ IDEA ships with its own Maven and uses it by default.
- It can be a **different version** from the wrapper's, so a build can pass in the IDE but fail on the command line (or vice versa).

**3. `ArtifactHandlerManager` error (troubleshooting, likely causes only)**
- It is typically a **Maven-version vs IDE-importer/plugin compatibility** problem (the IDE or a plugin expects Maven-internal classes the running version doesn't provide).
- Steps: (a) `mvnw.cmd -version` to see which Maven the wrapper actually uses; (b) run the same build with IntelliJ's **Bundled Maven** and compare; (c) if the wrapper uses a very new/unusual version, pin the wrapper to a stable one, e.g. Maven 3.9.x.

**4. Team best practice**
- **Commit the wrapper to Git:** `mvnw`, `mvnw.cmd`, `.mvn/wrapper/`.
- The Maven version lives in `.mvn/wrapper/maven-wrapper.properties` (the `distributionUrl` line).
- Everyone uses `mvnw` / `mvnw.cmd`.
- Bundled Maven is useful for troubleshooting; the Wrapper is preferred for **consistent builds**.

(Spring Initializr projects, like your `JUnitLearning` folder with `.mvn`, `mvnw`, `mvnw.cmd`, `HELP.md`, already include the wrapper.)

---

## 13. JUnit 4 → JUnit 5 Cheat Sheet

| JUnit 4 | JUnit 5 |
|---|---|
| `org.junit.Test` | `org.junit.jupiter.api.Test` |
| `org.junit.Assert.*` | `org.junit.jupiter.api.Assertions.*` |
| `@Before` / `@After` | `@BeforeEach` / `@AfterEach` |
| `@BeforeClass` / `@AfterClass` | `@BeforeAll` / `@AfterAll` |
| `@Ignore` | `@Disabled` |
| `@Category` | `@Tag` |
| `@RunWith`, `@Rule` | `@ExtendWith` |
| `@Test(expected = X.class)` | `assertThrows(X.class, ...)` |
| `@Test(timeout = …)` | `assertTimeout(...)` |
| message is the **first** argument | message is the **last** argument |
| test methods must be `public` | any non-private visibility |

---

## 14. Interview Q&A

### 🟢 Basic

**Q1. What is unit testing, and who does it?**
Testing the smallest piece of code (usually one method/class behaviour) in isolation, written and run by the **developer** during development. Other testing (system, acceptance) is done later, often by QA.

**Q2. What is JUnit 5?**
The Java unit-testing framework. It consists of **Platform** (launches engines), **Jupiter** (new annotations/assertions and engine) and **Vintage** (runs JUnit 3/4 tests).

**Q3. Which annotation marks a test method?**
`@Test` from `org.junit.jupiter.api`. The method must be non-private, non-static, and return `void`.

**Q4. What is an assertion?**
A check that the actual result matches the expected result, e.g., `assertEquals(expected, actual)`. If it fails, an `AssertionFailedError` is thrown and the test fails.

**Q5. In `assertEquals(a, b)`, which argument is expected?**
The **first** is expected, the **second** is actual. Swapping them still compares correctly but produces a misleading failure message.

**Q6. What does `assertNotEquals` do?**
Passes only when the two values are **not** equal (by `equals()`). Example: `assertNotEquals(5, 2 + 2)` passes.

**Q7. Name the lifecycle annotations.**
`@BeforeAll`, `@BeforeEach`, `@AfterEach`, `@AfterAll`.

**Q8. How do you run JUnit tests without an IDE?**
Via the build tool: `mvn test` / `./mvnw clean test`. The **Surefire plugin** runs them in the `test` phase. This is how CI/CD runs them.

### 🟡 Intermediate

**Q9. Is JUnit 5 just JUnit 4 with new features?**
No. It is a modular re-architecture (Platform + Jupiter + Vintage). New packages and annotations, and Java 8+ features like lambdas in assertions.

**Q10. What is the Vintage engine, and when do you need it?**
A TestEngine that runs JUnit 3/4 tests on the JUnit 5 Platform. Add `junit-vintage-engine` when you have old tests you haven't migrated yet.

**Q11. What are JUnit 5 extensions?**
A mechanism in Jupiter (`@ExtendWith`) to add custom behaviour at lifecycle points: Spring support (`SpringExtension`), Mockito (`MockitoExtension`), temp directories, etc. It replaces JUnit 4's `@RunWith`/`@Rule`.

**Q12. `assertEquals` vs `assertArrayEquals` for arrays?**
`assertEquals` relies on `equals()`, which compares **references** for arrays, so two identical arrays fail. `assertArrayEquals` compares length and each element.

**Q13. Difference between `@BeforeAll` and `@BeforeEach`?**
`@BeforeAll` runs **once** before all tests (static unless `PER_CLASS`), for expensive shared setup like opening a DB connection. `@BeforeEach` runs before **every** test to give each a fresh state.

**Q14. What is `@TestInstance` and its default?**
Controls how many test-class instances JUnit creates. Default `PER_METHOD`: a new instance per test (isolation). `PER_CLASS`: one instance for all tests (state shared; non-static `@BeforeAll` allowed).

**Q15. How do you test that a method throws an exception?**
`assertThrows(ExpectedType.class, () -> code())`. It passes for that type or a subclass and returns the exception for further checks (e.g., message). Use `assertThrowsExactly` for the exact type.

**Q16. What is TDD?**
Test-Driven Development: write a failing test first (red), write the minimum code to pass (green), then refactor. It is a methodology, independent of JUnit.

**Q17. Surefire vs Failsafe?**
Surefire runs unit tests in the `test` phase; Failsafe runs integration tests (`*IT`) in `integration-test`/`verify`.

### 🔴 Tricky / Output-based

**Q18. 🔁 (Exception propagation) A test has `assertTrue(true); assertFalse(true); System.out.println("done");`. What happens?**
`assertTrue` passes. `assertFalse(true)` throws `AssertionFailedError`. It propagates out of the test method, so `"done"` is **never printed** and the test is **FAILED** (failure, not error).

**Q19. Test body: `int x = 10 / 0;` with no assertions. Pass, failure, or error?**
**Error.** The `ArithmeticException` is an unexpected exception (not an assertion failure). It propagates and JUnit/Surefire reports it as an *error* (`Errors: 1`).

**Q20. What is the output of this test class (default lifecycle)?**
```java
class T {
    int n = 0;
    @Test void a() { n++; System.out.println(n); }
    @Test void b() { n++; System.out.println(n); }
}
```
`1` and `1`. Default `PER_METHOD` creates a new `T` for each test, so `n` restarts at 0. With `@TestInstance(PER_CLASS)` it would print `1` and `2` (in whichever order the tests run).

**Q21. 🔁 (Thread-safety) You switch to `PER_CLASS` and enable parallel test execution; two tests increment the same instance field. What goes wrong?**
A **race condition**. Both tests share one instance and `count++` is not atomic (read-modify-write), so updates can be lost and results become nondeterministic. Fix: don't share mutable state (use `PER_METHOD`), make state thread-safe (`AtomicInteger`, synchronization), or avoid parallel mode for that class.

**Q22. What's wrong with `catch (Throwable t) { }` around `fail()` in a hand-written exception test?**
`fail()` throws `AssertionFailedError` (an `Error`). `catch (Throwable)` swallows it, so the test passes even though nothing was thrown. Use `assertThrows` instead.

**Q23. `assertEquals(576, shape.areaSquare(24))` in JUnit 4 vs JUnit 5?**
JUnit 4 picks the deprecated `assertEquals(double, double)`, which **always fails** ("Use assertEquals(expected, actual, delta)"). JUnit 5 accepts it and passes (576.0 == 576.0), but best practice is the delta overload.

**Q24. 🔁 `assertTimeout` vs `assertTimeoutPreemptively`, and why can the second cause surprising failures?**
`assertTimeout` runs in the test's thread and lets the code finish before failing. `assertTimeoutPreemptively` runs the code in **another thread** and aborts it on timeout. Anything bound to the original thread (ThreadLocal state, Spring transaction/security context) is then **not visible**, which can cause unexpected failures.

**Q25. You mark a test method `private` (or `static`, or give it a return type). What happens?**
It is **not run as a test**. Depending on the JUnit version it is silently ignored or reported as a discovery warning/issue. Either way, a "green" build can hide a test that never ran.

**Q26. Do tests run in the order they appear in the file?**
No. The order is deterministic but intentionally non-obvious. Never depend on it. Use `@TestMethodOrder` (e.g., `@Order`) only when really necessary, and prefer independent tests.

**Q27. A test fails in `mvn test` but passes in the IDE (or vice versa). Possible causes?**
Different Maven/JDK versions (Bundled Maven vs Wrapper), IDE running a stale compile, different working directory/resources, test-order dependency or shared state, or an old Surefire version that can't run JUnit 5. Check `mvnw -version`, run `./mvnw clean test`, and make tests independent.

**Q28. Your JUnit 5 tests show "Tests run: 0" under Maven. Why?**
Typical causes: old Surefire (< 2.22.0), JUnit 4 imports in test classes without Vintage on the classpath, class name not matching Surefire patterns (`*Test`, `Test*`, `*Tests`, `*TestCase`), or tests in the wrong folder (must be under `src/test/java`).

---

## 15. ⚡ Quick Revision

- **Unit test** = test of the smallest unit (method/class behaviour), written by the **developer**; tests protect against regressions.
- **Manual testing** (`if/else` in `main`) is unscalable; the framework handles running, asserting, reporting.
- **JUnit 5 = Platform + Jupiter + Vintage.** Platform launches engines; Jupiter = new API + engine; Vintage = runs JUnit 3/4 tests. Extensions (`@ExtendWith`) are part of Jupiter.
- JUnit 5 is a re-architecture, not "JUnit 4 + features". Old tests can still run via Vintage.
- **Use `org.junit.jupiter.api.*`** (not `org.junit.*` which is JUnit 4).
- `@Test`: non-private, non-static, `void`. Empty test passes.
- **Assertions:** `assertEquals(expected, actual)`, `assertNotEquals`, `assertArrayEquals`, `assertTrue/False`, `assertNull/NotNull`, `assertSame`, `assertThrows`, `assertTimeout`, `assertAll`, `fail`.
- **Arrays:** `assertEquals` compares references (fails); `assertArrayEquals` compares contents.
- **Doubles:** always use a delta: `assertEquals(exp, act, 0.0001)`.
- JUnit 5 message is the **last** argument (JUnit 4: first).
- **Failed assertion** = `AssertionFailedError` (an Error) → propagates, remaining lines skipped → "failure". **Unexpected exception** → "error".
- `assertThrows` passes for subclasses; `assertThrowsExactly` for the exact type.
- `assertTimeout` waits then fails; `assertTimeoutPreemptively` aborts in another thread (ThreadLocal gotcha). Timing tests are flaky.
- **Lifecycle:** `@BeforeAll` (once, static) → `@BeforeEach` → test → `@AfterEach` → … → `@AfterAll` (once, static). Use for DB connection setup/cleanup. Method names (`init`/`destroy`) are free.
- **`@TestInstance`:** `PER_METHOD` (default, new instance per test, isolated) vs `PER_CLASS` (one instance, shared state, non-static `@BeforeAll`; careful with parallel runs).
- Test order is not guaranteed; keep tests independent.
- **TDD** = red → green → refactor (a methodology, not a JUnit feature).
- **CI/CD:** no IDE, so use `mvn test` / `./mvnw clean test`; **Surefire** (≥ 2.22.0 for JUnit 5) runs tests in the `test` phase; a failing test stops the build.
- **Maven Wrapper** (committed to Git) = consistent version for everyone; **Bundled Maven** = IDE's own, good for troubleshooting.
- Spring Boot: `spring-boot-starter-test` gives JUnit 5 + Mockito + AssertJ; `@SpringBootTest` starts the whole context (slow, use only when needed).