package dev.aina.domain

import org.junit.Assert.*
import org.junit.Test

class ShoppingShareTest {
    private val url = "https://smartstore.naver.com/aint/products/13041849222"

    @Test fun keepsSharedTitleAndNaverProductWithoutAttributionCodes() {
        val share = shoppingShare("나이키 드라이핏 티셔츠\n$url?NaPm=example&site_preference=device&option=blue")
        assertEquals("나이키 드라이핏 티셔츠", share?.title)
        assertEquals("aint", share?.store)
        assertEquals("13041849222", share?.productId)
        assertEquals("$url?option=blue", share?.url)
        assertEquals("Nike running shirt", shoppingShare(url, "Nike running shirt")?.title)
        assertEquals("", shoppingShare(url)?.title)
    }

    @Test fun unrelatedSitesAndAmbiguousLinksAreNotNaverProducts() {
        assertNull(shoppingShare(url.replace(".com", ".com.invalid")))
        assertNull(shoppingShare("$url $url"))
        assertNull(shoppingShare("https://naver.me/short"))
    }

    @Test fun cutoutPreservesShirtPixelsAndDropsBackdrop() {
        val image = IntArray(32*32) { if (it % 32 in 8..23 && it / 32 in 5..26) 0xff306690.toInt() else -1 }
        val layer = GarmentPhotoModel.cutout(image,32,32)!!
        assertEquals(0, layer.first())
        assertEquals(image[528], layer[528])
        assertNull(GarmentPhotoModel.cutout(IntArray(256),16,16))
    }

    @Test fun aMobileShareCanPutTheTitleAfterTheProductLink() {
        val link = url.replace("smartstore.", "m.smartstore.")
        val share = shoppingShare("네이버 쇼핑\n$link?NaPm=ad&option=42\n울 코트", "NAVER")
        assertEquals("울 코트", share?.title)
        assertEquals("$link?option=42", share?.url)
        assertEquals("Tennis shirt", shoppingShare("$url Tennis shirt")?.title)
        assertEquals("Wool coat", shoppingShare("$url\nAnother title", "Wool coat")?.title)
    }

    @Test fun unclearTitlesStayBlankAndDuplicateTitlesAgree() {
        assertEquals("", shoppingShare("Cotton top\n$url\nWinter coat")?.title)
        assertEquals("", shoppingShare("$url\nwww.example.org")?.title)
        assertEquals("", shoppingShare("$url\nBlue\u202epeeT")?.title)
        assertEquals("울 코트", shoppingShare("[네이버쇼핑] 울 코트\n$url\n울 코트")?.title)
    }
}
