package dev.aina.domain

import org.junit.Assert.*
import org.junit.Test

class LayerGeometryTest {
    @Test fun cropUsesOnlyVisiblePixelsIncludingBlackAtTheEdges() {
        val pixels = IntArray(30)
        assertNull(visibleBounds(pixels, 6, 5))
        pixels[7] = 0xff000000.toInt()
        pixels[29] = -1
        assertEquals(LayerBounds(1, 1, 5, 4), visibleBounds(pixels, 6, 5))
    }

    @Test fun cornerEditsAllowPerspectiveAndRejectFoldsAndCollapsedEdges() {
        val quad = LayerQuad()
        val aligned = quad.move(0, .18f, .05f).move(1, .88f, .09f)
        assertNotEquals(quad, aligned)
        assertEquals(aligned, aligned.move(0, .99f, .99f))
        assertEquals(aligned, aligned.move(1, .18f, .05f))
        assertEquals(aligned, aligned.move(2, Float.NaN, .8f))
        assertEquals(aligned, aligned.move(2, 1f, 1f))
        assertEquals(0f, aligned.points[3].x, .001f)
    }
}
