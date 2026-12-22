# Aina agent handoff

Updated 2026-12-23 · Android 1.7-local · Baseline commit `07ecf06`

**The most important gap is fidelity.** Aina can place a garment image over
a separate photo. The user positions it manually. A real product link cannot
produce a personal 3D character or a fitted garment. The studio has two
bundled sample outfits. A color change affects the sample material only.

Start from the [status log](STATUS.md), [phase plan](PHASE_PLAN.md) and
[traceability table](TRACEABILITY.md). **G0 remains blocked.** The local
experiments below do not close the physical-device, asset or merchant gates.

See the [MUSINSA comparison](musinsa-comparison.md) for the two import
examples, 16 further title checks, verified features and a head-to-head plan.
Model-only shoe and backpack names still need a manual category. All 16
titles were used in development. Evaluate fresh brands before claiming accuracy.
Direct MUSINSA product links now work locally. Four-corner alignment changes
only the garment layer. A fresh selection keeps garment detail up to
1280 px while editing. Reopened items have only the 320 px thumbnail.
A merchant feed and realistic drape remain open.

## What the evidence supports

- A direct Naver Smart Store URL and a separate Android share subject
  produced an editable title and a Tops suggestion. The full URL and title
  survived a cold restart. A URL alone supplies store and product IDs.
  The separate page request returned HTTP 429. No product feed, seller,
  image, stock, price or variant was verified. The app works offline.
- A sample shirt initially produced Grey. The revised color comparison
  produced Sage. Without the title, the category stayed uncertain. Training
  on low-resolution catalog images and generated shapes leaves phone photos,
  patterns and clutter underrepresented. There is no measured field accuracy.
- The photo overlay was exercised with a synthetic mannequin and sample shirt.
  The cutout and comparison controls appeared. There was no personal portrait,
  measurement, cloth simulation or real branded garment evaluation. Read the
  [local photo and share contract](../../contracts/local-preview.md).

## Work other agents can pick up

Use the existing task IDs in a branch or PR and name the files you will edit.
No agent is assigned by this document. Start with the P0 rows. The later
rows describe work to unlock after their dependencies in the phase plan.

| Priority and role | Weakness and starting point | Evidence to return |
| --- | --- | --- |
| P0 · A01–A03 · Android sharing | Titles on either side of a link now work in the parser. Sender apps vary in practice. A second share must preserve an open draft. Own [ShoppingShare](../../apps/android/core/domain/src/main/kotlin/dev/aina/domain/ShoppingShare.kt) and [MainActivity](../../apps/android/app/src/main/kotlin/dev/aina/app/MainActivity.kt). | Repeat URL-only, Korean subject, mixed text, mobile host, options and ambiguous link cases from actual sender apps. Reopen the item offline. Never invent listing details or resolve short links without authorization. |
| P0 · A04/A07/A08 · Privacy and QA | The temporary portrait and the saved garment have different lifetimes. Start with [PhotoPreview](../../apps/android/app/src/main/kotlin/dev/aina/app/PhotoPreview.kt) and [wardrobe UI](../../apps/android/app/src/main/kotlin/dev/aina/app/Panels.kt). | Use synthetic inputs to exercise cancel, app backgrounding, rotation and cold restart. Check that no reference URI or image is saved or exported. Verify thumbnail deletion, large fonts, accessibility controls and Korean copy. |
| P0 · E02/A05–A07 · Rendering | Emulator rotation and switching do not establish physical performance or rig quality. Own [StudioView](../../apps/android/engine/rendering/src/main/kotlin/dev/aina/rendering/StudioView.kt) and [asset records](../../assets/README.md). | Review both rigs through movement, report clipping and missing-asset behavior. Record real phone, OS, offline cold start, frame times, memory and thermal state. Keep G0 open without physical evidence. |
| P1 · B01 · Recognition | A clean, isolated shirt still triggered category abstention. Start with the [photo model](../../apps/android/core/domain/src/main/kotlin/dev/aina/domain/GarmentPhotoModel.kt) and [trainer](../../tools/train-garment.mjs). | With rights-cleared images, split by item before augmentation. Compare photo-only and name-assisted results separately. Report per-category errors, color confusion, coverage, abstentions and on-device latency. Keep manual tags editable. |
| P2 · B03/B08 · Catalog | No live product metadata is available. Own the approved adapter boundary and [fixtures](../../contracts/fixtures/catalog-demo.json). | After G0 and source permission, prove provenance, variant identity, freshness, unavailable values and revocation. Keep manual entry available. Do not scrape blocked pages or upload personal photos. |
| P2/P3 · C03/B09/C06/C07 · Garment and avatar | Flat overlays lose perspective and occlusion. A reusable garment asset and pose-aware character need separate work. | Follow dependency order. First compare a licensed sample to its versioned mesh, UVs and material. Then evaluate pose, clipping and occlusion separately. Label approximations and avoid fit promises or appearance scoring. |

## Reproduce and hand off

From `apps/android`, use JDK 17 and Android SDK 35.

```sh
./gradlew :core:domain:test --tests '*ShoppingShareTest' --tests '*GarmentHintsTest'
./gradlew :app:assembleDebug
```

Repeat the [manual import and overlay steps](../../apps/android/README.md#use-a-naver-link-and-a-photo-of-your-own).
Record the task ID, base commit, device, build, changed behavior, commands,
observed results, sample counts, rejections, blockers and next owner in
[STATUS.md](STATUS.md). Coordinate changes to shared contracts and the status
log. Keep private media, signed URLs, credentials and shopping histories out
of Git. The [HELTO handoff](https://github.com/DongHeeKw/helto/blob/main/doc/development/agent-handoff.md)
uses the same reporting pattern with separate product evidence.
