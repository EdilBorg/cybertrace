# CyberTrace — Visual Acceptance Criteria

> **Applies to**: Java 21 Swing application (FlatLaf, MigLayout, Batik).  
> **Companions**: `DESIGN_SYSTEM.md`, `SCREEN_SPECS.md`, `audit/VISUAL_DIAGNOSIS.md`.  
> **Status**: Proposed Phase B acceptance gate. No acceptance run has been performed and the current implementation is not accepted (see `audit/VISUAL_DIAGNOSIS.md`).

---

## 1. Purpose and Pass Rule

These criteria translate the design system and screen specifications into testable visual acceptance checks. They are evidence-based: a screen is accepted only when the evidence exists and the relevant checks pass.

A screen passes only when:

1. Every global gate in §3 and every applicable component check in §4 passes.
2. The screen checks in §5 pass for every required state and viewport.
3. No open P0 defect remains; every open P1 defect has an explicit, documented owner waiver.
4. Every visible value/action is backed by a real API/state or is disabled with an explanation. No fabricated status, quota, count, path, timestamp, report, finding, or evidence is present.
5. The evidence package in §2 is complete.

**Non-goals**: This document does not approve active scanning, new providers, domain-logic changes, schema changes, or themes outside the approved dark token set. It does not replace the separate visual-parity scoring audit, which requires approved reference images and a `ui-run.json` manifest per the audit skill.

---

## 2. Required Evidence

### 2.1 Deterministic fixtures

Use synthetic fixtures only. Never use real targets, live scans, real provider keys, or production databases.

| Fixture | Contents |
|---------|----------|
| `empty` | No websites, scans, findings, activity, history, or reports; providers unconfigured; no authorization records |
| `populated` | At least 2 websites, mixed authorization states, scans, all five severity levels, requirements/recommendations, provider states, activity, history, and reports |
| `loading` | Each async screen in loading state with skeleton/indeterminate surfaces |
| `error` | Page-level load failure on each data screen |
| `filter-empty` | Populated data present but active filters match zero rows |
| `partial-provider-failure` | One provider failed/quota-exceeded while others succeed; results preserved and labelled |
| `auth-invalid` | Missing, expired, or unsupported authorization; analysis actions blocked |
| `dead-controls` | Features without a backing API rendered disabled with a visible helper/tooltip |
| `long-content` | Very long domains/URLs, headers, JSON payloads, error messages, titles, and translated labels |
| `sanitized-evidence` | Request/response evidence with redacted secrets, plus an absent-evidence case |

### 2.2 Viewports and environment

| Environment | Mandatory checks |
|-------------|------------------|
| `900x600` | Minimum window, compact shell, vertical scrolling, bounded dialogs, no clipping |
| `1024x768` | Compact shell, reflow, toolbar wrapping, table priority columns |
| `1099x768` and `1100x768` | Exact compact/expanded shell boundary |
| `1280x800` | Default desktop launch size, expanded shell, table column priorities |
| `1366x768` | Primary review size, full populated and state captures |
| `1920x1080` | Wide layout, constrained forms, tables use space without excessive stretching |
| 125% and 150% scaling | Font metrics, focus rings, labels, dialogs, and tables unclipped at `1366x768` and `1280x800` |

Record OS, JDK, commit, display scale, window size, locale, fixture, and screenshot filename for every capture.

### 2.3 Capture coverage

- All 7 screens: `empty`, `populated`, `loading`, `error`, and `filter-empty` where applicable.
- All 7 screens at `900x600`, `1280x800`, `1366x768`, and `1920x1080`.
- `partial-provider-failure` on Dashboard, Analisar Site, Vulnerabilidades, and Relatórios.
- `auth-invalid` on Analisar Site and Sites.
- `dead-controls` on Settings, Relatórios, and any screen with unimplemented actions.
- `long-content` on Sites, Vulnerabilidades, Histórico, Relatórios, and Settings.
- Modal captures at `900x600` and `1366x768`: add website, vulnerability detail, history detail, report wizard, destructive confirmation, and discard/generation confirmation.
- Keyboard-focus captures for sidebar, tabs, buttons, inputs, table rows, and modal controls.
- Reduced-motion check proving no shimmer/spinner/transition loops are active.
- A failed capture is still evidence: record the defect, expected result, and pass/fail result.

### 2.4 Evidence package

Store future acceptance evidence under `docs/design/audit/evidence/` or an agreed external location. Include a manifest with capture metadata and `ui-run.json` when the scoring gate runs. Evidence must contain no secrets or real target data.

---

## 3. Global Acceptance Gates

| ID | Gate | Pass criterion |
|----|------|----------------|
| **VA-G01** | Build and runtime | `./gradlew test` passes; all 7 screens open and navigate without uncaught exceptions, EDT violations, or visible startup flicker; no test is skipped to hide a UI failure. |
| **VA-G02** | No clipping or overflow | No page-level horizontal scrollbar; no clipped labels, buttons, tabs, headers, fields, rows, or dialog actions at any required viewport/DPI; no unthemed grey scroll bands or default-blue selection surfaces. |
| **VA-G03** | Responsive shell | Sidebar is full-height, 224px at `>=1100px` and 64px compact below; top bar is in the content area; padding is 24px at `>=1100px` and 16px below; modals fit within `screen width - 48px` and `screen height - 80px` with scrolling bodies. |
| **VA-G04** | Component integrity | Card titles visible; buttons auto-size and paint once; badges have positive preferred width; icons render visibly; no duplicate `BorderLayout` regions; no unmanaged ghost children. |
| **VA-G05** | Tokens and contrast | All colours/fonts/spacing come from theme classes; no inline hex/`Color` literals in views/components; normal text `>=4.5:1`, large text `>=3:1`, UI boundaries/focus `>=3:1`; primary buttons use `accent-action`/white or an approved compliant pairing; placeholders use `text-placeholder`; `text-muted` is not used for essential text. |
| **VA-G06** | Keyboard and focus | Every interactive control is reachable with Tab/Shift+Tab and activatable with Enter/Space; sidebar and tabs are focusable; tabs/radio groups use arrow keys; focused controls show the 2px `accent-red` ring; Escape closes modals/popovers/detail panels; modal focus is trapped and restored. |
| **VA-G07** | Accessible semantics | Icon-only controls have accessible names and tooltips; inputs have visible labels; tables expose names/headers; modals expose titles and close controls; severity/status uses text plus colour; toasts/errors are accessible and not the sole carrier of required errors. |
| **VA-G08** | State honesty | No hardcoded “Conectado”, quotas, counts, sizes, paths, timestamps, report files, or findings; unknown values are `—` or “Não configurado”; every visible control performs a real action or is disabled with a visible/tooltip explanation; authorization and passive-only gates are enforced; provider failures are isolated. |
| **VA-G09** | State panels and flows | Empty, filter-empty, loading, error, and populated states use dedicated panels, not placeholder table rows; loading uses skeleton/indeterminate surfaces; errors include retry; progress never fabricates percentages; partial results remain available after a provider failure. |
| **VA-G10** | Portuguese copy and localization | UI text is Portuguese in the active locale; no “por defecto”, mixed-language labels, raw resource keys, or clipped/ambiguous abbreviations; date/number formatting follows locale; selected locale loads complete messages with no missing keys. |
| **VA-G11** | Icons | Every required icon renders visible non-transparent pixels at 16/18/20/24px in the assigned colour; no `currentColor` transparency fallback; icon-only controls and action columns use the icon system, not emoji glyphs. |
| **VA-G12** | Scaling and motion | At 100%, 125%, and 150% scaling, no text/control clips and focus rings remain visible; reduced-motion mode disables shimmer/spinner loops and non-essential animation; hover/press changes do not shift layout. |
| **VA-G13** | Security UX gates | Analysis requires a valid authorization record; active scanning is disabled with the required explanation/confirmation path; Guardr remains disabled/pending terms; history/detail evidence shows the sanitized badge and never displays unredacted secrets; no UI flow bypasses the orchestrator gate. |
| **VA-G14** | Safe evidence and fixtures | Test data is synthetic; screenshots/logs/manifests contain no real API keys, tokens, personal data, or live target responses; captures come from deterministic fixtures. |
| **VA-G15** | UI responsiveness | Local interactions respond without visible EDT blocking; provider work is asynchronous and cancellable where specified; no frozen window, dead spinner, or unresponsive modal during loading/error states. |

---

## 4. Component Acceptance Matrix

| Component | Mandatory checks |
|-----------|------------------|
| **Shell (`CTSidebar`, `MainFrame`, top bar)** | Full-height sidebar with brand monogram, fixed nav order, group labels, collapse/expand, active background + 3px red bar, visible icons, compact tooltips; 56px content top bar with page title/context/actions; no duplicate brand/header; keyboard-focusable nav; bottom status line not clipped at `900x600`. |
| **`CTPageHeader` / cards** | Every screen has one title/subtitle/action region; cards show `heading-md` title, optional description/actions, body, and optional footer in distinct slots; 1px border, 8px painted radius, 16px (12px dense) padding; no separator replacing the title; callers use the content API and do not replace the outer layout. |
| **`CTButton`** | Auto-width from font metrics + icon + padding; never fixed 100px; text/icon painted once with an 8px gap; variants Primary/Secondary/Ghost/Danger/Icon-only; default/hover/pressed/focus/disabled/loading states; no clipping; loading prevents double submission; accessible name and tooltip for icon-only. |
| **`CTBadge`** | Positive preferred width from text + padding; 22px height, 4px radius, 11px bold text; 15% tinted semantic background and 35% border; Info/Neutral use `bg-surface`/`text-secondary`; text label always present; long text ellipsis + tooltip only in tables; no zero-width or square opaque badges. |
| **`CTIcon`** | Deterministic colour substitution; visible pixels for every required icon at 16/18/20/24px; failure fails visibly in tests; no silent transparent fallback; correct state colours; decorative/accessible semantics as specified. |
| **Inputs, password, selection** | Visible label above field; one wrapper border; 36px height; visible placeholder; hover/focus/error/disabled/read-only states; error text linked to field; password masked with eye/eye-off accessible toggle and mono text only when revealed; checkbox/radio focus rings; radio cards support arrow keys. |
| **`CTFilterBar`** | Controls mounted and wired; flexible search min 220px; explicit labels for repeated selects; removable active chips and “Limpar filtros”; result count; wraps to two rows below 1100px without clipping; no orphan toolbar panels. |
| **`CTTable`** | Header 36px and complete labels; rows 40px (32/48 density); selected row `bg-surface` + 3px red left bar, never full red; numeric right-aligned mono; URLs/IDs/timestamps mono; priority columns; horizontal scroll only inside table; ellipsis + tooltip; keyboard open/selection; no emoji actions; empty/loading/error panels instead of rows; pagination only with data and correctly disabled. |
| **`CTTabbedPane`** | 44px tabs; 5 Settings tabs; focusable with arrow navigation and visible ring; active underline; disabled state readable; content scrolls vertically and labels never clip; panel background matches the approved surface. |
| **`CTModal`** | Overlay, 12px radius, 560/720/920px sizes; bounded by screen; header/body/footer with scrolling body; focus trap, initial focus, Escape, focus restore; destructive confirmation defaults to Cancel; unsaved-progress protection; close control accessible. |
| **State panels and feedback** | `CTEmptyState`, `CTLoadingState`, `CTErrorState` distinct and first-class; skeleton rows in place of data; error retry; filter-empty copy/action; toasts transient only; progress/stepper shows real status and partial failures; tooltips and copy actions work and are accessible. |
| **Evidence and code viewers** | `bg-inset`, mono 12px, internal horizontal/vertical scrolling, sanitized badge, copy button with accessible name and feedback, explicit empty message; headers/footers stay visible in modal; long payload never expands the page. |

---

## 5. Screen Acceptance Criteria

All seven screens must meet §3 and §4 plus the screen-specific checks below. `SCREEN_SPECS.md` remains the source for exact copy, fields, and column order.

### 5.1 Dashboard
- Page title “Dashboard”, context line, and secondary “Atualizar” with real refresh/loading state; no duplicate brand header.
- Exactly four KPI cards (`Websites`, `Ativos`, `Scans`, `Vulnerabilidades abertas`); values come from real data or show `—`/`0` truthfully; no seven-column grid or fake provider quota.
- Severity distribution has five labelled rows with counts and bars (empty panel when no findings); recent activity is a compact table or dedicated empty panel; loading/error states per card.
- Provider status shows VulnRadar, Shodan, and Guardr with truthful statuses, plan/quota `—` when unknown, and “Configurar” navigation to Settings → Fornecedores; Guardr shows pending terms.
- At `900x600`, KPIs reflow to 2×2, lower cards stack, and there is no page-level horizontal scrollbar.

### 5.2 Analisar Site
- Four-stage stepper (`Configurar`, `Confirmar`, `Executar`, `Resultados`) on all stages; no blank fixed right pane and no fixed 600px split.
- Step 1 includes URL validation checklist (pending until validated), mandatory authorization card, scope editors, providers, profile radio cards, passive-only notice, summary rail, and sticky footer. “Continuar” is disabled with a clear reason until URL and authorization are valid.
- Step 2 shows a read-only summary and re-checks the authorization gate; “Iniciar Análise” is primary and cannot duplicate-submit.
- Step 3 shows per-provider progress/status, elapsed/estimated text only when known, cancellation state, and isolated failures/quota warnings; no fabricated percentages or premature result panel.
- Step 4 shows real summary counts, partial-failure banner when applicable, top findings or honest empty state, and actions to Vulnerabilities/new analysis only when wired.
- Missing/expired authorization, unconfigured providers, and active-scan-disabled states are visible and enforceable; no UI path bypasses the `ScanOrchestrator` gate.

### 5.3 Sites
- Search and authorization filter are mounted, visible, wired, and show removable chips, result count, and filter-empty state.
- Table meets §4 with priority columns (`Domínio`, `Autorização`, `Scans`, `Vulnerabilidades`, `Ações` visible; `Última Análise` and `URL Principal` responsive); selection uses `bg-surface` + left bar.
- Bulk bar appears only when rows are selected, shows the real count, and enables “Analisar Selecionados” only when all selected sites have valid authorization; actions have confirmations/disabled explanations.
- Add Website modal validates HTTPS/public URL and does not auto-analyze; detail sheet/modal shows real site metadata or honest empty sections; analyze/edit/delete actions respect authorization and confirmation rules.
- Empty/loading/error/filter-empty states use dedicated panels; empty table row placeholders are absent.

### 5.4 Vulnerabilidades
- Search and labelled filters (Severidade, Origem, Estado, Website) are visible, wired, and summarized by removable chips with result count.
- Table shows Severidade, Título, Ativo, Origem, Estado, Confiança, 1ª Deteção, and Abrir with priority/responsive rules; severity/status badges carry text and remain readable; headers never truncate ambiguously.
- Detail modal shows metadata with `—` for absent values, sanitized evidence and recommendation viewers with copy actions and honest empty messages, and a status control whose save action reflects real persistence (disabled if unavailable).
- Shodan/infrastructure data is explicitly labeled as provider-sourced infrastructure, never presented as confirmed vulnerability evidence; source remains visible.
- Provider partial failure displays a non-blocking banner while available results remain usable; empty/loading/error/filter-empty states are present.

### 5.5 Histórico
- Period, provider, status, and asset filters are labelled, mounted, wired, and summarized by chips with count; layout wraps without clipping at `900x600`.
- Table shows Timestamp, Fornecedor, Método, Endpoint, Estado, Duração, and responsive Erro; mono alignment/truncation/tooltips follow §4; pagination is wired and hidden when empty.
- Detail modal displays operation metadata, “Conteúdo sanitizado” indicator/explanation, and stacked Request/Response viewers with sanitization, copy actions, loading/error/empty states, and fixed header/footer while the body scrolls.
- No unredacted authorization header, API key, cookie, or token is visible in any table, tooltip, modal, screenshot, or fixture; partial/missing payloads show explicit empty copy.

### 5.6 Relatórios
- Reports list has Nome, Formato, Gerado em, Tamanho, and Ações with real data or complete empty/loading/error states; download and delete actions are wired or disabled with explanation; delete requires confirmation with Cancel default.
- “Gerar Relatório” opens a real modal wizard with four steps (`Escopo`, `Formato`, `Opções`, `Resultado`), stepper/progress, body scrolling, and bounded footer.
- Step 1 validates scope/period/filter selections; Step 2 uses `CTIcon` format cards (no emoji), keeps Markdown disabled as “Fase 2”, and defaults to PDF; Step 3 validates metadata/content options and shows PDF/HTML-only options correctly.
- Generating state shows spinner/progress and prevents duplicate generation/accidental close; errors stay in the wizard with retry/back; result step lists only real files with format/size/download and partial-failure warnings when applicable.
- No report rows, sizes, paths, or download success are fabricated.

### 5.7 Configurações
- Five focusable tabs (`Fornecedores`, `Análise`, `Interface`, `Avançado`, `Logs`); tab content scrolls vertically and matches the dark surface; arrow-key navigation and visible focus rings work.
- Provider cards use consistent `CTCard` anatomy, password field with mask/reveal and accessible names, truthful status/plan/quota/last-test values, dirty/save semantics, loading/error feedback, and Guardr disabled with pending-terms notice and no fabricated “Conectado”.
- Analysis tab exposes profile/timeout/redirect/user-agent and behavior controls; active scanning remains disabled with explanation; values align and wrap at `900x600`.
- Interface tab does not offer unimplemented theme/locale/density choices as active; disabled options have visible explanation; sidebar tooltip/expanded preferences match actual behavior.
- Advanced tab shows real data path/size/last backup or `—`; export/import/backup/reset/history-clear actions are wired or disabled and destructive actions require confirmation with Cancel default.
- Logs tab shows real log path/settings, security log always active and non-disableable, and clear-logs confirmation; no “por defecto” or mixed-language labels anywhere.

---

## 6. Responsive Behaviour Matrix

| Width / condition | Expected result |
|-------------------|-----------------|
| `900x600` | Compact 64px sidebar; 16px content padding; single-column forms; 2×2 KPI grid; toolbars wrap; tables keep priority columns with internal horizontal scroll if needed; pages scroll vertically only; dialog width `<= screen-48`, height `<= screen-80`, body scrolls; no clipped title/actions/footer. |
| `1024x768` | Compact shell and padding per breakpoint; Dashboard KPI/cards reflow; filter bars and modal footers wrap; no page horizontal scroll. |
| `1099x768` / `1100x768` boundary | Exact transition between compact and expanded shell, 16px/24px padding, and compact/expanded behaviours; no intermediate-width clipping or overlap. |
| `1280x800` | Expanded shell; default launch size; four KPI cards may shrink; forms use documented grids; tables use priority columns/internal scroll; dialogs fit. |
| `1366x768` | Expanded shell; Dashboard 4 KPIs with chart/activity 60/40; form/summary layouts per screen spec; all mandatory states captured. |
| `1920x1080` | Expanded shell; tables use available width; forms/settings capped at documented max widths; empty states max 420px; no stretched sparse controls. |
| 125% / 150% scaling | Text/controls reflow from font metrics; labels/buttons/tabs/table headers do not clip; focus rings remain visible; DPI-scaled dialogs remain bounded. |
| Reduced motion | No shimmer/spinner/transition loops; static placeholders still communicate loading; no layout jumps. |

**Overflow rule**: only a table or evidence/code viewer may scroll horizontally inside its own container. The page/content area must never gain a horizontal scrollbar. Scroll panes must never expose FlatLaf default grey/blue surfaces.

---

## 7. Accessibility, Copy, and Safety Verification

### 7.1 Contrast verification
- Verify token pairs used in the build, including `text-primary`/`text-secondary` on `bg-primary`/`bg-card`/`bg-sidebar`, `text-placeholder` on `bg-card`, `accent-action` with white, semantic badge foregrounds on their tinted surfaces, and status/destructive text.
- Minimum ratios: 4.5:1 for normal text, 3:1 for large text and essential UI boundaries/focus indicators. Record computed ratios in the evidence package.
- Verify no white-on-`#FF321F` primary button or essential text in `text-muted` remains.

### 7.2 Keyboard and focus script
1. Tab/Shift+Tab through shell, sidebar, page actions, toolbar, table, detail/modal, and footer in logical order.
2. Activate every button/link/checkbox/radio with Enter/Space; use arrow keys in tabs and radio groups; verify table row Enter/open and selection keys where applicable.
3. Confirm focus rings are visible on dark and tinted surfaces; no focused control loses its ring or shows only a red fill.
4. Open each modal, confirm focus trap/initial focus, Escape/close behaviour, cancel default on destructive dialogs, and focus restoration to the trigger.
5. Verify compact-sidebar tooltips/accessible names and that no hidden/disabled control is reachable as an active action.

### 7.3 Screen-reader and semantics script
- Check accessible names/roles/descriptions for icon-only buttons, inputs (label + error/help), badges/status, tables (name/column headers/selected rows), tabs, steppers/progress, modals, toasts, and code/evidence viewers.
- Confirm colour-independence: severity/status/error always includes text; active nav includes bar/background/position; charts include counts/labels.
- Confirm decorative icons are not announced and the close/copy/reveal/test actions have explicit names.

### 7.4 Copy and locale verification
- Verify every visible string in the active locale (Portuguese default): no raw keys, no “por defecto”, consistent “Chave API”, consistent severity/status terms, and correct pluralization/date/number formatting.
- Verify disabled controls explain why; error, empty, filter-empty, partial-failure, auth, passive-only, sanitized, confirmation, and toast copy matches `SCREEN_SPECS.md`.
- Verify no non-Portuguese fallback flashes on startup and no unimplemented locale/theme option appears active.

### 7.5 Security and privacy verification
- Confirm authorization state is displayed and enforced; active scan is disabled by default with explicit confirmation path; Guardr cannot be enabled without validation; provider failures remain isolated.
- Confirm no UI component reads provider keys from plaintext or logs them; masked values stay masked; evidence shows sanitized state; screen captures/evidence/fixtures contain only synthetic redacted data.
- Confirm no UI control triggers network/provider work on the EDT and loading/error/cancel paths remain responsive.

---

## 8. Sign-Off Record

**Current baseline:** Not accepted. The pre-redesign implementation fails the P0 gates documented in `audit/VISUAL_DIAGNOSIS.md`. The visual-parity scoring audit is blocked until approved reference images and `ui-run.json` exist; this document records the functional/visual acceptance gates that must pass first.

Use this table after implementation and evidence capture. A row may be marked `Pass` only with linked evidence and zero open P0; P1 waivers must name the approver and expiry.

| Area | Empty/Loading/Error | Populated | Viewports & DPI | Keyboard/A11y/Contrast | Copy/Safety | Result |
|------|---------------------|-----------|-----------------|------------------------|-------------|--------|
| Dashboard | Pending | Pending | Pending | Pending | Pending | Not accepted |
| Analisar Site | Pending | Pending | Pending | Pending | Pending | Not accepted |
| Sites | Pending | Pending | Pending | Pending | Pending | Not accepted |
| Vulnerabilidades | Pending | Pending | Pending | Pending | Pending | Not accepted |
| Histórico | Pending | Pending | Pending | Pending | Pending | Not accepted |
| Relatórios | Pending | Pending | Pending | Pending | Pending | Not accepted |
| Configurações | Pending | Pending | Pending | Pending | Pending | Not accepted |
| Cross-screen shell/components | Pending | Pending | Pending | Pending | Pending | Not accepted |

**Waiver log**

| ID / screen | Defect | Severity | Reason | Approver | Expiry | Status |
|-------------|--------|----------|--------|----------|--------|--------|
| — | — | — | — | — | — | — |

**Final acceptance:** Not granted. Requires all rows `Pass`, evidence manifest complete, and owner approval for the implementation/design gate.

