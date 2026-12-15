# CyberTrace — Design System (Swing)

> **Target**: Java 21 Swing desktop application (FlatLaf base)  
> **Visual direction**: Industrial Control Room — calm, precise, dense, trustworthy  
> **Language**: Portuguese UI copy (PT-PT/PT-BR)  
> **Status**: Revised proposal for Phase B approval; supersedes earlier component assumptions where noted. Implementation rules in §12 are mandatory.

---

## 1. Visual Direction

CyberTrace is an **operations console for authorized security analysis**, not a generic card dashboard and not a “hacker terminal” cliché.

**Design principles**
1. **Telemetry over decoration** — data, status, scope, and authorization are the visual hierarchy. No fake charts, fake quotas, or fake “connected” states.
2. **Calm surface, precise accent** — near-black surfaces and thin borders carry the layout; `#FF321F` is reserved for primary action, focus, critical severity, and active indicators. Red never floods a row, a page, or a decorative background.
3. **One next action per region** — each screen has a clear page title, context line, and one primary action. Destructive actions are visually secondary until confirmation.
4. **Dense but breathable** — 40px table rows and 8px spacing grid; information is grouped by task, not by arbitrary card grids.
5. **Swing-honest** — every rule must be achievable with Swing/FlatLaf layout managers and custom painting. Avoid specs that depend on CSS shadows, arbitrary letter-spacing, or web-only responsiveness.

**Signature elements**
- Full-height left navigation rail in `bg-sidebar` with a red monogram block and compact grouped items.
- A slim top bar inside the content area containing page title, one-line context, and page actions (no duplicate brand).
- Crisp 1px outlined panels with 8px corners, compact section headers, and mono telemetry values.
- Severity always expressed as **colored dot/bar + text label**; colour is never the only carrier of meaning.

---

## 2. Colour Tokens

### 2.1 Base identity tokens (preserved)

| Token | Hex | Usage |
|-------|-----|-------|
| `bg-primary` | `#090909` | Window/content background |
| `bg-sidebar` | `#111111` | Sidebar, table header, inset strips |
| `bg-card` | `#151515` | Cards, panels, modal body, inputs |
| `bg-surface` | `#202020` | Elevated/hover surface, neutral badges, disabled controls |
| `border-subtle` | `#303030` | 1px borders, dividers, card edges |
| `accent-red` | `#FF321F` | Focus ring, active nav bar, critical severity, destructive text, emphasis |
| `text-primary` | `#EDEDED` | Headings, primary values, active labels |
| `text-secondary` | `#A5A5A5` | Labels, descriptions, metadata, inactive nav |
| `text-muted` | `#6A6A6A` | Disabled content and non-essential decoration only |
| `status-critical` | `#FF321F` | Critical severity/error |
| `status-high` | `#FF6B35` | High severity |
| `status-medium` | `#F5A623` | Medium severity/warning |
| `status-low` | `#4A90D9` | Low severity |
| `status-info` | `#6B7280` | Chart fill/marker for informational series only |
| `status-success` | `#24B56A` | Success/connected/passed |
| `status-warning` | `#F5A623` | Warning/pending |
| `focus-ring` | `#FF321F` | Keyboard focus indicator |

### 2.2 Derived implementation tokens (new, for accessibility and state clarity)

| Token | Hex | Usage |
|-------|-----|-------|
| `accent-action` | `#C92A1B` | Filled PRIMARY button background (white label passes 5.48:1) |
| `accent-action-hover` | `#D32B1B` | PRIMARY hover (white label passes 5.08:1) |
| `accent-action-pressed` | `#B32618` | PRIMARY pressed (white label passes 6.55:1) |
| `accent-danger` | `#B32618` | Confirmed destructive action fill |
| `bg-hover` | `#262626` | Hover on secondary/neutral controls |
| `bg-inset` | `#0F0F0F` | Code/evidence blocks, input wells, chart plot area |
| `border-hover` | `#404040` | Hover border on inputs and secondary controls |
| `border-row` | `#242424` | Table body horizontal dividers and subtle in-card separators |
| `text-placeholder` | `#8A8A8A` | Input placeholder text (passes ≥4.5:1 on `bg-card`) |
| `overlay` | `rgba(0,0,0,0.72)` | Modal overlay |
| `focus-ring-soft` | `rgba(255,50,31,0.28)` | Optional 2px focus outer glow behind the solid ring |

### 2.3 Contrast and usage rules

- `text-primary` on `bg-primary` = 17.0:1; on `bg-card` = 15.6:1. Use for body and headings.
- `text-secondary` on `bg-primary` = 8.1:1; on `bg-card` = 7.4:1. Safe for labels and metadata.
- `text-muted` on `bg-primary` = 3.68:1 and on `bg-card` = 3.38:1. **Do not use for essential text, captions, timestamps, or placeholders.** Use `text-placeholder` for placeholders; use `text-secondary` for timestamps.
- **Do not put white 13px text on `#FF321F`**: contrast is 3.67:1. Filled primary buttons use `accent-action` + white; buttons meant to feel bright red may use `#FF321F` with `#090909` text (5.43:1) only if the text is bold and the action hierarchy allows it. Default implementation: `accent-action` + white.
- `status-*` values pass ≥4.5:1 as text on `bg-card` except `status-info` (`#6B7280`). Therefore **Info and Neutral badges** use `bg-surface` + `text-secondary` + `border-subtle`; `status-info` is for chart fills and non-text markers.
- Severity badges use the status colour as foreground on a **15% tinted background over `bg-card`** with a matching 1px border at 30–40% tint. Do not use an opaque lightened colour as the badge background.
- Never use red as a selected-row background. Selection uses `bg-surface` + 3px left `accent-red` bar.
- Disabled controls may use `text-muted`; disabled text is exempt from AA only when truly non-interactive and not conveying required information.
- All colours must come from `CTColors` (base or derived constants); no inline hex/Color literals in views or components.

---

## 3. Typography

**Bundled**: JetBrains Mono Regular/Bold (`cybertrace-ui/src/main/resources/fonts/`). System UI default font is the body fallback on each OS (Segoe UI / Ubuntu / Cantarell / SF). Do not require Inter unless it is bundled; the design system treats “System UI” as the body family.

| Style | Family | Size | Weight | Usage |
|-------|--------|------|--------|-------|
| `display` | JetBrains Mono | 28px | Bold | Large KPI numbers only |
| `title-page` | JetBrains Mono | 20px | Bold | Page title in top bar/content header |
| `heading-lg` | JetBrains Mono | 18px | Bold | Modal title, major section title |
| `heading-md` | JetBrains Mono | 15px | Bold | Card/panel section titles |
| `heading-sm` | JetBrains Mono | 12px | Bold | Table headers, compact section labels |
| `kpi-label` | System UI | 11px | Bold | KPI cards/meta labels |
| `body-lg` | System UI | 14px | Regular | Primary body copy, empty-state descriptions |
| `body` | System UI | 13px | Regular | Standard text, form fields, table cells |
| `body-sm` | System UI | 12px | Regular | Secondary descriptions, help text |
| `label` | System UI | 11px | Bold | Form/field labels, button-adjacent micro labels |
| `caption` | System UI | 11px | Regular | Metadata, counts, timestamps (in `text-secondary`) |
| `mono` | JetBrains Mono | 12px | Regular | URLs, IDs, hashes, endpoints, code blocks |
| `button` | System UI | 13px | Bold | Button labels |

**Rules**
- JetBrains Mono is used for titles, KPI numbers, telemetry values, table headers, and monospace data — not for long descriptions.
- Line height is implemented with vertical spacing (Swing fonts do not have CSS line-height); use `space-1`/`space-2` gaps and padded containers.
- Body copy never uses `text-muted`. Captions use `text-secondary`.
- No text should clip. Buttons size to content + padding; table cells use ellipsis + tooltip; labels wrap or widen their container.
- Portuguese copy is mandatory: use “Padrão” / “por omissão”, not “por defecto”; use “Chave API” or “API Key” consistently as one chosen term (recommended: “Chave API” in labels, “API Key” only in technical help if space requires).

---

## 4. Spacing, Density, and Sizing

### 4.1 Spacing scale

`0, 4, 8, 12, 16, 20, 24, 32, 40` px (`space-0` … `space-10`).

**Standard page rhythm**
- Content padding: 24px at ≥1100px; 16px at 900–1099px.
- Page header → content gap: 20px; section → section gap: 24px; card internal padding: 16px (dense cards 12px).
- Form field vertical gap: 12px; label → field gap: 4px; inline control gap: 8px.
- Table cell horizontal padding: 12px; toolbar control gap: 8px; group gap: 16px.
- Top bar height: 56px; sidebar width: 224px expanded / 64px compact; header/sidebar item height: 40px.
- Primary content max width: none for tables; forms use max 760px or 840px; settings tab content max 880px; centered empty states max 420px.

### 4.2 Control heights

- Buttons: 36px default, 28px compact, 44px large; min-width 88px; auto-width by content.
- Inputs/selects: 36px; search 36px; icon buttons 32x32 or 36x36 hit target (minimum 32px visual, 1px transparent padding allowed).
- Table header: 36px; rows: 40px default, 32px compact, 48px spacious.
- Tabs: 44px; badges: 22px; toast min-height 44px; modal footer 64px.

### 4.3 Breakpoints (desktop window sizes)

| Window width | Shell behaviour | Content behaviour |
|--------------|-----------------|-------------------|
| ≥1280px | Sidebar 224px expanded | Page padding 24px; 4 KPI cards; 2-column dashboard row; tables fit preferred columns |
| 1100–1279px | Sidebar 224px expanded | Page padding 24px; 4 KPI cards may shrink; charts 60/40; table columns collapse to priority set |
| 900–1099px | Sidebar 64px compact (icons + tooltips, toggle to expand overlay if needed) | Page padding 16px; forms single column; KPI 2x2 or 4 compact; tables use priority columns + horizontal scroll inside table only |
| Minimum 900x600 | Compact shell | Content remains usable via vertical scroll; no page-level horizontal scroll; dialogs fit with scrollable body |

- Every view must be usable at **900x600** and **1366x768**. Primary review sizes: 1366x768 and 1280x800; also verify 1920x1080.
- Default launch size should be 1280x800 (or OS-clamped within screen), minimum 900x600. Do not launch at an arbitrary small size.

---

## 5. Shape and Elevation

| Token | Value | Usage |
|-------|-------|-------|
| `radius-sm` | 4px | Buttons, inputs, badges, tabs indicator |
| `radius-md` | 8px | Cards, panels, dropdowns, content blocks |
| `radius-lg` | 12px | Modals/dialogs |
| `border-width` | 1px | All panel/control borders |

- **Swing elevation rule**: surfaces separate through background tint and border, not blurry CSS shadows. Optional `shadow` only for modal/toast if painted cheaply; never required for cards.
- Card: `bg-card`, 1px `border-subtle`, 8px rounded corners (painted; FlatLaf border alone does not round). No nested card-inside-card unless representing a selectable option or grouped sub-panel.
- Inputs: 1px `border-subtle`, radius 4px, focus 1px `accent-red` plus 2px outer `focus-ring-soft`; no double wrapper border.
- Popup/tooltip: `bg-card`, border `border-subtle`, radius 4px, padding 8px; tooltip text `body-sm`.

---

## 6. Application Shell

```
┌───────────────┬─────────────────────────────────────────────────────────────┐
│ CT CyberTrace │  Dashboard                                  [Atualizar]     │
│ Security      │  Visão geral da postura de segurança                        │
│               ├─────────────────────────────────────────────────────────────┤
│ OPERAÇÃO      │                                                             │
│ ▸ Dashboard   │  Content area: padding 24px, bg-primary                     │
│   Analisar    │                                                             │
│ INVENTÁRIO    │                                                             │
│   Sites       │                                                             │
│   Vulnerab.   │                                                             │
│ EVIDÊNCIAS    │                                                             │
│   Histórico   │                                                             │
│   Relatórios  │                                                             │
│ SISTEMA       │                                                             │
│   Config.     │                                                             │
│               │                                                             │
│ [status: local]│                                                            │
└───────────────┴─────────────────────────────────────────────────────────────┘
```

**Sidebar**
- Full height from window top to bottom; background `bg-sidebar`; right border `border-subtle`.
- Brand block: 56px height, 24px left padding; 28x28px painted red `#FF321F` monogram block with dark “CT” or a shield mark; text “CyberTrace” `heading-md` + tiny “Security Console” caption in `text-secondary` (optional when height constrained).
- Nav order is fixed: Dashboard, Analisar Site, Sites, Vulnerabilidades, Histórico, Relatórios, Configurações. Group labels in `caption`/`label` style, `text-muted` only if decorative; group labels may use `text-secondary` at 10–11px bold with 12px vertical spacing.
- Item: 40px height, 12px horizontal padding, 18px icon, 8px icon-text gap, `body` text. Default icon `text-secondary`, label `text-secondary`; hover bg `#191919`/`bg-surface` with label `text-primary`; active bg `bg-surface`, 3px left red bar, icon and label `text-primary`.
- Compact mode 64px: icons centred, 18px, item 44px, tooltip with full label on hover/focus; keyboard navigation must remain available. Collapse toggle in brand block or top bar.
- Footer in sidebar: small non-interactive trust/status line, e.g. “Local · sem telemetria” in caption with a muted dot; never fake provider status.
- Sidebar uses keyboard-focusable navigation list with visible focus ring on the active/focused item.

**Top bar (content area only)**
- 56px height, background `bg-primary` or `bg-sidebar` with 1px bottom border; 24px horizontal padding (16px compact).
- Left: page title `title-page` + optional one-line context `body-sm` `text-secondary` beneath (or inline when height constrains). This replaces the duplicate “CyberTrace” header label.
- Right: page-level actions (e.g., Atualizar, primary CTA) using `CTButton`/icon buttons with accessible names. Refresh is icon + optional label at wide widths; global theme toggle is not in the MVP unless Settings → Interface actually supports it (do not show a non-functional sun icon).
- No user menu, no decorative avatar unless backed by a real feature.

---

## 7. Component Specifications

### 7.1 Page header (`CTPageHeader`)
- Title (left) + subtitle/context (below or inline), actions right-aligned, wraps to a second row below 1024px if needed.
- Every screen includes one. The top bar may host it directly; views must not omit titles.

### 7.2 Toolbar / filter bar (`CTFilterBar`)
- Background transparent; controls on one row at ≥1100px, wrapping to 2 rows below.
- Search field flexible min 220px; selects with visible compact labels above or placeholder “Todos” with leading filter name: use explicit labels (`Severidade`, `Origem`, `Estado`) in a two-line micro-layout or compact inline label — never a row of ambiguous “Todos” combos.
- Active filters render as removable chips below the bar with “Limpar filtros” ghost action. Result count on the right.
- Filters must be added to the visible hierarchy (no orphaned toolbar panels).

### 7.3 Buttons (`CTButton`)
| Variant | Background | Text | Border | Hover | Pressed | Disabled |
|---------|------------|------|--------|-------|---------|----------|
| Primary | `accent-action` | `#FFFFFF` | same | `accent-action-hover` | `accent-action-pressed` | `bg-surface` / `text-muted` |
| Secondary | `bg-surface` | `text-primary` | `border-subtle` | `bg-hover` | `bg-card` | same disabled |
| Ghost | transparent | `text-primary` | transparent | `bg-surface` | `bg-card` | `text-muted` |
| Danger (inline) | transparent | `accent-red` | `accent-red` at 40% | red 12% tint | red 18% tint | `text-muted` |
| Danger (confirm) | `accent-danger` | `#FFFFFF` | same | `#9E1F13` | `#871A10` | disabled surface |
| Icon-only | transparent | icon `text-secondary` | transparent | `bg-surface` + icon `text-primary` | `bg-card` | icon `text-muted` |

- Sizes: 36px default (28 compact, 44 large); padding 12–16px horizontal; auto width based on font metrics + icon + padding; **never fixed 100px**.
- Stateful paint: draw background/border/text once in a single coherent layer; do not paint text twice; icon and text are laid out side-by-side with 8px gap (icon 16px), never both centred at the same coordinates.
- Focus: 2px `accent-red` rounded ring at the control edge, visible for keyboard focus; do not render as a filled red box. For mouse activation, focus ring may be shown only when focus arrives from keyboard.
- Loading: spinner 14px replaces leading icon or appears after label; width does not jump; button disabled while loading; `accessibleName` includes action.
- Tooltips for icon-only buttons; no emoji glyphs as icons.

### 7.4 Inputs and fields
- Label above field, 4px gap, `label` style (`text-secondary`); required marker `*` in `accent-red` with accessible meaning (e.g., “obrigatório” in accessible description).
- Input 36px, `bg-card`, 1px `border-subtle`, radius 4px, text `text-primary`, placeholder `text-placeholder` shown as actual hint text (not prefilled value, not tooltip), caret/selection `accent-red`.
- States: default; hover border `border-hover`; focus border `accent-red` + soft outer ring; error border `accent-red` + inline error `caption` in `status-critical` with icon; disabled `bg-surface`/`text-muted`; read-only looks like secondary surface without focus ring.
- A single wrapper border only; keep the inner text field borderless or make the wrapper purely layout. Text field min preferred width 280px, grows to available width.
- Password/key field: `CTPasswordField` with show/hide icon button (16px eye/eye-off icon, accessible name “Mostrar chave”/“Ocultar chave”), mono text when visible; never render key value as plain text field.
- Validation checklist chips (URL validation: HTTPS, DNS, IP público, Scope) appear with pending/ok/error icons + text; never show ✓ until the check actually succeeds.
- Select/ComboBox: 36px, bg-card, border-subtle, text primary, popup bg-card border subtle; avoid OS-blue selection — use bg-surface with primary text.

### 7.5 Selection controls
- Checkbox 16px; checked fill `accent-action`/white check; focus ring on keyboard focus; row target clickable; select-all checkbox in table header with indeterminate state.
- Radio cards (profile selection): optional card 72–88px height, border-subtle, radius 8px, selected border `accent-red` 1–2px + subtle red-tinted background, title + description (body-sm secondary), radio indicator aligned left; keyboard arrow navigation within group.
- Switch/toggle: avoid introducing switches for MVP; use checkboxes with explicit labels (“Ativado”) when needed. If introduced, 32x18px track with accessible state text.

### 7.6 Cards / panels (`CTCard`)
- Background `bg-card`, 1px `border-subtle`, radius 8px (painted rounded rect), padding 16px (dense 12px), no shadow.
- Anatomy: optional header row 40–44px with title `heading-md` left and optional subtitle/caption + action right; 1px divider `border-row` below header only if content needs separation; content body; optional footer row (border-top) for actions/metadata.
- **Implementation guardrail**: header, divider, content, footer must occupy distinct layout slots; never add two components to `BorderLayout.NORTH`. Use `MigLayout` or a single header panel containing title + divider/description as a column.
- Callers must add children to the card content API, not replace the card's outer layout. Card titles must be visible on every titled card.
- Cards are not nested arbitrarily. Stat cards have title/caption and value, no decorative dot-only accent; accent bar/colored value is semantic.

### 7.7 Badges / status chips (`CTBadge`)
- Height 22px, padding 6px horizontal, radius 4px, font `caption` bold (11px), icon optional 12px.
- Critical/High/Medium/Low/Success/Warning: fg status colour, bg 15% status over `bg-card`, border 1px at 35% status colour (custom painted rounded background or FlatLaf component).
- Info/Neutral: bg `bg-surface`, fg `text-secondary`, border `border-subtle`.
- Preferred size must be computed from text + padding; never fixed zero width. Long badge text truncates with ellipsis + tooltip only inside table cells; cards/forms display full label.
- Severity labels: “Crítica”, “Alta”, “Média”, “Baixa”, “Info” (or English technical names only if provider value is preserved elsewhere). Status labels consistent: “Novo”, “Em investigação”, “Confirmado”, “Falso positivo”, “Corrigido”, “Regressão”.

### 7.8 Tabs (`CTTabbedPane`)
- 44px tab row; default text `text-secondary`, hover `text-primary` on `bg-surface`; active text `text-primary` with 2px bottom `accent-red` indicator; disabled `text-muted`.
- Focusable with visible focus ring around tab label; arrow-key navigation; `focusable(true)`. Tab panel content padding 16–24px and always scrollable vertically if content exceeds height.
- Settings tabs: Fornecedores, Análise, Interface, Avançado, Logs (5 tabs). If horizontal space is insufficient at 900px, tab row scrolls horizontally or uses a compact layout; it must not clip labels.

### 7.9 Tables (`CTTable`)
- Header: 36px, `bg-sidebar`, text `text-secondary`/`heading-sm` (mono 12 bold), bottom border `border-subtle`, sort affordance on hover/active column; no vertical grid lines.
- Rows: 40px default (32/48 density options), even `bg-card`, odd `bg-primary` (inside a card use `bg-card` / `#111111` inset tint if needed); 1px horizontal divider `border-row`; no vertical lines; cell padding 12px horizontal.
- Hover row: `bg-surface`; selected row: `bg-surface` + 3px left `accent-red` bar and primary text; never full-row red fill. Selected table badges keep their normal surface or a slightly lighter surface, not red-on-red.
- Numeric columns (Scans, Vulnerabilidades, Duração, Tamanho) right-aligned with mono font; monospace for domains/URLs/endpoints/hashes/timestamps.
- Column priority: define P0 (always visible), P1 (hide below 1100px or allow internal horizontal scroll), P2 (detail-only). Table container may scroll horizontally, the page may not.
- Cell truncation uses ellipsis + tooltip with full value; header labels must never truncate to ambiguous fragments (`Seve...`). Abbreviate only with full accessible tooltip and adequate width.
- Row actions: icon buttons 28px with tooltips (edit/analyze/delete/open); no emoji glyphs. Double-click/Enter opens detail (where available).
- Checkbox column 36–40px only for screens with bulk actions; header select-all; selection count in bulk bar.
- Empty/loading/error states are **not table rows** (see §7.10): hide table body and render the state panel inside the table container; keep table header optionally visible for context.

### 7.10 State panels (`CTEmptyState`, `CTLoadingState`, `CTErrorState`)
- Empty state: 36px muted outline icon, title `heading-md`/`body-lg` (`text-primary`), one-line description `body-sm` (`text-secondary`), optional primary action. Centered in the content/table container, padding 32px, max width 420px.
- Distinct “no results for filters” variant: title “Nenhum resultado com estes filtros”, description, ghost/secondary action “Limpar filtros”; do not reuse the first-run empty copy.
- Loading: skeleton rows 3–5 of 40px with `bg-surface` blocks and subtle shimmer; if reduced motion, static blocks; show skeleton in place of rows, not a spinner overlay that hides layout.
- Error: inline panel in content area with `status-critical`/warning icon, short title, readable message, secondary “Tentar novamente”; page-level load errors must not rely only on toast.
- Toasts are for transient confirmations/undo/background action results, bottom-right, `bg-card`, border by semantic type, auto-dismiss 5s, close button, max 3 stacked.

### 7.11 Progress and step indicator
- Progress bar height 4px (6px optional), track `bg-surface`, fill `accent-red`; complete fill uses `status-success`; failed provider shows error badge + retry/partial result, not a stuck bar.
- Per-provider progress row: provider name left (85–110px), bar + percentage/status text, second line with elapsed/current step `caption`; disabled/unconfigured provider shows neutral “Não configurado”, no animated bar.
- Stepper (Analyze, Reports): 4 steps, horizontal at ≥1024px, labels `caption`/`label`; current step red index/dot + primary text; completed success check + secondary; upcoming muted; connectors `border-subtle`. Vertical stepper or compact “Passo X de 4” at <900px/wizard narrow width.

### 7.12 Modals / dialogs (`CTModal`)
- Overlay `rgba(0,0,0,0.72)`, container `bg-card`, radius 12px, border `border-subtle`. Sizes: 560px standard, 720px large, 920px wide; max height = screen height minus 80px; body scrolls internally.
- Header (56px): title `heading-lg` left, subtitle optional `caption` below, close icon button 32px right with accessible name “Fechar”.
- Body padding 20–24px; footer 64px with top border, right-aligned actions; primary action rightmost, cancel secondary to its left; destructive confirmations use danger confirm button and focus Cancel by default.
- Focus trap: initial focus on first meaningful control/close button; Escape closes unless a destructive confirmation or generation in progress requires confirmation; focus returns to triggering control; `modal=true`; do not make dialog undecorated without providing accessible title + close control (prefer FlatLaf decorated modal or fully accessible custom modal).
- Scrollable body must not scroll header/footer away.

### 7.13 Evidence / code viewers
- `bg-inset`, 1px `border-subtle`, radius 8px, padding 12px, mono 12px, horizontal scroll inside; never wrap long headers/URLs unpredictably.
- Header row above block with label (“Evidência”, “Request (sanitizado)”, etc.), optional “Sanitizado” neutral badge, copy icon button with accessible name and toast/confirmation.
- Empty evidence block shows “Sem evidência disponível” in `text-secondary`, not blank black space.

### 7.14 Pagination and counts
- Right-aligned below tables: `Anterior` / “Página X de Y” / `Próxima`; buttons disabled at bounds; show total count left (`N itens`). At narrow widths wrap into two rows without clipping. Pagination only appears when data exists; never display dead controls.

### 7.15 Tooltips
- Delay ~400–500ms; bg-card, border-subtle, padding 8px, `body-sm`, max width 320px; required for icon-only actions, compact sidebar nav, truncated cells, and severity badges. Tooltips never replace visible labels for primary navigation in expanded mode.

---

## 8. Icon System

- Outline icons, 16/18/20/24px sizes, 1.5–2px stroke; dedicated `CTIcon` loader with deterministic colouring.
- Required set (bundled or generated PNG/SVG): dashboard, scan/analyze, globe/sites, bug/vulnerabilities, history, report/file-text, settings, shield, lock/key, database, refresh, search, filter, chevron, plus, edit, trash, download, upload, copy, external-link, check, x/close, alert-triangle, info, eye, eye-off, play, stop, clock, folder, server, network, arrow-left/right, more.
- **Rendering contract**: every icon must produce visible pixels in its assigned colour. Do not rely on `stroke="currentColor"` through Batik without colour substitution; if rasterization fails, fail visibly in tests rather than silently returning a transparent image. Provide a smoke check that icon images have non-transparent pixels at 16/18/20/24px.
- States: default `text-secondary`, active/hover `text-primary`, disabled `text-muted`, semantic status icons use status colour. Emoji characters are not part of the icon system and must not be used for product controls, format cards, empty states, or action columns.
- Icons are decorative when adjacent text exists (`accessibleName` not needed on icon); icon-only controls require accessible name + tooltip; nav compact mode requires tooltip + accessible name.

---

## 9. Motion

| Interaction | Duration | Behaviour |
|-------------|----------|-----------|
| Hover/pressed | 80–120ms | Colour/brightness change only; no layout shift |
| Sidebar collapse | 160–200ms | Ease-out; instant if reduced motion |
| Modal fade | 120–150ms | Overlay/container opacity; no scaling layout jumps |
| Toast slide | 160–200ms | Slide from right; instant if reduced motion |
| Loading spinner | 900–1000ms loop | Linear; static/paused under reduced motion |
| Skeleton shimmer | 1200ms loop | Disabled under reduced motion → static surface |

- No animation should block input; do not animate table data changes, chart bars, or focus rings.
- Reduced motion: all durations → 0ms and loops disabled; respect OS/AWT motion setting where available plus in-app preference.

---

## 10. Accessibility

- **Contrast**: normal text ≥4.5:1; large text ≥3:1; UI component borders/focus ≥3:1 against adjacent colours. See §2.3 for token-safe pairings.
- **Keyboard**: full tab order; sidebar nav focusable (not `setFocusable(false)`); tabs focusable with arrow navigation; table rows selectable/openable by keyboard; modals trap focus and return it; Escape closes modal/popover; Enter/Space activates; shortcuts (`Ctrl+1..7`, `Ctrl+F`, `Ctrl+N`, `Ctrl+E`, `F5`) must not conflict with text fields and must be documented in tooltips/help if implemented.
- **Focus**: visible 2px `accent-red` ring/outline on every interactive control; never remove focus painting in custom UI classes (current tabs/sidebar must be fixed). Do not show focus as a filled red rectangle that resembles an error.
- **Labels**: every input has a visible label (or accessible name + visible label where technical constraint); every icon-only button has accessible name + tooltip; checkbox labels clickable; validation errors linked to fields and announced/visible as text.
- **Colour independence**: severity/status always includes text; charts include counts/labels not just bars; active nav includes background/bar plus position.
- **Screen readers**: set `AccessibleContext` names/descriptions for custom components, tables (table name, column names), buttons, tabs, modals, and toast messages; decorative icons excluded from accessibility.
- **Scaling**: verify at 100%, 125%, 150% DPI/UI scale; use font-metric-based sizing and layout managers, no hardcoded pixel text baselines; support window resizing from 900x600 to 1920x1080.
- **Reduced motion**: obey the platform/AWT preference and disable shimmer/loops.
- **Language**: Portuguese strings via resource bundles; avoid mixed-language labels and Spanish “por defecto”.

---

## 11. Responsive and Overflow Rules

- Root layout: `BorderLayout`/`MigLayout`; sidebar WEST; top bar + content in CENTER column. Content views scroll vertically when needed; **never create a page-level horizontal scrollbar**.
- Tables may scroll horizontally inside their container when priority columns cannot fit; freeze/keep header visible. Avoid horizontal scrolling on forms.
- Fixed `preferredSize` is allowed only for hit targets (buttons min, icon buttons, badges) and never for text-driven widths; stat grids use responsive columns (4 → 2x2 at <1100px; never 7 equal columns).
- Dialogs: body scrolls; width = min(desired, screen width − 48px); height ≤ screen height − 80px.
- If window width <1100px, sidebar collapses to 64px compact automatically or via persistent user preference; at ≥1100px expanded by default. Content padding reduces 24→16px.
- Empty-state panels and charts must handle narrow widths without overflowing; hide decorative chart labels before truncating counts.

---

## 12. Swing Implementation Guardrails (Mandatory)

These rules directly prevent the defects documented in `audit/VISUAL_DIAGNOSIS.md`.

1. **No duplicate BorderLayout constraints.** An optional header must be a single container with title/description/divider arranged as a column inside `NORTH`; never add header label then separator to `NORTH`.
2. **No fixed sizes for text controls.** `CTButton`, `CTBadge`, labels and inputs compute preferred size from font metrics + padding; use minimum sizes for hit targets only. Long labels wrap or ellipsis with tooltip, never clip.
3. **Paint once.** Custom `paintComponent` implementations either draw all visuals and skip `super.paintComponent` for text/background or delegate entirely; never draw text/icon manually and then let `super` draw them again.
4. **No zero-width preferred sizes.** Badges/labels must return positive preferred width; add a rendering smoke check for badge/button widths > text width.
5. **Use the component's content API.** Callers add children to `CTCard.getContentPanel()`/`addContent` or card header/footer APIs; never replace a card's outer layout or add directly to `CTCard`.
6. **One scroll owner per axis.** Views decide vertical scroll; tables decide horizontal scroll inside their container. No nested unthemed scroll panes; set viewport background to the intended surface.
7. **Theme every scroll viewport.** Any `JScrollPane` over dark content sets viewport background (`bg-primary` or `bg-card`) and no default grey border/bands.
8. **Use layout managers with wrap/grow policies.** Avoid raw `FlowLayout` rows of many filters in a fixed-width column; use `MigLayout` or toolbar with wrap rows and flexible search field. Avoid `JSplitPane` fixed divider for task forms; use card/stage layout or responsive split with resize listener.
9. **Empty/loading/error states are first-class panels.** Never insert placeholder strings as table rows or prefill sample provider statuses/quotas/sizes. Unknown values are `—` or “Não configurado”; UI loads real state or shows loading/error.
10. **Keep navigation/tabs keyboard accessible.** Do not set `focusable(false)` on sidebar lists/tabbed panes; draw focus indicators in custom renderers; wire collapse/expand to actual component visibility/size.
11. **No dead controls in the visual UI.** Until a feature is backed by a controller/use case, render it disabled with explanatory tooltip/text or omit it; do not show a primary button or pagination that does nothing. The visual redesign may specify final target states, but implementation tasks must wire or disable each action explicitly.
12. **Derived accessible tokens**: use `accent-action` for filled primary buttons and `text-placeholder` for placeholders; preserve base identity tokens for accents/severity/surfaces as defined in §2.2.
13. **Portuguese-first copy**: centralize strings in resource bundles; fix “por defecto” and inconsistent labels as part of the UI polish tasks.
14. **Safe states**: authorization is a displayed gate (not a decorative warning); active scanning remains disabled by default with explicit confirmation; provider failures are isolated and labeled, never converted into fabricated success.

---

## 13. Verification

Visual acceptance criteria are defined in `docs/design/system/VISUAL_ACCEPTANCE.md`. Screen-level layouts and states are in `docs/design/screens/SCREEN_SPECS.md`. Component/implementation tasks are sequenced in `docs/design/implementation/IMPLEMENTATION_PLAN.md`.

Before implementation sign-off, verify:
- [ ] Every token exists in `CTColors`/`CTSpacing`/`CTTypography` (including derived tokens) and no raw colours/fonts remain in views/components.
- [ ] Card headers visible; component APIs used consistently; no grey separator bands or nested-card drift.
- [ ] Buttons auto-size, render text/icons once, and support default/hover/pressed/focus/disabled/loading states.
- [ ] Badges have positive preferred width, rounded tinted backgrounds, readable labels.
- [ ] Tables meet selection, row height, column priority, empty/loading/error, and pagination rules.
- [ ] Sidebar/top bar match §6; icons render; keyboard focus and compact mode work.
- [ ] All 7 sections include title, context, actions, states, and Portuguese copy.
- [ ] Layout verified at 900x600, 1366x768, 1280x800, 1920x1080; no page-level horizontal scroll; scroll containers themed.
- [ ] Contrast, keyboard, screen-reader, DPI, reduced-motion checks pass.
