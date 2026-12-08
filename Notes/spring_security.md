# Spring Security — Part 1: Default Security, Filter Chain, CSRF, SecurityFilterChain, Database Users, BCrypt

---

## 1. Why security? OWASP Top 10

- **OWASP** publishes the **Top 10** most critical web risks, as awareness.
- Examples (2021 list): A01 Broken Access Control, A02 Cryptographic Failures (e.g. plain-text passwords), A03 Injection (SQL injection: you avoided it with `PreparedStatement` in JDBC), A06 Vulnerable and Outdated Components (your dependency-check plugin), A07 Identification and Authentication Failures, A09 Security Logging and Monitoring Failures (see the Logging note).
- Spring Security helps with many of these and shows warnings in logs.
- Real-world: any app with a login, money or personal data must pass a security review. Interviewers ask about OWASP and CSRF.

---

## 2. Authentication vs Authorization, 401 vs 403

| Term | Question | Example |
|---|---|---|
| **Authentication (AuthN)** | Who are you? | Login with username + password |
| **Authorization (AuthZ)** | What are you allowed to do? | Only ADMIN can delete a student |

| Status | Meaning | Typical reason |
|---|---|---|
| **401 Unauthorized** (name is misleading, it means *unauthenticated*) | "I don't know who you are." | No/wrong credentials, missing/expired token |
| **403 Forbidden** | "I know who you are, but you cannot do this." | Wrong role, **missing CSRF token** |

**Spring defaults (addition):**
- With `httpBasic()`: unauthenticated request gets **401** + `WWW-Authenticate: Basic`.
- With `formLogin()`: a browser is **redirected (302)** to `/login`.
- With **no** login method configured: Spring returns **403**. That is what you saw in your raw notes ("HTTP ERROR 403"). It happens because the default entry point is `Http403ForbiddenEntryPoint`.

---

## 3. Default behaviour: just add the starter

```xml
<!-- pom.xml -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

Restart without any other change:
- Every URL needs login. A **form login page** appears (browser). Postman can use **HTTP Basic**.
- Default user is `user`. The password is **generated** and printed in the console:
  ```
  Using generated security password: 545c2b21-41f3-4cc6-94b9-557c5082aba2
  This generated password is for development use only. Your security configuration
  must be updated before running your application in production.
  ```
- A `JSESSIONID` cookie keeps you logged in. A new tab does not ask again.
- `http://localhost:8080/logout` shows a logout page.
- Set your own fixed user for a quick demo (the **password value is a placeholder**, keep real ones out of Git):
  ```properties
  spring.security.user.name=aachal
  spring.security.user.password=${DEMO_PASSWORD}
  ```
- This default security comes from Boot auto-configuration. It backs off when you define your own `SecurityFilterChain` bean.

---

## 4. How a request travels (link to Servlets)

```
Client
  ↓
Servlet container (Tomcat)
  ↓
Servlet filters ... ← Spring Security registers ONE of them:
     DelegatingFilterProxy → FilterChainProxy
          ↓ picks the first matching SecurityFilterChain
          ↓ runs its security filters in order
  ↓
DispatcherServlet (front controller)
  ↓
@RestController (your controller)
```

Why this matters: security runs **before** `DispatcherServlet`. So:
- `@RestControllerAdvice` (global exception handler) **cannot catch exceptions thrown in security filters**. They happen before Spring MVC. *(Exception-propagation weak spot, important in the JWT note.)*
- A servlet `Filter` you wrote in Servlets chat works the same way. A security filter is a servlet filter, just managed by Spring Security.

**Important security filters (addition, ⚠️ approximate order):**

| Filter | Job |
|---|---|
| `SecurityContextHolderFilter` | Loads the `SecurityContext` at start, **clears** it at the end |
| `HeaderWriterFilter` | Adds security headers |
| `CorsFilter` | Handles CORS (only if you enable `cors()`) |
| `CsrfFilter` | Checks the CSRF token on POST/PUT/PATCH/DELETE |
| `LogoutFilter` | Handles `/logout` |
| `UsernamePasswordAuthenticationFilter` | Form login (`POST /login`) |
| `BasicAuthenticationFilter` | HTTP Basic header |
| `AnonymousAuthenticationFilter` | Gives "anonymous" if nobody logged in |
| `ExceptionTranslationFilter` | Turns `AuthenticationException`/`AccessDeniedException` into 401/403/redirect |
| `AuthorizationFilter` | Checks your `authorizeHttpRequests` rules |

To see the real list, turn on debug logs (see the Logging note):
```properties
logging.level.org.springframework.security=DEBUG
```

---

## 5. CSRF (Cross-Site Request Forgery)

**Attack story (addition):**
1. You are logged in to `bank.com`. Your browser holds the `JSESSIONID` cookie.
2. You open `evil.com`. It has a hidden form: `POST bank.com/transfer?to=hacker&amount=1000`.
3. The browser **automatically attaches the bank cookie**. The bank thinks it is you.

**Defence (CSRF token):** the server gives your own page a random token. For every state-changing request, the client must send it back. `evil.com` cannot read your token (same-origin policy), so its fake request fails.

- Checked for: `POST`, `PUT`, `PATCH`, `DELETE`. **Not** checked for `GET`, `HEAD`, `OPTIONS`, `TRACE` (so GET must never change data).
- Default header name: `X-CSRF-TOKEN`. Form field name: `_csrf`.
- Session ID is sent **automatically** by the browser (that's why attack works). CSRF token is sent **manually** (that's why attack fails).

**Get the token in Postman (my notes):**
```java
@GetMapping("/csrf-token")
public CsrfToken getCsrfToken(HttpServletRequest request) {
    return (CsrfToken) request.getAttribute("_csrf");   // set by CsrfFilter
}
// Then in Postman: header  X-CSRF-TOKEN : <token value>
// Without it, POST/PUT/DELETE → 403 Forbidden (Invalid CSRF Token)
// The token belongs to a session, so Postman must send the same JSESSIONID cookie.
```
Expose such an endpoint only for learning.

**What happens if I just disable CSRF?**

| Situation | Disable CSRF? |
|---|---|
| Stateless API, token in `Authorization` header (JWT / Basic), **no auth cookie** | ✅ OK. Browser does not auto-send that header, so the forged request has no credentials. |
| Session / cookie login (form login, JSESSIONID) | ❌ No. Attackers can forge requests. |
| JWT stored in a **cookie** | ❌ CSRF comes back. Keep protection. |

---

## 6. Writing my own `SecurityFilterChain` (step by step)

Your own config class. `@Configuration` = a class that declares beans. `@EnableWebSecurity` = turn on web security. `@Bean` method returns the filter chain. `HttpSecurity` is a **builder** (Core Java builder pattern). The lambdas such as `customizer -> customizer.disable()` are `Consumer`s (functional interface). In Spring Security 6/7, this **lambda style is required**. The old `WebSecurityConfigurerAdapter` and `.and()` chaining are **gone**. ⚠️

**Step 1: empty chain** (no rules, everything open, but default CSRF still on):
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.build();
    }
}
```

**Step 2: CSRF off + everything needs login, but no login method → 403:**
```java
http.csrf(c -> c.disable());
http.authorizeHttpRequests(r -> r.anyRequest().authenticated());
// Result: HTTP ERROR 403 (nobody can log in, default entry point returns 403)
```

**Step 3: form login (browser, session-based):**
```java
http.formLogin(Customizer.withDefaults());   // default login page
```

**Step 4: HTTP Basic (Postman):**
```java
http.httpBasic(Customizer.withDefaults());   // Authorization: Basic base64(user:pass)
```
Basic is only **Base64 encoding**, not encryption. Anyone can decode it. Use **HTTPS** always.

**Step 5: stateless:**
```java
http.sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
// Every request must send credentials again (BCrypt runs every time, so it is slow with Basic)
```

---

## 7. Authentication architecture (the "big picture")

```
Filter (e.g. BasicAuthenticationFilter)
  → creates  Authentication (UNauthenticated)  UsernamePasswordAuthenticationToken(name, password)
  → AuthenticationManager  (implementation: ProviderManager)
      → AuthenticationProvider  (DaoAuthenticationProvider)
           → UserDetailsService.loadUserByUsername(name)  → UserDetails (from DB)
           → PasswordEncoder.matches(rawPassword, storedHash)
      ← returns Authentication (AUTHENTICATED, with authorities)
  → stored in SecurityContext inside SecurityContextHolder
```

| Class | Meaning |
|---|---|
| `Authentication` | Who is the user + are they authenticated. 2-argument constructor = **not** authenticated. 3-argument (with authorities) = **authenticated**. |
| `AuthenticationManager` | The boss. Asks its providers. |
| `AuthenticationProvider` | Knows *one way* to verify (DAO = database user + password). |
| `UserDetailsService` | Loads a user by name. **You write it.** |
| `UserDetails` | User info: username, password, authorities, locked/expired/enabled flags. |
| `PasswordEncoder` | Hashes and checks passwords. |
| `SecurityContextHolder` | Holds the current user. Uses a **ThreadLocal**. |

If the password is wrong, `authenticate()` **throws** `BadCredentialsException`. It never returns `false`.

---

## 8. Database users (JDBC / Spring Data JPA link)

Flow: `/register` saves the user with a **hashed** password. Login loads the user from DB with `UserRepo`.

**Entity (cleaned, with fix):**
```java
@Entity
public class Users {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)   // (addition) DB makes the id
    private Integer id;                                    // Integer, not int
    @Column(unique = true, nullable = false)               // (addition) no duplicate names
    private String name;
    private String pass;                                   // will hold the BCrypt HASH (60 chars)
    // getters/setters
    // toString(): do NOT print pass
}
```

**Repository (Spring Data derived query):**
```java
@Repository
public interface UserRepo extends JpaRepository<Users, Integer> {
    Users findByName(String name);   // SELECT * FROM users WHERE name = ?
}
```

**`UserDetails` wrapper (adapter pattern):**
```java
public class UserPrincipals implements UserDetails {
    private final Users user;
    public UserPrincipals(Users user) { this.user = user; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singleton(new SimpleGrantedAuthority("ROLE_USER")); // ROLE_ prefix (fix)
    }
    @Override public String getPassword() { return user.getPass(); }
    @Override public String getUsername() { return user.getName(); }
    // isAccountNonExpired / isAccountNonLocked / isCredentialsNonExpired / isEnabled:
    // default methods return true (account never locked or expired in this demo)
}
// @Nullable on getPassword() came from your IDE: Spring Framework 7 uses JSpecify null annotations. Fine.
```

**`UserDetailsService`:**
```java
@Service
public class MyUserDetailService implements UserDetailsService {
    private final UserRepo repo;                        // constructor injection (fix)
    public MyUserDetailService(UserRepo repo) { this.repo = repo; }

    @Override
    public UserDetails loadUserByUsername(String name) throws UsernameNotFoundException {
        Users user = repo.findByName(name);
        if (user == null) {
            throw new UsernameNotFoundException("User Not Found");  // do not System.out.println
        }
        return new UserPrincipals(user);
    }
}
```

**Register service and controller:**
```java
@Service
public class UsersService {
    private final UserRepo repo;
    private final PasswordEncoder passwordEncoder;
    // constructor injection ...

    public Users register(Users user) {
        user.setPass(passwordEncoder.encode(user.getPass()));  // HASH before saving
        return repo.save(user);
        // BUG: client can send an existing id → overwrites that user. Use DTO + generated id.
    }
}

@RestController
public class UsersController {
    @PostMapping("/register")
    public Users register(@RequestBody Users user) { return service.register(user); }
    // BUG: response contains the password hash → return a DTO instead.
}
```

**Final `SecurityConfig` of this part (Basic + DB + BCrypt + stateless):**
```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final MyUserDetailService userDetailsService;
    public SecurityConfig(MyUserDetailService uds) { this.userDetailsService = uds; }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);   // cost 12 → about 0.2–0.3 s per hash
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(c -> c.disable())                                   // stateless + header auth
            .authorizeHttpRequests(r -> r
                .requestMatchers("/register").permitAll()             // public
                .anyRequest().authenticated())                        // everything else needs login
            .httpBasic(Customizer.withDefaults())                     // Postman
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authenticationProvider(authenticationProvider())
            .build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider p = new DaoAuthenticationProvider(userDetailsService);
        p.setPasswordEncoder(passwordEncoder());      // before: NoOpPasswordEncoder (plain text, unsafe)
        return p;
    }
}
// (addition) If you expose a UserDetailsService bean and a PasswordEncoder bean,
// Boot builds the DaoAuthenticationProvider for you. The explicit bean is optional.
```

**Test (Postman):**
```
POST /register  {"id":1,"name":"aachal","pass":"..."}   → saved, pass column holds $2a$12$...
GET  /students  Basic Auth aachal / <password>         → 200
GET  /students  no auth                                 → 401 (httpBasic entry point)
```

---

## 9. Hashing vs Encoding vs Encryption

| | Encoding | Encryption | Hashing |
|---|---|---|---|
| Purpose | Change format | Hide data (can get it back) | Make a fingerprint (cannot get it back) |
| Reversible? | Yes, by anyone | Yes, with the **key** | **No** |
| Key needed? | No | Yes | No (BCrypt uses a random salt) |
| Example | Base64 (Basic auth, JWT parts) | AES, RSA | BCrypt, SHA-256 |
| Use for | Sending binary as text | Data you must read later | **Passwords** |

**BCrypt:**
- Output looks like `$2a$12$<22-char salt><31-char hash>` (60 characters). The salt is inside the string.
- A new random **salt** each time, so the same password gives a different hash. Login uses `matches(raw, hash)`, not `equals`.
- The **cost** (12) makes it slow on purpose. This slows brute-force attacks.
- Only the first 72 bytes of the password are used.
- `DelegatingPasswordEncoder` (`PasswordEncoderFactories.createDelegatingPasswordEncoder()`) stores `{bcrypt}...` so you can change the algorithm later. (addition)
- If old users have plain-text passwords in DB and you switch to BCrypt, login fails ("Encoded password does not look like BCrypt"). Re-register or re-hash them.

---

## 10. Thread-safety (🔴 weak spot)

- Filters, controllers, services and `UserDetailsService` are **singletons**. Many request threads use the same object. So **never keep per-request data in a field** (for example a `token` field in a filter). Use **local variables**.
- `SecurityContextHolder` uses a **`ThreadLocal`**: each request thread has its own `SecurityContext`. `SecurityContextHolderFilter` clears it at the end of the request (Tomcat reuses threads).
- If you start your own thread or use `@Async`, the user is **not** copied automatically. Use a security-aware executor (`DelegatingSecurityContextExecutor`) or a different holder strategy. (addition)
- `StudentController.students` (`ArrayList` in a singleton) is **not** thread-safe. `BCryptPasswordEncoder` and your stateless services are fine to share.

---

## 11. CORS (addition, needed for my React app on port 5173)

CORS is a **browser** rule: a page from `localhost:5173` may not call `localhost:8080` unless the server allows it. Before sending `Authorization`/JSON, the browser sends a **preflight `OPTIONS`** request. It carries **no credentials**, so Spring Security would block it. Fix: enable CORS **inside Spring Security**. `@CrossOrigin` alone is not enough when security is on.

```java
http.cors(Customizer.withDefaults());   // uses the CorsConfigurationSource bean below

@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration c = new CorsConfiguration();
    c.setAllowedOrigins(List.of("http://localhost:5173"));       // not "*"
    c.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    c.setAllowedHeaders(List.of("Authorization", "Content-Type"));
    UrlBasedCorsConfigurationSource s = new UrlBasedCorsConfigurationSource();
    s.registerCorsConfiguration("/**", c);
    return s;
}
```
Postman does not enforce CORS. Only browsers do.

---

## 12. Secrets (🔴 weak spot) — fixed `application.properties`

```properties
spring.application.name=SpringSecurity
# no spring.security.user.* (your UserDetailsService is used)

spring.datasource.url=jdbc:mysql://localhost:3306/securitydb
spring.datasource.username=${DB_USER}          # environment variable
spring.datasource.password=${DB_PASSWORD}      # environment variable
spring.jpa.hibernate.ddl-auto=update           # (addition) creates/updates the users table; ⚠️ not for production
```
- Set `DB_USER` and `DB_PASSWORD` in IntelliJ: Run configuration → Environment variables.
- Don't use `root` for an app. Create a limited DB user. (addition)
- The password `mysql2026` was pasted in a chat, so **change it**.
- Add any local file that holds secrets to `.gitignore`.

---

## 13. Troubleshooting (error → cause → fix)

| Error | Cause | Fix |
|---|---|---|
| POST/PUT/DELETE gives 403 | CSRF enabled, no token | Send `X-CSRF-TOKEN`, or disable CSRF for a stateless API |
| 403 on everything, no login page | `authenticated()` but no `formLogin`/`httpBasic` | Add a login method |
| 401 on `/students` | No/wrong Basic credentials | Add Basic Auth in Postman |
| "Encoded password does not look like BCrypt" | Plain-text password in DB, BCrypt encoder in config | Re-register the user |
| Login works with `NoOp` but not after switching | Same as above | Re-hash passwords |
| `hasRole("USER")` always denied | Authority is `"USER"`, role needs `ROLE_USER` | Use `ROLE_USER` |
| Real error hidden behind 401/403 | The container forwards errors to `/error`, and `/error` is also secured | Fix the real error. Check logs. ⚠️ |

---

## 14. Q&A

**Basic**
1. **What is authentication vs authorization?** Authentication proves who you are. Authorization decides what you can do.
2. **401 vs 403?** 401 = not authenticated (no or wrong credentials). 403 = authenticated but not allowed (or CSRF failed). 🔴
3. **What does the security starter give by default?** All URLs secured, form login + Basic, generated password in the console, session cookie, CSRF protection, `/logout`.
4. **What is `SecurityFilterChain`?** A bean that defines which security filters and rules apply to requests.
5. **Why BCrypt?** It is a slow, salted hash made for passwords. It cannot be reversed.

**Intermediate**
6. **Hashing vs encoding vs encryption?** Hash: one-way. Encryption: two-way with a key. Encoding: reversible format change with no secret (Base64). 🔴 Basic auth is only Base64.
7. **What is CSRF and how does a token stop it?** A forged request uses the browser's auto-sent cookie. The token must be added by your own page, and other sites cannot read it.
8. **When can I disable CSRF?** For stateless APIs that authenticate with a header token and have no auth cookie. Never for cookie/session login.
9. **Explain the authentication flow.** Filter → `AuthenticationManager` → `AuthenticationProvider` → `UserDetailsService` + `PasswordEncoder` → authenticated `Authentication` in `SecurityContext`.
10. **What does STATELESS mean?** Spring Security will not create or use a session. Each request must carry its own credentials.
11. **Security filter chain vs servlet filters?** Security runs inside one servlet filter (`FilterChainProxy`) before `DispatcherServlet`. Because of that, `@RestControllerAdvice` cannot handle exceptions from security filters. 🔴

**Tricky / output-based**
12. **I defined `SecurityFilterChain` with `anyRequest().authenticated()` and no login method. What status?** 403 (not 401, not a login page).
13. **`new UsernamePasswordAuthenticationToken(name, pass)` vs the 3-argument version?** 2 args = unauthenticated. 3 args (with authorities) = authenticated.
14. **Is `SecurityContext` thread-safe? Can a filter store the user in a field?** `SecurityContextHolder` is a ThreadLocal, so it is per-thread. A filter is a singleton, so a field would be shared by all requests and is a bug. Use local variables. 🔴
15. **Two users call `/register` with the same `id`. What happens?** `save()` updates the existing row, so the first user is overwritten. Fix: generated id + DTO + unique name. 🔴
16. **A teammate commits `spring.datasource.password=...` to Git. What do you do?** Rotate the password, remove it from the file (use env vars), and clean history if needed. 🔴

---

## 15. Quick Revision

- OWASP Top 10 = list of risks. A01 Broken Access Control.
- Starter alone = login form + generated password + session + CSRF.
- Only one servlet (`DispatcherServlet`). Security filters run before it inside `FilterChainProxy`.
- 401 = not authenticated. 403 = not allowed (or CSRF failed). No login method configured gives 403.
- CSRF: needed for cookie/session. Token in `X-CSRF-TOKEN`. Safe to disable for stateless header-token APIs.
- Own config: `@Configuration` + `@EnableWebSecurity` + `@Bean SecurityFilterChain`, lambda DSL only. Add `throws Exception`.
- Flow: Filter → AuthenticationManager → AuthenticationProvider → UserDetailsService + PasswordEncoder.
- `UserDetailsService` loads. The provider verifies.
- BCrypt: salted, slow, 60 chars, `matches()` not `equals()`. NoOp = plain text = never in real apps.
- `SecurityContextHolder` = ThreadLocal. Filters/beans are singletons, so keep no per-request fields.
- Enable CORS in security for the React app. Use env vars for secrets.
- Weak spots here: secrets, `ArrayList` in singleton, entity returned with hash, session created in stateless app.
- # Spring Security — Part 2: JWT (JSON Web Token) Authentication

(Builds on Part 1. Repeated classes `Users`, `UserRepo`, `UserPrincipals`, `MyUserDetailService`, `StudentController` are the same as in Part 1. Only the new or changed code is shown here.)

---

## 0. Corrections to my raw notes

### (A) Concept corrections

1. **"JWT represents claims *securely*."** A normal JWT is **signed**, not **encrypted**. The payload is only Base64URL-encoded, so **anyone can read it**. Signing proves it was **not changed** and who made it. **Never put passwords or secrets in a JWT.** (Encrypted JWTs exist, JWE, but you are using signed ones, JWS.)
2. **Your notes ask: "what is HS, PS, RS, ES and asymmetric cryptography?"** Answered in section 3.
3. **JWT is not "login".** The *login endpoint* checks the password and then **creates** the JWT. After that, the JWT filter only **verifies the token** on each request. No password is checked again.
4. **Expiry is checked by the parser.** JJWT's `parseSignedClaims` already throws `ExpiredJwtException` for an expired token. So the extra `.after(new Date())` check in `validateToken` never sees an expired token. It is redundant.
5. **The comment "Generate Secret Key"** on `getKey()` is wrong. It does not generate a key. It **decodes** the Base64 secret from properties and builds a key from it.
6. **STATELESS** does not mean "no authentication". It means the server keeps no session. The token carries the proof.

### (B) Bugs and risks in my code

| Where | Problem | Fix |
|---|---|---|
| `JwtFilter` | A bad token (expired, wrong signature, malformed) makes JJWT **throw** (`JwtException`). The filter does not catch it. It runs **before** `ExceptionTranslationFilter`, and `@RestControllerAdvice` cannot see it, so the client gets a **500** or a confusing error. 🔴 exception propagation | `try/catch` inside the filter. On error, do not authenticate and continue the chain. Then the entry point returns 401. (code in section 7) |
| `UsersService.verify` | `authenticate()` **throws** `BadCredentialsException` on a wrong password. So `return "Fail"` is dead code. When it throws in the controller, Spring Security translates it, and with your config I expect **403**. ⚠️ A `"Fail"` with 200 would be the same mistake as the fake "No item" product. 🔴 | Catch it and return **401** with a clear JSON message. Do not return `e.getMessage()` to the client. |
| `SecurityConfig` | No `exceptionHandling`. Without `httpBasic`, a missing or invalid token gives **403**, but it should be **401**. | Add `HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)`. |
| `JwtFilter` | `context.getBean(MyUserDetailService.class)` on every request is the *service locator* pattern. | Constructor injection. ⚠️ If you used it to avoid a circular dependency, check that with the startup error. |
| `JwtFilter` | `SecurityContextHolder.getContext().setAuthentication(...)` changes the *existing* context. | Create a **new empty context**, set auth, then `setContext(...)`. Recommended to avoid races. |
| `JwtFilter` | It is a `@Component` **and** is added in the security chain. Boot also registers `Filter` beans in the servlet chain. `OncePerRequestFilter` stops double work, but the double registration is confusing. | Optional: disable the extra registration with a `FilterRegistrationBean` (`setEnabled(false)`). ⚠️ |
| `JWTService` | Parses the token **three times** (`extractName` twice, `extractClaims`). The expiry is 10 minutes as a magic number. | Parse once. Move the expiry to a property. |
| `application.properties` | `jwt.secret=YOUR_GENERATED_BASE64_SECRET` placeholder is fine, but the real value must **not** be committed. `mysql2026` and `spring.security.user.*` are still there. 🔴 secrets | Use `${JWT_SECRET}`, `${DB_USER}`, `${DB_PASSWORD}`. |
| `HelloController` | `getSession()` still creates a session in a "stateless" app. | Remove session use. |
| `/login` | Takes the `Users` **entity** as body. Returns a plain string token. | `LoginRequest` DTO and `{"token":"..."}`. |
| `pom.xml` | JJWT versions are hard-coded 3 times. | Use one `<jjwt.version>` property. |

### (C) ⚠️ Not verified
- `jjwt-jackson` uses **Jackson 2**, while Boot 4 uses **Jackson 3** by default. Your build works, but if you see Jackson errors later, check `mvn dependency:tree`. Alternatives: `jjwt-gson` or `jjwt-orgjson`.
- 0.12.6 may not be the newest JJWT. Check Maven Central.
- The exact status for a wrong password on `/login` (I expect 403, then fix it to 401).

---

## 1. What is JWT and why use it?

- **JWT** = JSON Web Token. Open standard **RFC 7519**. A compact string to carry **claims** (facts such as "subject = aachal, expires at ...") between two parties.
- Used for **stateless** auth: the server keeps **no session**. The token itself proves the user.
- Real world: REST APIs, mobile apps, React frontends, microservices.

**Session vs JWT**

| | Session (JSESSIONID) | JWT |
|---|---|---|
| Server stores user state? | Yes (in memory/DB) | **No** |
| Sent how? | Cookie (automatic) | `Authorization: Bearer <token>` (manual) |
| CSRF risk | Yes | Not if sent in header |
| Logout / revoke | Easy (delete session) | **Hard** (token is valid until it expires) |
| Scaling many servers | Needs shared session store | Easy |
| Size per request | Small | Bigger |

---

## 2. JWT structure

```
xxxxx.yyyyy.zzzzz   =   HEADER . PAYLOAD . SIGNATURE   (each part Base64URL)
```
- **Header:** `{"alg":"HS256","typ":"JWT"}`.
- **Payload (claims):** `{"sub":"aachal","iat":1700000000,"exp":1700000600}`. Standard claims: `sub` (subject), `iat` (issued at), `exp` (expiry), `iss` (issuer). You can add custom claims like `roles`.
- **Signature:** `HMAC_SHA256(base64(header) + "." + base64(payload), secret)`.
- The server **re-computes** the signature. If someone changed the payload, the signature will not match and the token is rejected.
- Paste a token into jwt.io to read the payload. That shows it is **readable by anyone**.

---

## 3. HS, RS, PS, ES and asymmetric cryptography (answer to my question)

| Prefix | Full name | Type | Key |
|---|---|---|---|
| **HS** (HS256/384/512) | HMAC + SHA-2 | **Symmetric** | **One shared secret** signs and verifies |
| **RS** (RS256...) | RSA PKCS#1 v1.5 + SHA-2 | **Asymmetric** | Private key signs, public key verifies |
| **PS** (PS256...) | RSA-PSS + SHA-2 | Asymmetric | Same as RS but a newer, preferred padding |
| **ES** (ES256...) | ECDSA (elliptic curve) + SHA-2 | Asymmetric | Smaller keys and signatures than RSA |

- The number (256/384/512) is the SHA-2 hash size.
- **Symmetric** = same key on both sides. Simple and fast. Good when **one app** both creates and checks tokens (your project). The secret must stay private.
- **Asymmetric** = key **pair**. The **private** key signs (kept by the auth server). The **public** key verifies (can be shared). Good for microservices and "login with Google" because other services can verify without being able to create tokens.
- HS256 needs a key of **at least 256 bits (32 bytes)**, or JJWT throws `WeakKeyException`. `Keys.hmacShaKeyFor(bytes)` picks HS256/384/512 by key length (32/48/64 bytes).

---

## 4. Request flow

```
1. POST /login {name, pass}  (public)
      → AuthenticationManager checks password (BCrypt)
      → if OK: server creates a JWT (10 minutes) and returns it
2. Client stores the token
3. GET /students   Authorization: Bearer <token>
      → JwtFilter: read header → verify signature + expiry → load user
      → put Authentication in SecurityContext
      → AuthorizationFilter: authenticated? → controller runs
4. Token expires → client must log in again (or use a refresh token)
```

---

## 5. Setup

**pom.xml additions** (use a property for the version):
```xml
<properties>
    <jjwt.version>0.12.6</jjwt.version>   <!-- ⚠️ check the latest -->
</properties>

<dependency><groupId>io.jsonwebtoken</groupId><artifactId>jjwt-api</artifactId>
    <version>${jjwt.version}</version></dependency>
<dependency><groupId>io.jsonwebtoken</groupId><artifactId>jjwt-impl</artifactId>
    <version>${jjwt.version}</version><scope>runtime</scope></dependency>
<dependency><groupId>io.jsonwebtoken</groupId><artifactId>jjwt-jackson</artifactId>
    <version>${jjwt.version}</version><scope>runtime</scope></dependency>
```
- `jjwt-api` = what you code against. `jjwt-impl` and `jjwt-jackson` = engine and JSON, needed only at runtime (like a JDBC driver).

**Generate a secret (do not write it in code):**
```bash
openssl rand -base64 32      # 32 bytes → HS256 OK. Put the result into the JWT_SECRET env variable.
```
```properties
jwt.secret=${JWT_SECRET}
jwt.expiration-ms=600000        # 10 minutes (addition)
```
If this secret leaks, anyone can create valid tokens. Rotate it (all old tokens stop working).

---

## 6. Code (my code, with comments)

**`JWTService`** (singleton with no changing fields, so it is thread-safe 👍):
```java
@Service
public class JWTService {

    @Value("${jwt.secret}")
    private String secretKey;

    public String generateToken(String name) {
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .claims(new HashMap<>())                    // extra claims, e.g. roles (addition)
                .subject(name)                              // "sub"
                .issuedAt(new Date(now))                    // "iat"
                .expiration(new Date(now + 10 * 60 * 1000)) // "exp" = 10 min  (move to property)
                .signWith(getKey())                         // HS256, key length decides algorithm
                .compact();                                 // build the string
    }

    private SecretKey getKey() {                            // decodes, does NOT generate
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String extractName(String token) { return extractClaims(token, Claims::getSubject); }

    public <T> T extractClaims(String token, Function<Claims, T> resolver) {  // Function = functional interface
        return resolver.apply(extractAllClaims(token));
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getKey())            // checks the signature
                .build()
                .parseSignedClaims(token)        // THROWS JwtException if bad/expired
                .getPayload();
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        String username = extractName(token);
        return username.equals(userDetails.getUsername())
                && extractClaims(token, Claims::getExpiration).after(new Date()); // redundant: parser already checks exp
    }
}
```

**`UsersService.verify` + `UsersController.login`:**
```java
public String verify(Users user) {
    Authentication authentication = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(user.getName(), user.getPass()));
    if (authentication.isAuthenticated())
        return service.generateToken(user.getName());
    return "Fail";     // DEAD CODE: a wrong password throws BadCredentialsException, it never returns false
}

@PostMapping("/login")
public String login(@RequestBody Users user) { return service.verify(user); }
```

**`SecurityConfig` differences from Part 1:** no `httpBasic`; JWT filter added; `AuthenticationManager` bean.
```java
.requestMatchers("/register", "/login").permitAll()      // login must be public
.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)  // run my filter early

@Bean
public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
    return config.getAuthenticationManager();             // needed so UsersService can inject it
}
```

**Original `JwtFilter`:** see the fixed version below. The original had no `try/catch` and used `context.getBean`.

---

## 7. Improved version (additions)

**`JwtFilter`** (safe for bad tokens):
```java
@Component
public class JwtFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(JwtFilter.class); // see Logging note
    private final JWTService jwtService;
    private final MyUserDetailService userDetailsService;

    public JwtFilter(JWTService jwtService, MyUserDetailService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            String token = header.substring(7);
            try {
                String username = jwtService.extractName(token);          // may throw
                UserDetails user = userDetailsService.loadUserByUsername(username);
                if (jwtService.validateToken(token, user)) {
                    UsernamePasswordAuthenticationToken auth =
                        new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()); // 3 args = authenticated
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContext ctx = SecurityContextHolder.createEmptyContext(); // new context per request
                    ctx.setAuthentication(auth);
                    SecurityContextHolder.setContext(ctx);
                }
            } catch (JwtException | IllegalArgumentException | UsernameNotFoundException e) {
                log.warn("Invalid JWT: {}", e.getClass().getSimpleName());  // never log the token itself
                SecurityContextHolder.clearContext();
            }
        }
        chain.doFilter(request, response);   // always continue. AuthorizationFilter will answer 401 if needed
    }
}
```
All data is in **local variables**, none in fields (thread-safe 🔴).

**401 instead of 403 for missing/invalid token:**
```java
.exceptionHandling(ex -> ex.authenticationEntryPoint(
        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))   // org.springframework.security.web.authentication
```

**Login with a proper failure:**
```java
@PostMapping("/login")
public ResponseEntity<?> login(@RequestBody LoginRequest req) {   // DTO: name + pass only
    try {
        return ResponseEntity.ok(Map.of("token", service.verify(req)));
    } catch (AuthenticationException e) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                             .body(Map.of("error", "Invalid username or password")); // no e.getMessage()
    }
}
```

**Add roles to the token (addition):**
```java
Map<String,Object> claims = Map.of("roles", List.of("ROLE_USER"));
```
Then read it in the filter. Authorities from the DB are still the safest source.

---

## 8. Test in Postman

```
1. POST /register  {"name":"aachal","pass":"..."}        → 200/201
2. POST /login     {"name":"aachal","pass":"..."}        → token string
3. GET  /students  Authorization: Bearer <token>         → 200 + list
4. GET  /students  (no header)                           → 401 (after the entry-point fix)
5. GET  /students  Bearer <token changed by 1 char>      → 401 (invalid signature)
6. Wait 10 minutes, repeat step 3                        → 401 (expired)
```
Test the failure cases too (steps 4–6). That is exactly the "untested branches" weak spot.

---

## 9. Limits of JWT (interview points)

- **Logout / revoke is hard.** The server keeps no state. Use short expiry (5–15 min) + **refresh token** (long-lived, stored server-side, can be revoked), or a deny-list.
- **Where to store in the browser?** `localStorage` is readable by JavaScript (XSS can steal it). An `HttpOnly` cookie is hidden from JS but brings back CSRF. Choose knowingly.
- **Don't put sensitive data in the payload.**
- **Always use HTTPS.**
- **Algorithm confusion:** always verify with a fixed expected key and algorithm (JJWT's `verifyWith(key)` does this). Never accept `alg: none`.
- **No brute-force protection on `/login`** in this demo. Add rate limiting or lockout. (addition)

---

## 10. Q&A

**Basic**
1. **What is a JWT?** A signed string `header.payload.signature` carrying claims, used for stateless auth (RFC 7519).
2. **Is JWT encrypted?** No (normally). It is signed. The payload is readable. 🔴
3. **Why does `/login` need `permitAll`?** The user has no token yet, so login must be public.
4. **What is the `Authorization` header format?** `Authorization: Bearer <token>`.

**Intermediate**
5. **Session vs JWT?** Session keeps state on the server. JWT keeps none, so it scales easily but is harder to revoke.
6. **HS256 vs RS256?** HS256: one shared secret. RS256: private key signs, public key verifies. Use asymmetric when many services only need to verify.
7. **Why `addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class)`?** The JWT must set the `Authentication` before authorization runs. Placing it early does that.
8. **Why is CSRF usually disabled with JWT?** The token is in a header that the browser does not send automatically, and there is no auth cookie.
9. **How do you log out with JWT?** Delete the token on the client. For real revoke: short expiry + refresh tokens or a deny-list.

**Tricky / output-based**
10. **A user sends an expired token. What happens in my original code?** JJWT throws `ExpiredJwtException` in the filter. It is not caught and `@RestControllerAdvice` does not see it, so the client gets an error page (500) instead of a clean 401. 🔴 Fix: `try/catch` in the filter + entry point.
11. **Wrong password at `/login`. Does `verify` return "Fail"?** No. `authenticate()` throws `BadCredentialsException`, so "Fail" is dead code. 🔴
12. **Can the JWT secret be 10 characters long?** No. HS256 needs ≥32 bytes, or `WeakKeyException`.
13. **Someone edits the payload to change the username. What happens?** The signature no longer matches, so the parser throws and the request is rejected.
14. **Can two requests overwrite each other's `SecurityContext`?** No. It is a ThreadLocal, per request thread. But a filter that keeps the token in a *field* would be shared by all threads. 🔴
15. **My JWT secret is in `application.properties` in Git. What now?** Treat it as leaked: generate a new one, move it to an env variable, rotate. 🔴

---

## 11. Quick Revision

- JWT = `header.payload.signature`. **Signed, not encrypted.** Do not put secrets inside.
- HS = shared secret (≥32 bytes for HS256). RS/PS = RSA key pair. ES = elliptic curve key pair.
- Flow: login → server creates token → client sends `Bearer <token>` → `JwtFilter` verifies → sets `SecurityContext`.
- `parseSignedClaims` throws on bad signature or expiry. **Catch it in the filter.**
- `authenticate()` throws on a wrong password and never returns false.
- Config: CSRF off, STATELESS, `/register` and `/login` public, filter before `UsernamePasswordAuthenticationFilter`, entry point = 401.
- Secrets (`JWT_SECRET`, `DB_PASSWORD`) in environment variables.
- Revocation is hard: short expiry + refresh tokens.
- Weak spots here: exception handling in filters, dead `"Fail"` branch, secrets, state in fields.
- # Spring Security — Part 3: OAuth 2.0 and "Login with Google"

(Written mostly by me, "(addition)", because the raw notes had only a small code sample. You said you have little time, so this is practical and short.)

---

## 0. Corrections to my raw notes

### (A) Concept corrections
1. **OAuth2 is for *authorization* (delegated access), not login by itself.** "Login with Google" is really **OpenID Connect (OIDC)**, a login layer on top of OAuth2. OIDC adds an **ID token** (a JWT) that says who the user is. (Authentication vs authorization 🔴 terminology.)
2. **OAuth2 is a *framework/protocol*** (RFC 6749). It is not a library and not a Spring feature. Spring Security implements the **client** side.
3. **After login, this setup uses a normal session** (`JSESSIONID`), not JWT. It is **not** stateless unless you design it so.
4. A line like `oauth2.client.registration.google.client-secret=` was left at the end of the scope line. It looks like a **paste artifact** (see bugs).

### (B) Bugs and risks in my code

| Where | Problem | Fix |
|---|---|---|
| `application.properties` | `...google.scope=profile,emailoauth2.client.registration.google.client-secret=` is **one line**. The scope would become `profile,emailoauth2...`, so Google would reject it (`invalid_scope`), and the secret key on this line is broken. ⚠️ may be a paste artifact | Put every property on its **own line**. |
| `application.properties` | Client ID and secret placeholders are fine, but real values must **never** be committed. 🔴 secrets | `${GOOGLE_CLIENT_ID}` and `${GOOGLE_CLIENT_SECRET}` environment variables. |
| `HelloController` | Returns only `"Welcome"`. You can't see who logged in. | Inject the user (section 6). |
| `SecurityConfig` | No logout rule, no public pages, no error handling. Fine for a demo. | Add later. |

### (C) ⚠️ Not verified
- Google Cloud Console menus are renamed often (now "Google Auth Platform"). Names below may differ slightly.
- Boot 4 may have **renamed the starter**. Check Spring Initializr for "OAuth2 Client" and copy the artifact name it gives you.
- If `scope` has no `openid`, Spring does a plain OAuth2 login (uses the user-info endpoint). With `openid`, it does OIDC and gives an `OidcUser`. Both work for a demo.
- Whether Spring shows a login page or redirects directly to Google when only one provider is configured.

---

## 1. The idea in simple words

Problem: you do not want to store passwords, and users do not want yet another password.
Solution: let **Google** log the user in, and Google tells your app "this is aachal, email aachal@gmail.com".

**The 4 roles:**

| Role | Example here |
|---|---|
| **Resource Owner** | The user |
| **Client** | Your Spring Boot app |
| **Authorization Server** | Google's login/consent server |
| **Resource Server** | Google's API (profile, email) |

---

## 2. The flow: Authorization Code Flow

```
1. User opens localhost:8080          (not logged in)
2. App redirects browser to Google:   /authorize?client_id=...&redirect_uri=...&scope=profile email
                                       &response_type=code&state=<random>
3. User logs in at Google and gives consent
4. Google redirects back to my app:   /login/oauth2/code/google?code=<one-time code>&state=<same random>
5. My app (server side) calls Google: POST /token  with code + client_id + client_secret
6. Google returns an access token (+ ID token if OIDC)
7. My app calls Google user-info with the access token → name, email, picture
8. Spring creates Authentication (OAuth2AuthenticationToken), saves it in the SESSION
9. User sees the page
```

**Why a code and not the token directly?** The `code` travels through the browser (can be seen). The **token exchange happens server to server**, together with the **client secret**, which the browser never sees.

**Security parts (interview):**
- `state` is a random value that Spring checks on return. It protects against CSRF on the login callback.
- `redirect_uri` must match **exactly** what you registered in Google.
- The `code` is **one-time and short-lived**.
- The client secret stays on the server only. Always use HTTPS in production.
- PKCE adds protection for public clients. ⚠️ Spring handles details.

---

## 3. Steps to set it up

### Part A: Google Cloud Console (one time)
1. Open Google Cloud Console and **create a project**.
2. Open **OAuth consent screen / Google Auth Platform** and set it up: app name, support email, user type **External**. While in "Testing" mode, add your own Gmail as a **test user**.
3. Go to **Credentials → Create credentials → OAuth client ID → Application type: Web application**.
4. Under **Authorized redirect URIs** add exactly:
   ```
   http://localhost:8080/login/oauth2/code/google
   ```
   (`{baseUrl}/login/oauth2/code/{registrationId}` is Spring's default pattern. Here `registrationId` = `google`.)
5. Copy the **Client ID** and **Client secret**. Set them as environment variables `GOOGLE_CLIENT_ID` and `GOOGLE_CLIENT_SECRET`. Do not paste them into Git.

### Part B: Spring Boot project
1. **Dependencies:** Spring Web (`spring-boot-starter-webmvc`), Spring Security, **OAuth2 Client** (⚠️ check the exact artifact name in Initializr for Boot 4).
2. **`application.properties`** (each key on its own line):
   ```properties
   spring.application.name=SpringOAuth2

   spring.security.oauth2.client.registration.google.client-id=${GOOGLE_CLIENT_ID}
   spring.security.oauth2.client.registration.google.client-secret=${GOOGLE_CLIENT_SECRET}
   spring.security.oauth2.client.registration.google.scope=profile,email
   ```
   Google is a **well-known provider**, so Spring already knows its URLs (authorization, token, user-info). You only give ID, secret and scope. For other providers you also must give `provider...` URLs.
3. **`SecurityConfig`:**
   ```java
   @Configuration
   @EnableWebSecurity
   public class SecurityConfig {
       @Bean
       public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
           http
               .authorizeHttpRequests(auth -> auth.anyRequest().authenticated()) // everything needs login
               .oauth2Login(Customizer.withDefaults());                          // turns on "Login with ..."
           return http.build();
       }
   }
   ```
4. **Controller** (improved: shows who logged in):
   ```java
   @RestController
   public class HelloController {
       @GetMapping("/")
       public String greet(@AuthenticationPrincipal OAuth2User user) {
           return "Welcome " + user.getAttribute("name");   // other attributes: email, picture, sub
       }
   }
   ```
5. **Run** (set the 2 environment variables in the IntelliJ run configuration), open `http://localhost:8080`. You are sent to Google, you log in, you come back and see "Welcome <name>".
6. **Logout:** `POST /logout` (CSRF is on, so a form with a token). Logging out of your app does not log you out of Google.

---

## 4. How is this different from my earlier parts?

| | Form/Basic + DB (Part 1) | JWT (Part 2) | OAuth2 login (Part 3) |
|---|---|---|---|
| Who checks the password? | My app | My app | **Google** |
| After login | Session (form) or each request (Basic) | Bearer token, no session | **Session** (by default) |
| I store passwords? | Yes (BCrypt hash) | Yes | **No** |
| Good for | Own users | REST APIs, mobile, SPA | "Login with Google/GitHub" |

You can combine them: log in with Google, then issue **your own JWT** for the API. (addition, a design choice for later.)
Another name to know: **OAuth2 Resource Server** (`oauth2ResourceServer(jwt)`) means your API accepts JWTs issued by an auth server such as Google/Keycloak. ⚠️ Different from `oauth2Login`.

**GitHub variant (addition):** same steps, register an OAuth App at GitHub, `registration.github.client-id/secret`, and scope `read:user,user:email`. Spring knows GitHub as a built-in provider too.

---

## 5. Q&A

**Basic**
1. **What is OAuth2?** A standard that lets a user give an app limited access (or login) through another provider without sharing the password.
2. **Name the 4 roles.** Resource owner, client, authorization server, resource server.
3. **OAuth2 vs OIDC?** OAuth2 = authorization. OIDC = authentication layer on top (adds the ID token). 🔴
4. **What is the redirect URI?** The URL where Google sends the user back with the code. It must match the registered one exactly.

**Intermediate**
5. **Describe the Authorization Code flow.** Redirect to Google → login + consent → code returns to my app → server swaps code for token (with client secret) → fetch user info → session created.
6. **Why not return the token directly in the browser?** It could be seen or stolen. The code exchange happens server to server with the secret.
7. **What does `oauth2Login(Customizer.withDefaults())` do?** Adds the OAuth2 login filters (authorization redirect, callback handling) and builds the session after login.
8. **Where do secrets go?** Environment variables. Never in Git. 🔴

**Tricky**
9. **Google says `redirect_uri_mismatch`. Why?** The URI in Google Console does not match Spring's callback exactly (check the port, `http`/`https`, path `/login/oauth2/code/google`).
10. **Google says `invalid_scope`. Why?** Likely a broken `scope` line (for example, a property merged into the same line, as in my notes). Put each key on its own line.
11. **Is the app stateless after OAuth2 login?** No. It uses an HTTP session unless you change it.
12. **What is `state` for?** A random value that Spring verifies on return, so a forged callback is rejected.

---

## 6. Quick Revision

- OAuth2 = delegated access. OIDC = login on top of it (ID token).
- Roles: owner, client (my app), authorization server, resource server.
- Authorization Code flow: redirect → consent → `code` → server swaps for token → user info → session.
- Redirect URI default: `/login/oauth2/code/{registrationId}`. Must match exactly.
- Config: `oauth2Login(Customizer.withDefaults())` + client-id, client-secret, scope.
- Secrets in environment variables.
- Default result is a session, not JWT.
- Weak spots: secrets, terminology (authN vs authZ), one-property-per-line mistakes.
- # Logging — Log4j 2, SLF4J, Logback and Spring Boot

---

## 0. Corrections to my raw notes

### (A) Concept corrections
1. **"login consent"** → this is **logging** (writing messages about what the app does). It is not login.
2. **"While we have Spring we see info, debug, warn" — that output is from Logback, not Log4j.** Spring Boot's default logging implementation is **Logback**, used through **SLF4J**. Log4j 2 is an alternative you must add on purpose.
3. **"Component-logger"** — the three Log4j building blocks are **Logger**, **Appender**, **Layout**. A Logger is an *object* you ask for in your class. It is not a "component".
4. **Log4j 1.x is dead** (end of life since 2015) and has known security problems. Use **Log4j 2** if you use Log4j. (Package: `org.apache.logging.log4j`.)
5. **Log4j is a library** (Apache), not "a tool to implement logging" in general. SLF4J is the common **facade**; Log4j2 and Logback are **implementations**.

### (B) Bugs and risks in my code (from my earlier chats)
| Where | Problem | Fix |
|---|---|---|
| My earlier code | `System.out.println(e)` and `catch (Exception e)` swallowing errors. 🔴 | `log.error("message", e)` (keeps the stack trace) and rethrow or handle properly |
| `MyUserDetailService` | `System.out.println("User not found")` | `log.warn("Login attempt for unknown user")` (do not log passwords) |
| Any log line | Logging passwords, JWTs, tokens, secrets 🔴 | Never. Log ids, not secrets. |

### (C) ⚠️ Not verified
- The newest Log4j 2 version. Check Maven Central and use the latest 2.x. Old 2.x (2.0-beta9 to 2.14.1) has the critical **Log4Shell** hole (CVE-2021-44228).
- Maven exclusions for switching to Log4j2 in **Boot 4** (starters are now more modular). Check Spring Initializr or the Boot docs.

---

## 1. What is logging and why?

- **Logging** = the app writes messages about what is happening: startup, requests, errors, warnings.
- Why not `System.out.println`? Logging has **levels**, **timestamps**, **thread names**, **files**, **rotation** and can be **switched on/off by config** without changing code.
- Real world: `.log` files (and tools like ELK, Splunk, CloudWatch, Grafana Loki ⚠️) are used to **debug production**, **monitor** and **audit** (who did what). OWASP A09: *Security Logging and Monitoring Failures*.
- Link: in Hibernate you used `show_sql`. In Spring Security you can use `logging.level.org.springframework.security=DEBUG`.

---

## 2. Facade vs implementation (like JDBC)

```
Your code → SLF4J API (facade) → Logback (Spring Boot default)
                               → Log4j 2 (alternative)
```
Same idea as JDBC: your code uses the **JDBC API**, and the **driver** (MySQL) does the work. Here the code uses **SLF4J**, and Logback or Log4j2 does the work. You can change the implementation without touching your code.

---

## 3. Log levels

From lowest to highest: **TRACE < DEBUG < INFO < WARN < ERROR** (Log4j also has FATAL; SLF4J does not).

| Level | Use |
|---|---|
| TRACE | Very detailed flow |
| DEBUG | Developer details (variable values, SQL) |
| INFO | Normal events ("Application started", "Order placed") |
| WARN | Something odd but the app continues ("login failed", "slow query") |
| ERROR | A failure ("could not save order") |

If the level is set to **INFO**, then INFO, WARN, ERROR are printed. TRACE and DEBUG are hidden. Spring Boot's default is **INFO**.

---

## 4. The three Log4j parts

| Part | Meaning | Example |
|---|---|---|
| **Logger** | The object your class uses to create log messages. Named by class/package. Loggers have a **hierarchy**: `com.shop.service` inherits from `com.shop`, which inherits from `root`. | `LogManager.getLogger(MyClass.class)` |
| **Appender** | **Where** the log goes. | Console, File, **RollingFile** (new file by size/date), JDBC (database), Socket, SMTP (email) |
| **Layout** | **How** each line looks (format). | `PatternLayout`, JSON layout, CSV |

Flow: `Logger.info("msg")` → level check → **Appender** → formats with **Layout** → writes.

Common pattern letters (PatternLayout): `%d` date/time, `%t` thread, `%-5level` level, `%logger{36}` logger name (shortened), `%msg` message, `%n` new line.

---

## 4b. Plain Java with Log4j 2 (no Spring)

Dependencies: `log4j-api` and `log4j-core` (same version, latest 2.x ⚠️).
```java
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class App {
    // static final: a Logger is thread-safe and can be shared by all threads (not a mutable field)
    private static final Logger logger = LogManager.getLogger(App.class);

    public static void main(String[] args) {
        logger.info("Application started");
        logger.debug("Debug details");
        logger.warn("Low disk space");
        try {
            int x = 10 / 0;
        } catch (ArithmeticException e) {
            logger.error("Calculation failed", e);   // 2nd argument = exception → stack trace is logged
        }
    }
}
```

**`src/main/resources/log4j2.xml`:**
```xml
<?xml version="1.0" encoding="UTF-8"?>
<Configuration status="WARN">
    <Appenders>
        <!-- Appender 1: console -->
        <Console name="Console" target="SYSTEM_OUT">
            <PatternLayout pattern="%d{yyyy-MM-dd HH:mm:ss} [%t] %-5level %logger{36} - %msg%n"/>
        </Console>

        <!-- Appender 2: file that rolls over at 10 MB, keeps 7 old files -->
        <RollingFile name="File" fileName="logs/app.log"
                     filePattern="logs/app-%d{yyyy-MM-dd}-%i.log.gz">
            <PatternLayout pattern="%d{ISO8601} [%t] %-5level %logger{36} - %msg%n"/>
            <Policies>
                <SizeBasedTriggeringPolicy size="10MB"/>
            </Policies>
            <DefaultRolloverStrategy max="7"/>
        </RollingFile>
    </Appenders>

    <Loggers>
        <Logger name="com.shop" level="debug"/>   <!-- my package: DEBUG and above -->
        <Root level="info">                       <!-- everything else: INFO and above -->
            <AppenderRef ref="Console"/>
            <AppenderRef ref="File"/>
        </Root>
    </Loggers>
</Configuration>
```
Add `logs/` to `.gitignore`. Logs can contain private data.

---

## 5. In Spring Boot (what I will use in my project)

**Default (Logback + SLF4J)**, nothing to add. Use SLF4J in code:
```java
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class ProductService {
    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    public Product getProduct(int id) {
        log.info("Fetching product {}", id);                 // {} = placeholder (no string concatenation)
        Product p = repo.findById(id).orElse(null);
        if (p == null) {
            log.warn("Product {} not found", id);
        }
        return p;
    }
}
```
**With Lombok** (you already know it): `@Slf4j` on the class creates a `log` field for you.

**Settings in `application.properties`:**
```properties
logging.level.root=INFO
logging.level.com.shop=DEBUG                          # my package
logging.level.org.springframework.security=DEBUG      # see the security filter chain
logging.level.org.hibernate.SQL=DEBUG                 # SQL (alternative to show_sql)

logging.file.name=logs/app.log                        # write to a file as well as the console
logging.logback.rollingpolicy.max-file-size=10MB      # rotation
logging.logback.rollingpolicy.max-history=7           # keep 7 days

logging.pattern.console=%d{HH:mm:ss} %-5level %logger{36} - %msg%n
```

**Use Log4j 2 instead of Logback in Boot (optional, ⚠️ check the Boot 4 docs):**
1. Exclude `spring-boot-starter-logging` from your starters.
2. Add `spring-boot-starter-log4j2`.
3. Put `log4j2.xml` (above) in `src/main/resources`.
   For most projects, the default Logback is enough. Interviewers just want you to know *both exist*.

---

## 6. Good practice (interview points)

- **Use placeholders** `log.info("User {} logged in", name)`, not `"User " + name`. The string is built only if the level is on.
- **Log exceptions with the exception object:** `log.error("Save failed", e)`. Never `System.out.println(e)`. 🔴
- **Don't log and rethrow the same exception** at every layer (you get 5 copies of the same stack trace). Log once, where you handle it (for example in `@RestControllerAdvice`).
- **Never log secrets:** passwords, JWTs, API keys, card numbers, personal data. 🔴 (OWASP)
- **Log injection:** user input with line breaks can fake log lines. Don't log raw input blindly. (addition)
- **Choose the right level.** ERROR for real failures only.
- **Keep dependencies updated** (Log4Shell). Your OWASP `dependency-check` plugin finds this kind of problem.
- **Thread-safety:** Loggers are thread-safe, so `private static final Logger` is fine. 🔴
- **MDC** (addition): attach a request id/user id to every log line of one request (stored per thread).
- Don't leave production on DEBUG. It is slow and noisy and may leak data.

---

## 7. Q&A

**Basic**
1. **What is logging?** Recording what an application does (events, warnings, errors) with level, time, thread and place.
2. **Name the log levels.** TRACE, DEBUG, INFO, WARN, ERROR (and FATAL in Log4j).
3. **Three parts of Log4j?** Logger (creates messages), Appender (where to write), Layout (format).
4. **Why not `System.out.println`?** No levels, no files or rotation, no config control, not production-ready.

**Intermediate**
5. **SLF4J vs Logback vs Log4j2?** SLF4J = facade (API). Logback and Log4j2 = implementations. Boot defaults to Logback.
6. **Which logging does Spring Boot use by default?** SLF4J with Logback. 🔴 (my notes said Log4j)
7. **What is a RollingFile appender?** A file appender that starts a new file by size or date and deletes old ones.
8. **How do I see SQL or security logs?** `logging.level.org.hibernate.SQL=DEBUG`, `logging.level.org.springframework.security=DEBUG`.
9. **Why use `{}` placeholders?** Faster (no string building when the level is off) and cleaner.

**Tricky**
10. **Root is INFO, `com.shop` is DEBUG. A `com.shop.Foo` class logs at DEBUG. Printed?** Yes. The more specific logger's level wins.
11. **What is Log4Shell?** A critical vulnerability (CVE-2021-44228) in Log4j 2.0-beta9 to 2.14.1. Attackers could run code through a log message. Fix: upgrade Log4j and update dependencies. 🔴 (outdated components)
12. **`catch (Exception e) { log.error(e.getMessage()); }`. What is wrong?** The stack trace is lost. Use `log.error("msg", e)`. Also think about whether to rethrow. 🔴
13. **Is a `private static final Logger` thread-safe?** Yes. Loggers are designed to be shared across threads.
14. **Why is logging the user's password at DEBUG a bug?** Logs are copied, stored, and read by many people. It leaks secrets. 🔴

---

## 8. Quick Revision

- Logging = leveled, formatted, configurable messages (not `println`).
- Levels: TRACE < DEBUG < INFO < WARN < ERROR. Boot default = INFO.
- Log4j parts: **Logger** (who), **Appender** (where), **Layout** (how).
- SLF4J = facade. Logback (Boot default) and Log4j 2 = implementations. Log4j 1.x is dead.
- Boot config: `logging.level.*`, `logging.file.name`, rolling policy properties.
- Use `{}` placeholders and `log.error("msg", e)`.
- Never log secrets. Don't log and rethrow at every layer.
- Keep Log4j updated (Log4Shell).
- Weak spots: swallowed exceptions, secrets, thread-safety of shared objects (Logger is safe, `ArrayList` is not).