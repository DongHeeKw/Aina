# Original photo foreground

This is an optional control for the [temporary personal photo](local-preview.md).
After placing an isolated garment, the user can brush over a hand, hair
or an accessory that should stay visible in front. Erase only the overlaid
clothing in those areas. Anchor strokes to the reference photo so moving
the clothing cannot move the hand. Support a single tap, dragging, brush
size, undo and reset. Comparison must hide the entire overlay.

Keep the original photo, garment and saved thumbnail unchanged. Strokes
are transient UI state. Do not serialize them, infer body regions, store a
portrait or export a composite. Closing or backgrounding the preview drops
the strokes with the photo. This is a manual correction for a 2D preview.

## How to use it

For a cutout, tap **Reveal** (원본 복원) and adjust **Brush size**.
Tap or drag where the original should show. Each gesture counts as one
undo step. **Done** returns to moving the item. **Corners** adjusts
perspective, **Original** hides the clothing, and **Clothing** brings
it back. **Reset** clears the strokes and restores initial placement.

The brush radius spans 1–9% of the shorter photo edge. One gesture ends
at the photo boundary or 1,024 points. The preview accepts up to 128
strokes. Undo or reset to make room. No extra layer is allocated until
the first stroke. The layer is local to the preview.

## Evidence and follow-up

The Android test uses colored rectangles to check pixel restoration for
taps, drags, moving the item, undo and reset. The emulator flow uses
[MUSINSA 1196892](https://www.musinsa.com/products/1196892) as an Android
share URL. Its product ID opens in the editor. A separate studio shirt
and a clothed mannequin exercise the cutout, brush, comparison and undo.
The shirt is a synthetic input. The link provides no listing image.

For [competitive evaluation](../docs/delivery/musinsa-comparison.md),
measure how often a user must correct hands, hair and bags and how long
the edit takes. Automatic occlusion, fabric folds, lighting, fit and
physical-device performance remain unverified. The G0 device gate stays open.

### Android 1.8-local · 2026-12-24

Run from `apps/android` with JDK 17 and a dedicated API 35 emulator.
The initial `:app:compileDebugAndroidTestKotlin` failed on the missing
`PhotoForeground`. After implementation, these commands built both APKs
and passed 30 domain tests, two rendering tests and the foreground test.
Lint reported zero errors and two existing warnings in SizeComparison.kt
and shopping.xml.

```sh
./gradlew :core:domain:test :app:assembleDebug :app:assembleDebugAndroidTest :app:lintDebug :engine:rendering:testDebugUnitTest --offline --max-workers=2
adb -s emulator-5564 install -r app/build/outputs/apk/debug/app-debug.apk
adb -s emulator-5564 install -r app/build/outputs/apk/androidTest/debug/app-debug-androidTest.apk
adb -s emulator-5564 shell am instrument -w -e class dev.aina.app.PhotoForegroundTest dev.aina.app.test/androidx.test.runner.AndroidJUnitRunner
```
