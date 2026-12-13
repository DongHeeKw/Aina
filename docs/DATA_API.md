# Data model and API contracts

## Local Room
Use UUID IDs, ISO-8601 UTC timestamps, monetary integer minor units + ISO currency, immutable remote identifiers. Local source of truth, account scoping, no real user records in fixtures.

| Entity | Key / attributes |
|---|---|
| Profile | id, locale, selected preferences, consentRevision |
| Avatar | id, profileId, presetId, rigVersion, assetId; optional settings local only |
| Product | id, merchantId, externalProductId, canonicalUrl, title, category, updatedAt, provenance |
| ProductVariant | id, productId, sku, colorLabel, sizeLabel, priceMinor, currency, availability, checkedAt |
| GarmentAsset | id, variantId nullable, ownedItemId nullable, manifestVersion, assetKind, licenseRef, checksum, cachePath, quality |
| WardrobeItem | id, profileId, productVariantId nullable, photoRef nullable, category, colorTags, careNotes, availabilityState, createdAt, deletedAt |
| Outfit | id, profileId, title, occasion, createdAt, version |
| OutfitItem | outfitId + slot + itemId, layerOrder; owned or catalog reference validated in domain |
| OutfitPlan | id, profileId, outfitId, localDate, timeZone, reminderOptIn |
| Preference | id, profileId, kind, value, explicitSource, modifiedAt |
| TryOnSession | id, profileId, assetId, previewKind, state, createdAt; local by default |
| ImportJob | id, normalizedUrl, state, idempotencyKey, errorCode, updatedAt |
| SyncOutbox | eventId, entityId, revision, payload, state, attempts |
| Consent | scope, revision, grantedAt, revokedAt |

Unique merchant+externalProductId; variant uniqueness by merchant SKU; unique normalized URL per merchant when identifier unavailable; index profileId/category, productId, localDate, job state. Foreign keys and transactions for outfit save; deletion invalidates dependent caches and pending sync. Export and delete user data; tombstones and sync conflict policy use per-entity revision and explicit merge for conflicting edits. Room migration tests, no destructive migration in production. Media stored app-private; Keystore-backed key if encryption is needed, avoid claiming Room encryption by default.

## API v1 (future; not deployed)
| Method | Route | Result |
|---|---|---|
| POST | /v1/imports | 202 jobId; URL and idempotency key |
| GET | /v1/imports/{id} | status + normalized product or error |
| GET | /v1/products/{id} | product, variants, freshness |
| POST | /v1/assets/jobs | asset request, source rights; 202 |
| GET | /v1/assets/{id}/manifest | signed object URL + checksum + format |
| POST | /v1/stylist/suggestions | explicit occasion/budget/preferences, allowed wardrobe IDs |
| POST | /v1/partner/inventory/events | signed tenant-scoped inventory delta |
| POST | /v1/analytics/events | optional consented aggregate event input |
| DELETE | /v1/me | deletion request and status |

Error codes INVALID_URL, SOURCE_UNSUPPORTED, SOURCE_DENIED, NOT_FOUND, ASSET_UNAVAILABLE, RATE_LIMITED, OFFLINE, CANCELLED, VALIDATION_FAILED. Typed errors, no raw HTML in UI. HTTP auth, tenant authorization, input validation, idempotency, rate limits and audit logs with redaction. All prices/stock indicative until merchant checkout.

## Import state machine
RECEIVED → VALIDATING → FETCHING → REVIEW_REQUIRED → SAVED; terminal UNSUPPORTED/FAILED/CANCELLED. Retry only transient failures. P0 approved fixture resolver with deterministic product data, source label DEMO; never present as live Musinsa product. Approved live connector later parses provided JSON-LD Product/Offer, merchant API, or permitted metadata; source capability matrix with rights, fields, freshness, fallback.

## Example synthetic fixture
```json
{"schemaVersion":1,"source":"DEMO","productId":"demo-top-01","title":"Sample cotton shirt","variantId":"demo-top-01-ivory","currency":"KRW","priceMinor":29000,"availability":"UNKNOWN","asset":{"kind":"APPROXIMATE_3D","rigVersion":"aina-rig-v1","licenseRef":"demo-owned"}}
```
## Recommendation and metrics
Rule baseline filter incompatible slots, missing assets and unavailable products; rank occasion/explicit color preference, owned-item reuse and budget, provide reason codes. Weather location optional; no appearance inference, no comparison/ranking of bodies. LLM can format reasons and propose candidates, validated against known IDs; no hallucinated stock. Sponsored content separate, no personalized ads for minors. Analytics events product_view, preview_requested, preview_completed, outfit_saved, merchant_opened; collect minimal data, no raw photo, pose, measurement, chat text. Aggregate SKU/day with cohort threshold initially 20 (policy candidate; review); prevent small-cohort differencing and cross-tenant leakage. Interest is not demand; validate against actual partner sales/returns with appropriate permissions.
