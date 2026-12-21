package dev.aina.domain

import java.net.URI

/** Sender text and URL metadata only. No requests to the merchant. */
data class ShoppingShare(val url: String, val store: String, val productId: String, val title: String)

private val hosts = setOf("smartstore.naver.com", "m.smartstore.naver.com", "brand.naver.com", "m.brand.naver.com")
private val product = Regex("/([A-Za-z0-9_-]{1,80})/products/([0-9]{1,20})/?")
private val attribution = setOf("napm", "site_preference", "nt_source", "nt_medium", "nt_detail", "nt_keyword")

fun shoppingShare(text: String?, subject: String? = null): ShoppingShare? {
    val normalized = normalize(text) ?: return null
    val uri = URI(normalized)
    if (uri.host !in hosts) return null
    val match = product.matchEntire(uri.rawPath) ?: return null
    val options = uri.rawQuery.orEmpty().split('&')
        .filter { it.isNotEmpty() && it.substringBefore('=').lowercase() !in attribution }
        .joinToString("&")
    val url = normalized.substringBefore('?') + if (options.isEmpty()) "" else "?$options"
    val adjacent = text.orEmpty().take(text.orEmpty().indexOf("https://", ignoreCase = true).coerceAtLeast(0)).trim()
    val title = listOfNotNull(subject?.take(256), adjacent).asSequence()
        .map { it.trim().removePrefix("[네이버쇼핑]").trim() }
        .firstOrNull { it.length in 2..80 && it.none(Char::isISOControl) && "://" !in it &&
            it !in listOf("네이버 쇼핑", "네이버쇼핑", "네이버 스마트스토어", "NAVER", "Share") }
        .orEmpty()
    return ShoppingShare(url, match.groupValues[1], match.groupValues[2], title)
}
