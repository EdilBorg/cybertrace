# CyberTrace — Screen Specifications (7 Sections)

> **Companion**: `docs/design/system/DESIGN_SYSTEM.md` for tokens, components, shell, accessibility and Swing guardrails.  
> **Language**: Portuguese UI copy (PT-PT/PT-BR); documentation in English.  
> **Status**: Revised Phase B layout proposal. Supersedes earlier ASCII wireframes and placeholder content.

---

## Global Screen Rules

- **Shell**: full-height sidebar (224px expanded / 64px compact) + content-area top bar (56px) with page title and optional context; content padding 24px (16px at <1100px). See `DESIGN_SYSTEM.md` §6.
- **Page header**: every screen has title (`title-page`), one-line subtitle/context (`body-sm`, `text-secondary`), and at most one primary action. Primary actions appear at the top-right of the page header unless a sticky form footer is specified (Analyze).
- **No page-level horizontal scrollbar**. Tables may scroll horizontally inside their container when priority columns cannot fit; forms never scroll horizontally.
- **State honesty**: unloaded/invalid values show `—` or “Não configurado”; never show hardcoded provider status, quotas, DB sizes, report files, or sample findings as real data. Loading/error/empty states are explicit panels, never table rows or literal “placeholder” labels.
- **Dead controls**: any control without an implemented action must be disabled with a visible helper/tooltip explaining availability; do not present inert primary buttons as if active.
- **Keyboard**: all controls reachable by Tab; Enter/Space activate; focused controls show 2px `accent-red` ring; modals trap focus and restore it; Escape closes modal/dropdown/detail panel. Shortcuts (`Ctrl+1..7`, `Ctrl+N`, `Ctrl+F`, `Ctrl+E`, `F5`) may be implemented only when wired.
- **Copy**: Portuguese labels; fix “por defecto” → “padrão”/“por omissão”; choose “Chave API” for labels (technical “API Key” only in help if needed); dates/times follow locale, numbers right-aligned.

---

## 1. Dashboard

### Goal
Give a fast, truthful overview of inventory, scan activity, finding severity, and provider readiness. This is a status console, not a card gallery.

### Layout (≥1100px content width)
```
┌───────────────────────────────────────────────────────────────────────────────┐
│ Dashboard                                              [Atualizar]            │
│ Visão geral da postura de segurança dos websites autorizados                 │
├───────────────────────────────────────────────────────────────────────────────┤
│ ┌───────────────┐ ┌───────────────┐ ┌───────────────┐ ┌─────────────────────┐ │
│ │ Websites      │ │ Ativos        │ │ Scans         │ │ Vulnerab. abertas   │ │
│ │      0        │ │      0        │ │      0        │ │         0           │ │
│ │ sem websites  │ │ —             │ │ —             │ │ 0 críticas · 0 altas│ │
│ └───────────────┘ └───────────────┘ └───────────────┘ └─────────────────────┘ │
├──────────────────────────────────────────────┬────────────────────────────────┤
│ Vulnerabilidades por severidade              │ Atividade recente              │
│                                              │ ┌────────┬───────────┬───────┐ │
│  ● Crítica      ███████████████████ 0        │ │ Hora   │ Fornecedor│ Estado│ │
│  ● Alta         ████████████████   0         │ ├────────┴───────────┴───────┤ │
│  ● Média        ████████████       0         │ │      Nenhuma atividade       │ │
│  ● Baixa        ████████           0         │ │  As operações aparecerão aqui│ │
│  ○ Info         ████               0         │ └──────────────────────────────┘ │
│  [Sem vulnerabilidades registadas · Analisar Site]                            │
├──────────────────────────────────────────────┴────────────────────────────────┤
│ Estado dos fornecedores                                                       │
│ ┌─────────────────────┐ ┌─────────────────────┐ ┌─────────────────────┐       │
│ │ VulnRadar           │ │ Shodan              │ │ Guardr              │       │
│ │ ● Não configurado   │ │ ● Não configurado   │ │ ● Não configurado   │       │
│ │ Plano: — · Quota: — │ │ Plano: — · Quota: — │ │ Integração pendente │       │
│ │ [Configurar]        │ │ [Configurar]        │ │ [Configurar]        │       │
│ └─────────────────────┘ └─────────────────────┘ └─────────────────────┘       │
└───────────────────────────────────────────────────────────────────────────────┘
```
The empty-state copy inside the chart/activity cards replaces the plot/rows entirely when there is no data; in a populated state the chart/table occupies the card body.

### Anatomy and rules
- **Page header**: title “Dashboard”; subtitle “Visão geral da postura de segurança dos websites autorizados”; secondary action “Atualizar” with refresh icon (spinner/disabled while loading; refresh reloads all widgets).
- **KPI row**: exactly 4 cards: `Websites`, `Ativos`, `Scans`, `Vulnerabilidades abertas`. Each card: label (`kpi-label`, secondary), value (`display`, semantic colour only where meaningful: Websites primary; Vulnerabilidades abertas uses `status-critical` when > 0, otherwise primary; other values primary), one-line context caption. No decorative coloured dot replacing labels.
  - `Websites`: count of registered projects/sites; context “registados” or empty helper “sem websites”.
  - `Ativos`: count from persisted assets; `—` if not loaded/unknown.
  - `Scans`: total completed/recorded scans; `—` if not available.
  - `Vulnerabilidades abertas`: count of open findings (not fixed/false-positive); context shows critical/high counts or “sem findings”.
- **Severity distribution card**: title “Vulnerabilidades por severidade”; 5 rows with dot + label (Crítica, Alta, Média, Baixa, Info), horizontal bar scaled to max count (track `bg-surface`, fill status colour; 0 shows empty track), count right-aligned mono. No chart library required; custom painted bars are acceptable but must render axis labels/counts and accessible names/tooltips. Empty state: icon + “Sem vulnerabilidades registadas” + description “Execute uma análise num website autorizado para ver a distribuição por severidade.” + secondary/primary CTA “Analisar Site”. Loading: skeleton bars; error: inline error panel with “Tentar novamente”.
- **Recent activity card**: title “Atividade recente”; compact table columns Hora, Fornecedor, Operação, Estado (badge/status text). Last 10 operations; time mono; row 32px compact. Empty state panel (not a table row): “Nenhuma atividade recente” + “As operações aos fornecedores aparecerão aqui após executar análises.” Loading skeleton rows; error inline.
- **Provider status card**: title “Estado dos fornecedores”; 3 equal cards (VulnRadar, Shodan, Guardr) at ≥1100px, stacked at <1100px. Each shows provider name, truthful status badge (`Conectado`, `Desligado`, `Não configurado`, `Inválido`, `Falha`, `Termos pendentes`), plan/quota metadata (`—` when unknown), and secondary “Configurar” action navigating to Settings → Fornecedores. Guardr disabled state shows “Não configurado”/“Termos pendentes” and no active key action. Never show “Conectado”/quotas without real data.

### States
| State | Display |
|-------|---------|
| Empty (no data) | KPI values 0/`—` with honest helper captions; severity chart and recent activity show dedicated empty panels; providers show “Não configurado” |
| Loading | Skeleton KPI blocks, skeleton chart bars, 3–5 skeleton activity rows, provider card status placeholders; “Atualizar” disabled with spinner |
| Partial error | Inline error panel in affected card (e.g., “Não foi possível carregar a atividade recente” + “Tentar novamente”); other cards remain usable; optional toast |
| Provider failure | Provider card shows neutral/warning badge “Falha ao consultar” with details tooltip; other providers unaffected |
| Populated | All data from real sources; empty cards still use dedicated empty panels, not blank boxes |
| Resize | 4 KPI columns ≥1100px → 2x2 grid 900–1099px; chart/activity row 60/40 ≥1100px → stacked below; provider cards 3 columns → single column; no horizontal page scroll |

---

## 2. Analisar Site

### Goal
Guide an authorized passive analysis through four explicit stages: configure, confirm, execute, results. Private/unsafe URLs and scans without valid authorization must be blocked by design and by the orchestrator gate.

### Stages
1. **Configurar** — URL, authorization, scope, providers, profile.
2. **Confirmar** — summary, authorization gate, passive-only notice, final start action.
3. **Executar** — per-provider progress, cancellation, isolated failures.
4. **Resultados** — summary and top findings; partial failures clearly labeled.

A stepper appears under the page header on all steps (steps completed show check icon, current highlighted red dot/index, upcoming neutral).

### Step 1 — Configurar (layout ≥1100px)
```
┌────────────────────────────────────────────────────────────────────────────────┐
│ Analisar Site                                                                    │
│ Configurar uma análise passiva de um website autorizado                         │
│ ① Configurar ─── ② Confirmar ─── ③ Executar ─── ④ Resultados                   │
├──────────────────────────────────────────────────────────┬─────────────────────┤
│ Website                                                                           │
│ URL do Website *                                                                  │
│ [ https://...                                                  ]                  │
│ ○ HTTPS   ○ DNS   ○ IP público   ○ Scope            (pending until validated)    │
│                                                                                   │
│ Autorização *                                                                     │
│ [⚠ Nenhuma autorização registada para este website]                              │
│ [Registar Autorização]                                                           │
│                                                                                   │
│ Scope da Análise                                                                  │
│ Paths permitidos   [ /..................... ] [Adicionar]                        │
│                    (chips: /  ×)                                                  │
│ Paths excluídos    [ expressão regex......... ] [Adicionar]                      │
│                    (chips: /admin  ×)                                             │
│ Profundidade máx. [3]   [✓] Seguir redirects   Máx. redirects [10]               │
│                                                                                   │
│ Fornecedores de Análise                                                           │
│ [✓] VulnRadar — Análise passiva: headers, TLS, conteúdo, DNS, cookies, segredos  │
│ [✓] Shodan — Infraestrutura: portas, certificados, CVEs, geolocalização           │
│ [ ] Guardr — Headers, TLS, DNS, cookies, exposição  (desativado: termos pendentes)│
│                                                                                   │
│ Perfil de Análise                                                                 │
│ (○) Rápido — VulnRadar: headers, TLS, cookies                                     │
│ (●) Padrão — VulnRadar: todos os passivos · Shodan: host                          │
│ (○) Profundo — todos os passivos + AI code, secrets, supply                       │
│                                                                                   │
│ ⚠ Análise ativa (SQLi, XSS, CMDi) desativada. Requer confirmação explícita e      │
│   autorização separada. [Configurar análise ativa]                                │
├──────────────────────────────────────────────────────────┬─────────────────────┤
│ [Cancelar]                                    [Continuar] │ Resumo da análise   │
│                                                           │ URL: —              │
│                                                           │ Autorização: —      │
│                                                           │ Scope: —            │
│                                                           │ Fornecedores: —     │
│                                                           │ Perfil: Padrão      │
│                                                           │ Modo: Passivo       │
└──────────────────────────────────────────────────────────┴─────────────────────┘
```
The summary rail (280px) is sticky at ≥1100px and collapses to a compact summary strip/card above the form at <1100px; the form becomes one column. The footer action bar is sticky at the bottom of the view.

### Step 1 rules
- **URL card**: field label “URL do Website *”; placeholder `https://exemplo.com` as real placeholder (not prefilled text, never submitted), mono text; inline validation checklist: HTTPS, DNS, IP público, Scope. Each chip has pending/neutral icon, then success check or error icon only after real validation. Errors under field with explicit text (e.g., “Use um URL HTTPS válido”, “O domínio resolve para um IP privado/reservado”, “URL fora do scope autorizado”). `Continuar` disabled until URL is valid and authorization is valid. No fake ✓ icons on load.
- **Autorização card**: mandatory hard gate. If valid: success icon + “Autorização válida” badge, rows Responsável, Tipo, Expira (from real record), secondary “Gerir Autorização”. If missing/expired: warning card with “Nenhuma autorização registada para este website” or “Autorização expirada em …”, primary/secondary CTA “Registar Autorização”/“Gerir Autorização”; `Continuar` disabled; helper “É necessária uma autorização válida antes de iniciar qualquer análise.” Never show invented person names/expiry.
- **Scope card**: path allow/deny list editors as input + “Adicionar” producing removable chips/tags; allow empty default shown as helper “Todos os caminhos permitidos por omissão” (or explicit `/` chip). Depth spinner 1–10 default 3; checkbox “Seguir redirects” default on; max redirects spinner 1–20 default 10; validation for invalid regex with inline error. Use grid rows, not inline FlowLayout wrapping labels/fields.
- **Providers card**: selectable rows/cards with checkbox, name, description, status. VulnRadar and Shodan selected by default only if configured/available? Design: selectable but unconfigured provider shows “Não configurado” badge and disables selection until configured in Settings, with secondary link “Configurar”; Guardr row disabled with warning text “Integração pendente de validação dos termos de uso” and no selection. Selection requires at least one available provider; if none, disable Continue and show helper linking to Settings.
- **Profile card**: three radio cards (Rápido, Padrão, Profundo) with descriptions and provider coverage; default Padrão; keyboard arrow navigation; selected card border accent + radio marker.
- **Active scan notice**: warning banner (not a card) with warning icon and text “Análise ativa (SQLi, XSS, CMDi) desativada. Requer confirmação explícita e autorização separada.” Secondary/ghost button “Configurar análise ativa” disabled with tooltip “Requer autorização separada — disponível em fase futura” unless a real flow exists; never an active primary action.
- **Summary rail**: title “Resumo da análise”; key/value rows: URL (truncated + tooltip), Autorização (badge Válida/Pendente/Expirada), Scope (e.g., “1 permitido · 1 excluído” or “—”), Fornecedores (selected names or “Nenhum”), Perfil, Modo (“Passivo”). Sticky footer actions: “Cancelar” secondary (resets/returns; confirm only if form has unsaved changes? optional), primary “Continuar” disabled state clear with helper why disabled.

### Step 2 — Confirmar
- Same header/stepper; title “Confirmar análise”; summary cards read-only (Website URL, Authorization record, Scope, Providers, Profile, Modo “Passivo apenas”).
- Warning/info banner: “A análise é passiva. Nenhum teste ativo (SQLi, XSS, CMDi) será executado.” If active scan flag somehow requested, show blocking error and require separate authorization flow.
- Authorization gate re-checked: if invalid/expired between steps, return to step 1 or disable “Iniciar Análise” with error banner.
- Footer: “Voltar” secondary, “Iniciar Análise” primary; while starting, button loading/disabled; no duplicate submission. For provider failures/quota anticipated? not needed here.
- Copy: “Confirme o âmbito e os fornecedores. A análise só será executada com autorização válida.”

### Step 3 — Executar
- Header “Executar análise”, stepper active step 3; subtitle with URL and “Modo passivo”.
- Provider progress cards (one per selected/attempted provider; unconfigured omitted or shown disabled only if helpful):
  - Header: provider name + status badge (`Em execução`, `Concluído`, `Falhou`, `Quota excedida`, `Cancelado`, `Não configurado`).
  - Progress bar 4–6px (determinate only when real progress exists; otherwise indeterminate animated bar), percentage/state text, caption line with current stage (“A analisar conteúdo…”) + “Iniciado às HH:mm:ss · Decorrido 12s · Estimado —/5s” (use `—` when unknown).
- Overall status line: “A executar 2 de 3 fornecedores…” or “Concluído com avisos”; actions footer: “Cancelar análise” secondary/danger-inline; cancelling opens confirmation modal if work is in progress; after cancel, show cancelled state and actions “Voltar à configuração”/“Ver resultados parciais” if any.
- Partial failure: failed provider row shows error message + badge; others continue/finish; banner “Alguns fornecedores falharam. Os resultados disponíveis serão apresentados.” No single provider failure aborts all.
- No results panel is shown prematurely; right/bottom space isn't reserved as an empty black column.

### Step 4 — Resultados
- Header “Resultados da análise”; status line: “Análise concluída em 18s” or “Concluída com avisos”; summary chips: Fornecedores executados, Findings, severity counts (Crítica, Alta, Média, Baixa, Info) using badges.
- Partial failure banner if any provider failed/quota exceeded, listing provider + reason; button “Tentar novamente fornecedor” only if supported, otherwise text “Reexecute a análise após resolver o problema”.
- “Principais findings” table/panel: severity badge, title (truncated + tooltip), Ativo, Fornecedor, Confiança; empty state “Nenhum finding registado nesta análise” + description; row click opens Vulnerability detail if exists.
- Footer/actions: “Ver Vulnerabilidades” primary, “Nova análise” secondary (resets to step 1 after optional confirmation if results exist), maybe “Gerar relatório” ghost only if wired.
- If authorization expired mid-run/cancel: error panel with clear explanation + “Voltar à configuração”; preserve partial results if safely obtained, never mark scan successful.

### States matrix
| State | Required presentation |
|-------|-----------------------|
| Initial | Step 1; URL placeholder empty; validation chips pending/neutral; auth warning if no record; Continue disabled with clear reason; summary rail values `—` |
| Invalid URL | Inline error under URL + error chip; Continue disabled |
| No/expired auth | Warning/error card with CTA; Continue disabled; explicit helper text |
| No providers configured/selected | Providers helper + disabled Continue |
| Validating | Inline small spinner next to chips/field; actions disabled while validating |
| Confirm step | Read-only summary; active scan disabled notice; primary “Iniciar Análise” |
| Running | Provider progress cards; stop/cancel available; no partial fake percentages |
| Cancelled | Status badge “Cancelado”; banner with options to configure again or view partial results |
| Partial failure/quota | Failed provider isolated; other results preserved; explicit banner |
| Complete | Summary counts + top findings; actions to vulnerabilities/new scan |
| Narrow window | Single column; stepper compact (“Passo X de 4” or horizontal scroll internally); sticky footer wraps buttons without clipping |

---

## 3. Sites

### Goal
Inventory registered websites, authorization validity, scan history, and finding counts; primary actions add sites and start analysis only where authorization is valid.

### Layout
```
┌───────────────────────────────────────────────────────────────────────────────┐
│ Sites                                                    [+ Adicionar Website] │
│ Inventário de websites e estado das autorizações e análises                   │
├───────────────────────────────────────────────────────────────────────────────┤
│ [Buscar por domínio ou URL...         ] [Autorização: Todas ▼]    8 websites  │
│ (chips de filtros ativos removíveis, quando aplicável)                        │
├───────────────────────────────────────────────────────────────────────────────┤
│ ┌──┬─────────────┬────────────────────┬─────────────┬────────┬──────┬─────┬──┐│
│ │☐ │ Domínio     │ URL Principal      │ Última Análise│Autoriz.│Scans │Vulns│Ações│
│ ├──┼─────────────┼────────────────────┼─────────────┼────────┼──────┼─────┼──┤│
│ │☐ │ exemplo.com │ https://... (mono) │ 2h atrás    │ ● Válida│  5   │ 12  │ ⋮ ││
│ │☐ │ api.test.pt │ https://...        │ 1d atrás    │ ● Expira│  2   │  3  │ ⋮ ││
│ └──┴─────────────┴────────────────────┴─────────────┴────────┴──────┴─────┴──┘│
│ [3 selecionados]                      [Analisar Selecionados] [Exportar] [Eliminar]│
│                                                              N itens · Anterior 1/Y Próxima│
└───────────────────────────────────────────────────────────────────────────────┘
```
Empty state replaces the table body (header may remain for context):
```
        [globe icon]  Nenhum website registado
        Adicione o primeiro website para organizar autorizações e análises.
        [Adicionar Website]
```

### Anatomy and rules
- **Page header**: title “Sites”; subtitle “Inventário de websites e estado das autorizações e análises”; primary CTA “+ Adicionar Website” (add icon + label, auto-width).
- **Filter bar**: search (flex, min 240px, placeholder “Buscar por domínio ou URL...”); filter “Autorização” with options Todas, Autorizadas, Expiradas, Sem autorização; result count right (“N websites”); active filter chips removable below; `Ctrl+F` focuses search. Search/filter controls must be visibly mounted in the view and wired to filtering.
- **Table columns and priority**:
  - P0: select checkbox (40px, 36px only if bulk actions shown), Domínio (primary label, 160–220px), Autorização (badge; 120px), Scans (right-aligned mono, 64px), Vulnerabilidades (right-aligned mono, 76px; show 0 muted/em dash if unknown), Ações (96px: edit icon, analyze icon, delete icon; 28px icon buttons with tooltips).
  - P1: Última Análise (`. relative local time` or `Nunca` or `—`; 120–150px).
  - P2: URL Principal (mono truncated + tooltip; 220–300px); hidden below 1200px or accessible in detail panel. At 900–1199px hide P2 first, then allow internal table horizontal scroll if needed; never truncate headers to ambiguous fragments.
- **Sorting**: default by last analysis desc/domain; column header sort affordance; number columns right-aligned; row 40px default, 32px compact.
- **Selection and bulk actions**: selecting a row shows subtle selected styling (`bg-surface` + 3px left bar, not red fill) and activates pinned bulk bar with “N selecionados” + “Analisar Selecionados” (primary; only enabled if all selected have valid auth, otherwise disabled with tooltip/helper), “Exportar” (secondary), “Eliminar” (danger inline; opens confirmation modal listing count/names: “Eliminar N websites? Esta ação não pode ser anulada.” with Cancel default focus). Header checkbox toggles all visible rows, indeterminate state. Bulk bar never visible with 0 selection. Analyzer flow should respect auth gate.
- **Row open**: double-click row or Enter opens Site detail side sheet; row click single selects. Detail sheet:
  - Width 360–400px at ≥1200px, full-height right panel replacing or overlaying content (not clipped); below 1200px use large modal 720px / full-width.
  - Header: domain title (mono/heading-md), close icon button; sections: “Resumo” (URL, registered date, last analysis, authorization status badge, scope summary), “Vulnerabilidades (N)” (severity counts, link “Ver todas” filters Vulnerabilities by site), “Histórico de análises (N)” (recent 3 rows date/providers/count; “Ver histórico”), “Infraestrutura (Shodan)” clearly labeled separate provider data (IP, ports, cert, org, country or “Sem dados de infraestrutura”); footer actions “Editar” secondary, “Analisar” primary (disabled if auth invalid, tooltip), “Relatório” secondary, “Eliminar” danger inline. If absent data, show explicit “—/Sem dados” states, not fabricated rows.
- **Add Website modal** (standard 560px): title “Adicionar Website”; URL field required with HTTPS validation (same validator/checklist as Analyze initial, no private/reserved IPs); Nome opcional; helper “É necessária uma autorização válida para analisar este website.”; footer “Cancelar” secondary + “Adicionar” primary disabled until valid; successful add shows toast “Website adicionado” and refreshes list or shows error inline (duplicate/invalid). If authorization exists, show badge; otherwise CTA/link “Registar Autorização” after add or from detail. Do not auto-analyze.
- **Pagination**: bottom right “Anterior” / “Página X de Y” / “Próxima”, left “N itens”; only shown when items exist; controls disabled at bounds; wired to page model.

### States
| State | Presentation |
|-------|--------------|
| Empty | Empty panel with globe/server icon, “Nenhum website registado”, description, primary “Adicionar Website” |
| Loading | Skeleton table rows (3–5) with skeleton toolbar placeholders; actions disabled |
| Error | Inline error panel in content area “Não foi possível carregar os websites” + “Tentar novamente” |
| Search/filter no results | “Nenhum website encontrado” + “Tente ajustar a pesquisa ou os filtros.” + secondary “Limpar filtros” |
| Selection | Bulk bar visible with count/actions; rows show subtle selected state + left bar; header checkbox indeterminate |
| Auth invalid rows | Authorization badge warning/error (“Expirada”, “Sem autorização”); analyze action disabled with tooltip if invalid |
| Add error | Inline field error in modal (invalid URL/private IP/duplicate); modal stays open; no fake success |
| Detail unavailable | Inline “Não foi possível carregar os detalhes” + retry inside sheet |
| Narrow width | P2 hidden / internal table scroll; toolbar wraps; detail becomes modal; bulk bar wraps without clipped buttons |

---

## 4. Vulnerabilidades

### Goal
Triage findings from external providers with clear severity, source, confidence, status, and detailed evidence/remediation. Shodan/infrastructure data is labeled as provider-sourced and never presented as automatic vulnerability confirmation.

### Layout
```
┌───────────────────────────────────────────────────────────────────────────────┐
│ Vulnerabilidades                                                   [Exportar] │
│ Findings dos fornecedores externos e estado de triagem                       │
├───────────────────────────────────────────────────────────────────────────────┤
│ [Buscar por título, CVE ou ativo...] [Severidade ▼] [Origem ▼] [Estado ▼] [Website ▼]│
│ (chips de filtros ativos removíveis)                          50 itens        │
├───────────────────────────────────────────────────────────────────────────────┤
│ ┌────────────┬─────────────────────────────┬──────────┬─────────┬──────┬─────┐│
│ │ Severidade │ Título                      │ Ativo    │ Origem  │ Conf.│Estado││
│ ├────────────┼─────────────────────────────┼──────────┼─────────┼──────┼─────┤│
│ │ ● Crítica  │ Missing HSTS                │ exemplo..│ VulnRadar│ Alta │ Novo ││
│ │ ● Alta     │ CSP ausente                │ exemplo..│ VulnRadar│ Alta │ Novo ││
│ └────────────┴─────────────────────────────┴──────────┴─────────┴──────┴─────┘│
│ [50 itens]                                  [Anterior] Página 1 de 3 [Próxima] │
└───────────────────────────────────────────────────────────────────────────────┘
```
Row action/open affordance is an icon button at the end or double-click/Enter; no checkbox column unless bulk triage is approved (not in current MVP).

### Anatomy and rules
- **Page header**: “Vulnerabilidades”; subtitle “Findings dos fornecedores externos e estado de triagem”; secondary “Exportar” (download icon + label; disabled with tooltip when no data/export unimplemented).
- **Filter bar**: search flex (“Buscar por título, CVE ou ativo...”); labeled filters: Severidade (Todas, Crítica, Alta, Média, Baixa, Info), Origem (Todos, VulnRadar, Shodan, Guardr), Estado (Todos, Novo, Em investigação, Confirmado, Falso positivo, Corrigido, Regressão), Website (Todos + lista de sites; optionally hidden if none). Use explicit micro-labels above each control (or compact labeled grouping) so repeated “Todos” is never ambiguous. Search/filters wrap to 2 rows <1100px; active filters show removable chips + “Limpar filtros” ghost; result count visible.
- **Table columns** (default 40px rows):
  - Severidade (P0, 92px, badge with dot + “Crítica/Alta/Média/Baixa/Info”; full label not truncated).
  - Título (P0, flexible, min 240px; truncated ellipsis + tooltip; body font).
  - Ativo (P1, 140px; site/domain truncated + tooltip).
  - Origem (P1, 100px; VulnRadar/Shodan/Guardr text; provider is never hidden).
  - Confiança (P2, 90px; badge/text “Alta/Média/Baixa”).
  - 1ª Deteção (P2, 120px; relative time + tooltip full timestamp, mono/caption).
  - Estado (P0, 112px; badge).
  - Abrir (P0, 40px; icon button with accessible name “Abrir detalhes”; double-click/Enter also opens).
  - Responsive: P0 always visible; P1 hidden or internal horizontal scroll 900–1199px; P2 available in detail; columns have tooltips on truncated values; headers never show “Seve...” fragments.
- **Pagination**: 50 items/page (configurable later); “N itens” left, Anterior/Página X de Y/Próxima right; correctly disabled/wired; hidden when empty.
- **Detail modal** (large 720–760px; body scrolls):
  - Header: severity badge + vulnerability title (`heading-lg`), finding ID/short hash caption (copyable), close icon button.
  - Meta row/grid: Ativo (URL), Origem, Confiança, Identificador externo/CWE if present, Detetado em (full timestamp), Estado badge. Values `—` if absent; no invented CWE/references.
  - Sections: “Descrição” (body, wraps), “Evidência” code viewer (sanitized badge, copy icon, header/section heading; empty message “Sem evidência disponível”), “Recomendação” code viewer with monospace config snippets (only provider-supplied/curated content; empty “Sem recomendação disponível”), “Referências” list/chips (only real links/IDs; if none omit or show “—”). Infrastructure fields from Shodan are labeled “Origem: Shodan — dados de infraestrutura”.
  - Status control: radio/segmented chips for Novo, Em investigação, Confirmado, Falso positivo, Corrigido, Regressão; shows current value; changes mark unsaved state and enable footer primary “Guardar estado” (disabled while saving; success toast or inline saved feedback; error inline). If persistence unavailable, control disabled with explanation.
  - Footer: “Copiar ID” ghost, “Copiar Evidência” ghost/secondary (disabled if none), “Fechar” secondary, “Guardar estado” primary rightmost (enabled only when changed). Close icon + Escape close; if unsaved changes, confirm discard modal or warn inline.
- **Provider/source integrity**: confidence is displayed as text+colour, not colour only; source always visible in table and detail; no merging that hides provider origin.

### States
| State | Presentation |
|-------|--------------|
| Empty | Empty panel bug/shield icon, “Nenhuma vulnerabilidade encontrada”, “Execute uma análise num website autorizado para recolher findings dos fornecedores.” + primary “Analisar Site” |
| Loading | Skeleton rows + disabled filters/export |
| Error | Inline error panel “Não foi possível carregar as vulnerabilidades” + “Tentar novamente” |
| Filter no results | “Nenhum resultado com estes filtros” + “Limpar filtros” secondary |
| Partial provider data | Subtle banner “Alguns fornecedores não responderam. Os resultados disponíveis estão visíveis.” with provider names/reasons; table remains usable |
| Detail loading/error | Modal opens with header/meta skeleton or inline “Não foi possível carregar os detalhes” + retry; close remains available |
| Save status | Loading state in “Guardar estado”; success inline/toast; error inline with retry; no fake success |
| Long evidence | Code block scrolls horizontally inside; modal body scrolls vertically; header/footer stay fixed |
| Narrow width | Priority columns; toolbar wraps; modal near-full-width (screen −48px) with stacked meta and scrollable body |

---

## 5. Histórico

### Goal
Audit trail of provider operations with sanitized request/response inspection. Secrets must be visibly redacted as `***REDACTED***`; logs/history are append-only/audited separately from UI concerns.

### Layout
```
┌───────────────────────────────────────────────────────────────────────────────┐
│ Histórico                                                       [Exportar CSV] │
│ Operações aos fornecedores e conteúdo sanitizado                              │
├───────────────────────────────────────────────────────────────────────────────┤
│ [Período: Últimas 24h ▼] [Fornecedor: Todos ▼] [Estado: Todos ▼] [Ativo: Todos ▼]│
│ (chips de filtros ativos removíveis)                          100 itens       │
├───────────────────────────────────────────────────────────────────────────────┤
│ ┌──────────────┬───────────┬────────┬───────────────────┬────────┬────────┐   │
│ │ Timestamp    │ Fornecedor│ Método │ Endpoint          │ Estado │ Duração│   │
│ ├──────────────┼───────────┼────────┼───────────────────┼────────┼────────┤   │
│ │ 14:32:15     │ VulnRadar │ POST   │ /api/v3/scan      │ ● Sucesso│ 2.8s  │   │
│ │ 14:32:18     │ VulnRadar │ GET    │ /scan/123         │ ● Sucesso│ 0.3s  │   │
│ └──────────────┴───────────┴────────┴───────────────────┴────────┴────────┘   │
│ [100 itens]                                  [Anterior] Página 1 de 5 [Próxima] │
└───────────────────────────────────────────────────────────────────────────────┘
```
The `Erro` column (P2) is shown only when width allows (≥1280px) or made available in the detail modal; long endpoints truncate with tooltip.

### Anatomy and rules
- **Page header**: “Histórico”; subtitle “Operações aos fornecedores e conteúdo sanitizado”; secondary “Exportar CSV” with download icon (disabled with tooltip when no records/export unimplemented).
- **Filter bar**: labeled selects: Período (Últimas 24h, Últimos 7 dias, Últimos 30 dias, Todo o histórico; default Últimas 24h or 7 days consistent with data policies), Fornecedor (Todos, VulnRadar, Shodan, Guardr), Estado (Todos, Sucesso, Erro, Quota excedida, Cancelado), Ativo (Todos + sites). Active chips removable; count right; filters wrap 2 rows <1100px; values drive table.
- **Table columns** (40px rows default, 32/48 density):
  - Timestamp (P0, 150px, mono, local date/time or relative + full timestamp tooltip; use consistent format e.g. `dd/MM HH:mm:ss` or locale; no bare `—` empty row).
  - Fornecedor (P0, 104px).
  - Método (P0, 76px, mono uppercase `GET/POST` etc.).
  - Endpoint (P0, flexible min 220px, mono truncated + tooltip; no wrapping).
  - Estado (P0, 120px, badge: Sucesso/Erro/Quota excedida/Cancelado with text + icon/dot; not colour alone).
  - Duração (P1, 84px, right-aligned mono `2.8s`/`2841 ms` consistent; `—` if unknown).
  - Erro (P2, flexible; truncated message tooltip; hidden below 1200px; full error shown in detail modal). No ambiguity with empty row.
  - Row open via action icon/double-click/Enter; no row checkbox (unless bulk delete approved; not in MVP).
- **Detail modal** (large 720–760px; body scrolls):
  - Header: title “Operação: <Fornecedor> <Método> <Endpoint truncado>” + short operation ID; close icon button; metadata row: Timestamp full, Duração, Estado badge, maybe provider/asset; optional error banner if error status with sanitized error message.
  - Security indicator: neutral badge “Conteúdo sanitizado” near Request/Response headings; explanation caption “Cabeçalhos de autorização, chaves e cookies são redigidos antes da apresentação.”
  - Two code viewers stacked: “Request (sanitizado)” and “Response (sanitizado)”, each with header label, copy icon button (accessible name), `bg-inset` background, mono 12px, internal horizontal scroll, max-height around 220–260px with internal vertical scroll if longer; empty state “Sem conteúdo de request disponível”/“Sem conteúdo de response disponível”. JSON/text is displayed as stored/sanitized; no fake sample payload when fields absent.
  - Footer: “Copiar Request” ghost/secondary (disabled if empty), “Copiar Response” ghost/secondary, “Ver Finding Gerado” secondary only when linked finding exists, “Fechar” primary/secondary rightmost; copy actions show toast/confirmation “Copiado para a área de transferência”.
- **Pagination**: 50 or 100 per page (choose one consistently; recommended 50); count left, controls right; hidden when empty; wired.

### States
| State | Presentation |
|-------|--------------|
| Empty | Empty panel history/clock icon, “Histórico vazio”, “As operações aos fornecedores aparecerão aqui após executar análises.” + primary “Analisar Site” |
| Loading | Skeleton rows + disabled filters/export |
| Error | Inline error panel “Não foi possível carregar o histórico” + “Tentar novamente” |
| Filter no results | “Nenhum resultado com estes filtros” + “Limpar filtros” |
| Sanitized indicator | Visible “Sanitizado” neutral badge in detail modal headers/sections; never display unredacted secrets even if payload contains placeholder redaction |
| Long payload | Internal code viewer horizontal/vertical scroll; modal body scroll; no page horizontal scroll |
| Detail loading/error | Inline loading/error inside modal with retry; close available |
| Narrow width | Hide P2 Erro; internal table scroll; toolbar wraps; detail modal full width minus margins |

---

## 6. Relatórios

### Goal
Generate scoped technical reports (PDF/HTML/JSON/SARIF; Markdown reserved for a later phase) and manage generated files. The wizard must be a real modal/step flow with validation and truthful output.

### Main view layout
```
┌───────────────────────────────────────────────────────────────────────────────┐
│ Relatórios                                                  [+ Gerar Relatório]│
│ Gerar e gerir relatórios técnicos das análises autorizadas                    │
├───────────────────────────────────────────────────────────────────────────────┤
│ ┌──────────────────────────────┬──────────┬─────────────┬─────────┬─────────┐ │
│ │ Nome                         │ Formato  │ Gerado em   │ Tamanho │ Ações   │ │
│ ├──────────────────────────────┼──────────┼─────────────┼─────────┼─────────┤ │
│ │ relatorio-20261214-143245.pdf│ PDF      │ 14:32       │ 2.3 MB  │ [⤓] [🗑]│ │
│ └──────────────────────────────┴──────────┴─────────────┴─────────┴─────────┘ │
└───────────────────────────────────────────────────────────────────────────────┘
```
(Use outline download/delete icons, not emoji; actions have tooltips.)

Empty state replaces the table body:
```
     [report/file icon]  Nenhum relatório gerado
     Gere um relatório com o âmbito, formato e opções pretendidos.
     [Gerar Relatório]
```

### Main view rules
- **Page header**: “Relatórios”; subtitle “Gerar e gerir relatórios técnicos das análises autorizadas”; primary CTA “+ Gerar Relatório” (plus/report icon + label; auto-width).
- **Reports table**: Nome (P0, flex mono truncated + tooltip, filename only), Formato (P0, 88px badge: PDF/HTML/JSON/SARIF/Markdown), Gerado em (P1, 140px locale date/time), Tamanho (P1, 92px right-aligned mono, `—` if unknown), Ações (P0, 96px: download icon, delete icon; 28px icon buttons with accessible names/tooltips). 40px rows.
- **Row actions**: Download opens/saves the real file (disabled with tooltip if file missing/unavailable, show inline error/toast); Delete opens confirmation modal “Eliminar relatório? O ficheiro <nome> será removido permanentemente.” with Cancel default + danger-inline/confirm action; success updates list with real remaining count; error shows inline/toast. Do not fabricate file rows or sizes.
- **Pagination** only if reports exceed page size (e.g., 50); otherwise show count in toolbar; no dead controls.
- **Empty/loading/error**: as above; loading skeleton rows; error inline retry.

### Generate report wizard (modal, wide 920px; max height screen −80px; body scrolls)
- **Header**: title “Gerar Relatório”, subtitle “Passo X de 4 · <nome do passo>”, close icon button (confirm discard if wizard has progress? optional).
- **Stepper**: 4 steps: Escopo → Formato → Opções → Resultado. Current highlighted red index/dot + primary text; completed success check; upcoming neutral; connectors `border-subtle`. Compact “Passo X de 4” at narrow widths.
- **Footer**: left/right arrangement: secondary “Cancelar” (or “Voltar” from step 2+), primary “Próximo” (steps 1–2), “Gerar Relatório” (step 3), “Fechar” (step 4). Buttons disabled until current step is valid; loading spinner while generating; footer fixed while body scrolls.
- **Step 1 — Escopo**:
  - Card “Websites para incluir”: radio “Todos os websites” / “Selecionar websites…” with checkbox list/search for sites (domain + checkbox; disabled if no sites; select-all). Validation: at least one website if “Selecionar” chosen; no sites at all → inline banner “Não existem websites registados para incluir num relatório.” + disabled Next, optional link to Sites.
  - Card “Período”: radio “Todo o histórico” / “Últimos 30 dias” / “Personalizado” with Início/Fim date fields (valid range: start ≤ end, not in future beyond today? at least start≤end); explicit date format hint; error inline if invalid.
  - Card “Filtros de vulnerabilidades”: multi-select chips/checkboxes for Severidade (Crítica, Alta, Média, Baixa, Info), Estado (Novo, Em investigação, Confirmado, Falso positivo, Corrigido, Regressão), Fornecedor (VulnRadar, Shodan, Guardr available statuses); default all selected (or sensible defaults matching spec; display selected count). Summary line “Âmbito: N websites · Y findings estimados” only if computed from real query; otherwise omit estimate.
- **Step 2 — Formato**:
  - Format cards grid (3 columns ≥760px, 2 columns narrow): PDF, HTML, JSON, SARIF, Markdown. Each card: icon from `CTIcon` (file, globe, code/braces, report/shield, file-text; no emoji), name `heading-md`, short description `body-sm` secondary, radio/check state. Selected card: 2px accent border + check/radio indicator + subtle red-tinted background; keyboard arrow navigation; focused ring.
  - Markdown card: disabled with trailing neutral badge “Fase 2” and description “Documentação leve (disponível em fase futura)”; not selectable in MVP unless explicitly approved.
  - Descriptions: PDF “Relatório pronto para impressão e arquivo”; HTML “Visualização offline no navegador”; JSON “Dados estruturados para automação”; SARIF “Formato para ferramentas de análise de segurança (GitHub Security Tab)”; Markdown “Documentação leve (Fase 2)”.
  - Default selection PDF; Next enabled when a supported format is selected.
- **Step 3 — Opções**:
  - Card “Metadados do relatório”: Título (default generated at runtime like “Relatório de Segurança — <mês/ano>” using real current date/locale, editable; required), Autor (optional text, no fake person), Organização (optional), Classificação radio “Interna” (default) / “Confidencial” / “Pública”.
  - Card “Conteúdo”: checkboxes “Sumário executivo” (on), “Estatísticas gerais” (on), “Vulnerabilidades detalhadas” (on), “Evidências técnicas” (on), “Recomendações de remediação” (on), “Referências (CWE, OWASP, RFC)” (on), “Mapeamento compliance (PCI DSS, ISO 27001, OWASP Top 10)” (off; if not supported in current scope, disable with “Em fase futura” helper). Validation: at least one content section selected or show warning; recommended require at least one.
  - Card “Opções PDF/HTML”: checkboxes “Índice” (on), “Numeração de páginas” (on), “Cabeçalho/rodapé com título e data” (on), “Marca d'água ‘CONFIDENCIAL’” (off; enabled only when classification Confidencial or PDF/HTML? simplify: enabled when PDF/HTML selected; if format not PDF/HTML, hide/disable this card with note “Apenas para formatos PDF e HTML”).
- **Generating state** (inside wizard, after Gerar): progress/step line “A gerar relatório…” with spinner, per-format/phase text, cancel request button (best-effort; explain if not cancellable), footer primary disabled/loading. Error stays in wizard body with retry + back to options; no wizard close without confirmation if generation in progress? At least prevent accidental loss; show error details sanitized.
- **Step 4 — Resultado**:
  - Success state: success icon + “Relatório gerado com sucesso” (heading/body); if partial failure: warning state “Relatório gerado com avisos” + list failed formats with error, successful files listed.
  - File list/table: each generated file row with icon, filename (mono truncated/tooltip), format badge, size right mono, download icon button; real file names/sizes only. Empty list impossible on success.
  - Path read-only field/label “Guardado em: <real path>”; actions “Abrir Pasta” secondary (if supported; disabled with tooltip otherwise), “Copiar Caminho” ghost.
  - Footer: “Novo Relatório” secondary (returns to step 1 with reset state or confirmation if data exists), “Fechar” primary (closes wizard, refreshes reports list).

### States
| State | Presentation |
|-------|--------------|
| No reports | Empty panel file/report icon + title/description + primary “Gerar Relatório” |
| Loading list | Skeleton rows; CTA may remain disabled until loaded |
| List error | Inline error panel + retry |
| Wizard no sites | Banner in step 1, Next disabled, helper to add a site |
| Invalid period/filters | Inline field errors; Next disabled; no silent defaults |
| Generating | Spinner/progress in wizard; buttons disabled/loading; cancel semantics explicit |
| Generation error | Inline error state with concise message + “Tentar novamente”/“Voltar às opções”; no fake files |
| Partial failure | Warning result with successful downloads + failed formats/reasons |
| Missing file on download | Error toast/inline “Ficheiro não encontrado”; disabled tooltip if known unavailable; never fake download |
| Delete | Confirmation modal; Cancel default; success toast + real remaining list |
| Narrow width | Wizard full-width minus margins; format cards 2 columns; stepper compact; body scrolls; footer buttons wrap no clipping |

---

## 7. Configurações

### Goal
Configure providers/keys securely, analysis defaults, interface preferences, local data/log controls, with truthful state and no destructive action without confirmation.

### Layout — general
- **Page header**: “Configurações”; subtitle “Fornecedores, comportamento de análise e preferências locais”; no primary page action (actions live in tabs/cards).
- **Tabs** (focusable, keyboard arrows, visible focus ring): `Fornecedores`, `Análise`, `Interface`, `Avançado`, `Logs`. Tab content area scrolls vertically independently when needed (never clip Guardr footer at 600px height); content max width 880px, left-aligned with 16–24px padding.

### 7.1 Fornecedores tab
Single-column provider cards (max width 880px), consistent card anatomy (header name + enable checkbox right; body fields; footer actions):
```
┌──────────────────────────────────────────────────────────────────────────┐
│ VulnRadar                                              [✓] Ativado      │
├──────────────────────────────────────────────────────────────────────────┤
│ Chave API                                                                │
│ [ •••••••••••••••••••••••••••••••••••••••••••••  ] [👁 icon button]      │
│ Armazenada encriptada no KeyStore local.                                 │
│                                                                          │
│ ● Não configurada   Plano: —   Quota: —   Último teste: —                 │
│ Scanners padrão: headers, TLS, conteúdo, cookies, DNS, segredos…         │
│                                                        [Testar Conexão] [Guardar]│
└──────────────────────────────────────────────────────────────────────────┘
```
- **Provider card common**: header title `heading-md`; enable checkbox labeled “Ativado” (toggle semantics clear; disabled when no key? Allow enabling after saved key only, or show disabled with helper “Configure uma chave antes de ativar”; design: enabled only when key saved/valid or explicitly allow with validation error on test—recommended disable with tooltip if no key); body key field uses `CTPasswordField` with show/hide eye icon button (accessible names “Mostrar chave”/“Ocultar chave”), placeholder “Introduzir chave API” when empty (not literal “API Key” as value); helper caption “Armazenada encriptada no KeyStore local.”; meta row with status badge (real state: `Não configurada`, `Conectado`, `Inválida`, `Falha`, `Desativado`), Plano `—` if unknown, Quota `—` if unknown, Último teste `—`/timestamp; provider-specific note; footer right-aligned secondary “Testar Conexão” (enabled only with entered/saved key, shows spinner/loading state) and primary “Guardar” (enabled only when key/dirty changed; saves to KeyStore; toast “Chave guardada” or inline error; never logs key). Test result updates status badge/quota from real response or shows inline error (invalid key, network error, quota) without fabricating success.
- **VulnRadar**: description/note “Scanners padrão: headers, TLS, conteúdo, cookies, DNS, segredos…” (actual configured list); card copy “Análise passiva de websites”.
- **Shodan**: note “Modo: BYOK — o utilizador fornece a própria chave.”; description “Infraestrutura: portas, certificados, CVEs, geolocalização.”; same key/status mechanism.
- **Guardr**: header checkbox disabled unchecked labeled “Ativado”; warning banner inside card body “Integração pendente de validação dos termos de uso.”; key field disabled with helper “Disponível após validação dos termos”; status badge neutral “Termos não validados para uso comercial”; footer actions “Validar Termos” primary (only if flow implemented; otherwise disabled with tooltip), “Documentação” secondary (disabled with tooltip if no URL/flow). Card remains readable (not opacity-dimmed below contrast); use neutral border + disabled fields.
- **States**: loading saved settings skeleton; save error inline; key invalid field error + status; testing button loading; quota exceeded warning badge/helper; enabled provider without key validation; no hardcoded “Conectado”/quotas.

### 7.2 Análise tab
Sections as cards (max width 880px):
- **Perfil Padrão**: labeled fields in two-column form grid at ≥1100px (label column 180–200px, control flexible), stacked below:
  - “Perfil padrão” combo: Rápido / Padrão (default) / Profundo; helper describing selected profile impact.
  - “Timeout de conexão (s)” spinner 5–120 step 5 default 30.
  - “Timeout de leitura (s)” spinner 10–300 step 10 default 60.
  - “Máximo de redirects” spinner 1–50 default 10.
  - “User-Agent” full-width text field with default value `CyberTrace/1.0 (+https://github.com/EdilBorg/cybertrace)`; mono if URL-like; validate non-empty/wrapped.
  - Footer action “Guardar alterações” primary (disabled until dirty) or explicit auto-save indicator? Recommend explicit Guardar with toast; avoid unsaved silent changes. If card uses immediate settings, provide one footer per tab “Guardar alterações” sticky/enabled when dirty. Choose one pattern: tab-level footer “Guardar alterações” + “Repor predefinições” secondary? Keep simple: each settings tab has a footer bar with “Repor predefinições” ghost/secondary and “Guardar alterações” primary disabled until dirty; save error inline/toast. For Interface/Avançado logs maybe actions are immediate; spec can mention provider card has own Guardar for keys.
- **Comportamento**: checkboxes:
  - “Validar SSL estrito” (checked; security default; if toggling off is sensitive, warn inline and require confirmation? At least helper).
  - “Seguir redirects (com revalidação DNS)” (checked).
  - “Bloquear IPs privados em redirects” (checked).
  - “Proteção DNS rebinding (TTL 60s)” (checked).
  - “Análise ativa por padrão (requer confirmação)” — unchecked and **disabled** in MVP with helper “A análise ativa está desativada nesta versão e requer autorização separada.” Never present an enabled checkbox that contradicts passive-only MVP; do not include “por defecto”.
- Layout: labels/controls aligned via grid; no horizontal clipping at 900px; vertical scroll if content exceeds; errors inline near fields.

### 7.3 Interface tab
Cards (max width 880px):
- **Idioma**: select “Português (Portugal)” / “Português (Brasil)” and optionally “English” disabled with badge/helper “Em preparação” if no complete bundle; note “* Requer reinício da aplicação” `caption` secondary. If only Portuguese bundles are complete, keep English disabled; never show an option that switches to missing keys.
- **Tema**: select or radio options “Escuro (Padrão)” selected, “Claro” and “Sistema” disabled with helper “Disponível em fase futura” (MVP dark only; avoid dead theme switch). No sun icon in top bar unless functional.
- **Densidade**: radio cards or select “Compacta” / “Confortável” (default) / “Espaçosa”; preview line “Altura da linha da tabela: 32px / 40px / 48px” with a live mini-row preview or static sample labels; if not wired in MVP, disable with helper or implement via table row height in plan.
- **Sidebar**: checkboxes “Iniciar expandida” (checked default), “Mostrar tooltips no modo colapsado” (checked default); helper “A barra recolhe automaticamente em janelas com menos de 1100px.”; changes apply on save/restart as documented.
- Tab footer: “Repor predefinições” secondary + “Guardar alterações” primary (dirty only) if settings are persisted; otherwise inline confirmation toast.

### 7.4 Avançado tab
Cards (max width 880px):
- **Dados**: “Diretório de dados” read-only field showing real path + folder picker icon button (if folder chooser implemented; otherwise disabled with tooltip); meta row “Tamanho da BD: —” (real size or `—`; never hardcoded 12.4 MB), “Último backup: —/Nunca/data real”; action row “Exportar Dados” secondary, “Importar Dados” secondary, “Backup Agora” primary; each operation opens confirmation/chooser, shows progress/toast/error; export while provider key? Ensure keys excluded/encrypted policy per product, but UI simply labels “Exportar Dados” and explains scope in confirmation/helper. No fake sizes.
- **Zona de risco** (separate card with border tinted critical, heading `heading-md` with warning icon): warning text “Estas ações são irreversíveis.”; buttons:
  - “Redefinir Configurações” secondary (confirmation modal).
  - “Limpar Histórico” danger inline (confirmation modal).
  - “Reset Completo” danger inline (strong confirmation modal requiring explicit confirm; Cancel default focus).
  - Each confirmation explains exact effect and cannot execute on single click; success/failure feedback via toast/inline.
- **Sobre**: version from build metadata (e.g., `CyberTrace v1.0.0-SNAPSHOT` if real), tech line “Java 21 · Swing (FlatLaf) · SQLite · Gradle”, license status from project (“Licença: [estado real]”/“Pendente” only while actually pending), copyright “© 2026 EdilBorg”; actions “Ver Licenças de Terceiros” secondary, “Verificar Atualizações” secondary disabled with tooltip “Não disponível nesta versão” unless implemented (no fake update check).

### 7.5 Logs tab
Cards (max width 880px) — separated from Avançado per 5-tab spec:
- **Registo**: “Nível de log” select DEBUG / INFO (default) / WARN / ERROR; file path read-only real path (e.g., `~/.cybertrace/logs/cybertrace.log` resolved/displayed); rotation checkbox rows “Rotação diária” checked, “Máx. 10 ficheiros” checked, “Máx. 50 MB” checked; security log row “Log de segurança (append-only, HMAC)” shown checked and disabled with helper “Sempre ativo; não pode ser desativado na interface.” (do not allow disabling a security control); actions “Ver Logs” secondary and “Limpar Logs” danger inline with confirmation modal “Limpar logs? …” Cancel default; errors inline/toast.
- Labels/controls align in grid; scrollable; no clipped buttons at 900x600.

### Settings states matrix
| State | Presentation |
|-------|--------------|
| Loading | Skeleton cards/tab content; actions disabled |
| Key not set | Placeholder “Introduzir chave API”; status badge “Não configurada”; “Testar Conexão” disabled; “Guardar” disabled until dirty; “Ativado” disabled with helper or allowed only after save (no fake connected state) |
| Key invalid | Inline error under field “Chave inválida ou rejeitada pelo fornecedor.”; status badge “Inválida”; test/status updates from real error; key remains masked |
| Testing | Button loading spinner/disabled; inline “A testar ligação…” |
| Connected | Status badge “Conectado”; plan/quota from response or `—`; last test timestamp real |
| Quota exceeded | Warning badge/helper “Quota excedida”; no fake quota values; testing/analysis messaging reflects provider limit |
| Guardr disabled | Neutral/disabled card with warning banner, disabled key/checkbox, neutral “Termos não validados…” badge, “Validar Termos”/“Documentação” disabled if not implemented |
| Dirty form | “Guardar alterações” enabled; discard/leave confirm only if navigation would lose changes (optional); save success toast, error inline |
| Destructive confirm | Modal explains action impact, Cancel default focus, confirm button danger confirm; success updates UI truthfully |
| Narrow width | Form labels stacked above controls; tabs remain keyboard accessible (scroll/compact if needed); content scrolls vertically; buttons wrap without clipping |

---

## 8. Cross-Section Patterns

### Navigation state
| Section | Sidebar item | Page title | Subtitle/context (short) |
|---------|--------------|------------|--------------------------|
| Dashboard | Dashboard | Dashboard | Visão geral da postura de segurança… |
| Analisar Site | Analisar Site | Analisar Site | Configurar uma análise passiva autorizada… |
| Sites | Sites | Sites | Inventário de websites e autorizações… |
| Vulnerabilidades | Vulnerabilidades | Vulnerabilidades | Findings dos fornecedores externos… |
| Histórico | Histórico | Histórico | Operações aos fornecedores e conteúdo sanitizado |
| Relatórios | Relatórios | Relatórios | Gerar e gerir relatórios técnicos… |
| Configurações | Configurações | Configurações | Fornecedores, comportamento de análise e preferências locais |

### Error/state copy reference (Portuguese)
- Generic load error: “Não foi possível carregar …” + “Tentar novamente”.
- Filter no results: “Nenhum resultado com estes filtros” + “Limpar filtros”.
- Unsaved/auth gate: “É necessária uma autorização válida antes de iniciar qualquer análise.”
- Active scan: “Análise ativa (SQLi, XSS, CMDi) desativada. Requer confirmação explícita e autorização separada.”
- Provider partial: “Alguns fornecedores não responderam. Os resultados disponíveis estão visíveis.”
- Sanitized: “Conteúdo sanitizado” + “Cabeçalhos de autorização, chaves e cookies são redigidos antes da apresentação.”
- Confirm delete site: “Eliminar N websites? Esta ação não pode ser anulada.”
- Confirm delete report: “Eliminar relatório? O ficheiro <nome> será removido permanentemente.”
- Reset complete: “Reset completo? Todos os dados locais e configurações serão eliminados. Esta ação é irreversível.”

### Keyboard and tooltips
- All icon-only buttons: accessible name + tooltip (e.g., “Atualizar”, “Fechar”, “Mostrar chave”, “Copiar evidência”, “Eliminar website”).
- Compact sidebar: full nav label tooltip + accessible name on every item.
- Truncated table cells: tooltip with complete value (500ms delay).
- Severity/status badges: tooltip with full label/meaning when abbreviated; labels are never color-only.
- Table row: Enter opens detail/action when available; Space toggles selection only in screens with checkboxes; focus ring visible.
- Tabs: Left/Right arrow navigation; focus indicator on tab label; Escape returns to content where applicable.
- Modal: focus trap, initial focus sensible (first field or close button), Escape closes (except blocking confirm/generation rules), focus returns to opener.

---

## 9. Verification Per Screen

Each screen must satisfy the global checklist in `docs/design/system/VISUAL_ACCEPTANCE.md`: no clipping/overflow at 900x600, 1366x768, 1280x800, 1920x1080; all tokens/components used; empty/loading/error states present; no fake data/dead controls; keyboard/focus/screen-reader/contrast/DPI/reduced-motion checks pass; Portuguese copy verified; no page-level horizontal scrollbar; no unthemed grey bands; card headers visible; buttons/badges size from content.
