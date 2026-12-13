# Interface and quality contracts
All contracts are proposed, versioned at v1 for implementation. Pure Kotlin ports are normative boundaries; concrete method names can adapt to build tools after tests. No cross-layer leakage.
| Port / owner | Request | Result / failure | Phase |
|---|---|---|---|
| ShareIngress / app | text/plain input | validated URL or explicit selection/error | P0 |
| CatalogPort / domain | normalized URL | Review / Unsupported / Failure | P0 fixture, P2 real authorized |
| WardrobePort / domain | item/outfit commands | persisted ID or typed error, Flow | P0–P1 |
| AssetPort / domain | assetId, expected rig, kind | verified handle or missing/corrupt/unsupported | P0 |
| StudioCommands / renderer host | load, select outfit, orbit, zoom, reset, lifecycle | Loading / Ready / Error / Released | P0 |
| TrackingPort / tracking | timestamped frame stream | immutable landmarks + confidence | P3 |
| RigRetargetPort / garment | snapshot, calibration, rig version | joint transforms / tracking lost | P3 |
| CosmeticPort / tracking/render | chosen product shade, local landmarks | overlay or lighting/tracking warning | P4 |
| StylistPort / domain | request + allowed item IDs | ranked candidate IDs and reason codes | P1 |
| AssetJobPort / backend | source permission, variant, pipeline rev | jobId + terminal state/manifest | P2 |
| MerchantPort / backend | signed partner token, SKU | authorized product + freshness | P6 |
| InventoryPort / backend | signed event, revision | accepted/duplicate/rejected/reconcile | P6 |
| MeetingPort / future | private invite | session / leave / block / report | P7 |
Asset descriptor: schemaVersion, assetId, kind, sourceId, sourceRevision, pipelineVersion, rigVersion, licenseRef, SHA256, byteLength, URI or bundled path, inferredGeometry flag, verification scope, createdAt. Unknown metadata stays unknown; no size guarantee. GLB max bytes and dimensions configured, trusted fixture only in P0. PreviewKind = CATALOG, GENERATED_2D, APPROXIMATE_3D, VERIFIED_3D (verified only for specific evidence/scope).
PoseSnapshot: monotonic timestampNanos, source coordinate system, orientation/mirror, landmark confidence, optional normalized world positions, rig version; never treated as body measurements. Keep latest sample; reset on loss. Renderer command queue bounded; no frame waits for network.
Product: source merchant, external ID, canonical URL, title, category, variant SKU, color, merchant size label, price minor units/currency, availability and timestamp, provenance and rights. User wardrobe ownership independent of product availability. Use explicit enum errors, no raw HTML or secrets in logs.

## Quality attribute scenarios
| ID | Stimulus | Response and acceptance |
|---|---|---|
| N01 | Airplane mode and process restart | open saved outfit and real bundled/cached asset without network |
| N02 | 30 minute mobile rendering | 30 FPS target, p95 <=33.3 ms, no crash/unbounded memory; record thermal |
| N03 | Camera permission denied | studio remains usable, no camera data sent |
| N04 | Asset corrupt or missing | checksum rejection, fallback or clear error, no GPU crash |
| N05 | Unsupported store or revoked source rights | no bypass, manual item input, cache invalidation policy |
| N06 | Duplicate share or webhook | idempotent, one logical item/event |
| N07 | User deletes item/account or revokes consent | clear related local data, cancel jobs/sync; verify server deletion when enabled |
| N08 | Malicious link/catalog text | reject disallowed URL/redirect/IP, treat content as data not instructions |
| N09 | Incompatible rig or lost tracking | reject mismatch, safe studio fallback, no false fit claims |
| N10 | TalkBack / font scaling / reduced motion | all core tasks usable, no hidden actions |
| N11 | Unauthorized tenant | deny, no cross-tenant asset/event access |
| N12 | Model output differs from SKU | reject/label preview, no verified-fit or exact-product claim |
All targets are unmeasured. Add tests before implementation. Record build SHA, device, OS, renderer, model revision, exact command, evidence, result. No test pass claim from diagrams.
