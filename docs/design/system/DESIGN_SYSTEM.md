# CyberTrace — Design System (Swing)

> **Target**: Java Swing Desktop Application  
> **Theme**: Dark Premium Security Tool  
> **Language**: Portuguese (PT-PT/PT-BR)

---

## 1. Visual Direction

**Tone**: *Industrial Control Room* — dense, calm, legible, workflow-first.  
**Differentiator**: Precision security tool aesthetic — monospace data, subtle red accents, high information density without clutter.  
**Reference**: Dark premium, black/dark gray backgrounds, intense red accent, subtle cards, thin borders, high contrast text.

---

## 2. Color Tokens

| Token | Hex | Usage |
|-------|-----|-------|
| `bg-primary` | `#090909` | Main window background |
| `bg-sidebar` | `#111111` | Sidebar/navigation background |
| `bg-card` | `#151515` | Cards, panels, content areas |
| `bg-surface` | `#202020` | Elevated surfaces, hover states |
| `border-subtle` | `#303030` | Dividers, card borders, input borders |
| `accent-red` | `#FF321F` | Primary actions, critical severity, focus rings |
| `text-primary` | `#EDEDED` | Primary text, headings |
| `text-secondary` | `#A5A5A5` | Secondary text, labels, placeholders |
| `text-muted` | `#6A6A6A` | Disabled text, timestamps |
| `status-critical` | `#FF321F` | Critical/High severity |
| `status-high` | `#FF6B35` | High severity |
| `status-medium` | `#F5A623` | Medium severity |
| `status-low` | `#4A90D9` | Low severity |
| `status-info` | `#6B7280` | Info severity |
| `status-success` | `#24B56A` | Success states, passed checks |
| `status-warning` | `#F5A623` | Warning states |
| `focus-ring` | `#FF321F` | Keyboard focus indicator |

---

## 3. Typography

| Style | Font | Size | Weight | Line Height | Usage |
|-------|------|------|--------|-------------|-------|
| `display` | JetBrains Mono / Consolas | 28px | 600 | 1.2 | Page titles |
| `heading-lg` | JetBrains Mono / Consolas | 20px | 600 | 1.3 | Section headers |
| `heading-md` | JetBrains Mono / Consolas | 16px | 600 | 1.4 | Card titles, table headers |
| `heading-sm` | JetBrains Mono / Consolas | 13px | 600 | 1.4 | Sub-sections |
| `body-lg` | Inter / System UI | 14px | 400 | 1.5 | Primary body text |
| `body` | Inter / System UI | 13px | 400 | 1.5 | Standard body |
| `body-sm` | Inter / System UI | 12px | 400 | 1.5 | Secondary info |
| `label` | Inter / System UI | 11px | 500 | 1.4 | Form labels, badges |
| `caption` | Inter / System UI | 11px | 400 | 1.4 | Timestamps, hints |
| `mono` | JetBrains Mono / Consolas | 12px | 400 | 1.4 | Code, URLs, hashes, IDs |
| `button` | Inter / System UI | 13px | 500 | 1.0 | Button text |

**Font Loading**: Bundle JetBrains Mono (Apache-2.0) with app. Fallback: Consolas (Win), Menlo (macOS), Monospace (Linux).

---

## 4. Spacing System

| Token | Value | Usage |
|-------|-------|-------|
| `space-0` | 0px | Reset |
| `space-1` | 4px | Tight gaps |
| `space-2` | 8px | Standard gaps |
| `space-3` | 12px | Medium gaps |
| `space-4` | 16px | Standard padding |
| `space-5` | 20px | Large padding |
| `space-6` | 24px | Section gaps |
| `space-8` | 32px | Major section gaps |
| `space-10` | 40px | Page margins |

**Component Heights**:
- Button: 36px (default), 28px (compact), 44px (large)
- Input: 36px
- Select: 36px
- Table row: 32px (compact), 40px (comfortable)
- Sidebar item: 40px

---

## 5. Shape & Elevation

| Token | Value | Usage |
|-------|-------|-------|
| `radius-sm` | 4px | Inputs, buttons, badges |
| `radius-md` | 8px | Cards, panels, modals |
| `radius-lg` | 12px | Large containers |
| `border-width` | 1px | All borders |
| `shadow-sm` | 0 1px 2px rgba(0,0,0,0.3) | Cards |
| `shadow-md` | 0 4px 12px rgba(0,0,0,0.4) | Modals, dropdowns |
| `shadow-lg` | 0 8px 24px rgba(0,0,0,0.5) | Toasts, overlays |

---

## 6. Component Specifications

### 6.1 Buttons

| Variant | Background | Text | Border | Hover | Active | Disabled |
|---------|------------|------|--------|-------|--------|----------|
| **Primary** | `accent-red` | `#FFFFFF` | None | `#E02B1A` | `#CC2518` | `bg-surface` / `text-muted` |
| **Secondary** | `bg-surface` | `text-primary` | `border-subtle` | `bg-card` | `bg-primary` | `bg-surface` / `text-muted` |
| **Ghost** | Transparent | `text-primary` | None | `bg-surface` | `bg-card` | `text-muted` |
| **Danger** | `accent-red` | `#FFFFFF` | None | `#E02B1A` | `#CC2518` | `bg-surface` / `text-muted` |
| **Icon-only** | Transparent | `text-secondary` | None | `bg-surface` | `bg-card` | `text-muted` |

**States**: Default, Hover, Pressed (Active), Focus (ring: `focus-ring` 2px), Disabled, Loading (spinner)

### 6.2 Inputs

| State | Background | Border | Text | Placeholder |
|-------|------------|--------|------|-------------|
| Default | `bg-card` | `border-subtle` | `text-primary` | `text-muted` |
| Hover | `bg-card` | `#404040` | `text-primary` | `text-muted` |
| Focus | `bg-card` | `accent-red` (2px) | `text-primary` | `text-muted` |
| Error | `bg-card` | `status-critical` | `text-primary` | `text-muted` |
| Disabled | `bg-surface` | `border-subtle` | `text-muted` | `text-muted` |

**With Label**: Label above input, `space-1` gap, `label` style

### 6.3 Tables

| Element | Specification |
|---------|---------------|
| Header | `bg-sidebar`, `heading-sm`, `text-secondary`, bottom border `border-subtle` |
| Row (even) | `bg-card` |
| Row (odd) | `bg-primary` |
| Row hover | `bg-surface` |
| Row selected | `bg-surface` + left accent bar `accent-red` 3px |
| Cell padding | `space-2` horizontal, `space-1` vertical |
| Font | `body` for data, `mono` for IDs/hashes/URLs |
| Sortable header | Hover shows sort icon, click toggles ASC/DESC |

### 6.4 Cards / Panels

| Element | Specification |
|---------|---------------|
| Background | `bg-card` |
| Border | `border-subtle` 1px |
| Radius | `radius-md` |
| Padding | `space-4` |
| Header (optional) | `heading-md`, bottom border `border-subtle`, padding bottom `space-3` |

### 6.5 Sidebar Navigation

| Element | Specification |
|---------|---------------|
| Width | 240px (expanded), 64px (collapsed) |
| Background | `bg-sidebar` |
| Border right | `border-subtle` 1px |
| Item height | 40px |
| Item padding | `space-3` horizontal |
| Icon size | 20x20px |
| Gap icon-text | `space-2` |
| Active item | `bg-surface` + left bar `accent-red` 3px |
| Hover item | `bg-surface` |
| Collapsed mode | Icon only, tooltip on hover |

### 6.6 Badges / Status Chips

| Variant | Background | Text | Border |
|---------|------------|------|--------|
| Critical | `status-critical` 15% opacity | `status-critical` | None |
| High | `status-high` 15% opacity | `status-high` | None |
| Medium | `status-medium` 15% opacity | `status-medium` | None |
| Low | `status-low` 15% opacity | `status-low` | None |
| Info | `status-info` 15% opacity | `status-info` | None |
| Success | `status-success` 15% opacity | `status-success` | None |
| Warning | `status-warning` 15% opacity | `status-warning` | None |
| Neutral | `bg-surface` | `text-secondary` | `border-subtle` |

**Size**: `caption` font, `space-1` horizontal padding, `radius-sm`, height 20px

### 6.7 Tabs

| State | Background | Text | Indicator |
|-------|------------|------|-----------|
| Default | Transparent | `text-secondary` | None |
| Hover | `bg-surface` | `text-primary` | None |
| Active | Transparent | `text-primary` | Bottom bar `accent-red` 2px |
| Disabled | Transparent | `text-muted` | None |

### 6.8 Progress / Loading

| Element | Specification |
|---------|---------------|
| Bar height | 4px |
| Track | `bg-surface` |
| Fill | `accent-red` |
| Indeterminate | Animated shimmer on track |
| Spinner | 20px, `accent-red`, 2px stroke |

### 6.9 Tooltips / Popovers

| Element | Specification |
|---------|---------------|
| Background | `bg-card` |
| Border | `border-subtle` |
| Radius | `radius-sm` |
| Padding | `space-2` |
| Text | `body-sm` |
| Shadow | `shadow-md` |
| Arrow | 6px |

### 6.10 Modals / Dialogs

| Element | Specification |
|---------|---------------|
| Overlay | `rgba(0,0,0,0.7)` |
| Container | `bg-card`, `radius-lg`, `shadow-lg` |
| Max width | 560px (standard), 720px (large), 900px (full) |
| Header | `heading-lg`, close button icon-only |
| Body | `space-5` padding |
| Footer | `space-4` padding, right-aligned actions |

---

## 7. Icon System

**Style**: Outline, 20x20px default, 1.5px stroke  
**Source**: Custom SVG set (bundled) — security-themed: shield, scan, bug, server, database, chart, settings, history, report, filter, search, chevron, close, check, alert, info, warning, link, external, copy, download, upload, key, lock, unlock, eye, eye-off, refresh, play, pause, stop, trash, edit, plus, minus, expand, collapse, grid, list, calendar, clock, tag, folder, file, code, terminal, network, cloud, globe, warning-triangle, check-circle, x-circle, info-circle, alert-triangle

**States**: Default (`text-secondary`), Hover/Active (`text-primary`), Disabled (`text-muted`)

---

## 8. Empty States

| Context | Illustration | Title | Description | Action |
|---------|--------------|-------|-------------|--------|
| No websites | Server icon (large, muted) | "Nenhum website registado" | "Adicione o primeiro website para começar a analisar" | Primary: "Adicionar Website" |
| No vulnerabilities | Bug icon (large, muted) | "Nenhuma vulnerabilidade encontrada" | "As análises não detectaram problemas nos websites registados" | — |
| No scans | Scan icon (large, muted) | "Nenhuma análise realizada" | "Inicie uma análise na secção Analisar Site" | Primary: "Analisar Site" |
| No history | History icon (large, muted) | "Histórico vazio" | "As operações aparecerão aqui após executar análises" | — |
| No providers configured | Key icon (large, muted) | "Nenhum fornecedor configurado" | "Adicione API keys nas Configurações para usar análises externas" | Primary: "Configurar Fornecedores" |
| Search no results | Search icon (large, muted) | "Nenhum resultado" | "Tente ajustar os filtros ou termos de pesquisa" | — |

---

## 9. Error States

| Type | Display | Recovery |
|------|---------|----------|
| Inline form error | Red text below input, `caption` style, `status-critical` | Clear on input change |
| Toast notification | Bottom-right, `bg-card`, `shadow-lg`, auto-dismiss 5s | Action button optional |
| Modal error | Dialog with `status-critical` icon, details in `mono` font | "Copiar erro", "Tentar novamente", "Fechar" |
| Empty table error row | Centered, `text-secondary`, icon + message | — |
| Connection error (provider) | Banner at top of section, `status-warning` bg, dismissible | "Reconfigurar", "Tentar novamente" |

---

## 10. Responsive Behavior (Window Resizing)

| Breakpoint | Behavior |
|------------|----------|
| < 1000px | Sidebar collapses to icon-only (64px) |
| < 800px | Tables: horizontal scroll, card layout alternative |
| < 600px | Modals full-width, stacked buttons, reduced padding |
| Minimum | 900x600px (enforced minimum window size) |

---

## 11. Accessibility

- **Contrast**: All text ≥ 4.5:1 (WCAG AA), large text ≥ 3:1
- **Focus**: Visible 2px `focus-ring` on all interactive elements
- **Keyboard**: Full navigation via Tab/Shift+Tab, Enter/Space activate, Escape closes modals/dropdowns
- **Screen reader**: Semantic component names, ARIA labels where Swing requires
- **Reduced motion**: Respect `Toolkit.getDefaultToolkit().getDesktopProperty("awt.multiClickInterval")` — disable animations if system setting
- **Scaling**: Support system DPI scaling (Windows 100%/125%/150%, macOS retina, Linux fractional)

---

## 12. Animation / Motion

| Interaction | Duration | Easing |
|-------------|----------|--------|
| Hover transitions | 120ms | ease-out |
| Pressed/active | 50ms | ease-in |
| Sidebar collapse/expand | 200ms | ease-in-out |
| Modal fade in/out | 150ms | ease-out |
| Toast slide in | 200ms | ease-out |
| Table row hover | 80ms | ease-out |
| Tab switch | 100ms | ease-out |
| Loading spinner | 1000ms | linear (loop) |

**Reduced motion**: All durations → 0ms (instant)

---

## 13. Section-Specific Layouts

### 13.1 Dashboard
- Grid: 12-column, `space-4` gutter
- Stats row: 4 cards (Websites, Scans, Critical, High)
- Charts row: 2 cards (Vulns by severity, Activity timeline)
- Providers row: 3 cards (VulnRadar, Shodan, Guardr status)
- Recent activity: Table (last 10), full width

### 13.2 Analisar Site
- Left: Form (URL input, scope, providers, profile) — 480px max width
- Right: Progress panel (collapsible), Results preview (when complete)
- Steps: Config → Confirm → Running → Results (wizard-like)

### 13.3 Sites
- Toolbar: Search, Filter, Add button
- Main: Table (Domain, URL, Last Scan, Auth Status, Scans, Vulns, Actions)
- Row click → Detail panel (slide from right, 400px)
- Bulk actions toolbar (appears on selection)

### 13.4 Vulnerabilidades
- Toolbar: Search, Severity filter, Provider filter, Status filter, Asset filter
- Main: Table (Severity badge, Title, Asset, Provider, Confidence, First Seen, Last Seen, Status, Actions)
- Row click → Detail modal (Evidence, Remediation, References)

### 13.5 Histórico
- Toolbar: Date range, Provider filter, Status filter, Asset filter, Export
- Main: Table (Timestamp, Provider, Method, Endpoint, Status, Duration, Error, Actions)
- Row click → Detail modal (Sanitized Request/Response)

### 13.6 Relatórios
- Wizard: Step 1 (Scope) → Step 2 (Format) → Step 3 (Options) → Step 4 (Generate)
- Formats: PDF, HTML, JSON, SARIF, Markdown (cards with icons)
- Preview area (when format selected)
- Generated reports list with download/delete

### 13.7 Configurações
- Tabs: Fornecedores, Análise, Interface, Avançado, Logs
- Each tab: Card-based sections
- Fornecedores: Provider cards with key input (masked), test button, status, quota
- Análise: Default profile, timeouts, redirects, user-agent
- Interface: Language, Theme (Dark/Light/System), Density
- Avançado: Data export/import, Reset, About

---

## 14. Implementation Notes for Swing

### Look & Feel
- Custom `SynthLookAndFeel` or `FlatLaf` (IntelliJ theme) as base
- FlatLaf Dark theme customized with our tokens
- All colors via `UIManager.put()` defaults

### Custom Components
Extend Swing components:
- `CTButton` — primary/secondary/ghost/danger variants
- `CTTextField` / `CTPasswordField` — with label, error state, icon
- `CTTable` / `CTTableModel` — custom renderer for badges, mono columns
- `CTCard` — JPanel with border, radius, padding
- `CTSidebar` — JList-based with icon/text, collapsible
- `CTBadge` — JLabel with rounded background
- `CTTabbedPane` — custom tab rendering
- `CTModal` — JDialog with overlay, consistent sizing
- `CTToast` — JWindow sliding from bottom-right

### Layout
- `MigLayout` (preferred) or `GridBagLayout` for complex forms
- `BorderLayout` for main window (Sidebar | Content)
- `BoxLayout` / `FlowLayout` for toolbars

### Icons
- `CTIcon` class loading SVG via Batik or pre-rendered PNG at 20x20, 24x24, 32x32
- Colorized at runtime via `Graphics2D` tinting

### Fonts
- Register JetBrains Mono at startup
- `UIManager.put("defaultFont", ...)` for Inter/System UI
- `UIManager.put("Monospaced.font", ...)` for JetBrains Mono

---

## 15. Verification Checklist

Before implementation sign-off:

- [ ] All color tokens defined and accessible via `CTColors` class
- [ ] All typography styles defined via `CTTypography` class
- [ ] All spacing tokens defined via `CTSpacing` class
- [ ] Button variants implemented and tested in all states
- [ ] Input components with label/error/icon states
- [ ] Table with custom renderers for severity badges, mono columns
- [ ] Sidebar navigation with collapse/expand
- [ ] Modal/Dialog system with overlay
- [ ] Toast notification system
- [ ] Empty states for all 7 sections
- [ ] Error states (inline, toast, modal, banner)
- [ ] Keyboard navigation complete (Tab order, focus rings)
- [ ] Reduced motion respected
- [ ] DPI scaling works (100%, 125%, 150%)
- [ ] Minimum window size enforced (900x600)
- [ ] Portuguese strings externalized in `messages.properties`
- [ ] Design tokens documented for handoff