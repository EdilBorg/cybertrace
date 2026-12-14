# CyberTrace Foundation Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Create a runnable Java 21 Swing desktop application with project structure, dependency injection, SQLite database, FlatLaf Dark theme, sidebar navigation, and empty Dashboard/Sites/Analisar Site views.

**Architecture:** Modular monolith (8 modules + app) with Clean Architecture. Core domain has zero dependencies. Application layer contains use cases. Integration, persistence, reporting, security, UI are adapter modules. App module wires everything.

**Tech Stack:** Java 21, Gradle (Kotlin DSL), Swing (FlatLaf Dark), SQLite (JDBC), Flyway, Jackson, SLF4J/Logback, MigLayout, Batik (SVG), Virtual Threads.

**Spec:** 
- `docs/design/system/DESIGN_SYSTEM.md` — Visual tokens, components, layouts
- `docs/design/screens/SCREEN_SPECS.md` — 7 section screen specifications
- `docs/architecture/ARCHITECTURE.md` — Module structure, domain model, dependency wiring

---

## Global Constraints

- Java 21 LTS only — no preview features
- Gradle 8.x with Kotlin DSL
- Swing via FlatLaf Dark theme (no native L&F)
- SQLite embedded — single file, WAL mode
- Flyway for all schema changes
- Virtual Threads (Java 21) for background ops
- All UI strings in Portuguese (PT-PT/PT-BR/EN via ResourceBundle)
- No Docker, no local scanners, no server component
- Uber-JAR output via ShadowJar
- Conventional commits (`feat:`, `fix:`, `test:`, `chore:`)
- No secrets in code or config — KeyStore only
- Minimum window 900x600
- DPI scaling support (100%/125%/150%)

---

## Review Focus

| Input / Failure Mode | Expected Behavior | Owning Task |
|---------------------|-------------------|-------------|
| Missing `~/.cybertrace` directory on first run | App creates directory, runs migrations, starts cleanly | Task 3 |
| Invalid/malformed SQLite file | Clear error dialog, offer to reset/backup | Task 3 |
| FlatLaf theme not loading | Fallback to system L&F, log warning | Task 4 |
| JetBrains Mono font not found | Fallback to Consolas/Monospace, log warning | Task 4 |
| KeyStore master password wrong | Clear error, allow retry, no crash | Task 7 |
| Window resized below 900x600 | Enforce minimum size, prevent resize smaller | Task 5 |
| Rapid sidebar collapse/expand clicks | No layout thrashing, smooth animation | Task 5 |
| Non-EDT UI updates | No Swing threading violations (assert EDT) | Task 5 |

---

## File Structure Map

```
cybertrace/
├── build.gradle.kts                    # Root build
├── settings.gradle.kts                 # Module inclusion
├── gradle.properties                   # Versions, JVM args
├── cybertrace-core/
│   └── src/main/java/com/cybertrace/core/
│       ├── domain/                     # Entities, value objects
│       ├── port/                       # Repository & service interfaces
│       ├── service/                    # Domain services
│       └── exception/                  # Exception hierarchy
├── cybertrace-application/
│   └── src/main/java/com/cybertrace/application/
│       ├── usecase/                    # Use case classes
│       ├── service/                    # Application services (ScanOrchestrator)
│       └── task/                       # ProviderTask
├── cybertrace-integration/
│   └── src/main/java/com/cybertrace/integration/
│       ├── provider/                   # ProviderClient interface, registry
│       ├── vulnradar/                  # VulnRadarClient (stub)
│       ├── shodan/                     # ShodanClient (stub)
│       └── guardr/                     # GuardrClient (stub)
├── cybertrace-persistence/
│   └── src/main/
│       ├── java/com/cybertrace/persistence/
│       │   ├── repository/             # Repository implementations
│       │   ├── SqliteDatabase.java
│       │   └── FlywayConfig.java
│       └── resources/db/migration/
│           └── V1__initial_schema.sql
├── cybertrace-reporting/
│   └── src/main/java/com/cybertrace/reporting/
│       ├── ReportGenerator.java
│       ├── PdfReportGenerator.java (stub)
│       ├── HtmlReportGenerator.java (stub)
│       ├── JsonReportGenerator.java (stub)
│       └── SarifReportGenerator.java (stub)
├── cybertrace-security/
│   └── src/main/java/com/cybertrace/security/
│       ├── TargetValidatorImpl.java
│       ├── ScopeValidatorImpl.java
│       ├── AuthorizationEnforcerImpl.java
│       ├── CredentialManagerImpl.java
│       ├── LogSanitizerImpl.java
│       └── AuditLoggerImpl.java
├── cybertrace-ui/
│   └── src/main/java/com/cybertrace/ui/
│       ├── component/                  # CTButton, CTCard, CTSidebar, etc.
│       ├── theme/                      # CTTheme, CTColors, CTTypography, CTSpacing
│       ├── view/                       # DashboardView, AnalyzeSiteView, SitesView, etc.
│       ├── controller/                 # Controllers for each view
│       ├── model/                      # View models
│       └── main/                       # MainFrame, CyberTraceApp
└── cybertrace-app/
    └── src/main/java/com/cybertrace/app/
        ├── CyberTraceApplication.java
        └── di/Module.java
```

---

### Task 1: Project Scaffold & Gradle Configuration

**Files:**
- Create: `build.gradle.kts` (root)
- Create: `settings.gradle.kts`
- Create: `gradle.properties`
- Create: `cybertrace-core/build.gradle.kts`
- Create: `cybertrace-application/build.gradle.kts`
- Create: `cybertrace-integration/build.gradle.kts`
- Create: `cybertrace-persistence/build.gradle.kts`
- Create: `cybertrace-reporting/build.gradle.kts`
- Create: `cybertrace-security/build.gradle.kts`
- Create: `cybertrace-ui/build.gradle.kts`
- Create: `cybertrace-app/build.gradle.kts`

**Interfaces:**
- Produces: All module build files, dependency graph

- [ ] **Step 1: Write root `build.gradle.kts` with plugins, subprojects, shared config**

```kotlin
// Root build.gradle.kts — key sections
plugins {
    id("java") version "21" apply false
    id("application") apply false
    id("com.github.johnrengelman.shadow") version "8.1.1" apply false
    id("org.flywaydb.flyway") version "10.15.0" apply false
    kotlin("jvm") version "1.9.22" apply false
}

subprojects {
    group = "com.cybertrace"
    version = "1.0.0-SNAPSHOT"
    
    java {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    
    repositories {
        mavenCentral()
    }
    
    dependencies {
        testImplementation(platform("org.junit:junit-bom:5.10.2"))
        testImplementation("org.junit.jupiter:junit-jupiter")
        testImplementation("org.mockito:mockito-junit-jupiter:5.11.0")
        testImplementation("org.assertj:assertj-core:3.24.2")
        testRuntimeOnly("org.junit.jupiter:junit-jupiter-engine")
    }
    
    tasks.withType<Test> {
        useJUnitPlatform()
        systemProperty("java.awt.headless", "true")
    }
}
```

- [ ] **Step 2: Write `settings.gradle.kts` including all modules**

```kotlin
rootProject.name = "cybertrace"
include(
    "cybertrace-core",
    "cybertrace-application", 
    "cybertrace-integration",
    "cybertrace-persistence",
    "cybertrace-reporting",
    "cybertrace-security",
    "cybertrace-ui",
    "cybertrace-app"
)
```

- [ ] **Step 3: Write `gradle.properties` with versions**

```properties
# gradle.properties
javaVersion=21
flatlafVersion=3.4
sqliteJdbcVersion=3.45.1.0
flywayVersion=10.15.0
jacksonVersion=2.15.3
logbackVersion=1.4.11
slf4jVersion=2.0.9
hikaricpVersion=5.0.1
miglayoutVersion=11.4.2
batikVersion=1.16
openhtmltopdfVersion=1.0.10
thymeleafVersion=3.1.2
junitVersion=5.10.2
mockitoVersion=5.11.0
assertjVersion=3.24.2
```

- [ ] **Step 4: Write each module `build.gradle.kts` with correct dependencies**

```kotlin
// cybertrace-core/build.gradle.kts
dependencies {
    api("jakarta.annotation:jakarta.annotation-api:2.1.1")
    api("jakarta.validation:jakarta.validation-api:3.0.2")
}

// cybertrace-application/build.gradle.kts
dependencies {
    implementation(project(":cybertrace-core"))
}

// cybertrace-integration/build.gradle.kts
dependencies {
    implementation(project(":cybertrace-application"))
    implementation("com.fasterxml.jackson.core:jackson-databind:${jacksonVersion}")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:${jacksonVersion}")
    // Java HttpClient is in JDK 11+
}

// cybertrace-persistence/build.gradle.kts
dependencies {
    implementation(project(":cybertrace-application"))
    implementation("org.xerial:sqlite-jdbc:${sqliteJdbcVersion}")
    implementation("org.flywaydb:flyway-core:${flywayVersion}")
    implementation("com.zaxxer:HikariCP:${hikaricpVersion}")
}

// cybertrace-reporting/build.gradle.kts
dependencies {
    implementation(project(":cybertrace-core"))
    implementation("com.openhtmltopdf:openhtmltopdf-core:${openhtmltopdfVersion}")
    implementation("com.openhtmltopdf:openhtmltopdf-pdfbox:${openhtmltopdfVersion}")
    implementation("org.thymeleaf:thymeleaf:${thymeleafVersion}")
    implementation("com.fasterxml.jackson.core:jackson-databind:${jacksonVersion}")
}

// cybertrace-security/build.gradle.kts
dependencies {
    implementation(project(":cybertrace-core"))
    implementation("org.bouncycastle:bcprov-jdk18on:1.76")
    implementation("org.apache.xmlgraphics:batik-transcoder:${batikVersion}")
    implementation("org.apache.xmlgraphics:batik-svggen:${batikVersion}")
}

// cybertrace-ui/build.gradle.kts
dependencies {
    implementation(project(":cybertrace-application"))
    implementation(project(":cybertrace-persistence"))
    implementation("com.formdev:flatlaf:${flatlafVersion}")
    implementation("com.miglayout:miglayout-swing:${miglayoutVersion}")
    implementation("org.apache.xmlgraphics:batik-transcoder:${batikVersion}")
    implementation("org.apache.xmlgraphics:batik-svggen:${batikVersion}")
}

// cybertrace-app/build.gradle.kts
plugins {
    id("application")
    id("com.github.johnrengelman.shadow")
}
dependencies {
    implementation(project(":cybertrace-core"))
    implementation(project(":cybertrace-application"))
    implementation(project(":cybertrace-integration"))
    implementation(project(":cybertrace-persistence"))
    implementation(project(":cybertrace-reporting"))
    implementation(project(":cybertrace-security"))
    implementation(project(":cybertrace-ui"))
}
application { mainClass.set("com.cybertrace.app.CyberTraceApplication") }
tasks.shadowJar {
    archiveClassifier.set("")
    manifest { attributes("Main-Class" to "com.cybertrace.app.CyberTraceApplication") }
    mergeServiceFiles()
}
```

- [ ] **Step 5: Run `./gradlew compileJava` — verify all modules compile**

Run: `./gradlew compileJava`
Expected: BUILD SUCCESSFUL

- [ ] **Step 6: Commit**

```bash
git add build.gradle.kts settings.gradle.kts gradle.properties */build.gradle.kts
git commit -m "chore: project scaffold with 8 modules + app, Gradle Kotlin DSL"
```

---

### Task 2: Core Domain — Entities, Value Objects, Ports, Exceptions

**Files:**
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/domain/Project.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/domain/Asset.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/domain/Authorization.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/domain/Scan.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/domain/ScanResult.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/domain/Finding.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/domain/Evidence.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/domain/HistoryEntry.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/domain/ProviderConfig.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/domain/ScanScope.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/port/ProjectRepository.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/port/AssetRepository.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/port/AuthorizationRepository.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/port/ScanRepository.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/port/FindingRepository.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/port/HistoryRepository.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/port/ProviderRepository.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/port/ReportRepository.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/port/ProviderClient.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/port/CredentialStore.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/port/ScanOrchestrator.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/port/ReportGenerator.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/port/EventPublisher.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/service/TargetValidator.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/service/ScopeValidator.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/service/AuthorizationEnforcer.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/service/FindingCorrelator.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/service/CredentialManager.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/service/LogSanitizer.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/exception/CyberTraceException.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/exception/ValidationException.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/exception/AuthorizationException.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/exception/ProviderException.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/exception/PersistenceException.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/exception/CredentialException.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/exception/ReportException.java`
- Create: `cybertrace-core/src/main/java/com/cybertrace/core/exception/SecurityException.java`

**Interfaces:**
- Produces: All domain types, repository interfaces, service interfaces, exception hierarchy

- [ ] **Step 1: Write entity records with validation in constructors**

```java
// Project.java
public record Project(
    String id,
    String name,
    long createdAt,
    long updatedAt
) {
    public static Project create(String name) {
        long now = System.currentTimeMillis();
        return new Project(UUID.randomUUID().toString(), requireNonBlank(name), now, now);
    }
    public Project withName(String name) {
        return new Project(id, requireNonBlank(name), createdAt, System.currentTimeMillis());
    }
    private static String requireNonBlank(String s) {
        if (s == null || s.isBlank()) throw new ValidationException("Name cannot be blank");
        return s.strip();
    }
}
```

- [ ] **Step 2: Write value objects (ScanScope, ProviderConfig)**

```java
// ScanScope.java
public record ScanScope(
    List<String> allowedPaths,
    List<String> excludedPaths,
    int maxDepth,
    boolean followRedirects,
    int maxRedirects
) {
    public static ScanScope defaultScope() {
        return new ScanScope(List.of("/"), List.of(), 3, true, 10);
    }
    public boolean covers(String path) { /* prefix match allowed, regex match excluded */ }
}

// ProviderConfig.java
public record ProviderConfig(
    String providerId,
    boolean enabled,
    String apiKeyEncrypted, // null if not set
    List<String> defaultScanners,
    int quotaLimit,
    int quotaWindowSeconds
) {}
```

- [ ] **Step 3: Write repository interfaces (ports)**

```java
// ProjectRepository.java
public interface ProjectRepository {
    Project save(Project project);
    Optional<Project> findById(String id);
    List<Project> findAll();
    void deleteById(String id);
}
// ... similar for Asset, Authorization, Scan, Finding, History, Provider, Report
```

- [ ] **Step 4: Write service interfaces (ports)**

```java
// TargetValidator.java
public interface TargetValidator {
    ValidationResult validate(String url);
    record ValidationResult(boolean valid, String errorCode, String errorMessage) {}
}

// AuthorizationEnforcer.java
public interface AuthorizationEnforcer {
    void enforceCanScan(Asset asset, ScanRequest request) throws AuthorizationException;
    record ScanRequest(String targetUrl, boolean activeScan, ScanScope scope) {}
}
```

- [ ] **Step 5: Write exception hierarchy**

```java
// CyberTraceException.java
public class CyberTraceException extends RuntimeException {
    public CyberTraceException(String message) { super(message); }
    public CyberTraceException(String message, Throwable cause) { super(message, cause); }
}

// AuthorizationException.java
public class AuthorizationException extends CyberTraceException {
    public enum Code { NO_AUTHORIZATION, AUTHORIZATION_EXPIRED, OUT_OF_SCOPE, ACTIVE_SCAN_NOT_AUTHORIZED, ACTIVE_SCAN_NOT_CONFIRMED }
    public final Code code;
    public AuthorizationException(Code code, String message) { super(message); this.code = code; }
}
```

- [ ] **Step 6: Run `./gradlew :cybertrace-core:test` — verify compiles**

Run: `./gradlew :cybertrace-core:compileJava`
Expected: BUILD SUCCESSFUL

- [ ] **Step 7: Commit**

```bash
git add cybertrace-core/src/main/java/com/cybertrace/core/
git commit -m "feat(core): domain entities, value objects, ports, exceptions"
```

---

### Task 3: Persistence — SQLite, Flyway, Database Config

**Files:**
- Create: `cybertrace-persistence/src/main/java/com/cybertrace/persistence/SqliteDatabase.java`
- Create: `cybertrace-persistence/src/main/java/com/cybertrace/persistence/FlywayConfig.java`
- Create: `cybertrace-persistence/src/main/resources/db/migration/V1__initial_schema.sql`
- Create: `cybertrace-persistence/src/main/java/com/cybertrace/persistence/repository/SqliteProjectRepository.java`
- Create: `cybertrace-persistence/src/main/java/com/cybertrace/persistence/repository/SqliteAssetRepository.java`
- Create: `cybertrace-persistence/src/main/java/com/cybertrace/persistence/repository/SqliteAuthorizationRepository.java`
- Create: `cybertrace-persistence/src/main/java/com/cybertrace/persistence/repository/SqliteScanRepository.java`
- Create: `cybertrace-persistence/src/main/java/com/cybertrace/persistence/repository/SqliteScanResultRepository.java`
- Create: `cybertrace-persistence/src/main/java/com/cybertrace/persistence/repository/SqliteFindingRepository.java`
- Create: `cybertrace-persistence/src/main/java/com/cybertrace/persistence/repository/SqliteHistoryRepository.java`
- Create: `cybertrace-persistence/src/main/java/com/cybertrace/persistence/repository/SqliteProviderRepository.java`
- Create: `cybertrace-persistence/src/main/java/com/cybertrace/persistence/repository/SqliteReportRepository.java`

**Interfaces:**
- Consumes: Core domain entities, repository interfaces
- Produces: Working SQLite database with migrations, all repository implementations

- [ ] **Step 1: Write `V1__initial_schema.sql`** (from ARCHITECTURE.md §6.1)

- [ ] **Step 2: Write `SqliteDatabase.java` with HikariCP + WAL mode**

```java
// SqliteDatabase.java
public class SqliteDatabase implements AutoCloseable {
    private final HikariDataSource dataSource;
    public SqliteDatabase(String dbPath) {
        File dbFile = new File(dbPath).getAbsoluteFile();
        dbFile.getParentFile().mkdirs();
        String url = "jdbc:sqlite:" + dbFile + "?journal_mode=WAL&busy_timeout=5000";
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl(url);
        config.setMaximumPoolSize(4);
        config.setConnectionTimeout(5000);
        this.dataSource = new HikariDataSource(config);
    }
    public DataSource dataSource() { return dataSource; }
    @Override public void close() { dataSource.close(); }
}
```

- [ ] **Step 3: Write `FlywayConfig.java`**

```java
// FlywayConfig.java
public class FlywayConfig {
    public static void migrate(DataSource dataSource) {
        Flyway.configure()
            .dataSource(dataSource)
            .locations("db/migration")
            .baselineOnMigrate(true)
            .load()
            .migrate();
    }
}
```

- [ ] **Step 4: Write repository implementations using `PreparedStatement` + `ResultSet`**

```java
// SqliteProjectRepository.java
public class SqliteProjectRepository implements ProjectRepository {
    private final DataSource ds;
    public SqliteProjectRepository(DataSource ds) { this.ds = ds; }
    
    @Override public Project save(Project p) {
        String sql = p.id().isEmpty() ? INSERT : UPDATE; // handle both
        try (var conn = ds.getConnection(); var ps = conn.prepareStatement(sql)) {
            // bind params, execute
            return p;
        } catch (SQLException e) { throw new PersistenceException("Save project failed", e); }
    }
    // ... findById, findAll, deleteById
}
```

- [ ] **Step 5: Write integration test for database + migrations**

```java
// SqliteDatabaseTest.java
class SqliteDatabaseTest {
    @Test void migrationsRunCleanly() {
        Path tmp = Files.createTempDirectory("cybertrace-test");
        try (var db = new SqliteDatabase(tmp.resolve("test.db").toString())) {
            FlywayConfig.migrate(db.dataSource());
            // Verify tables exist
            try (var conn = db.dataSource().getConnection();
                 var meta = conn.getMetaData();
                 var rs = meta.getTables(null, null, "%", new String[]{"TABLE"})) {
                Set<String> tables = new HashSet<>();
                while (rs.next()) tables.add(rs.getString("TABLE_NAME"));
                assertTrue(tables.containsAll(Set.of("projects","assets","authorizations","scans","scan_results","findings","evidence","history_entries","provider_configs","app_settings","reports")));
            }
        }
    }
}
```

- [ ] **Step 6: Run `./gradlew :cybertrace-persistence:test`**

Run: `./gradlew :cybertrace-persistence:test`
Expected: All tests PASS

- [ ] **Step 7: Commit**

```bash
git add cybertrace-persistence/
git commit -m "feat(persistence): SQLite, Flyway migrations, all repositories"
```

---

### Task 4: Security Layer — Validators, CredentialManager, LogSanitizer, AuditLogger

**Files:**
- Create: `cybertrace-security/src/main/java/com/cybertrace/security/TargetValidatorImpl.java`
- Create: `cybertrace-security/src/main/java/com/cybertrace/security/ScopeValidatorImpl.java`
- Create: `cybertrace-security/src/main/java/com/cybertrace/security/AuthorizationEnforcerImpl.java`
- Create: `cybertrace-security/src/main/java/com/cybertrace/security/CredentialManagerImpl.java`
- Create: `cybertrace-security/src/main/java/com/cybertrace/security/LogSanitizerImpl.java`
- Create: `cybertrace-security/src/main/java/com/cybertrace/security/AuditLoggerImpl.java`
- Create: `cybertrace-security/src/test/java/com/cybertrace/security/TargetValidatorImplTest.java`
- Create: `cybertrace-security/src/test/java/com/cybertrace/security/CredentialManagerImplTest.java`
- Create: `cybertrace-security/src/test/java/com/cybertrace/security/LogSanitizerImplTest.java`

**Interfaces:**
- Consumes: Core service interfaces, domain exceptions
- Produces: Working security implementations with tests

- [ ] **Step 1: Write `TargetValidatorImpl` with full validation rules**

```java
// TargetValidatorImpl.java
public class TargetValidatorImpl implements TargetValidator {
    private static final Set<String> BLOCKED_RANGES = Set.of(
        "127.0.0.0/8", "10.0.0.0/8", "172.16.0.0/12", "192.168.0.0/16",
        "169.254.0.0/16", "0.0.0.0/8", "224.0.0.0/4", "240.0.0.0/4"
    );
    
    @Override public ValidationResult validate(String url) {
        // 1. Parse URL (URI/URL class)
        // 2. Scheme must be https
        // 3. Host not localhost
        // 4. Resolve DNS → InetAddress
        // 5. Check IP against blocked ranges (IPv4/IPv6)
        // 6. Return ValidationResult
    }
}
```

- [ ] **Step 2: Write `ScopeValidatorImpl`**

```java
// ScopeValidatorImpl.java
public class ScopeValidatorImpl implements ScopeValidator {
    @Override public boolean covers(ScanScope scope, String path) {
        // allowedPaths: prefix match (any matches = allowed)
        // excludedPaths: regex match (any matches = excluded)
        // default: allowed if no allowedPaths specified
    }
}
```

- [ ] **Step 3: Write `AuthorizationEnforcerImpl`**

```java
// AuthorizationEnforcerImpl.java
public class AuthorizationEnforcerImpl implements AuthorizationEnforcer {
    private final AuthorizationRepository authRepo;
    private final TargetValidator targetValidator;
    private final ScopeValidator scopeValidator;
    
    @Override public void enforceCanScan(Asset asset, ScanRequest request) {
        Authorization auth = authRepo.findByAssetId(asset.id())
            .orElseThrow(() -> new AuthorizationException(Code.NO_AUTHORIZATION, "No authorization"));
        if (auth.isExpired()) throw new AuthorizationException(Code.AUTHORIZATION_EXPIRED, "Expired");
        if (!targetValidator.validate(request.targetUrl()).valid()) throw new AuthorizationException(Code.OUT_OF_SCOPE, "Invalid target");
        if (!scopeValidator.covers(auth.scope(), request.targetUrl())) throw new AuthorizationException(Code.OUT_OF_SCOPE, "Out of scope");
        if (request.activeScan() && !auth.activeScanAllowed()) throw new AuthorizationException(Code.ACTIVE_SCAN_NOT_AUTHORIZED, "Active scan not allowed");
        if (request.activeScan() && auth.activeScanConfirmedBy() == null) throw new AuthorizationException(Code.ACTIVE_SCAN_NOT_CONFIRMED, "Active scan not confirmed");
    }
}
```

- [ ] **Step 4: Write `CredentialManagerImpl` with KeyStore (PKCS12)**

```java
// CredentialManagerImpl.java
public class CredentialManagerImpl implements CredentialManager {
    private final KeyStore keyStore;
    private final String keyStorePath;
    private final char[] masterPassword;
    
    public CredentialManagerImpl(String keyStorePath, char[] masterPassword) {
        this.keyStorePath = keyStorePath;
        this.masterPassword = masterPassword.clone();
        this.keyStore = loadOrCreateKeyStore();
    }
    
    @Override public void store(String providerId, String apiKey) {
        // PBKDF2 derive key from masterPassword
        // AES-256-GCM encrypt apiKey
        // Store in KeyStore as SecretKeyEntry with alias "provider:{providerId}"
    }
    
    @Override public String retrieve(String providerId) {
        // Retrieve SecretKeyEntry, decrypt, return plaintext
    }
    
    @Override public void rotateMasterPassword(char[] oldPass, char[] newPass) {
        // Re-encrypt all entries
    }
}
```

- [ ] **Step 5: Write `LogSanitizerImpl`**

```java
// LogSanitizerImpl.java
public class LogSanitizerImpl implements LogSanitizer {
    private static final Pattern[] SENSITIVE_PATTERNS = {
        Pattern.compile("(?i)(authorization|api[_-]?key|token|secret|password|apikey|access_token|refresh_token|client_secret)[\"':\\s]+[^\\s\"']+"),
        Pattern.compile("Bearer\\s+[A-Za-z0-9._-]+"),
        Pattern.compile("X-API-Key:\\s*[^\\s]+")
    };
    
    @Override public String sanitize(String input) {
        String result = input;
        for (Pattern p : SENSITIVE_PATTERNS) {
            result = p.matcher(result).replaceAll(m -> m.group(1) + "=***REDACTED***");
        }
        return result;
    }
}
```

- [ ] **Step 6: Write `AuditLoggerImpl` (append-only, HMAC chain)**

```java
// AuditLoggerImpl.java
public class AuditLoggerImpl implements EventPublisher {
    private final Path logFile;
    private final Mac hmac;
    private byte[] lastHmac = new byte[0];
    
    public AuditLoggerImpl(Path logFile) {
        this.logFile = logFile;
        logFile.getParent().toFile().mkdirs();
        this.hmac = Mac.getInstance("HmacSHA256");
        this.hmac.init(new SecretKeySpec("cybertrace-audit-key".getBytes(), "HmacSHA256"));
    }
    
    @Override public void publish(SecurityEvent event) {
        String json = toJson(event);
        byte[] hmacBytes = hmac.doFinal((lastHmac.length == 0 ? "" : Base64.getEncoder().encodeToString(lastHmac) + json).getBytes());
        lastHmac = hmacBytes;
        String line = json + "|" + Base64.getEncoder().encodeToString(hmacBytes);
        Files.write(logFile, (line + "\n").getBytes(), StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
```

- [ ] **Step 7: Write unit tests for validators, sanitizer, credential manager**

```java
// TargetValidatorImplTest.java
class TargetValidatorImplTest {
    @Test void validHttpsPublicUrl() { assertTrue(validator.validate("https://example.com").valid()); }
    @Test void rejectsHttp() { assertFalse(validator.validate("http://example.com").valid()); }
    @Test void rejectsLocalhost() { assertFalse(validator.validate("https://localhost").valid()); }
    @Test void rejectsPrivateIp() { assertFalse(validator.validate("https://192.168.1.1").valid()); }
    @Test void rejectsLinkLocal() { assertFalse(validator.validate("https://169.254.1.1").valid()); }
}

// CredentialManagerImplTest.java
class CredentialManagerImplTest {
    @Test void storeAndRetrieve() {
        manager.store("vulnradar", "test-key-123");
        assertEquals("test-key-123", manager.retrieve("vulnradar"));
    }
    @Test void rotateMasterPassword() { /* verify re-encryption works */ }
}

// LogSanitizerImplTest.java
class LogSanitizerImplTest {
    @Test void redactsApiKey() { assertTrue(sanitizer.sanitize("key=secret123").contains("***REDACTED***")); }
    @Test void redactsBearerToken() { assertTrue(sanitizer.sanitize("Bearer abc123").contains("***REDACTED***")); }
}
```

- [ ] **Step 8: Run `./gradlew :cybertrace-security:test`**

Run: `./gradlew :cybertrace-security:test`
Expected: All tests PASS

- [ ] **Step 9: Commit**

```bash
git add cybertrace-security/
git commit -m "feat(security): validators, credential manager, log sanitizer, audit logger"
```

---

### Task 5: UI Foundation — Theme, Components, MainFrame, Navigation

**Files:**
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/theme/CTColors.java`
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/theme/CTTypography.java`
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/theme/CTSpacing.java`
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/theme/CTTheme.java`
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/component/CTButton.java`
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/component/CTCard.java`
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/component/CTSidebar.java`
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/component/CTIcon.java`
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/view/DashboardView.java`
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/view/AnalyzeSiteView.java`
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/view/SitesView.java`
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/view/VulnerabilitiesView.java`
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/view/HistoryView.java`
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/view/ReportsView.java`
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/view/SettingsView.java`
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/controller/NavigationController.java`
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/main/MainFrame.java`
- Create: `cybertrace-ui/src/main/resources/messages.properties`
- Create: `cybertrace-ui/src/main/resources/messages_pt_PT.properties`
- Create: `cybertrace-ui/src/main/resources/messages_pt_BR.properties`
- Create: `cybertrace-ui/src/main/resources/icons/` (SVG files)

**Interfaces:**
- Consumes: Application use cases (via controllers)
- Produces: Runnable Swing app with 7-section navigation, design system applied

- [ ] **Step 1: Write `CTColors`, `CTTypography`, `CTSpacing` with all tokens from DESIGN_SYSTEM.md**

```java
// CTColors.java
public final class CTColors {
    public static final Color BG_PRIMARY = decode("#090909");
    public static final Color BG_SIDEBAR = decode("#111111");
    public static final Color BG_CARD = decode("#151515");
    public static final Color BG_SURFACE = decode("#202020");
    public static final Color BORDER_SUBTLE = decode("#303030");
    public static final Color ACCENT_RED = decode("#FF321F");
    public static final Color TEXT_PRIMARY = decode("#EDEDED");
    public static final Color TEXT_SECONDARY = decode("#A5A5A5");
    public static final Color TEXT_MUTED = decode("#6A6A6A");
    public static final Color STATUS_CRITICAL = decode("#FF321F");
    public static final Color STATUS_HIGH = decode("#FF6B35");
    public static final Color STATUS_MEDIUM = decode("#F5A623");
    public static final Color STATUS_LOW = decode("#4A90D9");
    public static final Color STATUS_INFO = decode("#6B7280");
    public static final Color STATUS_SUCCESS = decode("#24B56A");
    public static final Color STATUS_WARNING = decode("#F5A623");
    public static final Color FOCUS_RING = decode("#FF321F");
    private static Color decode(String hex) { return Color.decode(hex); }
}
```

- [ ] **Step 2: Write `CTTheme` — FlatLaf customization**

```java
// CTTheme.java
public class CTTheme {
    public static void install() {
        FlatDarkLaf.setup();
        UIManager.put("Button.arc", 4);
        UIManager.put("TextComponent.arc", 4);
        UIManager.put("Component.arc", 8);
        UIManager.put("Table.rowHeight", 32);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.intercellSpacing", new Dimension(0, 0));
        // ... all tokens from DESIGN_SYSTEM.md
        // Register JetBrains Mono font
        try {
            Font jetBrains = Font.createFont(Font.TRUETYPE_FONT, CTTheme.class.getResourceAsStream("/fonts/JetBrainsMono-Regular.ttf"));
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(jetBrains);
        } catch (Exception e) { /* fallback */ }
    }
}
```

- [ ] **Step 3: Write core components (`CTButton`, `CTCard`, `CTSidebar`, `CTIcon`)**

```java
// CTButton.java — variants: PRIMARY, SECONDARY, GHOST, DANGER
public class CTButton extends JButton {
    public enum Variant { PRIMARY, SECONDARY, GHOST, DANGER }
    public CTButton(String text, Variant variant) { /* apply colors, borders, focus ring */ }
}

// CTCard.java
public class CTCard extends JPanel {
    public CTCard() { setBackground(CTColors.BG_CARD); setBorder(BorderFactory.createLineBorder(CTColors.BORDER_SUBTLE, 1)); setOpaque(true); }
}

// CTSidebar.java — JList-based, collapsible, 240px/64px
public class CTSidebar extends JPanel {
    // Items: icon + text, selection highlight, collapse/expand animation
}

// CTIcon.java — loads SVG via Batik, colorizes at runtime
public class CTIcon {
    public static Icon load(String name, int size, Color color) { /* Batik transcoder */ }
}
```

- [ ] **Step 4: Write 7 empty views extending `JPanel` with MigLayout**

```java
// DashboardView.java
public class DashboardView extends JPanel {
    public DashboardView() {
        setLayout(new MigLayout("fill, insets 24 24 24 24", "[grow]", "[][grow]"));
        add(new JLabel("Dashboard"), "wrap");
        add(new JLabel("Empty state — no data yet"), "center");
    }
}
// ... AnalyzeSiteView, SitesView, VulnerabilitiesView, HistoryView, ReportsView, SettingsView
```

- [ ] **Step 5: Write `NavigationController` + `MainFrame` with CardLayout**

```java
// MainFrame.java
public class MainFrame extends JFrame {
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPane = new JPanel(cardLayout);
    private final CTSidebar sidebar;
    private final NavigationController navController;
    
    public MainFrame(NavigationController navController) {
        this.navController = navController;
        setTitle("CyberTrace");
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        
        sidebar = new CTSidebar(navController::navigateTo);
        add(sidebar, BorderLayout.WEST);
        add(contentPane, BorderLayout.CENTER);
        
        // Register views
        navController.registerView("dashboard", new DashboardView());
        navController.registerView("analyze", new AnalyzeSiteView());
        navController.registerView("sites", new SitesView());
        navController.registerView("vulnerabilities", new VulnerabilitiesView());
        navController.registerView("history", new HistoryView());
        navController.registerView("reports", new ReportsView());
        navController.registerView("settings", new SettingsView());
        
        navController.navigateTo("dashboard");
        setLocationRelativeTo(null);
    }
}
```

- [ ] **Step 6: Write `messages.properties` (EN), `messages_pt_PT.properties`, `messages_pt_BR.properties`**

```properties
# messages.properties
app.title=CyberTrace
nav.dashboard=Dashboard
nav.analyze=Analisar Site
nav.sites=Sites
nav.vulnerabilities=Vulnerabilidades
nav.history=Hist\u00f3rico
nav.reports=Relat\u00f3rios
nav.settings=Configura\u00e7\u00f5es
dashboard.title=Dashboard
dashboard.empty=Nenhum dado dispon\u00edvel
analyze.url.label=URL do Website
analyze.url.placeholder=https://exemplo.com
# ... all UI strings
```

- [ ] **Step 7: Run `./gradlew :cybertrace-ui:compileJava`**

Run: `./gradlew :cybertrace-ui:compileJava`
Expected: BUILD SUCCESSFUL

- [ ] **Step 8: Commit**

```bash
git add cybertrace-ui/
git commit -m "feat(ui): design system, components, main frame, 7-section navigation, i18n"
```

---

### Task 6: Application Bootstrap — DI Module, Main Class

**Files:**
- Create: `cybertrace-app/src/main/java/com/cybertrace/app/di/Module.java`
- Create: `cybertrace-app/src/main/java/com/cybertrace/app/CyberTraceApplication.java`
- Create: `cybertrace-app/src/main/resources/logback.xml`

**Interfaces:**
- Consumes: All module implementations
- Produces: Runnable application entry point with full DI wiring

- [ ] **Step 1: Write `logback.xml`**

```xml
<configuration>
    <property name="LOG_DIR" value="${user.home}/.cybertrace/logs"/>
    <property name="LOG_FILE" value="${LOG_DIR}/cybertrace.log"/>
    <appender name="FILE" class="ch.qos.logback.core.rolling.RollingFileAppender">
        <file>${LOG_FILE}</file>
        <rollingPolicy class="ch.qos.logback.core.rolling.TimeBasedRollingPolicy">
            <fileNamePattern>${LOG_DIR}/cybertrace.%d{yyyy-MM-dd}.log</fileNamePattern>
            <maxHistory>10</maxHistory>
            <totalSizeCap>50MB</totalSizeCap>
        </rollingPolicy>
        <encoder><pattern>%d{yyyy-MM-dd HH:mm:ss.SSS} [%thread] %-5level %logger{36} - %msg%n</pattern></encoder>
    </appender>
    <appender name="CONSOLE" class="ch.qos.logback.core.ConsoleAppender">
        <encoder><pattern>%d{HH:mm:ss.SSS} %-5level %logger{36} - %msg%n</pattern></encoder>
    </appender>
    <root level="INFO">
        <appender-ref ref="FILE"/>
        <appender-ref ref="CONSOLE"/>
    </root>
</configuration>
```

- [ ] **Step 2: Write `Module.java` wiring all dependencies**

```java
// Module.java — key wiring (from ARCHITECTURE.md §10.2)
public class Module {
    // Config
    String dbPath = Paths.get(System.getProperty("user.home"), ".cybertrace", "cybertrace.db").toString();
    String ksPath = Paths.get(System.getProperty("user.home"), ".cybertrace", "credentials.keystore").toString();
    char[] masterPass = promptForMasterPassword(); // Swing dialog
    
    // Core services
    TargetValidator targetValidator = new TargetValidatorImpl();
    ScopeValidator scopeValidator = new ScopeValidatorImpl();
    AuthorizationEnforcer authEnforcer = new AuthorizationEnforcerImpl(targetValidator, scopeValidator);
    FindingCorrelator correlator = new FindingCorrelatorImpl();
    CredentialManager credentialManager = new CredentialManagerImpl(ksPath, masterPass);
    LogSanitizer logSanitizer = new LogSanitizerImpl();
    AuditLogger auditLogger = new AuditLoggerImpl(Paths.get(System.getProperty("user.home"), ".cybertrace", "logs", "security-audit.log"));
    
    // Persistence
    SqliteDatabase db = new SqliteDatabase(dbPath);
    FlywayConfig.migrate(db.dataSource());
    ProjectRepository projectRepo = new SqliteProjectRepository(db.dataSource());
    AssetRepository assetRepo = new SqliteAssetRepository(db.dataSource());
    AuthorizationRepository authRepo = new SqliteAuthorizationRepository(db.dataSource());
    ScanRepository scanRepo = new SqliteScanRepository(db.dataSource());
    ScanResultRepository scanResultRepo = new SqliteScanResultRepository(db.dataSource());
    FindingRepository findingRepo = new SqliteFindingRepository(db.dataSource());
    HistoryRepository historyRepo = new SqliteHistoryRepository(db.dataSource());
    ProviderRepository providerRepo = new SqliteProviderRepository(db.dataSource());
    ReportRepository reportRepo = new SqliteReportRepository(db.dataSource());
    
    // Integration (conditional)
    ProviderRegistry providerRegistry = new ProviderRegistry();
    // providerRegistry.register(new VulnRadarClient()); // DEC-016
    // providerRegistry.register(new ShodanClient());     // DEC-006
    // providerRegistry.register(new GuardrClient());     // DEC-017
    
    // Application
    ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
    ScanOrchestrator scanOrchestrator = new ScanOrchestratorImpl(
        authEnforcer, scanRepo, providerRegistry, scanResultRepo,
        findingRepo, historyRepo, correlator, auditLogger, executor
    );
    
    // Use Cases
    ProjectUseCases projectUC = new ProjectUseCases(projectRepo);
    AssetUseCases assetUC = new AssetUseCases(assetRepo, authRepo);
    AuthorizationUseCases authUC = new AuthorizationUseCases(authRepo);
    ScanUseCases scanUC = new ScanUseCases(scanOrchestrator, scanRepo, assetRepo, authEnforcer);
    FindingUseCases findingUC = new FindingUseCases(findingRepo, scanRepo);
    HistoryUseCases historyUC = new HistoryUseCases(historyRepo);
    ReportUseCases reportUC = new ReportUseCases(reportRepo, findingRepo, assetRepo, projectRepo,
        new PdfReportGenerator(), new HtmlReportGenerator(),
        new JsonReportGenerator(), new SarifReportGenerator());
    SettingsUseCases settingsUC = new SettingsUseCases(providerRepo, credentialManager);
    
    // UI
    NavigationController navController = new NavigationController(
        projectUC, assetUC, authUC, scanUC, findingUC, historyUC, reportUC, settingsUC
    );
    MainFrame mainFrame = new MainFrame(navController);
    
    // Getters for each...
}
```

- [ ] **Step 3: Write `CyberTraceApplication.java`**

```java
// CyberTraceApplication.java
public class CyberTraceApplication {
    public static void main(String[] args) {
        // 1. Initialize logging
        System.setProperty("logback.configurationFile", "logback.xml");
        
        // 2. Install theme + font
        CTTheme.install();
        
        // 3. Show splash screen
        SplashScreen splash = SplashScreen.getSplashScreen();
        if (splash != null) { /* render */ }
        
        // 4. Run on EDT
        SwingUtilities.invokeLater(() -> {
            try {
                Module module = new Module();
                module.mainFrame.setVisible(true);
                
                // 5. Shutdown hook
                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    module.db.close();
                    module.executor.shutdown();
                }));
            } catch (Exception e) {
                LOG.error("Failed to start CyberTrace", e);
                JOptionPane.showMessageDialog(null, "Erro ao iniciar: " + e.getMessage(), "CyberTrace", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
    }
}
```

- [ ] **Step 4: Run `./gradlew :cybertrace-app:shadowJar`**

Run: `./gradlew :cybertrace-app:shadowJar`
Expected: BUILD SUCCESSFUL, JAR at `cybertrace-app/build/libs/cybertrace.jar`

- [ ] **Step 5: Run the JAR — verify app starts, shows main window, navigation works**

Run: `java -jar cybertrace-app/build/libs/cybertrace.jar`
Expected: Window opens (900x600 min), sidebar with 7 items, clicking navigates, theme dark premium

- [ ] **Step 6: Commit**

```bash
git add cybertrace-app/
git commit -m "feat(app): DI module, main class, bootstrap, runnable Uber-JAR"
```

---

### Task 7: Application Use Cases — Project, Asset, Authorization Stubs

**Files:**
- Create: `cybertrace-application/src/main/java/com/cybertrace/application/usecase/ProjectUseCases.java`
- Create: `cybertrace-application/src/main/java/com/cybertrace/application/usecase/AssetUseCases.java`
- Create: `cybertrace-application/src/main/java/com/cybertrace/application/usecase/AuthorizationUseCases.java`
- Create: `cybertrace-application/src/main/java/com/cybertrace/application/usecase/ScanUseCases.java` (stub)
- Create: `cybertrace-application/src/main/java/com/cybertrace/application/usecase/FindingUseCases.java` (stub)
- Create: `cybertrace-application/src/main/java/com/cybertrace/application/usecase/HistoryUseCases.java` (stub)
- Create: `cybertrace-application/src/main/java/com/cybertrace/application/usecase/ReportUseCases.java` (stub)
- Create: `cybertrace-application/src/main/java/com/cybertrace/application/usecase/SettingsUseCases.java` (stub)
- Create: `cybertrace-application/src/test/java/com/cybertrace/application/usecase/ProjectUseCasesTest.java`
- Create: `cybertrace-application/src/test/java/com/cybertrace/application/usecase/AssetUseCasesTest.java`

**Interfaces:**
- Consumes: Core repositories, domain entities
- Produces: Working use cases for Project, Asset, Authorization

- [ ] **Step 1: Write `ProjectUseCases`**

```java
// ProjectUseCases.java
public class ProjectUseCases {
    private final ProjectRepository repo;
    public ProjectUseCases(ProjectRepository repo) { this.repo = repo; }
    
    public Project create(String name) { return repo.save(Project.create(name)); }
    public Optional<Project> get(String id) { return repo.findById(id); }
    public List<Project> list() { return repo.findAll(); }
    public Project update(String id, String name) {
        return repo.findById(id).map(p -> repo.save(p.withName(name)))
            .orElseThrow(() -> new ValidationException("Project not found"));
    }
    public void delete(String id) { repo.deleteById(id); }
}
```

- [ ] **Step 2: Write `AssetUseCases` + `AuthorizationUseCases`**

```java
// AssetUseCases.java
public class AssetUseCases {
    private final AssetRepository assetRepo;
    private final AuthorizationRepository authRepo;
    // registerAsset, getAsset, listAssets, updateAsset, deleteAsset
}

// AuthorizationUseCases.java
public class AuthorizationUseCases {
    private final AuthorizationRepository repo;
    // createAuthorization, getAuthorization, updateAuthorization, confirmActiveScan
}
```

- [ ] **Step 3: Write stubs for remaining use cases**

```java
// ScanUseCases.java — stub returning CompletableFuture
public class ScanUseCases {
    private final ScanOrchestrator orchestrator;
    // startScan, cancelScan, getScanStatus, getScanResults, listScans
}
```

- [ ] **Step 4: Write integration tests with real repositories (Testcontainers or temp SQLite)**

```java
// ProjectUseCasesTest.java
class ProjectUseCasesTest {
    SqliteDatabase db;
    ProjectUseCases uc;
    
    @BeforeEach void setup() {
        db = new SqliteDatabase(Files.createTempFile("test", ".db").toString());
        FlywayConfig.migrate(db.dataSource());
        uc = new ProjectUseCases(new SqliteProjectRepository(db.dataSource()));
    }
    
    @Test void createAndList() {
        Project p = uc.create("Test Project");
        assertEquals(1, uc.list().size());
        assertEquals("Test Project", uc.get(p.id()).get().name());
    }
}
```

- [ ] **Step 5: Run `./gradlew :cybertrace-application:test`**

Run: `./gradlew :cybertrace-application:test`
Expected: All tests PASS

- [ ] **Step 6: Commit**

```bash
git add cybertrace-application/
git commit -m "feat(application): project/asset/authorization use cases, stubs for others"
```

---

### Task 8: Scan Orchestrator Stub + Provider Registry

**Files:**
- Create: `cybertrace-application/src/main/java/com/cybertrace/application/service/ScanOrchestratorImpl.java`
- Create: `cybertrace-application/src/main/java/com/cybertrace/application/task/ProviderTask.java`
- Create: `cybertrace-integration/src/main/java/com/cybertrace/integration/provider/ProviderRegistry.java`
- Create: `cybertrace-integration/src/main/java/com/cybertrace/integration/vulnradar/VulnRadarClient.java` (stub)
- Create: `cybertrace-integration/src/main/java/com/cybertrace/integration/shodan/ShodanClient.java` (stub)
- Create: `cybertrace-integration/src/main/java/com/cybertrace/integration/guardr/GuardrClient.java` (stub)

**Interfaces:**
- Consumes: Application services, provider interfaces
- Produces: Working scan orchestration flow (with mocked providers)

- [ ] **Step 1: Write `ProviderRegistry`**

```java
// ProviderRegistry.java
public class ProviderRegistry {
    private final Map<String, ProviderClient> clients = new ConcurrentHashMap<>();
    public void register(ProviderClient client) { clients.put(client.providerId(), client); }
    public Optional<ProviderClient> get(String id) { return Optional.ofNullable(clients.get(id)); }
    public List<ProviderClient> getAllEnabled(ProviderRepository repo) { /* filter by enabled config */ }
}
```

- [ ] **Step 2: Write provider client stubs (implement interface, return mock data)**

```java
// VulnRadarClient.java (stub)
public class VulnRadarClient implements ProviderClient {
    @Override public String providerId() { return "vulnradar"; }
    @Override public String providerName() { return "VulnRadar"; }
    @Override public boolean isConfigured(ProviderConfig c) { return c.apiKeyEncrypted() != null; }
    @Override public CompletableFuture<ProviderTestResult> testConnection(ProviderConfig c) {
        return CompletableFuture.completedFuture(new ProviderTestResult(true, "OK", 25));
    }
    @Override public CompletableFuture<ProviderScanResult> startScan(ProviderConfig c, String url, ScanScope scope, ScanProfile profile) {
        return CompletableFuture.completedFuture(new ProviderScanResult("mock-scan-1", ScanStatus.COMPLETED, List.of(), null, Duration.ofSeconds(2)));
    }
    // ... pollStatus, getResult, cancelScan
}
```

- [ ] **Step 3: Write `ScanOrchestratorImpl` with full flow (validation → tasks → collect → correlate → persist)**

```java
// ScanOrchestratorImpl.java
public class ScanOrchestratorImpl implements ScanOrchestrator {
    // Fields: authEnforcer, scanRepo, providerRegistry, scanResultRepo, findingRepo, historyRepo, correlator, auditLogger, executor
    
    @Override public CompletableFuture<Scan> startScan(String assetId, List<String> providerIds, ScanProfile profile, ScanTrigger trigger) {
        return CompletableFuture.supplyAsync(() -> {
            // 1. Load asset + authorization
            // 2. authEnforcer.enforceCanScan(...)
            // 3. Create Scan (PENDING)
            // 4. For each provider: submit ProviderTask
            // 5. Collect futures, wait for all
            // 6. Normalize findings, correlate
            // 7. Update Scan status
            // 8. auditLogger.publish(SCAN_COMPLETED)
            return scan;
        }, executor);
    }
}
```

- [ ] **Step 4: Write `ProviderTask`**

```java
// ProviderTask.java
public class ProviderTask implements Callable<ProviderResult> {
    private final Scan scan;
    private final ProviderConfig config;
    private final ScanScope scope;
    private final ProviderClient client;
    private final ScanRepository scanRepo;
    private final HistoryRepository historyRepo;
    private final LogSanitizer sanitizer;
    
    @Override public ProviderResult call() {
        // 1. Update ScanResult → RUNNING
        // 2. client.startScan() → providerScanId
        // 3. Poll status until COMPLETED/FAILED/QUOTA_EXCEEDED
        // 4. Get result, sanitize request/response for history
        // 5. Save HistoryEntry per request/response
        // 6. Save ScanResult with findings
        // 7. Return ProviderResult
    }
}
```

- [ ] **Step 6: Run `./gradlew :cybertrace-application:test :cybertrace-integration:test`**

Run: `./gradlew :cybertrace-application:test :cybertrace-integration:test`
Expected: All tests PASS

- [ ] **Step 7: Commit**

```bash
git add cybertrace-application/src/main/java/com/cybertrace/application/service/ cybertrace-application/src/main/java/com/cybertrace/application/task/ cybertrace-integration/
git commit -m "feat(application+integration): scan orchestrator, provider registry, stub clients"
```

---

### Task 9: Reporting Stubs + Settings Use Cases

**Files:**
- Create: `cybertrace-reporting/src/main/java/com/cybertrace/reporting/PdfReportGenerator.java` (stub)
- Create: `cybertrace-reporting/src/main/java/com/cybertrace/reporting/HtmlReportGenerator.java` (stub)
- Create: `cybertrace-reporting/src/main/java/com/cybertrace/reporting/JsonReportGenerator.java` (stub)
- Create: `cybertrace-reporting/src/main/java/com/cybertrace/reporting/SarifReportGenerator.java` (stub)
- Create: `cybertrace-application/src/main/java/com/cybertrace/application/usecase/ReportUseCases.java` (stub)
- Create: `cybertrace-application/src/main/java/com/cybertrace/application/usecase/SettingsUseCases.java`

**Interfaces:**
- Consumes: Core repositories, domain entities
- Produces: Report generation stubs, settings management

- [ ] **Step 1: Write report generator stubs**

```java
// JsonReportGenerator.java
public class JsonReportGenerator implements ReportGenerator {
    @Override public ReportFormat format() { return ReportFormat.JSON; }
    @Override public CompletableFuture<ReportResult> generate(ReportScope scope, ReportOptions options) {
        return CompletableFuture.supplyAsync(() -> {
            // Serialize findings to JSON
            Path file = Files.createTempFile("report-", ".json");
            Files.writeString(file, objectMapper.writeValueAsString(data));
            return new ReportResult(UUID.randomUUID().toString(), file, Files.size(file), Instant.now());
        });
    }
}
```

- [ ] **Step 2: Write `SettingsUseCases`**

```java
// SettingsUseCases.java
public class SettingsUseCases {
    private final ProviderRepository providerRepo;
    private final CredentialManager credentialManager;
    
    public ProviderConfig getProviderConfig(String providerId) { ... }
    public void updateProviderConfig(String providerId, ProviderConfig config) {
        if (config.apiKeyEncrypted() != null) {
            // decrypt old, encrypt new via credentialManager
        }
        providerRepo.save(config);
    }
    public CompletableFuture<ProviderTestResult> testProviderConnection(String providerId) { ... }
    public AppSettings getAppSettings() { ... }
    public void updateAppSettings(AppSettings settings) { ... }
}
```

- [ ] **Step 3: Run `./gradlew :cybertrace-reporting:compileJava :cybertrace-application:test`**

Run: `./gradlew :cybertrace-reporting:compileJava :cybertrace-application:test`
Expected: BUILD SUCCESSFUL

- [ ] **Step 4: Commit**

```bash
git add cybertrace-reporting/ cybertrace-application/src/main/java/com/cybertrace/application/usecase/SettingsUseCases.java cybertrace-application/src/main/java/com/cybertrace/application/usecase/ReportUseCases.java
git commit -m "feat(reporting+application): report generator stubs, settings use cases"
```

---

### Task 10: Wire UI Controllers to Use Cases

**Files:**
- Modify: `cybertrace-ui/src/main/java/com/cybertrace/ui/controller/NavigationController.java`
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/controller/DashboardController.java`
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/controller/SitesController.java`
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/controller/AnalyzeSiteController.java`
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/model/DashboardModel.java`
- Create: `cybertrace-ui/src/main/java/com/cybertrace/ui/model/SiteTableModel.java`

**Interfaces:**
- Consumes: Application use cases
- Produces: UI controllers that call use cases and update view models

- [ ] **Step 1: Write `NavigationController` with all use cases injected**

```java
// NavigationController.java
public class NavigationController {
    private final ProjectUseCases projectUC;
    private final AssetUseCases assetUC;
    private final AuthorizationUseCases authUC;
    private final ScanUseCases scanUC;
    private final FindingUseCases findingUC;
    private final HistoryUseCases historyUC;
    private final ReportUseCases reportUC;
    private final SettingsUseCases settingsUC;
    private final MainFrame mainFrame;
    
    public void navigateTo(String section) {
        mainFrame.showView(section);
        // Load data for section
        switch (section) {
            case "dashboard" -> dashboardController.load();
            case "sites" -> sitesController.load();
            // ...
        }
    }
}
```

- [ ] **Step 2: Write `DashboardController` + `DashboardModel`**

```java
// DashboardModel.java
public class DashboardModel {
    public int totalProjects = 0;
    public int totalAssets = 0;
    public int totalScans = 0;
    public int vulnCritical = 0;
    public int vulnHigh = 0;
    public int vulnMedium = 0;
    public int vulnLow = 0;
    public List<ActivityItem> recentActivity = List.of();
    public List<ProviderStatus> providerStatus = List.of();
}

// DashboardController.java
public class DashboardController {
    private final DashboardView view;
    private final DashboardModel model = new DashboardModel();
    private final ProjectUseCases projectUC;
    private final AssetUseCases assetUC;
    private final ScanUseCases scanUC;
    private final FindingUseCases findingUC;
    private final SettingsUseCases settingsUC;
    
    public void load() {
        CompletableFuture.runAsync(() -> {
            model.totalProjects = projectUC.list().size();
            model.totalAssets = assetUC.listAssets(null).size();
            // ... load other stats
            SwingUtilities.invokeLater(() -> view.update(model));
        });
    }
}
```

- [ ] **Step 3: Write `SitesController` + `SiteTableModel` with CRUD actions**

```java
// SiteTableModel.java extends AbstractTableModel
// Columns: Select, Domain, URL, Last Scan, Auth Status, Scans, Vulns, Actions

// SitesController.java
// load() → assetUC.listAssets → update table model
// onAdd() → show dialog → assetUC.registerAsset → reload
// onEdit() → show dialog → assetUC.updateAsset → reload
// onDelete() → confirm → assetUC.deleteAsset → reload
// onAnalyze() → navigateTo("analyze") with asset pre-selected
```

- [ ] **Step 4: Run `./gradlew :cybertrace-ui:compileJava` and test app**

Run: `./gradlew :cybertrace-ui:compileJava && java -jar cybertrace-app/build/libs/cybertrace.jar`
Expected: App starts, Dashboard loads real counts (0 initially), Sites CRUD works (add/edit/delete), navigation smooth

- [ ] **Step 5: Commit**

```bash
git add cybertrace-ui/src/main/java/com/cybertrace/ui/controller/ cybertrace-ui/src/main/java/com/cybertrace/ui/model/
git commit -m "feat(ui): controllers wired to use cases, dashboard + sites functional"
```

---

### Task 11: End-to-End Verification & Polish

**Files:**
- Modify: Various (fixes from testing)

**Interfaces:**
- Consumes: Complete foundation
- Produces: Verified runnable application meeting all acceptance criteria

- [ ] **Step 1: Run full build + test suite**

Run: `./gradlew clean test shadowJar`
Expected: All tests PASS, Uber-JAR created

- [ ] **Step 2: Manual verification checklist**

```bash
# Run app
java -jar cybertrace-app/build/libs/cybertrace.jar

# Verify:
□ App starts without errors
□ Window opens at ≥900x600, dark theme applied
□ Sidebar shows 7 sections with icons
□ Clicking each section navigates correctly
□ Dashboard shows stats (0 initially)
□ Sites: Add website → appears in table → Edit works → Delete works
□ Analisar Site: Form validates URL (HTTPS, DNS, no private IPs)
□ Vulnerabilidades, Histórico, Relatórios, Configurações: Empty states shown
□ Keyboard: Tab navigation, Ctrl+1..7 for sections, Escape closes dialogs
□ Window resize: Minimum enforced, sidebar collapses at <1000px
□ Portuguese strings: All UI text in PT-PT (messages_pt_PT.properties)
□ No hardcoded colors/fonts in UI — all via CTColors/CTTypography
□ Logs written to ~/.cybertrace/logs/cybertrace.log
□ DB created at ~/.cybertrace/cybertrace.db with all tables
□ KeyStore created at ~/.cybertrace/credentials.keystore
□ Security audit log at ~/.cybertrace/logs/security-audit.log
```

- [ ] **Step 3: Fix any issues found**

- [ ] **Step 4: Final commit**

```bash
git add -A
git commit -m "feat: foundation complete — runnable CyberTrace MVP with 7-section navigation, Sites CRUD, dark theme, SQLite, security layer"
git tag v0.1.0-foundation
```

---

## Definition of Done (Foundation)

- [ ] All 8 modules + app compile
- [ ] All unit/integration tests pass (`./gradlew test`)
- [ ] Uber-JAR builds (`./gradlew shadowJar`)
- [ ] Application starts and shows main window
- [ ] 7-section sidebar navigation works
- [ ] Dashboard displays (empty state with real DB counts)
- [ ] Sites CRUD functional (add/edit/delete/list)
- [ ] Analisar Site form validates URL + authorization
- [ ] Other 4 sections show proper empty states
- [ ] Dark premium theme applied (FlatLaf + CTColors)
- [ ] Portuguese strings externalized (PT-PT/PT-BR/EN)
- [ ] SQLite + Flyway migrations work
- [ ] KeyStore credential storage works
- [ ] Security validators reject localhost/private IPs
- [ ] Log sanitization redacts sensitive fields
- [ ] Audit log append-only with HMAC
- [ ] Minimum window size enforced (900x600)
- [ ] Keyboard navigation complete
- [ ] No secrets in code, config, or logs
- [ ] Clean git history with conventional commits