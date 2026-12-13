# Searchable reference catalog — model/creator/product links
Research snapshot 2026-12-13. Links are for local agent verification, not evidence that any model was installed. Before integrating: visit upstream README, license and model card, pin a commit/tag and model revision, record license for code/weights/datasets/dependencies separately, test on intended hardware. No auto-download of paid or restricted services.

## Creator attribution and visual design
- R-CREATOR-01 **@shopbrynor (BRYNOR), TikTok**: https://www.tiktok.com/@shopbrynor/video/7644064664845946120 ; profile https://www.tiktok.com/@shopbrynor ; indexed reference https://shorti.kr/v/tiktok_7644064664845946120 . Founder confirmed this reference; indexed date 2026-05-26. Direct TikTok inaccessible in current research; indexed page verified. AI status unverified. Attribution only; not a live social mention, endorsement or license.
- Keywords: "faceless fashion mannequin charcoal full body clothing", "matte grey faceless 3D fashion mannequin indoor room", "faceless virtual influencer wardrobe change", "@shopbrynor mannequin outfit".
- Earlier conversation's secondary YouTube channel "오늘 OOTD": https://www.youtube.com/channel/UCbzRJ1QOrD1HsWXeuQnCW2g — unverified lead, not confirmed original. Do not rely on it.
- Meta official **Meet Muse** video: https://www.youtube.com/watch?v=iI7qazRvzJc ; Korean launch https://about.fb.com/ko/news/2026/12/meta-muse-launch-in-korea/ ; product inspiration only, no integration assumption.
- Google Doppl reference: https://blog.google/innovation-and-ai/models-and-research/google-labs/doppl/ ; discovery feed https://blog.google/innovation-and-ai/models-and-research/google-labs/discover-new-outfits-try-them-on-and-shop-from-doppls-new-discovery-feed/ . These are historical product announcements, check current status before making comparisons.

## Model register
| ID / role | Upstream and search terms | Output / constraints / action |
|---|---|---|
| M01 FASHN VTON v1.5 | https://github.com/fashn-AI/fashn-vton-1.5 ; https://huggingface.co/fashn-ai/fashn-vton-1.5 ; https://fashn.ai/research/vton-1-5 | 2D RGB still, person+garment, tops/bottoms/one-pieces. Apache-2.0 main model per upstream; audit FASHN Human Parser, DWPose, YOLOX, weights. P1 experiment, NOT mobile live rendering. |
| M02 DWPose | https://github.com/IDEA-Research/DWPose | pose inference dependency, not a render engine; license/weights audit |
| M03 FASHN Human Parser | https://github.com/fashn-AI/fashn-human-parser | segmentation dependency; inspect its separate license and model card |
| M04 GPT Image | https://platform.openai.com/docs/guides/image-generation | optional original clothed avatar concept/reference artwork; hosted, verify availability and terms; not GLB |
| M05 FLUX | https://github.com/black-forest-labs/flux ; https://bfl.ai/ | candidate reference generation; model variants have different license/usage terms; no generic commercial approval |
| M06 Kling AI | https://klingai.com/ | optional hosted image-to-video for short-form experiment; check consent, terms, pricing, availability; not live AR |
| M07 Google Veo | https://deepmind.google/models/veo/ | optional generated video; hosted, check access, terms; not 3D |
| M08 ElevenLabs | https://elevenlabs.io/docs/overview | optional Korean narration with licensed stock voice; no creator voice clone |
| M09 SewFormer | https://sewformer.github.io/ ; https://github.com/sail-sg/sewformer | reconstruct sewing pattern from clothed RGB; research only, license and generalization gates; not a mobile SDK |
| M10 GarmentCode | https://github.com/maria-korosteleva/GarmentCode | programmable sewing patterns and simulation-related tooling; research backend, inspect license and dependencies |
| M11 GarmentCodeData | https://igl.ethz.ch/projects/GarmentCodeData/ ; https://arxiv.org/abs/2405.17609 ; https://www.research-collection.ethz.ch/entities/researchdata/d9df8fe3-2add-49a2-bb58-21750ca7970c | synthetic garment research dataset with pattern, mesh, textile variations; dataset rights and upstream body model rights separate |
| M12 Inverse Garment Design with Visual Agents | https://arxiv.org/abs/2610.15582 | research on layered garment reconstruction, no verified production implementation; investigate code availability, do not promise |
| M13 MediaPipe Pose Landmarker | https://ai.google.dev/edge/mediapipe/solutions/vision/pose_landmarker/android ; https://github.com/google-ai-edge/mediapipe-samples/tree/main/examples/pose_landmarker/android | on-device pose tracking; use official Compose/CameraX example, not accurate body scan |
| M14 MediaPipe Face Landmarker | https://ai.google.dev/edge/mediapipe/solutions/vision/face_landmarker/android ; https://github.com/google-ai-edge/mediapipe-samples/tree/main/examples/face_landmarker/android | optional local face landmarks for chosen shade rendering; no identity/beauty inference |
| M15 LiteRT | https://ai.google.dev/edge/litert | Android inference runtime candidate, validate delegate support |
| M16 ONNX Runtime | https://onnxruntime.ai/docs/ | alternative inference runtime; benchmark supported models, not automatic diffusion deployment |
| M17 FFmpeg | https://ffmpeg.org/ | offline clip encoding/subtitles; audit build's licensing/codec distribution |

## Graphics and native Android source references
- Filament https://github.com/google/filament ; Android sample index https://github.com/google/filament/tree/main/android/samples ; documentation https://google.github.io/filament/dup/intro.html . Use sample matching version. Investigate filament-android, gltfio-android, filament-utils-android artifacts, ModelViewer, UiHelper, SwapChain, Choreographer; never guess API signatures.
- Khronos glTF https://www.khronos.org/gltf/ ; validator https://github.com/KhronosGroup/glTF-Validator ; inspect GLB with official validator.
- Android Sharesheet receive https://developer.android.com/training/sharing/receive ; App Links https://developer.android.com/training/app-links ; architecture https://developer.android.com/topic/architecture/recommendations ; offline-first https://developer.android.com/topic/architecture/data-layer/offline-first ; Room https://developer.android.com/training/data-storage/room ; CameraX https://developer.android.com/media/camera/camerax ; ARCore https://developers.google.com/ar ; Android photo picker https://developer.android.com/training/data-storage/shared/photopicker ; Perfetto https://perfetto.dev/ .
- Blender https://www.blender.org/ ; own procedural/original meshes only; use glTF export.
- Alternative Unity https://unity.com/ ; iOS ARKit https://developer.apple.com/augmented-reality/ and Metal https://developer.apple.com/metal/ ; not required in Android MVP.
- Competitive research leads (verify current product offerings): Perfect Corp https://www.perfectcorp.com/ ; Snap AR https://ar.snap.com/ ; CLO Virtual Fashion https://www.clo3d.com/ ; Google Shopping/Doppl above.
- Original external stores: https://www.musinsa.com/ ; https://www.zara.com/ ; https://www.uniqlo.com/ . No assumed APIs, affiliate partnership or permission to scrape.
- Engineering design references: https://frontend-fundamentals.com/ ; https://toss.tech/ . Favor declarative state, cohesive feature modules, small PRs and explicit errors.

## Source check record
Verified current public documentation for FASHN code/model card, SewFormer project and sail-sg repo, GarmentCode and ETH dataset, arXiv paper, MediaPipe official samples, Filament samples, Meta launch, Doppl announcements and indexed shopbrynor video. Other links are candidate official entry points; recheck before implementation. No assets or model weights downloaded and no model execution performed. For every source, agent records retrieved date, resolved upstream revision, allowed use, dependency constraints, benchmark and decision in experiments/README.md or an ADR. Do not mirror copyrighted content.
