# System context and deployment
## C4 L1 — ecosystem
```mermaid
flowchart LR
  U["User / device owner"] -->|"share link, wardrobe, outfit request"| A["Aina personal fashion companion"]
  A -->|"explicit product navigation"| S["Merchant storefront"]
  S -->|"Android Sharesheet / verified App Link"| A
  B["Authorized brand / merchant"] -->|"catalog, SKU, asset rights, stock"| A
  A -->|"consented aggregate signals only"| B
  A -.->|"optional authorized service request"| W["Weather provider"]
  A -.->|"optional hosted inference after approval"| M["Model provider"]
  A -.->|"future private invite only"| V["Meeting participant"]
```
Scope boundary: Aina owns personal wardrobe, recommendation, visualization and consent; merchant owns transaction, stock truth, product source and fulfillment. No implied partnership with Musinsa, Zara, Uniqlo, TikTok or Meta. No external account or camera required for local MVP.

## C4 L2 — logical containers
```mermaid
flowchart TB
  subgraph DEVICE["Android device — private local boundary"]
    direction TB
    APP["Compose application + navigation"]
    CORE["Domain: import, wardrobe, avatar, outfit, agent"]
    DB[("Room + DataStore")]
    CACHE[("Private media / GLB cache")]
    ENGINE["Filament scene + GPU"]
    TRACK["CameraX / MediaPipe optional"]
    APP --> CORE
    CORE --> DB
    CORE --> CACHE
    CORE --> ENGINE
    CACHE --> ENGINE
    TRACK -->|"latest pose snapshot"| ENGINE
  end
  subgraph CLOUD["Optional Aina backend — authenticated boundary"]
    API["Modular API: catalog / jobs / account / agent"]
    SQL[("PostgreSQL")]
    Q["Durable job queue"]
    WORK["Python asset worker: VTON / 3D template"]
    OBJ[("Object storage: immutable assets")]
    API --> SQL
    API --> Q
    Q --> WORK
    WORK --> OBJ
    WORK -->|"job result"| API
  end
  subgraph EXTERNAL["External trust boundary"]
    SHOP["Authorized merchant feeds / API"]
    SDK["Merchant plugin / seller portal"]
    OPT["Optional approved model / weather provider"]
  end
  CORE -.->|"HTTPS explicit request; never frame loop"| API
  OBJ -.->|"signed asset URL + checksum"| CACHE
  API -.-> SHOP
  SDK -.->|"signed product token / inventory webhook"| API
  API -.-> OPT
```
Solid arrows = local/container runtime; dashed = optional remote integrations, unavailable in initial fixture mode. Camera images and private wardrobe stay on device by default; shared catalog assets have no personal identifiers. Personal data sync requires separate explicit consent, retention and deletion plan. Seller sees aggregate eligible signals, never raw camera/profile.

## Deployment increments
```mermaid
flowchart LR
  subgraph P0["P0–P1 developer / phone"]
    APK["Debug APK"] --> LOCAL["Room + bundled GLB + fixture JSON"]
    LAB["Local developer GPU lab"] --> REPORT["Experiment report"]
  end
  subgraph P2["P2–P3 controlled pilot"]
    PHONE["Android app"] --> TLS["HTTPS gateway"]
    TLS --> API["API container"]
    API --> PG["Postgres"]
    API --> Q["Queue"]
    Q --> GPU["Optional worker host"]
    GPU --> S3["Asset storage"]
    S3 --> PHONE
  end
  subgraph P6["P6 partner rollout"]
    PARTNER["Merchant"] --> SIGNED["Signed webhooks / SDK"]
    SIGNED --> TLS
  end
```
P0–P1 no remote runtime dependency. Local GPU lab independent, not embedded in APK. Pilot uses modular API before microservices; separate worker process for GPU isolation. Production hosting, secrets, authentication, backup/restore, deployment rollback and cost decisions require evidence and approval. Never place model credentials inside APK.
