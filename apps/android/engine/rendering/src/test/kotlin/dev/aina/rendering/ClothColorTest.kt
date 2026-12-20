package dev.aina.rendering

import dev.aina.domain.Shade
import org.junit.Assert.*
import org.junit.Test

class ClothColorTest {
    @Test fun colorChangesOnlyClothAndFolds() {
        val fabric = requireNotNull(clothColor("Cotton oxford", Shade.SAGE))
        assertArrayEquals(fabric, clothColor("Navy polo", Shade.SAGE), .0001f)
        assertTrue(fabric[1] > fabric[0])
        assertTrue(requireNotNull(clothColor("Folded fabric", Shade.SAGE))[1] < fabric[1])
        for (name in listOf("Topstitch", "Graphite", "Pleated trousers", "Buttons", "Laces", "Sneaker")) {
            assertNull(clothColor(name, Shade.SAGE))
        }
    }
}
