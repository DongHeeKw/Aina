# Model and asset lab — reproducible experiments
Goal: answer whether reference-like natural clothed mannequin output can be produced, and whether a separate reusable GLB can be rendered smoothly on Android. Do not confuse tests. Run lab on developer machine with isolated environment; never commit weights, photos, GPU outputs containing personal info, or unlicensed inputs.

## E01 FASHN baseline (P1, may be parallel with A00–A07)
Official upstream README checked 2026-12-13. Requires compatible Python/PyTorch/CUDA; record python --version, OS, GPU, driver and available VRAM, upstream SHA, weights checksum, dependencies and license. Approx 2 GB weights per README plus parser download at first use; runtime VRAM not implied by file size. Use a synthetic fully clothed faceless mannequin reference and rights-cleared product flat-lay or official example only if example rights allow local testing. No real-person images required. Clone outside product repository.

```bash
mkdir -p ~/aina-lab
cd ~/aina-lab
git clone https://github.com/fashn-AI/fashn-vton-1.5.git
cd fashn-vton-1.5
git rev-parse HEAD
python -m venv .venv
source .venv/bin/activate
python -m pip install -e .
# Review upstream licenses and network/storage cost before downloading.
python scripts/download_weights.py --weights-dir ./weights
python examples/basic_inference.py --help
python examples/basic_inference.py --weights-dir ./weights \
  --person-image examples/data/model.webp \
  --garment-image examples/data/garment.webp --category tops
```
Commands follow upstream README; inspect current script for output path/options; examples not automatically cleared for commercial reuse. CPU-only fallback per upstream: replace onnxruntime-gpu with onnxruntime if appropriate; diffusion inference may be very slow. No hidden paid endpoints. Python adapter contract:
```python
from fashn_vton import TryOnPipeline
from PIL import Image
pipe = TryOnPipeline(weights_dir="./weights")
result = pipe(person_image=Image.open("avatar.png").convert("RGB"),
              garment_image=Image.open("garment.png").convert("RGB"),
              category="tops")
result.images[0].save("preview.png")
```
Inputs must be valid opaque images with bounded dimensions/size. Categories tops, bottoms, one-pieces; unsupported layer combos rejected. Seed optional only if upstream supports it; record exact call and params. Synthetic matrix: 3 tops (solid, stripe, collar), 2 bottoms, 1 one-piece; frontal neutral and side pose if available; baseline vs input normalized crop. At least 12 attempts, keep failed cases. Check whether parser fails on featureless avatar; inspect pose and mask diagnostics where upstream allows. If failure, try original synthetic clothed avatar with neutral lighting and visible joints, not a proprietary creator likeness. Do not assume model supports mannequin. Score garment color/pattern fidelity, silhouette stability across edits, visible boundary artifacts, incorrect logos, background consistency, latency, peak memory, failures. This is product fidelity, not grading bodies. Review by human with permission; label generated results illustrative. If high failure, do not chain more diffusion models blindly; use licensed template render as default.

## E02 Original 3D asset and rig (P0)
Use Blender or programmatically authored meshes with clear original provenance. Make a clothed charcoal featureless mannequin in neutral pose with matte PBR material, no identifiable face. Base mesh with a modest neutral underlayer, separate top mesh (two sample tops) and bottom; all assets visually distinct. Use consistent rig and named bones root/hips/spine/chest/neck/head, upper/lower arms L/R, hands, upper/lower legs, feet. Document orientation glTF Y-up, meters, right-handed, local transforms, joint names and bind pose, version aina-rig-v1. Each garment skinned to identical rig; export GLB with embedded textures. For P0 one combined avatar+garment GLB per outfit is acceptable if switching is real asset replacement; later optimize independent garment meshes. Do not use 2D planes or boxes as success evidence. Neutral stationary camera and soft room-like environment; no copyrighted photo backgrounds. Validate with glTF validator: no errors; report warnings. Inspect Blender front/side/back, normal directions, UVs, material, bone weights sum, skin binding, clipping in neutral and mild idle motion. Commit small original fixture with author/license/provenance/checksum only. If no rigged asset available, use an original static mesh only as explicitly incomplete viewer spike; do not mark garment motion done.

## E03 2D catalog → approximate 3D (P2 research)
Separate from E01. Define template types T-shirt, shirt, straight trousers, skirt; initial category one T-shirt. For approved front/back flat images + listed dimensions, choose template, map texture with UVs, use default physical properties labeled inferred, preserve graphic placement where possible; unknown back marked unknown. Generate GLB and metadata (mesh rig version, template version, source revision, dimensions source, confidence flags). Compare known synthetic garment rendered against known source front/back and measured geometry. Research SewFormer → panel curves/stitches → GarmentCode template/simulation → mesh → rig binding → texture as optional offline pipeline. Papers may require specific datasets/body models or GPU. Do not market accurate fit absent vendor patterns, textile properties and validation. Test actual vendor-pattern garment separately when licensed. If single image cannot reconstruct backside, offer still image or clearly approximate preview; never invent verified dimensions.

## E04 Short-form lab (P2)
First render offline 6–10 s original camera orbit and garment changes from GLB, encode with licensed FFmpeg build. Korean narration via local platform TTS or licensed stock voice, subtitles from original text, no creator voice/style impersonation. Later optional Kling/Veo image-to-video for comparison if authorized; check frame-to-frame garment fidelity, stable silhouette, duration, cost and output rights. Output is a clip, not interactive scene. Do not use generated preview to guarantee real product fit. No paid API in default build.

## E05 pose/AR and cosmetics (P2)
Start MediaPipe official pose sample; log model latency and tracking loss on physical device using synthetic/consented test data, keep inference off render thread. Add skeletal retargeting with calibration and confidence threshold; lost tracking freezes/returns to studio, no inferred measurements. Camera compositing separate experiment with intrinsics, camera orientation, mirrored preview, occlusion masks and depth optional; ARCore capability check. Face landmark sample for selected cosmetic shade only; test lighting and device camera differences with neutral color targets, no face grading. Raw camera local and ephemeral.

## Experiment report template
id, date, author, upstream URL/revision, model weights SHA, licenses/rights, hardware, dependency lock, fixture IDs, commands, expected vs observed, timings/VRAM, failures, screenshots rights, output path, decision GO/NO-GO/BLOCKED, follow-up. Never mark benchmark as passed without actual logs. Keep private media outside Git; public results only synthetic, licensed or aggregate.
