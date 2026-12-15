# Evidence Manifest

Captured: 2026-12-15 (local time)
Application: CyberTrace, running from `./gradlew :cybertrace-app:run`
Display: 1366x768, single monitor, 100% scaling
Window client size for section captures: 1300x699
Responsive captures: 900x600

## Test evidence

| Command | Result |
|---|---|
| `./gradlew clean test` | BUILD SUCCESSFUL (1m 11s) |

## Section captures

| File | Section | State |
|---|---|---|
| `section-1.png` | Dashboard | Empty local data; KPI cards, severity empty panel, recent activity empty panel |
| `section-2.png` | Analisar Site | Step 1; no website selected; validation checklist and auth gate disabled |
| `section-3.png` | Sites | Empty inventory; filter bar and pagination |
| `section-4.png` | Vulnerabilidades | Empty findings; filter bar and disabled export |
| `section-5.png` | Histórico | Empty operations; filter bar and disabled export |
| `section-6.png` | Relatórios | Empty reports; generate action |
| `section-7.png` | Configurações | Fornecedores tab; provider cards and masked key inputs |

## Settings tabs

| File | Tab |
|---|---|
| `settings-fornecedores.png` | Fornecedores |
| `settings-analise.png` | Análise |
| `settings-interface.png` | Interface |
| `settings-avancado.png` | Avançado |
| `settings-logs.png` | Logs |

## Workflow and modal captures

| File | Content |
|---|---|
| `report-wizard-step4.png` | Relatórios wizard, step 4 (Gerar), left-aligned summary rows |
| `add-website-modal.png` | Sites add-website modal with full-width fields |

## Responsive captures

| File | View | Size |
|---|---|---|
| `responsive-900-dashboard.png` | Dashboard with collapsed sidebar and 2x2 KPI grid | 900x600 |
| `responsive-900-analyze.png` | Analisar Site step 1 with collapsed sidebar | 900x600 |

## Notes

- Captures use the real local database and real empty state. No production data, provider keys, tokens, or target data are visible.
- The local home-directory path is redacted as `<user>` in `settings-avancado.png` and `settings-logs.png`.
- The visible red outline on the top-bar `Atualizar` button is the keyboard focus ring; it is not an error state.
- The 1280x800 and 1920x1080 matrix rows were not captured because the available display is 1366x768 and cannot host a 1280x800 client area plus window decorations. 900x600 and 1300x699 were used instead.
- No synthetic fixture harness was available. Populated, loading, error, filter-empty, partial-provider, authorization-expired, and destructive-confirmation states therefore have no screenshot evidence in this pass.
