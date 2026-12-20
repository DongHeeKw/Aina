package dev.aina.domain

import org.junit.Assert.*
import org.junit.Test

class ItemTest {
    @Test fun manualEntryWorksWithoutALinkOrPhoto() {
        val item = Piece.create("  Linen trousers ", Category.BOTTOM, " Oat ", true, "")
        assertEquals("Linen trousers", item.title)
        assertEquals("Oat", item.color)
        assertNull(item.link)
        assertNull(item.thumbnail)
    }

    @Test fun supportedManualLinkKeepsVariantAndDropsTracking() {
        val item = Piece.create("Tee", Category.TOP, "", false, "https://shop.example/p?variant=blue&utm_source=test#x")
        assertEquals("https://shop.example/p?variant=blue", item.link)
        assertTrue(item.matches(" TEE ", false))
        assertFalse(item.matches("", true))
        assertFalse(item.matches("red", null))
    }

    @Test fun invalidItemsAreRejectedBeforeSaving() {
        for (url in listOf("http://example.org", "file:///photo", "https://user@shop.example", "https://a.com https://b.com")) {
            assertThrows(IllegalArgumentException::class.java) { Piece.create("Jacket", Category.OUTER, "", true, url) }
        }
        assertThrows(IllegalArgumentException::class.java) { Piece.create(" ", Category.TOP, "", false, "") }
    }

    @Test fun similarItemsWarnWithoutTreatingAnEditAsAnotherCopy() {
        val saved = Piece.create("Linen shirt", Category.TOP, "Sage", true, "https://shop.example/linen")
        assertFalse(saved.duplicates(saved.copy(owned = false)))
        assertTrue(saved.duplicates(Piece.create("linen shirt", Category.TOP, "sage", false, "")))
        assertTrue(saved.duplicates(Piece.create("Summer shirt", Category.TOP, "", false,
            "https://shop.example/linen?utm_source=share")))
        assertFalse(saved.duplicates(Piece.create("Linen shirt", Category.TOP, "Navy", true, "")))
    }
}
