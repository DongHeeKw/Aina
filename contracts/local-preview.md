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
