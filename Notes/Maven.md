# MAVEN — Build Tool & Dependency Management (Complete Notes)

---
### Java execution flow (connect with Core Java)

```
Source code (.java)
   │  javac (compile)
   ▼
Bytecode (.class)
   │  run unit tests (JUnit)
   ▼
Test results
   │  package
   ▼
.jar  (standalone app / library)     or     .war  (web app → deployed on Tomcat)
```

- **JAR** → standalone application, or a **library** that others use.
- **WAR** → web application, deployed on a server like **Tomcat**.

### Without a build tool (manual way)

```bash
javac -cp "lib/spring-core.jar;lib/hibernate.jar" -d out src/com/app/*.java
java  -cp "out;lib/*" com.app.Main
jar cvf myapp.jar -C out .
```

Problems:
- You must **browse, download, and add every JAR by hand** (Spring, Hibernate, JUnit…).
- Those libraries need *their own* libraries (transitive dependencies), and you'd hunt those down too.
- Version conflicts, no standard folder layout, no repeatable build for teammates / servers.

### With Maven
One command (`mvn clean package`) does: compile → test → package. Dependencies are declared in a file and **downloaded automatically**.

---

## 2. What is Maven?

- A **build tool**, **project management tool**, and **dependency management tool**.
- Most widely used for the **Java backend ecosystem** (Spring Boot etc.).
- Free and open-source, developed by the **Apache Software Foundation**, hence also called **Apache Maven**.
- Philosophy: **Convention over Configuration**. Follow the standard structure and you need very little config.

### What Maven gives us
| Feature | Meaning |
|---|---|
| Standard project structure | Separates code, resources, tests, config |
| Dependency management | Declare libraries in `pom.xml`; Maven downloads them (and their dependencies) |
| Build lifecycle | Standard steps: compile, test, package, install, deploy |
| Plugins | Extend what Maven can do (compile, test, war, Spring Boot packaging…) |
| Repeatable builds | Same command works on any machine / CI server |

### Standard directory layout
```
my-app/
├── pom.xml                      ← project configuration
├── src/
│   ├── main/
│   │   ├── java/                ← application source code
│   │   ├── resources/           ← config files (application.properties, etc.)
│   │   └── webapp/              ← (web projects) JSP, WEB-INF/web.xml
│   └── test/
│       ├── java/                ← unit test classes
│       └── resources/           ← test config files
└── target/                      ← GENERATED output (classes, jar/war, reports)
```

---

## 3. Installing Maven — "Universal (global)" vs "Local (per-project)"

> Prerequisite: **JDK must be installed** (Maven runs on Java). Check with `java -version`.

### Approach A — Universal / Global install (what you did)
Install Maven **once on the machine**; `mvn` works from any folder.
1. Download the **binary zip** from the official Apache Maven site and extract it.
2. Set environment variables:
    - `JAVA_HOME` → JDK folder
    - `MAVEN_HOME` → extracted Maven folder
    - Add `%MAVEN_HOME%\bin` to `PATH`
3. Open a **new** terminal and verify: `mvn -v`
4. Works the same on Linux / AWS EC2 (extract tar.gz, set PATH in `~/.bashrc`, or use `apt`/`yum`).

✅ Simple, one install for all projects.
⚠️ Different projects/teammates may have *different* Maven versions → "works on my machine" problems.

### Approach B — Local / Per-project (Maven Wrapper)
The project carries its own Maven launcher: `mvnw` / `mvnw.cmd` + `.mvn/wrapper/` folder (committed to Git).
- You run `./mvnw clean package` (Linux/Mac) or `mvnw.cmd clean package` (Windows).
- On first run it **downloads the exact Maven version the project specifies**. No global Maven needed.
- Spring Initializr projects include it by default.

✅ Everyone (and the CI server) uses the same Maven version.

### Bonus — IDE-bundled Maven
IntelliJ IDEA ships with its own Maven ("Bundled Maven"), which is why your IDE project works even without CLI setup. You can point the IDE to your own install in settings.

---

## 4. Creating a Maven Project from the Command Line

```bash
mvn archetype:generate -DgroupId=com.mavenlearn -DartifactId=my-app \
    -DarchetypeArtifactId=maven-archetype-quickstart -DarchetypeVersion=1.0 \
    -DinteractiveMode=false
```

| Part | Meaning |
|---|---|
| `mvn` | Run Maven |
| `archetype:generate` | Plugin `archetype`, goal `generate` → generate a project from a template |
| `-DgroupId=com.mavenlearn` | Package/organization name (reverse domain) |
| `-DartifactId=my-app` | Project name (becomes the jar/war name) |
| `-DarchetypeArtifactId=maven-archetype-quickstart` | Which template → simple standalone Java app |
| `-DarchetypeVersion=1.0` | Template version |
| `-DinteractiveMode=false` | Don't ask questions; I've given all info |

**Log output (my run):**
```
[INFO] Parameter: groupId, Value: com.mavenlearn
[INFO] Parameter: artifactId, Value: my-app
[INFO] Parameter: version, Value: 1.0-SNAPSHOT
[INFO] project created from Old (1.x) Archetype in dir: ...\maven\my-app
[INFO] BUILD SUCCESS
[INFO] Total time:  15.408 s
```

Result: a folder `my-app` containing `pom.xml` and `src/main/java`, `src/test/java`.

### Common archetypes
| Archetype | Creates |
|---|---|
| `maven-archetype-quickstart` | Standalone Java app (jar) |
| `maven-archetype-webapp` | Java web app (war) |

---

## 5. Maven Terminology (core vocabulary)

| # | Term | Meaning |
|---|---|---|
| 1 | **Archetype** | Template that defines the structure of a new Maven project |
| 2 | **Group ID** | Organization/company identifier, reverse-domain style (`com.tcs`, `com.ibm`) |
| 3 | **Artifact ID** | Name of the project/module (`my-app`, `amazon-app`) |
| 4 | **Version** | Project version. `1.0-SNAPSHOT` = under development; `1.0` = released/final |
| 5 | **Packaging** | Output format: `jar`, `war` (also `pom`, `ear`). **Default = jar** |
| 6 | **Dependency** | External library your project needs (Spring, Hibernate, JUnit, Kafka, Redis…) |
| 7 | **Phase** | A step in a lifecycle (`compile`, `test`, `package`…) |
| 8 | **Goal** | A specific task of a plugin (`compiler:compile`). Phases are bound to goals |
| 9 | **Plugin** | A collection of goals (compiler plugin, surefire plugin, jar plugin…) |
| 10 | **Repository** | Storage location for artifacts (local, central, remote) |

### GAV coordinates ⭐
`groupId + artifactId + version` uniquely identifies **any** artifact in the Maven world.
Example: `org.junit.jupiter : junit-jupiter : 5.x.x`

---

## 6. pom.xml — Project Object Model

The heart of Maven: **an XML file describing the project and how to build it.**

### Generated by quickstart archetype 1.0
```xml
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/maven-v4_0_0.xsd">
  <modelVersion>4.0.0</modelVersion>
  <groupId>com.mavenlearn</groupId>
  <artifactId>my-app</artifactId>
  <packaging>jar</packaging>
  <version>1.0-SNAPSHOT</version>
  <name>my-app</name>
  <url>http://maven.apache.org</url>
  <dependencies>
    <dependency>
      <groupId>junit</groupId>
      <artifactId>junit</artifactId>
      <version>3.8.1</version>
      <scope>test</scope>
    </dependency>
  </dependencies>
</project>
```

### Tag-by-tag
| Tag | Purpose |
|---|---|
| `<project>` | **Root tag** of every pom |
| `<modelVersion>` | POM model version Maven should use (always `4.0.0`) |
| `<groupId>` | Organization / package name |
| `<artifactId>` | Project name |
| `<version>` | Project version (`-SNAPSHOT` = in development) |
| `<packaging>` | `jar` or `war` (default `jar`) |
| `<name>`, `<url>` | Human-friendly info (not functional) |
| `<properties>` | Reusable values: Java version, encoding, library versions |
| `<dependencies>` | External libraries needed |
| `<build>` | Build config: plugins, `finalName`, etc. |
| `<scope>` | When a dependency is needed (see Section 10) |

### Properties tag
```xml
<properties>
    <maven.compiler.source>21</maven.compiler.source>
    <maven.compiler.target>21</maven.compiler.target>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
</properties>
```
The compiler plugin reads `maven.compiler.source/target` automatically. Change Java version in **one place** instead of editing plugin config.

Custom property example:
```xml
<properties>
    <spring.version>6.1.5</spring.version>
</properties>
...
<version>${spring.version}</version>   <!-- reused in many dependencies -->
```

### Web app pom (`maven-archetype-webapp`, v1.5) — key differences
```xml
<artifactId>my-app-web</artifactId>
<packaging>war</packaging>          <!-- WAR instead of JAR -->
...
<build>
  <finalName>my-app-web</finalName> <!-- output file = my-app-web.war -->
  <pluginManagement> ... </pluginManagement>  <!-- locks plugin versions -->
</build>
```
Web project structure: `src/main/webapp/index.jsp` and `src/main/webapp/WEB-INF/` (holds `web.xml`), plus `src/main/resources`.

**pluginManagement vs plugins:** `pluginManagement` only **declares/locks versions** of plugins (doesn't activate them). `plugins` actually **uses** them.

---

## 7. Effective POM

Your `pom.xml` is small, but Maven's real configuration is bigger.

**Effective POM = Super POM + parent POM + your pom.xml + profiles/settings → fully resolved.**

How to view:
- IntelliJ: right-click `pom.xml` → *Maven* → *Show Effective POM*
- CLI: `mvn help:effective-pom`

From your IDE project's effective POM you can see Maven silently added:
- `<repositories>` → Central (`https://repo.maven.apache.org/maven2`)
- Default directories: `src/main/java`, `src/test/java`, `src/main/resources`, `target/classes`, `target/test-classes`
- Default `finalName` = `${artifactId}-${version}` → `MavenIDEDemoApp-1.0-SNAPSHOT`
- Default plugins: clean, resources, compiler, surefire (tests), jar, install, deploy, site, each **bound to a lifecycle phase**

> This is "Convention over Configuration" in action.

---

## 8. Maven Lifecycles, Phases & Goals

Maven has **3 built-in lifecycles**:

| Lifecycle | Purpose |
|---|---|
| **default** | Building & deploying the project (the main one) |
| **clean** | Cleaning the `target/` directory |
| **site** | Generating project documentation |

### Default lifecycle — main phases (in order)

```
validate → compile → test → package → verify → install → deploy
```

| Phase | What happens |
|---|---|
| `validate` | Checks the project is correct (pom valid, required info present) |
| `compile` | Compiles `src/main/java` → `target/classes` (`.class` files) |
| `test` | Compiles & runs unit tests (`src/test/java`) using Surefire |
| `package` | Packages compiled code into **jar/war** in `target/` |
| `verify` | Runs checks on the package (integration tests, quality checks) |
| `install` | Copies the jar/war into your **local repo** (`~/.m2`) so other local projects can use it |
| `deploy` | Copies the jar/war to a **remote repo** (Nexus/Artifactory) for team sharing |

(There are more fine-grained phases in between, e.g., `process-resources`, `test-compile`. The above are the ones you must know.)

### The golden rule ⭐
**Running a phase runs ALL previous phases of that lifecycle first.**
```
mvn compile   → validate, compile
mvn test      → validate, compile, test-compile, test
mvn package   → validate, compile, test, package
mvn install   → ... package, verify, install
```

### Default phase → goal bindings (jar packaging)
| Phase | Plugin:goal |
|---|---|
| process-resources | `resources:resources` |
| compile | `compiler:compile` |
| test-compile | `compiler:testCompile` |
| test | `surefire:test` |
| package | `jar:jar` (for war packaging: `war:war`) |
| install | `install:install` |
| deploy | `deploy:deploy` |

### Basic commands
| Command | What it does |
|---|---|
| `mvn compile` | Compile source → creates `target/classes` |
| `mvn test` | Compile + run unit tests → also `target/test-classes`, `target/surefire-reports` |
| `mvn package` | Compile + test + create jar/war in `target/` |
| `mvn clean` | Delete `target/` |
| `mvn clean package` | Delete old `target/`, then rebuild everything fresh ✅ (most common) |
| `mvn clean test` | Fresh run of the tests |
| `mvn clean install` | Fresh build + copy artifact to local repo |

Sample output of `mvn package`:
```
[INFO] -----------------------< com.mavenlearn:my-app >------------------------
[INFO] Building my-app 1.0-SNAPSHOT
[INFO]  T E S T S
[INFO] BUILD SUCCESS
```
Jar is created at `target/my-app-1.0-SNAPSHOT.jar` (for war packaging, a `.war`).

### Useful extras (additions, not in my raw notes)
```bash
mvn clean package -DskipTests      # build without running tests
mvn dependency:tree                # show all dependencies incl. transitive ones
mvn help:effective-pom             # print effective pom
mvn -v                             # Maven + Java version
```

---

## 9. Maven Dependencies & Repositories

### Dependency
An **external library/module** your project needs to compile and run (e.g., `spring-core`, `junit`, `hibernate`, `kafka`, `redis`).

### How to add one
1. Search at **https://mvnrepository.com** (or search.maven.org).
2. Choose the version → copy the `<dependency>` snippet.
3. Paste inside `<dependencies>` in `pom.xml`.
4. Run `mvn clean package` (or reload Maven in the IDE). Maven downloads it.

```xml
<dependencies>
    <dependency>
        <groupId>org.springframework</groupId>
        <artifactId>spring-core</artifactId>
        <version>6.1.5</version>
    </dependency>
    <!-- add any number of dependencies -->
</dependencies>
```

### Transitive dependencies ⭐
If library A needs library B, **Maven automatically downloads B too**. This is a major reason Maven beats manual JAR downloading. (See them with `mvn dependency:tree`.)

### Repository types

| Repo | Where | Details |
|---|---|---|
| **Local** | Your machine, `~/.m2/repository` (Windows: `C:\Users\<you>\.m2\repository`) | Cache of everything Maven downloaded. If a dependency is here, it is **not downloaded again** |
| **Central** | Online, `https://repo.maven.apache.org/maven2` | Official public repo with millions of open-source artifacts |
| **Remote** | Company/third-party server (Nexus, Artifactory) | Private repo for internal jars; configured in `pom.xml` or `settings.xml` |

### Lookup flow
```
pom.xml needs dependency
        │
        ▼
 Local repo (.m2)  ──found──► use it
        │ not found
        ▼
 Remote/company repo  and/or  Central repo
        │ download
        ▼
 Stored in Local repo (.m2) → used from then on
```

---

## 10. Dependency Scopes (addition — very common in interviews)

| Scope | Available in | Example |
|---|---|---|
| `compile` (**default**) | compile, test, runtime; packaged | spring-core |
| `test` | only test code; NOT packaged | junit |
| `provided` | compile & test; NOT packaged (server supplies it) | servlet-api (Tomcat provides) |
| `runtime` | runtime & test, not needed to compile | JDBC driver (e.g., mysql-connector) |

That's why JUnit has `<scope>test</scope>`: it is needed only for tests and shouldn't go into your final jar/war.

---

## 11. Adding JUnit 5 and writing a Test

### pom.xml (IntelliJ project)
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>org.example</groupId>
    <artifactId>MavenIDEDemoApp</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.source>21</maven.compiler.source>
        <maven.compiler.target>21</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>

    <dependencies>
        <!-- JUnit 5: add this to make the test below compile (use latest 5.x from mvnrepository) -->
        <dependency>
            <groupId>org.junit.jupiter</groupId>
            <artifactId>junit-jupiter</artifactId>
            <version>5.10.2</version>
            <scope>test</scope>
        </dependency>
    </dependencies>
</project>
```

### Class under test (assumed; it wasn't in my notes)
```java
package sampleapp;

public class Calculation {
    public int divide(int a, int b) {
        return a / b;
    }
}
```

### Test class (`src/test/java/sampleapp/CalcTest.java`)
```java
package sampleapp;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class CalcTest {
    @Test
    void testCalc() {
        // jar for JUnit comes from the dependency we added in pom.xml
        Calculation calc = new Calculation();
        int aRes = calc.divide(10, 5);   // actual result
        int eRes = 2;                    // expected result

        // static import from the JUnit library; compares expected vs actual
        assertEquals(eRes, aRes);
    }
}
// Result: 1 test passed ✅
```

### If expected value is changed to 5
```
org.opentest4j.AssertionFailedError:
Expected :5
Actual   :2
    at sampleapp.CalcTest.testCalc(CalcTest.java:17)
```
In Maven this shows as `Tests run: 1, Failures: 1` and **BUILD FAILURE**.

### Running via Maven: `mvn clean test`
```
[INFO] Results:
[INFO]
[INFO] Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
[INFO]
[INFO] BUILD SUCCESS
[INFO] Total time:  8.907 s
```

### Failures vs Errors ⭐
| | Meaning | Example |
|---|---|---|
| **Failure** | An **assertion** failed (your expectation was wrong) | `AssertionFailedError` from `assertEquals` |
| **Error** | An **unexpected exception** was thrown inside the test/code | `ArithmeticException` from `divide(10, 0)` |

> Surefire (the test plugin) needs version 2.22+ to run JUnit 5. Modern Maven's default versions are fine (your effective POM shows 3.2.5).

---

## 12. IDE Usage (IntelliJ IDEA)

- *New Project* → Name, Location, **Build system: Maven**, JDK → Create.
- IDE shows a **Maven tool window** with:
    - **Lifecycle:** clean, validate, compile, test, package, verify, install, site, deploy (double-click to run)
    - **Plugins**
    - **Repositories:** local, central
    - **Dependencies** (and a Reload button to re-sync after editing `pom.xml`)
- Right-click `pom.xml` → *Maven → Show Effective POM*.

---

## 13. Maven + Spring Boot (intro)

- Spring Boot projects are Maven projects. Generate one at **start.spring.io (Spring Initializr)**: choose Maven, Java version, dependencies (e.g., Spring Web) → download zip.
- The pom pulls in "starters" (bundles of libraries: Spring core, Spring MVC, Jackson, JUnit, **embedded Tomcat**…) via dependencies. Maven handles all transitive jars.
- **Embedded Tomcat:** the server is *inside* your jar. No separate Tomcat install; deployment is easy:
```bash
  mvn clean package
  java -jar target/myapp-0.0.1-SNAPSHOT.jar
```
App runs at `http://localhost:8080`.
- The `spring-boot-maven-plugin` creates the executable ("fat") jar.
- You can still produce a `war` (`<packaging>war</packaging>`) to deploy on an external Tomcat if required.

---

## 14. Maven vs Manual Build (summary)

| Manual | Maven |
|---|---|
| Download each JAR yourself | Declare in pom; auto-download |
| No dependency tracking | Transitive dependencies handled |
| Custom folder layout per project | Standard layout |
| Many separate commands | `mvn clean package` |
| "Works on my machine" | Repeatable on any machine / CI |

(Alternative build tool you'll hear about: **Gradle**. Uses Groovy/Kotlin script instead of XML, often faster; Maven is more convention-driven and still hugely used.)

---

## 15. Interview Q&A

### 🟢 Basic

**Q1. What is Maven?**
A build automation, project management, and dependency management tool (mainly for Java), by Apache. It standardizes project structure and automates compile → test → package → deploy via `pom.xml`.

**Q2. Why do we need Maven / what problem does it solve?**
Without it we manually download JARs, manage versions and their dependencies, compile with `javac`, and package with `jar`. Maven automates this, gives a standard structure, and makes builds repeatable.

**Q3. What is `pom.xml`?**
The Project Object Model: XML file at the project root with project coordinates (groupId, artifactId, version), packaging, dependencies, plugins, properties, and build config.

**Q4. What are Maven coordinates?**
`groupId` + `artifactId` + `version` (GAV). They uniquely identify an artifact.

**Q5. What is an archetype?**
A project template used to generate a Maven project with a predefined structure (e.g., `maven-archetype-quickstart`, `maven-archetype-webapp`).

**Q6. What's the default packaging?**
`jar`.

**Q7. Name the main Maven phases.**
`validate, compile, test, package, verify, install, deploy` (default lifecycle), plus `clean` (clean lifecycle).

**Q8. What does `mvn clean` do?**
Deletes the `target/` directory only.

**Q9. Where does Maven store downloaded dependencies?**
In the local repository: `~/.m2/repository` (Windows: `C:\Users\<user>\.m2\repository`).

**Q10. Which command creates the jar/war?**
`mvn package` (usually `mvn clean package`). Output goes in `target/`.

### 🟡 Intermediate

**Q11. Difference between a phase and a goal?**
A **phase** is a step of a lifecycle (`compile`, `test`). A **goal** is a specific task of a plugin (`compiler:compile`, `surefire:test`). Phases are bound to goals. Running a phase runs its bound goals, and all earlier phases first.

**Q12. Difference between `install` and `deploy`?**
`install` copies the artifact to the **local** repo (`.m2`), so other projects on *your machine* can use it. `deploy` uploads it to a **remote** repo (Nexus/Artifactory) so the *team/organization* can use it.

**Q13. Explain the three types of repositories and the lookup order.**
Local (`.m2`), Central (public online), Remote (company/private). Maven checks local first; if absent, it checks the configured remote repos/Central, downloads, and caches in local.

**Q14. What's a SNAPSHOT version?**
A version still under development (`1.0-SNAPSHOT`). Maven can fetch updated snapshot builds; release versions (`1.0`) are immutable/final.

**Q15. What are transitive dependencies?**
Dependencies of your dependencies. Maven resolves and downloads them automatically. See them with `mvn dependency:tree`.

**Q16. Explain dependency scopes.**
`compile` (default, everywhere and packaged), `test` (tests only), `provided` (needed to compile, supplied by runtime container, e.g., servlet-api), `runtime` (not needed to compile, needed to run, e.g., JDBC driver).

**Q17. What is the effective POM?**
The final, fully resolved POM Maven uses = Super POM defaults + parent POM + your pom + profiles/settings. View with `mvn help:effective-pom`.

**Q18. `<dependencies>` vs `<pluginManagement>` vs `<plugins>`?**
`<dependencies>` = libraries your code uses. `<plugins>` = plugins actively used in the build. `<pluginManagement>` = only declares versions/config for plugins (does not activate them).

**Q19. Jar vs War?**
Jar: standalone app or library. War: web app deployed to a servlet container (Tomcat). Set via `<packaging>`.

**Q20. What is Maven's "convention over configuration"?**
Defaults like `src/main/java`, `src/test/java`, `target/` are built in, so you configure only what differs.

### 🔴 Tricky / Output-based

**Q21. You run `mvn compile`. Which folders exist afterward? Is there a jar?**
`target/classes` exists (compiled `.class` files). **No jar**, because `package` hasn't run. `target/test-classes` is also not created (that happens at `test-compile`).

**Q22. Your project has `artifactId=my-app`, `version=1.0-SNAPSHOT`, no `finalName`, default packaging. What is the output file?**
`target/my-app-1.0-SNAPSHOT.jar`. (If `<finalName>my-app-web</finalName>` and war packaging: `target/my-app-web.war`.)

**Q23. A unit test fails and you run `mvn clean package`. Is a jar created?**
**No.** The `test` phase comes before `package`. A failing test stops the build (BUILD FAILURE) and `package` never runs. To skip tests: `-DskipTests`.

**Q24. 🔁 (Exception propagation check) In `CalcTest`, you change the call to `calc.divide(10, 0)`. What does Maven report: Failures or Errors? Why?**
`Errors: 1`. `divide(10, 0)` with ints throws an **unchecked `ArithmeticException`**. It propagates up out of the test method (nothing catches it), so JUnit records it as an **error** (unexpected exception), not a failure (a failed assertion). `assertEquals` is never reached. Build → **BUILD FAILURE**.

**Q25. You delete `~/.m2/repository` and run `mvn compile` with no internet. What happens?**
Build fails: Maven can't download plugins (compiler plugin etc.) or dependencies; it fails with a "could not resolve/transfer artifact" error. (Offline mode `mvn -o` only works if everything is already cached.)

**Q26. What's the difference between `mvn test` and `mvn package -DskipTests`?**
`mvn test` stops after running tests (no jar). `mvn package -DskipTests` goes through to packaging but skips running tests (still compiles them; `-Dmaven.test.skip=true` also skips *compiling* them).

**Q27. Two dependencies need different versions of the same library. Which wins?**
Maven's **"nearest definition wins"** rule (the one closest to your project in the dependency tree); if equal depth, the one declared first. A version declared directly in your pom always wins. Inspect with `mvn dependency:tree`.

**Q28. Does `mvn install` also run `test` and `package`?**
Yes. All earlier phases run first: validate → compile → test → package → verify → install.

---

## 16. ⚡ Quick Revision

- **Why Maven:** automates compile → test → package; downloads dependencies; standard structure; repeatable builds.
- **Java flow:** `.java` → `.class` → tests (JUnit) → `.jar` (standalone/library) or `.war` (web app on Tomcat).
- **Install:** needs JDK; set `JAVA_HOME`, `MAVEN_HOME`, add `bin` to `PATH`; verify `mvn -v`. Global install vs per-project **Maven Wrapper (`mvnw`)**.
- **Project creation:** `mvn archetype:generate -DgroupId=... -DartifactId=... -DarchetypeArtifactId=maven-archetype-quickstart -DinteractiveMode=false`.
- **Structure:** `pom.xml`, `src/main/java`, `src/main/resources`, `src/test/java`, `src/main/webapp` (web), `target/` (output).
- **GAV** = groupId + artifactId + version. Default packaging = `jar`. `-SNAPSHOT` = in development.
- **pom.xml tags:** project, modelVersion, groupId, artifactId, version, packaging, properties, dependencies, build/plugins.
- **Properties:** `maven.compiler.source/target` are read automatically; custom properties used via `${...}`.
- **Effective POM** = Super POM + parent + your pom + profiles/settings (`mvn help:effective-pom`).
- **Lifecycles:** default, clean, site. **Default phases:** validate → compile → test → package → verify → install → deploy.
- **Phase vs Goal:** phase = lifecycle step; goal = plugin task bound to a phase. Running a phase runs all earlier ones.
- **Commands:** `mvn compile`, `test`, `package`, `clean`, `clean package`, `clean install`, `-DskipTests`, `dependency:tree`.
- **clean** deletes only `target/`. **install** → local repo; **deploy** → remote repo.
- **Dependencies:** find at mvnrepository.com, paste in `<dependencies>`; transitive dependencies automatic.
- **Scopes:** compile (default), test, provided, runtime.
- **Repos:** Local (`~/.m2`) → Remote (company Nexus) / Central (`repo.maven.apache.org/maven2`). Downloaded once, cached locally.
- **JUnit 5:** add `junit-jupiter` (scope test); `assertEquals(expected, actual)`; Failure = assertion failed; Error = unexpected exception.
- **Failing test ⇒ no jar** (test runs before package).
- **Spring Boot:** Maven-based, starters via dependencies, embedded Tomcat, `java -jar`, runs on `localhost:8080`.