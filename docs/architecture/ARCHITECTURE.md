# CyberTrace — Architecture Document

> **Status**: Approved for implementation  
> **Version**: 1.0  
> **Date**: 2026-12-14

---

## 1. Architectural Style

**Pattern**: Modular Monolith with Clean Architecture layers  
**Deployment**: Single Uber-JAR (Java 17)  
**UI Framework**: Swing (FlatLaf Dark theme)  
**Database**: SQLite (embedded, single file)  
**Concurrency**: Platform Threads (ExecutorService) for background operations

---

## 2. Module Structure

```
cybertrace/
├── cybertrace-core/           # Domain models, rules, ports
├── cybertrace-application/    # Use cases, orchestration
├── cybertrace-integration/    # Provider adapters (VulnRadar, Shodan, Guardr)
├── cybertrace-persistence/    # SQLite, Flyway, repositories
├── cybertrace-reporting/      # Report generation (PDF, HTML, JSON, SARIF)
├── cybertrace-security/       # Validation, sanitization, credentials
├── cybertrace-ui/             # Swing components, views, controllers
└── cybertrace-app/            # Main class, DI wiring, lifecycle
```

### Dependency Direction (Enforced)

```
cybertrace-app
    ↓
cybertrace-ui → cybertrace-application → cybertrace-core
    ↓              ↓                      ↑
cybertrace-integration ←─────────────────┘
    ↓
cybertrace-persistence ←──────────────── cybertrace-core
    ↓
cybertrace-reporting ←────────────────── cybertrace-core
    ↓
cybertrace-security ←─────────────────── cybertrace-core
```

**Rules**:
- `core` has **zero dependencies** on other modules
- `application` depends only on `core`
- `integration`, `persistence`, `reporting`, `security`, `ui` depend on `core` + `application`
- `app` wires everything together

---

## 3. Core Domain Model

### 3.1 Entities (cybertrace-core)

```java
// cybertrace-core/src/main/java/com/cybertrace/core/domain/

Project         // Aggregate root: id, name, createdAt, updatedAt
Asset           // Aggregate root: id, projectId, type(DOMAIN|URL|IP), value, displayName, createdAt
Authorization   // Entity: id, assetId, authorizedBy, type, reference, evidencePath, scope, confirmedAt, expiresAt, activeScanAllowed, activeScanConfirmedAt, activeScanConfirmedBy
Scan            // Aggregate root: id, assetId, status, startedAt, completedAt, providersRequested, trigger
ScanResult      // Entity: id, scanId, provider, providerScanId, status, startedAt, completedAt, findingsJson, error
Finding         // Entity: id, scanResultId, providerFindingId, title, description, severity, confidence, category, cweId, cvssVector, status, firstSeen, lastSeen, correlatedFindingId
Evidence        // Entity: id, findingId, type, content, description
HistoryEntry    // Entity: id, scanId, provider, method, endpoint, statusCode, durationMs, requestSanitized, responseSanitized, error
ProviderConfig  // Value Object: providerId, enabled, apiKeyEncrypted, defaultScanners, quotaLimit, quotaWindow
ScanScope       // Value Object: allowedPaths, excludedPaths, maxDepth, followRedirects, maxRedirects
```

### 3.2 Ports (Interfaces - cybertrace-core)

```java
// cybertrace-core/src/main/java/com/cybertrace/core/port/

ProjectRepository
AssetRepository
AuthorizationRepository
ScanRepository
FindingRepository
HistoryRepository
ProviderRepository
ReportRepository

ProviderClient          // Port for external providers
CredentialStore         // Port for secure credential storage
ScanOrchestrator        // Port for scan coordination
ReportGenerator         // Port for report generation
EventPublisher          // Port for domain events (audit log)
```

### 3.3 Domain Services (cybertrace-core)

```java
// cybertrace-core/src/main/java/com/cybertrace/core/service/

TargetValidator         // URL validation, DNS, IP blocking, DNS rebinding protection
ScopeValidator          // Scope coverage checking
AuthorizationEnforcer   // Scan authorization gates
FindingCorrelator       // Cross-provider finding deduplication
CredentialManager       // KeyStore operations (encrypt/decrypt/rotate)
LogSanitizer            // HTTP body sanitization
```

---

## 4. Application Layer (cybertrace-application)

### 4.1 Use Cases

```java
// cybertrace-application/src/main/java/com/cybertrace/application/usecase/

ProjectUseCases
  - createProject(name)
  - getProject(id)
  - listProjects()
  - updateProject(id, name)
  - deleteProject(id)

AssetUseCases
  - registerAsset(projectId, type, value, displayName)
  - getAsset(id)
  - listAssets(projectId, filter)
  - updateAsset(id, displayName, scope)
  - deleteAsset(id)

AuthorizationUseCases
  - createAuthorization(assetId, authorizedBy, type, reference, evidencePath, scope, expiresAt)
  - getAuthorization(assetId)
  - updateAuthorization(id, ...)
  - confirmActiveScan(assetId, confirmedBy)

ScanUseCases
  - startScan(assetId, providers, profile, trigger)
  - cancelScan(scanId)
  - getScanStatus(scanId)
  - getScanResults(scanId)
  - listScans(assetId, filter)

FindingUseCases
  - listFindings(filter)
  - getFinding(id)
  - updateFindingStatus(id, status)
  - correlateFindings(scanId)

HistoryUseCases
  - listHistory(filter)
  - getHistoryEntry(id)

ReportUseCases
  - generateReport(scope, format, options)
  - listReports()
  - getReport(id)
  - deleteReport(id)

SettingsUseCases
  - getProviderConfig(providerId)
  - updateProviderConfig(providerId, config)
  - testProviderConnection(providerId)
  - getAppSettings()
  - updateAppSettings(settings)
```

### 4.2 Scan Orchestration (Application Service)

```java
// cybertrace-application/src/main/java/com/cybertrace/application/service/ScanOrchestratorImpl.java

class ScanOrchestratorImpl implements ScanOrchestrator {
    // Coordinates multi-provider scans
    // 1. Validates authorization (AuthorizationEnforcer)
    // 2. Validates target (TargetValidator)
    // 3. Creates Scan record (PENDING)
    // 4. For each provider: submits ProviderTask to executor
    // 5. Polls/collects results
    // 6. Persists ScanResult per provider
    // 7. Normalizes findings to domain model
    // 8. Correlates findings (FindingCorrelator)
    // 9. Updates Scan status (COMPLETED/PARTIAL/FAILED)
    // 10. Publishes events (EventPublisher)
}
```

### 4.3 Provider Task (Background)

```java
// cybertrace-application/src/main/java/com/cybertrace/application/task/ProviderTask.java

record ProviderTask(
    Scan scan,
    ProviderConfig config,
    ScanScope scope,
    ProviderClient client
) implements Callable<ProviderResult> {
    // 1. Build provider-specific request
    // 2. Execute with timeout, retry logic
    // 3. Handle quota/rate limits (respect Retry-After)
    // 4. Sanitize request/response for history
    // 5. Return normalized ProviderResult
}
```

---

## 5. Integration Layer (cybertrace-integration)

### 5.1 Provider Client Interface

```java
// cybertrace-integration/src/main/java/com/cybertrace/integration/provider/

interface ProviderClient {
    String providerId();
    String providerName();
    boolean isConfigured(ProviderConfig config);
    CompletableFuture<ProviderTestResult> testConnection(ProviderConfig config);
    CompletableFuture<ProviderScanResult> startScan(ProviderConfig config, String url, ScanScope scope, ScanProfile profile);
    CompletableFuture<ProviderScanStatus> pollStatus(ProviderConfig config, String providerScanId);
    ProviderScanResult getResult(ProviderConfig config, String providerScanId);
    void cancelScan(ProviderConfig config, String providerScanId);
}

record ProviderScanResult(
    String providerScanId,
    ScanStatus status,
    List<ProviderFinding> findings,
    String error,
    Duration duration
) {}

record ProviderFinding(
    String providerFindingId,
    String title,
    String description,
    Severity severity,
    Confidence confidence,
    String category,
    String cweId,
    String cvssVector,
    String evidence,
    List<String> fixSteps,
    List<String> references
) {}
```

### 5.2 VulnRadar Client (Conditional)

```java
// cybertrace-integration/src/main/java/com/cybertrace/integration/vulnradar/

class VulnRadarClient implements ProviderClient {
    // Base URL: https://vulnradar.dev/api/v3/
    // Auth: Bearer token
    // Endpoints: POST /scan, GET /scan/{id}, GET /scan/{id}/status
    // Scanners: headers, ssl, tls, content, cookies, config, info-disclosure, dns, email, api, code, secrets, ai-code, client-side, supply-chain, host-validation, reputation
    // Status: PENDING → RUNNING → COMPLETED/FAILED
    // Rate limits: TBD (implement adaptive throttle)
    // Conditional: Only instantiate if DEC-016 validated
}
```

### 5.3 Shodan Client

```java
// cybertrace-integration/src/main/java/com/cybertrace/integration/shodan/

class ShodanClient implements ProviderClient {
    // Base URL: https://api.shodan.io
    // Auth: API key as query param
    // Endpoints: /shodan/host/{ip}, /shodan/info
    // BYOK mandatory (DEC-006)
    // Cache: 24h TTL for host lookups
    // Not a vulnerability scanner — infrastructure intelligence only
}
```

### 5.4 Guardr Client (Conditional)

```java
// cybertrace-integration/src/main/java/com/cybertrace/integration/guardr/

class GuardrClient implements ProviderClient {
    // Base URL: https://api.guardr.io/v1/
    // Auth: X-API-Key header
    // Endpoints: POST /scan, GET /scan/:domain, GET /account
    // Quota: 1 scan/domain/6h, 60 req/min
    // Conditional: Only instantiate if DEC-017 validated
}
```

### 5.5 Provider Registry

```java
// cybertrace-integration/src/main/java/com/cybertrace/integration/ProviderRegistry.java

class ProviderRegistry {
    private final Map<String, ProviderClient> clients = new ConcurrentHashMap<>();
    
    void register(ProviderClient client) { ... }
    Optional<ProviderClient> get(String providerId) { ... }
    List<ProviderClient> getAllEnabled(ProviderConfig config) { ... }
}
```

---

## 6. Persistence Layer (cybertrace-persistence)

### 6.1 SQLite Schema

```sql
-- Flyway migrations (cybertrace-persistence/src/main/resources/db/migration/)

-- V1__initial_schema.sql
CREATE TABLE projects (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL
);

CREATE TABLE assets (
    id TEXT PRIMARY KEY,
    project_id TEXT NOT NULL REFERENCES projects(id) ON DELETE CASCADE,
    type TEXT NOT NULL CHECK (type IN ('DOMAIN','URL','IP')),
    value TEXT NOT NULL,
    display_name TEXT,
    created_at INTEGER NOT NULL,
    updated_at INTEGER NOT NULL
);

CREATE TABLE authorizations (
    id TEXT PRIMARY KEY,
    asset_id TEXT NOT NULL REFERENCES assets(id) ON DELETE CASCADE,
    authorized_by TEXT NOT NULL,
    auth_type TEXT NOT NULL CHECK (auth_type IN ('WRITTEN','VERBAL','TICKET_REFERENCE','CONTRACT')),
    reference TEXT,
    evidence_path TEXT,
    scope_json TEXT NOT NULL,
    confirmed_at INTEGER NOT NULL,
    expires_at INTEGER,
    active_scan_allowed INTEGER NOT NULL DEFAULT 0,
    active_scan_confirmed_at INTEGER,
    active_scan_confirmed_by TEXT,
    UNIQUE(asset_id) -- One active authorization per asset
);

CREATE TABLE scans (
    id TEXT PRIMARY KEY,
    asset_id TEXT NOT NULL REFERENCES assets(id) ON DELETE CASCADE,
    status TEXT NOT NULL CHECK (status IN ('PENDING','RUNNING','COMPLETED','PARTIAL','FAILED','QUOTA_EXCEEDED','CANCELLED','UNAUTHORIZED','OUT_OF_SCOPE')),
    started_at INTEGER NOT NULL,
    completed_at INTEGER,
    providers_requested TEXT NOT NULL, -- JSON array
    trigger TEXT NOT NULL CHECK (trigger IN ('MANUAL','SCHEDULED','API'))
);

CREATE TABLE scan_results (
    id TEXT PRIMARY KEY,
    scan_id TEXT NOT NULL REFERENCES scans(id) ON DELETE CASCADE,
    provider TEXT NOT NULL,
    provider_scan_id TEXT,
    status TEXT NOT NULL CHECK (status IN ('PENDING','RUNNING','COMPLETED','FAILED','QUOTA_EXCEEDED','CANCELLED')),
    started_at INTEGER NOT NULL,
    completed_at INTEGER,
    findings_json TEXT, -- JSON array of normalized findings
    error TEXT,
    duration_ms INTEGER
);

CREATE TABLE findings (
    id TEXT PRIMARY KEY,
    scan_result_id TEXT NOT NULL REFERENCES scan_results(id) ON DELETE CASCADE,
    provider_finding_id TEXT NOT NULL,
    title TEXT NOT NULL,
    description TEXT,
    severity TEXT NOT NULL CHECK (severity IN ('CRITICAL','HIGH','MEDIUM','LOW','INFO')),
    confidence TEXT NOT NULL CHECK (confidence IN ('HIGH','MEDIUM','LOW','FALSE_POSITIVE')),
    category TEXT,
    cwe_id TEXT,
    cvss_vector TEXT,
    status TEXT NOT NULL CHECK (status IN ('NEW','INVESTIGATING','CONFIRMED','FALSE_POSITIVE','FIXED','REGRESSED')),
    first_seen INTEGER NOT NULL,
    last_seen INTEGER NOT NULL,
    correlated_finding_id TEXT REFERENCES findings(id)
);

CREATE TABLE evidence (
    id TEXT PRIMARY KEY,
    finding_id TEXT NOT NULL REFERENCES findings(id) ON DELETE CASCADE,
    type TEXT NOT NULL CHECK (type IN ('REQUEST','RESPONSE','HEADER','BODY','SCREENSHOT','CERT','DNS')),
    content TEXT NOT NULL,
    description TEXT
);

CREATE TABLE history_entries (
    id TEXT PRIMARY KEY,
    scan_id TEXT NOT NULL REFERENCES scans(id) ON DELETE CASCADE,
    provider TEXT NOT NULL,
    method TEXT NOT NULL,
    endpoint TEXT NOT NULL,
    status_code INTEGER,
    duration_ms INTEGER NOT NULL,
    request_sanitized TEXT,
    response_sanitized TEXT,
    error TEXT,
    created_at INTEGER NOT NULL
);

CREATE TABLE provider_configs (
    provider_id TEXT PRIMARY KEY,
    enabled INTEGER NOT NULL DEFAULT 1,
    api_key_encrypted TEXT, -- Encrypted via CredentialManager
    default_scanners TEXT, -- JSON array
    quota_limit INTEGER,
    quota_window_seconds INTEGER,
    updated_at INTEGER NOT NULL
);

CREATE TABLE app_settings (
    key TEXT PRIMARY KEY,
    value TEXT NOT NULL,
    updated_at INTEGER NOT NULL
);

CREATE TABLE reports (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    format TEXT NOT NULL CHECK (format IN ('PDF','HTML','JSON','SARIF','MARKDOWN')),
    scope_json TEXT NOT NULL,
    options_json TEXT,
    file_path TEXT,
    file_size INTEGER,
    generated_at INTEGER NOT NULL,
    generated_by TEXT
);

-- Indexes
CREATE INDEX idx_assets_project ON assets(project_id);
CREATE INDEX idx_scans_asset ON scans(asset_id);
CREATE INDEX idx_scan_results_scan ON scan_results(scan_id);
CREATE INDEX idx_findings_scan_result ON findings(scan_result_id);
CREATE INDEX idx_findings_severity ON findings(severity);
CREATE INDEX idx_findings_status ON findings(status);
CREATE INDEX idx_history_scan ON history_entries(scan_id);
CREATE INDEX idx_history_provider ON history_entries(provider);
CREATE INDEX idx_history_created ON history_entries(created_at);
```

### 6.2 Repository Implementations

```java
// cybertrace-persistence/src/main/java/com/cybertrace/persistence/repository/

class SqliteProjectRepository implements ProjectRepository { ... }
class SqliteAssetRepository implements AssetRepository { ... }
class SqliteAuthorizationRepository implements AuthorizationRepository { ... }
class SqliteScanRepository implements ScanRepository { ... }
class SqliteFindingRepository implements FindingRepository { ... }
class SqliteHistoryRepository implements HistoryRepository { ... }
class SqliteProviderRepository implements ProviderRepository { ... }
class SqliteReportRepository implements ReportRepository { ... }
```

---

## 7. Reporting Layer (cybertrace-reporting)

### 7.1 Report Generator Interface

```java
// cybertrace-reporting/src/main/java/com/cybertrace/reporting/

interface ReportGenerator {
    ReportFormat format();
    CompletableFuture<ReportResult> generate(ReportScope scope, ReportOptions options);
}

enum ReportFormat { PDF, HTML, JSON, SARIF, MARKDOWN }

record ReportScope(
    List<String> projectIds,
    List<String> assetIds,
    Instant startDate,
    Instant endDate,
    Set<Severity> severities,
    Set<FindingStatus> statuses,
    Set<String> providers
) {}

record ReportOptions(
    String title,
    String author,
    String organization,
    boolean includeExecutiveSummary,
    boolean includeStatistics,
    boolean includeDetailedFindings,
    boolean includeEvidence,
    boolean includeRemediation,
    boolean includeReferences,
    boolean includeComplianceMapping,
    boolean includeTableOfContents,
    boolean includePageNumbers,
    boolean includeHeaderFooter,
    String watermark
) {}

record ReportResult(
    String reportId,
    Path filePath,
    long fileSize,
    Instant generatedAt
) {}
```

### 7.2 Implementations

```java
// cybertrace-reporting/src/main/java/com/cybertrace/reporting/

class PdfReportGenerator implements ReportGenerator {
    // Uses OpenHTMLtoPDF: HTML template → PDF
    // Template: Thymeleaf/FreeMarker with CSS from design system
}

class HtmlReportGenerator implements ReportGenerator {
    // Self-contained HTML with embedded CSS/JS
    // Print-friendly, offline viewable
}

class JsonReportGenerator implements ReportGenerator {
    // Direct serialization of domain model
    // Includes metadata: generatedAt, version, scope
}

class SarifReportGenerator implements ReportGenerator {
    // SARIF 2.1.0 schema
    // Maps findings to SARIF results with rules, locations, properties
    // Compatible with GitHub Security tab
}

class MarkdownReportGenerator implements ReportGenerator {
    // Phase 2 — optional
}
```

### 7.3 Template System

```
cybertrace-reporting/src/main/resources/templates/
├── pdf/
│   ├── base.html           # Base layout with CSS
│   ├── executive-summary.html
│   ├── statistics.html
│   ├── findings-table.html
│   ├── finding-detail.html
│   ├── evidence.html
│   └── remediation.html
├── html/
│   └── (similar structure)
└── sarif/
    └── template.json       # SARIF structure with placeholders
```

---

## 8. Security Layer (cybertrace-security)

### 8.1 Components

```java
// cybertrace-security/src/main/java/com/cybertrace/security/

class TargetValidatorImpl implements TargetValidator {
    // Validates: HTTPS, DNS resolution, no localhost/private/link-local/reserved/multicast
    // DNS rebinding protection: re-resolve after redirects, block internal IPs
    // Cache: TTL 60s
}

class ScopeValidatorImpl implements ScopeValidator {
    // Prefix match for allowed paths, regex for excluded
    // Max depth enforcement
}

class AuthorizationEnforcerImpl implements AuthorizationEnforcer {
    // canScan(asset, request) → throws AuthorizationException
    // Active scan requires: activeScanAllowed + activeScanConfirmedBy
}

class CredentialManagerImpl implements CredentialManager {
    // Java KeyStore (PKCS12) at ~/.cybertrace/credentials.keystore
    // Master password → PBKDF2 (100k iterations) → AES-256-GCM
    // encrypt(providerId, apiKey) → stored in provider_configs.api_key_encrypted
    // decrypt(providerId) → for provider client use only
    // rotateMasterPassword(oldPass, newPass) → re-encrypt all
}

class LogSanitizerImpl implements LogSanitizer {
    // Patterns: Authorization, X-API-Key, api_key, token, secret, password, apikey, access_token, refresh_token, client_secret
    // Replaces with ***REDACTED***
    // Applied to all HTTP bodies in history_entries
}

class AuditLoggerImpl implements EventPublisher {
    // Append-only file: ~/.cybertrace/logs/security-audit.log
    // Format: JSON Lines with HMAC chain
    // Events: AUTHORIZATION_CREATED, SCAN_INITIATED, SCAN_COMPLETED, API_KEY_ADDED, etc.
}
```

---

## 9. UI Layer (cybertrace-ui)

### 9.1 Structure

```
cybertrace-ui/src/main/java/com/cybertrace/ui/
├── component/           # Reusable Swing components
│   ├── CTButton.java
│   ├── CTTextField.java
│   ├── CTPasswordField.java
│   ├── CTTable.java
│   ├── CTCard.java
│   ├── CTSidebar.java
│   ├── CTBadge.java
│   ├── CTTabbedPane.java
│   ├── CTModal.java
│   ├── CTToast.java
│   └── CTIcon.java
├── theme/               # FlatLaf customization
│   ├── CTTheme.java
│   ├── CTColors.java
│   ├── CTTypography.java
│   └── CTSpacing.java
├── view/                # Section views (JPanel)
│   ├── DashboardView.java
│   ├── AnalyzeSiteView.java
│   ├── SitesView.java
│   ├── VulnerabilitiesView.java
│   ├── HistoryView.java
│   ├── ReportsView.java
│   └── SettingsView.java
├── controller/          # View controllers
│   ├── DashboardController.java
│   ├── AnalyzeSiteController.java
│   ├── SitesController.java
│   ├── VulnerabilitiesController.java
│   ├── HistoryController.java
│   ├── ReportsController.java
│   └── SettingsController.java
├── model/               # View models (presentation)
│   ├── DashboardModel.java
│   ├── ScanProgressModel.java
│   ├── SiteTableModel.java
│   ├── FindingTableModel.java
│   └── HistoryTableModel.java
└── main/
    ├── MainFrame.java
    └── CyberTraceApp.java
```

### 9.2 Threading Model

```java
// EDT (Event Dispatch Thread) — All UI updates
// Virtual Threads (Java 21) — Background operations
// ExecutorService: Executors.newVirtualThreadPerTaskExecutor()

// Pattern:
// 1. Controller receives user action on EDT
// 2. Submits task to virtual thread executor
// 3. Task calls Application Use Case
// 4. Use Case returns CompletableFuture
// 5. Controller handles completion on EDT via SwingUtilities.invokeLater
// 6. Updates View Model → View repaints
```

### 9.3 Navigation

```java
// MainFrame holds CardLayout or JTabbedPane for 7 sections
// Sidebar selection → shows corresponding View
// Each View has its Controller + Model
// Shared state: Current Project, Current Asset (optional)
```

---

## 10. Application Bootstrap (cybertrace-app)

### 10.1 Main Class

```java
// cybertrace-app/src/main/java/com/cybertrace/app/CyberTraceApplication.java

public class CyberTraceApplication {
    public static void main(String[] args) {
        // 1. Initialize logging (SLF4J + Logback)
        // 2. Load FlatLaf Dark theme + custom tokens
        // 3. Register JetBrains Mono font
        // 4. Initialize KeyStore (CredentialManager)
        // 5. Run Flyway migrations (SQLite)
        // 6. Wire dependencies (manual DI or PicoContainer)
        // 7. Create MainFrame on EDT
        // 8. Show splash → MainFrame
        // 9. Add shutdown hook (close DB, save config)
    }
}
```

### 10.2 Dependency Wiring

```java
// cybertrace-app/src/main/java/com/cybertrace/app/di/Module.java

class Module {
    // Core
    TargetValidator targetValidator = new TargetValidatorImpl();
    ScopeValidator scopeValidator = new ScopeValidatorImpl();
    AuthorizationEnforcer authEnforcer = new AuthorizationEnforcerImpl(targetValidator, scopeValidator);
    FindingCorrelator correlator = new FindingCorrelatorImpl();
    CredentialManager credentialManager = new CredentialManagerImpl();
    LogSanitizer logSanitizer = new LogSanitizerImpl();
    AuditLogger auditLogger = new AuditLoggerImpl();
    
    // Persistence
    Database db = new SqliteDatabase("jdbc:sqlite:~/.cybertrace/cybertrace.db");
    Flyway flyway = Flyway.configure().dataSource(db.dataSource()).load();
    
    ProjectRepository projectRepo = new SqliteProjectRepository(db);
    AssetRepository assetRepo = new SqliteAssetRepository(db);
    AuthorizationRepository authRepo = new SqliteAuthorizationRepository(db);
    ScanRepository scanRepo = new SqliteScanRepository(db);
    FindingRepository findingRepo = new SqliteFindingRepository(db);
    HistoryRepository historyRepo = new SqliteHistoryRepository(db);
    ProviderRepository providerRepo = new SqliteProviderRepository(db);
    ReportRepository reportRepo = new SqliteReportRepository(db);
    
    // Integration
    ProviderRegistry providerRegistry = new ProviderRegistry();
    // Conditional registration based on DEC-016, DEC-017
    
    // Application
    ScanOrchestrator scanOrchestrator = new ScanOrchestratorImpl(
        authEnforcer, scanRepo, providerRegistry, scanResultRepo, 
        findingRepo, historyRepo, correlator, auditLogger,
        Executors.newVirtualThreadPerTaskExecutor()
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
    MainFrame mainFrame = new MainFrame(
        projectUC, assetUC, authUC, scanUC, findingUC, 
        historyUC, reportUC, settingsUC
    );
}
```

---

## 11. Configuration

### 11.1 Application Config (~/.cybertrace/config.properties)

```properties
# Database
db.path=~/.cybertrace/cybertrace.db

# KeyStore
keystore.path=~/.cybertrace/credentials.keystore
keystore.type=PKCS12

# Logging
log.level=INFO
log.file=~/.cybertrace/logs/cybertrace.log
log.max.files=10
log.max.size.mb=50
security.audit.enabled=true
security.audit.file=~/.cybertrace/logs/security-audit.log

# UI
ui.theme=dark
ui.language=pt_PT
ui.density=comfortable
ui.sidebar.expanded=true

# Scan defaults
scan.default.profile=STANDARD
scan.connect.timeout.seconds=30
scan.read.timeout.seconds=60
scan.max.redirects=10
scan.user.agent=CyberTrace/1.0

# Provider defaults (overridden by provider_configs table)
vulnradar.default.scanners=headers,tls,content,cookies,dns,config,info-disclosure,email,api,code,secrets,ai-code,client-side,supply-chain,host-validation,reputation
shodan.cache.ttl.hours=24
```

---

## 12. Cross-Cutting Concerns

### 12.1 Error Handling

```java
// Exception hierarchy
CyberTraceException (base)
  ├── ValidationException (target, scope, auth)
  ├── AuthorizationException (NO_AUTH, EXPIRED, OUT_OF_SCOPE, ACTIVE_SCAN_NOT_AUTHORIZED)
  ├── ProviderException (UNAUTHORIZED, QUOTA_EXCEEDED, RATE_LIMITED, NETWORK_ERROR, PROVIDER_ERROR)
  ├── PersistenceException (DB_LOCKED, MIGRATION_FAILED, CONSTRAINT_VIOLATION)
  ├── CredentialException (KEYSTORE_ERROR, MASTER_PASSWORD_INVALID, ENCRYPTION_FAILED)
  ├── ReportException (GENERATION_FAILED, TEMPLATE_MISSING, FORMAT_UNSUPPORTED)
  └── SecurityException (SANITIZATION_FAILED, AUDIT_LOG_FAILED)
```

### 12.2 Events (Audit Log)

```java
// Domain events published via EventPublisher
enum EventType {
    AUTHORIZATION_CREATED, AUTHORIZATION_EXPIRED,
    SCAN_INITIATED, SCAN_COMPLETED, SCAN_FAILED, SCAN_CANCELLED,
    API_KEY_ADDED, API_KEY_REMOVED, API_KEY_TESTED,
    CONSENT_GIVEN, CONSENT_REVOKED,
    REPORT_GENERATED, DATA_EXPORT, DATA_IMPORT,
    SETTINGS_CHANGED
}

// Each event: { type, timestamp, userId, entityId, entityType, metadata, hmac }
```

### 12.3 Internationalization

```java
// Resource bundles: messages.properties, messages_pt_PT.properties, messages_pt_BR.properties
// Keys: dashboard.title, analyze.url.label, sites.table.domain, vuln.severity.critical, etc.
// UI components load via I18n.get(key) → ResourceBundle
```

---

## 13. Testing Strategy

| Layer | Approach | Tools |
|-------|----------|-------|
| Core (domain, services) | Unit tests, property-based | JUnit 5, jqwik |
| Application (use cases) | Unit tests with mocked ports | JUnit 5, Mockito |
| Integration (provider clients) | Contract tests, integration tests | JUnit 5, WireMock |
| Persistence (repositories) | Integration tests with Testcontainers/SQLite | JUnit 5, SQLite |
| Reporting | Snapshot tests, schema validation | JUnit 5, JSONAssert |
| Security (validators, sanitizer) | Unit tests, fuzzing | JUnit 5, jqwik |
| UI (controllers, models) | Headless tests, UI assertions | JUnit 5, AssertJ Swing |
| E2E | Critical paths only | Manual + scripted |

---

## 14. Build Configuration

### 14.1 Gradle Structure

```kotlin
// build.gradle.kts (root)
plugins {
    id("java") version "21"
    id("application")
    id("com.github.johnrengelman.shadow") version "8.1.1"
}

// Subprojects: core, application, integration, persistence, reporting, security, ui, app

// ShadowJar for Uber-JAR
tasks.shadowJar {
    archiveClassifier.set("")
    manifest {
        attributes("Main-Class" to "com.cybertrace.app.CyberTraceApplication")
    }
    mergeServiceFiles()
}
```

### 14.2 Key Dependencies

| Module | Dependencies |
|--------|--------------|
| core | jakarta.annotation, jakarta.validation |
| application | core, Virtual Threads (JDK 21) |
| integration | application, Jackson, Java HttpClient |
| persistence | application, SQLite JDBC, Flyway, HikariCP |
| reporting | core, OpenHTMLtoPDF, Jackson, Thymeleaf |
| security | core, BouncyCastle (AES-GCM), Batik (SVG icons) |
| ui | application, persistence, FlatLaf, MigLayout, Batik |
| app | all modules, Gradle ShadowJar |

---

## 15. Decisions Log (ADR)

| ADR | Title | Status |
|-----|-------|--------|
| ADR-001 | Modular monolith with Clean Architecture | Accepted |
| ADR-002 | Java 21 + Virtual Threads for concurrency | Accepted |
| ADR-003 | SQLite + Flyway for persistence | Accepted |
| ADR-004 | FlatLaf Dark theme for Swing UI | Accepted |
| ADR-005 | Provider pattern with conditional clients | Accepted |
| ADR-006 | KeyStore (PKCS12) for credential storage | Accepted |
| ADR-007 | Uber-JAR distribution (MVP) | Accepted |
| ADR-008 | Passive scanning only (MVP) | Accepted |
| ADR-009 | Single-user desktop model | Accepted |
| ADR-010 | SARIF 2.1.0 for report export | Accepted |

---

## 16. Risks & Mitigations

| Risk | Likelihood | Impact | Mitigation |
|------|------------|--------|------------|
| VulnRadar terms block integration | Medium | High | Conditional client, fallback providers researched |
| Guardr terms block integration | High | Medium | Already conditional, not in MVP |
| Swing limitations for modern UX | Medium | Medium | FlatLaf + custom components, evaluate JavaFX Phase 2 |
| SQLite corruption | Low | High | WAL mode, integrity checks, easy backup |
| Provider API changes | Medium | Medium | Adapter pattern, versioned clients |
| KeyStore master password loss | Low | Critical | Clear documentation, no recovery (by design) |
| DPI scaling issues on Linux | Medium | Low | FlatLaf handles most, test on target platforms |

---

## 17. Implementation Phases

| Phase | Scope | Deliverable |
|-------|-------|-------------|
| **1. Foundation** | Project setup, core domain, persistence, DI, basic UI shell | Runnable app with empty dashboard, sidebar navigation |
| **2. Asset Management** | Project/Asset CRUD, Authorization, Dashboard with real data | Full Sites section, working Dashboard |
| **3. Scan Engine** | Scan orchestration, provider interfaces (mocked), Analisar Site form | Working scan flow with mocked providers |
| **4. Provider Integration** | VulnRadar client, Shodan client, real scan execution | Real scans working |
| **5. Findings & History** | Vulnerabilities section, History, Correlation | Complete analysis workflow |
| **6. Reporting** | Report wizard, PDF/HTML/JSON/SARIF generators | Full reporting capability |
| **7. Settings & Polish** | Settings tabs, credentials, themes, i18n, accessibility | Production-ready MVP |

---

## 18. Verification Commands

```bash
# Compile
./gradlew compileJava

# Test
./gradlew test

# Check style
./gradlew checkstyleMain checkstyleTest

# Build Uber-JAR
./gradlew shadowJar

# Run
java -jar build/libs/cybertrace.jar

# Run with custom config
java -Dcybertrace.config=~/.cybertrace/config.properties -jar build/libs/cybertrace.jar
```