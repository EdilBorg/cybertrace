# Visual Acceptance Record

Date: 2026-12-15
Plan: `docs/design/implementation/IMPLEMENTATION_PLAN.md` (V2)
Status: Partial — layout smoke evidence recorded; full state matrix and parity scoring blocked
Owner sign-off: Not requested yet

## Commands

| Check | Result |
|---|---|
| `./gradlew clean test` | Pass |
| `./gradlew :cybertrace-ui:test` | Pass (repeated during implementation) |
| Manual launch with `./gradlew :cybertrace-app:run` | Pass |

Evidence manifest: `docs/design/audit/evidence/MANIFEST.md`

## Per-screen results

| Screen | Layout smoke | States exercised | Result |
|---|---|---|---|
| Dashboard | Pass | Empty data | Pass for empty state; populated/loading/error/provider-partial states not exercised |
| Analisar Site | Pass | Step 1, no target, validation/auth disabled | Pass for step 1; steps 2-4 and auth-expired/failure states not fully exercised |
| Sites | Pass | Empty inventory, filters, pagination bound | Pass for empty state; populated table, selection, bulk bar, add/detail flows not fully exercised |
| Vulnerabilidades | Pass | Empty findings, filters, disabled export | Pass for empty state; populated/partial-provider/detail modal states not exercised |
| Histórico | Pass | Empty operations, filters, disabled export | Pass for empty state; populated table and detail viewers not exercised |
| Relatórios | Pass | Empty list, 4-step wizard, step 4 summary | Pass for empty list and wizard layout; generation/error/result-file states not exercised |
| Configurações | Pass | All 5 tabs | Pass for visible tabs and empty/provider-unconfigured states; save/test/dirty/destructive-confirmation states not exercised |

## P0 defects verified in the running application

- Card headers and content no longer overlap; card content API is used.
- Buttons and badges render at content-driven sizes without text clipping.
- Batik SVG icons render as distinct, non-empty pixels after namespace and `batik-codec` fixes.
- Top bar no longer clips the subtitle or double-paints its border.
- Page-level horizontal overflow is removed; scroll panes track the viewport width.
- Text fields keep a normal height and fill the available form width.
- Box-layout columns now align headings, fields, cards, and summary rows to the left consistently.
- Settings provider/log panels align content to the left.
- Report wizard summary rows no longer stretch vertically.
- Collapsed sidebar at 900x600 remains usable with a 2x2 KPI grid.

## Blockers and waivers

| Item | Status | Detail |
|---|---|---|
| Synthetic fixture harness | Blocked | No deterministic fixture harness was available. Only real empty-state captures exist; populated/loading/error/filter-empty/partial-provider/auth-expired states are unverified visually. |
| `ui-run.json` | Blocked | File does not exist. Visual-parity scoring cannot run without it. |
| Approved reference images | Blocked | No approved reference images exist for parity comparison. |
| 1280x800 and 1920x1080 captures | Waived for this environment | Display is 1366x768; 1280x800 client plus decorations cannot fit. Captured 900x600 and 1300x699 instead. |
| 100/125/150% DPI | Not run | No DPI matrix was executed in this environment. |
| Owner sign-off | Pending | Request after fixtures and reference images are approved. |

No acceptance claim is made for the blocked rows. Screenshots in this pass are layout smoke evidence, not a completed V2 acceptance matrix.
