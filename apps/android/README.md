# Aina 1.7 local preview

## Suggest tags from a photo

Tap **+ Add item** and **Choose photo**. Pick a photo of one whole item against a plain, contrasting background. The editor can suggest a category before you type a name. Tap a tag to apply it. You can change any field before saving. A recognized English or Korean name such as “Canvas sneakers” or “울 코트” takes priority for the category.

The [photo model](core/domain/src/main/kotlin/dev/aina/domain/GarmentPhotoModel.kt)
estimates gradual lighting changes from the background, isolates a single
item and estimates the main color. It compares the outline and interior
details in both orientations. A category suggestion requires agreement.
The training examples include tops, trousers, dresses, coats, shoes and bags.
Only the clothing item is analyzed. Name suggestions still support additional
categories. Cropping, shadows, busy backgrounds and patterns can produce
wrong or missing tags. The editor offers specific tips when possible.

### Rebuild the garment model

The [trainer](../../tools/train-garment.mjs) uses 60,000 product images from
[Zalando Fashion-MNIST](https://github.com/zalandoresearch/fashion-mnist)
plus generated silhouettes and unknown shapes. The upstream training files
stay outside this repository. Use Node.js and a local directory containing
the two original compressed files. From the Aina repository root, run

```bash
data_dir="$HOME/.cache/aina-dev/fashion-mnist"
mkdir -p "$data_dir"
for file in train-labels-idx1-ubyte.gz train-images-idx3-ubyte.gz; do
    curl -fsSL "https://raw.githubusercontent.com/zalandoresearch/fashion-mnist/master/data/fashion/$file" -o "$data_dir/$file"
done
node tools/train-garment.mjs "$data_dir"
```

Training shuffles the published training split six times with slight tilt,
reflection and contrast variation. Every sixth input is a synthetic example.
The APK includes the weights and [upstream notice](app/src/main/assets/licenses/fashion-mnist.txt).
No personal wardrobe images enter training. Catalog photos are low-resolution
and isolated. Accuracy on everyday phone photos and inference time remain
unmeasured.

## Build a private wardrobe

Choose **+ Add item** to enter a garment name, category, color and ownership status. A link and photo are optional. Select a garment image with **Choose photo**. Aina saves a small JPEG thumbnail on this device. The original stays in your gallery.

To start from a store link, share a single HTTPS URL to Aina or paste it using the chain icon. For a link outside the sample catalog, enter the details yourself. Aina saves the link without contacting the store. If a new link arrives while the item editor is open, choose **Keep editing** to preserve the draft or **Discard and open** to switch to the new link.

Tap the hanger to [open the wardrobe](../../docs/delivery/preview/wardrobe.png). Search by name, color or link, filter by **Owned** or **Wishlist**, and tap an item to edit or delete it. Similar items require confirmation. **Export** writes a JSON file with your item details, links, saved outfit IDs and preview colors. It excludes photos. Choose a private destination. **Delete all** clears local items and outfits after confirmation. Existing export files remain in their chosen destination.

## Use a Naver link and a photo of your own

Share a direct MUSINSA, Naver Smart Store or Brand Store product link to Aina.
For MUSINSA use a /products/ link. Try the [real shirt and jeans links](../../docs/delivery/musinsa-comparison.md#real-product-checks).
The editor displays the marketplace, product number and Naver store ID when available. If the sender includes a
title in the share subject or on either side of the URL, Aina fills an editable name. Conflicting text without a clear subject leaves the name blank. Check
it before saving. A clear title can preselect a category. You can correct it.
If no category is clear, choose one before saving. A URL by itself has no item name. Short links stay manual.
Aina never contacts the store, pulls photos, verifies the seller or checks stock.

1. In **Add item**, use **Choose photo** for a photo you have permission to
   use of the clothing by itself against a plain background. This is the
   wardrobe thumbnail. For more detail in the preview, select a fresh garment
   image. The editor keeps up to 1280 pixels along the long edge in memory.
   Closing the editor drops that copy. The wardrobe keeps at most 320 pixels
   on the long edge. Reopened items use the thumbnail until you select a new photo.
2. Tap **Place on my photo** and choose a second, fully clothed reference
   photo. It stays in this preview. Closing or backgrounding the preview
   discards the reference. It never enters wardrobe storage or export.
3. Drag, pinch or rotate the garment. With a cutout, choose **Align corners**,
   drag the four dots to adjust the angle and width, then choose **Done**.
   Use **Size**, **Reset** and **Show original
   photo** to compare. If the background cannot be separated, the editor
   shows the full garment image and a notice.

This [local preview](../../contracts/local-preview.md) places a flat image
manually. It does not create a personal 3D avatar, simulate fabric or measure fit.

## Try the two sample outfits

The studio opens directly on a fully clothed synthetic mannequin. Drag horizontally or use the arrows to turn it, pinch or tap the magnifier to zoom, and use the circular arrow to face forward. Switch shirts at the bottom. Use the swatches to recolor the sample shirt or choose **Original** to restore it. For a saved top with a recognized palette color, **Try color in 3D** opens that shade on a sample shirt. Tap **Save outfit**, then the hanger to reopen or remove a saved look. The most recently saved outfit opens on a fresh launch. Personal items appear as photos and details. Only the two bundled outfits have 3D models.

The chain icon accepts a pasted sample URL or lets you choose one. Android text shares open the same review sheet. The two bundled examples have illustrative prices in Korean won and unknown stock. The app has no network or camera permission. The outfits illustrate styling only and cannot predict fit.

## Run locally

Use JDK 17, Android SDK platform 35 and build tools 35.0.0, and a device with OpenGL ES 3.0. From this directory with `ANDROID_HOME` and `JAVA_HOME` set and platform-tools on PATH, run

```bash
./gradlew :app:assembleDebug test :app:lintDebug
adb devices
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb shell am start -n dev.aina.app/.MainActivity
adb shell am start -a android.intent.action.SEND -t text/plain --es android.intent.extra.TEXT https://demo.aina.invalid/products/top-002 -p dev.aina.app
```

Select a single test device using `ANDROID_SERIAL` when needed. Run `./gradlew :app:connectedDebugAndroidTest` on a test emulator. Android instrumentation can remove the test installation and its data. Physical phone benchmarks remain separate.

See [asset provenance](../../assets/README.md) and [delivery status](../../docs/delivery/STATUS.md) for evidence and limitations.
