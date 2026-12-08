# Spring Framework and Spring Boot: IoC/DI, XML Config, MVC REST, Spring JDBC, Spring Data JPA, and the Product (E-commerce) Mini Project

> Setup used (from my poms): Java 21, Maven, Spring Boot `4.1.2`, Spring Framework `7.0.8` (plain Spring demo), H2 in-memory DB, Lombok `1.18.48`, Postman, IntelliJ.
> Notes dated around 28 Oct 2026.
> Marks: **(addition)** = I added it. 🔴 = tests my weak spots (thread-safety, exception propagation, resources, secrets).

---
## 1. Spring in one page

- Java is the main enterprise language (scalable, secure, huge ecosystem).
- **Spring** started in **2003** to make enterprise Java (Java EE) simpler. It has many sub-projects: Spring Framework (core), **Spring Boot**, Spring Data, Spring Security (next note), and more. Site: spring.io.
- **Spring Framework** = the core container (IoC/DI) + modules (Web MVC, JDBC, ...).
- **Spring Boot** = a tool on top of the framework that removes setup work.

| | Spring Framework | Spring Boot |
|---|---|---|
| Config | I write it (XML/Java) | **Auto-configuration** + defaults |
| Server | I install and configure Tomcat | **Embedded Tomcat** inside the JAR |
| Dependencies | I pick each version | **Starters** (one dependency brings a compatible set) |
| Run | Deploy WAR to a server | `java -jar app.jar` |

Boot is **opinionated**: it chooses defaults for me (convention over configuration). I can override any of them.

---

## 2. IoC and DI

### The problem

A typical app has layers: **Controller → Service → Repository → DB**. In plain Java, the controller must do `new Service()`, the service must do `new Repository()`. Then I manage every object and its lifecycle, and my classes are **tightly coupled**.

### The idea

- **IoC (Inversion of Control):** I focus on the logic. **Someone else (Spring) creates and manages the objects.**
- **DI (Dependency Injection):** the way Spring does it. I only declare a reference (`Laptop laptop;`), and Spring **injects** the object.
- The place where Spring keeps the objects is the **IoC container** = `ApplicationContext`. An object inside it is a **bean**.

```text
My classes (with annotations/config) --> ApplicationContext (IoC container) --> beans created and injected
```

### Ways to declare beans

1. **Annotations + component scan** (most common): put `@Component` on the class.
2. **Java config (addition):** a `@Configuration` class with `@Bean` methods. Good for third-party classes I cannot annotate.
3. **XML** (older style, section 5).

### Stereotype annotations (addition)

| Annotation | Use |
|---|---|
| `@Component` | Generic bean |
| `@Service` | Business logic layer |
| `@Repository` | Data layer (also translates DB exceptions to `DataAccessException`) |
| `@Controller` / `@RestController` | Web layer |

They are all specializations of `@Component`. The difference is the **role** and a few extras.

**Component scan rule (addition):** `@SpringBootApplication` scans **its own package and sub-packages**. A `@Component` class outside that package is **not found**, and I get "No qualifying bean".

`@SpringBootApplication` = `@Configuration` + `@EnableAutoConfiguration` + `@ComponentScan` (addition).

### Scopes (addition) 🔴

| Scope | Meaning |
|---|---|
| **singleton** (default) | **One** object per container, shared by all |
| **prototype** | A **new** object every time it is requested (`@Scope("prototype")`) |
| request / session | One per web request / session (web apps only) |

Because beans are **singletons by default** and web requests run on **many threads**, a controller or service must **not hold changing data in fields**. This is the thread-safety lesson from my servlet notes (one servlet instance, many threads), now in Spring.

### Three types of DI

| Type | Example | Verdict |
|---|---|---|
| **Constructor** | `public Developer(Computer c) { this.c = c; }` | **Best.** Dependencies are required and can be `final`. Easy to test without Spring. |
| **Setter** | `@Autowired void setComputer(Computer c)` | OK for optional dependencies. |
| **Field** | `@Autowired private Computer c;` | **Not recommended.** Hidden dependency, hard to unit test. (I use it in demos for a clean look.) |

---

## 3. Spring Boot: first app and embedded Tomcat

I used **Spring Initializr** (start.spring.io) to create the project: Maven, Java 21, JAR, dependency `Spring Web`.

- **WAR** (Web Archive): classic way. I build a WAR and push it into an installed Tomcat.
- **JAR** in Boot: **Tomcat is inside the JAR**. No external server needed.

```java
@RestController
public class Hello {
    @RequestMapping("/")          // accepts ALL HTTP methods (not only GET)
    public String greet() {
        System.out.println("Running");
        return "Hello World";
    }
}
// Console: Tomcat started on port 8080 (http) with context path '/'
// Browser http://localhost:8080  ->  Hello World
// Console prints: Running
```

(addition) `@RestController` = `@Controller` + `@ResponseBody`: the return value is written **as the response body** (text/JSON), not treated as a page name.

(addition) To see what Boot configured for me, set `debug=true` in `application.properties`. The console then prints an **auto-configuration report**. This answers my "Boot does a lot behind the scenes" worry.

---

## 4. DI demo with Boot (no web dependency)

Goal: let Spring create the object instead of `Developer obj = new Developer();`.

```java
@SpringBootApplication
public class DependencyInjectionDemoApplication {
    public static void main(String[] args) {
        // run() returns the container, so I do not create ApplicationContext myself
        ApplicationContext ctx = SpringApplication.run(DependencyInjectionDemoApplication.class, args);
        Developer developer = ctx.getBean(Developer.class);
        developer.build();
    }
}
```

**Error 1:** `No qualifying bean of type '...Developer' available`
Why: the container exists, but it is **empty**. Spring does not create objects for all classes (that would waste memory). Fix: mark the class.

```java
@Component                       // "Spring, manage this class" -> it becomes a bean
public class Developer {
    public void build() { System.out.println("Working on some project"); }
}
```

**Error 2:** `NullPointerException` when `Developer` uses `Laptop`
Why: `Laptop` is a bean too, but `Developer`'s field `Laptop laptop;` was never **wired**. Spring does not fill plain fields. Fix: `@Autowired` (that is **autowiring**: Spring finds a matching bean by type and injects it).

```java
@Component
public class Developer {
    @Autowired
    private Laptop laptop;                // 1. field injection

    // 2. constructor injection (single constructor: @Autowired optional)
    // public Developer(Laptop laptop) { this.laptop = laptop; }

    // 3. setter injection
    // @Autowired public void setLaptop(Laptop laptop) { this.laptop = laptop; }

    public void build() {
        laptop.compile();
        System.out.println("Working on some project");
    }
}
```

### Loose coupling with an interface

```java
public interface Computer { void compile(); }

@Component public class Laptop  implements Computer { public void compile() { System.out.println("Compiling with 404 bugs"); } }
@Component public class Desktop implements Computer { public void compile() { System.out.println("Compiling with 404 bugs but faster"); } }

@Component
public class Developer {
    @Autowired
    private Computer computer;            // depends on the INTERFACE
    ...
}
```

**Error 3:** `Field computer ... required a single bean, but 2 were found: desktop, laptop`
Why: two beans match the type `Computer`. Spring cannot choose. Bean names are the class name with a lowercase first letter (`laptop`, `desktop`).

Two fixes:

```java
// Solution 1: @Primary on one bean = the default winner
@Component @Primary
public class Laptop implements Computer { ... }

// Solution 2: @Qualifier on the injection point = choose by bean name
@Autowired
@Qualifier("laptop")
private Computer computer;
// Both give:  Compiling with 404 bugs
//             Working on some project
```

(addition) `@Primary` = "default choice for everyone". `@Qualifier` = "this specific one, here". If both exist, `@Qualifier` wins.
(addition) ⚠️ Spring can also fall back to the **field/parameter name** when the type is ambiguous (a field called `laptop` would match the bean `laptop`). Test it.

---

## 5. Spring without Boot: XML configuration

Plain Spring needs only `spring-context` (Maven link: one dependency, transitive jars come with it).

```xml
<dependency>
  <groupId>org.springframework</groupId>
  <artifactId>spring-context</artifactId>
  <version>7.0.8</version>
</dependency>
```

The config file `src/main/resources/spring.xml` starts like this (XSD namespaces):

```xml
<?xml version="1.0" encoding="UTF-8"?>
<beans xmlns="http://www.springframework.org/schema/beans"
       xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
       xsi:schemaLocation="http://www.springframework.org/schema/beans
                           http://www.springframework.org/schema/beans/spring-beans.xsd">
    <!-- bean definitions here -->
</beans>
```

```java
public class App {
    public static void main(String[] args) {
        // MUST pass the config file. The no-arg constructor loads nothing:
        //   new ClassPathXmlApplicationContext()  ->  "BeanFactory not initialized or already closed"
        ApplicationContext ctx = new ClassPathXmlApplicationContext("spring.xml");
        Developer developer = (Developer) ctx.getBean("dev");   // by bean id (needs a cast)
        developer.build();
    }
}
```

### Setter vs constructor injection in XML

```xml
<bean id="lap" class="project.Laptop"/>
<bean id="dev" class="project.Developer">
    <property name="laptop" ref="lap"/>             <!-- SETTER injection: calls setLaptop() -->
    <constructor-arg index="0" value="14"/>         <!-- CONSTRUCTOR injection: int age -->
    <constructor-arg index="1" value="122343"/>     <!-- int salary -->
    <constructor-arg ref="lap"/>                    <!-- Laptop -->
</bean>
```

My real output:

```text
Constructor Laptop      <- singleton beans are created when the container starts
14                      <- build() prints age
Working on some project
Compiling.. laptop
14
122343
```

Notes: `value="14"` is a String in XML, and Spring converts it to `int`. `ref` points to another bean's id. (Here the setter and the constructor both set `laptop`, which is redundant.)

### Interface version and the `<!-- OR -->` trap 🔴

```xml
<bean id="dev" class="project.Developer">
    <property name="computer" ref="lap"/>
    <!-- OR -->                                    <!-- this comment disables NOTHING -->
    <constructor-arg index="0" ref="desk"/>
</bean>
<bean id="lap"  class="project.Laptop"/>
<bean id="desk" class="project.Desktop"/>
```

Both tags are active. Spring uses the constructor (`desk`), **then** calls the setter (`lap`). The setter runs last, so **laptop wins**. Expected output (⚠️ run to confirm):

```text
Constructor Desktop
Constructor Laptop
Working on some project
Compiling.. laptop
```

To really switch, **comment out** one tag (`<!-- <tag/> -->`), not put the word OR between them.

### Autowiring in XML (my question: `byName` vs `byType`)

```xml
<bean id="dev" class="project.Developer" autowire="byName"/>
<bean id="computer" class="project.Laptop" primary="true"/>
<bean id="desk"     class="project.Desktop"/>
```

| Mode | How Spring picks the bean |
|---|---|
| `byName` | Takes the **setter's property name** (`setComputer` gives `computer`) and looks for a bean with the **same id**. Here `computer` (Laptop) is found. `desk` is ignored. |
| `byType` | Takes the **setter's parameter type** (`Computer`) and looks for a bean of that type. Two matches (Laptop, Desktop) give an **error** unless one has `primary="true"`. |
| `constructor` (addition) | Like `byType`, but for constructor arguments. |
| `no` | Default. No autowiring. I use `<property>`/`<constructor-arg>`. |

Expected output with `byName` (⚠️ run to confirm):

```text
Constructor Developer   <- no-arg constructor (no <constructor-arg>)
Constructor Laptop      <- created for the autowired property
Constructor Desktop
Working on some project
Compiling.. laptop
```

Link: `primary="true"` in XML is the same idea as `@Primary`. `autowire` in XML is the same idea as `@Autowired`.

---

## 6. Spring Boot MVC: REST API with an in-memory list

**Flow:** `Client → (DispatcherServlet) → Controller → Service → Repository → DB`.
The **DispatcherServlet** is the front controller: it receives every request and finds the matching controller method.
Server to client: return an object and Spring writes JSON. Client to server: data comes in method arguments (below).

**Jackson** (built in) converts **Java object ⇄ JSON** (serialization and deserialization). That is how `List<Product>` becomes a JSON array.

**Lombok** (`@Data`, `@AllArgsConstructor`, `@NoArgsConstructor`) generates getters/setters/constructors at compile time.

### Mapping annotations (addition)

| Annotation | Reads from | Example |
|---|---|---|
| `@PathVariable` | The URL path | `/products/5` gives `5` |
| `@RequestParam` | The query string | `/product/search?keys=iphone` |
| `@RequestBody` | The JSON body | `{"prodId":1,...}` becomes a `Product` |
| `@RequestPart` | One part of a **multipart** request (file or JSON part) | form-data: `product`, `imageFile` |

**`@PathVariable`** (my Hinglish note, in English): for `http://localhost:8080/products/5`, the `5` is the product id.
- `@GetMapping("/products/{prodId}")`: `{prodId}` is a placeholder in the URL.
- `@PathVariable int prodId`: Spring takes `5` from the URL and puts it into the Java variable.
- `service.getProductById(prodId)`: the id goes to the service, which finds the product.
- By default the placeholder name and the variable name must match. Otherwise write `@PathVariable("prodId") int id`.

### My controller and service (with fixes)

```java
@RestController
public class ProductController {

    @Autowired                           // field injection (demo style). Constructor injection is better
    ProductService service;

    @GetMapping("/products")
    public List<Product> getProducts() { return service.getProducts(); }

    @GetMapping("/products/{prodId}")
    public ResponseEntity<Product> getProductById(@PathVariable int prodId) {      // (addition) fixed
        return service.findProductById(prodId)               // returns Optional<Product>
                .map(ResponseEntity::ok)                      // 200 + body
                .orElseGet(() -> ResponseEntity.notFound().build());   // 404, not a fake product
    }

    @PostMapping("/addProduct")
    public void addProduct(@RequestBody Product product) { service.addProduct(product); }

    @PutMapping("/updateProduct")
    public void updateProduct(@RequestBody Product product) { service.updateProduct(product); }

    @DeleteMapping("/deleteProduct/{prodId}")
    public void deleteProduct(@PathVariable int prodId) { service.deleteProduct(prodId); }
}
```

```java
@Service
public class ProductService {
    // (addition) thread-safe list for the demo. A plain ArrayList in a singleton is a race condition. 🔴
    private final List<Product> products = new CopyOnWriteArrayList<>(List.of(
            new Product(101, "iphone", 50000),
            new Product(102, "Samsung", 24456),
            new Product(103, "Oppo", 17000)));

    public Optional<Product> findProductById(int id) {
        return products.stream().filter(p -> p.getProdId() == id).findFirst();
    }
    // addProduct/updateProduct/deleteProduct stay the same as my code
}
```

My two problems, explained:
- **500 error** when adding: `Arrays.asList(...)` is fixed-size, so `add()` throws `UnsupportedOperationException`. Fix: a mutable list.
- **200 OK but nothing added** and the log `Request method 'POST' is not supported`: that is **HTTP 405**. The request was a POST but the method was not mapped for POST. Use `@PostMapping` and `@RequestBody` (which converts the JSON body into `Product`).

(addition) URL style: verbs in URLs (`/addProduct`, `/deleteProduct/5`) work, but REST style uses **nouns** and lets the HTTP verb say the action: `POST /products`, `PUT /products/5`, `DELETE /products/5`.

---

## 7. Spring JDBC with `JdbcTemplate` and H2

### The problem with plain JDBC

The 7 steps (load driver, URL, connect, statement, execute, process result, close) are **boilerplate**. And a new connection for every request is slow. A **DataSource** gives connections, and a **connection pool** (HikariCP in Boot) reuses them.

### What `JdbcTemplate` does for me (compare with my JDBC code) 🔴

| In plain JDBC I wrote | `JdbcTemplate` |
|---|---|
| `getConnection(...)`, `prepareStatement(...)` | Takes a connection from the pool, creates the statement |
| `ps.setInt(...)`, `ps.executeUpdate()` | `jdbcTemplate.update(sql, args...)` |
| `executeQuery()` + `while (rs.next())` loop | `jdbcTemplate.query(sql, rowMapper)` (the `RowMapper` is called **once per row**) |
| `finally { close }` / try-with-resources | **Closes everything itself.** No leaked connections. |
| Checked `SQLException` | Converted to **unchecked `DataAccessException`** (for example `DuplicateKeyException` for a duplicate id) |

(Weak spot link: resource closing and exception handling are done for me. I still must not swallow the exceptions.)

### Project: how it works (my question "explain the working of this project")

Files: `pom.xml` (`spring-boot-starter-jdbc`, `h2`, `spring-boot-h2console`, Lombok), `Person`, `PersonRepo`, the main class, `schema.sql`, `data.sql`.

**Step by step at startup:**
1. `SpringApplication.run(...)` creates the `ApplicationContext`. Component scan finds `@Repository PersonRepo` (and `Person`).
2. **Auto-configuration** sees `spring-jdbc` and **H2** on the classpath. It creates an **in-memory H2 DataSource** (with a HikariCP pool) and a **`JdbcTemplate` bean**. That is why `@Autowired JdbcTemplate` works even though I never defined it.
3. For an embedded DB, Boot runs **`schema.sql`** first (create the table), then **`data.sql`** (inserts 102, 103, 104). This happens **before my `main()` code continues**.
4. `main()` gets a `Person`, fills it, calls `personRepo.save(person)` (INSERT with `?` parameters, a `PreparedStatement` under the hood), then `findAll()`.

**H2** is an in-memory database: it lives inside the app and **disappears when the app stops** (that is why I lose data on every restart). It is good for learning and tests.

```sql
-- src/main/resources/schema.sql
create table person(
    id int primary key,
    name varchar(50),
    tech varchar(20)
);
```

```sql
-- src/main/resources/data.sql
INSERT INTO person(id, name, tech) VALUES (102, 'Aachal Vaishnav', 'Software Engineer');
INSERT INTO person(id, name, tech) VALUES (103, 'Miss Aachal Vaishnav', 'Software Engineer');
INSERT INTO person(id, name, tech) VALUES (104, 'Aachal V.', 'Software Engineer');
```

```java
@Repository
public class PersonRepo {
    private final JdbcTemplate jdbcTemplate;                  // (addition) constructor injection, no @Data

    public PersonRepo(JdbcTemplate jdbcTemplate) { this.jdbcTemplate = jdbcTemplate; }

    public int save(Person person) {
        String sql = "INSERT INTO person(id, name, tech) VALUES(?,?,?)";
        return jdbcTemplate.update(sql, person.getId(), person.getName(), person.getTech());
        // returns the number of rows affected (1 here). It is a count, not a success flag.
    }

    public List<Person> findAll() {
        RowMapper<Person> rowMapper = (rs, rowNum) -> {       // called once for each row
            Person person = new Person();
            person.setId(rs.getInt("id"));                    // by column name (not index 1 four times!)
            person.setName(rs.getString("name"));
            person.setTech(rs.getString("tech"));
            return person;
        };
        return jdbcTemplate.query("SELECT * FROM person", rowMapper);
    }
}
```

```java
// main(): Person is now a plain object (not a bean)
Person person = new Person();
person.setId(101); person.setName("Aachal"); person.setTech("Software Engineer");
personRepo.save(person);
System.out.println(personRepo.findAll());
// Expected (⚠️ not run, Lombok @Data toString):
// [Person(id=101, name=Aachal, tech=Software Engineer), Person(id=102, ...), Person(id=103, ...), Person(id=104, ...)]
```

(Terminology: `update()` returns the **rows affected**. For INSERT, `1` is normal. For UPDATE/DELETE, `0` means "no row matched", which may or may not be an error.)

---

## 8. Spring Data JPA

- **JPA** (Jakarta Persistence) is the **standard**. **Hibernate** is an implementation of it. Because Spring Data JPA uses the standard, moving to another implementation is easy.
- **Spring Data JPA** is a Spring module on top of JPA: I write **only an interface**, Spring creates the implementation at runtime (Core Java link: interfaces). No `Session`, no SQL for normal CRUD.

```java
@Repository   // optional on a Spring Data interface (Spring detects it anyway)
public interface ProductRepository extends JpaRepository<Product, Integer> {   // <Entity, IdType>
    // inherited: save(), findAll(), findById(), deleteById(), existsById(), count(), ...
}
```

| Method | Meaning |
|---|---|
| `save(entity)` | **New entity** (id `null`) gives `persist` (INSERT). **Existing id** gives `merge` (UPDATE; if no row has that id, it **INSERTs a new row**). |
| `findAll()` | `List<Product>` |
| `findById(id)` | **`Optional<Product>`** (no result is not an exception) |

### The two errors I hit (same as in my Hibernate note)

1. `Not a managed type: class ...Product` → I forgot **`@Entity`**.
2. `Entity Product has no identifier` → I forgot **`@Id`**.

### `Integer` instead of `int` for the id (addition)

For a generated id use the **wrapper** `Integer`. `null` means "not saved yet". `save()` uses that to decide persist or merge.

```java
@Entity
@Getter @Setter @NoArgsConstructor @AllArgsConstructor   // (addition) instead of @Data on entities
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // DB generates the id (auto-increment)
    private Integer id;
    private String name;
    private String description;
    private String brand;
    private BigDecimal price;                             // use BigDecimal for money, never double
    private String category;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd-MM-yyyy")   // fixed: MM = month
    private Date releaseDate;
    private boolean available;
    private Integer quantity;

    private String imageName;
    private String imageType;
    @Lob
    private byte[] imageData;                             // image stored as BLOB
}
```

### `application.properties` (links to my Hibernate note)

```properties
spring.application.name=Ecommerce

# H2 (in memory: data is lost on restart)
spring.datasource.url=jdbc:h2:mem:aachal
spring.datasource.driverClassName=org.h2.Driver
# (addition) if I set credentials, NEVER write them in the file. Use environment variables:
# spring.datasource.username=${DB_USER:sa}
# spring.datasource.password=${DB_PASSWORD:}

spring.jpa.show-sql=true                         # same as hibernate.show_sql
spring.jpa.hibernate.ddl-auto=update             # same as hibernate.hbm2ddl.auto
spring.jpa.defer-datasource-initialization=true  # run data.sql AFTER Hibernate creates the tables

spring.h2.console.enabled=true                   # DEV only. Turn it off in production
spring.h2.console.path=/h2-console
```

In the H2 console I saw the `Product` table (columns `PROD_ID`, `PROD_PRICE`, `PROD_NAME`), empty at first, then 1 row after my POST. Hibernate created the table from the entity (the `ddl-auto` idea from my Hibernate note).
(addition) To keep data after restart, use a file DB: `jdbc:h2:file:./data/aachal`.

### Custom searches (addition + my notes)

`findById()` exists, but not `findByName()`. Options:

```java
// 1) Derived query methods: Spring builds the query from the METHOD NAME (addition)
List<Product> findByBrand(String brand);
List<Product> findByNameContainingIgnoreCase(String name);
List<Product> findByCategoryAndAvailableTrue(String category);
```

One method per filter gets long, so for bigger searches write a query with **`@Query`**. It is **JPQL** (Java Persistence Query Language): like SQL, but on **classes and fields**, not tables and columns.

| SQL | JPQL |
|---|---|
| table name | **entity/class name** (`Product`) |
| column name | **field name** (`p.name`) |

```java
@Query("SELECT p FROM Product p WHERE " +
       "LOWER(p.name) LIKE LOWER(CONCAT('%', :keys, '%')) OR " +
       "LOWER(p.description) LIKE LOWER(CONCAT('%', :keys, '%')) OR " +
       "LOWER(p.brand) LIKE LOWER(CONCAT('%', :keys, '%')) OR " +
       "LOWER(p.category) LIKE LOWER(CONCAT('%', :keys, '%'))")
List<Product> searchProducts(@Param("keys") String keys);     // :keys is a named parameter
// GET /api/product/search?keys=iphone  -> matches name/description/brand/category, ignoring case
```

(addition) The parameter is bound with `?`-style binding, so it is safe from SQL injection (link: `PreparedStatement` in JDBC).
(addition) ⚠️ Spring Boot keeps a JPA session open during the web request by default (`open-in-view`). That can hide a `LazyInitializationException` while I develop. Check this when I learn relationships.

---

## 9. The Product (E-commerce) mini project

Entity fields: id, name, description, brand, price, category, releaseDate, available, quantity (+ image fields).

### CORS (the React problem)

- **Origin** = scheme + host + port. React at `http://localhost:5173` and Spring at `http://localhost:8080` are **different origins** (different ports).
- Browsers block this by default (**same-origin policy**). The **browser** enforces it, not the server, and Postman is not affected.
- The server must reply with a header such as `Access-Control-Allow-Origin`. `@CrossOrigin` on the controller does that.

```java
@CrossOrigin(origins = "http://localhost:5173")   // (addition) restrict it. Plain @CrossOrigin allows all origins
```

### `ResponseEntity` and status codes

`ResponseEntity<T>` = **body + status code (+ headers)**.

| Situation | Status |
|---|---|
| GET found, PUT done | `200 OK` |
| POST created | `201 Created` |
| Delete done, no body | `204 No Content` (or 200 with a message) |
| Bad input | `400 Bad Request` |
| Not found | `404 Not Found` |
| Server bug | `500 Internal Server Error` |

### Controller (with fixes)

```java
@RestController
@CrossOrigin(origins = "http://localhost:5173")
@RequestMapping("/api")
public class ProductController {

    @Autowired private ProductService productService;

    @GetMapping("/product")
    public ResponseEntity<List<Product>> getAllProduct() {
        return new ResponseEntity<>(productService.getAllProducts(), HttpStatus.OK);
    }

    @GetMapping("/product/{prodId}")
    public ResponseEntity<Product> getProductById(@PathVariable int prodId) {
        Product product = productService.getProductById(prodId);       // findById(...).orElse(null)
        return product != null ? ResponseEntity.ok(product) : ResponseEntity.notFound().build();
    }

    @PostMapping("/addproduct")                                       // consumes multipart/form-data
    public ResponseEntity<Product> addProduct(@RequestPart("product") Product product,
                                              @RequestPart("imageFile") MultipartFile imageFile) throws IOException {
        Product saved = productService.addProduct(product, imageFile);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);  // (addition) no broad catch here
    }

    @GetMapping("/product/{prodId}/image")
    public ResponseEntity<byte[]> getImageByProductId(@PathVariable int prodId) {
        Product product = productService.getProductById(prodId);
        if (product == null || product.getImageData() == null) {      // (fixed) check null FIRST
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(product.getImageType()))   // e.g. image/png
                .body(product.getImageData());
    }

    @PutMapping("/product/{prodId}")
    public ResponseEntity<String> updateProduct(@PathVariable int prodId,
                                                @RequestPart("product") Product product,
                                                @RequestPart("imageFile") MultipartFile imageFile) throws IOException {
        Product updated = productService.updateProduct(prodId, product, imageFile);
        return updated != null ? ResponseEntity.ok("Updated")
                               : ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product not found");
    }

    @DeleteMapping("/product/{prodId}")
    public ResponseEntity<String> deleteProduct(@PathVariable int prodId) {
        if (productService.getProductById(prodId) == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Product Not Found");
        }
        productService.deleteProduct(prodId);
        return ResponseEntity.ok("Deleted");
    }

    @GetMapping("/product/search")                                    // /api/product/search?keys=iphone
    public ResponseEntity<List<Product>> searchProducts(@RequestParam String keys) {
        return ResponseEntity.ok(productService.searchProducts(keys));
    }
}
```

### Service (the part about the image: my question "explain this precisely")

```java
public Product addProduct(Product product, MultipartFile imageFile) throws IOException {
    product.setImageName(imageFile.getOriginalFilename());   // 1
    product.setImageType(imageFile.getContentType());        // 2
    product.setImageData(imageFile.getBytes());              // 3
    return productRepository.save(product);                  // 4
}
```

1. `getOriginalFilename()`: the file name **given by the client** (for example `phone.png`). Do not trust it blindly (it can be any text).
2. `getContentType()`: the MIME type from the client (for example `image/png`). I store it so the GET image endpoint can send the **same Content-Type** and the browser shows the picture.
3. `getBytes()`: reads the **whole file into memory** as a `byte[]`. It can throw `IOException`, and a large file uses a lot of memory. The entity field `@Lob byte[] imageData` stores it as a BLOB.
4. `save(product)`: `product.id` is `null`, so it is new → INSERT. It returns the saved entity **with the generated id**.

**How the request is sent (Postman, form-data):** this is `multipart/form-data`. Each field is a **part**. Part `product` = text with content type `application/json` (the JSON of the product). Part `imageFile` = type **File**. The part names must match `@RequestPart("product")` and `@RequestPart("imageFile")`.
(addition) ⚠️ Multipart upload size has default limits. Larger files need settings such as `spring.servlet.multipart.max-file-size`. Also validate the type and size of uploaded files.

**Why images in the DB are a weak design:** every `GET /product` also loads and sends `imageData` for each product (huge JSON). Better: DTOs without the image, or a file/object store and a URL (later topic: DTOs).

### Updating and exceptions (addition) 🔴

```java
public Product updateProduct(int prodId, Product product, MultipartFile imageFile) throws IOException {
    if (!productRepository.existsById(prodId)) {
        return null;                                   // controller turns this into 404
    }
    product.setId(prodId);                             // trust the URL, not the body
    product.setImageName(imageFile.getOriginalFilename());
    product.setImageType(imageFile.getContentType());
    product.setImageData(imageFile.getBytes());
    return productRepository.save(product);            // id exists -> merge -> UPDATE
}
```

One place for error handling, instead of `try/catch` in every controller method:

```java
@RestControllerAdvice                                  // applies to all controllers
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(IOException.class)
    public ResponseEntity<String> handleIo(IOException e) {
        log.error("File handling failed", e);                         // full detail stays in the server log
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Could not process the file");                  // safe message for the client
    }
}
```

Rules: do not swallow exceptions, do not send internal messages to the client, return the **right status code**. (Same lesson as `200 OK` on failure in my servlets.)
(addition) Each `JpaRepository` method is already transactional. If one service method does **several** DB changes that must succeed together, I need `@Transactional` on it (transactions topic later: Spring rolls back on unchecked exceptions by default).

### `pom.xml` (key dependencies, shown once)

The three projects use the same parent `spring-boot-starter-parent 4.1.2`, `java.version 21`, and `spring-boot-maven-plugin`. Only dependencies differ:

| Project | Main dependencies |
|---|---|
| SpringWeb | `spring-boot-starter-webmvc`, `devtools`, Lombok |
| SpringBootJDBC | `spring-boot-starter-jdbc`, `h2`, `spring-boot-h2console`, Lombok |
| Ecommerce | `spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `h2`, `spring-boot-h2console`, `devtools`, Lombok + test starters |

(Maven link: a **starter** is one dependency that pulls a compatible group of libraries.) The Ecommerce pom also adds `annotationProcessorPaths` for Lombok in `maven-compiler-plugin`. That is needed on newer JDKs (⚠️ JDK 23+) where annotation processing is not automatic.

---

## 10. Connections and what Spring Security will change

- **Servlets/REST (Chat 3):** `DispatcherServlet` is a servlet; `@RestController` replaces Jersey's `@Path/@GET`.
- **JDBC:** `JdbcTemplate` = JDBC without boilerplate. **Hibernate/JPA:** `save()` = `persist`/`merge`; `ddl-auto` = `hbm2ddl.auto`.
- **Core Java:** annotations (Lombok, Spring), interfaces (repositories, `Computer`), `Optional` (`findById`), generics (`JpaRepository<Product, Integer>`), threads (singleton beans).
- **Git:** no credentials in `application.properties` (use `${ENV_VAR}`).
- **Spring Security (next):** it puts a **filter chain in front of `DispatcherServlet`**. Once added, **all endpoints are locked by default** (401), my Postman POST/PUT/DELETE may be blocked by **CSRF** protection, **CORS** must be configured in the security layer too, and the H2 console needs extra settings. Passwords must be stored **hashed**, never as plain text.

---

## 11. Interview Q&A

### Basic

**Q1. What is Spring? What is Spring Boot? Difference?**
Spring Framework is the core container (IoC/DI) plus modules (Web MVC, JDBC, ...). Spring Boot sits on top and removes setup work: starters, auto-configuration, embedded server, defaults.

**Q2. What is IoC? What is DI? Relation?**
IoC: the framework controls object creation and lifecycle instead of my code. DI: the technique where Spring **injects** the dependencies into my objects. DI is how Spring implements IoC.

**Q3. What is a bean? How do I create one?**
An object managed by the Spring container. I create it with `@Component`/`@Service`/`@Repository`/`@Controller` (found by component scan), with `@Bean` methods in a `@Configuration` class, or with XML.

**Q4. Types of DI? Which is best?**
Constructor, setter, field. **Constructor** is best: required dependencies, can be `final`, easy to unit test. Field injection hides dependencies and is hard to test.

**Q5. What is `ApplicationContext`?**
The Spring IoC container. It creates, wires and manages beans. `SpringApplication.run()` returns it.

**Q6. What does `@SpringBootApplication` do?**
It combines `@Configuration`, `@EnableAutoConfiguration` and `@ComponentScan` (scans its own package and sub-packages).

**Q7. JAR vs WAR in Spring Boot?**
A WAR is deployed to an external server. A Boot executable JAR contains an embedded Tomcat and runs with `java -jar`.

**Q8. `@Controller` vs `@RestController`?**
`@RestController` = `@Controller` + `@ResponseBody`: return values are written to the response body (JSON/text), not resolved as view names.

### Intermediate

**Q9. I get `No qualifying bean of type ...`. Causes?**
The class has no stereotype annotation (not a bean), or it is **outside the component-scan package**, or it is not registered in config.

**Q10. Two beans implement the same interface. What happens and how do I fix it?**
`required a single bean, but 2 were found`. Use `@Primary` (default choice) or `@Qualifier("beanName")` at the injection point.

**Q11. 🔴 What are bean scopes? What is dangerous about the default one?**
Singleton (default, one shared instance), prototype (new each time), request, session. A singleton is shared by all request threads, so it must **not** keep changing state in fields (an `ArrayList` field in a `@Service` is a race condition).

**Q12. `@PathVariable` vs `@RequestParam` vs `@RequestBody` vs `@RequestPart`?**
Path segment (`/products/5`), query string (`?keys=iphone`), JSON body to object, one part of a multipart request (file or JSON part).

**Q13. `@RequestMapping` vs `@GetMapping`?**
`@RequestMapping` without `method` accepts all HTTP methods. `@GetMapping` is a shortcut for `@RequestMapping(method = GET)`.

**Q14. Why `ResponseEntity`? Which status for create, not found, delete?**
It lets me control status code, headers and body. Create → 201, not found → 404, delete → 204 (or 200 with a message), success → 200.

**Q15. What is CORS? Who blocks the request?**
Browsers block calls to a different origin (scheme + host + port) unless the server allows it with `Access-Control-Allow-Origin`. The **browser** enforces it (Postman does not). Fix: `@CrossOrigin(origins = ...)` or global CORS config.

**Q16. 🔴 What does `JdbcTemplate` handle for me?**
Connection from the pool, statement creation, `ResultSet` iteration (via `RowMapper`), and closing all resources. It also converts checked `SQLException` into unchecked `DataAccessException`. I still must not swallow those exceptions.

**Q17. What is a DataSource and a connection pool?**
`DataSource` is the interface that provides connections. A pool (HikariCP in Boot) keeps connections open and reuses them, so I do not open a new one for every request.

**Q18. JPA vs Hibernate vs Spring Data JPA?**
JPA is the standard. Hibernate implements it. Spring Data JPA generates repository implementations from interfaces on top of JPA.

**Q19. What does `save()` do?**
New entity (null id) → `persist` (INSERT). Existing id → `merge` (UPDATE, or an INSERT with a new generated id if the row is not there).

**Q20. Derived query vs `@Query` vs native SQL? How is JPQL different from SQL?**
Derived: query built from the method name (`findByBrand`). `@Query`: my own JPQL (or native SQL with `nativeQuery = true`). JPQL uses **entity and field names**, SQL uses table and column names.

**Q21. In XML, `autowire="byName"` vs `byType`?**
`byName` matches the setter's property name with a bean **id**. `byType` matches the setter's parameter **type** and fails if several beans match, unless one is `primary="true"`.

### Tricky / output-based

**Q22. 🔴 My `@Service` has `private List<Product> products = new ArrayList<>()` and many users add products at the same time. What can go wrong? Fix?**
`ArrayList` is not thread-safe and the singleton service is shared: lost updates, `ConcurrentModificationException`. Fix for a demo: `CopyOnWriteArrayList`. Real fix: keep state in the database and keep the service stateless.

**Q23. 🔴 `GET /products/999` returns `{"prodId":0,"prodName":"No item"}` with status 200. What is wrong?**
The client cannot tell that the product does not exist. Return **404** (`ResponseEntity.notFound().build()`) or throw an exception handled by `@RestControllerAdvice`.

**Q24. XML has `<property name="computer" ref="lap"/>` and `<constructor-arg index="0" ref="desk"/>` with `<!-- OR -->` between them. Which computer is used?**
Both tags are active. The constructor gets `desk` first, then the setter sets `lap`. The setter runs last, so **Laptop** is used (`Compiling.. laptop`).

**Q25. `new ClassPathXmlApplicationContext()` then `getBean(...)`. What happens and why?**
`BeanFactory not initialized or already closed`. The no-arg constructor loads no config and does not refresh the context. Pass the XML file name.

**Q26. `updateProduct` receives `prodId = 999` (no such row) and a body with `id = null`. `save()` is called. What happens? What does the client see?**
`save()` sees a new entity and INSERTs a **new row** with a generated id. The client may still see "Updated". Fix: check `existsById`, set the id from the URL, return 404 if missing.

**Q27. 🔴 What is wrong with this code?**
```java
try { ... } catch (Exception e) { return new ResponseEntity<>(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR); }
```
Too broad (hides bug types), no logging, and it leaks internal messages to the client. Catch specific exceptions, log the stack trace, return a safe message, or use `@RestControllerAdvice`.

**Q28. `@JsonFormat(pattern = "dd-mm-yyyy")` and the date 05 November 2026. What is printed?**
`mm` is **minutes**, not months, so the middle part is the minute value (for example `05-00-2026`). Use `MM`.

**Q29. `getImageByProductId` is called with an id that does not exist. What happens in my original code?**
`product` is `null`, and `product.getImageData()` is called before the null check, so `NullPointerException` → HTTP 500. Check for `null` first and return 404.

**Q30. 🔴 I need a DB password for MySQL in `application.properties`. How do I avoid committing it?**
Use a placeholder: `spring.datasource.password=${DB_PASSWORD}` and set the environment variable (for example in the IntelliJ run configuration). Do not commit real secrets, and keep any local override file in `.gitignore`.

---

## 12. Quick Revision

- Spring Framework = IoC/DI container + modules. Spring Boot = starters + auto-configuration + embedded Tomcat + defaults.
- IoC = principle (framework controls objects). DI = technique (Spring injects them). Container = `ApplicationContext`. Object in it = **bean**.
- Beans: `@Component`, `@Service`, `@Repository`, `@Controller`/`@RestController`, `@Bean` in `@Configuration`, or XML. Component scan covers the main class's package and sub-packages.
- DI types: **constructor (best)**, setter, field (avoid). Single constructor needs no `@Autowired`.
- Two beans of one type: `@Primary` or `@Qualifier`. Default bean name = class name with a lowercase first letter.
- Scopes: singleton (default, shared, keep it stateless) and prototype. A mutable field in a singleton is a thread-safety bug.
- XML: `<bean id class>`, `<property>` (setter), `<constructor-arg>` (constructor), `autowire` (`byName`, `byType`, `constructor`), `primary="true"`. Use `ClassPathXmlApplicationContext("spring.xml")`. A comment between two tags does not disable them.
- MVC flow: Client → `DispatcherServlet` → Controller → Service → Repository → DB. Jackson converts object ⇄ JSON.
- `@RequestMapping` accepts all methods. `@GetMapping`/`@PostMapping`/`@PutMapping`/`@DeleteMapping` fix the verb.
- `@PathVariable` (path), `@RequestParam` (query), `@RequestBody` (JSON body), `@RequestPart` (multipart part).
- REST = architectural style. HTTP = protocol. Use the right status codes: 200, 201, 204, 400, 404, 500. 302 is a redirect.
- Never return 200 with a fake object for "not found". Return 404. Do not swallow exceptions. Use `@RestControllerAdvice`.
- CORS: browsers block other origins. `@CrossOrigin(origins = ...)` allows a specific one. Postman is not affected.
- `JdbcTemplate`: pool connection, prepared statements, `RowMapper`, auto-closing, `DataAccessException`. `update()` returns rows affected.
- Boot runs `schema.sql` then `data.sql` for an embedded DB. H2 in memory loses data on restart.
- JPA = standard, Hibernate = implementation, Spring Data JPA = repository interfaces on top.
- `JpaRepository<Entity, Id>`: `save` (persist or merge), `findAll`, `findById` (Optional), `deleteById`, `existsById`.
- `@Entity` + `@Id` are mandatory. Use `Integer` for generated ids. Use `@Getter/@Setter` on entities, not `@Data`.
- Derived queries (`findByBrand`) and `@Query` with **JPQL** (entity and field names). Named parameters are injection-safe.
- `ddl-auto` and `show-sql` in `application.properties` = `hbm2ddl.auto` and `show_sql` from Hibernate.
- Images: `MultipartFile` + `getBytes()` + `@Lob byte[]` works but is weak. Prefer files/object storage + a URL.
- Secrets: `${ENV_VAR}` in `application.properties`, never in Git.
- Spring Security next: filter chain before `DispatcherServlet`, endpoints locked by default, CSRF and CORS matter, hash passwords.