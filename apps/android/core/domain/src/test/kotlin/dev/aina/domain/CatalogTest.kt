package dev.aina.domain

import org.junit.Assert.*
import org.junit.Test

class CatalogTest {
    private val url = "https://demo.aina.invalid/products/top-001"
    private val shirt = Shirt("1", url, "Shirt", "ivory", "iv", "asset", 29000)
    private val catalog = Catalog(listOf(shirt))

    @Test fun mixedSharePreservesVariantButDropsTracking() {
        assertEquals("$url?variant=iv", normalize("See $url?utm_source=app&variant=iv#share"))
        assertEquals(Import.Review(shirt), catalog.review("$url?variant=iv"))
        assertEquals(catalog.review(url), catalog.review("$url#again"))
        assertEquals(Import.Unsupported, catalog.review("$url?variant=unknown"))
    }

    @Test fun rejectsAmbiguousOrUnsafeInput() {
        listOf(null, "", "Hello", "$url $url", "http://demo.aina.invalid/products/top-001",
            "https://a@demo.aina.invalid/products/top-001", "https://demo.aina.invalid:99999/x",
            "content://example", "$url%", url + "a".repeat(5000)
        ).forEach { assertEquals(it, Import.Invalid, catalog.review(it)) }
    }

    @Test fun acceptsOnlyKnownProducts() {
        listOf(url.replace("invalid", "invalid.example"), "$url/other", "https://example.org")
            .forEach { assertEquals(Import.Unsupported, catalog.review(it)) }
    }
}
