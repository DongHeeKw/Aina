# Decision log and discussion summary

Public-safe paraphrase of product discussion, not verbatim personal chat. No names, personal measurements or private content.

- D01 Inspiration: faceless charcoal fashion video, referenced as @shopbrynor. Whether AI-generated is unverified; it is a visual direction, not proof of technology. Do not reuse media without rights.
- D02 Vision: personalized fashion distribution, reduce buyer/seller friction. Persistent digital wardrobe, personal stylist, virtual showroom and opt-in short-form shopping.
- D03 Muse-inspired persistent memory: explicit style preferences and owned items; no assumption of affiliation or replication of another service.
- D04 Android-first: realtime on-device graphics; offline viewer; server async jobs only. Distinguish 2D VTON, 3D approximate, and true AR.
- D05 User shares product link from any supported merchant, e.g. Musinsa; start fixture, later authorized adapters, then merchant SDK and verified links.
- D06 Digital wardrobe: photo/manual import, item CRUD, outfits, tomorrow suggestion, optional weather/reminders.
- D07 Personal showroom/shorts: voluntary content, transparency, user control; no individualized ads for minors.
- D08 Color and cosmetics: user-selected palette and preview under calibrated lighting where possible, not assessment of attractiveness.
- D09 Seller inventory: aggregate try-on signal, SKU mapping, authorized availability and sales/returns; hypotheses require validation, no raw profile access.
- D10 Virtual meeting/space as later research, privacy/safety by design.
- D11 Initial product name Aina (mirror reference); trademark/brand clearance not completed.
- D12 Architecture choices proposed: Kotlin/Compose, Filament, Room, WorkManager, optional native C++, modular backend and glTF. Versions and performance not verified by builds.
- D13 Model licensing: Filament Apache-2.0; FASHN VTON code lists Apache-2.0; audit weights, dependencies, training/asset rights and commercial obligations individually. Research projects are not production guarantees.
- D14 Public repo: no secrets or raw user data; software license for Aina not yet selected. Do not infer open-source license from public visibility.
- D15 Prior image originals were not available; no claim of uploading them. Keep references and provenance manifest, capture new app screenshots after working UI.

## Primary engineering references
- Android receiving shared data: https://developer.android.com/training/sharing/receive
- Android architecture: https://developer.android.com/topic/architecture/recommendations
- Offline-first: https://developer.android.com/topic/architecture/data-layer/offline-first
- Room: https://developer.android.com/training/data-storage/room
- CameraX: https://developer.android.com/media/camera/camerax
- Filament: https://github.com/google/filament
- glTF: https://www.khronos.org/gltf/
- MediaPipe Pose Landmarker: https://ai.google.dev/edge/mediapipe/solutions/vision/pose_landmarker/android
- ARCore: https://developers.google.com/ar
- FASHN VTON: https://github.com/fashn-AI/fashn-vton-1-5
- SewFormer (research candidate): https://sewformer.github.io/
- GarmentCode (research candidate): https://github.com/maria-korosteleva/GarmentCode
- Frontend design principles: https://frontend-fundamentals.com/
