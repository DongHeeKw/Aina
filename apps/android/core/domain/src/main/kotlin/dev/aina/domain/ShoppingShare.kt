package dev.aina.domain

import java.net.URI

enum class Market { NAVER, MUSINSA }

/** Sender text and URL metadata only. No requests to the merchant. */
data class ShoppingShare(val url: String, val store: String, val productId: String, val title: String,
    val market: Market, val sizeTable: String = "")

private val musinsaHosts = setOf("musinsa.com", "www.musinsa.com", "m.musinsa.com")
private val musinsaProduct = Regex("/(?:products|app/goods)/([1-9][0-9]{0,19})/?")
private val naverHosts = setOf("smartstore.naver.com", "m.smartstore.naver.com", "brand.naver.com", "m.brand.naver.com")
private val naverProduct = Regex("/([A-Za-z0-9_-]{1,80})/products/([0-9]{1,20})/?")
private val attribution = setOf("napm", "site_preference", "nt_source", "nt_medium", "nt_detail", "nt_keyword")

private val genericTitles = setOf("네이버 쇼핑", "네이버쇼핑", "네이버 스마트스토어", "naver", "share", "무신사", "musinsa")

private fun titleCandidate(input: String): String? {
    val text = input.trim().removePrefix("[네이버쇼핑]").removePrefix("[무신사]").removePrefix("[MUSINSA]")
        .removeSuffix(" - 사이즈 & 후기 | 무신사").trim()
    return text.takeIf {
        it.length in 2..80 && it.lowercase() !in genericTitles &&
            "://" !in it && !it.startsWith("www.", ignoreCase = true) &&
            it.none { ch -> ch.isISOControl() || ch.category == CharCategory.FORMAT }
    }
}

private fun sharedTitle(text: String, subject: String?): String {
    subject?.takeIf { it.length <= 256 }?.let(::titleCandidate)?.let { return it }
    // Remove only the already validated URL. Do not accidentally combine two
    // different titles or copy tracking data into the editable title.
    return sharedLinkPattern.replaceFirst(text, "\n").lineSequence()
        .mapNotNull(::titleCandidate)
        .distinct()
        .singleOrNull()
        .orEmpty()
}

fun shoppingShare(text: String?, subject: String? = null): ShoppingShare? {
    val normalized = normalize(text) ?: return null
    val uri = URI(normalized)
    val market = when (uri.host) {
        in musinsaHosts -> Market.MUSINSA
        in naverHosts -> Market.NAVER
        else -> return null
    }
    val discard = if (market == Market.MUSINSA) setOf("source") else attribution
    val options = uri.rawQuery.orEmpty().split('&')
        .filter { it.isNotEmpty() && it.substringBefore('=').lowercase() !in discard }
        .joinToString("&")
    val suffix = if (options.isEmpty()) "" else "?$options"
    val lines = sharedLinkPattern.replaceFirst(text.orEmpty(), "\n").lines()
    val start = lines.indexOfFirst { tableHeader.containsMatchIn(it.trim()) }
    val chart = if (start >= 0) lines.drop(start).joinToString("\n").trim() else ""
    val hasGrid = parseSizes(chart, Category.TOP).isNotEmpty() || parseSizes(chart, Category.BOTTOM).isNotEmpty()
    val title = sharedTitle(if (hasGrid) lines.take(start).joinToString("\n") else text.orEmpty(), subject)
    val table = if (hasGrid) chart else ""
    if (market == Market.MUSINSA) {
        val id = musinsaProduct.matchEntire(uri.rawPath)?.groupValues?.get(1) ?: return null
        return ShoppingShare("https://www.musinsa.com/products/$id$suffix", "MUSINSA", id, title, market, table)
    }
    val match = naverProduct.matchEntire(uri.rawPath) ?: return null
    return ShoppingShare(normalized.substringBefore('?') + suffix, match.groupValues[1], match.groupValues[2], title, market, table)
}
