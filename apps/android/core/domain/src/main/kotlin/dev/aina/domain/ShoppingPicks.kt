package dev.aina.domain

import kotlin.math.abs

enum class Palette { TONAL, CONTRAST }

data class ShoppingPick(
    val product: Piece,
    val companion: Piece,
    val paletteMatch: Boolean,
    val combinations: Int,
)

private fun Category.pairsWith(other: Category): Boolean {
    if (this == other) return false
    return !(this == Category.ONE_PIECE && (other == Category.TOP || other == Category.BOTTOM) ||
        other == Category.ONE_PIECE && (this == Category.TOP || this == Category.BOTTOM))
}

private fun Shade.brightness(): Int =
    ((rgb shr 16) * 299 + (rgb shr 8 and 255) * 587 + (rgb and 255) * 114) / 1000

/** Rank only supplied products. A missing color never justifies a color-based explanation. */
fun shoppingPicks(pieces: List<Piece>, colors: Map<String, Shade>, palette: Palette): List<ShoppingPick> {
    val (owned, products) = pieces.partition { it.owned }
    fun Piece.shade() = colors[color.trim().lowercase()]
    fun rank(product: Piece, other: Piece): Int {
        val a = product.shade() ?: return 0
        val b = other.shade() ?: return 0
        val difference = abs(a.brightness() - b.brightness())
        return when (palette) {
            Palette.TONAL -> if (difference <= 45) 100 - difference else 0
            Palette.CONTRAST -> if (difference >= 85) difference else 0
        }
    }
    return products.mapNotNull { product ->
        val options = owned.filter { it.category.pairsWith(product.category) && !it.duplicates(product) }
        val match = options.minWithOrNull(compareByDescending<Piece> { rank(product, it) }
            .thenByDescending { it.thumbnail != null }.thenBy { it.id }) ?: return@mapNotNull null
        ShoppingPick(product, match, rank(product, match) > 0, options.size)
    }.sortedWith(compareByDescending<ShoppingPick> { it.paletteMatch }
        .thenByDescending { it.combinations }.thenByDescending { rank(it.product, it.companion) }
        .thenBy { it.product.id })
}
