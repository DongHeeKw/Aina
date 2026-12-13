# Product requirements — Aina v0.1

> Execution order is defined by the canonical [P0–P7 phase plan](delivery/PHASE_PLAN.md). Earlier priority shorthand in this document is not a delivery phase ID.

## Problem and product thesis
Offline fitting costs time for buyers and sellers; online catalog images do not show how an item coordinates with items already owned. Aina is a user-controlled personal fashion assistant, not a body evaluator or an advertising feed disguised as a stylist. A persistent clothed faceless avatar provides a neutral viewing surface. The same product asset may be reused for multiple sessions; personalized presentation is not proof of fit.

## Journeys
| ID | Journey | Acceptance |
|---|---|---|
| J01 | Share Musinsa/other store link via Android Sharesheet, like sharing to a messenger | ACTION_SEND text/plain → review card → save or preview; cancel does not save |
| J02 | Paste URL manually | same import workflow; unsupported origin offers manual entry, not bypass |
| J03 | Import owned item with photo picker or manual fields | edit category/color/material/season; duplicate detection; delete local image |
| J04 | Dress charcoal faceless mannequin | select supported garment, rotate 360°, restore state after process death; disclose approximate asset |
| J05 | Assemble an outfit with existing wardrobe | choose garments and layers, save version, explain suggestions by occasion, user preference and compatibility |
| J06 | Tomorrow outfit | user chooses occasion, weather location optionally, preferences; present owned items first; schedule optional reminder |
| J07 | Personal shopping feed | swipe short-form outfit previews, pause, mute, hide, clear interest; clear sponsored labels; no autoplay purchase |
| J08 | Personal showroom/home shopping | optional virtual room and narrated product presentation, alternate colors, check seller price/stock timestamp; explicit click to merchant |
| J09 | Cosmetics/color exploration | opt-in camera, lighting warning, compare chosen product shades; no beauty score or prescriptive appearance ideals |
| J10 | Seller integration | partner product feed, SKU availability, authorized assets, signed deep link or SDK for Try on with Aina |
| J11 | Seller analytics | consented aggregate product/color/size interest and conversion, minimum cohort threshold; no raw personal photos or profiles |
| J12 | Virtual meeting (future) | opt-in clothed avatar session, invite/leave/block/report; no public discoverability or anonymous contact for minors |

## Priority
P0: J01–05 with approved fixture catalog, local wardrobe, real on-device 3D viewer and persistence. P1: J06, photo-assisted wardrobe, optional server 2D VTON benchmark, supported partner catalog. P2: J07–09 plus live pose/AR experiment, only after device and privacy gates. P3: J10–12 and commercial integrations after separate approval.

## Product rules
- A 2D generated image is not a 3D model. Single catalog photograph cannot reveal actual back geometry, sewing pattern or textile parameters.
- Label preview source: catalog, generated 2D, approximate 3D, verified vendor 3D. Show stock freshness and currency.
- User can use generic avatar without measurements or camera; no comparison of bodies, body scoring, or inferred physical ideals.
- No individualized advertising based on minor profiles. No targeted advertising from photos or inferred body/face traits; use user-selected contextual preferences; marketing opt-in off by default.
- Recommendation ranks relevance, owned-item reuse, occasion, explicit budget, stock freshness and user choices. Sponsored content separate and marked; no undisclosed paid rankings.
- External purchase is an explicit user action; no checkout automation or unauthorized purchases.
- No scraping around login, anti-bot limits or access controls. Obtain rights for derivative assets, commercial display and analytics. Public URL alone is not authorization.
- Korean first, localization-ready, accessible labels, contrast, reduced motion and screen-reader flow.
## Business validation
Hypotheses, not claims: reduced selection time and redundant purchases, increased confidence in coordinating, lower return rates, better stock planning. Measure task completion, time to outfit, use of owned items, voluntary merchant click-through, aggregate conversion/returns with partner agreement. Avoid optimizing for compulsive scrolling or unnecessary purchase. Seller monetization candidates: B2B asset ingestion/SDK subscription, disclosed affiliate fees where permitted, aggregate analytics. No forecast before pilot.
