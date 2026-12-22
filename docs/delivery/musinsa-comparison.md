# Where Aina can compete with MUSINSA

Research date • 23 December 2026 • South Korea

**Aina is behind on product discovery and natural try-on.** Aina can give
someone a private way to compare a garment they own with one they found
online. Until we measure that experience against alternatives, this is a
product direction, not a competitive win.

## What the sources establish

| Shopper's task | Public evidence | Aina 1.7 and decision |
| --- | --- | --- |
| Find a garment from a picture | [MUSINSA Lens](https://corp.musinsa.com/newsroom/press/detail/1747) is an image search service. | Local color and category hints cannot identify an exact SKU. Preserve the product ID from a direct link. Never infer a seller or variant from color. |
| Research a purchase | MUSINSA describes [review summaries across 21 million reviews](https://corp.musinsa.com/newsroom/press/detail/1483). That number is the company's reported input scale. | No review corpus, availability check or approved catalog feed. Keep product details editable. A licensed source and a refresh policy are prerequisites for current metadata. |
| Coordinate an outfit with something already owned | The [December partnership announcement](https://prd-new.corp.musinsa.com/newsroom/press/detail/1786) describes styling suggestions using clothes the shopper describes. | Storing owned and wished-for items alone is a weak differentiator. Test comparing two real items on the same temporary photo with matched positioning. |
| See yourself wearing the actual garment | [MUSINSA's photo booth](https://www.musinsa.com/content/1449967634229326270) describes image filters. A [December 22 trade article](https://www.aimarketingnews.io/news/articleView.html?idxno=4000957) reports measurement-based fitting. No first-party release or reproducible workflow confirming that feature was found in this review. | Treat the reported feature and business impact as unverified. Use [Google's Korean try-on launch](https://blog.google/intl/ko-kr/company-news/try-on-ai-shopping-kr/) as a separate, documented benchmark for natural-looking photo try-on. |
| Preserve the real person and item | Google describes a generative model conditioned on a photo. Visual plausibility alone cannot establish physical fit. | Aina draws a separate garment layer on the user's unchanged source image. Four corners allow perspective adjustment. Arms, hair, folds and shadows are unresolved. The studio mannequin is generic and independent of the photo. |

This is a review of product documentation and public listings. It does not
measure competitor quality, latency, data retention or user preference.

## Real product checks

The public listings for a [black crew-neck T-shirt](https://www.musinsa.com/products/1196892)
and [light-indigo wide jeans](https://www.musinsa.com/products/3765644)
were checked individually. Try their direct URLs with and without an
adjacent title. Domain tests cover item identity, option retention, title
cleanup and the top or bottom suggestion. A title alone can be wrong.
URL-only import must leave it blank. Reject unsupported paths as automatic
product matches. Keep a manual fallback. The app does not request a page
or copy the retailer's images. Neither listing is a model training example.

## Category check on 16 more public listings

The two share-flow examples above were excluded. On 23 December 2026,
a local JVM probe passed the full public page title as the share subject
and the canonical direct URL as text to `shoppingShare`. It checked that
the URL was preserved, then ran `GarmentHints.category` on the cleaned name.
The reference was each listing's category mapped to Aina's six choices.
Bags and caps count as accessories. A cardigan counts as outerwear here.
The comparison does not rely on product images or a live catalog API.

| Input group | Correct suggestions | Incorrect suggestions | Left open |
| --- | ---: | ---: | ---: |
| First eight before changing title rules | 3 | 0 | 5 |
| First eight after handling denim, zip-ups and baseball caps | 6 | 0 | 2 |
| Second eight on that revision, before further changes | 5 | 1 | 2 |
| Both groups after both revisions, development replay | 14 | 0 | 2 |

The first group included a [denim jacket](https://www.musinsa.com/products/4714961),
[knit](https://www.musinsa.com/products/4387519),
[dress](https://www.musinsa.com/products/4664049),
[canvas shoe](https://www.musinsa.com/products/104238),
[slacks](https://www.musinsa.com/products/3134700),
[backpack](https://www.musinsa.com/products/1528287),
[hooded zip-up](https://www.musinsa.com/products/2100476) and
[baseball cap](https://www.musinsa.com/products/734900).
The shoe and backpack titles contained model names without clear item types.
No product-ID lookup was added.

The second group included a [sleeveless basketball top](https://www.musinsa.com/products/5139569),
[windbreaker](https://www.musinsa.com/products/6104961),
[cardigan](https://www.musinsa.com/products/5662158),
[cargo pants](https://www.musinsa.com/products/2602315),
[tote](https://www.musinsa.com/products/2149958),
[loafers](https://www.musinsa.com/products/7345033),
[hoodie](https://www.musinsa.com/products/5310105) and
[mini dress](https://www.musinsa.com/products/4943691).
The cardigan was classified as a top. The sleeveless top and tote were left
open. The next revision uses outerwear for cardigans and recognizes the
Korean terms for a sleeveless top and tote, including a spaced bag name.

Both sets now inform development. The selection favors recognizable
garment terms and includes several products from one brand. This small
exercise cannot establish accuracy on new inventory or compare Aina to
MUSINSA's search ranking. For the next check, freeze the code, hold out
new brands and item families, retain model-only titles and report wrong
categories separately from unanswered ones. Never use a private share
history as a benchmark.

## What would count as a win

1. **Import.** Collect permission-cleared shares from the Android app and browser.
   Record direct links, redirect-only links and rejected shares separately.
   Require zero wrong product IDs, zero silent option losses and zero invented
   details. Report how often a user has to supply a name or photo.
2. **Comparison.** Start with 30 distinct licensed garments covering tops,
   trousers, outerwear, patterned cloth and layered looks. Use the same
   consented adult subjects, clothing and viewpoints across tools where
   permitted. Keep items used for tuning separate. Never upload private
   photos to another service without authorization. Keep all failures in
   the report, including unavailable products and unsupported poses.
3. **Naturalness.** Randomize output order. Ask reviewers separately about
   identity preservation, seams, logo/text fidelity, sleeve occlusion,
   lighting and drape. Measure preference with ties and uncertainty by
   wearer and garment. A win needs the lower 95% confidence bound above
   50% on independent comparisons and no loss in item fidelity. If that
   needs a larger study, report the result as inconclusive.
4. **Workflow.** Compare time from share to a usable comparison, taps,
   cancellation, correction rate, cold-start latency, memory and failures on
   physical devices. Report medians and p95 with sample counts. Verify offline
   operation and reference-photo deletion. Do not infer size accuracy from a
   visual preference study.

First finish [G0](PHASE_PLAN.md) on physical hardware. Then prioritize a
rights-cleared garment input and local occlusion evaluation before spending
time on an unconstrained avatar generator. Keep fit validation separate.
