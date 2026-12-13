# Implementation roadmap and TDD

> Canonical execution order: [P0–P7 phase plan and dependency DAG](delivery/PHASE_PLAN.md), [traceability](delivery/TRACEABILITY.md), [status](delivery/STATUS.md). This older task list remains a reference; new IDs A08/B05–B09/C06–C11/D04–D06 and full gate criteria are in the phase plan. P0 completes at A08, not merely A07.

Each milestone is gated by evidence, not elapsed time. Begin from empty repo. Do not claim working features until demonstrated.

| ID | Task | Red → Green → acceptance |
|---|---|---|
| A00 | Android Studio scaffold, Gradle wrapper, pinned deps, CI | clean checkout assembleDebug + testDebugUnitTest + lintDebug; document JDK/SDK |
| A01 | Domain Product/Variant/Outfit, URL normalization | malformed/non-HTTPS/duplicate tests; stable IDs, no network |
| A02 | ACTION_SEND share receiver + paste | instrument text/plain, cold/warm start, duplicate, cancellation, unsupported URL; explicit review |
| A03 | Fixture catalog adapter and review UI | deterministic response, retry/error states, fake source label |
| A04 | Room wardrobe CRUD + migration | insert, edit, delete, duplicate, restart; Flow updates |
| A05 | Filament surface + owned sample rigged GLB | actual 3D visible, orbit gesture, resize, lifecycle cleanup; no flat placeholder masquerading as render |
| A06 | Garment selection / asset cache | switch top, restore outfit, verify checksum, corrupt cache fallback |
| A07 | End-to-end offline slice | share fixture → save → render → airplane mode restart → outfit still visible |
| B01 | Wardrobe photo picker and manual edit | permission denied, canceled, corrupt image, duplicate, delete |
| B02 | Outfit combinations + tomorrow plan | deterministic rule tests, reasons, no purchase required, timezone/reminder opt-in |
| B03 | Approved partner importer | contract tests with local fixtures, SSRF and redirects blocked, no bypass |
| B04 | Async 2D VTON experiment | consent, fixture rights, queue retry, cancel, product logo/pattern fidelity QA; label image |
| C01 | Pose tracking | prerecorded licensed/synthetic sequence; tracking loss, smoothing, latency, camera lifecycle |
| C02 | AR camera compositing | camera permission, depth optional, occlusion limits, thermal and fallback |
| C03 | Template garment digitization | known mesh and front/back, QA geometry, no false fit guarantees |
| C04 | Discover/feed + showroom | pause, mute, reduced motion, hide, ad labels; no dark patterns |
| C05 | Cosmetic shade preview | lighting warning, camera local only, shade user chooses, no appearance grading |
| D01 | Merchant deep link + SDK | token expiry, verified links, version mismatch, tenant boundaries |
| D02 | Inventory & analytics | signed webhook dedup, out-of-order events, aggregate thresholds, revocation |
| D03 | Virtual room/meeting research | opt-in privacy controls, blocking/reporting, no open minor discoverability |

## Test matrix
Unit: pure Kotlin value objects, sorting, URL parser, state reducer, matching; fake clock/ports.
DB: Room in-memory plus on-disk migration and process restart.
UI: Compose semantics, permission denial, no dead buttons, navigation back, Korean localization, accessibility.
Contract: JSON fixtures, version compatibility, import status, idempotency, invalid auth, tenant isolation.
Render: asset validator, reference screenshots with tolerances, orientation/resize, repeated load/release; camera/graphics actual-device testing distinct from emulator.
Security: malicious URL/HTML, redirect, private IP, malformed GLB, image bomb, unsigned webhook, prompt injection, consent revoke, deletion.
CI: Gradle wrapper checked in; run unit + lint + assemble on PR; device instrumentation separately; later benchmark profile and SBOM/licensing check.

## Target device validation (unmeasured)
Android emulator functional only; physical midrange and flagship arm64 devices, record OS/GPU/backend. 30 FPS sustained target, p95 frame <=33.3ms, 30-minute soak, no crash or unbounded memory growth, cached garment switch target <=500ms, cold asset load target <=3s for bundled sample, tracking latency target <=150ms (experiment). Measure with Perfetto/Android Studio profiler and benchmark harness; capture dropped frames and thermal conditions. No pass until measured.

## First implementation handoff
1. Create Android Studio Empty Activity Compose project under apps/android; lock dependencies with compatible stable versions and commit wrapper.
2. Implement tests and pure URL/domain modules; use synthetic fixture only.
3. Implement import screen and share intent; no external network.
4. Add Room and wardrobe; verify restart.
5. Add original/cleared rigged GLB and Filament integration; test on device.
6. Integrate and document run commands, screenshots and measured results.
7. Open small PRs, squash only after CI passes; never overwrite unrelated branch work.
