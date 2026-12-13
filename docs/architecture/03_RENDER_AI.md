# Graphics, AI and digital garment architecture
## Technology separation — three different artifacts
```mermaid
flowchart TD
  IN["Authorized catalog image / synthetic garment"] --> RIGHTS{"Rights and source validated?"}
  RIGHTS -->|No| STOP["Manual entry / no asset generation"]
  RIGHTS -->|Yes| BRANCH{"Requested preview type"}
  BRANCH -->|Still| VTON["FASHN VTON + parser + DWPose"]
  VTON --> QA2["Image fidelity QA"]
  QA2 --> PNG["Generated 2D image"]
  BRANCH -->|3D| TEMPLATE["Original template / vendor GLB"]
  TEMPLATE --> UV["Mesh, UV, material, rig binding"]
  UV --> QA3["glTF validation + visual QA"]
  QA3 --> GLB["Versioned reusable GLB"]
  GLB --> GPU["Android Filament GPU"]
  GLB --> CLIP["Optional offline rendered clip"]
  PNG -.-> I2V["Optional Kling / Veo experiment"]
  I2V --> CLIP2["Generated video, not mesh"]
  GPU --> INTERACTIVE["Orbit / garment change / pose / AR"]
```
FASHN outputs pixels, not an avatar rig. GPT Image/FLUX optional concept art only. Kling/Veo optional asynchronous motion clip only. ElevenLabs or platform TTS optional licensed narration. E01 tests synthetic clothed faceless avatar support; E02 creates original rigged asset; E03 evaluates 2D-to-3D; E04 clip; E05 tracking/cosmetics. See implementation reference catalog for links including @shopbrynor. No vendor dependency implied.

## 3D garment research pipeline
```mermaid
flowchart LR
  P["Licensed front/back image + optional size chart"] --> CAT["Category / material metadata"]
  CAT --> T["Template selection"]
  T --> GEO["Approximate panels and mesh"]
  P --> TEX["Texture mapping / UV"]
  GEO --> RIG["Bind to common skeleton"]
  TEX --> RIG
  RIG --> VALID["Validate + compare against reference"]
  VALID --> MAN["GLB + manifest + provenance"]
  SEW["SewFormer research"] -.-> GEO
  GC["GarmentCode research"] -.-> GEO
  VENDOR["Vendor pattern + fabric properties"] -.-> GEO
  INVERSE["Inverse Garment Design research"] -.-> GEO
```
P0 authored full outfit GLB; P2 one template category; P3 independent rigged layers only after seam/clip validation; P6 vendor verified asset path. Personal avatar is optional neutral preset/customization; no body scoring or inferred personal measurements. User choice does not establish real-world fit. Precise cloth physics and size/fit validation are experimental, not promised.

## Rig and coordinate contract
glTF 2.0 right-handed, +Y up, meters. Engine defines source-to-world transform once; rig schema version and bind pose recorded. Names root, hips, spine, chest, neck, head, upperArm.L/R, lowerArm.L/R, hand.L/R, upperLeg.L/R, lowerLeg.L/R, foot.L/R; exporter may map to these via manifest. Verify joint indices and normalized weights, normals, UV, material textures, animation bounds, no external URI in bundled GLB. Fully clothed neutral base underlayer. Multiple independent garment meshes share rig only if bind pose and skin indices match. P0 two complete outfits avoid premature cloth solver. Collision: start baked drape and bounded layer checks; dynamic cloth optional after device budget gate. No bare-body reconstruction required.

## Mobile live frame pipeline
```mermaid
flowchart LR
  subgraph CAM["Camera thread / P3 only"]
    C["CameraX ImageProxy"] --> FRAME["bounded latest frame"]
  end
  subgraph INF["Inference executor"]
    FRAME --> LM["MediaPipe Pose / Face"]
    LM --> FILTER["confidence + smoothing"]
    FILTER --> SNAP["Atomic immutable snapshot"]
  end
  subgraph RENDER["Render thread — no network"]
    ASSET["Validated GLB + materials"] --> SCENE["Scene + skeleton"]
    SNAP --> RET["Retarget and align"]
    RET --> SCENE
    SCENE --> SKIN["Skinning / bounded collision"]
    SKIN --> COMPOSITE["Filament render / optional camera composition"]
    COMPOSITE --> DISPLAY["Surface / display"]
  end
  C -.->|"local camera texture"| COMPOSITE
  UI["Compose commands"] --> RENDER
```
Latest-only backpressure; close ImageProxy in finally; use monotonic timestamps, reject stale/out-of-order pose; no disk/network on frame loop. Pose coordinates are not accurate body dimensions. AR camera registration uses calibrated intrinsics/orientation/mirroring; depth and occlusion optional, must label limitations. Separate front camera cosmetics shader (selected shade + landmark mask) from full-body pose renderer. Pause camera when not visible. Tracking loss → freeze briefly then studio fallback; user can switch studio anytime.

## Timing design budget (targets, not measurements)
| Stage | Proposed budget / policy |
|---|---|
| UI frame submission | <= 3 ms CPU target |
| Retarget/scene update | <= 5 ms CPU target |
| GPU render | <= 22 ms GPU target |
| Slack | ~3 ms planning reserve |
| Frame cadence | 30 FPS, 33.3 ms interval; CPU/GPU may overlap; measure total p95 |
| Pose inference | asynchronous, latest only, target end-to-end tracking <=150 ms |
| Asset decode | outside render loop, cached switch <=500 ms target, cold bundled load <=3s |
| Thermal | 30 min sustained, reduce LOD/resolution, disable optional effects |
Use Perfetto and real arm64 midrange/flagship devices; don't infer performance from emulator. FPS and latency are separate metrics.
