package dev.aina.domain

import org.junit.Assert.*
import org.junit.Test

class GarmentHintsTest {
    @Test fun categoryUsesGarmentWordsAndAbstainsOnMixedOrUnfamiliarNames() {
        assertEquals(Category.SHOES, GarmentHints.category("White running sneakers"))
        assertEquals(Category.OUTER, GarmentHints.category("울 코트"))
        assertEquals(Category.BOTTOM, GarmentHints.category("빈티지 와이드 데님 팬츠"))
        assertEquals(Category.ONE_PIECE, GarmentHints.category("Summer sundress"))
        assertEquals(Category.ACCESSORY, GarmentHints.category("travel handbag"))
        assertEquals(Category.TOP, GarmentHints.category("Linen shirts"))
        assertNull(GarmentHints.category("jacket with jeans"))
        assertNull(GarmentHints.category("mystery 2026"))
        assertNull(GarmentHints.category(""))
    }

    @Test fun colorLearnsFromTheCenterWithoutCallingTheBackdropTheGarment() {
        val navy = 0x203059
        val sample = IntArray(32 * 32) { if (it % 32 in 9..22 && it / 32 in 5..26) navy else 0xf3f4f1 }
        assertEquals(Shade.NAVY, GarmentHints.shade(sample, 32, 32))
        assertNull(GarmentHints.shade(IntArray(1024) { 0xf8f8f8 }, 32, 32))
        assertNull(GarmentHints.shade(IntArray(1024) { if (it % 2 == 0) navy else 0xb43231 }, 32, 32))
    }

    @Test fun shadedFabricKeepsSubtleGreenSeparateFromNeutralGrey() {
        fun swatch(rgb: Int): Shade? {
            val image = IntArray(32 * 32) { if (it % 32 in 8..23 && it / 32 in 5..26) rgb else 0xf1eee8 }
            return GarmentHints.shade(image, 32, 32)
        }
        assertEquals(Shade.SAGE, swatch(0x778f80))
        assertEquals(Shade.GREY, swatch(0x888b8b))
        assertEquals(Shade.NAVY, swatch(0x203059))
    }
}
