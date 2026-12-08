# GRADLE — Build Tool (Introduction + Interview Notes)

---

## ⚠️ CORRECTIONS TO MY RAW NOTES (read first)

1. **"Gradle is faster and easier than Maven" is only half true.**
    - **Faster: yes, usually.** Gradle has the *Gradle Daemon* (a long-running background JVM), *incremental builds* (skips tasks whose inputs/outputs didn't change), and a *build cache*. Large projects often build much faster.
    - **Easier: subjective.** Maven's XML is verbose but rigid and predictable. Gradle's scripts are shorter and more flexible, but the flexibility has a learning curve and can make builds harder to read. Say "faster and more flexible", not "easier".
2. **"Maven is only for Java" is wrong.** Maven is mainly used for **JVM languages** (Java, plus Kotlin, Scala and Groovy through plugins). It is not limited to Java. Gradle is more general: JVM languages, **Android**, and native builds (C/C++, Swift).
3. **"6 languages: Java, Kotlin, C, C++, Groovy, Scala, Swift, Go" doesn't add up.** That is 8 names for "6". `gradle init` offers a fixed list that depends on the Gradle version, typically **Java, Kotlin, Groovy, Scala, C++, Swift**. **Go is not offered.** Check the list your own version shows.
4. **"Install the binary-only zip, then extract and set up env of bin" is correct but incomplete.**
    - Gradle offers **binary-only** (just Gradle) and **complete** (Gradle + docs + sources). Binary-only is enough.
    - Set `GRADLE_HOME` to the extracted folder and add `%GRADLE_HOME%\bin` to `PATH`. A **JDK must be installed** (`JAVA_HOME` set).
    - Verify with `gradle -v`.
5. **"Project name: gradle sample app" (with spaces) is not good practice.** Use `gradle-sample-app` or `gradle_sample_app`. Spaces cause problems in folder names, scripts and artifact names.
6. **"Single app structure" means "Single application project".** The other option, "Application and library project", creates **multiple subprojects** (an `app` module that depends on a `list`/`utilities` library module). It is Gradle's multi-project setup.
7. **"Basic" project type = "Basic (build structure only)".** It creates only the build files, with no source code. The four types are Application, Library, Gradle plugin, Basic.
8. **"gradle pugin" typo.** The option is **Gradle plugin** (a project for writing your own Gradle plugin).

---

## 1. What is Gradle?

- An **open-source build automation tool**: it compiles, tests, packages and deploys, like Maven.
- Build scripts are written in a **DSL** (domain-specific language) based on **Kotlin (`build.gradle.kts`)** or **Groovy (`build.gradle`)**, not XML.
- **Official build tool for Android.** This is a big reason it matters.
- Uses the **same repositories and the same coordinates (GAV)** as Maven. It downloads from **Maven Central**, so the same libraries work.

### Why it can be faster
| Feature | Meaning |
|---|---|
| **Gradle Daemon** | A background process that stays alive between builds, so JVM startup cost is paid once |
| **Incremental build** | A task is skipped (`UP-TO-DATE`) if its inputs/outputs haven't changed |
| **Build cache** | Reuses task outputs from earlier builds (even from other machines/CI) |
| **Parallel execution** | Independent tasks/modules can run in parallel |

### Core idea: Tasks & DAG
Gradle builds a **directed acyclic graph (DAG) of tasks** and runs only what is needed. Maven is a **fixed linear lifecycle of phases**. Gradle is a **flexible graph of tasks**.

---

## 2. Installing Gradle

> Prerequisite: **JDK installed**, `JAVA_HOME` set.

1. Download the **binary-only** zip from the official Gradle website.
2. Extract it (e.g., `C:\Gradle\gradle-8.x`).
3. Set environment variables:
    - `GRADLE_HOME` → extracted folder
    - Add `%GRADLE_HOME%\bin` to `PATH`
4. Open a **new** terminal: `gradle -v` (shows Gradle, Kotlin, Groovy, JVM and OS versions).

Alternatives: **SDKMAN** (Linux/Mac), Homebrew (`brew install gradle`), `choco`/`scoop` (Windows).

### Gradle Wrapper ⭐ (same idea as Maven's `mvnw`)
- Files: `gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.properties`.
- Run `./gradlew build` (Linux/Mac) or `gradlew.bat build` (Windows).
- It downloads the **exact Gradle version the project specifies**, so no global install is needed and everyone uses the same version.
- `gradle init` generates the wrapper automatically. **Always commit the wrapper to Git.**

---

## 3. Creating a Project with `gradle init`

```bash
mkdir gradle-sample-app
cd gradle-sample-app
gradle init
```

### Prompts (what you saw)
```
Select type of build to generate:
  1: Application
  2: Library
  3: Gradle plugin
  4: Basic (build structure only)
> 1

Select implementation language:   (Java, Kotlin, Groovy, Scala, C++, Swift ...)
> Java

Project name: gradle-sample-app

Select application structure:
  1: Single application project
  2: Application and library project
> 1

Select build script DSL:
  1: Kotlin   2: Groovy         (default depends on version)

Select test framework:  (JUnit Jupiter = JUnit 5 is the default for Java)
```
Pressing Enter accepts the default at each prompt.

| Option | Meaning |
|---|---|
| **Application** | Runnable app (has a `main` class) |
| **Library** | Reusable code for other projects (no `main`) |
| **Gradle plugin** | A custom Gradle plugin |
| **Basic** | Only the build skeleton |

### Generated structure (Application, Java, Gradle 8+ style)
```
gradle-sample-app/
├── gradlew, gradlew.bat            ← wrapper scripts
├── gradle/
│   ├── wrapper/                    ← wrapper jar + properties
│   └── libs.versions.toml          ← version catalog (central place for dependency versions)
├── settings.gradle.kts             ← project name + which modules are included
└── app/
    ├── build.gradle.kts            ← build script for the app module
    └── src/
        ├── main/java/org/example/App.java
        └── test/java/org/example/AppTest.java
```
> The `src/main/java`, `src/test/java` layout is **the same as Maven**. Gradle follows the same convention. Build output goes to `build/`, not `target/`.

---

## 4. Key Gradle Files

| File | Purpose | Maven equivalent |
|---|---|---|
| `settings.gradle(.kts)` | Project name; lists modules (`include("app")`) | `<modules>` in the parent pom |
| `build.gradle(.kts)` | Plugins, repositories, dependencies, tasks | `pom.xml` |
| `gradle.properties` | Config values (JVM args, flags, custom properties) | `<properties>` / `.mvn/jvm.config` |
| `gradle/libs.versions.toml` | Version catalog | `<dependencyManagement>` / properties |
| `gradlew` / `gradlew.bat` | Wrapper | `mvnw` / `mvnw.cmd` |
| `build/` | Output directory | `target/` |

### Example `app/build.gradle.kts` (Kotlin DSL)
```kotlin
plugins {
    application                       // adds `run` task, makes app runnable
}

repositories {
    mavenCentral()                    // download from Maven Central
}

dependencies {
    implementation("com.google.guava:guava:33.0.0-jre")   // compile + runtime
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)      // Java version
    }
}

application {
    mainClass = "org.example.App"                          // entry point
}

tasks.named<Test>("test") {
    useJUnitPlatform()                // required to run JUnit 5 tests
}
```

### Same thing in Groovy DSL (`build.gradle`)
```groovy
plugins { id 'application' }
repositories { mavenCentral() }
dependencies {
    implementation 'com.google.guava:guava:33.0.0-jre'
    testImplementation 'org.junit.jupiter:junit-jupiter:5.10.2'
}
application { mainClass = 'org.example.App' }
tasks.named('test') { useJUnitPlatform() }
```

---

## 5. Dependency Configurations (Gradle's version of Maven scopes) ⭐

| Gradle configuration | Meaning | Closest Maven scope |
|---|---|---|
| `implementation` | Needed to compile & run; **not exposed** to consumers of your module | `compile` |
| `api` (needs `java-library` plugin) | Same as above, but **exposed** to consumers | `compile` (everything is exposed) |
| `compileOnly` | Compile time only; not at runtime | `provided` |
| `runtimeOnly` | Runtime only (e.g., JDBC driver) | `runtime` |
| `testImplementation` | Test compile & run | `test` |
| `testRuntimeOnly` | Test runtime only | `test` (runtime) |

> **Why `implementation` vs `api` matters:** `implementation` keeps dependencies hidden from consumers, which gives faster builds (less recompilation) and cleaner APIs. This is a real advantage over Maven's `compile` scope.

Note: the older configurations `compile` and `runtime` are **removed** in modern Gradle. Use `implementation` and `runtimeOnly`.

---

## 6. Common Gradle Commands

| Command | What it does |
|---|---|
| `gradle -v` | Show versions |
| `gradle tasks` | List available tasks |
| `gradle build` | Compile + test + package (`assemble` + `check`) |
| `gradle clean` | Delete `build/` |
| `gradle clean build` | Fresh full build |
| `gradle test` | Run unit tests |
| `gradle run` | Run the app (with the `application` plugin) |
| `gradle jar` | Build only the jar |
| `gradle dependencies` | Show the dependency tree |
| `gradle build -x test` | Build, **excluding** the test task |
| `./gradlew build` | Same, via the wrapper (**preferred**) |

Output shows task status: `UP-TO-DATE`, `FROM-CACHE`, `NO-SOURCE`, `SKIPPED`.

---

## 7. Maven vs Gradle (interview favorite)

| Aspect | Maven | Gradle |
|---|---|---|
| Config file | `pom.xml` (XML) | `build.gradle(.kts)` (Groovy/Kotlin DSL) |
| Model | Fixed **lifecycle of phases** | Flexible **graph of tasks** |
| Speed | Slower on large builds | Faster (daemon, incremental, build cache) |
| Flexibility | Rigid, convention-based, predictable | Highly customizable (it's code) |
| Readability | Verbose but uniform | Concise, but can get complex |
| Output dir | `target/` | `build/` |
| Languages | Mainly JVM | JVM, Android, native (C/C++, Swift) |
| Android | Not used | **Official build tool** |
| Wrapper | `mvnw` | `gradlew` |
| Learning curve | Easier to start | Steeper to master |
| Dependency repo | Maven Central | Maven Central (same!) |
| Typical use | Enterprise Java backend, Spring | Android, large multi-module builds, Kotlin projects |

> **Both can build Spring Boot projects.** Spring Initializr lets you pick Maven or Gradle.

---

## 8. Interview Q&A

### 🟢 Basic

**Q1. What is Gradle?**
An open-source build automation tool that compiles, tests, packages and deploys applications. Builds are defined in Groovy or Kotlin DSL scripts. It is the official Android build tool.

**Q2. Which file defines a Gradle build?**
`build.gradle` (Groovy) or `build.gradle.kts` (Kotlin). `settings.gradle(.kts)` defines the project name and modules.

**Q3. What is the Gradle Wrapper?**
`gradlew` scripts plus wrapper config that download and run the project-specified Gradle version, so no global install is needed and all developers/CI use the same version.

**Q4. Which directory holds output?**
`build/` (Maven uses `target/`).

**Q5. Does Gradle use Maven Central?**
Yes. Declare `mavenCentral()` in `repositories` and use the same GAV coordinates.

### 🟡 Intermediate

**Q6. Gradle vs Maven: main differences?**
Gradle uses a DSL in Groovy/Kotlin, a flexible task graph, a daemon, incremental builds and build cache, so it is usually faster. Maven uses XML with a fixed lifecycle, is simpler and more convention-driven, and is more uniform across projects.

**Q7. Why is Gradle faster?**
Daemon (no repeated JVM startup), incremental builds (`UP-TO-DATE` tasks skipped), build cache (reuse outputs), and parallel execution.

**Q8. What is a Gradle task?**
The basic unit of work (compile, test, jar…). Tasks depend on other tasks, forming a DAG. Plugins add tasks.

**Q9. `implementation` vs `api`?**
Both put a dependency on the module's own compile/runtime classpath. `api` also exposes it to modules that depend on yours; `implementation` doesn't. Prefer `implementation` for encapsulation and faster builds.

**Q10. What does the `application` plugin give you?**
The `run` task, `mainClass` config, and start scripts/distribution packaging for runnable apps.

**Q11. What is a multi-project (multi-module) build in Gradle?**
A root project with subprojects listed in `settings.gradle` via `include("app", "lib")`. Modules can depend on each other with `implementation(project(":lib"))`.

**Q12. What is the version catalog (`libs.versions.toml`)?**
A central file declaring dependency versions/aliases, used as `libs.guava` in build scripts, so versions are managed in one place.

### 🔴 Tricky / Output-based

**Q13. `gradle build` ran a second time with no code changes. What do you see?**
Most tasks show **`UP-TO-DATE`** (inputs/outputs unchanged), so the build finishes much faster. This is incremental build.

**Q14. Your JUnit 5 tests don't run under Gradle, though they pass in the IDE. Why?**
`useJUnitPlatform()` is missing in the `test` task config. Without it, Gradle defaults to JUnit 4 and doesn't discover Jupiter tests.

**Q15. You use `compile("lib:x:1.0")` and get an error on modern Gradle. Why?**
The `compile` configuration was **removed** (deprecated in 4.x, removed in 7.0). Use `implementation` (or `api`).

**Q16. What is the difference between `gradle` and `./gradlew`?**
`gradle` uses the globally installed version. `./gradlew` uses the version pinned in `gradle-wrapper.properties`. In real projects and CI, **always use the wrapper**.

**Q17. In Maven a failing test prevents `package`. Is it the same in Gradle?**
Not guaranteed. Maven runs a fixed order of phases, so `test` always precedes `package`. In Gradle, `jar` does not depend on `test`. `build` triggers both `assemble` (creates the jar) and `check` (runs tests), so the jar **may still be created** even if tests fail, although the overall build is marked FAILED. This is the task-graph model in action.

**Q18. Which is "better", Maven or Gradle?**
Neither is universally better. Gradle: speed and flexibility, Android, big builds. Maven: simplicity, uniform structure, strong enterprise adoption. Choose based on the team/project.

---

## 9. ⚡ Quick Revision

- **Gradle** = fast, flexible build tool; scripts in **Groovy/Kotlin DSL**; official **Android** build tool.
- **Faster because of:** Daemon, incremental builds, build cache, parallel execution. "Easier" is subjective.
- **Languages:** JVM, Android and native (`gradle init` list: Java, Kotlin, Groovy, Scala, C++, Swift). Maven is mainly JVM, not "only Java".
- **Install:** JDK + binary-only zip, `GRADLE_HOME` + `PATH`, verify `gradle -v`. Prefer the **wrapper** (`gradlew`).
- **`gradle init`:** Application / Library / Gradle plugin / Basic → language → project name (no spaces) → single or multi-project → DSL → test framework.
- **Files:** `settings.gradle(.kts)`, `build.gradle(.kts)`, `gradle.properties`, `libs.versions.toml`, `gradlew`.
- **Structure:** same `src/main/java` and `src/test/java` as Maven; output in **`build/`**.
- **Configurations:** `implementation`, `api`, `compileOnly`, `runtimeOnly`, `testImplementation`. `compile` is removed.
- **Commands:** `gradle build`, `clean`, `test`, `run`, `tasks`, `dependencies`, `-x test`.
- **Model:** Maven = fixed phase lifecycle; Gradle = **task DAG**.
- **Uses Maven Central** (`mavenCentral()`), same GAV coordinates.
- **JUnit 5 needs `useJUnitPlatform()`.**
- **Spring Boot works with both**; pick either at start.spring.io.