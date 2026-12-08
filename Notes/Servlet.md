# Servlets & JSP, Topic 1: Client-Server, Servlet Lifecycle, doGet/doPost, Redirect, Request Dispatching, Servlet + JDBC, JSP (intro)

> Course: Telusko | Server: Apache Tomcat | IDE: Eclipse (Dynamic Web Project) | DB: MySQL
> Prerequisites: Core Java, JDBC, basic HTML/CSS

---
## 1. HTML & CSS essentials (addition, you asked for these first)

### 1.1 HTML skeleton
```html
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <title>Dynamic Web</title>
  <link rel="stylesheet" href="style.css">   <!-- external CSS (best) -->
</head>
<body>
  <h1>Heading</h1>
  <p>Paragraph with <a href="page.html">a link</a></p>
</body>
</html>
```

### 1.2 Tags worth remembering
| Purpose | Tags |
|---------|------|
| Text | `h1`-`h6`, `p`, `br`, `strong`, `em`, `span`, `div` |
| Lists | `ul`, `ol`, `li` |
| Links/images | `a href`, `img src alt` |
| Table | `table`, `tr`, `th`, `td` |
| Form | `form`, `input`, `label`, `select`, `option`, `textarea`, `button` |
| Semantic | `header`, `nav`, `main`, `section`, `footer` |

### 1.3 Forms (this matters most for servlets)
```html
<form method="post" action="./Register">
  <label for="e">Email</label>
  <input id="e" type="email" name="email" required>
  <input type="password" name="password">
  <input type="submit" value="signup">
</form>
```
- **`name`** is the key that reaches the server: `request.getParameter("email")`. Without `name`, the field is **not sent**. `id` is for CSS/JS/labels only.
- `action` = the URL to send to (a servlet's URL pattern). `method` = `get` or `post` (default `get`).
- Useful input types: `text`, `password`, `email`, `number`, `radio`, `checkbox`, `hidden`, `submit`.

### 1.4 CSS essentials
```css
body { background-color: pink; font-family: Arial, sans-serif; }   /* element selector */
.card { padding: 16px; margin: 8px; border: 1px solid #333; }      /* class selector */
#title { color: darkred; }                                         /* id selector */
```
- **Box model:** content → padding → border → margin.
- **Centering** (note: `align-content` on `<body>` alone does nothing, because it needs a flex/grid container):
```css
body { display: flex; flex-direction: column; align-items: center; }
```
- `bgcolor="pink"` is an old HTML attribute. The modern way is CSS `background-color`. It still works in browsers.
- Put static files (HTML/CSS/images/JS) in the web content folder (`WebContent` in Eclipse, `src/main/webapp` in Maven). Tomcat serves them as they are.

---

## 2. Client-server architecture

- **Web application** = a service delivered over the internet.
- **Client** = the machine/browser (Chrome, Edge) that **requests** a service. **Server** = the machine/software that **provides** it.
- A **web server** serves web content over **HTTP** (HyperText Transfer Protocol), the request-response protocol between browser and server.
- To reach a server you need its **IP address + port**. **DNS** turns a domain name into an IP. The port comes from the URL or the default (80/443; Tomcat 8080).

```
Browser (client) --HTTP request-->  Tomcat (web server + servlet container) --> your servlet
Browser (client) <--HTTP response-- Tomcat <------------------------------------
```

| | Static response | Dynamic response |
|--|-----------------|------------------|
| Content | Same file for everyone | Generated per request (user, time, DB) |
| Tech | HTML + CSS (+ JS in browser) | Java: **Servlet / JSP**. Others: PHP (Laravel), Node, Python, ... |
| Example | About page | "Hello Aachal", your orders, a search result |

**URL anatomy:** `http://localhost:8080/ServletDemo2/GetMethod?uname=Aachal&ucity=Nashik`
`protocol` `://` `host` `:` `port` `/` **context path** (app name) `/` **servlet URL pattern** `?` **query string** (`key=value&key=value`)

## 3. What is a servlet? Container, Tomcat, setup

- **Servlet** = a Java class that handles HTTP requests and generates **dynamic responses**. It extends `HttpServlet`.
- **No `main()`.** The **servlet container** (web container) inside the server software runs it. We use **Apache Tomcat**.
- Container's job: map the URL to a servlet, create the `request`/`response` objects, manage the lifecycle, and give each request its own thread.
- **Setup I did:** install Tomcat, add the server in Eclipse, create a **Dynamic Web Project**, test a static `index.html`, run on server.
- (addition) Tomcat basics: apps live in `webapps/`, port 8080 is set in `conf/server.xml`, and a packaged app is a **WAR** file.

**Maven link (addition):** a web app uses `<packaging>war</packaging>`, and the servlet API is `provided`, because Tomcat supplies it at runtime:
```xml
<dependency>
  <groupId>jakarta.servlet</groupId>
  <artifactId>jakarta.servlet-api</artifactId>
  <version><!-- match your Tomcat's Servlet version ⚠️ --></version>
  <scope>provided</scope>
</dependency>
<dependency>
  <groupId>com.mysql</groupId>
  <artifactId>mysql-connector-j</artifactId>
  <scope>runtime</scope>   <!-- packaged into WEB-INF/lib -->
</dependency>
```

## 4. Classes, packages and libraries I used

| Class/Package | What it is |
|---------------|-----------|
| `jakarta.servlet.*` | Core servlet API: `Servlet` (interface), `GenericServlet`, `ServletConfig`, `ServletException`, `RequestDispatcher` |
| `jakarta.servlet.http.*` | HTTP-specific: `HttpServlet`, `HttpServletRequest`, `HttpServletResponse`, `HttpSession` |
| `jakarta.servlet.annotation.WebServlet` | Annotation that maps a URL to the servlet (Servlet 3.0+). The old way is `web.xml`. (Core Java: annotations.) |
| `java.io.IOException`, `PrintWriter` | I/O error type, and the text writer to the client |
| `java.sql.*` | JDBC (previous topic) |

**Hierarchy:** `Servlet` (interface) → `GenericServlet` (abstract, protocol independent) → `HttpServlet` (abstract, HTTP). All of them are abstract/interface, so we **extend `HttpServlet`** and override what we need.

**Main methods:**
- `HttpServletRequest`: `getParameter("key")` (returns `null` if the key is missing, `""` if empty), `getParameterValues`, `getMethod()`, `setAttribute/getAttribute`, `getSession()`, `getRequestDispatcher(path)`, `setCharacterEncoding("UTF-8")`.
- `HttpServletResponse`: `getWriter()`, `setContentType()`, `sendRedirect(url)`, `sendError(code, msg)`, `setStatus(code)`.

## 5. First dynamic app: form → servlet

**index.html** (form posts `uname`, `ucity` to `./RegisterServletApp`), same form as in my raw notes.

```java
@WebServlet("/RegisterServletApp")            // URL pattern: http://localhost:8080/<ProjectName>/RegisterServletApp
public class RegisterServletApp extends HttpServlet {

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String name = request.getParameter("uname");   // key = the HTML name="uname"
        String city = request.getParameter("ucity");

        response.setContentType("text/html;charset=UTF-8");   // added: tell the browser what is coming
        PrintWriter writer = response.getWriter();            // text stream to the client
        writer.println("Hello " + name);
        writer.println("Your city " + city + " is nice!");
        writer.close();
    }
}
// Input: Aachal / Nashik  ->  browser shows: Hello Aachal Your city Nashik is nice!
// (HTML collapses newlines into one line. Use <br> or text/plain to see two lines.)
// Opening the URL directly (GET) -> 405, because only doPost exists.
```

**Flow:** form submit → HTTP POST → Tomcat maps `/RegisterServletApp` → calls `service()` → `HttpServlet` sees method POST → calls `doPost()` → servlet writes the response → browser shows it.

## 6. Servlet lifecycle

> Any class extending `HttpServlet` (or a subclass of it) is a servlet. `HttpServlet` gives it the HTTP-handling ability.

| Phase | Method | Called | How many times |
|-------|--------|--------|----------------|
| Load + instantiate | static block, constructor | First request (or startup with `loadOnStartup`) | once |
| Initialize | `init()` | after the object is created | once |
| Serve | `service()` → `doGet/doPost` | every request | many (concurrently) |
| Destroy | `destroy()` | undeploy / server shutdown | once |

```java
@WebServlet("/ServletLife")
public class ServletLife extends HttpServlet {
    static { System.out.println("Servlet is loaded"); }
    public ServletLife() { System.out.println("Servlet is Object is created"); }

    public void init(ServletConfig config) throws ServletException {   // better: override init() (no-arg), see bug B8
        System.out.println("Servlet initialized");
    }
    protected void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        System.out.println("Service method to handle http request and to give response back");
    }
    public void destroy() { System.out.println("Servlet is destroy"); }
}
// Console, first request:  Servlet is loaded -> Servlet is Object is created -> Servlet initialized -> Service method ...
// 2nd and 3rd request:     only "Service method ..." (twice more). Browser shows a blank page.
// On undeploy / Tomcat stop: Servlet is destroy
```

**Thread-safety (weak spot):** the container creates **one object** per servlet and runs `service()` for many requests **at the same time** on different threads. So:
- **Local variables** (inside `doGet`) → safe (each thread has its own stack).
- **Instance fields** → **shared by all users** → race conditions.
```java
private int count = 0;                                  // shared!
protected void doGet(...) { count++; }                  // count++ is read-modify-write, not atomic -> lost updates
// Fix: AtomicInteger, or don't keep per-request data in fields. (Never keep a Connection in a field.)
```
`SingleThreadModel` was the old (deprecated) fix. Don't use it. ⚠️

## 7. doGet() vs doPost()

**How `HttpServlet.service()` works:** the container calls `service(ServletRequest, ServletResponse)`. `HttpServlet` casts to the HTTP types, reads `request.getMethod()`, and calls `doGet`, `doPost`, `doPut`, `doDelete`, `doHead`, `doOptions`, or `doTrace`. The default `doGet`/`doPost` send **405 Method Not Allowed**, which is why I override only what I need.

| | `doGet()` | `doPost()` |
|--|-----------|-----------|
| Data location | URL query string (`?uname=Aachal&ucity=Nashik`) | Request body |
| Visible in URL/history | Yes | No |
| Typical use | Read/search/open a page | Submit/change data (register, login, upload) |
| Bookmarkable | Yes | No |
| Size | Limited by URL length | Much larger |
| Safe to repeat | Yes (idempotent) | No (refresh may resubmit) |
| Browser default | Yes | Only if `method="post"` |

```java
@WebServlet("/GetMethod")
public class GetMethod extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String name = request.getParameter("uname");
        String city = request.getParameter("ucity");
        response.setContentType("text/plain");
        PrintWriter out = response.getWriter();
        out.println("Aachal".equals(name) && "Nashik".equals(city) ? "thank you" : "Sorry");   // null-safe, and goes to the browser
    }
}
// GET  .../GetMethod?uname=Aachal&ucity=Nashik -> browser: thank you
// GET  .../GetMethod                             -> browser: Sorry   (my original code: NPE -> HTTP 500)
// POST to /GetMethod                             -> 405, because no doPost
```
`PostMethod` is the same with `doPost`; the form uses `method="post" action="./PostMethod"` and the URL stays `.../PostMethod` (no data).

## 8. Redirect, then request dispatching

### 8.1 `sendRedirect()`: client-side redirect (`RegisterForm` → `Success.jsp`)
```java
@WebServlet("/RegisterForm")
public class RegisterForm extends HttpServlet {
    public void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // ... read parameters / save data ...
        response.sendRedirect("Success.jsp");   // 302 + Location header; the browser sends a NEW GET request
    }
}
// Browser URL changes to .../Success.jsp and shows "Sign up Success!"
```
- Redirect = server says "go to this URL instead". It costs **two round trips**. The **request is new**, so request attributes and parameters are lost.
- **Post-Redirect-Get pattern (addition):** after a POST, redirect to a success page. A browser refresh then repeats the harmless GET, not the form submit.

### 8.2 Request dispatching (server-side, same request)
**What:** a servlet passes the *same request/response* to another resource (servlet, JSP, HTML) **inside the server**. The browser doesn't know.

**Why this concept exists (the use):**
1. **Separation of concerns (MVC):** one servlet handles input/validation/DB (controller), another resource builds the output (view).
2. **Reuse:** common header/footer/menu/logic written once and **included** everywhere.
3. **Data passing without exposing it:** `request.setAttribute(...)` carries data to the next resource. Nothing appears in the URL.
4. **Hiding resources:** JSPs under `/WEB-INF/` can't be opened by URL, only forwarded to.
5. **Real example:** `LoginServlet` checks credentials, then **forwards** to `dashboard.jsp`, or **forwards back** to `login.jsp` with an error message.

```java
// FirstServlet
RequestDispatcher rd = request.getRequestDispatcher("/SecondServlet");   // "/" = relative to the app (context) root
rd.forward(request, response);     // hand over. S1's own output is discarded.
// writes after this are ignored, because the response is committed and closed. A forward after commit -> IllegalStateException.
```
```java
// SecondServlet
PrintWriter writer = response.getWriter();
writer.println("Response from Server 2");
// Browser shows only: Response from Server 2    (URL still shows /FirstServlet)
```

**`include()`:** S2's output is **added into** S1's response, and **control returns to S1**.
```java
rd.include(request, response);            // S2's output appears
writer.println("Response from Servlet 1 ");   // S1 can still add output after it
// Expected: S2's text then S1's text. ⚠️ But S2 called writer.close() in my code, so test it (bug B10).
// S2's sendRedirect is IGNORED, because an included resource can't change status/headers (correction A13).
```

**Passing data (better than session here):**
```java
request.setAttribute("name", name);          // S1
String name = (String) request.getAttribute("name");   // S2 (same request)
```

| | `forward` | `include` | `sendRedirect` |
|--|-----------|-----------|----------------|
| Where | Server side | Server side | Client side (browser) |
| Requests | **1** | **1** | **2** |
| Browser URL | Unchanged | Unchanged | **Changes** |
| Control returns to caller | No (caller's output discarded) | **Yes** | No |
| Request attributes survive | **Yes** | **Yes** | No |
| Can reach another app / external site | No (same context) | No | **Yes** |
| Can set headers/status in target | Yes | **No** (ignored) | n/a |

```
forward:   Client -> S1 --(same request)--> S2 -> Client      (S2 writes the response)
include:   Client -> S1 -> S2 -> back to S1 -> Client          (both write)
redirect:  Client -> S1 -> "go to /X" -> Client -> NEW request -> /X
```

## 9. Session (addition, brief; you used it in the demo)

- **HTTP is stateless.** The server forgets you after each response. `HttpSession` stores **per-user data on the server**, linked by a `JSESSIONID` cookie.
- `request.getSession()` → returns the existing session or **creates** one. `request.getSession(false)` → returns the existing one or **null**.
- `session.setAttribute("name", name)` / `getAttribute("name")`.
- Use for login state, carts. Not for passing data between forwarded servlets (use request attributes). Cookies and session tracking are a later topic.

## 10. Servlet + JDBC (registration)

```sql
CREATE TABLE personinfo(
 uname VARCHAR(40) NOT NULL,
 email VARCHAR(100) NOT NULL,
 password VARCHAR(40) NOT NULL,   -- too short for a hash, see bug B15
 ucity VARCHAR(40) NOT NULL
);
```
**My version** (flow was right: read form → PreparedStatement → `executeUpdate` → message). Problems are in bugs B15 to B22.

**Improved version:**
```java
@WebServlet("/Register")
public class Register extends HttpServlet {

    @Override
    public void init() throws ServletException {            // no-arg init(): runs once, config is available
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");      // kept: harmless, avoids classloader edge cases in containers ⚠️
        } catch (ClassNotFoundException e) {
            throw new ServletException("MySQL driver not found in WEB-INF/lib", e);   // keep the cause
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        String name = request.getParameter("uname");
        String email = request.getParameter("email");
        String password = request.getParameter("password");   // in real code: hash it before saving!
        String city = request.getParameter("ucity");

        String url = "jdbc:mysql://localhost:3306/jdbclearn";
        String sql = "INSERT INTO personinfo(uname,email,password,ucity) VALUES(?,?,?,?)";

        try (Connection conn = DriverManager.getConnection(url, "root", System.getenv("DB_PASSWORD"));
             PreparedStatement ps = conn.prepareStatement(sql)) {   // everything is closed automatically

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, password);
            ps.setString(4, city);

            int rows = ps.executeUpdate();
            response.setContentType("text/html;charset=UTF-8");
            PrintWriter out = response.getWriter();
            out.println(rows > 0 ? "Registration success" : "Registration failed");

        } catch (SQLException e) {
            log("Registration failed for email=" + email, e);                      // full stack trace in the server log
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Registration failed");   // client sees 500, not a fake success
        }
    }
}
// Valid input    -> Registration success   (row visible in: SELECT * FROM personinfo;)
// Duplicate email (after the UNIQUE constraint) -> SQLIntegrityConstraintViolationException -> logged, client gets 500
// (nicer: catch that case and show "email already registered")
```
- `getConnection` per request works for learning. Production uses a **connection pool** configured in the container (DataSource) or HikariCP.
- Layering to aim for: **Servlet (controller) → DAO (JDBC) → DB**, with JSP as the view. This is the shape Spring MVC + JPA later formalize.

## 11. Exception propagation in servlets (weak spot)

- `service`/`doGet`/`doPost` declare `throws ServletException, IOException`. **Checked** exceptions from JDBC (`SQLException`) must be caught, or **wrapped in `ServletException`** (`throw new ServletException("msg", e)`).
- An **uncaught** exception (e.g., NPE) is caught by the **container**. It returns **HTTP 500** (Tomcat shows a stack-trace page by default). **The servlet object stays alive** and serves later requests.
- **Swallowing** (`catch ... { System.out.println(...) }`) hides the failure and returns **200 OK**. Don't do it.
- Custom error pages: `<error-page>` in `web.xml` (addition).
- Same lesson as JDBC: keep the **cause**, add **context**, close resources with try-with-resources.

## 12. JSP: Java Server Pages (addition, learn later)

**Importance:** medium-low for new projects, still useful for legacy code, and a common interview topic. Modern stacks use Spring MVC + Thymeleaf, or REST + a JS frontend. ⚠️ (my assessment) Spring Boot's executable jar has known limitations with JSP.

**What:** an HTML page with embedded Java/tags that produces a dynamic response. It's easy to write HTML there, whereas building HTML with `writer.println` in a servlet is painful.

**How it works:** the container **translates** a JSP into a servlet (`xxx_jsp.java`), **compiles** it once, and runs it like a servlet. The first request is slower.
Lifecycle: translation → compilation → load/instantiate → `jspInit()` → `_jspService()` (per request) → `jspDestroy()`.

**Elements:**
| Element | Syntax | Use |
|---------|--------|-----|
| Directive | `<%@ page contentType="text/html; charset=UTF-8" %>` | Page settings, imports, taglibs |
| Scriptlet | `<% String n = request.getParameter("uname"); %>` | Java code (avoid in new code) |
| Expression | `<%= n %>` | Print a value |
| Declaration | `<%! int x; %>` | Fields/methods (becomes instance state, so thread-safety applies) |
| EL | `${name}` | Read attributes (preferred) |
| JSTL | `<c:out value="${name}"/>` | Tags for output/loops/if |

**Implicit objects:** `request`, `response`, `session`, `application` (ServletContext), `out`, `config`, `pageContext`, `page`, `exception`.

**Making my `Success.jsp` actually dynamic (MVC):**
```java
// Servlet (controller)
request.setAttribute("name", name);
request.getRequestDispatcher("/WEB-INF/views/success.jsp").forward(request, response);   // forward, NOT redirect: attributes survive
```
```jsp
<%-- /WEB-INF/views/success.jsp (view) --%>
<%@ page contentType="text/html; charset=UTF-8" %>
<h1>Sign up Success! Welcome, ${name}</h1>
<%-- Escaping: plain ${name} is NOT escaped (XSS risk). Use <c:out value="${name}"/> with JSTL
     (needs the JSTL jar; URI jakarta.tags.core for JSTL 3.0 ⚠️) --%>
```
| | Servlet | JSP |
|--|---------|-----|
| Best at | Logic, control, request handling | Presentation (HTML-heavy) |
| Writing HTML | `println` (messy) | Natural |
| Becomes | Itself | A generated servlet |
| MVC role | Controller | View |

## 13. Links to my earlier topics

- **Core Java:** annotations (`@WebServlet`, `@Override`), inheritance/abstract classes (`HttpServlet`), checked exceptions, try-with-resources, threads (one servlet object, many threads).
- **JDBC:** `Register` servlet; connection pooling and DAO are the natural next steps.
- **Maven:** `war` packaging, `provided` servlet API, `runtime` driver.
- **JUnit:** servlets are hard to unit test directly (`HttpServletRequest` is an interface). Mocking (Mockito) comes later. Move logic into plain classes (service/DAO) and test those.
- **Git:** don't commit DB passwords. Ignore build output (`target/`) and IDE files.
- **Spring (coming):** Spring MVC's **`DispatcherServlet`** is a single **front controller servlet** that receives every request and routes to controllers. The embedded Tomcat in Spring Boot (Maven chapter) runs it.

## 14. Interview Q&A

### Basic
1. **What is a servlet?** A Java class (extending `HttpServlet`) run by a servlet container to handle HTTP requests and generate dynamic responses.
2. **Static vs dynamic response?** Static = same prepared file for all. Dynamic = generated per request by server-side code.
3. **What is a servlet container? Name one.** The part of the web server that manages servlets (lifecycle, threading, URL mapping). Example: Tomcat's Catalina.
4. **Does a servlet have a `main()`?** No. The container creates it and calls its methods.
5. **Servlet lifecycle methods?** `init()` (once), `service()` (per request), `destroy()` (once).
6. **GET vs POST?** See section 7 (data location, size, idempotency, use).
7. **How do you read form data?** `request.getParameter("name")`, where `name` is the HTML `name` attribute.
8. **How do you map a servlet to a URL?** `@WebServlet("/path")` or `web.xml`.

### Intermediate
9. **Servlet class hierarchy?** `Servlet` → `GenericServlet` → `HttpServlet`.
10. **What does `HttpServlet.service()` do?** Checks the HTTP method and calls the matching `doXxx()`.
11. **Is POST secure?** No, it only keeps data out of the URL. Use HTTPS, hashing, and validation.
12. **`forward` vs `include` vs `sendRedirect`?** See the table in section 8.
13. **Why use request dispatching?** MVC separation, reuse (header/footer), passing data via request attributes, hiding JSPs under `/WEB-INF`.
14. **Forward vs redirect: which keeps request attributes? Which changes the URL?** Forward keeps them and doesn't change the URL. Redirect loses them and changes the URL.
15. **`getSession()` vs `getSession(false)`?** The first creates a session if missing. The second returns `null`.
16. **Servlet vs JSP?** Servlet = Java with HTML inside. JSP = HTML with Java inside. A JSP is compiled into a servlet. Servlet = controller, JSP = view.
17. **Why password hashing and `PreparedStatement` in a registration servlet?** Hashing protects stored passwords. `PreparedStatement` prevents SQL injection.

### Tricky / output-based
18. **(Thread-safety) Is a servlet thread-safe? What's the danger?** No. There is **one instance** shared by many request threads. Instance fields (e.g., `int count`) are shared, and `count++` is a race condition. Use local variables, `AtomicInteger`, or other safe designs. Never store a `Connection` in a field.
19. **(Thread-safety) How many times do the static block, constructor, `init()`, and `service()` run after 3 requests?** Static, constructor, and `init()` run once (on the first request, by default). `service()` runs three times.
20. **(Exception propagation) `doGet` throws a `NullPointerException`. What does the client see, and what happens to the servlet?** The container catches it and returns **HTTP 500**. The servlet object stays alive and handles later requests.
21. **(Exception propagation) Why `catch (SQLException e) { System.out.println("SQL Exception"); }` is bad in a servlet?** It swallows the stack trace, and the client gets 200 with an empty or wrong page. Log it with the cause, and send an error status or wrap it in `ServletException`.
22. **A servlet has only `doPost`. You open its URL in the browser. Result?** **405 Method Not Allowed** (the default `doGet` rejects it).
23. **A servlet overrides `service()` and also defines `doGet()`. Is `doGet()` called?** No. Overriding `service(HttpServletRequest, HttpServletResponse)` replaces the dispatcher unless you call `super.service(...)`.
24. **Output-based:** `System.out.println("hi")` in `doGet`. Where does "hi" appear? On the **server console/log**, not in the browser. Use `response.getWriter()` for the browser.
25. **Output-based:** S1 writes "A", then calls `forward` to S2, which writes "B", then S1 writes "C". What does the browser show? **"B"** only. S1's earlier output is cleared, and later writes are ignored after the forward.
26. **What happens if you forward after the response is committed?** `IllegalStateException`.
27. **After `sendRedirect`, `request.getAttribute("name")` in the target page returns?** `null`, because the redirect is a new request. Use forward or session.
28. **`name.equals("Aachal")` where `uname` wasn't sent. Result?** `NullPointerException` → HTTP 500. Use `"Aachal".equals(name)`.
29. **Why can't an included servlet redirect?** The spec says an included resource can't change the status code or headers, so such calls are ignored.
30. **Why did "class not found" appear for the MySQL driver in Tomcat even though the project compiled?** The jar was only on the build path, not in `WEB-INF/lib`, so it wasn't on the runtime classpath. With Maven, use the `runtime` scope so it's packaged.

## Quick Revision

- Client-server: browser sends an HTTP request, the server sends a response. DNS maps domain → IP. The port comes from the URL/default (Tomcat 8080).
- Static = ready file. Dynamic = server-generated per request (Servlet/JSP). "Responsive" is CSS, not dynamic.
- Servlet = Java class extending `HttpServlet`, run by the container (Tomcat). No `main()`. `@WebServlet("/url")` maps it. Tomcat 10+ uses `jakarta.servlet.*`.
- Lifecycle: instantiate (usually first request) → `init()` once → `service()` per request on separate threads → `destroy()` once.
- **One servlet object, many threads**: use local variables, never shared mutable fields (weak spot).
- `HttpServlet.service()` dispatches to `doGet`/`doPost`. Missing method → 405. Overriding `service()` bypasses them.
- GET: data in URL, readable, bookmarkable. POST: data in body. Neither is "secure" without HTTPS.
- `getParameter("name")` uses the HTML `name` attribute and returns `null` if missing. Use null-safe `"x".equals(var)`.
- `System.out` → server console. `response.getWriter()` → browser. Set `setContentType`.
- `sendRedirect`: client-side, 2 requests, URL changes, attributes lost, 302. Use it after POST (Post-Redirect-Get).
- `forward`: server-side, 1 request, URL unchanged, S1's output discarded. `include`: S2's output is added, control returns, and headers/redirects are ignored.
- Pass data between dispatched resources with `request.setAttribute`. Session is for data across requests.
- Servlet + JDBC: use `doPost`, `PreparedStatement`, try-with-resources, log exceptions, send 500 on failure, hash passwords, use a connection pool, keep credentials out of code.
- Uncaught exception → container sends 500 and the servlet stays alive. Wrap checked exceptions in `ServletException` with the cause.
- JSP (addition): HTML + Java, translated into a servlet. Use EL/JSTL (not scriptlets). Escape output (XSS). Servlet = controller, JSP = view. Spring MVC's `DispatcherServlet` builds on this.