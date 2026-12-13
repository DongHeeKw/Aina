# Android implementation playbook
A00–A07 is the first working vertical slice; A08 completes G0; implement before remote AI or virtual social space. Requirements are platform-specific; use latest compatible stable toolchain from Android Studio at build time, record exact versions and commit wrapper. Do not invent version numbers. Developer machine Linux or Windows, Android Studio, SDK platform/build tools, JDK matched to AGP, adb. Candidate minSdk 26, target current platform requirements. No paid dependencies.

## A00 Bootstrap
Create Empty Activity Compose project at apps/android (applicationId dev.aina.app provisional), Kotlin Gradle DSL, libs.versions.toml, wrapper, settings.gradle.kts. Modules :app, :core:domain, :core:data, :engine:rendering initially; feature packages initially inside app and split only when justified. Use pure Kotlin/JVM module for domain, Android library for Room/data and renderer. Compose Material3, navigation-compose, lifecycle ViewModel, coroutines, Room KSP, optional WorkManager later, Filament matched artifact versions. Build against compatible SDK. Add .gitignore local.properties, .gradle, build, .idea local settings, keys, weights. Gradle task CI using correct JDK + wrapper:
```bash
cd apps/android
./gradlew --version
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
adb devices
./gradlew :app:installDebug
./gradlew :app:connectedDebugAndroidTest
```
If module tests not covered by app task, also ./gradlew test. No instrumentation claim without device/emulator. Document exact commands, output and limitations. CI separate build/lint/unit and device job.

## A01 Domain contracts (proposed Kotlin skeleton)
```kotlin
enum class PreviewKind { CATALOG, GENERATED_2D, APPROXIMATE_3D, VERIFIED_3D }
enum class Slot { TOP, BOTTOM, OUTER, SHOES, ACCESSORY, ONE_PIECE }
data class ProductId(val value: String)
data class VariantId(val value: String)
data class Money(val minor: Long, val currency: String)
data class Product(val id: ProductId, val title: String, val url: String, val source: String)
data class Variant(val id: VariantId, val productId: ProductId, val color: String?, val price: Money?)
data class OutfitSelection(val id: String, val slots: Map<Slot,String>)
sealed interface ImportResult {
  data class Review(val product: Product, val variants: List<Variant>): ImportResult
  data class Unsupported(val reason: String): ImportResult
  data class Failure(val code: String): ImportResult
}
interface CatalogPort { suspend fun lookup(url: String): ImportResult }
interface WardrobePort { suspend fun save(selection: OutfitSelection); suspend fun load(id: String): OutfitSelection? }
```
IDs stable; URL parser allow only HTTPS for import, no userinfo, reject malformed URLs, size bound, remove fragment and known tracking parameters only, do not strip variant identifiers. Fixture host demo.aina.invalid; no actual requests to .invalid. Do not claim live store parsing. A01 unit table: null/text without URL, valid fixture, mixed shared text one URL, multiple URLs choose explicitly, http reject, invalid port/userinfo, fragment/tracking, query variant preserved, unsupported hostname, repeated import stable id. Parse with URI; validate actual host, never substring allowlist. Server independently validates redirects, DNS, private IP; only partner-authorized domains.

## A02 Share and navigation
Manifest exported receiver/activity required for ACTION_SEND from system; intent filter action android.intent.action.SEND, category DEFAULT, mimeType text/plain. Read Intent.EXTRA_TEXT safely; accept plain link or extract a single HTTPS URI from mixed text. Process both initial intent and onNewIntent or equivalent navigation route. No arbitrary deep links, files, credentials or content URIs passed to network. ViewModel reducer: Idle → Validating → Loading → Review → Saved or Error/Unsupported/Cancelled. StateFlow immutable UI state, SavedStateHandle for recoverable route, idempotency token for repeated share. Back/cancel no save. Compose UI collects lifecycle-aware. Add paste using user action (no background clipboard monitoring). Separate catalog review from studio; user sees demo source/price status. Intent test cold launch and warm launch, cancellation, malformed, no permissions.

## A03–A04 Persistence
Fixture JSON under contracts/fixtures, adapter read bundled resource without network. Repository writes normalized Product/Variant/WardrobeItem in transaction using Room. Unique indexes; no destructive migration; test migration, delete, restart. Screen Wardrobe grid with search/filter, owned/wishlist separate; detail edit and delete, optional photo picker later. Use fake clock for deterministic tests. Show empty/loading/error states. Store render selection keyed by outfit id, not display string. DataStore for simple settings only, Room for entities.

## A05–A06 Real renderer
Use official Filament Android sample from same release (reference catalog). Build minimum glTF viewer first; Compose AndroidView hosts SurfaceView/TextureView as required by sample. Initialize Filament on supported thread, create Engine, Renderer, Scene, View, Camera, gltfio asset loader/material provider/resource loader or ModelViewer as sample provides. Surface lifecycle handles swapchain create/destroy; Choreographer posts frames; pause/resume and dispose all entities, assets, textures and swapchain on lifecycle/surface destruction in documented order. Avoid direct undocumented API guesses; use upstream sample. Add neutral environment and PBR lighting, orbit camera around bounding center, pinch zoom clamps, reset, accessible buttons as alternative. In-memory fake RenderPort only for domain/UI tests; actual screen must render original GLB. Load resources asynchronously where supported; render thread owns GPU objects. Swap full outfit GLB in P0; later skin individual garment meshes. No cross-thread entity use. On failure show error or still preview labelled not 3D; no placeholder claiming success.
Proposed port (actual signatures adapted to library):
```kotlin
interface StudioRenderer {
  fun attach(surface: Any) // platform adapter replaces Any with typed surface
  fun load(assetId: String)
  fun orbit(deltaAzimuth: Float, deltaElevation: Float)
  fun zoom(scale: Float)
  fun setOutfit(assetIds: List<String>)
  fun pause()
  fun release()
}
```
Cache manifest sha256 and length; validate GLB header magic glTF, version 2 and declared size; use validator offline, bound file sizes and external URIs (bundle self-contained); verify before load. Keep active asset pinned, temp download atomic rename, corrupted asset removed and fallback. No untrusted arbitrary GLB in P0. Use original assets from E02.
## A07 End-to-end proof
1) share https://demo.aina.invalid/products/top-001 from test app/browser or adb ACTION_SEND with explicit package; 2) review synthetic fixture; 3) preview actual 3D and orbit; 4) select second top; 5) save outfit; 6) airplane mode and kill/relaunch; 7) saved outfit and cached mesh still work; 8) permission denied and corrupt asset show useful errors. Capture screen recording/screenshots with synthetic data and device model/OS/GPU, build SHA. Benchmark 30fps/33.3ms p95 target, 30-minute soak, cached switch <=500ms target, record actual outcomes. UI test cannot establish physical GPU performance.
## Next
A08 privacy/settings, export/delete, accessibility and G0 release checks. After G0: B01/B02/B05–B07 local wardrobe and stylist (P1), B03/B08/C03/B09 authorized catalog and 3D assets (P2). E01 VTON can run independently. C01/C06/C02/C07/C08 on-device tracking/AR (P3); C05/C09 cosmetics (P4). See ../delivery/PHASE_PLAN.md for canonical dependencies and gates. Build feature toggles only when feature functional. No default Discover until ready. Avoid overengineering: no microservice fleet, no 3D from SVG, no remote inference in frame loop.
