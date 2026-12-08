# Hibernate ORM, Part 1: What is ORM, Setup, and CRUD with `Session`

> Setup used: Java 21, Maven, MySQL 8.0.46, Hibernate ORM `7.0.0.Beta3` ⚠️, `mysql-connector-j 8.0.33`, IntelliJ.
> Marks: **(addition)** = I added it, it was not in my raw notes. 🔴 = tests my weak spots.

---
## 1. What is ORM?

**ORM = Object Relational Mapping.**

- In Java (OOP), the main thing is the **object**. An object has **variables** (data) and **methods** (actions).
- Variables live in memory. When the app stops, the data is **lost**.
- **Persistence** means keeping data after the app stops. We use a database (RDBMS) and SQL for it.

Without ORM, I write SQL by hand:

```sql
insert into person values (25, 'Aachal', 'Java');
```

With ORM, I say "save this object" and the tool writes the SQL for me.

**Flow:**

```text
Java code  ->  ORM tool (Hibernate)  ->  JDBC driver  ->  Database
```

(addition) Hibernate does **not** replace JDBC. It sits **on top of JDBC** and uses it underneath.

**Mapping rules (default):**

| Java | Database |
|---|---|
| class | table |
| field (variable) | column |
| object | row |
| `@Id` field | primary key |
| (later) reference to another class | foreign key |

**Pros and cons**

| Pros | Cons |
|---|---|
| Faster development, less boilerplate SQL | Less control over the exact SQL |
| Same code works on many databases | Learning curve (states, lazy loading, caching) |
| No manual `ResultSet` mapping | Bad usage causes slow queries (N+1) |

When the ORM's normal methods are not enough, use **HQL** (Hibernate Query Language), **JPQL** (JPA's standard version), or **native SQL**.

---

## 2. Hibernate vs JPA vs Spring Data JPA (addition)

```text
My service code
   |
Spring Data JPA   -> repositories (CrudRepository), no Session, no SQL
   |
JPA (Jakarta Persistence) -> the STANDARD (@Entity, @Id, EntityManager)
   |
Hibernate ORM     -> an IMPLEMENTATION of JPA (plus extras: Session, SessionFactory)
   |
JDBC driver -> MySQL
```

- In Hibernate 6+, `Session` extends JPA's `EntityManager`, and `SessionFactory` extends `EntityManagerFactory`.
- This is why `persist`, `merge`, `remove`, `find` have the same names in plain Hibernate and in JPA.
- Link to my REST demo: my `Person` entity used `@Entity` and `@Id` from the same JPA package (`jakarta.persistence`). `CrudRepository.findById` ends up calling `EntityManager.find` on Hibernate.
- `application.properties` equivalents:

| This note (`hibernate.cfg.xml`) | Spring Boot `application.properties` |
|---|---|
| `hibernate.connection.url` | `spring.datasource.url` |
| `hibernate.hbm2ddl.auto` | `spring.jpa.hibernate.ddl-auto` |
| `hibernate.show_sql` | `spring.jpa.show-sql` |

In this course, we first learn plain Hibernate, so I understand what Spring Data JPA hides later.

---

## 3. What Hibernate hides from me (compare with my JDBC code) (addition)

| My hand-written JDBC | What Hibernate does |
|---|---|
| Load driver, `DriverManager.getConnection(...)` | `buildSessionFactory()` reads the config and creates a **built-in connection pool**. `openSession()` uses a pooled connection. |
| `con.setAutoCommit(false)` | Hibernate does it (log says `Autocommit mode: false`). |
| `PreparedStatement ps = con.prepareStatement("insert ... values (?,?,?)")` + `ps.setInt/setString` | Hibernate builds this from the entity: `insert into Student (name,tech,id) values (?,?,?)`. |
| `ps.executeUpdate()` | Runs at **flush** (at `commit()`). |
| `con.commit()` | `transaction.commit()` |
| `executeQuery()` + loop on `ResultSet` + `rs.getInt(1)` + `new Student(...)` | `session.find(Student.class, 103)` does the query and the mapping. |
| `finally { close }` | `session.close()` and `sessionFactory.close()` |

My JDBC repository opened a `Connection` in its constructor and never closed it. In Hibernate the same idea is: **never keep a Session open for the whole life of the app**. Open it per unit of work and close it.

---

## 4. Project setup

### `pom.xml` (dependencies only)

```xml
<dependencies>
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <version>8.0.33</version>
    </dependency>
    <dependency>
        <groupId>org.hibernate.orm</groupId>
        <artifactId>hibernate-core</artifactId>
        <version>7.0.0.Beta3</version> <!-- pre-release. Use a stable 7.x version (addition) -->
    </dependency>
</dependencies>
```

(Maven link: `hibernate-core` brings JPA API and other libraries with it automatically (transitive dependencies).)

### `src/main/resources/hibernate.cfg.xml` (addition: the location)

The file must be on the **classpath**. In Maven, that is `src/main/resources`. This fixes my first error (see section 5). `.configure()` looks for the name `hibernate.cfg.xml` by default.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<hibernate-configuration xmlns="http://www.hibernate.org/xsd/orm/cfg">
    <session-factory>
        <property name="hibernate.connection.driver_class">com.mysql.cj.jdbc.Driver</property>
        <property name="hibernate.connection.url">jdbc:mysql://localhost:3306/hibernatedb</property>

        <!-- Username and password are NOT here (no secrets in files that go to Git).
             They are set in Java from environment variables. -->

        <property name="hibernate.hbm2ddl.auto">update</property>
        <property name="hibernate.show_sql">true</property>
    </session-factory>
</hibernate-configuration>
```

Note: the **database** `hibernatedb` must already exist. Hibernate creates **tables**, not the database. (addition)

### Entity: `Student.java`

```java
package project;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity                       // "Hibernate, manage this class"
public class Student {

    @Id                       // primary key (mandatory)
    private int id;
    private String name;
    private String tech;

    // getters and setters (same as my notes) ...

    @Override
    public String toString() {   // (addition) my output used this
        return "Student{id=" + id + ", name='" + name + "', tech='" + tech + "'}";
    }
}
```

(addition) Entity rules: the class needs a **no-argument constructor** (Java gives one if I write none; if I add my own constructor, I must also add a no-arg one), must not be `final`, and must have an `@Id`.

### `HibernateUtil.java` (addition: same idea as my `JDBCUtil`)

All my demo classes repeat the same `Configuration...buildSessionFactory()` code. I write it **once**:

```java
package project;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public final class HibernateUtil {

    // Built ONCE when the class loads. SessionFactory is thread-safe, so everyone can share it.
    private static final SessionFactory SESSION_FACTORY = build();

    private HibernateUtil() { }

    private static SessionFactory build() {
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");
        if (user == null || password == null) {
            // fail fast with a clear message
            throw new IllegalStateException("Set DB_USER and DB_PASSWORD environment variables");
        }
        return new Configuration()
                .addAnnotatedClass(Student.class)       // register the entity
                .configure()                            // reads hibernate.cfg.xml
                .setProperty("hibernate.connection.username", user)
                .setProperty("hibernate.connection.password", password)
                .buildSessionFactory();
    }

    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    public static void shutdown() {
        SESSION_FACTORY.close();
    }
}
```

In IntelliJ: Run > Edit Configurations > Environment variables > `DB_USER=root;DB_PASSWORD=...`. Never commit them.

---

## 5. Errors I hit on the way (error, cause, fix)

| # | Error | Cause | Fix |
|---|---|---|---|
| 1 | `Could not locate cfg.xml resource [hibernate.cfg.xml]` | `config.configure()` needs the file on the classpath. It did not exist. | Create `src/main/resources/hibernate.cfg.xml`. |
| 2 | `Unable to locate persister: project.Student` | Hibernate does not know which classes to manage. A project can have many classes. | `addAnnotatedClass(Student.class)` and put `@Entity` on the class. (Other way: `<mapping class="project.Student"/>` in the cfg file (addition).) |
| 3 | `Entity 'project.Student' has no identifier` | Every entity needs a primary key. | Add `@Id` on the key field. |
| 4 | **No error, but no row in the DB** | `persist()` ran, but I never committed. | `Transaction tx = session.beginTransaction();` ... `tx.commit();` |
| 5 | `Table 'hibernatedb.student' doesn't exist` | The table was not created. Hibernate does not create tables unless told. | `hibernate.hbm2ddl.auto` = `create` or `update`. |
| 6 | Duplicate primary key error (with `update`) | `persist()` always INSERTs. Id `101` is already in the table. | Use a new id, or use `merge()` / `find()+set` to change an existing row. |

---

## 6. First insert: `Main`

### My code (works, but not safe)

```java
public class Main {
    public static void main(String[] args) {
        Student student = new Student();
        student.setId(101);
        student.setName("Aachal");
        student.setTech("Java");

        SessionFactory sessionFactory = new Configuration()
                .addAnnotatedClass(project.Student.class)
                .configure()
                .buildSessionFactory();           // heavy, once per app
        Session session = sessionFactory.openSession(); // light, per unit of work

        Transaction transaction = session.beginTransaction();
        session.persist(student);   // register only. No SQL yet
        transaction.commit();       // flush -> INSERT, then commit

        session.close();            // skipped if an exception happens above (bug)
        sessionFactory.close();     // same problem
    }
}
// Console (my real output, shortened):
// Hibernate: insert into Student (name,tech,id) values (?,?,?)
```

### Safer version (addition) 🔴

```java
public class Main {
    public static void main(String[] args) {
        Student student = new Student();
        student.setId(101);
        student.setName("Aachal");
        student.setTech("Java");

        try (Session session = HibernateUtil.getSessionFactory().openSession()) { // always closed
            Transaction tx = session.beginTransaction();
            try {
                session.persist(student);
                tx.commit();
            } catch (RuntimeException e) {
                if (tx.isActive()) {
                    tx.rollback();   // undo the work
                }
                throw e;             // do NOT swallow it. The caller must know it failed
            }
        } finally {
            HibernateUtil.shutdown();
        }
    }
}
// Run 1: Hibernate: insert into Student (name,tech,id) values (?,?,?)
// Run 2 (same id, hbm2ddl=update): exception. Duplicate entry '101' for key 'student.PRIMARY'
//   (the real exception is a Hibernate ConstraintViolationException with the JDBC exception as its cause)
```

(addition) Shorter form: Hibernate 6+ has `sessionFactory.inTransaction(session -> session.persist(student));`. It opens the transaction, commits, and rolls back on exception for me. ⚠️ Check it exists in my version.

---

## 7. Reading the console log (addition)

| Log line | Meaning |
|---|---|
| `HHH000412: Hibernate ORM core version 7.0.0.Beta3` | Version in use (a beta, so change it). |
| `HHH10001002: Using built-in connection pool (not intended for production use)` | WARN. Hibernate's simple pool. In production use HikariCP. (Spring Boot uses HikariCP by default.) |
| `HHH10001005: Database info ... Autocommit mode: false` | Hibernate turned autocommit off. This is why I must `commit()`. |
| `Minimum pool size: 1, Maximum pool size: 20` | Pool settings of the built-in pool. |
| `HHH000489: No JTA platform available` | Normal for plain Java apps. Ignore it. |
| `HHH10001501: Connection obtained ... for (non-JTA) DDL execution` | The connection used for creating tables (`hbm2ddl`). Normal. |

---

## 8. `hbm2ddl.auto` and `show_sql`

**hbm2ddl** = "hibernate mapping to DDL". It creates or changes table structure from my entity classes.

| Value | What happens | Use |
|---|---|---|
| `none` | Nothing | Production |
| `validate` | Checks that tables/columns match the entities. Changes nothing. Fails if they do not match. | Production |
| `update` | Adds **missing** tables/columns. It **never** drops, renames, or changes types of existing ones. | Learning / dev |
| `create` | **Drops** tables, then creates them at start. **Data is lost** at every run. | Quick experiments |
| `create-drop` | Like `create`, and drops the tables when the `SessionFactory` closes. | Tests |

(addition) In real projects, schema changes are done with migration tools (Flyway or Liquibase), not with `update`.

**My log with `create`:**

```text
Hibernate: drop table if exists Student
Hibernate: create table Student (id integer not null, name varchar(255), tech varchar(255), primary key (id)) engine=InnoDB
Hibernate: insert into Student (name,tech,id) values (?,?,?)
```

`hibernate.show_sql=true` prints the SQL. (addition) It prints `?` and **not the values**. To see the bound values, a logging category is needed ⚠️ (`org.hibernate.orm.jdbc.bind` at TRACE, in Hibernate 6+). `hibernate.format_sql=true` makes SQL easier to read.

---

## 9. SessionFactory vs Session (thread-safety) 🔴

| | `SessionFactory` | `Session` |
|---|---|---|
| Weight | Heavy (reads config, builds metadata and pool) | Light |
| How many | **One per app** (per database) | **One per unit of work** (request/task) |
| Thread-safe? | **Yes** | **No** |
| Lifetime | Whole app | Short |
| Close | At app shutdown | When the unit of work ends |

Why a `Session` is not thread-safe: it holds a **persistence context** (a cache of loaded objects, section 12) and a JDBC connection. A JDBC `Connection` is also not thread-safe. Two threads on one session can mix up data.

Links to my earlier topics:

- A servlet has **one instance and many threads**. So I must not keep a `Session` as a field of a servlet. Open one inside `doGet`/`doPost`, and close it there.
- A `SessionFactory` can be a static/singleton field. A `Session` must not.
- Jersey creates a new resource object per request, but a shared field is still dangerous if it is static.

Closing: both `Session` and `SessionFactory` can be used in try-with-resources (Core Java: `AutoCloseable`). For a factory that lives for the whole app, I close it once on shutdown (`HibernateUtil.shutdown()`).

---

## 10. Transactions and rollback (addition) 🔴

A **transaction** = a group of DB operations that succeed **all together or not at all**. Hibernate needs one for writes.

Pattern (same idea as JDBC `commit` / `rollback`):

```text
begin -> do work -> commit
                \-> exception -> rollback -> rethrow
```

Rules:

- No `commit()` = **nothing is saved** (that was my "no data" problem).
- If an exception happens, **rollback**, then **rethrow**. Never do only `System.out.println(e)`. (This is exactly what made my servlet return 200 OK on failure.)
- After an exception, **throw away the Session**. Its state may be broken. Do not reuse it.
- Hibernate exceptions are **unchecked** (`RuntimeException`), so no `throws` needed.
- Later in Spring: `@Transactional` does the begin/commit/rollback for me. By default it rolls back on **unchecked** exceptions only (not on checked ones).

---

## 11. CRUD (read, update, delete)

### Read: `FetchData` (only the lines that differ from `Main`)

```java
try (Session session = HibernateUtil.getSessionFactory().openSession()) {
    Student student = session.find(Student.class, 103);   // SELECT now. Returns null if not found
    if (student == null) {                                // (addition) my code skipped this check
        System.out.println("No student with id 103");
        return;
    }
    System.out.println(student);
} finally {
    HibernateUtil.shutdown();
}
// My real output:
// Hibernate: select s1_0.id,s1_0.name,s1_0.tech from Student s1_0 where s1_0.id=?
// Student{id=103, name='Aachuuu', tech='Java'}
```

(`s1_0` is just an alias Hibernate gives to the table.) Reading does not change data, so it works without `commit()`. Still, it is a good habit to use a transaction in real apps.

### Update: `UpdateData`

**My version (`merge` with a new object):**

```java
Student student = new Student();
student.setId(101);
student.setName("Miss.Aachal Vaishnav");   // trailing space removed
student.setTech("Software engineer");

Transaction tx = session.beginTransaction();
session.merge(student);
tx.commit();
// Hibernate: select s1_0.id,s1_0.name,s1_0.tech from Student s1_0 where s1_0.id=?
// Hibernate: update Student set name=?,tech=? where id=?
```

How `merge()` works (addition):

1. Hibernate does a `SELECT` for id `101` (that is the first line in my log).
2. Row found: it copies the values from my object into the loaded object. At commit, it runs `UPDATE`.
3. Row **not** found: it treats my object as new and **INSERTs** a row. A wrong id creates a new row silently!
4. Every field of my object is copied. Fields I did not set (`null`) **overwrite** the DB values.
5. `merge()` returns a **new managed copy**. My own `student` object is still not managed.

**Better way: dirty checking (addition)**

```java
Transaction tx = session.beginTransaction();
Student s = session.find(Student.class, 101);   // s is now "managed"
s.setTech("Software engineer");                 // no merge(), no update() call
tx.commit();                                    // Hibernate sees the change and updates
// Expected: select ... then update Student set name=?,tech=? where id=?
```

Hibernate keeps a copy of the loaded state. At flush it compares and writes any difference. This is called **dirty checking**. (It updates all columns by default, as my log shows `set name=?,tech=?`.)

### Delete: `DeleteData`

```java
Transaction tx = session.beginTransaction();
Student student = session.find(Student.class, 104);  // find first
if (student != null) {                               // (addition) my code had no check
    session.remove(student);
}
tx.commit();
// Hibernate: select s1_0.id,s1_0.name,s1_0.tech from Student s1_0 where s1_0.id=?
// Hibernate: delete from Student where id=?
```

Without the `null` check, a missing id makes `remove(null)` fail with an exception ⚠️ (test it: use id `999` and write what you see).

---

## 12. Persistence context and entity states (addition)

**Persistence context** = the "notebook" inside a `Session` that tracks every loaded/saved object. It is also the **first-level cache**. It is always on. It lives and dies with the `Session`.

```java
Student a = session.find(Student.class, 101);  // SELECT runs
Student b = session.find(Student.class, 101);  // NO SQL. Same object from the cache
System.out.println(a == b);                    // true (expected)
```

**Entity states**

| State | Meaning | How an object gets there |
|---|---|---|
| **Transient** | New object. Hibernate does not know it. No row. | `new Student()` |
| **Persistent (managed)** | Tracked by an **open** session. Changes are saved at flush. | `persist()`, `find()`, `merge()` (returns it) |
| **Detached** | Was managed, but the session is closed (or cleared). The row exists, but nobody tracks the object. | `session.close()`, `detach()`, `clear()` |
| **Removed** | Scheduled for deletion. | `remove()` |

```text
transient --persist--> persistent --close/detach--> detached
                           ^   \                        |
                      find |    \--remove--> removed    |
                           |                            |
                           +--------- merge ------------+
```

Link: in my `UpdateData`, the `new Student()` with id 101 is a **detached-like** object (it has an id but nobody tracks it). That is why `merge()` was the right method for it, not `persist()`.

**Flush** = Hibernate sends pending SQL to the DB. It happens at `commit()`, before some queries, or when I call `session.flush()`. A flush is **not** a commit. The data is permanent only after commit.

---

## 13. Lazy vs eager loading (addition)

In my notes, "eager/lazy" was about loading **one entity**:

```java
// EAGER style: DB is hit now
Student s = session.find(Student.class, 101);          // SQL runs here

// LAZY style: returns a PROXY (empty placeholder). No SQL yet
Student ref = session.getReference(Student.class, 101);
System.out.println("got reference");                   // no SQL so far
System.out.println(ref.getName());                     // SQL runs HERE
```

Use `getReference` when I only need the object as a link and may never read its fields. Examples: setting a foreign key.

If the row does not exist, `find()` returns `null`, but `getReference()` throws `EntityNotFoundException` **later**, when I use the proxy.

### `LazyInitializationException` 🔴

```java
Student ref;
try (Session session = HibernateUtil.getSessionFactory().openSession()) {
    ref = session.getReference(Student.class, 101);   // proxy, not loaded
}                                                     // session closed here
System.out.println(ref.getName());                    // LazyInitializationException (expected)
// message is like: could not initialize proxy [project.Student#101] - no Session ⚠️
```

Cause: the proxy needs an **open Session** to load its data. The session was closed (the object is now detached). Fix: use the data **inside** the session, or load it with `find()` / a fetch query. Do **not** keep the session open "just in case".

Fetch type on relationships (later topic): `@OneToMany` is **lazy** by default, `@ManyToOne` is **eager** by default (⚠️ I will confirm this in the relationships topic).

### N+1 problem (preview, full detail comes with relationships)

If one query loads N students (**1** query) and then, for each student, I touch a lazy collection (for example `student.getLaptops()`), Hibernate runs **N more** queries. Total: **N + 1**. Example: 100 students = 101 queries.

Fixes (later): `join fetch` in HQL, entity graphs, `@BatchSize`, or load only the data needed (DTO projection).

---

## 14. Changing names: `@Entity`, `@Table`, `@Column`

By default, the table name = entity name = class name, and column name = field name. To change it:

```java
@Entity                         // entity name stays "Student" (default)
@Table(name = "student_table")  // table name only
public class Student {

    @Id
    @Column(name = "student_id")
    private int id;

    @Column(name = "student_name")
    private String name;

    @Column(name = "student_tech")
    private String tech;
}
```

| Annotation | What it changes |
|---|---|
| `@Entity(name = "X")` | Entity name (used in HQL/JPQL: `from X`). It is also the **default table name** if there is no `@Table`. |
| `@Table(name = "x")` | Table name only. |
| `@Column(name = "x")` | Column name only. |

### My question: "entity vs table will create a new table even if the table already exists. Explain."

Hibernate (with `hbm2ddl.auto=update` or `create`) looks for a table **by name**. It does not know my "old" table and my "new" name are the same thing.

1. Old state: the table `Student` exists.
2. I change `@Entity(name = "StudentEntity")` and do **not** write `@Table`. The default table name now becomes `StudentEntity`.
3. With `update`, Hibernate looks for `StudentEntity`. It does not exist, so it creates it. The old `Student` table is **left alone**, with its data.
4. If I write `@Table(name = "Student")` too, the table name stays `Student` and no new table is created. This is why `@Table` is the safe way to fix the table name.

The same happens with columns: if I add `@Column(name = "student_id")` on an existing table with `update`, Hibernate **adds** a new column `student_id` and **keeps** the old `id` column (it never renames or drops). The old `id` is `not null` with no default, so new inserts may fail ⚠️ (depends on MySQL strict mode: test it).

How to handle it: in development, drop the old table by hand (or use `create`). If the data matters, rename with SQL (`ALTER TABLE ... RENAME ...`). In real projects, use Flyway or Liquibase.

---

## 15. Exceptions in Hibernate (addition) 🔴

```text
SQLException (checked, from JDBC driver)
      |  wrapped by Hibernate
      v
org.hibernate.exception.JDBCException   (ConstraintViolationException, SQLGrammarException, ...)
      |  extends
      v
HibernateException  ->  PersistenceException (JPA)  ->  RuntimeException (unchecked)
```

- **Hibernate wraps** the checked `SQLException` into an **unchecked** exception and keeps it as the **cause**. Use `e.getCause()` to see the original MySQL message. This is "wrapping with a cause".
- I must **not** swallow it (`catch (Exception e) { System.out.println(e); }`). Catch only to roll back or add information, then **rethrow**.
- In Spring (later): `@Repository` classes get these exceptions translated to Spring's `DataAccessException` family (for example `DataIntegrityViolationException` for my duplicate id). That way the service layer does not depend on Hibernate.
- Not found is **not** an exception for `find()`: it returns `null`. Spring Data JPA's `findById` returns `Optional` for the same reason (Core Java link: `Optional`).

---

## 16. Connections to later topics

- **Relationships** (`@OneToMany`, `@ManyToOne`, ...): lazy/eager, N+1, cascade.
- **Spring Data JPA**: repositories replace `Session` code, `@Transactional` replaces my try/catch/rollback.
- **JUnit**: test the persistence layer with an in-memory DB and `create-drop`.
- **Git**: `hibernate.cfg.xml` has no password now. Check with `git diff` before every commit.

---

## 17. Interview Q&A

### Basic

**Q1. What is ORM and why do we use it?**
ORM maps classes to tables, fields to columns, and objects to rows. It removes the manual SQL and `ResultSet` mapping, so development is faster. The cost is less control over SQL and some overhead.

**Q2. What is Hibernate? How is it related to JPA?**
Hibernate is an ORM tool. JPA (Jakarta Persistence) is the **standard**; Hibernate is one **implementation** of it. Spring Data JPA sits on top of JPA and uses Hibernate underneath.

**Q3. Does Hibernate replace JDBC?**
No. Hibernate uses JDBC underneath. It generates the SQL and does the mapping, but the driver still talks to the database.

**Q4. `SessionFactory` vs `Session`?**
`SessionFactory`: heavy, thread-safe, created once per app, creates sessions. `Session`: light, **not** thread-safe, one per unit of work, does the actual CRUD.

**Q5. What is `hibernate.cfg.xml` and where do I put it?**
The XML file with DB connection and Hibernate settings. In Maven, it goes in `src/main/resources` so it is on the classpath. `configure()` reads it.

**Q6. Why do I need `@Entity` and `@Id`?**
`@Entity` tells Hibernate to manage the class. `@Id` marks the primary key. Without `@Id`, Hibernate fails at startup (`has no identifier`).

**Q7. What does `hbm2ddl.auto` do? Name the values.**
It creates or changes tables from the entities. Values: `none`, `validate`, `update`, `create`, `create-drop`.

### Intermediate

**Q8. Why was nothing saved when I called `persist()` without commit?**
Hibernate runs with autocommit off. `persist()` only registers the object. SQL goes out at flush, and the data becomes permanent only after `commit()`.

**Q9. `persist()` vs the old `save()`?**
`persist()` is JPA standard and returns `void`. `save()` was Hibernate-only and returned the id. `save()`, `update()` and `saveOrUpdate()` were removed in Hibernate 7.

**Q10. `find()` vs `getReference()`?**
`find()` queries the DB now and returns the entity or `null`. `getReference()` returns a lazy proxy without a query. The query runs on first use. A missing row causes `EntityNotFoundException` at that point, and a closed session causes `LazyInitializationException`.

**Q11. `persist()` vs `merge()`?**
`persist()` is for **new** (transient) objects and makes that same object managed. `merge()` copies the state of a **detached or new** object onto a managed copy and returns that copy. `merge()` on a missing id inserts a new row.

**Q12. What is the persistence context / first-level cache?**
The per-`Session` cache that tracks all loaded and saved entities. Two `find()` calls for the same id in one session run only one SELECT and return the same object.

**Q13. Explain entity states.**
Transient (new, unknown to Hibernate), persistent (managed by an open session), detached (session closed), removed (scheduled for delete).

**Q14. 🔴 Is `Session` thread-safe? Where do I store `SessionFactory`?**
No, `Session` is not thread-safe. It holds a persistence context and a JDBC connection. One session per thread/request. `SessionFactory` is thread-safe and is shared, for example as a singleton.

**Q15. 🔴 How do I handle a transaction correctly in plain Hibernate?**
`beginTransaction()`, do the work, `commit()`. In `catch`, call `rollback()` if the transaction is active, then **rethrow**. Close the session in try-with-resources. Do not reuse a session after an exception.

**Q16. 🔴 What kind of exception does Hibernate throw for a duplicate primary key? What happens to the `SQLException`?**
A `ConstraintViolationException` (a `JDBCException`, so a `HibernateException` and a `PersistenceException`, unchecked). The original `SQLException` is kept as the **cause**. I should not swallow it, otherwise the caller thinks the save worked.

**Q17. Why is `update` / `create` not good for production?**
`create` drops data. `update` only adds, never renames or removes, and can leave the schema half-changed with no history. Use `validate` or `none` with Flyway/Liquibase.

### Tricky / output-based

**Q18. How many SELECTs run, and what does it print?**

```java
Student a = session.find(Student.class, 101);
Student b = session.find(Student.class, 101);
System.out.println(a == b);
```
One SELECT. Prints `true`. The second call is served from the first-level cache.

**Q19. What happens here?**

```java
Student ref;
try (Session s = sf.openSession()) {
    ref = s.getReference(Student.class, 101);
}
System.out.println(ref.getName());
```
`LazyInitializationException`. The proxy was never loaded, and its session is closed now. Fix: read the data inside the session, or use `find()`.

**Q20. 🔴 `DeleteData` runs with id 999 that does not exist. What happens?**
`find()` returns `null`. `session.remove(null)` throws an exception (and the code leaks the session, because no `finally`). Fix: check for `null` and use try-with-resources/rollback.

**Q21. I run `UpdateData` after only setting `setName(...)` on a new `Student(101)`. What happens to `tech`?**
`merge()` copies all fields, so `tech` becomes `null` in the DB. Safer: `find()` the object, then change only what is needed.

**Q22. `hbm2ddl.auto=create`. I run `Main` (insert 101), then `FetchData` for 101. What do I get?**
`null`. Every `buildSessionFactory()` drops and recreates the table, so row 101 is gone when `FetchData` starts. Use `update`.

**Q23. 🔴 I run `Main` twice with `update` and the same id. What happens and why?**
The second run fails with a duplicate primary key error (`ConstraintViolationException`, with `SQLIntegrityConstraintViolationException` as cause). `persist()` always INSERTs. Without a rollback and `finally`, the session and factory stay open.

**Q24. I add `@Column(name="student_name")` on an existing table with `update`. What happens?**
Hibernate adds a new column `student_name` and keeps the old `name` column. Old data is not moved, and the new column is empty for old rows. Hibernate never renames columns.

**Q25. I forget `sessionFactory.close()`. What happens?**
Nothing closes it automatically. The built-in connection pool stays open until the JVM exits. In a long-running app, this leaks connections.

---

## 18. Quick Revision

- ORM maps class = table, field = column, object = row. Hibernate sits on top of JDBC.
- JPA is the standard. Hibernate implements it. Spring Data JPA sits on top.
- Setup: `hibernate-core` + MySQL driver, `hibernate.cfg.xml` in `src/main/resources`, `@Entity` + `@Id`, register the class.
- Secrets: no password in the XML. Use env variables (`DB_USER`, `DB_PASSWORD`).
- `SessionFactory`: heavy, thread-safe, **one per app**. `Session`: light, **not thread-safe**, one per unit of work.
- Close resources: try-with-resources for `Session`, `close()` the factory at shutdown.
- Writes need a **transaction**. No `commit()` means nothing saved. On exception: **rollback + rethrow**.
- `persist` = INSERT for a new object. `merge` = copy a detached/new object onto a managed one (can insert if the id is missing). `remove` = delete a managed object. `find` = SELECT now, `null` if missing. `getReference` = lazy proxy.
- Hibernate 7 removed `save`, `update`, `saveOrUpdate`, `delete`, `load`.
- Dirty checking: change a managed object and commit. No `update()` call needed.
- First-level cache = persistence context (per Session).
- States: transient, persistent, detached, removed.
- `LazyInitializationException` = proxy used after the session closed.
- N+1 = 1 query for the list + N queries for lazy data. Fix with `join fetch` etc. (later).
- `hbm2ddl.auto`: `none`, `validate`, `update`, `create`, `create-drop`. `create` wipes data. `update` never renames or drops.
- `@Entity(name)` = entity name (also default table name), `@Table` = table name, `@Column` = column name. Renaming with `update` creates new tables/columns.
- Hibernate wraps `SQLException` in unchecked `HibernateException` subclasses and keeps the cause. Never swallow it.