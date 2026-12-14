# PRD: CyberTrace — Desktop Security Analysis Application

## 1. Summary

**CyberTrace** is a Java 21 desktop application for authorized security analysis of websites and public assets. It operates as a client and orchestrator of external cloud-based analysis providers (VulnRadar, Shodan, conditionally Guardr), allowing security professionals, system administrators, and developers to register projects/assets, confirm authorization, initiate remote scans, correlate findings, and generate professional reports — all without installing local scanners.

**Phase**: Specification (Phase A) — no implementation yet.  
**Target MVP**: Passive scanning only, single-user, uber-JAR distribution.

---

## 2. Problem Statement

Security teams and developers need to continuously assess the security posture of their authorized web assets. Current options are inadequate:

- **Local scanners (ZAP, Nuclei)** require installation, maintenance, expertise, and local resources; they scan from the user's network (not external perspective).
- **SaaS dashboards** are fragmented — each provider has its own UI, data format, and workflow; no unified view across providers.
- **CI/CD integration** exists but doesn't serve ad-hoc analysis, historical tracking, or non-technical stakeholders.
- **Authorization tracking** is typically manual (spreadsheets, tickets), disconnected from the scanning tool.

**CyberTrace solves this by**: providing a unified desktop client that orchestrates external providers, enforces authorization workflows, correlates findings, and produces auditor-ready reports — all from the external attacker perspective.

---

## 3. Target Users

| Persona | Role | Primary Needs |
|---------|------|---------------|
| **Security Analyst** | Penetration tester, SOC analyst, AppSec engineer | Deep findings, evidence, correlation, SARIF export, repeatable scans |
| **System Administrator** | Infra/ops responsible for web assets | Quick posture check, infrastructure intelligence (Shodan), TLS/cert monitoring |
| **Developer** | App developer, DevSecOps | Pre-deployment checks, header/TLS/config validation, fix snippets |
| **Technical Manager / CISO** | Responsible for asset portfolio | Dashboard overview, compliance mapping, executive reports, authorization audit trail |

---

## 4. Goals and Success Criteria

### 4.1 Primary Goals (MVP)

| Goal | Success Metric |
|------|----------------|
| Register projects/assets with authorization | 100% of scans have valid authorization record |
| Orchestrate VulnRadar passive scans | Scan completes <30s, findings displayed with evidence |
| Show Shodan infrastructure intelligence | Host info displayed for asset IPs |
| Correlate findings across providers | Duplicate findings merged, sources attributed |
| Generate professional reports | PDF/HTML/SARIF/JSON export with filters |
| Secure credential storage | Zero plaintext secrets in DB/logs/config |
| Portuguese UI | All labels/messages in PT-PT and PT-BR |

### 4.2 Non-Goals (MVP)

- ❌ Active scanning (SQLi, XSS, CMDi, etc.)
- ❌ Local scanner integration (ZAP, Nuclei)
- ❌ Multi-user / multi-tenancy
- ❌ Server/daemon mode
- ❌ Remote database / cloud sync
- ❌ Automated scheduling / continuous monitoring
- ❌ Vulnerability management workflow (triage, ticketing, remediation tracking)
- ❌ Custom scanner development
- ❌ Plugin/extension system

---

## 5. Assumptions

| ID | Assumption | Risk if Wrong |
|----|------------|---------------|
| A1 | VulnRadar API terms allow third-party desktop integration | Legal blocker; need alternative provider |
| A2 | Guardr API terms allow third-party integration (if used) | Guardr excluded from MVP |
| A3 | Target assets are publicly reachable via HTTPS | Scans fail for VPN/private targets; documented limitation |
| A4 | Users have Java 21+ installed or will install it | Distribution barrier; mitigate with jpackage installers later |
| A5 | Single-user desktop model fits target workflow | Multi-user requests post-MVP |
| A6 | Swing on Java 21 provides adequate UI capabilities | UI limitations; JavaFX evaluation in Phase D |
| A7 | SQLite + Flyway handles local persistence reliably | Data corruption risk; mitigated by backup simplicity |

---

## 6. User Stories / Primary Workflows

### 6.1 Core Workflows

**US-1: Register Project & Asset with Authorization**
> As a Security Analyst, I want to create a project, add an asset (URL), and record written authorization, so that I can legally scan it.
- **Steps**: New Project → Add Asset (URL) → Validate URL → Record Authorization (responsible, type, reference, scope) → Save
- **Acceptance**: Asset shows "Authorized: Yes" badge; scan button enabled

**US-2: Run Passive Security Scan**
> As a Security Analyst, I want to select providers (VulnRadar, Shodan) and run a scan, so that I get findings from external perspective.
- **Steps**: Select Asset → "Analyze Site" → Choose providers → Confirm scope → Start → View progress → View results
- **Acceptance**: Scan completes, findings appear in Vulnerabilities section, history recorded

**US-3: View & Correlate Vulnerabilities**
> As a Security Analyst, I want to see all findings grouped by vulnerability, with evidence from each provider, so that I can assess real risk.
- **Steps**: Open Vulnerabilities → Filter by severity/asset/provider → Click finding → See evidence from VulnRadar + Shodan + Guardr → Mark status
- **Acceptance**: Same finding from multiple providers shown as one entry with source badges

**US-4: Generate Compliance Report**
> As a Technical Manager, I want to export a PDF/SARIF report for auditors, so that I demonstrate due diligence.
- **Steps**: Reports → Select project/assets/date range → Choose format (PDF/HTML/SARIF/JSON) → Apply filters → Export
- **Acceptance**: Report opens in external viewer, SARIF imports to GitHub Security tab

**US-5: Manage Provider Credentials**
> As a User, I want to securely store my API keys, test connections, and see quota status.
- **Steps**: Settings → Providers → Add API Key (masked input) → Test Connection → See quota/plan info → Save
- **Acceptance**: Keys never in plaintext; test shows success/failure; quota displayed if API supports

---

## 7. Functional Requirements

### 7.1 Dashboard (FR-DASH)

| ID | Requirement | Priority |
|----|-------------|----------|
| FR-DASH-1 | Show total projects, assets, scans run, scans in progress | Must |
| FR-DASH-2 | Show vulnerability count by severity (Critical/High/Medium/Low/Info) | Must |
| FR-DASH-3 | Show recent activity (last 10 scans with status) | Must |
| FR-DASH-4 | Show provider status (connected, quota remaining, last check) | Must |
| FR-DASH-5 | Show assets with expired/expiring authorizations | Should |
| FR-DASH-6 | Quick actions: New Scan, New Asset, View Reports | Should |

### 7.2 Analyze Site (FR-SCAN)

| ID | Requirement | Priority |
|----|-------------|----------|
| FR-SCAN-1 | Input URL with real-time validation (HTTPS, DNS, no private IPs) | Must |
| FR-SCAN-2 | Display authorization status; block scan if missing/expired | Must |
| FR-SCAN-3 | Scope editor: allowed paths, excluded paths (regex), max depth, redirect policy | Must |
| FR-SCAN-4 | Provider selection: VulnRadar (passive), Shodan, Guardr (if approved) | Must |
| FR-SCAN-5 | Scan profile selection: Quick / Standard / Deep (maps to provider scanners) | Should |
| FR-SCAN-6 | Active scan checkbox (disabled by default, requires double-confirm) | Must |
| FR-SCAN-7 | Progress indicator per provider (pending/running/completed/failed) | Must |
| FR-SCAN-8 | Cancel button (graceful: preserve partial results) | Must |
| FR-SCAN-9 | Results summary on completion: findings by severity, duration, provider status | Must |

### 7.3 Sites / Assets (FR-SITES)

| ID | Requirement | Priority |
|----|-------------|----------|
| FR-SITES-1 | Hierarchical tree: Projects → Domains/Hosts → URLs/IPs | Must |
| FR-SITES-2 | Column: Last scan date, authorization status (valid/expired/missing), provider badges | Must |
| FR-SITES-3 | Context menu: Scan, View History, Edit Authorization, Delete | Must |
| FR-SITES-4 | Bulk actions: Scan selected, Export list | Should |
| FR-SITES-5 | Search/filter by name, URL, status, authorization | Should |
| FR-SITES-6 | Asset detail panel: DNS info, SSL cert, Shodan data (if scanned) | Should |

### 7.4 Vulnerabilities (FR-VULN)

| ID | Requirement | Priority |
|----|-------------|----------|
| FR-VULN-1 | Unified list: Title, Severity, Confidence, Asset, Provider(s), First Seen, Last Seen, Status | Must |
| FR-VULN-2 | Detail view: Description, Evidence (raw), Remediation (fix steps/snippets), References (CWE, OWASP, vendor) | Must |
| FR-VULN-3 | Correlation: Same finding from multiple providers → single row with source badges | Must |
| FR-VULN-4 | Classification tags: Confirmed Vulnerability / Possible Issue / Infrastructure Info | Must |
| FR-VULN-5 | Filter: Severity, Asset, Provider, Category, Status, Date range | Must |
| FR-VULN-6 | Status workflow: New → Investigating → Confirmed → False Positive → Fixed → Regressed | Should |
| FR-VULN-7 | Export selected findings (JSON/SARIF/Markdown) | Should |

### 7.5 History (FR-HIST)

| ID | Requirement | Priority |
|----|-------------|----------|
| FR-HIST-1 | Operation log: Timestamp, Provider, HTTP Method, Endpoint, Status Code, Duration, Sanitized Request/Response | Must |
| FR-HIST-2 | Sanitization: API keys, tokens, Authorization headers, cookies redacted | Must |
| FR-HIST-3 | Filter by provider, date range, status code, asset | Should |
| FR-HIST-4 | Note: This is CyberTrace↔Provider traffic, NOT target website traffic | Must |

### 7.6 Reports (FR-RPT)

| ID | Requirement | Priority |
|----|-------------|----------|
| FR-RPT-1 | PDF export: Executive summary + technical findings + evidence + remediation | Must |
| FR-RPT-2 | HTML export: Self-contained, viewable offline | Must |
| FR-RPT-3 | JSON export: Full data model for automation | Must |
| FR-RPT-4 | SARIF 2.1.0 export: Compatible with GitHub Security tab | Must |
| FR-RPT-5 | Filters: Project, Asset, Date range, Severity, Provider, Status | Must |
| FR-RPT-6 | Metadata: Generated at, by whom, CyberTrace version, scan scope | Must |
| FR-RPT-7 | Compliance mapping (optional): PCI DSS, ISO 27001, OWASP Top 10 tags | Should |

### 7.7 Settings (FR-SET)

| ID | Requirement | Priority |
|----|-------------|----------|
| FR-SET-1 | Provider config: API key input (masked), test connection, show quota/plan | Must |
| FR-SET-2 | Enable/disable providers per project or globally | Must |
| FR-SET-3 | Scan policies: default profile, timeout, max redirects, user-agent | Should |
| FR-SET-4 | Logging: level (DEBUG/INFO/WARN/ERROR), file rotation, security log enable | Should |
| FR-SET-5 | Language: PT-PT, PT-BR, EN (restart required) | Must |
| FR-SET-6 | Appearance: Dark/Light/System theme (Dark default) | Should |
| FR-SET-7 | Data: Backup (export), Restore (import), Clear history, Reset app | Should |
| FR-SET-8 | About: Version, licenses (third-party), check for updates | Should |

---

## 8. Non-Functional Requirements

| ID | Requirement | Target |
|----|-------------|--------|
| NFR-1 | **Startup time** | <3s cold start on modern hardware |
| NFR-2 | **Scan orchestration latency** | <500ms overhead per provider (network excluded) |
| NFR-3 | **Memory usage** | <512MB heap typical; <1GB peak |
| NFR-4 | **Database size** | <100MB for 10k findings + history |
| NFR-5 | **Offline capability** | Full UI functional without internet (except scanning) |
| NFR-6 | **Portability** | Runs on Windows 10+, macOS 11+, Linux (glibc 2.31+) with JDK 21 |
| NFR-7 | **Accessibility** | WCAG 2.1 AA for core workflows (keyboard nav, screen reader labels, contrast) |
| NFR-8 | **Internationalization** | All user-visible strings externalized; PT-PT, PT-BR, EN complete |
| NFR-9 | **Security log integrity** | Append-only, HMAC-chained, tamper-evident |
| NFR-10 | **Credential storage** | Zero plaintext secrets at rest; AES-256-GCM encryption |

---

## 9. Security Requirements

| ID | Requirement | Validation |
|----|-------------|------------|
| SEC-1 | Target validation: HTTPS only, no localhost/private/link-local/reserved IPs | Unit + integration tests |
| SEC-2 | DNS rebinding protection: re-resolve after redirects, block internal IPs | Test with mock DNS |
| SEC-3 | Authorization enforcement: scan blocked without valid auth record | E2E test |
| SEC-4 | Active scan opt-in: disabled by default, requires double confirmation | UI + logic test |
| SEC-5 | API keys never in logs, DB, config files | Log sanitization test, DB inspection |
| SEC-6 | Credential storage: Java KeyStore (PKCS12) with PBKDF2-derived key | Crypto review |
| SEC-7 | Provider failure isolation: one provider failure ≠ data loss for others | Chaos test |
| SEC-8 | Quota respect: no auto-retry on 429/quota_exceeded | Mock provider test |
| SEC-9 | Sanitization of all outbound/inbound HTTP bodies in history | Payload test suite |
| SEC-10 | Consent dialog before first send to each provider | UI test |

---

## 10. Privacy Requirements

| ID | Requirement |
|----|-------------|
| PRIV-1 | No telemetry, no analytics, no third-party trackers |
| PRIV-2 | No data sent to CyberTrace authors (no phone home) |
| PRIV-3 | User controls all data: local SQLite, export/delete anytime |
| PRIV-4 | Consent granular: per provider, per asset, revocable |
| PRIV-5 | Authenticated scan credentials (if Phase 2) never persisted — memory only |
| PRIV-6 | GDPR/LGPD ready: data minimization, right to erasure (delete asset = delete data) |

---

## 11. Data Model (Conceptual)

```
Project (1) ─────< Asset (N)
Asset (1) ─────< Authorization (1)
Asset (1) ─────< Scan (N)
Scan (1) ─────< ScanProviderResult (N)  [VulnRadar, Shodan, Guardr]
ScanProviderResult (1) ─────< Finding (N)
Finding (N) ─────< Evidence (N)
Finding (N) ─────> CWE / Reference (M)
Asset (1) ─────< ShodanHostInfo (1)  [cached]
Project (1) ─────< Report (N)
Settings (1) ─────< ProviderCredential (N)  [encrypted in KeyStore]
SecurityLog (append-only) ─────< SecurityEvent (N)
```

### Key Entities

**Asset**: `id, project_id, type(DOMAIN|URL|IP), value, display_name, created_at, updated_at`

**Authorization**: `id, asset_id, authorized_by, auth_type, reference, evidence_path, scope_json, confirmed_at, expires_at, active_scan_allowed, active_scan_confirmed_at, active_scan_confirmed_by`

**Scan**: `id, asset_id, status(PENDING|RUNNING|COMPLETED|PARTIAL|FAILED|QUOTA_EXCEEDED|CANCELLED), started_at, completed_at, providers_requested, trigger(MANUAL|SCHEDULED|API)`

**Finding**: `id, scan_id, provider, provider_finding_id, title, description, severity(CRITICAL|HIGH|MEDIUM|LOW|INFO), confidence(HIGH|MEDIUM|LOW|FALSE_POSITIVE), category, cwe_id, cvss_vector, status(NEW|INVESTIGATING|CONFIRMED|FALSE_POSITIVE|FIXED|REGRESSED), first_seen, last_seen, correlated_finding_id`

**Evidence**: `id, finding_id, type(REQUEST|RESPONSE|HEADER|BODY|SCREENSHOT|CERT|DNS), content_sanitized, description`

---

## 12. Integration Requirements

### 12.1 VulnRadar (Primary)

| Aspect | Specification |
|--------|---------------|
| **Base URL** | `https://vulnradar.dev/api/v3/` |
| **Auth** | `Authorization: Bearer <api_key>` |
| **Scan Request** | `POST /scan` with `{url, scanners[]}` |
| **Scanners (passive)**: `headers`, `ssl`, `tls`, `content`, `cookies`, `config`, `info-disclosure`, `dns`, `email`, `api`, `code`, `secrets`, `ai-code`, `client-side`, `supply-chain`, `host-validation`, `reputation` |
| **Polling** | `GET /scan/{id}` until `status=completed` |
| **Bulk** | `POST /scan/bulk` (5 URLs free, 100 paid) |
| **Rate Limits** | TBD — implement adaptive throttle + queue |
| **Output** | Findings with `id`, `title`, `severity`, `category`, `evidence`, `fixSteps[]` |

### 12.2 Shodan (Complementary)

| Aspect | Specification |
|--------|---------------|
| **Base URL** | `https://api.shodan.io/` |
| **Auth** | Query param `?key=<api_key>` |
| **Endpoints**: `/shodan/host/{ip}`, `/shodan/info` (quota) |
| **Usage**: Enrich asset with open ports, services, SSL certs, CVEs, location, org |
| **BYOK**: Mandatory — user provides own key |
| **Caching**: 24h TTL for host lookups |

### 12.3 Guardr (Conditional)

| Aspect | Specification |
|--------|---------------|
| **Base URL** | `https://api.guardr.io/v1/` |
| **Auth** | `X-API-Key: <key>` |
| **Endpoints**: `POST /scan`, `GET /scan/:domain`, `GET /account` |
| **Quota**: 1 scan/domain/6h, 60 req/min |
| **Status**: **NOT APPROVED** — requires Q3, Q4, Q5 resolution |

---

## 13. Authorization Rules

| Rule | Enforcement Point |
|------|-------------------|
| Every asset must have valid Authorization to scan | `ScanOrchestrator.canScan()` |
| Authorization scope must cover target URL | `ScopeValidator.covers()` |
| Active scan requires `active_scan_allowed=true` + separate confirmation | UI + `ScanOrchestrator` |
| Expired authorization blocks scan | `Authorization.isValid()` |
| Authorization tied to asset (not project) | Data model |
| Evidence optional but encouraged | UI field |

---

## 14. Edge Cases and Failure Modes

| Scenario | Handling |
|----------|----------|
| Provider returns 429 (rate limit) | Stop, show `QUOTA_EXCEEDED`, preserve partial, user retries manually |
| Provider returns 5xx / timeout | Mark provider as `FAILED`, continue others, show partial results |
| DNS resolves to private IP after redirect | Abort, mark `OUT_OF_SCOPE`, log security event |
| User cancels mid-scan | Graceful stop: save completed provider results, mark scan `CANCELLED` |
| API key invalid (401) | Stop provider, show `UNAUTHORIZED`, prompt for new key |
| Database locked / corrupted | Show recovery dialog, offer backup restore |
| No internet / provider unreachable | Offline mode: UI works, scan shows `NETWORK_ERROR` |
| Large response (>10MB) | Truncate evidence, store hash, warn user |
| Concurrent scans same asset | Queue sequentially per asset; allow parallel across assets |

---

## 15. Risks

| Risk | Likelihood | Impact | Mitigation |
|------|------------|--------|------------|
| VulnRadar terms forbid third-party integration | Medium | High | Contact before Phase B; have fallback provider list |
| Guardr terms forbid integration | High | Medium | Guardr already conditional; exclude if unresolved |
| Shodan API changes / pricing | Low | Low | BYOK shifts cost to user; cache aggressively |
| Swing UI limitations for modern UX | Medium | Medium | Evaluate JavaFX in Phase D; keep UI logic separate |
| SQLite corruption on crash | Low | High | WAL mode, periodic integrity check, easy backup |
| Java 21 not on user machine | Medium | Medium | Document clearly; jpackage installers Phase 2 |
| Legal liability for unauthorized scans | Low | Critical | Hard enforcement in code + clear ToS/disclaimer |
| GPL-3.0 license conflict (VulnRadar) | Low | High | Legal review; decide CyberTrace license early (DEC-015) |

---

## 16. Acceptance Criteria

| AC-ID | Scenario | Expected Result |
|-------|----------|-----------------|
| AC-1 | Create project → add asset (https://example.com) → no authorization → click Scan | Scan blocked, error "Authorization required" |
| AC-2 | Add authorization (written, responsible: "John Doe", scope: "/") → click Scan | Scan starts, VulnRadar + Shodan queried |
| AC-3 | Scan completes → open Vulnerabilities | Findings listed with severity, evidence, provider badges |
| AC-4 | Same finding from VulnRadar + Guardr → Vulnerabilities view | Single row, sources: "VulnRadar, Guardr" |
| AC-5 | Export SARIF → import to GitHub Security tab | Findings appear correctly mapped |
| AC-6 | Add API key → Settings → Test Connection | Success/failure shown, key never visible in logs/DB |
| AC-7 | Scan with Guardr (if enabled) → 429 quota exceeded | Scan marked PARTIAL, Guardr shows QUOTA_EXCEEDED, others COMPLETED |
| AC-8 | Redirect to private IP (10.0.0.1) | Scan aborted, security event logged, user notified |
| AC-9 | Change language to PT-BR → restart → all UI in PT-BR | Complete translation |
| AC-10 | Close app → reopen → settings/keys/projects persisted | Full state restored |

---

## 17. Implementation Outline (High-Level)

> **Note**: Not a technical design. For Phase D (Architecture).

### Modules
1. **core** — Domain models, validation, authorization, scope
2. **persistence** — SQLite + Flyway, repositories, migration
3. **security** — KeyStore manager, log sanitizer, audit log
4. **provider** — Abstract `ProviderConnector`, implementations: `VulnRadarConnector`, `ShodanConnector`, `GuardrConnector`
5. **orchestration** — `ScanOrchestrator`, queue, progress, failure isolation
6. **correlation** — Finding deduplication, merging, correlation engine
7. **reporting** — `ReportGenerator` (PDF/HTML/JSON/SARIF), templates
8. **ui** — Swing views for 7 sections, i18n, theming
9. **app** — Main, DI (manual or lightweight), lifecycle

### Key Classes (Conceptual)
- `Asset`, `Authorization`, `Scan`, `Finding`, `Evidence`, `ProviderCredential`
- `TargetValidator`, `ScopeValidator`, `AuthorizationEnforcer`
- `ProviderConnector` (interface), `VulnRadarConnector`, `ShodanConnector`
- `ScanOrchestrator`, `ScanQueue`, `ProviderTask`
- `FindingCorrelator`, `FindingMerger`
- `ReportGenerator`, `PdfExporter`, `SarifExporter`
- `CredentialManager` (KeyStore), `AuditLogger`

---

## 18. Open Questions (Blocking)

| ID | Question | Blocking For |
|----|----------|--------------|
| Q1 | **License**: MIT / Apache-2.0 / GPL-3.0 / LGPL-3.0? | Creating LICENSE, first public commit |
| Q2 | **VulnRadar terms**: Allow third-party desktop integration? | Confirming VulnRadar as primary provider |
| Q3 | **Guardr terms**: Allow integration + re-display results? | Including Guardr in MVP |
| Q4 | **Distribution**: Uber-JAR only or jpackage installers MVP? | Build config, release process |

---

## 19. Suggested Next Steps

1. **Resolve blocking questions (Q1-Q4)** with proprietário
2. **Spike**: Test VulnRadar API (auth, scan, poll, findings) — validate format/latency
3. **Spike**: Test Shodan host lookup — validate data richness
4. **Phase D**: Architecture review — finalize module boundaries, DI, threading model
5. **Phase B**: UI Design — `$frontend-design-codex` for 7 sections + design system
6. **Phase C**: Design documentation — `$design-doc-to-ui` for implementation handoff
7. **Implementation**: Begin with core + persistence + VulnRadar connector

---

## 20. Appendix: Glossary

| Term | Definition |
|------|------------|
| **Asset** | A domain, URL, or IP address registered for scanning |
| **Authorization** | Explicit permission record allowing scan of an asset within defined scope |
| **Passive Scan** | Analysis without sending attack payloads (headers, TLS, content, DNS, etc.) |
| **Active Scan** | Analysis sending attack payloads (SQLi, XSS, CMDi, etc.) — opt-in only |
| **Finding** | A security issue identified by a provider, with evidence and severity |
| **Correlation** | Merging findings from multiple providers that represent the same underlying issue |
| **SARIF** | Static Analysis Results Interchange Format — standard for tool interoperability |
| **BYOK** | Bring Your Own Key — user provides their own API credentials |
| **Scope** | The boundaries of what is authorized to be scanned (paths, depth, redirects) |