# CyberTrace — Visual Diagnosis (Current Implementation)

> **Scope**: Phase B visual review of the existing Swing application (`fix/gradle-java21-multimodule`, `c01d5e6`).  
> **Mode**: Documentation only. No Java, no build files, and no runtime assets were changed.  
> **Evidence**: Static inspection of `cybertrace-ui` plus live captures of the running app on X11 at 1366x768 (initial window 928x629; also checked at 1100x700). Screenshots were used only as diagnostic evidence and are not committed.

---

## 1. Executive Verdict

The implementation has a **correct token palette** (`CTColors` matches the approved hex values) and a readable dark base, but the current UI is **not yet the “Industrial Control Room” product described in the design system**. It renders as a generic dark FlatLaf shell with several P0 visual defects, broken component composition, and placeholder content.

**Verdict: not visually releasable.** The palette is preserved; the composition, component rendering, information hierarchy, responsive behaviour, and state honesty need the redesign documented in `DESIGN_SYSTEM.md`, `SCREEN_SPECS.md`, and `VISUAL_ACCEPTANCE.md`.

| Area | Status | Summary |
|------|--------|---------|
| Colour palette | 🟡 Partial | Tokens match hex values, but usage is loud and sometimes inaccessible |
| Typography | 🟡 Partial | JetBrains Mono/Sans hierarchy exists, but buttons clip and headings are inconsistent |
| Card/panel system | 🔴 Broken | Card headers are replaced by separators; radius/shadow promised by spec are absent |
| Buttons/badges/inputs | 🔴 Broken | Clipped/double-painted labels; zero-width badges; unthemed input borders |
| Tables | 🟡 Partial | Data shell works, but selected rows are full red and empty states are table rows |
| Navigation shell | 🔴 Broken | Missing icons; no section title; wasted header/sidebar relationship |
| Responsive layout | 🔴 Missing | Fixed widths/heights produce horizontal and vertical clipping |
| Content honesty | 🔴 Broken | Fake “Conectado” statuses, quotas, and DB size are hardcoded |
| Empty/loading/error states | 🔴 Missing | No real empty-state component; loading/error states do not exist |
| Accessibility | 🔴 Partial | Low-contrast muted text, 3.67:1 white-on-red buttons, removed tab focus |

---

## 2. P0 Findings — Must Fix Before Any Visual Sign-Off

### P0-1. Card headers never render

`CTCard` adds `headerLabel` to `BorderLayout.NORTH`, then immediately adds a `JSeparator` to the same `NORTH` constraint (`cybertrace-ui/src/main/java/com/cybertrace/ui/component/CTCard.java:27-36`). `BorderLayout` keeps only the last component in a region, so the separator replaces the title.

**Observed:** Dashboard “Vulnerabilidades por Severidade” and “Atividade Recente” have no titles; only a thick grey band appears above their content. The same defect affects every card created with `new CTCard("...")` unless a view overrides the layout (only Settings provider cards do that).

**Impact:** Users cannot identify panels; screen specs are unreadable.

### P0-2. Buttons clip and double-paint their labels; icons and text overlap

`CTButton` fixes `preferredSize` to 100x36 (`CTButton.java:48-49`), paints the label/icon itself in `paintComponent` (`CTButton.java:130-143`), and then calls `super.paintComponent(g)` (`CTButton.java:146`), which paints the label/icon again. When both an icon and text are passed, both are centred on the same origin (`iconX = (w - iconWidth) / 2`, text centred separately).

**Observed:**
- “+ Adicionar Website” → clipped to `dicionar Websi`.
- “+ Gerar Relatório” → overlaid/duplicated glyphs.
- “Exportar CSV” → double-painted, looks like `Expportar CSV`.
- Header icon button `☀` renders with a large red focus rectangle.

**Impact:** Primary actions are unreadable at every window size tested.

### P0-3. Badges collapse to zero width and disappear

`CTBadge` calls `setPreferredSize(new Dimension(0, 20))` (`CTBadge.java:53`). In FlowLayout/BoxLayout the badge is given zero width and vanishes.

**Observed:** Provider status chips (“Conectado”) are absent in Settings; only plan/quota text remains. The same defect will hide severity/status badges wherever badges rely on preferred size.

**Additional spec drift:** badges are plain opaque rectangles, not rounded/tinted 15% backgrounds; no radius is painted.

### P0-4. Dashboard and content layouts overflow horizontally

`DashboardView` uses `new GridLayout(1, 7, 16, 0)` (`DashboardView.java:39`) with stat cards fixed to 150px width (`DashboardView.java:102`). Seven cards need ~1150px, but the content area at the observed 928–1100px window widths is only ~690–860px after the 240px sidebar.

**Observed:** only 4 of 7 KPI cards visible at 928x629; only 6 visible at 1100x700; a page-level horizontal scrollbar appears below the dashboard. The provider row is pushed below the fold.

### P0-5. Icons are invisible

`CTIcon` rasterizes SVGs containing `stroke='currentColor'` through Batik; on any failure it catches the exception and returns a transparent image (`CTIcon.java:127-148`). The rasterizer also never substitutes a concrete stroke colour before transcode.

**Observed:** no sidebar icons, no header icon glyphs from `CTIcon`, and no icon meaning in empty tables. Navigation is text-only.

### P0-6. Fake data presented as live state

Hardcoded values are rendered as real system state:
- Dashboard provider cards: “Conectado”, “23/25 scans”, “87/100 queries” (`DashboardView.java:191-194`).
- Settings providers: “Conectado”, “23/25 scans”, “87/100 queries” (`SettingsView.java:73-78, 130-135`).
- Advanced: “Tamanho BD: 12.4 MB” (`SettingsView.java:371`).

**Impact:** This violates product trust and the no-fabricated-data rule; all unknown values must be `—` / “Não configurado” until loaded from a real source.

### P0-7. Reports wizard does not open

`ReportsView.startWizard()` looks for a `CardLayout` on `getParent()` (`ReportsView.java:91-97`), but the parent is a `BorderLayout` container. The wizard panel remains hidden behind the “list” card or never receives the show call. The main button therefore appears inert.

---

## 3. P1 Findings — Visual and Structural Issues by Area

### 3.1 Application shell and sidebar

- No explicit default window size or `pack()`; frame opens at 928x629 despite a 900x600 minimum (`MainFrame.java:50-59`). Content is cramped immediately.
- The 48px header spans the full width and repeats “CyberTrace” directly above the sidebar (`MainFrame.java:90-120`); there is no section title, breadcrumb, or page action region.
- Header actions are text glyphs (`☀`, `↻`) rather than `CTIcon`; no accessible name contract beyond tooltips.
- Sidebar has no brand mark, no section grouping, no collapse control, and - because of the icon defect - no icons. The active row changes background but the specified 3px red left bar is not visibly readable.
- `CTSidebar` sets `list.setFocusable(false)` (`CTSidebar.java:41`), removing keyboard navigation from the primary navigation control.
- `CTTabbedPane` also disables focus (`CTTabbedPane.java:17`) and paints no focus indicator (`CTTabbedPane.java:63-66`).

### 3.2 Cards and surfaces

- `CTCard` has square 1px borders, no radius or elevation, despite `DESIGN_SYSTEM.md` specifying `radius-md` and shadows (`CTCard.java:20-45`).
- After the header bug, a thick grey separator band acts as a pseudo-header; in Analyze and Settings this appears as repeated grey horizontal strips.
- Settings provider cards replace the outer `BorderLayout` and add their own headers (`SettingsView.java:44-60, 101-117, 158-174`), producing a second inconsistent card anatomy and stray/unmanaged legacy children.
- Dashboard chart card is a literal text placeholder: “Gráfico de barras horizontais” (`DashboardView.java:145-158`).
- Cards do not define header actions, descriptions, or loading/error slots; every caller hand-builds header-like rows.

### 3.3 Buttons, inputs, badges

- `CTButton` has no loading state, no ellipsis/overflow policy, no auto-width sizing, no icon/text gap, and no variant distinction between PRIMARY and DANGER (both fill red).
- Disabled state exists, but fixed size means disabled long labels still clip.
- `CTTextField` wraps a bordered `JTextField` inside another bordered wrapper (`CTTextField.java:46-49, 62-66`), causing double borders and uneven padding. Placeholder text is set as `ToolTipText` rather than visible placeholder (`CTTextField.java:90`); the initial text in `AnalyzeSiteView` is actual text, not a placeholder.
- Form labels are placed in `BoxLayout.Y_AXIS` without a consistent alignment contract; labels/fields appear centred or left/right shifted depending on parent layout (visible in Analyze scope and Settings `API Key`).
- `CTPasswordField` uses emoji glyph buttons (`👁`, `🙈`) with no accessible names and no focus ring styling (`CTPasswordField.java:52-58, 89-93`); Settings does not use `CTPasswordField` at all for API keys.
- `CTBadge` uses a lightness-based tint helper instead of 15% alpha overlay (`CTBadge.java:27-33`) and has square corners.

### 3.4 Tables

- `CTTable` paints the entire selected row in accent red with white text (`CTTable.java:34-35, 62-63, 129-130`). The spec requires selected row `bg-surface` plus a 3px left accent bar. Full-row red is visually aggressive and competes with primary actions.
- Empty states are implemented as ordinary table rows:
  - Sites: `"Nenhum website registado"` in a row with an unchecked checkbox (`SitesView.java:88-91`).
  - Vulnerabilities: `"Nenhuma vulnerabilidade encontrada"` placed in the Título column (`VulnerabilitiesView.java:102-105`).
  - History: `"Histórico vazio"` placed in Fornecedor with an em dash in Timestamp (`HistoryView.java:78-81`).
  - Reports: `"Nenhum relatório gerado"` in the Nome column (`ReportsView.java:49-52`).
- Column widths are mostly fixed preferred widths without priority or responsive hiding; at 1100px headers truncate to “Seve...”, “Conf...”, “Fornec...”, and “Histórico v...” rows clip.
- `CTTable.ActionCellRenderer` uses emoji glyphs `✎` and `🗑` (`CTTable.java:153-167`), not the icon system.
- No loading, error, filter-empty, or pagination state contracts exist; pagination buttons are unwired stubs.

### 3.5 Analyze Site

- No page title, no stepper, no stage indicator. The initial state is a split pane with a permanently visible empty right panel (`rightPanel` 400px at `AnalyzeSiteView.java:190-194`) that consumes almost half of the content width and shows only black background.
- `JSplitPane` divider is fixed at 600 (`AnalyzeSiteView.java:234-238`); with the sidebar, at 1100px width the left form is compressed below usable width and fields/labels clip.
- Left scroll pane is created without theming (`new JScrollPane(leftPanel)`), exposing default FlatLaf grey bands between cards.
- Authorization is a permanent warning card (“Nenhuma autorização registada…”) with no bound state model; the CTA does nothing.
- Scope uses two `FlowLayout` rows with labels inside the same row as fields (`AnalyzeSiteView.java:75-107`); at narrow widths controls wrap unpredictably or clip.
- Providers and profile are plain checkboxes/combo, not selection cards with descriptions/states. Guardr is disabled as required, but the warning is not visually separated.
- Active-scan notice overlaps/crowds bottom actions at narrow widths; primary `Iniciar Análise` sits at the bottom of the left scroll content, not in a sticky action bar (`AnalyzeSiteView.java:155-180`).
- Progress panel is hidden by default and shows only progress bars once started; results panel is never populated (`AnalyzeSiteView.java:223-231, 260-283`). Per-provider timing, status, cancellation, partial failure, and quota-exceeded visuals are missing.
- Right panel and `progressPanel` are not reset/reflowed on cancel; `reset()` only toggles visibility and a subset of fields.

### 3.6 Sites

- No page title or subtitle.
- Search and authorization filter are built (`SitesView.java:37-47`) but are never added to the visible view: `leftToolbar`/`toolbarPanel` are created and only `toolbar` with the right action is added (`SitesView.java:49-63`). The toolbar shows only a clipped add button.
- Bulk actions bar is created with `setVisible(false)` and never toggled because no selection listener exists (`SitesView.java:115-154`); selection checkboxes are not wired to a model.
- Empty state is a row; action icons are tiny glyph buttons; no detail panel exists (`showDetail` stub at `SitesView.java:165-167`).
- The table is the only content at full stretch, leaving a large undifferentiated empty area with no guidance.

### 3.7 Vulnerabilities

- No page title.
- Filter/search/sort toolbar is assembled as an unlabeled `FlowLayout` cluster; search placeholder renders as a floating label above the field rather than inside it; “Todos” appears twice with no visible field labels; export button sits apart.
- Table has 8 columns with no priority; severity and status columns truncate their own headers (“Seve...”, “Conf...”); confidence/status badge renderers depend on zero-width badges.
- No filter chips, no active filter reset, no result count; pagination is decorative and unwired (`VulnerabilitiesView.java:129-144`; unused local `pagination` panel).
- Empty state is a row; no detail modal exists (`showDetail` stub at `VulnerabilitiesView.java:151-153`).

### 3.8 History

- No page title; filters and export are a single dense left-aligned row; export label is double-painted/clipped.
- Table column headers truncate; the error column is visually indistinguishable from normal text and empty row content is misplaced.
- No detail modal for sanitized request/response (`showDetail` stub at `HistoryView.java:123-125`); no sanitized-state badge.
- Pagination is decorative and unwired (`HistoryView.java:106-120`).

### 3.9 Reports

- No page title; primary action label clipped/overlaid.
- Empty state is a row.
- Wizard does not open (P0-7). Its four step panels are skeletal: no stepper, scope controls, period/filters, real format cards, metadata fields, generation options, or result downloads (`ReportsView.java:99-301`).
- `createFormatCard` calls `card.setLayout(new BorderLayout())` on a `CTCard` and adds children directly instead of using the card content panel (`ReportsView.java:166-188`), conflicting with the card's internal structure. Format “icons” are emoji characters (📄 🌐 {} 🔍).
- No report list actions (download/delete) are wired.

### 3.10 Settings

- No page title. Tabs exist and are legible (active red underline works), but there are only 4 tabs (Fornecedores, Análise, Interface, Avançado) while the screen spec lists 5 including Logs.
- Tab content is not placed in a scroll pane; at 700px height the Guardr card and footer are clipped.
- Provider cards show hardcoded status/quota; badges do not render; API key fields are `CTTextField` with actual “API Key” label treated as field content, no masking, no reveal toggle, no save/test state; no “Último teste”.
- Mixed language/typos: “Perfil por defecto”, “Análise ativa por defecto” (Spanish “por defecto” amid Portuguese), “API Key” instead of “Chave API” where Portuguese is required.
- Logic-heavy “Avançado” tab uses a 180px left label column (`SettingsView.java:499-508`) which overwhelms narrow panels; hardcoded DB size and file path; missing confirmation modals for destructive actions.
- Interface tab controls are plain combos; no preview of density/theme selection.

---

## 4. Spec vs Implementation Comparison

| Spec requirement (`DESIGN_SYSTEM.md` / `SCREEN_SPECS.md`) | Implementation today | Gap |
|---|---|---|
| Colour tokens (`#090909`…`#FF321F` etc.) | Exact hex values in `CTColors.java` | ✅ Token values match; ❌ application of tokens does not follow component rules |
| `CTCard` with `heading-md` header, radius-md, padding | Header replaced by separator; square border; no radius/shadow | ❌ Broken; card anatomy must be rebuilt |
| Buttons 36px with variants, hover/active/disabled/focus, loading | 100px fixed width, double-painted label, overlapping icon+text, no loading | ❌ Class-level defect |
| Badges 15% tint, radius-sm, readable labels | Zero preferred width, square opaque lighten tint | ❌ Invisible and off-spec |
| Tables: selected row `bg-surface` + 3px left bar; mono cells; severity badges | Full-row accent-red selection; empty state as row; fixeds; emoji action glyphs | ❌ Must align selection + empty states + column strategy |
| Input states + label above + visible placeholder | Double border wrapper; label alignment inconsistent; placeholder used as tooltip; initial text instead of placeholder in Analyze | ❌ Components need a single coherent implementation |
| Global layout: header 48px, sidebar 240/64, content padding | Header spans full width with duplicate brand; no section title; sidebar icons blank; no collapse | ❌ Shell must be restructured |
| Sidebar collapsible <1000px, keyboard/tooltips | No collapse behaviour; `JList.setFocusable(false)` | ❌ Missing |
| Dashboard: 4 stats + charts + providers + recent activity | 7 stats in a fixed 7-column grid causing horizontal scroll; chart placeholder; hardcoded data | ❌ Layout and content |
| Analyze: left form + right progress/results, wizard-like steps | Blank fixed right panel; split 600px; no steps/results; permanent warning auth | ❌ Stage model missing |
| Sites: search/filter/add; table; detail panel; bulk bar on selection | Filters not added to view; detail/bulk stubs; clipped add button | ❌ Not functional visually |
| Vulnerabilities: toolbar + table + detail modal with evidence/remediation | Unlabeled cramped toolbar; no modal; empty row | ❌ Missing |
| History: date/provider/status/asset filters + sanitized detail modal | No asset/method filter; no modal; empty row | ❌ Missing |
| Reports: 4-step wizard + format cards + generated reports table | Wizard cannot open; skeletal step panels; emoji cards | ❌ Broken |
| Settings: 5 tabs, provider cards, encrypted key input, quota/status, reset confirmations | 4 tabs, hardcoded statuses, plain key text field, clipped content, no confirmations | ❌ Missing |
| Empty/loading/error states for all 7 sections | Only table rows with placeholder text; no loading/error states | ❌ Missing system |
| All text ≥4.5:1; keyboard focus visible; reduced motion | White on `#FF321F` = 3.67:1; `#6A6A6A` on `#090909` = 3.68:1; tab/sidebar non-focusable; focus removed in tabs | ❌ Accessibility gaps |
| Responsive at 1920/1366/1024/900x600 | No responsive rules; horizontal page scroll and clipping at 928x629 | ❌ Missing |
| Portuguese strings externalized; Portuguese UI | Many inline strings; “por defecto”, “API Key” mixed; unused resources exist | ❌ i18n drift |
| No fabricated data; provider failure isolated | Hardcoded “Conectado”, quotas, 12.4 MB | ❌ Trust violation |

---

## 5. Screen-by-Screen Scorecard

| # | Section | Current visual state | Priority | Key defects |
|---|---------|----------------------|----------|-------------|
| 1 | Dashboard | Dark shells with 4–6 visible stats; no card titles; placeholder chart; scrollbars | P0 | Card header bug, 7-column overflow, fake provider status, placeholder chart |
| 2 | Analisar Site | Compressed split form; empty black right pane; unthemed grey bands; clipped bottom actions | P0 | Fixed 600px split, blank right pane, no steps, permanent auth warning, clipped actions |
| 3 | Sites | Bare table; clipped add button; missing search/filter; empty row; hidden bulk bar | P0 | Toolbar wiring, empty state, bulk bar, clipped CTA |
| 4 | Vulnerabilidades | Cramped unlabeled toolbar; truncated columns; empty row; dead pagination | P0 | Column priority, labels/chips, empty state, detail modal missing |
| 5 | Histórico | Cramped filter row with broken Exportar label; truncated columns; empty row | P1 | Toolbar overflow, labels, detail modal, export button paint bug |
| 6 | Relatórios | Broken primary CTA; empty row; wizard cannot open; emoji format cards | P0 | Wizard show bug, CTA clipping, no stepper, emoji icons |
| 7 | Configurações | Four tabs; cards with titles visible but grey bands; missing badges; clipped bottom; fake values | P0 | Badge width, unused password field, scroll missing, hardcoded data, typo copy, 4 vs 5 tabs |

---

## 6. Root Causes

1. **Component composition bugs** rather than token problems: `BorderLayout` duplicate `NORTH`, fixed preferred sizes, custom paint + `super.paintComponent`, zero-width preferred size.
2. **Layout managers used without width contracts**: `GridLayout(1,7)`, fixed split 600px, `BoxLayout`/`FlowLayout` in narrow panels, no scroll containers where content can exceed height.
3. **Missing state model in views**: no loading/empty/error/ready distinction; empty tables abused as empty state; hardcoded sample data fills the gap.
4. **Design system not enforced at component level**: tokens exist but radius, shadows, focus, selection, hover, spacing, and icon rules live only in Markdown.
5. **Incomplete shell and navigation design**: brand in header instead of sidebar; no page header pattern; icon pipeline unverified; keyboard focus intentionally disabled in sidebar/tabs.

---

## 7. Constraints for the Redesign

The redesign and implementation plan must preserve:
- Java 21 + Swing + FlatLaf; no JavaFX, no web view, no new runtime framework.
- Existing colour identity tokens (base palette from `DESIGN_SYSTEM.md`) with derived accessible action/placeholder/hover tokens documented in `DESIGN_SYSTEM.md`.
- All seven sections, navigation order, Portuguese UI copy (PT-PT/PT-BR), and the safety constraint that active scanning is disabled by default with explicit second confirmation.
- No code changes, commits, or pushes as part of this documentation task.
