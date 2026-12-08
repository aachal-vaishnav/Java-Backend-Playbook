# Try-with-Resources: Deep Dive (Core Java + JDBC)

> Prerequisites: Core Java exceptions, interfaces, JDBC basics
> Goal: close resources correctly every time, without thinking about it

---

## 1. The problem it solves

Old way (my JDBC `finally` code):
```java
Connection conn = null;
PreparedStatement ps = null;
try {
    conn = JDBCUtil.getConnection();
    ps = conn.prepareStatement(sql);
    ps.executeUpdate();
} catch (SQLException e) {
    throw new RuntimeException(e);
} finally {
    try { if (ps != null) ps.close(); } catch (SQLException e) { e.printStackTrace(); }
    try { if (conn != null) conn.close(); } catch (SQLException e) { e.printStackTrace(); }
}
```
Problems: 15+ lines of ceremony, easy to forget a null-check (NPE in `finally` hides the real exception), and if `ps.close()` throws, `conn.close()` is skipped unless each has its own try.

New way (Java 7+):
```java
try (Connection conn = JDBCUtil.getConnection();
     PreparedStatement ps = conn.prepareStatement(sql)) {
    ps.executeUpdate();
} catch (SQLException e) {
    throw new RuntimeException("Insert failed", e);
}
```

## 2. Syntax and rules

```java
try (Type1 r1 = ...; Type2 r2 = ...) {   // resources, separated by ;
    // body
} catch (...) {                          // optional
} finally {                              // optional
}
```
- Each resource type must implement **`AutoCloseable`** (`void close() throws Exception`). `Closeable` (I/O) extends it with `close() throws IOException`.
- JDBC `Connection`, `Statement`, `PreparedStatement`, `ResultSet` are all `AutoCloseable`. So are `Scanner`, `BufferedReader`, `FileWriter`, and streams.
- Resource variables are **implicitly `final`**. Reassigning one is a compile error.
- **Java 9+:** you can use an existing *effectively final* variable: `try (conn; ps) { ... }`.
- The resource variable is **only in scope inside the try body**, not in `catch` or `finally`.
- **`null` resources are allowed.** `close()` is skipped (no NPE).
- Only declarations go in the header. A call like `ps.setInt(1, 5)` is **not** allowed there.

## 3. What the compiler does (simplified, addition)

```java
try (Res a = new Res("A")) { body(); }
// roughly becomes:
Res a = new Res("A");
Throwable primary = null;
try {
    body();
} catch (Throwable t) {
    primary = t;
    throw t;
} finally {
    if (a != null) {
        if (primary != null) {
            try { a.close(); } catch (Throwable s) { primary.addSuppressed(s); }
        } else {
            a.close();
        }
    }
}
```
Key idea: the **body's exception stays primary**, and a `close()` exception is **attached** to it.

## 4. Behaviour you must know (with outputs)

Helper class used in all examples:
```java
class Res implements AutoCloseable {
    private final String name;
    Res(String name) { this.name = name; System.out.println("open " + name); }
    void use() { System.out.println("use " + name); }
    @Override public void close() { System.out.println("close " + name); }
}
```

### 4.1 Reverse closing order
```java
try (Res a = new Res("A"); Res b = new Res("B")) {
    a.use(); b.use();
}
// Output: open A, open B, use A, use B, close B, close A
```
Last opened = first closed. That is why `ResultSet` → `PreparedStatement` → `Connection` closes in the right order.

### 4.2 If a later resource fails to open, earlier ones still close
```java
static Res fail() { throw new IllegalStateException("init failed"); }

try (Res a = new Res("A"); Res b = fail()) {
    System.out.println("body");
} catch (IllegalStateException e) {
    System.out.println("catch " + e.getMessage());
}
// Output: open A, close A, catch init failed     (body never runs)
```
JDBC meaning: if `prepareStatement` fails (bad SQL), the `Connection` is still closed.

### 4.3 Resources close BEFORE catch and finally
```java
try (Res a = new Res("A")) {
    throw new RuntimeException("body");
} catch (RuntimeException e) {
    System.out.println("catch " + e.getMessage());
} finally {
    System.out.println("finally");
}
// Output: open A, close A, catch body, finally
```

### 4.4 Suppressed exceptions (exception propagation, weak spot)
```java
class Bad implements AutoCloseable {
    @Override public void close() { throw new IllegalStateException("close failed"); }
}
try (Bad b = new Bad()) {
    throw new RuntimeException("body failed");
} catch (Exception e) {
    System.out.println(e.getMessage());                    // body failed
    System.out.println(e.getSuppressed()[0].getMessage()); // close failed
}
```
Compare the old `finally` style:
```java
try { throw new RuntimeException("body failed"); }
finally { throw new IllegalStateException("close failed"); }
// Caller sees ONLY "close failed". The original exception is lost.
```
If the body succeeds but `close()` throws, then the `close()` exception is the one propagated.

### 4.5 `return` inside the body
```java
static int f() {
    try (Res r = new Res("A")) {
        return 1;
    }
}
// Output when called: open A, close A  (then f() returns 1). Close runs BEFORE the method returns.
```

### 4.6 Null resource
```java
try (Res r = null) { System.out.println("body"); }
// Output: body   (no NPE, nothing closed)
```
This is why a failed `getConnection()` never causes an NPE in the closing code, unlike my old `finally`.

## 5. JDBC patterns

### 5.1 Query (single row, with Optional from Core Java)
```java
public Optional<Student> findById(int id) {
    String sql = "SELECT id, sname, sage, scity FROM studentinfo WHERE id = ?";
    try (Connection conn = JDBCUtil.getConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, id);                                  // statement, not declaration: stays in the body
        try (ResultSet rs = ps.executeQuery()) {           // needs its own try, because it depends on ps.setInt above
            if (rs.next()) {
                return Optional.of(new Student(rs.getInt("id"), rs.getString("sname"),
                                               rs.getInt("sage"), rs.getString("scity")));
            }
            return Optional.empty();
        }
    } catch (SQLException e) {
        throw new RuntimeException("findById failed for id=" + id, e);   // context + cause
    }
}
// id=1 -> Optional[Student{...}]   id=99 -> Optional.empty
// DB down / wrong password -> RuntimeException("findById failed for id=1") caused by SQLException (the real reason)
```
**Why the nested try?** Parameters (`setInt`) must be set *before* `executeQuery()`, and statements can't go in the resource header. (Trick: you can put them in a small helper method that returns the `ResultSet`, but then you must close it carefully.)

### 5.2 Many rows
```java
List<Student> list = new ArrayList<>();
try (Connection conn = JDBCUtil.getConnection();
     PreparedStatement ps = conn.prepareStatement("SELECT * FROM studentinfo");
     ResultSet rs = ps.executeQuery()) {                   // no parameters, so all three fit in one header
    while (rs.next()) list.add(map(rs));
}
```

### 5.3 Insert
```java
try (Connection conn = JDBCUtil.getConnection();
     PreparedStatement ps = conn.prepareStatement("INSERT INTO studentinfo(id,sname,sage,scity) VALUES(?,?,?,?)")) {
    ps.setInt(1, s.getId()); ps.setString(2, s.getName());
    ps.setInt(3, s.getAge()); ps.setString(4, s.getCity());
    return ps.executeUpdate();                             // rows affected
}
```

### 5.4 Throw or catch? (propagation, weak spot)
| Choice | Code | When |
|--------|------|------|
| Propagate the checked exception | `public int insert(Student s) throws SQLException` | Low-level DAO method, the caller knows what to do (retry, error page) |
| Wrap in unchecked | `catch (SQLException e) { throw new RuntimeException("insert failed id=" + id, e); }` | You don't want every caller forced to catch. **Always keep the cause (`e`) and add context.** |
| Swallow | `catch (SQLException e) { System.out.println(e); }` | **Never.** The caller thinks it worked (my REST repository bug). |

### 5.5 Transaction with try-with-resources (addition; transactions get a topic later)
```java
try (Connection conn = JDBCUtil.getConnection()) {
    conn.setAutoCommit(false);
    try (PreparedStatement ps = conn.prepareStatement(sql)) {
        // ... set parameters, executeUpdate / executeBatch
        conn.commit();
    } catch (SQLException e) {
        conn.rollback();           // the rollback can also throw. Let it propagate or add it as suppressed
        throw e;
    }
}
```
- Try-with-resources **closes** resources. It does **not** commit or roll back for me.
- ⚠️ What happens to an uncommitted transaction when `close()` is called is not something to rely on (driver dependent). Always commit or roll back explicitly.

### 5.6 Pooled connections (addition)
With HikariCP (the Spring Boot default pool ⚠️ verify for your version), `conn.close()` **returns the connection to the pool** instead of closing the socket. The same try-with-resources code is correct with or without a pool. Forgetting it means the pool runs out, and requests hang waiting for a connection.

## 6. Custom `AutoCloseable` (addition)

```java
class Timer implements AutoCloseable {
    private final long start = System.nanoTime();
    @Override public void close() {                  // no 'throws Exception' needed if close() can't fail
        System.out.println("took " + (System.nanoTime() - start) / 1_000_000 + " ms");
    }
}
try (Timer t = new Timer()) { heavyWork(); }
// Output: took 42 ms  (prints even if heavyWork() throws)
```
Use it for locks (`lock.lock()` is not AutoCloseable, so keep `try/finally` there), temp files, or "undo this" cleanup.

## 7. Mistakes checklist

| Mistake | Result | Fix |
|---------|--------|-----|
| `Connection conn = ...;` created **before** the try, then only `try (ps)` | Connection never closed if `prepareStatement` fails | Put every resource in the header |
| Using the resource variable in `catch`/`finally` | Compile error (out of scope) | Do the work inside the body, or declare the variable outside |
| Reassigning a resource variable | Compile error (implicitly final) | Create a new try block |
| `ps.setInt(...)` in the header | Compile error | Nested try (5.1) |
| `try (Scanner sc = new Scanner(System.in))` | Closing the Scanner **closes `System.in`**, so later reads fail | For console input, create one Scanner for the whole program and don't close it in helpers |
| Returning the `ResultSet`/`Statement` out of the method | Already closed, so `SQLException` ("closed") ⚠️ message varies | Read the data into objects (`List<Student>`) inside the method and return those |
| Empty `catch` | Failure hidden, client sees success | Log, add context, rethrow |
| Sharing one `Connection` field across methods/threads, closing it in one of them | Other methods/threads fail ("connection closed") or corrupt each other's transaction | Local `Connection` per operation, or a pool |

## 8. Thread-safety angle (weak spot)

- Resource variables declared in the header are **local**, so each thread has its own copy. That is the safe pattern.
- A `Connection` is **not thread-safe**. A `static Connection` shared by servlet/REST threads is wrong even if it is "closed properly" (one thread closes it while another uses it).
- Safe design: each method opens its own connection (cheap with a pool) in try-with-resources. This is the opposite of my REST `PersonRepository` (one connection in the constructor, never closed).

## 9. Links to my earlier topics

- **Core Java:** `AutoCloseable`/`Closeable`, interfaces, exception hierarchy, `Optional`, `getSuppressed()`.
- **JDBC:** replaces `JDBCUtil.closeConnection(conn, state)` (null-unsafe, and skips `conn.close()` if `state.close()` throws). With try-with-resources I don't need that helper.
- **Servlets/REST:** the `Register` servlet and `PersonRepository` should use this pattern. Log the exception and return a 500, instead of printing.
- **JUnit 5:** `@BeforeAll` / `@AfterAll` open and close a connection across tests, so try-with-resources can't span them. Use it **inside** each test or helper, or close in `@AfterAll`.
- **Spring (coming):** `JdbcTemplate` and Spring Data JPA/Hibernate open and close connections for me. Knowing this pattern explains what they do for me.
- **Git:** none, but don't commit the password inside the URL/user variables.

## 9.1 Hands-on exercises (addition)

1. Rewrite my `RetrieveData`, `UpdateData`, `DeleteData` with try-with-resources. **Run each one.** Use a **wrong password** on purpose and check that you see the real `SQLException` as "Caused by".
2. Create `Res` from section 4 and predict the output **before running** for: two resources, one that fails to open, a failing `close()`, a `return` in the body.
3. Write `StudentDAO` with `findById`, `findAll`, `insert`, `update`, `delete`. Each method uses its own connection, and no method prints and swallows.
4. In a JUnit test, break the SQL on purpose and assert that the exception contains the cause (`assertThrows`).

## 10. Interview Q&A

### Basic
1. **What is try-with-resources?** A Java 7 `try` form that automatically closes resources implementing `AutoCloseable` at the end of the block.
2. **Which interface must a resource implement?** `AutoCloseable` (or `Closeable`, which extends it).
3. **Which JDBC objects can be used as resources?** `Connection`, `Statement`, `PreparedStatement`, `ResultSet`.
4. **In which order are multiple resources closed?** Reverse order of declaration.
5. **Is `finally` still needed?** Not for closing. It is only for other cleanup.

### Intermediate
6. **Advantages over try/finally?** Less code, null-safe, always closes every resource, preserves the original exception, with `close()` exceptions kept as suppressed.
7. **Are resources closed before or after `catch`?** Before.
8. **Can I reassign a resource variable?** No, it is implicitly final.
9. **Java 9 improvement?** You can reference an existing effectively final variable: `try (conn; ps)`.
10. **What does `Closeable` add over `AutoCloseable`?** `close()` throws only `IOException`, and the contract requires `close()` to be idempotent (safe to call twice). `AutoCloseable` recommends it.
11. **What does `conn.close()` do with a connection pool?** Returns the connection to the pool.
12. **Why a nested try for `ResultSet` in a parameterised query?** Parameters must be set before `executeQuery()`, and statements can't be in the resource header.

### Tricky / output-based
13. **(Exception propagation) Body throws A and `close()` throws B. Which does the caller see?** A. B is available through `A.getSuppressed()`. With old `finally`, the caller sees only B.
14. **(Exception propagation) Body succeeds, `close()` throws B. Result?** B propagates.
15. **(Exception propagation) `getConnection()` fails inside the header. What gets closed? Is there an NPE?** Nothing was opened, so nothing is closed. The `SQLException` propagates. No NPE.
16. **Output-based:** `try (Res a = new Res("A"); Res b = new Res("B")) { System.out.println("body"); }` → `open A, open B, body, close B, close A`.
17. **Output-based:** body throws, with catch and finally (section 4.3) → `open A, close A, catch body, finally`.
18. **Output-based:** `Res b = fail()` throws while `a` is open → `open A, close A`, then the exception reaches catch. The body never runs.
19. **Does this compile?** `try (Connection c = ...; PreparedStatement ps = c.prepareStatement(sql); ps.setInt(1, 5)) {}` → **No.** `ps.setInt(...)` is a statement, not a resource declaration.
20. **Does this compile?** `try (Res r = new Res("A")) { r = new Res("B"); }` → **No.** The resource variable is implicitly final.
21. **What does `f()` print and return?** `int f() { try (Res r = new Res("A")) { return 1; } }` → prints `open A`, `close A`, and returns `1`. Close runs before the return completes.
22. **Why is `try (Scanner sc = new Scanner(System.in))` risky in a helper method?** Closing the Scanner closes `System.in`, so later `Scanner` reads fail.
23. **(Thread-safety) Why is a `static Connection` closed with try-with-resources in one method still wrong?** `Connection` isn't thread-safe, and closing it in one method breaks other threads using it. Use a connection per operation or a pool.
24. **What does try-with-resources NOT do for a transaction?** Commit or roll back. It only closes. Use `commit()`/`rollback()` explicitly.
25. **A DAO method returns a `ResultSet` from inside try-with-resources. What happens?** It is closed already when the caller uses it, so `SQLException`. Map to objects and return those.

## Quick Revision

- Resources must implement `AutoCloseable`. Declare **every** resource in the header, separated by `;`.
- They close in **reverse order**, **before** `catch`/`finally`, **even on exception or `return`**.
- Null-safe. If a later resource fails to open, earlier ones are still closed.
- The body's exception is primary. `close()` exceptions are **suppressed** (`getSuppressed()`). Old `finally` would replace the original exception.
- Resource variables are implicitly final, scoped to the body only. Java 9+: `try (existingVar)`.
- JDBC: `Connection` → `PreparedStatement` → `ResultSet`. Nest a try when parameters must be set before `executeQuery()`.
- Never return a `ResultSet`. Map rows to objects inside the method.
- Never swallow `SQLException`. Propagate it, or wrap with a message + cause. Log once at the layer that handles it.
- It closes but doesn't commit/rollback. Handle transactions explicitly.
- Pooled `close()` returns the connection to the pool.
- A `Connection` isn't thread-safe: one per operation, never a shared static.
- Don't close `System.in` by closing a `Scanner`.