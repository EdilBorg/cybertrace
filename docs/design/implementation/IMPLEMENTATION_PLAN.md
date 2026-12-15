# CyberTrace — UI Redesign Implementation Plan

> **Status**: Proposed Phase B implementation plan. **Documentation only — no code has been changed.** Start only after owner approval of `DESIGN_SYSTEM.md`, `SCREEN_SPECS.md`, `VISUAL_ACCEPTANCE.md`, and this plan.  
> **Scope**: Swing UI presentation and presentation wiring only, delivered in small PR-sized tasks.  
> **Companions**: `docs/design/system/DESIGN_SYSTEM.md`, `docs/design/system/VISUAL_ACCEPTANCE.md`, `docs/design/screens/SCREEN_SPECS.md`, `docs/design/audit/VISUAL_DIAGNOSIS.md`.

---

## 1. Scope and Guardrails

### In scope
- Theme tokens and FlatLaf defaults; shared UI components and icons.
- Application shell, sidebar/top bar, navigation behaviour, and keyboard/focus support.
- All seven views: Dashboard, Analisar Site, Sites, Vulnerabilidades, Histórico, Relatórios, Configurações.
- Explicit empty/loading/error/filter-empty/partial-failure/auth states, Portuguese copy, and honest disabled states.
- UI/component tests and evidence captures required by `VISUAL_ACCEPTANCE.md`.

### Out of scope / immutable boundaries
- No changes to domain logic, `ScanOrchestrator`, authorization rules, provider adapters, persistence schema/migrations, active-scan policy, or credential cryptography.
- No new providers, no active scanning, no local scanners, no server component, no remote database, no telemetry, and no plaintext secrets.
- UI must not call provider APIs directly; use existing application/persistence services. If a required application API does not exist, leave the control disabled with a clear explanation and open a separate approved task — never fabricate state or bypass the authorization gate.
- Keep the existing stack and dependencies (Java 21, Swing, FlatLaf, MigLayout, Batik, JUnit 5, Mockito, AssertJ). No new dependency without explicit approval.
- Work only after approval. No commits/pushes are implied by this document; current design changes remain uncommitted until requested.

---

## 2. Execution Model and Definition of Done

- **One small task or milestone slice per PR.** Use conventional commits (`feat:`, `fix:`, `refactor:`, `test:`, `docs:`); keep `main` protected and PR-reviewed.
- **Test first for component contracts.** Add/extend JUnit tests before or with each fix for card header slots, button sizing/paint assumptions, badge preferred width, icon pixels, input/password states, table selection/priority/state panels, and modal focus/keyboard behaviour.
- **Commands for every task**: run `./gradlew test` (or the focused `:cybertrace-ui:test` / affected module tasks while iterating), then `./gradlew :cybertrace-app:run` for manual checks where the change is visible. Report both results.
- **Visual fixture evidence**: use the deterministic fixture harness from `F0` for state captures; never hardcode sample data into production code. Follow `VISUAL_ACCEPTANCE.md` §2.
- **No dead controls**: any visible action must be wired to an existing service or disabled with visible helper/tooltip text. No fabricated counts, statuses, quotas, paths, timestamps, files, findings, or evidence.
- **No regression of security UX**: preserve the authorization hard gate, passive-only default, separate active-scan confirmation path, Guardr pending-terms state, and sanitized evidence display.
- **Definition of Done for a task**:
  1. Relevant component/behaviour tests pass; existing tests still pass (or an intentional obsolete defect test is updated with justification).
  2. No raw colour/font literals added outside theme classes; no emoji used as product icons.
  3. Manual checks at the task's affected screens and `900x600`, `1280x800`, `1366x768`, and `1920x1080` where applicable; no clipped controls or page horizontal scroll.
  4. Keyboard/focus and accessible names checked for new/changed controls.
  5. Mapped acceptance criteria from `VISUAL_ACCEPTANCE.md` are satisfied; known gaps are recorded, not hidden.
  6. No out-of-scope production behaviour changed.

**Stop conditions**: if a task needs a new backend/application API, schema change, security-policy change, provider behaviour, or a new dependency to meet an acceptance check, stop and document the missing piece. Keep the UI honest (disabled/explained) rather than expanding scope.

---

## 3. Delivery Milestones

1. **M0 — Inventory** (`F0`): lock down wiring reality, test seams, and fixture harness.
2. **M1 — Foundations** (`F1`–`F8`): tokens/defaults, icons, core components, feedback/workflow primitives, tables/filters, shell.
3. **M2 — Screens** (`S1`–`S8`): Dashboard, Analisar Site (staged), Sites, Vulnerabilidades, Histórico, Relatórios, Configurações.
4. **M3 — Verification** (`V1`–`V2`): cross-screen polish, full acceptance evidence, and sign-off package.

Each milestone ends with a green test run and a manual smoke pass before the next begins.

---

## 4. Foundation Tasks

| ID | Deliverable | Main areas | Depends | Acceptance / verification |
|----|-------------|------------|---------|---------------------------|
| **F0** | Wiring map, baseline checks, deterministic fixture/rendering harness and failing contract tests for documented P0 defects. Identify every screen service and every currently inert/dead control. | `docs/design/audit/` evidence notes; UI tests/test fixture code only; no production redesign yet | Approval | `./gradlew test` baseline recorded; each screen has an API or explicit disabled-state plan; fixtures cover §2.1; failing tests reproduce P0 card/button/badge/icon defects without using production fake data. |
| **F1** | Complete theme tokens and FlatLaf defaults: derived tokens (`accent-action` family, `accent-danger`, `bg-hover`, `bg-inset`, `border-hover`, `border-row`, `text-placeholder`, `overlay`, `focus-ring-soft`), type presets, spacing/radius, scrollbar/selection/tooltip/table/tab defaults. | `CTColors`, `CTSpacing`, `CTTypography`, `CTTheme` | F0 | Token/contrast unit tests; no raw colour/font use in components; themed scroll panes show no grey bands/default-blue selection; `VA-G05`, `VA-G12` groundwork. |
| **F2** | Fix `CTIcon` colour substitution, caching, visible failure handling; bundle the complete required icon set; add rendering contract test. | `CTIcon`, `resources/icons/**` (new assets if needed), tests | F1 | Icons render non-transparent pixels at 16/18/20/24px in semantic colours; failure is visible in tests; required set from design system available; `VA-G11`. |
| **F3** | Rebuild `CTButton` and `CTBadge`: auto preferred size from fonts/icons/padding, single coherent paint, variants/states/loading/focus, accessible names; positive-width rounded tinted badges with tooltips. | `CTButton`, `CTBadge`, tests | F1, F2 | No fixed 100px or 0-width widths; variants and disabled/loading/focus behave; no text clipping/double paint at long labels; `VA-G04`, `VA-G05`, `VA-G06`. |
| **F4** | Rebuild inputs and selection controls: `CTTextField` single border/visible placeholder/error/focus, `CTPasswordField` masked value + eye/eye-off toggle, checkbox/radio/radio-card components aligned to spec. | `CTTextField`, `CTPasswordField`, new/updated shared selection components, tests | F1, F2 | Labels align consistently; one border; placeholder is not a tooltip/prefill; password reveal accessible and masked by default; keyboard/focus states visible; `VA-G04`, `VA-G06`, `VA-G07`. |
| **F5** | Fix `CTCard`/add `CTPageHeader` and state panels (`CTEmptyState`, `CTLoadingState`, `CTErrorState`): distinct header/content/footer slots, painted 8px radius, content API, actionable empty states, skeleton loading, inline retry errors. | `CTCard`, `CTPageHeader` (new), state panel components, migrate current callers that use card layout incorrectly | F1, F3, F4 | Every card title visible; no duplicate `BorderLayout.NORTH`; callers use content API; state panels are not table rows; `VA-G04`, `VA-G09`. |
| **F6** | Feedback/workflow primitives: focusable `CTTabbedPane` with arrow keys/ring; accessible `CTModal` with trap/restore/bounded body; `CTToast`, tooltips, stepper/progress rows, code viewer, and pagination with real state semantics. | Existing/new components in `cybertrace-ui/.../component/`, tests | F2, F3, F4, F5 | Tabs focusable/navigable; modal focus trap/Escape/restore and maximum bounds; stepper/progress states truthful; code viewer sanitized/empty state; pagination disabled at bounds and hidden when empty; `VA-G06`, `VA-G07`, `VA-G09`, `VA-G13`. |
| **F7** | Filter and table system: visible wired `CTFilterBar` with labelled filters/chips/count/wrapping; `CTTable` with subtle selection + left red bar, full headers, mono/numeric alignment, priority columns, internal horizontal scroll, state-panel slot, icon actions and keyboard open. | `CTTable`, `CTFilterBar` (new if not present), tests | F3, F4, F5, F6 | No full-row red selection, no emoji action glyphs, no clipped/ambiguous headers at tested widths; empty/loading/error states render inside table container; only table may scroll horizontally; `VA-G02`, `VA-G04`, `VA-G08`, `VA-G09`. |
| **F8** | Shell rebuild: full-height sidebar with brand monogram, grouped fixed nav, 224/64 collapse behaviour + tooltips/focus; content-area top bar with page title/context/actions; default window `1280x800`, minimum `900x600`, breakpoint at `1100px`. | `MainFrame`, `CTSidebar`, navigation component/controller, tests | F2, F5, F6, F7 | All 7 sections reachable and titled; compact boundary works; sidebar/top bar have no duplicate brand or focus removal; no clipped nav/status at `900x600`; `VA-G03`, `VA-G06`, `VA-G07`. |

---

## 5. Screen Tasks

| ID | Deliverable | Main areas | Depends | Acceptance / verification |
|----|-------------|------------|---------|---------------------------|
| **S1** | **Dashboard**: 4 KPI cards from real services or `—`, severity distribution with honest empty panel, compact recent activity, truthful provider status cards linking to Settings → Fornecedores; remove hardcoded statuses/quotas and 7-column grid. | `DashboardView`, view model/presenter wiring as available | F5, F6, F7, F8 | Matches §5.1 of `VISUAL_ACCEPTANCE.md`; populated/empty/loading/error/partial-provider states verified; responsive KPI/layout checks pass. |
| **S2** | **Analisar Site — steps 1–2**: 4-stage stepper shell, configurable form card grid, URL validation checklist, auth gate card with real state, scope editors, providers/profile selection, sticky summary rail/footer, confirm step with auth re-check. Disable/explain anything without a backing service. | `AnalyzeSiteView` and supporting components/models; bind existing validation/auth APIs | F4, F5, F6, F8 | URL/auth invalid blocks Continue with visible reason; scope/profile/provider controls work as specified; no blank right panel/fixed split; responsive stacking at `900x600`; active scan remains disabled; `VA-G03`, `VA-G08`, `VA-G13`. |
| **S3** | **Sites**: mount and wire search/filter bar with chips/count, responsive table priority, selection + bulk bar/confirmations, add-website modal validation, detail sheet/modal with real metadata and auth-gated actions, wired pagination or honest disabled state. | `SitesView`, supporting models/dialogs, tests | F4–F8 | Matches §5.3; empty/loading/error/filter-empty/selection/auth-invalid states verified; no hidden toolbar/bulk bar; `VA-G02`, `VA-G06`–`VA-G09`, `VA-G13`. |
| **S4** | **Vulnerabilidades**: labelled filter bar/chips/count, priority table with readable severity/status badges, finding detail modal with metadata, sanitized evidence/recommendation viewers, source/infrastructure labeling, and status-save flow if persistence exists (otherwise disabled/explained). | `VulnerabilitiesView`, detail components, tests | F4–F8 | Shodan data labeled as infrastructure not confirmation; detail modal keyboard/focus/bounds pass; partial-provider/empty/loading/error/filter-empty verified; no fabricated content; `VA-G07`–`VA-G10`, `VA-G13`. |
| **S5** | **Histórico**: wired period/provider/status/asset filters, responsive operations table, sanitized operation detail modal with Request/Response code viewers, copy actions, and pagination from real data or disabled explanation. | `HistoryView`, supporting components/tests | F4–F8 | No unredacted secrets in any UI/fixture/capture; detail viewer internal scroll, fixed header/footer, empty/load/error states pass; responsive/toolbar wrap verified; `VA-G02`, `VA-G06`, `VA-G09`, `VA-G13`, `VA-G14`. |
| **S6** | **Relatórios**: reports list with real actions/confirmation; wizard modal that actually opens, with 4 steps, scope/period/filter validation, `CTIcon` format cards (Markdown disabled “Fase 2”), generation options, generating/error state, and real result files/download; delete confirmation. | `ReportsView`, wizard components, tests | F1–F8 | Wizard open/close/focus trap works; no emoji/placeholder rows/fake files; unsupported report operations remain disabled with reason; empty/loading/error/partial failure verified; §5.6 passes. |
| **S7** | **Configurações**: 5 focusable tabs with scrollable content; provider cards with masked key/reveal/test/save/status states; Guardr pending terms; analysis defaults with active scan disabled; honest interface options; advanced real paths/sizes and destructive confirmations; Logs tab with protected security log; copy fixes. | `SettingsView`, supporting panel components, tests | F4–F8 | No “por defecto” or fake “Conectado” data; tabs keyboard/scroll work; dirty/save/error states clear; destructive actions require confirmation with Cancel default; responsive forms at `900x600`; §5.7 and settings state matrix pass. |
| **S8** | **Analisar Site — steps 3–4**: per-provider progress/status, cancel confirmation/state, isolated failure/quota handling, results summary/top findings, partial-result preservation, and auth-expiry guidance; bind only to existing orchestrator/application APIs. | `AnalyzeSiteView` execution/results panels, application service adapters, tests | S2, S7, F6 | No fabricated percentage/results; failure of one provider does not erase others; cancellation/results/a11y states work; authorization gate remains enforced; §5.2 passes. If APIs are missing, stop and agree a separate task before enabling actions. |

---

## 6. Verification Tasks

| ID | Deliverable | Depends | Acceptance / verification |
|----|-------------|---------|---------------------------|
| **V1** | Cross-screen polish: centralize/fix Portuguese strings in bundles, remove dead/ambiguous labels, verify DPI/reduced-motion/long-content handling, keyboard/tab order and accessible names across all screens, and resolve P1 layout issues. | All F and S tasks | Full keyboard/contrast/copy/responsive scripts in `VISUAL_ACCEPTANCE.md` §6–§7 pass; no `por defecto`, raw keys, emoji control icons, or clipped labels; `./gradlew test` green. |
| **V2** | Acceptance evidence and sign-off: run the capture matrix with synthetic fixtures; compile evidence manifest; update the acceptance record with per-screen results and any waiver; run visual-parity scoring only if approved reference images and `ui-run.json` exist (otherwise record the blocker explicitly). | V1 | All `VISUAL_ACCEPTANCE.md` rows either Pass with evidence or explicitly blocked/waived; no P0 open; owner sign-off requested. Do not claim acceptance from partial captures. |

---

## 7. Risks and Mitigations

| Risk | Mitigation |
|------|------------|
| Existing application APIs do not expose all required state/actions | F0 maps gaps early; keep controls disabled with explanation; create separate approved service tasks rather than faking data or leaking provider calls into UI. |
| Large redesign becomes a big-bang change | Deliver F1–F8 and one screen per PR/slice; keep existing security/domain behaviour untouched; keep each intermediate state shippable/honest. |
| Swing layout/font metrics regress at breakpoints or DPI scaling | Use layout managers/MigLayout, font-metric preferred sizes, no fixed text widths; test exact `1099/1100` boundary and 100/125/150% DPI; capture matrix. |
| Fixing P0s breaks existing tests or hidden callers | Search all usages of card/button/badge/icon APIs; migrate callers in the same PR; update tests only when they assert broken legacy behaviour and document why. |
| Icon rasterization still fails (`currentColor`/Batik) | Contract tests for non-transparent pixels at all sizes/colours; explicit visible failure test; reuse working bundled assets if needed. |
| Table/filter complexity causes overflow or stale hidden rows | Single scroll owner per axis, explicit column priority, internal table horizontal scroll only, synthetic long-content and filter refresh tests. |
| Security/UX regression in analysis and evidence | Preserve orchestrator gate, passive-only notice, active-scan disabled path, Guardr pending state, credential masking, sanitized evidence; tests plus manual checks in S2/S4/S5/S7/S8. |
| Secrets leak into screenshots or fixtures | Synthetic fixtures only; no real keys/targets; redact evidence; review evidence manifest before commit; no screenshots of live data. |
| Implementation order stalls on S8 integration | S2 and S7 land independently with honest disabled states; S8 begins only after the existing execution API is verified, otherwise a separate follow-up is agreed. |

---

## 8. Start Condition

No task in this plan has started. Begin with **F0** only after explicit owner approval of the design documents and this plan; until then keep changes limited to documentation. The existing P0 visual defects remain open and no acceptance claim is made.
