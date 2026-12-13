# Canonical delivery plan — P0 through P7
Status at baseline: all implementation gates NOT RUN. Documentation is complete enough to begin P0, not a passing gate. Preserve existing A00–D03 and E01–E05 IDs; new IDs below close gaps. Earlier P0/P1/P2/P3 priority labels are not phase IDs. This plan takes precedence over prior informal phase numbers. Execute in dependency order, not arbitrary feature breadth.

## Phase dependency DAG
```mermaid
flowchart TD
  P0["P0 — Native Android and offline 3D vertical slice"]
  E1["E01 — Independent FASHN lab"]
  P1["P1 — Digital wardrobe and personal stylist"]
  P2["P2 — Authorized product import and garment digitization"]
  P3["P3 — Mobile pose / real-time AR"]
  P4["P4 — Cosmetic shade / color exploration"]
  P5["P5 — Showroom and short-form discovery"]
  P6["P6 — Merchant plugin and inventory analytics"]
  P7["P7 — Virtual space / private meeting research"]
  P0 --> P1
  P0 --> P2
  E1 -.->|"2D preview only; optional"| P2
  P0 --> P3
  P2 -->|"digitized assets for real products"| P3
  P3 --> P4
  P1 --> P5
  P2 --> P5
  P2 --> P6
  P5 -->|"complete presentation workflow"| P6
  P3 --> P7
  P5 --> P7
```
P3 tracking spike can begin after P0 independently of P2; complete real-product AR gate requires validated P2 assets. P1 and P2 can run concurrently; E01 never blocks P0. P4 is independent of P5 and P6. P5 can work with licensed static 3D/2D previews before AR. P6 partner SDK contract and D01/D02 sandbox work can begin after G2 before P5; G6 requires G5 for the complete presentation workflow. No deployment until rights and privacy gates. P7 remains research unless product and safety review approve. No time estimates promised; gate on evidence.

## Phase overview
| Phase | Deliverable / user-visible behavior | Entry | Exit evidence |
|---|---|---|---|
| P0 | Share fixture URL, inspect real 3D avatar, change garment, save/reopen offline | Android environment; E02 assets required before A05 | G0 build/CI and actual physical-device viewer, A00–A07 |
| P1 | Owned/wishlist wardrobe, outfit builder, tomorrow recommendation and editable memory | G0 | G1 deterministic recommendations, local CRUD, consent/reminder tests |
| P2 | Authorized catalog adapter, reusable approximate 3D asset pipeline, optional 2D VTON | G0; rights gate for live source | G2 job/cache/asset fidelity evidence; fixture fallback; no false fit claims |
| P3 | On-device live pose-driven avatar and camera AR for supported garments | G0; P2 for real-product path | G3 device tracking, occlusion limitations, thermal and fallback tests |
| P4 | Live user-selected cosmetic shades and color palettes | G3 tracking/lifecycle foundation, separate face model | G4 lighting/overlay validation and privacy |
| P5 | Personal showroom, voluntary vertical clips and contextual discovery | G1, G2 | G5 playback controls, product fidelity and explicit external purchase |
| P6 | Authorized merchant SDK, stock reconciliation, aggregate demand signals | G2, G5 for complete presentation workflow | G6 sandbox partner contract, privacy/tenant tests, pilot metrics |
| P7 | Optional private virtual meeting / avatar space | G3, G5 and separate review | G7 research demo, consent, safety and moderation review; not automatic release |

## Detailed backlog with dependencies
### P0 — prove the native engine first
| ID | Depends | Work | Evidence |
|---|---|---|---|
| A00 | — | Gradle wrapper, Compose, CI, version lock, architecture module scaffold | clean checkout build/lint/unit |
| A01 | A00 | domain value types, URL parser, slot rules, typed errors | table-driven unit tests |
| A02 | A01 | Android ACTION_SEND / paste, navigation, cancellation | cold/warm intent instrumentation |
| A03 | A01 | fixture adapter using contracts/fixtures/catalog-demo.json, review state | deterministic no-network test |
| A04 | A01 | Room wardrobe/outfit, migrations, transactions | restart and migration test |
| E02 | — | original clothed charcoal rigged GLB two outfits, rig/provenance | glTF validator and front/side/back review |
| A05 | A00,E02 | Filament real viewer, lifecycle, orbit/reset | device recording and lifecycle tests |
| A06 | A04,A05 | garment switching, checksums, restore | corrupt/missing asset fallback |
| A07 | A02,A03,A06 | integrate share→review→3D→save→offline restart | complete E2E + physical benchmark |
| A08 | A07 | privacy/settings, export/delete, accessibility, release checklist | N01–N10 applicable, no network in basic mode |
G0 requires A00–A08; if phone absent mark device gate BLOCKED but continue unit/fixture work. Static GLB viewer spike allowed, rigged/garment gate still open. No SVG/plane substitution.

### P1 — personal wardrobe and agent
| ID | Depends | Work | Evidence |
|---|---|---|---|
| B01 | A04 | photo picker, manual add/edit, owned/wishlist, search/filter, availability | CRUD, cancel, duplicate, deletion |
| B02 | B01 | deterministic outfit combinations, slot/layer validation, tomorrow plan | saved outfit/timezone tests |
| B05 | B02 | explicit preference memory, inspect/edit/delete, reason codes | recommendation golden cases; owned reuse |
| B06 | B02 | optional weather input and reminder; optional local notification | deny/disable permission, manual fallback |
| B07 | B05 | stylist conversation UI, typed tools, optional LLM adapter disabled by default | invalid IDs rejected, no purchase or invented products |
G1: B01,B02,B05–B07; actual user can plan tomorrow using existing wardrobe without purchase or account. User-controlled memory.

### P2 — product ingestion and reusable digital garments
| ID | Depends | Work | Evidence |
|---|---|---|---|
| E01 | — | local FASHN VTON benchmark with synthetic clothed mannequin | measured quality/latency/VRAM; GO/NO-GO |
| B03 | A03 | authorized catalog gateway, source adapters, manual fallback | fixture contract, SSRF tests; live only with permission |
| B08 | B03 | minimal modular API, PostgreSQL, queue, object storage, cancellation/idempotency | API/worker integration and job failure tests |
| B04 | E01,B08 | optional FASHN 2D preview adapter; reject incompatible outputs | clear image label, no orbit or geometry claim |
| C03 | E02,B08 | template T-shirt digitization, versioned manifest, UV/material/rig | known synthetic garment comparison, glTF validation |
| B09 | C03 | immutable asset cache, retries, revisions, rights revocation, P0 offline fallback | checksum, stale/version, cancel, recovery |
| E03 | C03 | SewFormer/GarmentCode research and vendor pattern path | benchmark/report, no assumed production readiness |
G2: B03,B08,C03,B09 required on cleared synthetic/partner input. B04 conditional on E01 GO; if NO-GO ship no 2D feature, not a blocker to 3D. E03 research can fail; record evidence. Live Musinsa or any merchant not assumed.

### P3 — mobile AR
| ID | Depends | Work | Evidence |
|---|---|---|---|
| C01 | A05 | CameraX latest-frame MediaPipe pose, tracking timestamps | permission, tracking loss, real device latency |
| C06 | C01,E02 | common-rig retargeting and garment animation | reference poses, stable joint transforms |
| C02 | C06 | camera compositing, intrinsics, mirroring, optional depth/segmentation | actual camera registration and fallback |
| C07 | C03,C06 | independent rigged garment layers, bounded collision or baked drape | garment fidelity, clipping and rig compatibility |
| C08 | C02,C07 | device benchmark, thermal adaptation, pause/resume | target p95, latency and 30-minute soak |
G3: actual device AR supported path plus reliable studio fallback; no promise of universal devices, dynamic cloth or sizing accuracy. E05 pose portion.

### P4 — cosmetic exploration
| ID | Depends | Work | Evidence |
|---|---|---|---|
| C05 | C01 | separate face landmarks + chosen shade overlay, local only | alignment, tracking loss, lighting warning |
| C09 | C05 | approved shade metadata, selectable palettes, optional neutral reference | known color targets, device variance, no appearance ranking |
G4: C05,C09, E05 face portion; no face grading or skin-based advertising. User chooses colors, limitations visible.

### P5 — personal content distribution
| ID | Depends | Work | Evidence |
|---|---|---|---|
| E04 | E02 | generate original short clip from 3D, optional video model comparison | continuity/product fidelity, rights/cost report |
| C04 | B05,B09,E04 | Discover + showroom, controlled narration, item selection | pause/mute/hide, accessibility, sponsored labels |
| C10 | C04 | content composition from opted-in preferences, owned-item alternative | deterministic candidate IDs, user control |
| C11 | C04,B03 | external merchant handoff, price/stock freshness | explicit tap, no checkout automation |
G5: C04,C10,C11; E04 optional hosted model never required. No manipulative autoplay or individualized ads for minors.

### P6 — partner commercial integration
| ID | Depends | Work | Evidence |
|---|---|---|---|
| D01 | B03,B08 | verified App Links / partner SDK sandbox, token expiry | contract and tenant tests |
| D02 | D01 | signed SKU webhooks, reconciliation, aggregate opt-in analytics | dedup/out-of-order/privacy tests |
| D04 | D02,C11 | seller dashboard and attribution with authorized events | cohort suppression, freshness, consent revocation |
| D05 | D04 | controlled business pilot, actual sales/return comparison | measured hypotheses and review, no forecast guarantee |
G6: D01,D02,D04,D05 with merchant permission and production security review. Pricing/hosting and partner agreements separate approval. No raw user profile/face/body data or individualized advertising to minors.

### P7 — virtual space
| ID | Depends | Work | Evidence |
|---|---|---|---|
| D03 | C08,C04 | private virtual showroom/meeting research, clothed avatar | consent, invite, leave/block/report review |
| D06 | D03 | prototype session state and sync if separately approved | private test, safety and abuse controls |
G7: independent decision before implementation/release of social features. No open anonymous contact discovery for minors. Do not block earlier phases on P7.

## Gate record and execution protocol
For each task: status TODO / IN_PROGRESS / BLOCKED / PASS / NOT_APPLICABLE; owner, dependencies, branch/commit, failing test, implementation, passing command/output, evidence path, device/OS, open issues and next action. A gate PASS requires all required tasks and relevant N/Q tests; NOT_APPLICABLE only optional explicit decision. Report actual results, never fabricated. Agent starts A00 now and can continue reversible coding without approval, but external fees, user-data transfer, publishing, license changes and merchant contracts require explicit approval. Do not let documentation become the product. See [STATUS.md](STATUS.md).
