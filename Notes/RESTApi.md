# REST API, Topic 1: REST Basics, Jersey (JAX-RS), JAXB/JSON, Content Negotiation, Jersey + JDBC, Spring Boot REST + JPA

> Course: Telusko | Build: Maven | Server: Tomcat (Jersey WAR), embedded Tomcat (Spring Boot) | DB: MySQL
> Prerequisites: Servlets, JDBC, Maven, Core Java (annotations, Optional, method references)

---

## 1. Big picture: why REST APIs?

- Building a weather app by installing sensors in every part of the world would cost billions. Instead, companies already own the data and **expose it as web services** on the internet.
- My app sends an **HTTP request** to their server and gets **data** back. Calling it through a defined URL contract is using their **API** (Application Programming Interface).
- I want **data, not an HTML page**. The server replies in a **structured text format**, so that every client can parse it:
    - **XML** (tags) or **JSON** (key-value) → *structure is required because random text can't be parsed reliably.*
- Servlets can do this (set a content type, write JSON with `PrintWriter`), but I'd write all the `doGet/doPost` and parsing myself. **REST frameworks** let me return a plain Java object and they handle the conversion.

| | XML | JSON |
|--|-----|------|
| Syntax | Tags `<name>Aachal</name>` | `{"name":"Aachal"}` |
| Size | Heavier | Lighter |
| JavaScript friendliness | Needs parsing | Native |
| Strengths | Attributes, namespaces, strict schemas | Simplicity, mobile/web APIs (most common today) |
| Java binding (this topic) | JAXB (`@XmlRootElement`) | JSON-B (Jersey) / Jackson (Spring) |

## 2. REST rules (addition)

- **Resource** = a noun identified by a URL (`/persons/2`). **Representation** = its XML/JSON form.
- **CRUD ↔ HTTP methods:**

| CRUD | HTTP | Safe | Idempotent | Typical success status |
|------|------|------|-----------|------------------------|
| Create | `POST /persons` | No | **No** (repeat = duplicate) | 201 Created |
| Read | `GET /persons`, `GET /persons/2` | Yes | Yes | 200 OK |
| Update | `PUT /persons/2` | No | **Yes** (repeat = same result) | 200 / 204 |
| Delete | `DELETE /persons/2` | No | Yes | 204 No Content |
| Partial update | `PATCH` | No | Not guaranteed | 200 |

- **Statelessness:** every request carries all the information the server needs. No server-side `HttpSession` per client (links to the Servlet session topic). Login state is sent as a token on each request. (addition)
- Other REST constraints (addition): client-server, cacheable, uniform interface, layered system.
- **Common statuses:** 200, 201, 204, 400 (bad request), 404, 405 (method not allowed), 406 (cannot produce the requested `Accept`), 415 (cannot read the request `Content-Type`), 500.

## 3. Servlet vs REST framework

| | Servlet | Jersey / Spring REST |
|--|---------|----------------------|
| I write | `doGet/doPost`, read parameters, write text | A method that **returns an object** |
| Conversion to XML/JSON | Manual | Automatic (marshalling) |
| URL mapping | `@WebServlet("/x")` | `@Path` / `@GetMapping` per **method** |
| Underlying | Container | **Still a servlet** (`ServletContainer` / `DispatcherServlet`) |

## 4. Marshalling (JAXB)

### 4.1 What happens on `GET /webapi/person` (my Hinglish steps, translated)

1. The client sends `GET /webapi/person`.
2. Jersey finds the matching resource method and calls `PersonResource.getPerson()` (on a **new** `PersonResource` object, see A6).
3. The method builds a Java object (`name = "Aachal"`, `points = 60`).
4. **JAXB** converts the object to XML (response = Java object → XML).
5. The client receives text such as `<person><name>Aachal</name>...</person>`. A browser can only display text, and it never receives a Java object.

### 4.2 Pieces involved
- `@XmlRootElement` (`jakarta.xml.bind.annotation`) marks the class as XML-convertible. The class needs a **public no-arg constructor** and getters/setters.
- JAXB = Jakarta XML Binding. Its implementation (`jaxb-runtime`) does the work.

### 4.3 Manual JAXB demo (addition, what Jersey does internally)
```java
JAXBContext ctx = JAXBContext.newInstance(Person.class);
Marshaller m = ctx.createMarshaller();
m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);

Person p = new Person(); p.setName("Aachal"); p.setPoints(60);
m.marshal(p, System.out);
// Output:
// <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
// <person>
//     <name>Aachal</name>
//     <points>60</points>
// </person>

// Reverse (unmarshalling, used for @Consumes request bodies):
Person back = (Person) ctx.createUnmarshaller().unmarshal(new StringReader("<person><name>X</name><points>1</points></person>"));
```
`JAXBContext.newInstance` throws the checked `JAXBException`.

## 5. Jersey project setup (Maven WAR)

**`pom.xml` pieces and why:**
| Dependency | Purpose |
|-----------|---------|
| `jersey-bom` (in `dependencyManagement`, `<scope>import</scope>`) | Manages all Jersey versions in one place, so the Jersey dependencies below need no `<version>` (Maven topic: dependency management/BOM) |
| `jersey-container-servlet` | Runs Jersey as a servlet in Tomcat |
| `jersey-hk2` | Jersey's dependency-injection engine (needed explicitly since Jersey 3) |
| `jersey-media-jaxb` + `jaxb-runtime` | XML support (annotations + implementation) |
| `jersey-media-json-binding` | JSON support (JSON-B). I added it when moving to JSON |
| `mysql-connector-j` | JDBC driver. Should be `runtime` scope (bug B12) |

`<packaging>war</packaging>` and `<finalName>RestApiDemo1</finalName>` → deployed to Tomcat as **context path `/RestApiDemo1`**.

**URL anatomy:**
```
http://localhost:8080 / RestApiDemo1 / webapi / persons / person / 2
                        context path   app path  class     method   path param
                        (WAR name)     (A15)     @Path     @Path
```

## 6. Jersey annotations (everything I used)

| Annotation | Package | Where | Meaning |
|-----------|---------|-------|---------|
| `@Path("persons")` | `jakarta.ws.rs` | Class | Makes the class a **root resource** at this URL segment |
| `@Path("person/{id}")` | `jakarta.ws.rs` | Method | Sub-path under the class path. `{id}` is a **template variable** |
| `@GET` / `@POST` / `@PUT` / `@DELETE` | `jakarta.ws.rs` | Method | The HTTP method this method handles |
| `@Produces(...)` | `jakarta.ws.rs` | Class/method | Response media type(s), matched with `Accept` |
| `@Consumes(...)` | `jakarta.ws.rs` | Class/method | Request body media type(s), matched with `Content-Type` |
| `@PathParam("id")` | `jakarta.ws.rs` | Parameter | Injects the `{id}` value from the URL, converted to the parameter type (`int`) |
| (no annotation) `Person person` | | Parameter | The **entity parameter**: Jersey unmarshals the request body into it. Only one per method |
| `@XmlRootElement` | `jakarta.xml.bind.annotation` | Class | Lets JAXB convert it to/from XML |
| `@QueryParam("q")` (addition) | `jakarta.ws.rs` | Parameter | Reads `?q=...` |
| `@ApplicationPath("webapi")` (addition) | `jakarta.ws.rs.core.Application` subclass | Class | Sets the base path for all resources (A15) |

`MediaType.APPLICATION_XML` = `"application/xml"`, `MediaType.APPLICATION_JSON` = `"application/json"`, `MediaType.TEXT_PLAIN` = `"text/plain"`.

## 7. Jersey step by step (my code, in the order I built it)

### 7.1 Hello resource (from the archetype)
```java
@Path("myresource")
public class MyResource {
    @GET
    @Produces(MediaType.TEXT_PLAIN)
    public String getIt() { return "Got it!"; }
}
// GET http://localhost:8080/RestApiDemo1/webapi/myresource  ->  Got it!
```

### 7.2 Return an object as XML
```java
@XmlRootElement
public class Person {
    private String name;
    private int points;
    public Person() {}                       // JAXB needs the no-arg constructor
    // getters/setters ...
}

@Path("person")
public class PersonResource {
    @GET
    @Produces(MediaType.APPLICATION_XML)
    public Person getPerson() {
        Person p1 = new Person(); p1.setName("Aachal"); p1.setPoints(60);
        return p1;
    }
}
// GET .../webapi/person  ->
// <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
// <person><name>Aachal</name><points>60</points></person>
```

### 7.3 Return a list as a resource
```java
@GET
@Produces(MediaType.APPLICATION_XML)
public List<Person> getPerson() {
    // build p1 (Aachall, 600) and p2 (Aachal Vaishnav, 60)
    return Arrays.asList(p1, p2);
}
// <persons><person>...</person><person>...</person></persons>   ⚠️ wrapper name, see section C
```

### 7.4 In-memory repository (mock)
```java
public class PersonRepository {
    List<Person> persons = new ArrayList<>();          // 2 persons added in the constructor
    public List<Person> getPersons() { return persons; }
    public Person getPerson(String name) {
        for (Person p : persons) if (p.getName().equalsIgnoreCase(name)) return p;
        return null;                                   // null -> JAX-RS sends 204 (A7)
    }
    public void create(Person p) { persons.add(p); }
}
```
The resource keeps `PersonRepository repo = new PersonRepository();` as a field.
**Gotcha (bug B1):** the resource is created **per request**, so `repo` (and its list) is re-created each time. A POST succeeds (200) and prints `Person{name='Aachall', points=600}` in the console, but the next GET won't show the new person.

### 7.5 Path parameter and POST
```java
@GET
@Path("person/{name}")                                 // {name} = placeholder
@Produces(MediaType.APPLICATION_XML)
public Person getPerson(@PathParam("name") String name) { return repo.getPerson(name); }

@POST
@Path("person")
public Person createPerson(Person p) {                 // entity parameter = request body, unmarshalled by JAXB
    System.out.println(p);
    repo.create(p);
    return p;                                          // echoed back as the response body
}
// GET  .../webapi/persons/person/Aachall  -> <person><name>Aachall</name><points>600</points></person>
// POST .../webapi/persons/person   Content-Type: application/xml
//      <person><name>Aachall</name><points>600</points></person>   -> 200 OK, console: Person{name='Aachall', points=600}
```

### 7.6 Content negotiation (XML and JSON)
- Add the `jersey-media-json-binding` dependency, then list both types:
```java
@GET
@Path("all")
@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
public List<Person> getPersons() { return repo.getPersons(); }
```
- The **client chooses** with the `Accept` header:
    - `Accept: application/json` → `[{"id":1,"name":"Aachall","points":600}, ...]`
    - `Accept: application/xml` → `<persons>...</persons>`
    - No preference (`*/*`) → the first listed type (JSON here).
    - `Accept: text/html` → **406 Not Acceptable**.
- Switching from `@Produces(XML)` to `@Produces(JSON)` needed no change in the method body. That is the benefit of marshalling.
- Request body: `@Consumes({JSON, XML})` + the request `Content-Type`. Wrong type → **415**.

### 7.7 Jersey + JDBC (database `restdb`)
```sql
CREATE DATABASE restdb;
USE restdb;
CREATE TABLE person(
  id INT PRIMARY KEY,     -- my version had no PRIMARY KEY (bug B7)
  name VARCHAR(40),
  points INT
);
```
`Person` gets an `int id` field. `PersonRepository` now runs JDBC (final version, same as my code; resource handling is fixed in 7.8):
```java
public Person getPerson(int id) {
    String sql = "Select * from person Where id=" + id;           // better: PreparedStatement (B6)
    try {
        Statement state = conn.createStatement();
        ResultSet result = state.executeQuery(sql);
        if (result.next()) {
            Person person = new Person();
            person.setId(result.getInt(1));
            person.setName(result.getString(2));
            person.setPoints(result.getInt(3));
            return person;
        }
    } catch (SQLException e) { System.out.println(e); }           // swallowed! (B3)
    return null;                                                  // fixed: no blank Person (B4)
}
// createPerson: INSERT ... VALUES (?,?,?)   | updatePerson: UPDATE person SET name=?,points=? WHERE id=?
// deletePerson: DELETE FROM person WHERE id=?
```

**Final resource (CRUD):**
```java
@Path("persons")
public class PersonResource {
    PersonRepository repo = new PersonRepository();               // per-request! see B1

    @GET @Path("all")
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public List<Person> getPersons() { return repo.getPersons(); }

    @GET @Path("person/{id}")
    @Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Person getPerson(@PathParam("id") int id) { return repo.getPerson(id); }   // null -> 204

    @POST @Path("person")
    @Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Person createPerson(Person person) { repo.createPerson(person); return person; }

    @PUT @Path("person")                                          // update, or create if missing (upsert)
    @Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
    public Person updatePerson(Person person) {
        if (repo.getPerson(person.getId()) == null) repo.createPerson(person);
        else repo.updatePerson(person);
        return person;
    }

    @DELETE @Path("person/{id}")
    public void deletePerson(@PathParam("id") int id) {           // void -> 204 No Content
        if (repo.getPerson(id) != null) repo.deletePerson(id);
    }
}
```
- `@Produces` is for data **coming from** the server, and `@Consumes` is for data **sent to** the server.
- PUT creating a missing resource is valid (PUT is **idempotent**: repeating it gives the same final state).

### 7.8 Improved version (addition)
```java
public List<Person> getPersons() {
    String sql = "SELECT id, name, points FROM person";
    List<Person> persons = new ArrayList<>();
    try (Connection conn = DriverManager.getConnection(URL, USER, System.getenv("DB_PASSWORD"));
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {                      // all closed automatically, in reverse order
        while (rs.next()) {
            Person p = new Person();
            p.setId(rs.getInt("id")); p.setName(rs.getString("name")); p.setPoints(rs.getInt("points"));
            persons.add(p);
        }
    } catch (SQLException e) {
        throw new InternalServerErrorException("Could not read persons", e);   // HTTP 500, cause kept (not 200 + empty list)
    }
    return persons;
}

// Resource: 404 for a missing id
@GET @Path("{id}")
public Person getPerson(@PathParam("id") int id) {
    Person p = repo.getPerson(id);
    if (p == null) throw new NotFoundException("No person with id " + id);     // 404
    return p;
}

// Resource: 201 Created
@POST
public Response create(Person p) {
    repo.createPerson(p);
    return Response.created(URI.create("persons/" + p.getId())).entity(p).build();
}
```
For a real app, use a **connection pool** (e.g., HikariCP) instead of `DriverManager` per call.

### 7.9 Testing with curl (addition, ⚠️ not run by me)
```
curl -H "Accept: application/json" http://localhost:8080/RestApiDemo1/webapi/persons/all
curl -X POST   -H "Content-Type: application/json" -d '{"id":3,"name":"Riya","points":10}' .../persons/person
curl -X PUT    -H "Content-Type: application/json" -d '{"id":3,"name":"Aachu","points":20}' .../persons/person
curl -X DELETE .../persons/person/3      # expect 204
```

## 8. Thread-safety and exception notes for Jersey (weak spots)

- **Per-request resource instance (default)** → instance fields aren't shared, so there is no race. But a `new PersonRepository()` per request means a new connection per request (leak risk).
- If I made the resource or repository a **singleton** (`@Singleton`) and kept **one `Connection` field**, all request threads would share it. A `Connection` is **not thread-safe** (JDBC topic). Shared mutable data like a static `ArrayList` also races.
- **Exception propagation:** an unchecked exception from the resource method is mapped by Jersey to **500**. `WebApplicationException` subclasses (`NotFoundException` → 404, `BadRequestException` → 400, ...) give the status I choose. Swallowing the exception (`System.out.println(e)`) makes the client see **success**. Custom mapping: `ExceptionMapper<T>` (addition, later).

## 9. Spring Boot REST + JPA

### 9.1 Project and `pom.xml`
- `spring-boot-starter-parent` → manages versions (so `mysql-connector-j` needs no version, only `runtime` scope).
- `spring-boot-starter-webmvc` ("Spring Web", ⚠️ check the starter name for my Boot version) → Spring MVC + embedded Tomcat + Jackson (JSON). It brings the web dependencies in one starter (Maven topic: starters).
- `spring-boot-starter-data-jpa` → Spring Data JPA + Hibernate (the JPA implementation) + connection pool (HikariCP).
- `spring-boot-starter-webmvc-test` (`test` scope) → JUnit 5 and test support.
- `spring-boot-maven-plugin` → builds an executable jar (`java -jar`).
- No WAR, no external Tomcat: the app runs at `http://localhost:8080/persons` (no context path, no `webapi`).

### 9.2 `application.properties`
```properties
spring.application.name=SpringRestAPI
spring.datasource.url=jdbc:mysql://localhost:3306/restdb
spring.datasource.username=root
spring.datasource.password=${DB_PASSWORD}      # env variable. Never commit the real password (Git topic)
# spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver   <- optional, Boot detects it (A10)
```
- Without these properties the app fails at startup (A10).
- ⚠️ I created the `person` table manually. `spring.jpa.hibernate.ddl-auto` defaults to `none` for a real DB, so Hibernate won't create the table.

### 9.3 Entity and repository
```java
@Entity                                   // jakarta.persistence: this class maps to a table (name defaults to `person`)
public class Person {
    @Id                                   // primary key column
    int id;                               // columns id, name, points map by field name
    String name;
    int points;
    // getters/setters/toString
}

public interface PersonRepository extends CrudRepository<Person, Integer> { }
//                                         entity type ^   ^ primary key type (wrapper, not int)
```
- **I write no implementation.** Spring Data generates it at runtime (`SimpleJpaRepository`, backed by Hibernate → JDBC). This replaces my whole hand-written JDBC `PersonRepository`.
- Methods I get for free: `save`, `findById`, `findAll`, `existsById`, `deleteById`, `count`.
- `Person` has no explicit constructor, so Java provides the default no-arg one that JPA needs.

### 9.4 Controller (my GET code, with comments)
```java
@RestController                           // = @Controller + @ResponseBody: return values are written as JSON, not treated as view names
@RequestMapping("persons")                // base path for all methods in the class: /persons
public class PersonController {

    @Autowired                            // Spring injects the repository bean (field injection; constructor injection is preferred, B14)
    PersonRepository repo;

    @GetMapping                           // GET /persons
    public List<Person> getAllPersons() {
        return (List<Person>) repo.findAll();     // cast: see B13 (use ListCrudRepository)
    }

    @GetMapping("/{id}")                  // GET /persons/2
    public ResponseEntity<Person> getPerson(@PathVariable Integer id) {
        return repo.findById(id)                          // Optional<Person>
                .map(ResponseEntity::ok)                  // present -> 200 + body   (method reference)
                .orElseGet(() -> ResponseEntity.notFound().build());   // empty -> 404
    }
}
// GET /persons     -> [{"id":1,"name":"Aachall","points":600}, {"id":2,"name":"Aachal Vaishnav","points":60}]
// GET /persons/2   -> 200 + {"id":2,...}
// GET /persons/99  -> 404
```
**`findAll()` explained:** returns every row of the table as entity objects. Hibernate generates something like `select id, name, points from person`, runs it through JDBC, and maps each row to a `Person`. Replaces my `Select * from person` + `while(result.next())` loop. `CrudRepository.findAll()` returns `Iterable`.

**Constructor injection (addition):**
```java
private final PersonRepository repo;
public PersonController(PersonRepository repo) { this.repo = repo; }   // no @Autowired needed with a single constructor
```

### 9.5 POST, PUT, DELETE (addition, you listed these annotations but the code had only GET)
```java
@PostMapping                                              // POST /persons   (body = JSON)
public ResponseEntity<Person> createPerson(@RequestBody Person person) {   // @RequestBody: JSON -> Person (Jersey needs no annotation, Spring does)
    Person saved = repo.save(person);
    return ResponseEntity.created(URI.create("/persons/" + saved.getId())).body(saved);   // 201 + Location
}

@PutMapping("/{id}")                                      // PUT /persons/2
public ResponseEntity<Person> updatePerson(@PathVariable Integer id, @RequestBody Person person) {
    if (!repo.existsById(id)) return ResponseEntity.notFound().build();      // 404
    person.setId(id);
    return ResponseEntity.ok(repo.save(person));          // save() = INSERT or UPDATE
}

@DeleteMapping("/{id}")                                   // DELETE /persons/2
public ResponseEntity<Void> deletePerson(@PathVariable Integer id) {
    if (!repo.existsById(id)) return ResponseEntity.notFound().build();
    repo.deleteById(id);
    return ResponseEntity.noContent().build();            // 204
}
```
⚠️ `save()` with an id that already exists **updates** the row instead of failing. A POST with an existing id can silently overwrite it (it depends on how Spring Data decides "new"). Check this in the docs.

### 9.6 Spring annotations (everything above)
| Annotation | Meaning |
|-----------|---------|
| `@SpringBootApplication` | `@Configuration` + `@EnableAutoConfiguration` + `@ComponentScan`. Entry point with `SpringApplication.run(...)` |
| `@RestController` | Controller whose return values become the response body (JSON) |
| `@RequestMapping("persons")` | Maps a URL (and optionally HTTP method) to a class/method. Class level = base path |
| `@GetMapping` / `@PostMapping` / `@PutMapping` / `@DeleteMapping` | Shortcuts for `@RequestMapping(method = GET/POST/PUT/DELETE)` |
| `@PathVariable` | Reads `{id}` from the URL (Jersey: `@PathParam`) |
| `@RequestBody` | Converts the request body (JSON) to the parameter object |
| `@Autowired` | Asks Spring to inject a bean (here the repository) |
| `@Entity` | Maps the class to a DB table (JPA) |
| `@Id` | Marks the primary key field |
| `@GeneratedValue` (addition) | Auto-generated key (use with `AUTO_INCREMENT`) |
| `produces` / `consumes` attributes (addition) | Spring's equivalent of `@Produces`/`@Consumes`, e.g. `@GetMapping(produces = "application/json")`. JSON is the default |

XML in Spring needs an extra Jackson XML dependency ⚠️ (JSON works out of the box).

## 10. Jersey vs Spring

| | Jersey (JAX-RS) | Spring Boot REST |
|--|-----------------|------------------|
| Standard | Jakarta RESTful Web Services | Spring's own API |
| URL | `@Path` | `@RequestMapping` / `@GetMapping` |
| HTTP method | `@GET`, `@POST` | `@GetMapping`, `@PostMapping` |
| Path variable | `@PathParam` | `@PathVariable` |
| Request body | unannotated entity parameter | `@RequestBody` |
| Object lifecycle | New resource **per request** | Controller = **singleton** bean |
| Server | WAR on external Tomcat | Embedded Tomcat, `java -jar` |
| URL root | `/RestApiDemo1/webapi/...` | `/persons` |
| DB access | Manual JDBC repository | Spring Data JPA, interface only |
| JSON default | JSON-B (extra dependency) | Jackson (included) |
| Missing entity | `null` → 204 | I return `ResponseEntity` (404) |

## 11. Links to earlier topics

- **Servlets:** Jersey = one servlet, Spring MVC = `DispatcherServlet` (front controller). REST is stateless, so there is no `HttpSession` per client. Unlike a servlet (one instance, many threads), a Jersey resource is per request.
- **JDBC:** the manual repository is JDBC. Spring Data JPA/Hibernate generates the same JDBC calls for me. Resource closing, swallowed exceptions, and `Connection` thread-safety all repeat here.
- **Core Java:** `Optional`, method references (`ResponseEntity::ok`), lambdas, annotations, generics (`CrudRepository<Person,Integer>`), interfaces (repository with no implementation).
- **Maven:** BOM import, starters, `runtime` scope, WAR vs executable jar, `finalName`.
- **JUnit:** test Spring controllers with the test starter (a later topic), and test the repository against a test DB.
- **Git:** `${DB_PASSWORD}`; never commit `application.properties` with a real password.
- **Hibernate/JPA (next):** Hibernate is the JPA implementation under Spring Data. I haven't studied it yet, so only the essentials appear here.

## 12. Interview Q&A

### Basic
1. **What is a REST API?** An HTTP API following REST principles: resources identified by URLs, manipulated with HTTP methods, exchanged as representations (JSON/XML).
2. **Map CRUD to HTTP methods.** Create → POST, Read → GET, Update → PUT (PATCH for partial), Delete → DELETE.
3. **Why JSON or XML?** Structured, parseable formats so any client can read the data.
4. **What is Jersey?** The reference implementation of JAX-RS (Jakarta RESTful Web Services).
5. **What do `@Path`, `@GET`, `@Produces` do?** Map a URL, HTTP method, and response media type to a class/method.
6. **What is JAXB / `@XmlRootElement`?** Java ↔ XML binding. The annotation makes a class convertible.
7. **What is the Spring equivalent of `@Path` + `@GET`?** `@GetMapping("path")` (or `@RequestMapping`).

### Intermediate
8. **Does REST replace servlets?** No. Jersey and Spring MVC both run on a servlet (`ServletContainer` / `DispatcherServlet`) and hide the plumbing.
9. **`@Produces` vs `@Consumes`?** Response body type (vs `Accept`) vs request body type (vs `Content-Type`).
10. **What is content negotiation?** The client states the format it wants in the `Accept` header, and the server picks a matching representation (406 if none).
11. **406 vs 415?** 406: can't produce what `Accept` asks. 415: can't read the request `Content-Type`.
12. **`@PathParam` vs `@QueryParam`?** Path value (`/persons/2`) vs query string (`?id=2`).
13. **PUT vs POST?** POST creates (not idempotent). PUT replaces/updates a known resource (idempotent).
14. **Why is `@RestController` different from `@Controller`?** It adds `@ResponseBody`, so return values are written to the body (JSON), not resolved as view names.
15. **What does `CrudRepository<Person, Integer>` mean?** Entity type and primary-key type. Spring generates the implementation at runtime.
16. **`Optional`, `ResultSet`, `ResponseEntity`: what is each for?** `ResultSet` = raw JDBC rows. `Optional` = value may be absent. `ResponseEntity` = full HTTP response (status/headers/body).
17. **Why does Spring Boot fail to start with JPA but no datasource properties?** Auto-configuration needs a datasource URL. Without it the `DataSource` can't be built.
18. **`@Entity` and `@Id`?** Map a class to a table, and mark its primary key.

### Tricky / output-based
19. **(Thread-safety) In Jersey I POST a person to an in-memory `PersonRepository` field, then GET all. Is the new person there?** No. The resource (and its repository) is created per request, so each request starts with a fresh list. In Spring the repository is a singleton bean, and a shared `ArrayList` there would need thread-safe handling.
20. **(Thread-safety) Is a Spring controller thread-safe?** It is a singleton used by many threads, so it is safe only if stateless (no mutable fields). Don't keep a `Connection` or per-request data in fields.
21. **(Thread-safety) Why must a singleton repository not hold one shared `Connection`?** `Connection` isn't thread-safe. Concurrent requests would share transaction state. Use a pool (Spring: HikariCP via the DataSource).
22. **(Exception propagation) A repository catches `SQLException` and prints it. What does the client of `GET /persons/all` see when the DB is down?** `200 OK` with an empty list (swallowed). Fix: throw `InternalServerErrorException(msg, e)` → 500 and keep the cause.
23. **(Exception propagation) The DB connection failed inside the constructor and was swallowed. What happens on the first query?** `conn` is `null` → `NullPointerException` → 500, and the real cause is hidden.
24. **A JAX-RS method returns `null`. Status?** 204 No Content, not 404. Throw `NotFoundException` for 404.
25. **A `void` JAX-RS method (e.g., `@DELETE`) returns what status?** 204 No Content.
26. **POST works from Postman but gives 415. Likely cause?** Missing or wrong `Content-Type` header (e.g., not `application/xml`/`json`), so `@Consumes` doesn't match.
27. **A browser typed URL to a `@POST` method returns?** 405 Method Not Allowed. A browser address bar sends GET.
28. **Output-based:** `GET /persons/99` where no row exists, with my Spring controller. **Answer:** 404 (`orElseGet` branch).
29. **Why `spring.datasource.password=${DB_PASSWORD}`?** Keeps the secret out of Git. Spring resolves the placeholder from the environment.
30. **Why not expose `@Entity` classes directly in an API?** The API contract gets tied to the DB model, and lazy-loaded/sensitive fields leak. Use DTOs (later topic).

## Quick Revision

- REST = architectural style. The client gets a **representation** (JSON/XML) of a **resource** at a URL. It doesn't replace servlets: Jersey and Spring MVC run on one servlet each.
- CRUD ↔ POST/GET/PUT/DELETE. PUT/DELETE are idempotent, POST is not. Statuses: 200, 201, 204, 400, 404, 405, 406, 415, 500.
- Marshalling: Java → XML/JSON (response). Unmarshalling: body → Java (request). `@XmlRootElement` is only for XML. `JAXBContext` is used internally.
- Jersey = JAX-RS reference implementation (`jakarta.ws.rs`): `@Path`, `@GET/@POST/@PUT/@DELETE`, `@Produces` (response vs `Accept`), `@Consumes` (request vs `Content-Type`), `@PathParam`, unannotated entity parameter.
- Content negotiation: `@Produces({JSON, XML})` + the client's `Accept` header.
- Jersey URL = `/context-path/app-path/class-path/method-path`. Jersey resources are created **per request**: no state kept in the resource, and no new connection per request.
- JAX-RS: `null` → 204, `void` → 204. Use `NotFoundException` (404) and `InternalServerErrorException` (500).
- Never swallow `SQLException`. Use try-with-resources. `Connection` isn't thread-safe. Use a pool.
- Spring: `@RestController`, `@RequestMapping`, `@Get/Post/Put/DeleteMapping`, `@PathVariable`, `@RequestBody`, `@Autowired` (prefer constructor injection).
- JPA: `@Entity` + `@Id`. `CrudRepository<Entity, IdType>` is an interface, and Spring generates the implementation. `findAll()` → all rows, `findById()` → `Optional`.
- `ResponseEntity` = HTTP status + headers + body. `.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build())`.
- No datasource properties → Boot startup failure. Keep the password in an env variable (`${DB_PASSWORD}`).
- Spring controller = singleton (stateless!). Jersey resource = per request. Jersey WAR → external Tomcat. Spring Boot → embedded Tomcat jar.