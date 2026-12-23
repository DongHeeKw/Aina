package dev.aina.domain

import org.junit.Assert.*
import org.junit.Test

class ShoppingTest {
    @Test fun plainFullLengthPhotoProvidesTemporaryLayerPositionOnly() {
        val photo = IntArray(100 * 140) { -1 }
        for (y in 8..131) {
            val half = when (y) {
                in 8..23 -> 7
                in 24..28 -> 4
                in 29..71 -> 21
                else -> 14
            }
            for (x in 55 - half..55 + half) photo[y * 100 + x] = 0xff334466.toInt()
        }
        val top = requireNotNull(suggestPlacement(photo, 100, 140, Category.TOP))
        val pants = requireNotNull(suggestPlacement(photo, 100, 140, Category.BOTTOM))
        assertEquals(.55f, top.centerX, .02f)
        assertTrue(top.centerY in .30f.. .45f)
        assertTrue(pants.centerY in .60f.. .8f)
        assertTrue(top.span in .34f.. .60f)
        assertNull(suggestPlacement(photo, 100, 140, Category.SHOES))
        assertNull(suggestPlacement(IntArray(100 * 140) { -1 }, 100, 140, Category.TOP))
    }
    private val chart = "사이즈 총장 어깨너비 가슴단면 소매길이\nS 67 43 50.5 60\nM 70 45 53 62\nL 73 47 55 64"
    private val url = "https://www.musinsa.com/products/123"

    @Test fun sharedTableIsSeparateFromProductTitleAndUrl() {
        val share = shoppingShare("코튼 셔츠\n$url\n$chart")!!
        assertEquals("코튼 셔츠", share.title)
        assertEquals(chart, share.sizeTable)
        assertEquals("", shoppingShare(url)!!.sizeTable)
        assertNull(shoppingShare("$url\n$chart\nhttps://shop.example/other"))
    }

    @Test fun comparesFlatGarmentsAndReportsSignedDifferences() {
        val sizes = parseSizes(chart, Category.TOP)
        assertEquals(3, sizes.size)
        val closest = compareSizes(sizes, FlatSize(52.5, 71.0)).first()
        assertEquals("M", closest.label)
        assertEquals(0.5, closest.widthDelta, 0.0)
        assertEquals(-1.0, closest.lengthDelta, 0.0)
        assertEquals("L", compareSizes(sizes, FlatSize(55.0, 72.0)).first().label)
    }

    @Test fun readsTablesCopiedInEitherOrientation() {
        val bottom = "Size\t28\t30\n총장\t98\t101\n허리단면\t35.5\t38\n밑위\t27\t28"
        assertEquals(FlatSize(35.5, 98.0), parseSizes(bottom, Category.BOTTOM)["28"])
        assertEquals(FlatSize(53.0, 70.0), parseSizes(chart.replace(" ", "\n"), Category.OUTER)["M"])
        assertEquals(FlatSize(52.0, 71.0), parseSizes("size chest length\nM 52 71", Category.TOP)["M"])
    }

    @Test fun refusesWrongSlotsUnitsAndIncompleteOrAmbiguousTables() {
        assertTrue(parseSizes(chart, Category.BOTTOM).isEmpty())
        assertTrue(parseSizes(chart, Category.SHOES).isEmpty())
        for (bad in listOf(chart.replace("가슴단면", "가슴둘레"), chart.replace("53", "-53"),
            chart.replace("53", "NaN"), chart.replace("53", "999"), chart.replace("M ", "S "),
            chart.dropLast(3), chart.replace("총장", "총장(in)"), chart.repeat(120))) {
            assertTrue(bad, parseSizes(bad, Category.TOP).isEmpty())
        }
    }

    private fun item(name: String, category: Category, color: String, owned: Boolean = true) =
        Piece.create(name, category, color, owned, "", name)

    @Test fun ranksSavedCandidatesByPairingsAndExplicitPalette() {
        val jeans = item("denim", Category.BOTTOM, "네이비")
        val shirt = item("tee", Category.TOP, "Navy", false)
        val blouse = item("blouse", Category.TOP, "아이보리", false)
        val skirt = item("skirt", Category.BOTTOM, "pink", false)
        val list = listOf(jeans, shirt, skirt, blouse)
        val palette = mapOf("네이비" to Shade.NAVY, "navy" to Shade.NAVY, "아이보리" to Shade.IVORY)
        val tonal = shoppingPicks(list, palette, Palette.TONAL)
        assertEquals(listOf(shirt, blouse), tonal.map { it.product })
        assertEquals(jeans, tonal.first().companion)
        assertTrue(tonal.first().paletteMatch)
        assertEquals(blouse, shoppingPicks(list.reversed(), palette, Palette.CONTRAST).first().product)
        assertTrue(shoppingPicks(list.drop(1), palette, Palette.TONAL).isEmpty())
        assertTrue(shoppingPicks(listOf(jeans, item("dress", Category.ONE_PIECE, "", false)),
            palette, Palette.TONAL).isEmpty())
    }
}
