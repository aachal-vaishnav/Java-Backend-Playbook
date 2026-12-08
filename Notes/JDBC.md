# JDBC — Topic 1: Introduction, 7 Steps, CRUD with Statement & PreparedStatement, Exception Handling

> Course: Telusko | DB: MySQL | IDE: IntelliJ
> Prerequisites: Java, database fundamentals, basic SQL

---

## 1. Why JDBC?

- Software runs on data. Variables, arrays, and collections live in RAM, so the data is lost when the program ends.
- We need persistent storage:
  1. **Files** on disk → `java.io` (Core Java).
  2. **Database** (RDBMS: MySQL, PostgreSQL, Oracle; local, remote, or cloud) → **JDBC**.
- **JDBC = Java Database Connectivity**: the standard Java API for connecting to a database and retrieving and manipulating data.
- Hibernate and Spring Data JPA use JDBC internally (addition). Knowing JDBC helps you troubleshoot and optimize them.

## 2. Architecture: interfaces from Java, implementation from vendors

- The Java team defines interfaces in `java.sql.*` with abstract methods. DB vendors (MySQL, Oracle, PostgreSQL) implement them in a **JDBC driver** jar.
- Your code uses interface-type references (`Connection c = ...`). The vendor's object runs at runtime. This is **runtime polymorphism**.
- Method names are the same for all databases, so switching DBs mostly means changing the driver and the URL (addition).
- (addition) Driver types: Type 4 (pure Java, "thin") is what MySQL Connector/J is. Types 1 to 3 are older and rare.

```
Your code → java.sql interfaces → DriverManager → Driver (vendor jar) → Database
```

## 3. The 7 steps of a JDBC program

1. Import `java.sql.*` and add the vendor driver jar.
2. Load and register the driver (optional since JDBC 4.0).
3. Create the connection.
4. Create the statement.
5. Execute the query.
6. Process the result.
7. Close resources.

## 4. Setup (what I did)

- Download **Connector/J** from `dev.mysql.com/downloads/connector` → "Platform Independent" → zip → extract the jar.
- IntelliJ: Project Structure → Modules → Dependencies → `+` → JARs or directories → pick the jar → Apply. It appears under External Libraries.
- (addition) With Maven, skip all of this (section 11).

```sql
CREATE DATABASE jdbclearn;
USE jdbclearn;
CREATE TABLE studentinfo(
 id INT PRIMARY KEY,
 sname VARCHAR(40) NOT NULL,
 sage INT NOT NULL,
 scity VARCHAR(40) NOT NULL
);
SELECT * FROM studentinfo;  -- empty at start
```

## 5. Key API pieces

- **JDBC URL:** `jdbc:mysql://localhost:3306/jdbclearn` (`protocol:subprotocol://host:port/database`).
- `DriverManager.getConnection(url, user, pass)` → `Connection`.
- `Connection.createStatement()` / `prepareStatement(sql)`.
- `ResultSet` cursor starts **before the first row**. `next()` moves forward and returns `false` at the end. Column indexes start at **1**, not 0.
- (addition) You can also read by column name: `rs.getString("sname")`. This is more readable and safer if the column order changes.

| Method | Use for | Returns |
|--------|---------|---------|
| `executeQuery(sql)` | SELECT | `ResultSet` |
| `executeUpdate(sql)` | INSERT / UPDATE / DELETE / DDL | `int` (rows affected; 0 for DDL) |
| `execute(sql)` | anything, or unknown at compile time | `boolean`: `true` = ResultSet. Then use `getResultSet()` or `getUpdateCount()`. |

## 6. CRUD with `Statement` (package `jdbclearn`)

### 6.1 Insert (`LaunchApp1` and `InsertData` were identical; shown once)

```java
package jdbclearn;

import java.sql.*;

public class InsertData {
    public static void main(String[] args) throws ClassNotFoundException, SQLException {
        // load and register the driver (optional since JDBC 4.0)
        Class.forName("com.mysql.cj.jdbc.Driver"); // fully qualified name; throws checked ClassNotFoundException

        String url  = "jdbc:mysql://localhost:3306/jdbclearn";
        String user = "root";
        String password = System.getenv("DB_PASSWORD"); // not hard-coded (section 11)

        Connection conn = DriverManager.getConnection(url, user, password); // throws SQLException
        Statement state = conn.createStatement();

        String sql = "INSERT INTO studentinfo(id,sname,sage,scity) VALUES(1,'Aachal Vaishnav',22,'Nashik')";
        int rowAffected = state.executeUpdate(sql);

        if (rowAffected == 0) System.out.println("Unable to insert data"); // see correction A5: misleading text
        else System.out.println("Data insert successfully");

        state.close();
        conn.close();
    }
}
// Output: Data insert successfully
// MySQL: SELECT * FROM studentinfo;  ->  1  Aachal Vaishnav  22  Nashik
```

### 6.2 Retrieve

```java
String sql = "SELECT * FROM studentinfo";
ResultSet result = state.executeQuery(sql);   // returns ResultSet, not int

while (result.next()) {                       // true while a next row exists
    int resId       = result.getInt(1);       // column NUMBER (starts at 1)
    String resName  = result.getString(2);
    int resAge      = result.getInt(3);
    String resCity  = result.getString(4);
    System.out.println(resId + " " + resName + " " + resAge + " " + resCity);
}
// Output: 1 Aachal Vaishnav 22 Nashik
```
Setup and close code is the same as 6.1.

### 6.3 Update

```java
String sql = "UPDATE studentinfo set sage=23 where id=1";
int rowAffected = state.executeUpdate(sql);
// rowAffected == 1 -> "Data update successfully"
// rowAffected == 0 -> no row has id=1 (query itself ran fine)
```

### 6.4 Delete

```java
String sql = "DELETE FROM studentinfo WHERE id=1";
int rowAffected = state.executeUpdate(sql);
// 1 -> "Data deleted successfully", 0 -> nothing matched
```

### 6.5 `execute()` (fixed version of my `ExecuteMethod`)

```java
String sql = "INSERT INTO studentinfo(id,sname,sage,scity) VALUES (2,'Aachal',23,'Nashik')";
boolean result = state.execute(sql);

if (result) {                                  // SELECT-type
    System.out.println("ResultSet is returned (Select)");
    ResultSet res = state.getResultSet();
    while (res.next())
        System.out.println(res.getInt(1) + " " + res.getString(2) + " " + res.getInt(3) + " " + res.getString(4)); // FIXED columns
} else {                                       // INSERT / UPDATE / DELETE / DDL
    System.out.println("No ResultSet is returned (Insert, Update, Delete)");
    int rowAffect = state.getUpdateCount();
    System.out.println(rowAffect == 0 ? "No rows affected" : "Operation Successful");
}
// For the INSERT above -> No ResultSet is returned ... Operation Successful
// Test the SELECT branch too, e.g. sql = "SELECT * FROM studentinfo"
```

**Observation:** the same 7-step code repeats in every class. Frameworks (JPA/Hibernate/Spring) remove this, but we learn JDBC first to troubleshoot (addition: this is also what `JdbcTemplate` removes).

## 7. Exception handling and a utility class (package `excephandl`)

- Until now `main` had `throws`, which only pushes the problem up. `SQLException` and `ClassNotFoundException` are checked exceptions, so they must be caught or declared.
- If an exception occurs, the code after it is skipped, so resource closing must be in `finally` (or better, try-with-resources).

```java
class JDBCUtil {
    static {  // runs once, when the class is first initialized
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(e);
        }
    }

    public static Connection getConnection() throws SQLException {   // static: call as JDBCUtil.getConnection()
        String url = "jdbc:mysql://localhost:3306/jdbclearn";
        String user = "root";
        String pass = "<from env variable>";
        return DriverManager.getConnection(url, user, pass);         // the caller handles SQLException
    }

    public static void closeConnection(Connection conn, Statement state) throws SQLException {
        state.close();   // BUG: NPE if null; conn.close() skipped if this throws (corrections B3, B4)
        conn.close();
    }
}
```

### 7.1 Insert with `Statement` and `finally` (my version)

```java
public static void main(String[] args) {
    Connection conn = null;
    Statement state = null;
    try {
        conn = JDBCUtil.getConnection();
        state = conn.createStatement();
        String sql = "Insert into studentinfo(id,sname,sage,scity) values(3,'Aachal V',23,'Nashik')";
        int rowAffect = state.executeUpdate(sql);
        System.out.println(rowAffect == 0 ? "Insertion Failed" : "Insertion Successful");
    } catch (SQLException e) {
        throw new RuntimeException(e);
    } finally {
        try { JDBCUtil.closeConnection(conn, state); }
        catch (SQLException e) { e.printStackTrace(); }
    }
}
// Output: Insertion Successful
```

### 7.2 Insert with `PreparedStatement` + Scanner

```java
String sql = "Insert into studentinfo(id,sname,sage,scity) values(?,?,?,?)";  // ? = placeholder
state = conn.prepareStatement(sql);                    // SQL is given when creating the statement

Scanner input = new Scanner(System.in);
System.out.println("Enter Id");   int id = input.nextInt();
input.nextLine();                                      // consume leftover newline after nextInt()
System.out.println("Enter Name"); String sname = input.nextLine();
System.out.println("Enter Age");  int sage = input.nextInt();
input.nextLine();
System.out.println("Enter city"); String scity = input.nextLine();

state.setInt(1, id);          // index = position of ? (starts at 1)
state.setString(2, sname);
state.setInt(3, sage);
state.setString(4, scity);

int rowAffect = state.executeUpdate();                 // NO sql argument here (already prepared)
// Input: 4 / Riya Sharma / 21 / Pune  -> Insertion Successful
```
**Common mistake:** `ps.executeUpdate(sql)` on a PreparedStatement is invalid and throws `SQLException`. Don't pass the SQL again.

### 7.3 Update, Delete, Retrieve (only what differs from 7.2)

```java
// UpdateData
String sql = "UPDATE studentinfo SET sage=? WHERE id=?";
state.setInt(1, sage); state.setInt(2, id);
int rowAffect = state.executeUpdate();   // 0 -> no such id

// DeleteData
String sql = "DELETE FROM studentinfo WHERE id=?";
state.setInt(1, id);
int rowAffect = state.executeUpdate();

// RetrieveData
String sql = "SELECT * FROM studentinfo WHERE id=?";
state.setInt(1, id);
result = state.executeQuery();           // comment fixed: this is a SELECT, returns ResultSet
if (result.next()) { /* read columns 1..4 and print */ }
else System.out.println("No Record with id " + id);
// id=1 -> 1 Aachal Vaishnav 23 Nashik ; id=99 -> No Record with id 99
```
Use `if (result.next())` for a single row, and `while (result.next())` for many rows.

## 8. Statement vs PreparedStatement (the chart I wanted)

| Point | Statement | PreparedStatement |
|-------|-----------|-------------------|
| SQL | Complete string built by concatenation | Template with `?`, values bound with `setXxx()` |
| SQL injection | Vulnerable if input is concatenated | Protected (values are never parsed as SQL) |
| Reuse | Can run many different SQL strings | One SQL template, many value sets |
| Execute call | `executeUpdate(sql)` | `executeUpdate()` (no argument) |
| Readability | Quotes and `+` clutter | Clean |
| Speed | Parsed each time | Can be faster with server-side prepare or batching (driver dependent) ⚠️ |
| Extends | `Statement` | `PreparedStatement extends Statement` |
| Use for | Fixed, static SQL (e.g., DDL) | Anything with user input |

**SQL injection demo (addition):**
```java
String name = "x' OR '1'='1";
String sql = "SELECT * FROM studentinfo WHERE sname='" + name + "'";
// Becomes: ... WHERE sname='x' OR '1'='1'   -> returns ALL rows
// With PreparedStatement + setString, the whole text is just a (non-matching) name.
```

## 9. Better version: try-with-resources (addition; links to Core Java, topic 8)

`Connection`, `Statement`, `PreparedStatement`, and `ResultSet` all extend `AutoCloseable`, so they work in try-with-resources.

```java
String sql = "SELECT * FROM studentinfo WHERE id=?";
try (Connection conn = JDBCUtil.getConnection();
     PreparedStatement ps = conn.prepareStatement(sql)) {

    ps.setInt(1, id);
    try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) System.out.println(rs.getInt("id") + " " + rs.getString("sname"));
        else System.out.println("No Record with id " + id);
    }
} catch (SQLException e) {
    throw new RuntimeException("Failed to fetch student id=" + id, e);   // context + cause
}
```
- Resources close automatically in **reverse order** of declaration (ResultSet → PreparedStatement → Connection).
- Null-safe: a resource that failed to open is never closed.
- If both the body and `close()` throw, the body's exception is the main one, and the `close()` exception is attached as a **suppressed** exception. Compare this with `finally`, where an exception in `finally` **replaces** the original.

## 10. Exception propagation in JDBC (weak spot, double-check)

- `SQLException` is **checked**. Either catch it or declare `throws`.
- `throw new RuntimeException(e)` converts it to unchecked. Callers are not forced to handle it, but the cause is kept in the stack trace ("Caused by: ...").
- Useful `SQLException` info: `getMessage()`, `getSQLState()`, `getErrorCode()`, `getCause()`.
- Never swallow it with an empty catch.
- A good design: low-level code throws, and the layer that knows what to do (retry, show a message) handles it. Spring later does this by translating `SQLException` into unchecked `DataAccessException`.

## 11. Credentials, Maven, JUnit, Git, threads

**Maven (instead of a manual jar):**
```xml
<dependency>
  <groupId>com.mysql</groupId>
  <artifactId>mysql-connector-j</artifactId>
  <version><!-- check Maven Central ⚠️ --></version>
  <scope>runtime</scope>   <!-- needed to run, not to compile (we code against java.sql interfaces) -->
</dependency>
```
(Older artifact name was `mysql:mysql-connector-java` ⚠️.)

**Passwords and Git:** never commit them. Read them like this:
```java
String pass = System.getenv("DB_PASSWORD");   // set in the OS or the IntelliJ run configuration
```
Or use a `db.properties` file listed in `.gitignore`. Use a limited-privilege DB user instead of `root` for real apps.

**JUnit 5:** use a **test database**, not your real one.
```java
static Connection conn;
@BeforeAll static void setUp() throws SQLException { conn = JDBCUtil.getConnection(); }
@AfterAll  static void tearDown() throws SQLException { conn.close(); }
```
Use `@BeforeEach` to clean or seed data so tests don't depend on each other.

**Threads (weak spot):** don't share one `Connection` across threads. Statements on it share one transaction state, and the work is effectively serialized. Each thread should get its own connection. Real apps use a **connection pool** (e.g., HikariCP, which Spring Boot uses by default ⚠️ verify for your version). Your `JDBCUtil.getConnection()` makes a new connection each call, so it's thread-safe but expensive.

## 12. Batch processing (the part I was confused about)

**Problem:** inserting 1000 students with a loop means 1000 separate round trips to the DB. This is slow.

**Idea:** collect many statements first, then send them together in one go.

```java
String sql = "INSERT INTO studentinfo(id,sname,sage,scity) VALUES(?,?,?,?)";
try (Connection conn = JDBCUtil.getConnection();
     PreparedStatement ps = conn.prepareStatement(sql)) {

    conn.setAutoCommit(false);                 // (addition) commit once at the end, not per row

    ps.setInt(1, 10); ps.setString(2, "A"); ps.setInt(3, 20); ps.setString(4, "Nashik");
    ps.addBatch();                             // queue it, nothing sent yet
    ps.setInt(1, 11); ps.setString(2, "B"); ps.setInt(3, 21); ps.setString(4, "Pune");
    ps.addBatch();

    int[] counts = ps.executeBatch();          // send all queued statements
    conn.commit();
    System.out.println(Arrays.toString(counts));  // typically [1, 1] ⚠️ may be [-2, -2] (SUCCESS_NO_INFO) with MySQL
} catch (SQLException e) {
    // on BatchUpdateException, some statements may have run. Roll back if you need all-or-nothing.
    throw new RuntimeException(e);
}
```
- `addBatch()` queues the current parameter set. `executeBatch()` runs them all and returns `int[]` (one entry per statement).
- This is where PreparedStatement reuse pays off: one template, many value sets.
- `Statement` also supports batching: `addBatch(String sql)`.
- Only for INSERT/UPDATE/DELETE/DDL, not SELECT.
- ⚠️ With MySQL, a real speedup usually needs `rewriteBatchedStatements=true` in the URL. Verify in the docs.
- Transactions (`commit`, `rollback`, auto-commit) deserve their own topic. The next one is a good place.

## 13. Interview Q&A

### Basic
1. **What is JDBC?** A standard Java API (`java.sql`/`javax.sql`) for connecting to relational databases and running SQL from Java.
2. **What are the steps of a JDBC program?** Import and add the driver, register the driver, create a connection, create a statement, execute the query, process the result, close resources.
3. **Why do we need a driver jar if we import `java.sql.*`?** The import gives interfaces only. The vendor's jar supplies the implementation classes.
4. **Which method for which query?** `executeQuery` → SELECT (ResultSet), `executeUpdate` → DML/DDL (int), `execute` → any (boolean).
5. **What does `executeUpdate` return?** The number of rows affected (0 for DDL).
6. **What is a JDBC URL?** `jdbc:mysql://host:port/db`.

### Intermediate
7. **Is `Class.forName()` still needed?** No, since JDBC 4.0 drivers are auto-registered through ServiceLoader. It's still seen in legacy code.
8. **Statement vs PreparedStatement?** See section 8. The key points are injection safety, parameter binding, and reuse.
9. **How does PreparedStatement prevent SQL injection?** Values are sent as data, separately from the SQL structure, so they can't change the query logic.
10. **What does the `execute()` return value mean?** `true` means the first result is a ResultSet. `false` means an update count or nothing. It does not mean success or failure.
11. **How do you close resources correctly?** Use try-with-resources. They close in reverse order and are null-safe.
12. **What is batch processing and why use it?** Group many statements into one round trip using `addBatch()` and `executeBatch()`. It reduces network overhead.
13. **Why is a Maven `runtime` scope right for the driver?** Code compiles against `java.sql` interfaces only. The driver is needed only when running.

### Tricky / output-based
14. **(Exception propagation) What happens if `getConnection()` fails and `finally` calls `state.close()` where `state == null`?** The `NullPointerException` thrown in `finally` replaces the original `SQLException`, so you lose the real cause. Fix it with try-with-resources or null-checks.
15. **(Exception propagation) In try-with-resources, both the body and `close()` throw. Which one propagates?** The body's exception propagates, and the `close()` exception is attached via `getSuppressed()`.
16. **(Exception propagation) `catch (SQLException e) { throw new RuntimeException(e); }`. What's the effect on callers?** They are no longer forced to handle it (unchecked), but the original is kept as the cause.
17. **Output-based:** 
    ```java
    ResultSet rs = ps.executeQuery();
    System.out.println(rs.getInt(1));
    ```
    **Answer:** `SQLException`. The cursor is before the first row and you didn't call `next()`. ⚠️ The exact message depends on the driver.
18. **Output-based:** `executeUpdate("UPDATE studentinfo SET sage=30 WHERE id=999")` → returns `0`, no exception, because no row matched.
19. **What happens if you run `ps.executeUpdate(sql)` on a PreparedStatement?** `SQLException`. The SQL was already given at `prepareStatement`.
20. **Does `0` returned from `executeUpdate` mean failure?** No. See corrections A4 and A5.
21. **(Thread-safety) Can two threads share one `Connection`?** Technically possible but a bad idea. They share transaction state and get serialized. Use one connection per thread or a pool.
22. **(Thread-safety) Is `JDBCUtil.getConnection()` thread-safe?** Yes, it holds no shared mutable state and creates a new connection each call. But it's slow, so use a pool in production.
23. **Why does inserting the same id twice fail?** Duplicate PRIMARY KEY → `SQLIntegrityConstraintViolationException` (a subclass of `SQLException`).
24. **How is the static block in `JDBCUtil` triggered?** On the first class initialization, such as the first call to `getConnection()`.

## Quick Revision

- JDBC = the standard Java API for DB access. Java gives interfaces, vendors give driver implementations (runtime polymorphism).
- Add the driver as a Maven `runtime` dependency. `Class.forName` is optional since JDBC 4.0.
- 7 steps: import → register driver → connect → create statement → execute → process result → close.
- `executeQuery` → ResultSet. `executeUpdate` → int (0 for DDL). `execute` → boolean (`true` = ResultSet).
- 0 rows affected ≠ failure. Failures throw `SQLException` (checked).
- ResultSet: cursor starts before the first row, `next()` advances, column index starts at 1.
- PreparedStatement: `?` placeholders, `setXxx(index, value)`, `executeUpdate()` with no argument, injection-safe.
- Use try-with-resources. `finally` exceptions can mask the original, while try-with-resources keeps the original and adds suppressed ones.
- Don't hard-code passwords. Use env variables or a git-ignored config file.
- Don't share a Connection between threads. Use a pool.
- Batch: `addBatch()` repeatedly, then `executeBatch()` → `int[]`. Pair it with `setAutoCommit(false)` and `commit()`. ⚠️ `rewriteBatchedStatements=true` for MySQL.
- Spring `JdbcTemplate`, Hibernate, and JPA build on all of this.al / remote / cloud. This is where **JDBC** comes in (addition: relational DBs such as MySQL, PostgreSQL, Oracle).
- **JDBC = Java Database Connectivity** → the standard Java API to connect a Java program to a database and **retrieve and manipulate** data.
- **Why it matters even if you'