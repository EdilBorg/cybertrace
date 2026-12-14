# AGENTS.md — CyberTrace Agent Instructions

## Project Identity

- **Name**: CyberTrace
- **Repository**: https://github.com/EdilBorg/cybertrace
- **Branch**: `main`
- **Phase**: A — Product Specification (complete)
- **Next Phase**: B — UI/UX Design (pending approval)

## Objective

Build a Java 21 desktop application for authorized security analysis of websites and public assets, orchestrating external cloud providers (VulnRadar, Shodan, conditionally Guardr) without local scanners.

## Planned Stack (Subject to Phase D Review)

| Layer | Technology | Notes |
|-------|------------|-------|
| Language | Java 21 (LTS) | |
| UI | Swing (tentative) | JavaFX under evaluation in Phase D |
| Build | Gradle (Kotlin DSL) | |
| HTTP | Java HttpClient (JDK 11+) | |
| JSON | Jackson | |
| Database | SQLite (JDBC) + Flyway | |
| Testing | JUnit 5 | |
| Logging | SLF4J + Logback | |
| PDF | OpenHTMLtoPDF | |

## Hard Constraints (Immutable — Require Explicit Approval to Change)

1. **No Docker** — Desktop app only
2. **No local scanners** — No ZAP, Nuclei, or any local scanning engine
3. **No OWASP ZAP local** — No embedding or calling ZAP locally
4. **No server component in MVP** — Pure client-side desktop
5. **No remote database dependency** — Local SQLite only
6. **No plaintext secrets** — API keys encrypted in Java KeyStore (PKCS12)
7. **No scans without authorization** — Every asset requires valid authorization record
8. **No active scanning in MVP** — Passive only (headers, TLS, content, DNS, cookies, secrets, etc.)
9. **No provider coupling** — Failure of one provider must not destroy results from others
10. **No infrastructure intelligence as vuln confirmation** — Shodan data labeled separately
11. **No implementation in Phase A** — This phase is specification only

## Security Rules

- **Target validation**: HTTPS only, block localhost/private/link-local/reserved IPs, DNS rebinding protection
- **Authorization enforcement**: Hard gate in `ScanOrchestrator` — scan blocked without valid auth
- **Active scan**: Disabled by default, requires double confirmation (separate from auth)
- **Credential storage**: Java KeyStore (PKCS12) with PBKDF2-derived master password
- **Log sanitization**: All HTTP bodies sanitized (API keys, tokens, Authorization headers, cookies)
- **Audit log**: Append-only, HMAC-chained, tamper-evident
- **Consent**: Granular per-provider, per-asset, revocable
- **Data minimization**: No PII sent to providers; no telemetry

## Git Rules

- **Branch**: `main` only for Phase A; feature branches for implementation phases
- **Commits**: Conventional commits (`docs:`, `feat:`, `fix:`, `refactor:`, `test:`, `chore:`)
- **No force push** — `git push --force` prohibited
- **No secrets in history** — Pre-commit hook to scan for keys/tokens
- **Signed commits** — Recommended for maintainers
- **PR required** — All changes via PR with review (even self-review)

## Documentation Rules

- **All decisions in `docs/decisions/APPROVED-DECISIONS.md`** — Immutable once approved
- **Open questions in `docs/research/OPEN-QUESTIONS.md`** — Track blockers
- **Provider research in `docs/research/PROVIDER-RESEARCH.md`** — Source-linked
- **Security requirements in `docs/research/SECURITY-REQUIREMENTS.md`** — Testable
- **PRD in `docs/product/PRD.md`** — Single source of truth for requirements
- **No implementation docs in Phase A** — Architecture in Phase D

## Phase Approval Process

```
Phase A (Spec) → Owner approval → Phase B (Design)
Phase B (Design) → Owner approval → Phase C (Design Docs)
Phase C (Design Docs) → Owner approval → Phase D (Architecture)
Phase D (Architecture) → Owner approval → Phase E (Implementation)
```

**No phase starts without explicit owner approval of previous phase deliverables.**

## Prohibited Actions Without Approval

- ❌ Writing any Java code (classes, interfaces, main, tests)
- ❌ Creating Gradle project / `build.gradle.kts`
- ❌ Installing dependencies
- ❌ Running scans against real targets
- ❌ Creating database schemas / running migrations
- ❌ Implementing UI components
- ❌ Creating Docker files / CI pipelines
- ❌ Changing approved decisions (DEC-XXX)
- ❌ Adding providers not in PRD

## Allowed Actions in Phase A

- ✅ Research providers (documented in PROVIDER-RESEARCH.md)
- ✅ Write/update PRD and research docs
- ✅ Identify open questions
- ✅ Record approved decisions
- ✅ Prepare repository structure
- ✅ Commit and push documentation

## Key Files to Reference

| File | Purpose |
|------|---------|
| `docs/product/PRD.md` | Requirements specification |
| `docs/decisions/APPROVED-DECISIONS.md` | Immutable decisions |
| `docs/research/OPEN-QUESTIONS.md` | Blockers needing resolution |
| `docs/research/PROVIDER-RESEARCH.md` | Provider technical details |
| `docs/research/SECURITY-REQUIREMENTS.md` | Security/privacy specs |

## Next Phase Triggers

Phase B (Design) begins when:
1. Owner approves PRD (this document set)
2. Blocking questions (Q1-Q4 in OPEN-QUESTIONS.md) resolved
3. License decided (DEC-015)

Phase B will use: `$frontend-design-codex` skill for UI/UX design.