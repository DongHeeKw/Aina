# UX and visual specification

## Design direction
Aina is a restrained personal studio, warm off-white surface and graphite mannequin, muted accent, clear type; mobile portrait, single task per screen. No crowded desktop dashboard, body comparison, appearance score or unimplemented active button. Avatar fully clothed, matte charcoal featureless head, no face reproduction required. Generic avatar is sufficient; optional customization is user-controlled.

| Screen | Layout / actions / empty state |
|---|---|
| Home | Tomorrow outfit card; recent saved outfits; wardrobe shortcuts; no endless feed by default |
| Share review | merchant, thumbnail if rights clear, title, price freshness, variant, preview/save/cancel; unsupported shows manual entry |
| Studio | large real 3D viewport, orbit/zoom/reset, garment picker bottom sheet, preview provenance; loading/error/retry |
| Wardrobe | category chips, grid, search, photo picker/manual add, item details/edit/delete; empty guides add |
| Stylist | text intent, three outfit cards with owned items and reason, save/modify; alternative without purchase |
| Tomorrow | date/occasion, optional weather, selected outfit, optional reminder |
| Discover | vertical preview cards, explicit pause/mute/hide, product details, sponsored labels and no automatic purchases |
| Showroom | avatar, curated products, controlled narration, inspect item |
| Cosmetics | camera opt-in, shade palette, lighting warning, no grading |
| Settings | consent, local mode, data export/delete, accessibility, notification controls |
| Partner portal (later) | aggregate SKU interest/stock/returns, freshness, permissions; not part of Android P0 |
| Virtual meeting (later) | private invite, leave/block/report; no public contact discovery for minors |

## Navigation
Bottom tabs Home / Wardrobe / Studio / Discover / Settings; hide Discover until functional. Stylist accessible from Home/wardrobe; inbound share opens review, back returns to prior state. Studio fullscreen with accessible controls. System Sharesheet and verified App Links for later merchant SDK.

## Text wireframe
```text
HOME                  SHARE REVIEW          STUDIO
Aina                  Product preview       ← Studio     Reset
Tomorrow              [licensed photo]      [actual 3D surface]
[Saved outfit]        Merchant / title      [fully clothed avatar]
[Plan outfit]         Price / freshness     Approximate preview
Your wardrobe         [Variant picker]      [Top] [Bottom] [Shoes]
[Add] [Browse]        [Preview] [Save]      [Save outfit]
Home Wardrobe Studio  [Cancel]              [Close picker]
```
## Reference assets
Original discussion images were search/display references rather than confirmed repository-ready local files; do not download or commit them without license and provenance verification. Prior generated image originals not located during this handoff. Source reference manifest in assets/README.md. New implementation screenshots must be generated from working app, stored with build SHA and synthetic data. Use an original clothed faceless mannequin GLB and sample clothes, no user photos. Visual fidelity acceptance: camera orbit changes perspective, cloth texture remains stable, no clipping visible in reference poses, errors clearly shown.
