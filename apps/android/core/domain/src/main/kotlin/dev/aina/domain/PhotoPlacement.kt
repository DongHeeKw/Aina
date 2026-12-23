package dev.aina.domain

/** Fractions of the displayed image. These coordinates live only as long as the overlay. */
data class PhotoPlacement(val centerX: Float, val centerY: Float, val span: Float)

/** Find the first sustained widening of a single, upright full-length silhouette.
 * Clutter, cropping and uncertain edges leave the controls in manual mode. */
fun suggestPlacement(pixels: IntArray, width: Int, height: Int, category: Category?): PhotoPlacement? {
    if (category == null || !category.hasMeasurements) return null
    val mask = GarmentPhotoModel.cutout(pixels, width, height) ?: return null
    val left = IntArray(height) { width }
    val right = IntArray(height) { -1 }
    for (i in mask.indices) {
        if (mask[i] == 0) continue
        val y = i / width
        left[y] = minOf(left[y], i % width)
        right[y] = maxOf(right[y], i % width)
    }
    val first = right.indexOfFirst { it >= 0 }
    val last = right.indexOfLast { it >= 0 }
    val full = last - first + 1
    if (first < 1 || last >= height - 1 || full < maxOf(40, height / 2) ||
        left.any { it == 0 } || right.any { it == width - 1 }) return null
    fun breadth(y: Int) = right[y] - left[y] + 1
    val upper = (first + full / 25..first + full / 10).maxOf(::breadth)
    val shoulder = (first + full / 9..first + full / 4).firstOrNull { start ->
        (start..start + 2).all { breadth(it) >= upper * 1.55f }
    } ?: return null
    val rows = shoulder..shoulder + full / 12
    val span = rows.map(::breadth).sorted()[rows.count() / 2]
    if (span.toFloat() / full !in .19f.. .52f) return null
    val mid = rows.map { (left[it] + right[it] + 1) * .5f }.average().toFloat()
    val anchor = when (category) {
        Category.BOTTOM -> .69f
        Category.ONE_PIECE -> .46f
        else -> .21f
    }
    val extent = when (category) {
        Category.BOTTOM -> .53f * full
        Category.ONE_PIECE -> .68f * full
        else -> maxOf(span * 1.10f, .34f * full)
    }
    return PhotoPlacement(mid / width, (shoulder + (last - shoulder) * anchor) / height,
        (extent / minOf(width, height)).coerceIn(.08f, 1.6f))
}
