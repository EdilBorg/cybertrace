# CyberTrace

> **Status**: 📋 **Phase A — Product Specification**  
> This repository contains the product specification and research for CyberTrace. **No functional code exists yet.**

CyberTrace is a planned Java 21 desktop application for authorized security analysis of websites and public assets. It operates as a client and orchestrator of external cloud-based analysis providers (VulnRadar, Shodan, conditionally Guardr).

## Vision

Enable security professionals, system administrators, and developers to:
- Register projects and assets with explicit authorization records
- Orchestrate remote security scans from external providers
- Correlate and deduplicate findings across providers
- Generate professional, auditor-ready reports (PDF, HTML, SARIF, JSON)
- Manage credentials securely — no local scanners required

## Current Phase: A — Specification

| Phase | Focus | Status |
|-------|-------|--------|
| **A** | Discovery, requirements, PRD, provider research | ✅ Complete |
| B | UI/UX design, design system | ⏳ Pending approval |
| C | Design documentation, implementation handoff | ⏳ Pending |
| D | Architecture review, technical design | ⏳ Pending |
| E | Implementation | ⏳ Pending |

## Documentation

| Document | Description |
|----------|-------------|
| [`docs/product/PRD.md`](docs/product/PRD.md) | Product Requirements Document — full specification |
| [`docs/research/PROVIDER-RESEARCH.md`](docs/research/PROVIDER-RESEARCH.md) | Provider analysis: VulnRadar, Shodan, Guardr |
| [`docs/research/SECURITY-REQUIREMENTS.md`](docs/research/SECURITY-REQUIREMENTS.md) | Security and privacy requirements |
| [`docs/research/OPEN-QUESTIONS.md`](docs/research/OPEN-QUESTIONS.md) | Open decisions blocking implementation |
| [`docs/decisions/APPROVED-DECISIONS.md`](docs/decisions/APPROVED-DECISIONS.md) | Immutable approved decisions |

## Planned Stack (Phase D Review)

- **Language**: Java 21 (LTS)
- **UI**: Swing (tentative — JavaFX under evaluation)
- **Build**: Gradle (Kotlin DSL)
- **HTTP**: Java HttpClient (JDK 11+)
- **JSON**: Jackson
- **Database**: SQLite (JDBC) + Flyway migrations
- **Testing**: JUnit 5
- **Logging**: SLF4J + Logback
- **PDF**: OpenHTMLtoPDF

## Hard Constraints (Immutable)

- ❌ No Docker
- ❌ No local scanners (ZAP, Nuclei, etc.)
- ❌ No OWASP ZAP local
- ❌ No server component in MVP
- ❌ No remote database dependency
- ❌ No plaintext API keys
- ❌ No scans without explicit authorization
- ❌ No active scanning in MVP (passive only)

## Provider Status

| Provider | Role | Status |
|----------|------|--------|
| **VulnRadar** | Web vulnerability scanning (905+ passive checks) | ✅ Primary — pending terms confirmation |
| **Shodan** | Infrastructure intelligence (ports, certs, CVEs) | ✅ Complementary — BYOK |
| **Guardr** | Security headers + config scanning | ⚠️ Conditional — terms not validated |

## License

**Pending decision** — see [OPEN-QUESTIONS.md#q1-licença-do-projeto](docs/research/OPEN-QUESTIONS.md#q1-licença-do-projeto)

## Contributing

This project is in specification phase. Implementation will begin after Phase A approval and Phase B/C design completion.

## Contact

- Repository: https://github.com/EdilBorg/cybertrace
- Owner: EdilBorg