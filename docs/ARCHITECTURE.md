# Android-first software architecture

> Detailed graphical baseline: [architecture index](architecture/00_INDEX.md). See C4-style context/container/component diagrams, compile-time dependencies, Android sequences, renderer lifecycle, AI/3D pipelines, ERD, deployment and interface contracts. [Canonical phase plan](delivery/PHASE_PLAN.md) defines release order. All diagrams describe target design, not verified runtime.

## Context and dependency graph
```mermaid
flowchart TD
  Share[Android share / paste / partner deep link] --> Import[Product import]
  Import --> Domain[Product and wardrobe domain]
  Domain --> Room[(Room local source of truth)]
  Domain --> Asset[Asset repository]
  Asset --> Render[Filament renderer on device]
  Camera[CameraX / ARCore optional] --> Pose[Pose / face landmark adapter]
  Pose --> Render
  Room --> Agent[Stylist recommendation]
  Agent --> UI[Compose screens]
  Render --> UI
  Import --> Gateway[Authorized catalog gateway]
  Gateway --> Jobs[Asset generation jobs]
  Jobs --> Store[(Object storage)]
  Store --> Asset
  Gateway --> Partner[Partner feeds and inventory]
```

## Repository layout (planned)
```text
apps/android/
  app/                       # composition root, navigation, share ingress
  core/model/                # pure Kotlin value types
  core/domain/               # use cases, ports, ranking
  core/database/             # Room, migrations, outbox
  core/network/              # HTTP, DTO mapping, auth
  core/designsystem/         # Compose components
  core/assets/               # manifest/cache/verification
  feature/import/
  feature/wardrobe/
  feature/studio/
  feature/stylist/
  feature/discover/
  feature/settings/
  engine/rendering/          # Filament Android adapter
  engine/tracking/           # CameraX + optional MediaPipe/ARCore
  engine/garment/            # mesh rigging / collision port
engines/native/              # C++/CMake only when benchmark justifies
services/catalog/            # modular service, partner adapters
services/asset-worker/       # Python GPU optional, asynchronous
services/agent/              # recommendation port, later LLM
sdk/merchant/                # future Android / web SDK contract
contracts/                   # OpenAPI, JSON schemas, event specs
assets/                      # owned/licensed demo assets
docs/
```

Gradle multi-module eventually; start app + domain + data + renderer only. Kotlin/Compose, coroutines/Flow, ViewModel UDF, Room, DataStore, WorkManager, dependency injection via constructor. Domain depends on interfaces, not Android or DB. Use cases orchestrate repository and engine ports. No feature-to-feature direct DB access; app navigation composes. Pin compatible JDK/AGP/Kotlin/Compose/NDK in version catalog after clean build; initial minSdk 26 candidate, target current Play requirements at release. Filament Android/gltfio preferred, GLB glTF 2.0; do not write Vulkan from scratch. Test OpenGL/Vulkan backend compatibility; use supported fallback.

## Rendering: three distinct modes
- Studio: orbit camera + rigged, opaque, fully clothed generic mannequin; no camera permission. GLB contains skeleton, mesh, PBR materials, texture, LOD; rotate/zoom, idle animation.
- Pose-driven avatar: on-device RGB landmarks (MediaPipe candidate), confidence filtering, smoothing, retarget bones, render latest snapshot; not camera compositing.
- AR overlay: camera background, calibrated intrinsics, transform alignment, depth/segmentation where supported, lighting and occlusion. ARCore optional capability check. Pose landmarks alone do not give reliable body measurements or occlusion. Fallback to studio when tracking poor or device unsupported.

Frame flow: CameraX KEEP_ONLY_LATEST → timestamped tracking result → immutable pose snapshot → skeleton retargeting → garment skinning / optional bounded collision → Filament frame. Separate camera/inference/render ownership; close ImageProxy always, bind to lifecycle, avoid blocking render thread, release swap chain/assets on surface loss. Camera frames never uploaded by default. 30 FPS target = 33.3 ms frame budget; target render thread p95 <= 33.3 ms, inference asynchronous; measure actual end-to-end lag and thermal stability. 60 FPS optional. 30 min soak, frame time and memory traces, downshift LOD/resolution on thermal pressure.

## Garment pipeline
Stage A: licensed hand-authored rigged top/bottom assets and shared skeleton. Stage B: separate 2D VTON provider (FASHN candidate) produces still image, no live claims. Stage C: approved catalog images and garment category → template topology, dimensions if known, texture projection, hidden surfaces marked inferred → QA → GLB. Stage D: vendor patterns/materials → verified mesh and simulation. Cloth physics starts with skinning and prebaked drape; collision and dynamic cloth only after quality/performance evidence. Never represent inferred size as guaranteed fit.
Asset key = source ID + SKU variant + source revision + pipeline version + rig version. Content SHA256, byte size, licenses, LODs, provenance, expiry and format validation. Cached locally with disk quota and LRU; avoid evicting active asset. User-specific fitted mesh cache stays separate.

## Server boundary
Start local fixture service, later one modular API + Postgres + object storage + worker queue. No microservice fleet yet. Async import/asset jobs: idempotency key, retries/backoff, status endpoint, cancellation, terminal errors, no automatic retry on permission denied. Only authorized domains; block private addresses, redirects to disallowed domains, oversized responses and remote prompt injection. No cookies/password collection. AI agent uses typed tools and constrained input, cannot execute arbitrary URL fetch or purchase.

## Native interface (future)
RenderPort.load(manifest), setOutfit(assetIds), setPose(snapshot), resize(surface), pause(), release(); GarmentPort.prepare(asset, rigVersion); TrackingPort.frames(). JNI with explicit ownership and bounded copies, no Java callbacks from render loop. Native unit tests in CTest, sanitizer on supported host.
## Merchant plugin
Phase 1 ACTION_SEND. Phase 2 Android verified App Links, explicit consent and short-lived opaque product token; browser fallback. Phase 3 SDK with product ID/variant/asset rights, no embedded private user data, versioned callbacks. Seller backend signed webhooks + inventory reconciliation. No reliance on cross-app injection or accessibility scraping.
