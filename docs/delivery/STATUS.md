# Live implementation status
For current work, see the [agent handoff](agent-handoff.md). The 2026-12-13 baseline contained documentation and synthetic catalog metadata. The local Android implementation and its evidence are recorded below. Update this file after each task.

| Gate | State | Blocking evidence |
|---|---|---|
| G0 | BLOCKED | Android emulator preview available. Physical device checks, remaining A00–A08 and E02 acceptance pending. |
| G1 | TODO | G0, B01/B02/B05–B07 |
| G2 | TODO | G0, B03/B08/C03/B09; source rights |
| G3 | TODO | G0/G2, C01/C06/C02/C07/C08 |
| G4 | TODO | G3, C05/C09 |
| G5 | TODO | G1/G2, E04/C04/C10/C11 |
| G6 | TODO | G2/G5, D01/D02/D04/D05 and partner consent |
| G7 | TODO | G3/G5 and separate review |
| E01 | NOT RUN | local Python/GPU environment, rights-cleared fixtures |
| E02 | IN_PROGRESS | Both rigged GLBs validate. Animated pose review is outstanding. |
| E03–E05 | NOT RUN | dependencies per phase plan |

## Next work
Finish the P0 gaps recorded below, then repeat the offline flow and profile rendering on a physical device.

## 2026-12-23 · Android 1.7-local · A01–A04, A07 and A08

The [MUSINSA review](musinsa-comparison.md) lists public sources and a
comparison plan. On an Android 15 emulator, sent the two listing URLs
and Korean titles using Android ACTION_SEND. The black shirt opened with
1196892 and Tops. The jeans opened with 3765644 and a Bottoms suggestion,
but the editor still selected Tops. After the correction, a UI hierarchy
read returned Bottoms for both the suggestion and the selected category.
`adb shell am instrument -w -e class dev.aina.app.PreviewTest#aSharedGarmentStartsInTheSuggestedCategoryAndHonorsCorrections dev.aina.app.test/androidx.test.runner.AndroidJUnitRunner`
passed the manual correction and subsequent title-edit test. A cold text
share no longer initialized the hidden Filament engine. One instrumented
launch under concurrent builds exceeded the ADB wait timeout and displayed
the activity after 16.643 s. No physical speed estimate is available.

The initial domain test build failed without the marketplace and geometry
types. From `apps/android`, `./gradlew :app:assembleDebug :app:assembleDebugAndroidTest :core:domain:test :engine:rendering:testDebugUnitTest :app:lintDebug --offline`
passed 21 domain tests and two rendering tests. Lint reported no issues.
The old software GLES driver aborted compiling Filament's FXAA shader and
still aborted on blitLow when post effects were disabled. Switching only the
emulator backend to ANGLE fixed the original test. The unchanged 3D pipeline
passed the [build and emulator jobs](https://github.com/DongHeeKw/Aina/actions/runs/51099780311)
before the category follow-up. The photo controls were exercised separately
with a synthetic garment and mannequin. No retailer photos or personal
portraits were used. Realism and fit remain unmeasured. G0 is blocked.

### Garment detail while editing

The Android test build initially failed without the two-resolution importer
and accessible layer function. Repeating the build above with
`--max-workers=2` succeeded. Lint recommended the Kotlin bitmap constructor.
On the API 35 emulator,
`adb shell am instrument -w -e class dev.aina.app.WardrobeTest dev.aina.app.test/androidx.test.runner.AndroidJUnitRunner`
passed five tests. For a 960 × 640 synthetic shape, the fresh cutout was
over 650 pixels wide and retained a single red pixel in the measured row.
The corner outside the garment was transparent. The reopened cutout was at
most 320 pixels wide. The foreground mask still comes from the thumbnail.
This check cannot establish real fabric quality, sleeve placement or fit.

### Public title check

The [listing review](musinsa-comparison.md#category-check-on-16-more-public-listings)
records 16 additional public titles and all abstentions. From `apps/android`,
`./gradlew :core:domain:test --tests '*GarmentHintsTest' --offline` failed
two new cases for material and compound names, then one new case for garment
terms and spacing in a second round. After both changes,
`./gradlew :core:domain:test :core:domain:jar --offline` passed 24 tests.
A local rerun against the two development groups matched 14 listings and
left two unclassified. This revises the title vocabulary and text processing.
The photo model weights did not change.

## 2026-12-22 · A01–A03 · Shared titles and language changes

Two initial tests failed when Naver titles followed the URL or the surrounding
text disagreed. The parser now respects an explicit subject, accepts one
distinct title before or after the link and leaves conflicting titles blank.
The first GitHub build and local lint also found a Compose configuration read
in the wardrobe. Both saved color vocabularies are now packaged directly so
a language change does not depend on a second configuration context.

From `apps/android`, `./gradlew :core:domain:test :engine:rendering:testDebugUnitTest :app:assembleDebug :app:lintDebug :app:assembleDebugAndroidTest --offline`
passed 17 domain tests and two rendering tests. Lint reported no issues.
Both APKs assembled. Physical-device evidence and G0 remain open.

## 2026-12-21 · Android 1.6-local · G0 BLOCKED

In the Aina_Preview Android emulator, sent a plain Android text share for
[this Naver Smart Store URL](https://smartstore.naver.com/aint/products/13041849222).
The previous editor retained only the link. The new [share parser](../../apps/android/core/domain/src/main/kotlin/dev/aina/domain/ShoppingShare.kt)
recognizes the store and product ID. Sent the Korean item title from a
[public listing reference](https://etoland.co.kr/b/hotdeal/view/%EB%82%98%EC%9D%B4%ED%82%A4-%EB%93%9C%EB%9D%BC%EC%9D%B4%ED%95%8F-%EA%B8%B0%EB%8A%A5%EC%84%B1-%EB%9F%AC%EB%8B%9D-%EB%B0%98%ED%8C%94%ED%8B%B0-%EC%8A%A4%ED%8F%AC%EC%B8%A0-%ED%8B%B0%EC%85%94%EC%B8%A0-9524295)
in the Android share subject. The editor suggested Tops. Saved as a wishlist
item without a photo, stopped and reopened the app, then verified the full
Korean name and exact URL in the editor. The separate browser request to Naver
returned HTTP 429. The app has no network permission. No product feed, price,
availability, authenticity or merchant image was verified.

In a separate draft, selected the original synthetic shirt image. After the
initial Grey result, a failing color regression case led to a change in the
swatch comparison to account for differences between color channels. Repeating
the picker flow gave Sage. The image alone still produced no confident category.
For the [photo overlay](../../contracts/local-preview.md) used the Aina studio
mannequin screenshot as the second photo. Confirmed the cutout mode in Android
accessibility output, exercised drag, size and reset, and confirmed the
original/garment toggle. The preview blocks screenshots. No personal image,
body measurement, branded garment reconstruction or fit validation was used.

From `apps/android`, the new Naver and cutout tests initially failed on missing
symbols. The shaded fabric case later failed on the Grey classification.
`./gradlew :core:domain:test --tests '*ShoppingShareTest' --tests '*GarmentHintsTest' :app:assembleDebug --offline`
passed all six focused checks and assembled the app. G0 and physical-device
testing remain outstanding.

## 2026-12-20 · Android 1.5-local · G0 BLOCKED

Trained the [photo classifier](../../tools/train-garment.mjs) using the 60,000 training images in [Zalando Fashion-MNIST](https://github.com/zalandoresearch/fashion-mnist) and synthetic items. The 82 features cover the outline, aspect ratio, filled area and interior edges. Six garment categories and an unknown class are available. The upstream license accompanies the app. The app contains no training images. Background estimation now models gradual lighting changes, color estimation uses channel histograms and the editor reads pixels in bulk. The editor gives photo tips in English and Korean.

Ran `node tools/train-garment.mjs "$HOME/.cache/aina-dev/fashion-mnist"` from the repository root and `./gradlew :app:assembleDebug --offline` from `apps/android`. Installed and launched the debug build on Aina_Preview. Tests remain paused at the user's request. Neither real phone inference speed nor photo accuracy has been measured. Physical-device and G0 requirements remain open.

## 2026-12-20 · Android 1.4-local · G0 BLOCKED

The local Android preview includes the 1.3 studio palette, saved preview colors and JSON export v3. A saved top can transfer a palette shade to the sample shirt. Personal garment geometry and fit remain outside the preview.

The [1.4 trainer](../../tools/train-garment.mjs) produced weights from 70,000 synthetic silhouettes. The [photo model](../../apps/android/core/domain/src/main/kotlin/dev/aina/domain/GarmentPhotoModel.kt) uses a bounded thumbnail, foreground segmentation and a six-class neural network including an unknown class. A mirrored view must agree before a category is suggested. Color comes from pixels in the foreground. Item names still have priority. The editor labels the source of optional suggestions in English and Korean.

Ran `node tools/train-garment.mjs` from the repository root and `./gradlew :app:assembleDebug --offline` from `apps/android`. Installed and launched the debug build on Aina_Preview. No tests were run for this update at the user's request. Personal photo accuracy, the physical phone benchmark and remaining G0 requirements are open.

## 2026-12-20 · Android 1.2-local · G0 BLOCKED

Local work on `main` based on `52a30b6`, by Codex. P0 remains in progress. No external service or publication. The [studio](preview/studio.png) now uses a color-coordinated background and swatches, the [wardrobe](preview/wardrobe.png) shows item counts, and the [editor](preview/tags.png) previews suggested tags. The nearest-example classifier uses character bigrams from hand-labeled English and Korean garment names. Three-cluster color estimation runs on a 32 × 32 grid from the selected thumbnail. Suggested tags are optional. The test shirt produced “Tops” and “Sage”. Accuracy on personal garments has not been measured.

- From `apps/android`, `./gradlew :core:domain:test --offline` initially failed on the missing `GarmentHints` type. After implementation, `./gradlew :core:domain:test :engine:rendering:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest --offline` succeeded with ten JVM tests. Both packaged GLBs match the source files.
- A run under heavy emulator load timed out when Android transferred focus. The storage and bitmap tests now use the target context directly without launching the 3D studio. After installing both debug APKs on the API 35 emulator, `adb shell am instrument -w dev.aina.app.test/androidx.test.runner.AndroidJUnitRunner` reported `OK (7 tests)`. These include accepting and overriding a category and keeping or discarding a draft on a new share.
- `./gradlew :app:lintDebug --offline` passed with zero errors and one Kotlin extension suggestion for `Bitmap.getPixel`. The signed debug APK matched the emulator installation and the bundled APK, SHA-256 `bc539198d32d3622f918026196c58da2c8129a74e86ca256eee1b7999ee6b329`.
- With airplane mode enabled, force-stopped the app, relaunched and verified the [saved shirt and navy outfit](preview/wardrobe-offline.png). During lint, Android's launch wait timed out at 11,486 ms before the studio finished loading. Repeating after lint, Android reported 1,978 ms for the activity launch. This excludes time to finish drawing the model. Restored airplane mode to off.
- Remaining work includes physical phone profiling, repeated cold starts under load, accessibility review and animated pose validation. No physical device was connected.

## 2026-12-20 · Android 1.1-local · G0 BLOCKED

Local work on `main` based on `52a30b6`, by Codex. The [Android project](../../apps/android/README.md) retains the two original GLBs. The private item editor, local search, ownership filters and thumbnail handling exercise part of B01 as local fixture work. G0 remains open. No partner services, live product import, personal 3D reconstruction or store release.

- A01–A04, in progress. From `apps/android`, `./gradlew :core:domain:test --offline` first failed on the missing `Piece` type. The new tests cover manual item validation, duplicate detection, matching and link normalization. Room schema 2 adds personal items and preserves v1 outfits. An Android test creates the v1 table, migrates, edits an item, reopens the database, checks the thumbnail and tests deletion and transactional clearing.
- A07–A08, in progress. On an Android 15 API 35 x86_64 emulator, shared an example HTTPS link, entered the shirt details and selected an original synthetic garment image through Android's system picker. After reinstalling with `adb install -r` and relaunching, [the wardrobe](preview/wardrobe.png) showed both the saved shirt and the older navy outfit. Exported to local Downloads through Android's file chooser and inspected the JSON. Version 2 contained the item ID, title, category, color, ownership flag, link and saved variant ID. It contained no image data.
- On December 19, `./gradlew :app:assembleDebug :app:assembleDebugAndroidTest :core:domain:test :engine:rendering:testDebugUnitTest --offline` passed with seven JVM tests. After installing both APKs, `adb shell am instrument -w dev.aina.app.test/androidx.test.runner.AndroidJUnitRunner` passed five tests. The repeated-share check now waits for the new review sheet during the transition. The photo test reduced an 800 × 400 image to a thumbnail at most 320 pixels wide and rejected an unreadable file. `./gradlew :app:lintDebug --offline` reported zero errors and 20 dependency version notices.
- A05–A07 and E02 still need physical phone rendering, lifecycle and performance evidence, animated pose review and end-to-end acceptance. A08 still needs full accessibility and release checks. Only emulators were available.
- The later 1.1 build added a confirmation prompt for a second link arriving during editing. The initial prompt test failed while waiting for the missing choice. The updated build passed eight JVM tests and six Android tests when run separately. A concurrent run had timed out on a focus event.

## Task record template
- ID/status:
- Dependencies:
- Branch/commit:
- Files:
- Red test/command:
- Green test/command:
- Device and build:
- Evidence:
- Limitations / blockers:
- Next action:

## 2026-12-14 · Android 1.0 preview

Local work on `main` based on `52a30b6`, by Codex. [Build and run](../../apps/android/README.md) with JDK 17, Gradle 8.11.1, AGP 8.9.2, Kotlin 2.1.20, SDK 35, Room 2.7.2 and Filament 1.68.5. The application uses the bundled catalog and requests neither camera nor internet permission. No release tag, publication or remote CI result.

- A00 started without an Android project. The original `cd apps/android` failed. The new four-module project includes a wrapper, version catalog and [.github workflow](../../.github/workflows/android.yml).
- A01–A03 use two synthetic products and HTTPS shares or paste. `./gradlew :core:domain:test` initially failed to compile without the domain types, then passed three tests. Only one supported URL per share is accepted. Generic manual item creation, full slot rules and live import are outside the preview.
- A04 uses a Room v1 table keyed by the stable variant ID of a complete bundled outfit. It does not yet normalize products, support arbitrary separates or exercise a schema upgrade.
- E02 uses the [original assets](../../assets/README.md). `node tools/check-assets.mjs` initially failed on the absent manifest. The generated GLBs passed after fixing zero-weight joint references. Khronos glTF Validator 2.0.0-dev.3.10 reported zero errors and zero warnings for each. The meshes contain 52,976 and 46,192 triangles. [Independent review render](preview/model-review.png) shows a static neutral pose using Three.js 0.174.0 after correcting hem intersections. Animated poses and Blender inspection remain unverified.
- A05–A07 use the [Filament Android sample](https://github.com/google/filament/tree/v1.68.5/android/samples/sample-gltf-viewer) and its ModelViewer API. Each swap loads a complete, checksum-checked mesh. `./gradlew :engine:rendering:testDebugUnitTest` passed the bundled corruption test.
- A08 provides local removal, confirmed bulk deletion, user-directed JSON export and labeled controls. Accessibility, export and release checks are incomplete. No physical device, 30-minute profiling or mobile GPU benchmark. Startup was visibly slow during concurrent builds.

### Emulator evidence

Android 15 API 35, x86_64 virtual Pixel 5 profile, 800 × 1680, OpenGL ES 3.1 emulator translator on NVIDIA GTX 1060. Local debug APK SHA-256 for the captures below was `386f7668ee3837aa026e619653c099aae94c6e01da9b54b5bc0055affb812fe0`. All inputs are synthetic. Captured on 2026-12-14, before the additional database transfer exclusions and test fixes.

| Action | Observed result |
|---|---|
| Open studio, rotate and change from demo-top-001 to demo-top-002 | [Ivory shirt](preview/ivory.png) and [navy polo](preview/navy.png) rendered at different angles |
| Save demo-top-002-navy, enable airplane mode, force-stop and relaunch | [The saved navy outfit rendered offline](preview/offline.png). Airplane mode was restored to off. |
| Share the demo-top-001 link to the running app | [Product review](preview/review.png) showed demo price, unknown stock and the fit limitation |

### Final preview verification

- `./gradlew :app:assembleDebug :app:assembleDebugAndroidTest :core:domain:test :engine:rendering:testDebugUnitTest --offline` succeeded. Four JVM tests passed across the two modules. Final application APK SHA-256 is `dd8278cfa98cadff2ac4ecdb25f60c8498bbb9dc4c2d0335cc290a146913905a`. Both GLBs matched the source files byte for byte inside the APK.
- After installing both debug APKs on the Aina emulator, `adb shell am instrument -w dev.aina.app.test/androidx.test.runner.AndroidJUnitRunner` reported `OK (2 tests)`. One covers Room save, duplicate, reopen and delete. The other covers warm share, cancellation, preview, garment selection and activity recreation. The initial test build failed on the Room test dependency and database closure before those fixes.
- `./gradlew :app:lintDebug :app:testDebugUnitTest :core:domain:test :engine:rendering:testDebugUnitTest --offline` succeeded. Lint reported zero errors, 30 version notices and one recommendation for explicit pre-Android 12 backup rules. The manifest disables backup and excludes the database from Android 12+ transfer and cloud backup.
- Repeated the offline restart on the final APK. Android reported 5,431 ms to launch the activity in that emulator run. A [capture with the restored outfit](preview/restarted.png) was obtained within 12 seconds including ADB and screenshot overhead. These are separate from frame timing and physical phone benchmarks.
