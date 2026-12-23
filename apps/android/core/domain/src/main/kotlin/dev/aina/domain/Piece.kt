package dev.aina.domain

import java.util.UUID

enum class Category { TOP, BOTTOM, OUTER, ONE_PIECE, SHOES, ACCESSORY }

data class Piece(
    val id: String,
    val title: String,
    val category: Category,
    val color: String,
    val owned: Boolean,
    val link: String?,
    val thumbnail: ByteArray?,
    val measurement: FlatSize? = null,
    val sizeTable: String = "",
) {
    init {
        require(title.isNotBlank() && title.length <= 80 && color.length <= 40)
        require(link == null || normalize(link) == link)
        require(thumbnail == null || thumbnail.size in 1..131072)
        require(measurement == null || owned && category.hasMeasurements)
        require(sizeTable.isEmpty() || !owned && parseSizes(sizeTable, category).isNotEmpty())
    }

    fun matches(query: String, ownership: Boolean?) =
        (ownership == null || owned == ownership) &&
            listOfNotNull(title, color, link).any { it.contains(query.trim(), ignoreCase = true) }

    fun duplicates(other: Piece) = id != other.id &&
        (link != null && link == other.link ||
            title.equals(other.title, true) && category == other.category && color.equals(other.color, true))

    companion object {
        fun create(
            title: String, category: Category, color: String, owned: Boolean, url: String,
            id: String = UUID.randomUUID().toString(), thumbnail: ByteArray? = null,
        ): Piece {
            val link = if (url.isBlank()) null else {
                require(url.trim().none { it.isWhitespace() } && url.trim().startsWith("https://", true))
                requireNotNull(normalize(url.trim()))
            }
            return Piece(id, title.trim(), category, color.trim(), owned, link, thumbnail)
        }
    }
}
