package dev.aina.domain

import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.tanh

enum class PhotoIssue { BACKGROUND, LOW_CONTRAST, MULTIPLE_ITEMS, CROPPED, UNCERTAIN }

data class PhotoHints(val category: Category? = null, val shade: Shade? = null, val issue: PhotoIssue? = null)

/** Single item, analyzed in memory on a thumbnail. No personal photos enter training. */
object GarmentPhotoModel {
    // Output order is shared with tools/train-garment.mjs.
    private val categories = listOf(
        Category.TOP, Category.BOTTOM, Category.ONE_PIECE, Category.SHOES,
        Category.ACCESSORY, null, Category.OUTER,
    )

    /** Keep the original fabric colors and discard the surrounding backdrop. */
    fun cutout(pixels: IntArray, width: Int, height: Int): IntArray? {
        require(width in 1..320 && height in 1..320 && pixels.size == width * height)
        if (minOf(width, height) < 8) return null
        val mask = foreground(pixels, width, height) ?: return null
        val count = mask.count { it }
        if (count < maxOf(32, pixels.size / 24) || count > pixels.size * .86) return null
        val item = isolate(mask, width, count) ?: return null
        val result = IntArray(pixels.size)
        for (i in item) result[i] = pixels[i] or 0xff000000.toInt()
        return result
    }

    fun analyze(pixels: IntArray, width: Int, height: Int): PhotoHints {
        require(width in 1..64 && height in 1..64 && pixels.size == width * height)
        if (minOf(width, height) < 8) return PhotoHints(issue = PhotoIssue.CROPPED)
        val mask = foreground(pixels, width, height) ?: return PhotoHints(issue = PhotoIssue.BACKGROUND)
        val count = mask.count { it }
        if (count < maxOf(32, pixels.size / 24)) return PhotoHints(issue = PhotoIssue.LOW_CONTRAST)
        if (count > pixels.size * .86) return PhotoHints(issue = PhotoIssue.CROPPED)
        val item = isolate(mask, width, count) ?: return PhotoHints(issue = PhotoIssue.MULTIPLE_ITEMS)
        val shade = dominantShade(pixels, item)
        val left = item.minOf { it % width }
        val right = item.maxOf { it % width }
        val top = item.minOf { it / width }
        val bottom = item.maxOf { it / width }
        val w = right - left + 1
        val h = bottom - top + 1
        if (left == 0 || top == 0 || right == width - 1 || bottom == height - 1) {
            return PhotoHints(shade = shade, issue = PhotoIssue.CROPPED)
        }
        if (minOf(w, h) < 8 || item.size.toDouble() / (w * h) !in 0.22..0.985) {
            return PhotoHints(shade = shade, issue = PhotoIssue.UNCERTAIN)
        }
        // -1 is outside the garment. A black garment has a valid luma of zero.
        val crop = IntArray(w * h) { -1 }
        for (i in item) {
            val rgb = pixels[i]
            crop[(i / width - top) * w + i % width - left] =
                (77 * (rgb shr 16 and 255) + 150 * (rgb shr 8 and 255) + 29 * (rgb and 255)) shr 8
        }
        val features = features(crop, w, h)
        val first = classify(features)
        val category = first?.takeIf {
            val mirrored = DoubleArray(features.size) { i ->
                features[when {
                    i < 64 -> i xor 7
                    i < 66 -> i
                    else -> 66 + ((i - 66) xor 3)
                }]
            }
            classify(mirrored) == first
        }
        return PhotoHints(category, shade, if (category == null) PhotoIssue.UNCERTAIN else null)
    }

    // 8x8 outline, aspect and coverage, then 4x4 interior contrast.
    private fun features(crop: IntArray, width: Int, height: Int): DoubleArray {
        val result = DoubleArray(82)
        val grid = IntArray(1024)
        var filled = 0
        for (y in 0 until 32) {
            val row = ((2 * y + 1) * height / 64) * width
            for (x in 0 until 32) {
                val luma = crop[row + (2 * x + 1) * width / 64]
                grid[y * 32 + x] = luma
                if (luma < 0) continue
                result[y / 4 * 8 + x / 4] += 1.0 / 16
                filled++
            }
        }
        result[64] = ln(width.toDouble() / height) * 2
        result[65] = filled / 512.0 - 1
        for (y in 1..30) for (x in 1..30) {
            val i = y * 32 + x
            if (grid[i] < 0) continue
            val dx = if (minOf(grid[i-1], grid[i+1]) < 0) 0 else abs(grid[i-1] - grid[i+1])
            val dy = if (minOf(grid[i-32], grid[i+32]) < 0) 0 else abs(grid[i-32] - grid[i+32])
            result[66 + y / 8 * 4 + x / 8] += minOf(64, dx + dy) / 2048.0
        }
        return result
    }

    private fun classify(input: DoubleArray): Category? {
        fun DoubleArray.applyTo(values: DoubleArray): Double =
            last() + values.indices.sumOf { this[it] * values[it] }
        val hidden = DoubleArray(GarmentWeights.first.size) { tanh(GarmentWeights.first[it].applyTo(input)) }
        val logits = DoubleArray(categories.size) { GarmentWeights.last[it].applyTo(hidden) }
        val winner = logits.indices.maxBy { logits[it] }
        val score = 1.0 / logits.sumOf { exp(it - logits[winner]) }
        return categories[winner]?.takeIf { score >= .86 }
    }

    private fun median(colors: IntArray): Int {
        val bins = IntArray(3 * 256)
        for (rgb in colors) {
            bins[rgb and 255]++
            bins[256 + (rgb shr 8 and 255)]++
            bins[512 + (rgb shr 16 and 255)]++
        }
        var result = 0
        for (channel in 0..2) {
            var remaining = colors.size / 2
            for (tone in 0..255) {
                remaining -= bins[256 * channel + tone]
                if (remaining < 0) {
                    result = result or (tone shl (8 * channel))
                    break
                }
            }
        }
        return result
    }

    // A single background color confuses gradual lighting changes with fabric.
    // Fit a smooth surface through robust corner colors, then measure edge noise.
    private fun foreground(pixels: IntArray, width: Int, height: Int): BooleanArray? {
        val size = (minOf(width, height) / 10).coerceIn(2, 5)
        fun corner(x: Int, y: Int) = median(IntArray(size * size) {
            pixels[(y + it / size) * width + x + it % size]
        })
        val tl = corner(0, 0)
        val tr = corner(width - size, 0)
        val bl = corner(0, height - size)
        val br = corner(width - size, height - size)
        fun blend(a: Int, b: Int, fraction: Int, span: Int): Int {
            var color = 0
            for (shift in 0..16 step 8) {
                val from = a shr shift and 255
                val to = b shr shift and 255
                val channel = (from * (span - fraction) + to * fraction + span / 2) / span
                color = color or (channel shl shift)
            }
            return color
        }
        val distance = IntArray(pixels.size)
        val border = IntArray(2 * (width + height) - 4)
        var edge = 0
        for (y in 0 until height) {
            val a = blend(tl, bl, y, height - 1)
            val b = blend(tr, br, y, height - 1)
            for (x in 0 until width) {
                val i = y * width + x
                val d = GarmentHints.distance(pixels[i], blend(a, b, x, width - 1))
                distance[i] = d
                if (x == 0 || y == 0 || x == width - 1 || y == height - 1) border[edge++] = d
            }
        }
        border.sort()
        val spread = border[border.size * 85 / 100]
        if (spread > 7 * 34 * 34) return null
        val threshold = maxOf(7 * 15 * 15, spread * 3)
        return BooleanArray(pixels.size) { distance[it] > threshold }
    }

    private fun isolate(mask: BooleanArray, width: Int, foreground: Int): IntArray? {
        val queue = IntArray(foreground)
        for (start in mask.indices) {
            if (!mask[start]) continue
            var count = 0
            var head = 0
            fun visit(index: Int) {
                if (mask[index]) {
                    mask[index] = false
                    queue[count++] = index
                }
            }
            visit(start)
            while (head < count) {
                val i = queue[head++]
                if (i % width > 0) visit(i - 1)
                if (i % width < width - 1) visit(i + 1)
                if (i >= width) visit(i - width)
                if (i + width < mask.size) visit(i + width)
            }
            if (count >= foreground * .78) return queue.copyOf(count)
        }
        return null
    }

    // Estimate the median once. Avoid 20 palette comparisons per foreground pixel.
    // Reject a color if there is no actual majority near the channel medians.
    private fun dominantShade(pixels: IntArray, item: IntArray): Shade? {
        val colors = IntArray(item.size) { pixels[item[it]] }
        val center = median(colors)
        if (colors.count { GarmentHints.distance(it, center) <= 7 * 45 * 45 } < colors.size * .55) return null
        // Channel differences are less sensitive to an overall lighting change.
        // Keep the original lightness term so charcoal and grey remain distinct.
        return Shade.entries.minBy { swatch ->
            val r = (swatch.rgb shr 16 and 255) - (center shr 16 and 255)
            val g = (swatch.rgb shr 8 and 255) - (center shr 8 and 255)
            val b = (swatch.rgb and 255) - (center and 255)
            GarmentHints.distance(swatch.rgb, center) + (r-g)*(r-g) + (g-b)*(g-b) + (r-b)*(r-b)
        }
    }
}
