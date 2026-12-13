# Android software architecture
## C4 L3 — components and compile-time dependency direction
```mermaid
flowchart TD
  APP[":app — composition root"]
  UI["feature packages: home / import / wardrobe / studio / stylist"]
  DS["core:designsystem (later extraction)"]
  DOMAIN[":core:domain — pure Kotlin model, use cases, ports"]
  DATA[":core:data — repositories, Room, fixture, cache"]
  RENDER[":engine:rendering — Filament adapter"]
  TRACK[":engine:tracking — CameraX/MediaPipe (P3)"]
  NATIVE["engines/native C++ (only if measured)"]
  NET["core:network (P2 extraction)"]
  APP --> UI
  APP --> DATA
  APP --> RENDER
  APP -.-> TRACK
  UI --> DOMAIN
  UI --> DS
  DATA --> DOMAIN
  DATA -.-> NET
  RENDER --> DOMAIN
  TRACK --> DOMAIN
  RENDER -.-> NATIVE
```
Arrows = module depends on target, not data flow. Initial Gradle modules exactly :app, :core:domain, :core:data, :engine:rendering. Feature packages inside :app until boundaries justify separate Gradle modules. Domain has no Android, Filament, Room, network, or feature dependencies. App wires ports by constructor. No cross-feature DAO calls. Render surface ownership stays Android adapter; pure domain exposes typed asset/outfit/pose descriptors, not Android Surface or Filament entities. UI never issues GPU commands directly. Optional tracking adapter publishes pose via domain port; composition root bridges it to rendering.

## Runtime data flow and UDF
```mermaid
flowchart LR
  INTENT["ACTION_SEND / paste / UI event"] --> REDUCER["ViewModel reducer"]
  REDUCER --> UC["Use case"]
  UC --> PORT["Repository port"]
  PORT --> REPO["Repository adapter"]
  REPO --> ROOM[("Room")]
  REPO --> CACHE[("Asset cache")]
  ROOM -->|"Flow"| REDUCER
  CACHE -->|"verified asset handle"| REDUCER
  REDUCER -->|"immutable UiState"| COMPOSE["Compose"]
  COMPOSE -->|"user action"| REDUCER
  REDUCER -->|"studio command"| HOST["Android renderer host"]
  HOST -->|"render thread command"| GPU["Filament"]
  GPU -->|"status/error"| HOST
  HOST -->|"event"| REDUCER
```
Use lifecycle-aware state collection; distinguish saved durable state, navigation recovery, ephemeral GPU state. Render thread state never stored as DB entity.

## Share-to-outfit sequence (P0 acceptance)
```mermaid
sequenceDiagram
  actor User
  participant Store as Store/browser
  participant App as Aina Activity
  participant VM as Import ViewModel
  participant Catalog as CatalogPort
  participant DB as Room repository
  participant Studio as Studio host
  participant GPU as Filament
  User->>Store: Share HTTPS link
  Store->>App: ACTION_SEND text/plain
  App->>VM: Validated input
  VM->>Catalog: lookup(normalizedUrl)
  Catalog-->>VM: DEMO review / unsupported / error
  VM-->>User: Review card
  alt Cancel
    User->>VM: Cancel
    VM-->>User: Return without save
  else Preview
    User->>VM: Preview supported variant
    VM->>Studio: Asset ID + preview kind
    Studio->>GPU: Load verified bundled GLB
    GPU-->>User: Real 3D orbit and garment switch
    User->>VM: Save outfit
    VM->>DB: Transaction save
    DB-->>VM: Persisted outfit ID
    Note over App,DB: After process death or airplane mode
    App->>DB: Restore outfit and asset reference
    App->>Studio: Restore cached or bundled GLB
  end
```

## Screen graph
```mermaid
flowchart LR
  SHARE["Share / paste"] --> REVIEW["Import review"]
  REVIEW --> STUDIO["Studio"]
  REVIEW --> WARD["Wardrobe / wishlist"]
  HOME["Home"] --> WARD
  HOME --> STUDIO
  HOME --> STYLE["Stylist (P1)"]
  WARD --> DETAIL["Item detail / edit"]
  DETAIL --> STUDIO
  STYLE --> PLAN["Tomorrow plan"]
  STYLE --> STUDIO
  STUDIO --> SAVE["Saved outfit"]
  HOME -.-> DISC["Discover / showroom (P5)"]
  DISC -.-> REVIEW
  STUDIO -.-> AR["AR mode (P3)"]
  HOME -.-> COLOR["Cosmetics (P4)"]
  HOME --> SETTINGS["Privacy / export / settings"]
```
Do not expose future nodes until functional. Studio can start without camera, network or account.

## Renderer lifecycle
```mermaid
stateDiagram-v2
  [*] --> Detached
  Detached --> Attached: surface available
  Attached --> Loading: valid asset request
  Loading --> Ready: resources uploaded
  Loading --> Error: decode or GPU failure
  Ready --> Loading: garment replacement
  Ready --> Paused: activity background
  Paused --> Ready: resume with surface
  Error --> Loading: explicit retry
  Attached --> Detached: surface lost
  Loading --> Detached: surface lost or cancel
  Ready --> Detached: surface lost
  Paused --> Detached: surface lost
  Error --> Detached: surface lost
  Detached --> Released: final dispose
  Released --> [*]
```
On detach stop frame callback and destroy surface-bound resources safely. On final release destroy asset loaders, GPU entities and Engine in documented upstream order. Asset generation counter discards stale callbacks. Handle orientation, process death, repeated attach/release, low memory. Actual implementation follows pinned Filament sample, not guessed APIs.
