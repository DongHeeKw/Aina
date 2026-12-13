# UI behavior, visual brief and QA
Design intent: natural creator-like clothed avatar in a quiet home-like studio, neutral camera and realistic cloth, modern mobile consumer app. Off-white background, charcoal/graphite avatar, muted accent, single primary action, not a grid demo. No need to copy creator identity or copyrighted frames. Use 360-degree 3D viewer with coherent lighting. Do not expose undressed avatars, body comparisons, appearance grades or manipulative shopping.

## UI state and interaction details
Home: Aina logo/name, tomorrow plan (if none, Plan tomorrow), recent saved outfits, owned wardrobe shortcut and import action. Onboarding optional generic avatar; skip camera/account, choose explicit styles/colors if desired. No fake weather, use manual weather if no consent. Bottom nav Home / Wardrobe / Studio / Settings; add Discover only after functional. Share review screen from system intent: source status demo/partner, product image if licensed, title, variants/price/time, action Preview / Save / Cancel. Unsupported shows manual entry. Studio: upper toolbar back/reset, 3D viewport dominant, bottom garment picker with thumbnails/slots; loading progress, retry, label "Approximate 3D" or "Generated image"; save outfit and view product link only when meaningful. Gesture orbit and pinch, accessible rotate buttons; camera permission only on AR mode. Wardrobe: tabs owned/wishlist, grid/search/category, add photo or manual fields; edit/delete, duplicate confirmation, outfit builder. Stylist: chat-like request plus structured outfit cards, reason tags (occasion/weather/color preferences/owned reuse), swap/accept, no purchase required. Tomorrow: date/time zone, occasion, weather optional, outfit and reminder toggle off by default. Discover: explicit start, pause/mute/hide, disclosed sponsorship, optional external link. Cosmetics: optional camera, user-selected shade swatch, lighting disclaimer, camera off/delete, no beauty scoring. Settings: privacy, cache, export/delete, opt-ins, accessibility.

## Visual reference manifest
Prior conversation used image-search groups rather than accessible original files. Preserve their concepts below; no claim that binaries were recovered. Source links in 01_REFERENCE_CATALOG. Create original visual mockups or app screenshots with rights metadata; do not treat them as working software.
| ID | Search/creation brief |
|---|---|
| V01 | matte graphite featureless clothed mannequin in modern apartment, full-body natural standing pose, neutral white wall and soft light |
| V02 | original casual shirt flat-lay front/back on neutral surface; fabric detail and garment-only thumbnail |
| V03 | realistic 3D garment wireframe, UV texture and sewing pattern as developer illustration |
| V04 | Android product share review with title, variant, provenance and preview button |
| V05 | Android studio with real 3D viewport, bottom garment picker, orbit/reset |
| V06 | Digital wardrobe grid of original tops/bottoms, filter chips and add item |
| V07 | Tomorrow outfit and stylist recommendations, three distinct clothing combinations on same avatar |
| V08 | Portrait short-form showroom clip with pause and product card, clear label |
| V09 | Optional makeup shade palette with neutral camera lighting indicator |
| V10 | Seller dashboard aggregate interest vs stock with timestamps and sample data label |
| V11 | Future virtual showroom/meeting with opt-in avatar and leave control |
Use original neutral fictional avatars, no celebrity likeness or personal photos; no implication of creator endorsement. For app screenshots: app SHA, device, screen ID, synthetic fixture IDs, capture date. Keep refs/visuals separate from actual captures. If prior originals become available, commit exact originals only if rights clear; no silent substitution.

## QA matrix
Q01 share input plain/mixed/multiple invalid; Q02 no fixture network; Q03 idempotent import and cancel; Q04 persistence/offline; Q05 rotation genuinely changes 3D view, not static image; Q06 second garment switches mesh/material; Q07 visual checks garment pattern, color, boundaries/clipping in supported poses; Q08 no unsupported button; Q09 TalkBack semantics and font scale; Q10 dark/light contrast and reduced motion; Q11 app rotation/background/resume and surface destruction; Q12 memory/thermal benchmark physical phone; Q13 camera permission denial and fallback; Q14 malicious URLs, file size, corrupted GLB; Q15 deletion and consent revocation; Q16 partner tenant isolation; Q17 sponsored content disclosure; Q18 no individual marketing profiles for minors; Q19 wardrobe suggestion has useful existing-item alternatives; Q20 price/stock freshness and unknown states; Q21 no unauthorized image/model reuse.
Each test record fixture, steps, expected, observed, evidence, build SHA, environment. No pass from mock alone. 
