package dev.aina.domain

data class LayerBounds(val x: Int, val y: Int, val width: Int, val height: Int)

/** Find the visible garment in the isolated thumbnail, including dark fabric. */
fun visibleBounds(pixels: IntArray, width: Int, height: Int): LayerBounds? {
    require(width in 1..320 && height in 1..320 && pixels.size == width * height)
    var left = width
    var right = -1
    var top = height
    var bottom = -1
    for (i in pixels.indices) {
        if (pixels[i] ushr 24 == 0) continue
        left = minOf(left, i % width)
        right = maxOf(right, i % width)
        top = minOf(top, i / width)
        bottom = maxOf(bottom, i / width)
    }
    if (right < left) return null
    return LayerBounds(left, top, right - left + 1, bottom - top + 1)
}

data class LayerPoint(val x: Float, val y: Float)

/** Coordinates relative to the unrotated garment, clockwise from top left. */
class LayerQuad private constructor(val points: List<LayerPoint>) {
    constructor() : this(listOf(LayerPoint(0f, 0f), LayerPoint(1f, 0f), LayerPoint(1f, 1f), LayerPoint(0f, 1f)))

    fun move(index: Int, x: Float, y: Float): LayerQuad {
        if (!x.isFinite() || !y.isFinite() || index !in points.indices) return this
        val next = points.toMutableList()
        next[index] = LayerPoint(x.coerceIn(-.5f, 1.5f), y.coerceIn(-.5f, 1.5f))
        for (i in next.indices) {
            val a = next[i]
            val b = next[(i + 1) % 4]
            val c = next[(i + 2) % 4]
            // Each consecutive triangle needs a positive area to avoid a
            // reflected, near-singular or self-intersecting perspective map.
            if ((b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x) < .04f) return this
        }
        return if (points == next) this else LayerQuad(next)
    }
}
