# CyberTrace — Screen Specifications (7 Sections)

> **Reference**: DESIGN_SYSTEM.md for tokens, components, patterns  
> **Language**: Portuguese (PT-PT/PT-BR)

---

## Global Layout

```
┌─────────────────────────────────────────────────────────────────┐
│  Header Bar (48px) - App title, global actions, user menu      │
├──────────┬──────────────────────────────────────────────────────┤
│          │                                                      │
│ Sidebar  │                    Content Area                      │
│ (240px)  │                                                      │
│          │  Section-specific layout                             │
│          │                                                      │
│          │                                                      │
└──────────┴──────────────────────────────────────────────────────┘
```

**Header Bar**: `bg-sidebar`, border-bottom `border-subtle`, `space-4` horizontal padding  
**Content Area**: `bg-primary`, `space-6` padding (desktop), `space-4` (compact)

---

## 1. Dashboard

### Layout
```
┌────────────────────────────────────────────────────────────────────┐
│ Dashboard                                              [Atualizar]  │
├────────────────────────────────────────────────────────────────────┤
│ ┌──────────┐ ┌──────────┐ ┌──────────┐ ┌──────────┐               │
│ │ Websites │ │  Scans   │ │ Críticas │ │  Altas   │  ← Stats Row  │
│ │    12    │ │    47    │ │    3     │ │    8     │               │
│ └──────────┘ └──────────┘ └──────────┘ └──────────┘               │
├─────────────────────────────────┬──────────────────────────────────┤
│ Vulnerabilidades por Severidade │ Atividade Recente                │
│ ┌─────────────────────────────┐ │ ┌─────────────────────────────┐ │
│ │  ████████████ Critical  3   │ │ │ 14:32  VulnRadar  Scan OK  │ │
│ │  ██████████ High  8         │ │ │ 13:15  Shodan     Scan OK  │ │
│ │  ████████ Medium  12        │ │ │ 12:01  VulnRadar  Quota    │ │
│ │  ██████ Low  24             │ │ │ 10:45  Guardr     OK       │ │
│ │  ████ Info  41              │ │ │ 09:30  VulnRadar  Scan OK  │ │
│ └─────────────────────────────┘ │ └─────────────────────────────┘ │
├─────────────────────────────────┴──────────────────────────────────┤
│ Estado dos Fornecedores                                            │
│ ┌──────────────┐ ┌──────────────┐ ┌──────────────┐                 │
│ │ VulnRadar    │ │ Shodan       │ │ Guardr       │                 │
│ │ ● Conectado  │ │ ● Conectado  │ │ ○ Não config │                 │
│ │ 23/25 scans  │ │ 87/100 queries│ │ —            │                 │
│ │ [Configurar] │ │ [Configurar] │ │ [Configurar] │                 │
│ └──────────────┘ └──────────────┘ └──────────────┘                 │
└────────────────────────────────────────────────────────────────────┘
```

### Components
- **StatCard**: `CTCard`, `display` number, `caption` label, colored accent dot
- **SeverityChart**: Custom horizontal bars, `mono` numbers, severity colors
- **ActivityTable**: `CTTable` compact, columns: Time, Provider, Operation, Status
- **ProviderCard**: `CTCard`, status badge, quota info, action button

### States
- **Empty**: No websites → Stats show 0, charts empty, activity shows "Nenhuma atividade"
- **Loading**: Skeleton cards (shimmer on `bg-surface`)
- **Error**: Toast "Falha ao carregar dashboard"

---

## 2. Analisar Site

### Layout — Step 1: Configuração
```
┌────────────────────────────────────────────────────────────────────┐
│ Analisar Site                                    [Cancelar] [Iniciar] │
├────────────────────────────────────────────────────────────────────┤
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ URL do Website *                                                │ │
│ │ [https://exemplo.com                                    ] [✓]  │ │
│ │ Validação: HTTPS ✓  DNS ✓  Público ✓  Scope ✓                  │ │
│ └────────────────────────────────────────────────────────────────┘ │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Autorização *                                                   │ │
│ │ [● Autorização registada para este website                     ] │ │
│ │ Responsável: João Silva  |  Tipo: Escrito  |  Expira: 2027-06 │ │
│ │ [Gerir Autorização]                                             │ │
│ └────────────────────────────────────────────────────────────────┘ │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Scope da Análise                                                │ │
│ │ Paths permitidos: [/                    ]  [+]                  │ │
│ │ Paths excluídos:  [/admin, /api/internal]  [+]                  │ │
│ │ Profundidade max: [3  ▼]  Seguir redirects: [✓]  Max redir: [10]│ │
│ └────────────────────────────────────────────────────────────────┘ │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Fornecedores de Análise                                         │ │
│ │ [✓] VulnRadar  (Passive: headers, TLS, content, DNS, cookies)  │ │
│ │ [✓] Shodan     (Infraestrutura: portas, certs, CVEs, geo)      │ │
│ │ [ ] Guardr     (Headers, TLS, DNS, Cookies, Exposure) — Pend.  │ │
│ └────────────────────────────────────────────────────────────────┘ │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Perfil de Análise                                               │ │
│ │ (○) Rápido     — VulnRadar: headers, TLS, cookies              │ │
│ │ (●) Padrão     — VulnRadar: todos passivos  |  Shodan: host    │ │
│ │ ( ) Profundo   — VulnRadar: todos + AI code, secrets, supply   │ │
│ └────────────────────────────────────────────────────────────────┘ │
│                                                                    │
│ ⚠ Análise ativa (SQLi, XSS, CMDi) desativada. Requer confirmação  │
│    explícita e autorização separada. [Configurar análise ativa]    │
└────────────────────────────────────────────────────────────────────┘
```

### Layout — Step 2: Execução (Progress)
```
┌────────────────────────────────────────────────────────────────────┐
│ Analisar Site > Execução                                    [Parar] │
├────────────────────────────────────────────────────────────────────┤
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ VulnRadar                                                        │ │
│ │ ████████████████░░░░░░░░░░  68%  —  A analisar content...       │ │
│ │ Iniciado: 14:32:15  |  Decorrido: 12s  |  Estimado: 5s          │ │
│ └────────────────────────────────────────────────────────────────┘ │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Shodan                                                           │ │
│ │ ████████████████████████  100%  —  Concluído                    │ │
│ │ Iniciado: 14:32:15  |  Decorrido: 3s  |  Host: 203.0.113.45     │ │
│ └────────────────────────────────────────────────────────────────┘ │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Guardr                                                           │ │
│ │ ░░░░░░░░░░░░░░░░░░░░░░░░  0%  —  Aguardando... (não configurado)│ │
│ └────────────────────────────────────────────────────────────────┘ │
└────────────────────────────────────────────────────────────────────┘
```

### Layout — Step 3: Resultados (Summary)
```
┌────────────────────────────────────────────────────────────────────┐
│ Analisar Site > Resultados                              [Ver Detalhes] │
├────────────────────────────────────────────────────────────────────┤
│ Scan concluído em 18s  |  3 fornecedores  |  12 findings           │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Resumo por Severidade                                           │ │
│ │ [● Critical: 1]  [● High: 3]  [● Medium: 5]  [● Low: 2]  [○ Info: 1] │
│ └────────────────────────────────────────────────────────────────┘ │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Top Findings                                                    │ │
│ │ [CRIT] Missing HSTS                    VulnRadar  https://ex... │ │
│ │ [HIGH]  CSP Missing                    VulnRadar  https://ex... │ │
│ │ [HIGH]  SSL Cert Expires in 14 days    Shodan     203.0.113.45  │ │
│ │ [MED]   Cookie Missing Secure Flag     VulnRadar  https://ex... │ │
│ │ [MED]   Exposed .git directory         VulnRadar  https://ex... │ │
│ └────────────────────────────────────────────────────────────────┘ │
└────────────────────────────────────────────────────────────────────┘
```

### Components
- **CTUrlField**: `CTTextField` + real-time validation badges (HTTPS, DNS, Public, Scope)
- **AuthStatusCard**: Shows authorization info, link to manage
- **ScopeEditor**: Tag input for allowed/excluded paths, number spinners
- **ProviderChecklist**: Checkboxes with descriptions, disabled states for unconfigured
- **ProfileRadioGroup**: Radio cards with descriptions
- **ProgressCard**: Per-provider progress bar, status text, timing
- **ResultsSummary**: Severity chips, top findings table

### States
- **Empty**: No URL entered → Iniciar disabled
- **Validation error**: Inline errors on URL field, scope
- **No auth**: Warning banner, Iniciar disabled until auth configured
- **Running**: Stop button enabled, progress cards animate
- **Partial success**: Some providers failed → show results + error badges
- **Quota exceeded**: Provider shows `QUOTA_EXCEEDED`, others complete

---

## 3. Sites

### Layout
```
┌────────────────────────────────────────────────────────────────────┐
│ Sites                                    [+ Adicionar Website]      │
├────────────────────────────────────────────────────────────────────┤
│ [Buscar...              ] [Filtro: ▼ Todos] [Filtro: ▼ Autorizados] │
├────────────────────────────────────────────────────────────────────┤
│ ┌────┬──────────┬──────────────┬──────────┬──────┬──────┬──────┬────┐ │
│ │ ☐  │ Domínio  │ URL Principal │ Última  │ Auth │Scans │Vulns │ Ações│ │
│ ├────┼──────────┼──────────────┼──────────┼──────┼──────┼──────┼────┤ │
│ │ ☐  │ exemplo.com│ https://...  │ 2h atrás │ ✓    │  5   │ 12   │ ⋮  │ │
│ │ ☐  │ api.test.pt│ https://...  │ 1d atrás │ ⚠ 3d │  2   │  3   │ ⋮  │ │
│ │ ☐  │ site.org   │ https://...  │ Nunca    │ ✗    │  0   │  0   │ ⋮  │ │
│ └────┴──────────┴──────────────┴──────────┴──────┴──────┴──────┴────┘ │
│                                                                    │
│ [3 selecionados]  [Analisar Selecionados]  [Exportar]  [Eliminar]   │
└────────────────────────────────────────────────────────────────────┘
```

### Detail Panel (Slide from Right, 400px)
```
┌─────────────────────────────────────────────┐
│ ← exemplo.com                    [✕]        │
├─────────────────────────────────────────────┤
│ Domínio: exemplo.com                        │
│ URL Principal: https://exemplo.com          │
│ Registado: 2026-01-15 10:30                 │
│ Última Análise: 2026-12-14 14:32            │
│ Autorização: ✓ Válida (João Silva, 2027-06) │
│ Scope: /  |  Excluídos: /admin, /api        │
├─────────────────────────────────────────────┤
│ Vulnerabilidades (12)     [Ver Todas]       │
│ ● Critical: 1  ● High: 3  ● Medium: 5       │
├─────────────────────────────────────────────┤
│ Histórico de Análises (5)                   │
│ 2026-12-14 14:32  VulnRadar+Shodan  12 vulns│
│ 2026-12-10 09:15  VulnRadar           8 vulns│
│ 2026-11-28 16:45  VulnRadar+Shodan    15 vulns│
├─────────────────────────────────────────────┤
│ Infraestrutura (Shodan)                     │
│ IP: 203.0.113.45  |  Porto: 80, 443, 22    │
│ Cert SSL: Válido até 2026-12-28             │
│ Organização: Example Corp  |  País: PT      │
├─────────────────────────────────────────────┤
│ [Editar]  [Analisar]  [Relatório]  [Eliminar]│
└─────────────────────────────────────────────┘
```

### Components
- **SitesTable**: `CTTable` with selection, custom renderers for auth status badge, vuln count
- **SiteDetailPanel**: `CTCard` sliding panel, tabbed sections (Overview, Vulns, History, Infra)
- **BulkActionBar**: Appears on selection, floating or pinned bottom

### States
- **Empty**: "Nenhum website registado" + primary action "Adicionar Website"
- **Loading**: Skeleton rows
- **Selection**: Bulk bar appears, row highlight

---

## 4. Vulnerabilidades

### Layout
```
┌────────────────────────────────────────────────────────────────────┐
│ Vulnerabilidades                                              [Exportar]│
├────────────────────────────────────────────────────────────────────┤
│ [Buscar por título, CVE...]                                         │
│ [Severidade: ▼ Todas] [Origem: ▼ Todas] [Status: ▼ Todas] [Ativo: ▼] │
├────────────────────────────────────────────────────────────────────┤
│ ┌──┬────────┬────────────────────┬────────┬────────┬─────┬─────┬────┐│
│ │  │ Sever. │ Título             │ Ativo  │ Origem │Conf.│ 1ª  │St. ││
│ ├──┼────────┼────────────────────┼────────┼────────┼─────┼─────┼────┤│
│ │  │● CRIT  │ Missing HSTS       │exemplo.│VulnRad.│HIGH │2h  │New ││
│ │  │● HIGH  │ CSP Missing        │exemplo.│VulnRad.│HIGH │2h  │New ││
│ │  │● HIGH  │ SSL Expires 14d    │exemplo.│Shodan  │MED  │1d  │Inv ││
│ │  │● MED   │ Cookie No Secure   │exemplo.│VulnRad.│MED  │2h  │New ││
│ │  │● MED   │ Exposed .git       │exemplo.│VulnRad.│HIGH │2h  │New ││
│ │  │○ LOW   │ Server Header      │api.test│VulnRad.│LOW  │3d  │Fix ││
│ └──┴────────┴────────────────────┴────────┴────────┴─────┴─────┴────┘│
│                                                                    │
│ [50 itens]  [Página 1 de 3]  [Anterior] [Próxima]                  │
└────────────────────────────────────────────────────────────────────┘
```

### Detail Modal (720px)
```
┌────────────────────────────────────────────────────────────────────┐
│ Vulnerabilidade: Missing HSTS                          [✕]        │
├────────────────────────────────────────────────────────────────────┤
│ [● CRITICAL]  Confiança: HIGH  |  Origem: VulnRadar  |  CWE-319    │
│ Ativo: exemplo.com (https://exemplo.com)  |  Detectado: 14:32      │
├────────────────────────────────────────────────────────────────────┤
│ Descrição                                                          │
│ Ausência do header Strict-Transport-Security. Os navegadores não   │
│ recebem instrução para manter HTTPS, permitindo downgrade na       │
│ primeira requisição de cada sessão.                                │
├────────────────────────────────────────────────────────────────────┤
│ Evidência                                                          │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ > GET / HTTP/1.1                                               │ │
│ │ > Host: exemplo.com                                            │ │
│ │                                                                │ │
│ │ < HTTP/1.1 200 OK                                              │ │
│ │ < Content-Type: text/html                                      │ │
│ │ < X-Frame-Options: SAMEORIGIN                                  │ │
│ │ < (no Strict-Transport-Security header)                        │ │
│ └────────────────────────────────────────────────────────────────┘ │
├────────────────────────────────────────────────────────────────────┤
│ Recomendação                                                       │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ # Nginx                                                        │ │
│ │ add_header Strict-Transport-Security                           │ │
│ │   "max-age=63072000; includeSubDomains; preload" always;       │ │
│ │                                                                │ │
│ │ # Express                                                      │ │
│ │ res.setHeader('Strict-Transport-Security',                     │ │
│ │   'max-age=63072000; includeSubDomains');                      │ │
│ └────────────────────────────────────────────────────────────────┘ │
├────────────────────────────────────────────────────────────────────┤
│ Referências: CWE-319 | OWASP A5:2017 | RFC 6797                   │
├────────────────────────────────────────────────────────────────────┤
│ Status: [● Novo] [○ A Investigar] [○ Confirmado] [○ Falso Pos.]   │
│         [○ Corrigido] [○ Regressão]                                │
│                                                                    │
│ [Copiar Finding ID]  [Copiar Evidência]  [Copiar Remediação]      │
└────────────────────────────────────────────────────────────────────┘
```

### Components
- **VulnTable**: `CTTable` with severity badge renderer, mono for truncated titles, status badge
- **VulnDetailModal**: `CTModal` large, tabbed (Details, Evidence, Remediation, References)
- **EvidenceViewer**: `CTCard` with monospace content, copy button
- **RemediationViewer**: Syntax-highlighted code blocks (Nginx, Apache, Express, etc.)

### States
- **Empty**: "Nenhuma vulnerabilidade encontrada"
- **Loading**: Skeleton rows
- **Filters active**: Filter chips below toolbar, removable

---

## 5. Histórico

### Layout
```
┌────────────────────────────────────────────────────────────────────┐
│ Histórico                                              [Exportar CSV]│
├────────────────────────────────────────────────────────────────────┤
│ [Data: ▼ Últimos 7 dias] [Fornecedor: ▼ Todos] [Status: ▼ Todos]    │
│ [Ativo: ▼ Todos] [Método: ▼ Todos]                                  │
├────────────────────────────────────────────────────────────────────┤
│ ┌────┬────────────┬─────────┬────┬──────────┬────────┬──────┬────┐│
│ │    │ Timestamp  │Provider │Mét.│ Endpoint │ Status │Duração│Erro││
│ ├────┼────────────┼─────────┼────┼──────────┼────────┼──────┼────┤│
│ │    │ 14:32:15   │VulnRadar│POST│/api/v3/..│ 200    │ 2.8s │ —  ││
│ │    │ 14:32:18   │VulnRadar│GET │/scan/123 │ 200    │ 0.3s │ —  ││
│ │    │ 14:32:15   │Shodan   │GET │/host/... │ 200    │ 1.1s │ —  ││
│ │    │ 14:32:16   │Shodan   │GET │/host/... │ 429    │ 0.2s │Quota││
│ │    │ 14:30:00   │VulnRadar│POST│/api/v3/..│ 200    │ 3.1s │ —  ││
│ └────┴────────────┴─────────┴────┴──────────┴────────┴──────┴────┘│
│                                                                    │
│ [100 itens]  [Página 1 de 5]                                       │
└────────────────────────────────────────────────────────────────────┘
```

### Detail Modal (720px)
```
┌────────────────────────────────────────────────────────────────────┐
│ Operação: VulnRadar POST /api/v3/scan                    [✕]       │
├────────────────────────────────────────────────────────────────────┤
│ Timestamp: 2026-12-14 14:32:15  |  Duração: 2841ms  |  Status: 200 │
├────────────────────────────────────────────────────────────────────┤
│ Request (sanitizado)                                               │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ POST /api/v3/scan HTTP/1.1                                     │ │
│ │ Host: vulnradar.dev                                            │ │
│ │ Authorization: Bearer ***REDACTED***                           │ │
│ │ Content-Type: application/json                                 │ │
│ │                                                                │ │
│ │ {                                                              │ │
│ │   "url": "https://exemplo.com",                                │ │
│ │   "scanners": ["headers","tls","content","cookies","dns"]     │ │
│ │ }                                                              │ │
│ └────────────────────────────────────────────────────────────────┘ │
├────────────────────────────────────────────────────────────────────┤
│ Response (sanitizado)                                              │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ HTTP/1.1 200 OK                                                │ │
│ │ Content-Type: application/json                                 │ │
│ │                                                                │ │
│ │ {                                                              │ │
│ │   "url": "https://exemplo.com",                                │ │
│ │   "scannedAt": "2026-12-14T14:32:18Z",                        │ │
│ │   "duration": 2841,                                            │ │
│ │   "checksRun": 907,                                            │ │
│ │   "summary": {"high":1,"medium":3,"low":2,"info":4,"total":10}│ │
│ │   "findings": [ ... ]                                          │ │
│ │ }                                                              │ │
│ └────────────────────────────────────────────────────────────────┘ │
├────────────────────────────────────────────────────────────────────┤
│ [Copiar Request]  [Copiar Response]  [Ver Finding Gerado]         │
└────────────────────────────────────────────────────────────────────┘
```

### Components
- **HistoryTable**: `CTTable` with mono font for endpoints, status badge renderer
- **HistoryDetailModal**: `CTModal` with split request/response viewers
- **JsonViewer**: Syntax-highlighted, collapsible tree, copy button

### States
- **Empty**: "Histórico vazio — as operações aparecerão aqui após executar análises"
- **Loading**: Skeleton rows
- **Sanitized indicator**: Subtle badge "Sanitizado" on request/response viewers

---

## 6. Relatórios

### Layout — Wizard Step 1: Escopo
```
┌────────────────────────────────────────────────────────────────────┐
│ Gerar Relatório                                    [Cancelar] [Próximo] │
├────────────────────────────────────────────────────────────────────┤
│ Passo 1 de 4: Escopo                                               │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Websites para incluir                                           │ │
│ │ [○] Todos os websites                                           │ │
│ │ [●] Selecionar websites...                                      │ │
│ │     ☑ exemplo.com     ☑ api.test.pt     ☐ site.org             │ │
│ └────────────────────────────────────────────────────────────────┘ │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Período                                                         │ │
│ │ [○] Todo o histórico                                            │ │
│ │ [●] Últimos 30 dias                                             │ │
│ │ [ ] Personalizado: [Início] [Fim]                               │ │
│ └────────────────────────────────────────────────────────────────┘ │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Filtros de Vulnerabilidades                                     │ │
│ │ Severidade: [✓] Critical [✓] High [✓] Medium [ ] Low [ ] Info  │ │
│ │ Status: [✓] Novo [✓] A Investigar [✓] Confirmado [ ] Falso P.  │ │
│ │ Fornecedor: [✓] VulnRadar [✓] Shodan [ ] Guardr                │ │
│ └────────────────────────────────────────────────────────────────┘ │
└────────────────────────────────────────────────────────────────────┘
```

### Layout — Step 2: Formato
```
┌────────────────────────────────────────────────────────────────────┐
│ Gerar Relatório                                    [Voltar] [Próximo] │
├────────────────────────────────────────────────────────────────────┤
│ Passo 2 de 4: Formato                                              │
│                                                                    │
│ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐ ┌─────────────┐   │
│ │    PDF      │ │    HTML     │ │    JSON     │ │    SARIF    │   │
│ │  📄         │ │  🌐         │ │  {}         │ │  🔍         │   │
│ │ Relatório   │ │ Visualiza-  │ │ Dados       │ │ GitHub      │   │
│ │ pronto para │ │ ção offline │ │ estruturados│ │ Security    │   │
│ │ impressão/  │ │ no browser  │ │ para automa-│ │ Tab         │   │
│ │ arquivo     │ │             │ │ ção         │ │             │   │
│ │             │ │             │ │             │ │             │   │
│ │ [● Selec.]  │ │ [○ Selec.]  │ │ [○ Selec.]  │ │ [○ Selec.]  │   │
│ └─────────────┘ └─────────────┘ └─────────────┘ └─────────────┘   │
│                                                                    │
│ ┌─────────────┐                                                   │
│ │  Markdown   │  (Opcional — Fase 2)                             │
│ │  📝         │                                                   │
│ │ Documentação│                                                   │
│ │ leve        │                                                   │
│ │             │                                                   │
│ │ [ ] Selec.  │                                                   │
│ └─────────────┘                                                   │
└────────────────────────────────────────────────────────────────────┘
```

### Layout — Step 3: Opções
```
┌────────────────────────────────────────────────────────────────────┐
│ Gerar Relatório                                    [Voltar] [Gerar]   │
├────────────────────────────────────────────────────────────────────┤
│ Passo 3 de 4: Opções                                               │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Metadados do Relatório                                          │ │
│ │ Título: [Relatório de Segurança - Dezembro 2026            ]   │ │
│ │ Autor: [Analista de Segurança                              ]   │ │
│ │ Organização: [Empresa Exemplo                               ]   │ │
│ │ Classificação: [● Interna  ○ Confidencial  ○ Pública]          │ │
│ └────────────────────────────────────────────────────────────────┘ │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Conteúdo                                                        │ │
│ │ [✓] Sumário executivo                                           │ │
│ │ [✓] Estatísticas gerais                                         │ │
│ │ [✓] Vulnerabilidades detalhadas                                 │ │
│ │ [✓] Evidências técnicas                                         │ │
│ │ [✓] Recomendações de remediação                                 │ │
│ │ [✓] Referências (CWE, OWASP, RFC)                               │ │
│ │ [ ] Mapeamento compliance (PCI DSS, ISO 27001, OWASP Top 10)   │ │
│ └────────────────────────────────────────────────────────────────┘ │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Opções PDF/HTML                                                 │ │
│ │ [✓] Índice                                                      │ │
│ │ [✓] Numeração de páginas                                        │ │
│ │ [✓] Cabeçalho/rodapé com título e data                          │ │
│ │ [ ] Marca d'água "CONFIDENCIAL"                                 │ │
│ └────────────────────────────────────────────────────────────────┘ │
└────────────────────────────────────────────────────────────────────┘
```

### Layout — Step 4: Resultado
```
┌────────────────────────────────────────────────────────────────────┐
│ Gerar Relatório                                    [Novo] [Fechar]     │
├────────────────────────────────────────────────────────────────────┤
│ Passo 4 de 4: Concluído                                            │
│                                                                    │
│ ✓ Relatório gerado com sucesso                                     │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ security-report-20261214-143245.pdf        2.3 MB  [Download]  │ │
│ │ security-report-20261214-143245.html         1.8 MB  [Download] │ │
│ │ security-report-20261214-143245.json         890 KB  [Download] │ │
│ │ security-report-20261214-143245.sarif        1.1 MB  [Download] │ │
│ └────────────────────────────────────────────────────────────────┘ │
│                                                                    │
│ Relatório guardado em: ~/CyberTrace/reports/                       │
│                                                                    │
│ [Abrir Pasta]  [Copiar Caminho]                                    │
└────────────────────────────────────────────────────────────────────┘
```

### Generated Reports List (Main View)
```
┌────────────────────────────────────────────────────────────────────┐
│ Relatórios                                    [Gerar Relatório]      │
├────────────────────────────────────────────────────────────────────┤
│ ┌────┬─────────────────────────┬────────┬───────────┬──────┬─────┐│
│ │    │ Nome                    │ Formato │ Gerado em │ Tamanho│Ações││
│ ├────┼─────────────────────────┼────────┼───────────┼──────┼─────┤│
│ │    │ security-report-...pdf  │ PDF     │ 14:32     │ 2.3MB │ ⋮  ││
│ │    │ security-report-...html │ HTML    │ 14:32     │ 1.8MB │ ⋮  ││
│ │    │ security-report-...json │ JSON    │ 14:32     │ 890KB │ ⋮  ││
│ │    │ security-report-...sarif│ SARIF   │ 14:32     │ 1.1MB │ ⋮  ││
│ └────┴─────────────────────────┴────────┴───────────┴──────┴─────┘│
└────────────────────────────────────────────────────────────────────┘
```

### Components
- **ReportWizard**: `CTModal` large, stepper navigation, validation per step
- **FormatCard**: Radio card with icon, description, selection state
- **ReportListTable**: `CTTable` with download/delete actions
- **JsonPreview**: Collapsible tree for JSON/SARIF preview

### States
- **No reports**: Empty state "Nenhum relatório gerado" + "Gerar Relatório"
- **Generating**: Progress modal with steps, cancelable
- **Error**: Toast with error, retry option

---

## 7. Configurações

### Layout — Tab: Fornecedores
```
┌────────────────────────────────────────────────────────────────────┐
│ Configurações > Fornecedores                                       │
├────────────────────────────────────────────────────────────────────┤
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ VulnRadar                              [● Ativado]             │ │
│ │ ┌────────────────────────────────────────────────────────────┐ │ │
│ │ │ API Key: [****************************] [👁] [Testar]      │ │ │
│ │ │ Status: ✓ Conectado  |  Plano: Free  |  Quota: 23/25 scans │ │ │
│ │ │ Último teste: 2026-12-14 14:30                              │ │ │
│ │ └────────────────────────────────────────────────────────────┘ │ │
│ │ Scanners padrão: [headers, tls, content, cookies, dns...  ▼]   │ │
│ └────────────────────────────────────────────────────────────────┘ │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Shodan                                  [● Ativado]             │ │
│ │ ┌────────────────────────────────────────────────────────────┐ │ │
│ │ │ API Key: [****************************] [👁] [Testar]      │ │ │
│ │ │ Status: ✓ Conectado  |  Plano: Membership  |  Quota: 87/100│ │ │
│ │ │ Último teste: 2026-12-14 14:30                              │ │ │
│ │ └────────────────────────────────────────────────────────────┘ │ │
│ │ Modo: [● BYOK — Utilizador fornece chave]                      │ │
│ └────────────────────────────────────────────────────────────────┘ │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Guardr                                  [○ Desativado]          │ │
│ │ ⚠ Integração pendente de validação dos termos de uso           │ │
│ │ ┌────────────────────────────────────────────────────────────┐ │ │
│ │ │ API Key: [                          ] [👁] [Testar]        │ │ │
│ │ │ Status: —  |  Termos não validados para uso comercial      │ │ │
│ │ └────────────────────────────────────────────────────────────┘ │ │
│ │ [Validar Termos]  [Documentação]                               │ │
│ └────────────────────────────────────────────────────────────────┘ │
└────────────────────────────────────────────────────────────────────┘
```

### Layout — Tab: Análise
```
┌────────────────────────────────────────────────────────────────────┐
│ Configurações > Análise                                            │
├────────────────────────────────────────────────────────────────────┤
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Perfil Padrão                                                   │ │
│ │ Perfil por defecto: [Padrão  ▼]                                │ │
│ │ Timeout de conexão: [30  ▼] segundos                           │ │
│ │ Timeout de leitura: [60  ▼] segundos                           │ │
│ │ Max redirects: [10  ▼]                                         │ │
│ │ User-Agent: [CyberTrace/1.0 (+https://github.com/EdilBorg/cybertrace)] │
│ └────────────────────────────────────────────────────────────────┘ │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Comportamento                                                   │ │
│ │ [✓] Validar SSL estrito                                        │ │
│ │ [✓] Seguir redirects (com revalidação DNS)                     │ │
│ │ [✓] Bloquear IPs privados em redirects                         │ │
│ │ [✓] Proteção DNS rebinding (TTL 60s)                           │ │
│ │ [ ] Análise ativa por defecto (requer confirmação)             │ │
│ └────────────────────────────────────────────────────────────────┘ │
└────────────────────────────────────────────────────────────────────┘
```

### Layout — Tab: Interface
```
┌────────────────────────────────────────────────────────────────────┐
│ Configurações > Interface                                          │
├────────────────────────────────────────────────────────────────────┤
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Idioma                                                          │ │
│ │ [Português (Portugal) ▼]  [Português (Brasil)]  [English]      │ │
│ │ * Requer reinício da aplicação                                  │ │
│ └────────────────────────────────────────────────────────────────┘ │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Tema                                                            │ │
│ │ [● Escuro (Padrão)]  [○ Claro]  [○ Sistema]                    │ │
│ └────────────────────────────────────────────────────────────────┘ │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Densidade                                                       │ │
│ │ [○ Compacta]  [● Confortável]  [○ Espaçosa]                    │ │
│ │ Altura linha tabela: 32px / 40px / 48px                        │ │
│ └────────────────────────────────────────────────────────────────┘ │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Sidebar                                                         │ │
│ │ [✓] Iniciar expandida                                          │ │
│ │ [✓] Mostrar tooltips no modo colapsado                         │ │
│ └────────────────────────────────────────────────────────────────┘ │
└────────────────────────────────────────────────────────────────────┘
```

### Layout — Tab: Avançado
```
┌────────────────────────────────────────────────────────────────────┐
│ Configurações > Avançado                                           │
├────────────────────────────────────────────────────────────────────┤
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Dados                                                           │ │
│ │ Diretório de dados: [/home/user/.cybertrace              ] [📁] │ │
│ │ Tamanho BD: 12.4 MB  |  Último backup: Nunca                   │ │
│ │ [Exportar Dados]  [Importar Dados]  [Backup Agora]             │ │
│ └────────────────────────────────────────────────────────────────┘ │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Logs                                                            │ │
│ │ Nível: [INFO ▼]  [DEBUG] [WARN] [ERROR]                        │ │
│ │ Ficheiro: ~/.cybertrace/logs/cybertrace.log                    │ │
│ │ Rotação: [✓] Diária  [✓] Máx 10 ficheiros  [✓] Máx 50 MB      │ │
│ │ Log de segurança: [✓] Ativado  (append-only, HMAC)            │ │
│ │ [Ver Logs]  [Limpar Logs]                                      │ │
│ └────────────────────────────────────────────────────────────────┘ │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Redefinir                                                       │ │
│ │ ⚠ Estas ações são irreversíveis                                │ │
│ │ [Redefinir Configurações]  [Limpar Histórico]  [Reset Completo] │ │
│ └────────────────────────────────────────────────────────────────┘ │
│                                                                    │
│ ┌────────────────────────────────────────────────────────────────┐ │
│ │ Sobre                                                           │ │
│ │ CyberTrace v1.0.0-SNAPSHOT                                      │ │
│ │ Java 21  |  Swing (FlatLaf)  |  SQLite  |  Gradle              │ │
│ │ Licença: [Pendente]                                             │ │
│ │ © 2026 EdilBorg                                                │ │
│ │ [Ver Licenças de Terceiros]  [Verificar Atualizações]          │ │
│ └────────────────────────────────────────────────────────────────┘ │
└────────────────────────────────────────────────────────────────────┘
```

### Components
- **ProviderCard**: `CTCard` with key input (masked toggle), test button, status badge, quota display
- **SettingsTabbedPane**: `CTTabbedPane` with icons
- **KeyInputField**: `CTPasswordField` with show/hide, test button inline
- **DirectoryPicker**: `CTTextField` + folder chooser button
- **ResetButton**: Danger variant, confirmation modal

### States
- **Key not set**: Placeholder "Não configurada", test button disabled
- **Key invalid**: Error state on field, status badge "Inválida"
- **Quota exceeded**: Warning badge on quota, "Upgrade" link
- **Guardr disabled**: Card dimmed, warning banner, validation CTA

---

## 8. Cross-Section Patterns

### Navigation State
| Section | Sidebar Highlight | Header Title |
|---------|-------------------|--------------|
| Dashboard | Dashboard | Dashboard |
| Analisar Site | Analisar Site | Analisar Site |
| Sites | Sites | Sites |
| Vulnerabilidades | Vulnerabilidades | Vulnerabilidades |
| Histórico | Histórico | Histórico |
| Relatórios | Relatórios | Relatórios |
| Configurações | Configurações | Configurações |

### Keyboard Shortcuts
| Shortcut | Action |
|----------|--------|
| `Ctrl+1`..`Ctrl+7` | Navigate to section 1-7 |
| `Ctrl+N` | New (context-dependent: website, scan, report) |
| `Ctrl+F` | Focus search in current section |
| `Ctrl+E` | Export current view |
| `Escape` | Close modal/dropdown/collapse detail panel |
| `Tab` / `Shift+Tab` | Navigate focus |
| `Enter` / `Space` | Activate focused button |
| `F5` | Refresh current section |

### Tooltips
- All icon-only buttons have tooltips
- Sidebar collapsed mode: tooltips on all items
- Truncated table cells: tooltip on hover (500ms delay)
- Severity badges: tooltip with full name

---

## 9. Implementation Priority

| Phase | Screens | Dependencies |
|-------|---------|--------------|
| 1 | Dashboard (empty), Sites (CRUD), Analisar Site (form only) | Design system, DB, Navigation |
| 2 | Analisar Site (progress, results), Vulnerabilidades (list) | Provider interfaces (mocked) |
| 3 | Histórico, Relatórios (wizard), Configurações | Provider implementations, Reporting |
| 4 | Polish: empty states, errors, keyboard, accessibility | All above |

---

## 10. Verification Checklist per Screen

Each screen must pass:
- [ ] Layout matches spec at 1920x1080, 1366x768, 1024x768
- [ ] All tokens from DESIGN_SYSTEM.md used (no hardcoded colors/fonts)
- [ ] Keyboard navigation complete (Tab order logical, focus visible)
- [ ] Screen reader labels present
- [ ] Empty state shown when appropriate
- [ ] Loading state shown during async operations
- [ ] Error states tested (network, validation, server)
- [ ] Portuguese strings externalized
- [ ] Reduced motion respected
- [ ] DPI scaling 100%/125%/150% verified
- [ ] Minimum window size (900x600) enforced