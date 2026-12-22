package dev.aina.domain

import org.junit.Assert.*
import org.junit.Test

class MusinsaTest {
    @Test fun directProductsRetainTheirIdentityTitleAndOptions() {
        val link = "https://www.musinsa.com/products/1196892"
        val name = "베이식 크루 넥 반팔 티셔츠 [블랙]"
        val tee = shoppingShare("[무신사] $name - 사이즈 & 후기 | 무신사\n$link?source=promo&option=XL&utm_medium=share")
        assertEquals("MUSINSA", tee?.store)
        assertEquals("1196892", tee?.productId)
        assertEquals(name, tee?.title)
        assertEquals("$link?option=XL", tee?.url)
        assertEquals(Category.TOP, GarmentHints.category(tee!!.title))
        assertEquals("", shoppingShare(link, "MUSINSA")?.title)
        val jeans = shoppingShare("https://m.musinsa.com/app/goods/3765644/\n와이드 데님 팬츠 [라이트 인디고]", "무신사")
        assertEquals("https://www.musinsa.com/products/3765644", jeans?.url)
        assertEquals(Category.BOTTOM, GarmentHints.category(jeans!!.title))
    }

    @Test fun unresolvedRedirectsAndUnrelatedPathsNeverClaimAnItem() {
        val root = "https://www.musinsa.com"
        for (path in listOf("/products/0", "/products/-13", "/products/111/reviews",
            "/products/%31", "/products/001", "/products/1?x=1 $root/products/2",
            ".invalid/products/3", "@invalid.test/products/4", "/brand/example")) {
            assertNull(shoppingShare(root + path))
        }
        assertNull(shoppingShare("https://musinsa.onelink.me/abc"))
        assertEquals("", shoppingShare("Tee\n$root/products/123\nTrousers")?.title)
        assertEquals("NAVER", shoppingShare("https://smartstore.naver.com/MUSINSA/products/123")?.market?.name)
    }
}
