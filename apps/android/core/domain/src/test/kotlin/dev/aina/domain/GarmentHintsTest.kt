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

    @Test fun aFabricIsNotAGarmentCategory() {
        assertEquals(Category.OUTER, GarmentHints.category("빈티지 데님 재킷"))
        assertEquals(Category.TOP, GarmentHints.category("데님 셔츠"))
        assertEquals(Category.BOTTOM, GarmentHints.category("데님 스커트"))
        assertNull(GarmentHints.category("라이트 데님"))
        assertNull(GarmentHints.category("데님 재킷 팬츠 세트"))
    }

    @Test fun koreanCompoundNamesKeepZipNecksAndCapsDistinct() {
        assertEquals(Category.ACCESSORY, GarmentHints.category("코튼 볼캡"))
        assertEquals(Category.OUTER, GarmentHints.category("플리스 후디드 집업"))
        assertEquals(Category.OUTER, GarmentHints.category("기모 후드집업"))
        assertEquals(Category.TOP, GarmentHints.category("하프 집업 니트"))
        assertNull(GarmentHints.category("집업"))
        assertNull(GarmentHints.category("후드 집업 + 볼캡"))
        assertNull(GarmentHints.category("클래식 881 BLK"))
    }

    @Test fun categoryUsesGarmentNamesAcrossSpacingAndSpellingVariants() {
        for (title in listOf("리넨 카디건", "면 가디건", "Cotton cardigan")) {
            assertEquals(Category.OUTER, GarmentHints.category(title))
        }
        assertEquals(Category.TOP, GarmentHints.category("운동용 슬리브리스"))
        assertEquals(Category.ACCESSORY, GarmentHints.category("캔버스 토트 백"))
        assertEquals(Category.ACCESSORY, GarmentHints.category("리넨 토트백"))
        assertNull(GarmentHints.category("백"))
        assertNull(GarmentHints.category("슬리브리스 드레스"))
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
