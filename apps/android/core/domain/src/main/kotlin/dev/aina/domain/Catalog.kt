package dev.aina.domain

import java.net.URI
import kotlinx.coroutines.flow.Flow

data class Shirt(
    val id: String,
    val url: String,
    val title: String,
    val color: String,
    val variant: String,
    val asset: String,
    val priceKrw: Long,
    val sizeTable: String = "",
)

sealed interface Import {
    data class Review(val shirt: Shirt) : Import
    data object Invalid : Import
    data object Unsupported : Import
}

internal val sharedLinkPattern = Regex("""(?i)(?<![\w+.-])[a-z][a-z\d+.-]*://[^\s<>]+""")
private val tracking = setOf("utm_source", "utm_medium", "utm_campaign", "utm_content", "utm_term", "gclid", "fbclid")

fun normalize(input: String?): String? {
    if (input == null || input.length > 4096) return null
    val token = sharedLinkPattern.findAll(input).singleOrNull()?.value ?: return null
    val uri = runCatching { URI(token) }.getOrNull() ?: return null
    if (!uri.scheme.equals("https", true) || uri.userInfo != null || uri.host == null ||
        uri.port !in listOf(-1, 443) || uri.rawAuthority.endsWith(":")) return null
    val query = uri.rawQuery.orEmpty().split('&')
        .filter { it.isNotEmpty() && it.substringBefore('=').lowercase() !in tracking }
        .joinToString("&")
    return "https://${uri.host.lowercase()}${uri.rawPath}" + if (query.isEmpty()) "" else "?$query"
}

// Preserve existing sample keys. A color preview is never a retailer's variant.
data class Look(val shirt: Shirt, val shade: Shade? = null) {
    val key = if (shade == null) shirt.variant else "color-v1:${shirt.variant}:${shade.name}"
}

class Catalog(val shirts: List<Shirt>) {
    fun restoreLook(key: String?): Look? {
        if (key == null) return null
        shirts.find { it.variant == key }?.let { return Look(it) }
        val parts = key.split(':')
        if (parts.size != 3 || parts.first() != "color-v1") return null
        val shirt = shirts.find { it.variant == parts[1] } ?: return null
        val shade = Shade.entries.find { it.name == parts[2] } ?: return null
        return Look(shirt, shade)
    }

    fun review(input: String?): Import {
        val url = normalize(input) ?: return Import.Invalid
        val shirt = shirts.firstOrNull { url == it.url || url == "${it.url}?variant=${it.variant}" }
        return if (shirt == null) Import.Unsupported else Import.Review(shirt)
    }
}

interface Wardrobe {
    val pieces: Flow<List<Piece>>
    suspend fun put(piece: Piece)
    suspend fun deletePiece(id: String)
    val savedVariants: Flow<List<String>>
    suspend fun save(shirt: Shirt, shade: Shade? = null)
    suspend fun remove(variant: String)
    suspend fun clear()
}
