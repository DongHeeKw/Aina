package dev.aina.domain

import org.junit.Assert.*
import org.junit.Test

class LookTest {
    private val oxford = Shirt("1", "https://example.invalid/1", "Shirt", "ivory", "iv", "asset", 1)
    private val polo = oxford.copy(variant = "nv", color = "navy")
    private val catalog = Catalog(listOf(oxford, polo))

    @Test fun previewDoesNotChangeTheSampleAndRestoresSeparately() {
        assertEquals(Look(oxford), catalog.restoreLook("iv"))
        val recolored = Look(oxford, Shade.SAGE)
        assertNotEquals(oxford.variant, recolored.key)
        assertEquals(recolored, catalog.restoreLook(recolored.key))
        assertNotEquals(recolored.key, Look(polo, Shade.SAGE).key)
        assertEquals("ivory", recolored.shirt.color)
        assertEquals(Import.Review(oxford), catalog.review(oxford.url))
    }

    @Test fun unknownPreviewKeysNeverBecomeValidMerchandise() {
        listOf(null, "", "unknown", "color-v1:iv:bogus", "color-v1:missing:SAGE",
            "color-v1:iv:SAGE:extra").forEach { assertNull(catalog.restoreLook(it)) }
    }
}
