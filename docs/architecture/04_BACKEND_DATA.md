# Backend, data and business integration
## Backend components (P2 onwards)
```mermaid
flowchart LR
  PHONE["Aina Android"] --> API["Authenticated HTTPS API"]
  API --> CAT["Catalog adapter + URL policy"]
  API --> JOB["Job coordinator"]
  API --> AGENT["Optional stylist service"]
  API --> CONSENT["Consent / account / deletion"]
  CAT --> MERCHANT["Authorized merchant feed"]
  CAT --> PG[("Postgres")]
  JOB --> QUEUE["Durable queue"]
  QUEUE --> WORKER["Python GPU / CPU worker"]
  WORKER --> QA["Asset QA + checksum"]
  QA --> OBJ[("Immutable object storage")]
  QA --> JOB
  JOB --> PG
  OBJ -->|"short-lived signed URL"| PHONE
  AGENT --> PG
  CONSENT --> PG
  WEBHOOK["Merchant inventory webhook"] --> INV["Inventory ingest / reconcile"]
  INV --> PG
  EVENT["Opt-in minimal events"] --> AGG["Aggregate analytics"]
  AGG --> SELLER["Tenant seller dashboard"]
```
Modular single API initially. Worker separate process for long-lived GPU jobs. Server-side stylist optional; local wardrobe rule engine first. No mandatory sync or upload. Source images processed only with authorization; worker inputs/outputs scoped by tenant and rights. Secrets in server secret store, not repo/APK.

## Async job sequence
```mermaid
sequenceDiagram
  participant App
  participant API
  participant DB
  participant Worker
  participant Store as Object storage
  App->>API: POST asset job (variant, revision, idempotency key)
  API->>DB: authorize rights, deduplicate job
  API-->>App: 202 jobId
  API->>Worker: enqueue bounded request
  Worker->>Worker: generate / validate asset
  alt Success
    Worker->>Store: write immutable asset
    Worker->>DB: ready + manifest
    App->>API: GET job status
    API-->>App: ready + signed manifest
    App->>Store: download
    App->>App: checksum, atomic cache write
  else Failed or cancelled
    Worker->>DB: failure code / cancellation
    API-->>App: explicit error and fallback
  end
```
Idempotency key excludes personal data for shared catalog asset: merchant + variant + sourceRevision + pipelineVersion + rigVersion + previewKind. User-specific outputs not globally cached. Job retries only transient failures, bounded attempts, cancellation, dead-letter and cleanup. Never publish failed QA asset.

## Logical ERD
```mermaid
erDiagram
  PROFILE ||--o{ AVATAR : owns
  PROFILE ||--o{ WARDROBE_ITEM : owns
  PROFILE ||--o{ OUTFIT : saves
  PROFILE ||--o{ PREFERENCE : sets
  PROFILE ||--o{ CONSENT : grants
  MERCHANT ||--o{ PRODUCT : supplies
  PRODUCT ||--o{ VARIANT : contains
  VARIANT o|--o{ WARDROBE_ITEM : references
  VARIANT o|--o{ GARMENT_ASSET : source
  WARDROBE_ITEM o|--o{ GARMENT_ASSET : source
  OUTFIT ||--|{ OUTFIT_ITEM : contains
  WARDROBE_ITEM o|--o{ OUTFIT_ITEM : uses
  VARIANT o|--o{ OUTFIT_ITEM : uses
  OUTFIT ||--o{ OUTFIT_PLAN : schedules
  VARIANT ||--o{ INVENTORY_SNAPSHOT : tracks
  VARIANT ||--o{ ASSET_JOB : generates
  PROFILE ||--o{ TRYON_SESSION : initiates
  GARMENT_ASSET ||--o{ TRYON_SESSION : previews
```
Logical model includes local and future server data; not all tables replicated. OutfitItem exactly one owned item or catalog variant, validate DB/domain. GarmentAsset exactly one valid source or explicit bundled fixture reference; independent of personal profile for shared assets. InventorySnapshot tenant+SKU+revision+timestamp. Product/Variant immutable source identifiers; no live price claims for demo. Room migrations and FK checks; optional sync only explicit consent. Profile, avatar, wardrobe, preferences, consent, try-on, plan stay local unless specific opt-in. Outbox idempotent per event/revision; deletion tombstone propagation, conflict handling, retries and expiry.

## Personal agent runtime
```mermaid
flowchart TD
  REQUEST["User request / explicit occasion"] --> PARSE["Intent parser / rule baseline"]
  PARSE --> RET["Retrieve local wardrobe + explicit preferences"]
  RET --> FILTER["Slot, availability, budget, weather filters"]
  FILTER --> RANK["Deterministic relevance ranking"]
  RANK --> REASON["Reason codes / optional LLM phrasing"]
  REASON --> VALID["Validate existing IDs and constraints"]
  VALID --> SUG["Outfit candidates"]
  SUG -->|"user accepts"| SAVE["Save plan/outfit"]
  SUG -->|"user swaps/rejects"| PARSE
```
Never score appearance or compare bodies. No requirement to buy. LLM optional, constrained tools; only explicit confirmation saves. Agent doesn't access purchase API, arbitrary URL fetch or camera stream. Memory inspect/edit/delete. Weather manually selectable if location permission declined.

## Merchant integration sequence (P6)
```mermaid
sequenceDiagram
  participant Merchant
  participant API as Aina API
  participant App as Aina Android
  actor User
  Merchant->>API: Authorized SKU / asset / inventory
  API-->>Merchant: Short-lived product token
  User->>Merchant: Try on with Aina
  Merchant->>App: Verified App Link token
  App->>API: Resolve token
  API-->>App: Product review + permitted asset
  User->>App: Preview / save / close
  opt Eligible and explicitly consented analytics
    App->>API: Minimal event
    API->>API: Aggregate, threshold, tenant isolate
    API-->>Merchant: Aggregate report
  end
  User->>Merchant: Optional explicit external purchase
  Merchant->>API: Signed inventory event
```
No seller receives private wardrobe, face, body, pose or personal profile. No profile-targeted advertising to minors. Aggregate signals are not sales; validate demand estimate against authorized actual sales/returns. Inventory remains merchant system of record; don't auto-order or modify stock.
