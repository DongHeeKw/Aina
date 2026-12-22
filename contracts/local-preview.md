# Local clothing previews

## Shopping shares v1

For a single HTTPS product URL from a supported Naver Smart Store or Brand
Store host, display the store slug and numeric product ID. Accept the Android
share subject or a single adjacent line of text as an editable title.
Treat this as sender-supplied text. Remove known campaign parameters and
preserve product options. A URL alone supplies no name, price, stock or image.
Never fetch the page, resolve a short link or imply that the seller is verified.
Keep the manual link flow for other hosts. A saved URL is part of a wardrobe
export, so the user must review it before saving.

## Photo overlay v1

One wardrobe thumbnail provides a foreground image. A second selection via the
system photo picker provides the temporary background. The second selection
belongs to a single preview. Do not store its URI, pixels or pose in the
wardrobe, state restoration, cache files or export. Both images stay local.
The reviewer places and scales the item manually. The overlay makes no claims
about identity, measurements, actual fit, fabric drape or 3D reconstruction.

### Title selection for shopping shares

Use a non-generic share subject if available. Otherwise inspect the text
before and after the single product URL. Ignore known app labels, empty
lines, web addresses and control characters. Accept one distinct candidate
of up to 80 characters. If two lines disagree, leave the editable title
empty. Never derive a title from the seller slug, product number or query.

## MUSINSA shares and local perspective adjustment

Recognize HTTPS product paths on musinsa.com, www.musinsa.com and
m.musinsa.com with one positive numeric ID. Accept /products/ID and the
older /app/goods/ID. Keep the selected options, strip known campaign
fields and show the canonical www.musinsa.com/products/ID link for review.
A direct link identifies the marketplace and product number only. A generic
marketplace label or browser suffix carries no item information. A sender
may supply a title. Preserve the editable product and color wording.
Do not follow redirects, fetch images or claim a verified catalog connection.

For an isolated clothing layer trim transparent padding. Allow the user
to align four corners manually on a temporary photo. Keep corners in
clockwise screen order and reject collapsed, folded or nonfinite shapes.
Map only the clothing image. The original photo and wardrobe thumbnail
stay unchanged. Reset clears adjustments and comparison hides all guides.
The result is a flat perspective preview with no sizing or fit inference.

On a new recognized shopping share, preselect a category only if the
sender's title yields one unambiguous local suggestion. With no such
evidence, require the user to choose. A later title or photo edit must not
replace a manual selection. Always preserve an existing wardrobe category.
The user reviews the selection and explicitly saves the item.

For a newly picked garment, keep a bounded image in memory while its editor
is open. Limit the long edge to 1280 pixels. Use the thumbnail for the
foreground mask and take garment colors and pattern detail from the larger
image. Do not enlarge low-resolution originals. Remove the temporary
garment image when replacing or removing the selection or leaving the
editor. Never include it in saved state, local storage or exports. The
wardrobe continues to save only a JPEG thumbnail up to 320 pixels and
128 KiB. Reopened items can use that thumbnail or a fresh selection.

A garment material such as denim cannot establish a category by itself.
Use the garment noun for denim shirts, jackets or trousers. Recognize
Korean baseball-cap and hooded zip-up names, while keeping a half-zip knit
distinct from outerwear. Leave model-only and mixed-category titles open
for manual selection. Never infer category from a merchant or product ID.

Treat cardigans as outerwear for new suggestions, consistent with MUSINSA's
outerwear grouping. The user can classify them differently. Do not migrate
saved categories. Recognize a named Korean tote bag across spacing variants.
The single syllable 백 is insufficient on its own.
