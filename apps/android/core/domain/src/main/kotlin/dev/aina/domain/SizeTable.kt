package dev.aina.domain

import kotlin.math.abs

/** Measurements of a garment laid flat in cm. Never derived from a portrait. */
data class FlatSize(val width: Double, val length: Double) {
    init {
        require(width in 10.0..150.0 && length in 10.0..220.0)
    }

    companion object {
        fun read(width: String, length: String): FlatSize? {
            if (!decimal.matches(width) || !decimal.matches(length)) return null
            return runCatching { FlatSize(width.toDouble(), length.toDouble()) }.getOrNull()
        }
    }
}

val Category.hasMeasurements get() = this in setOf(Category.TOP, Category.OUTER, Category.BOTTOM, Category.ONE_PIECE)

private val decimal = Regex("""[0-9]{1,3}(?:\.[0-9]{1,2})?""")
private val labelPattern = Regex("""(?:[a-zA-Z0-9]{1,8}(?:[-/][a-zA-Z0-9]{1,5})?|프리|단일)""")
private val chest = setOf("가슴단면", "chest", "chestwidth")
private val waist = setOf("허리단면", "waist", "waistwidth")
private val lengths = setOf("총장", "기장", "length")
private val columns = lengths + chest + waist + setOf(
    "어깨너비", "어깨넓이", "어깨단면", "어깨", "소매길이", "소매", "팔길이", "밑단", "밑단단면",
    "밑위", "밑위길이", "힙단면", "엉덩이단면", "허벅지단면", "shoulder", "sleeve", "hem", "rise", "hip", "thigh",
)
internal val tableHeader = Regex("""(?i)^(?:사이즈|size|cm)(?:\s|\(|[,|]|$)""")

/** A bounded, labelled cm grid. Reject an entire ambiguous grid instead of shifting cells. */
fun parseSizes(text: String, category: Category): Map<String, FlatSize> {
    if (!category.hasMeasurements || text.length !in 1..4096) return emptyMap()
    val widthNames = if (category == Category.BOTTOM) waist else chest
    val lines = text.trim().replace(Regex("""(?i)\(cm\)"""), "")
        .replace(Regex("""(가슴|허리|엉덩이|허벅지|밑단) +단면"""), "$1단면")
        .replace("어깨 너비", "어깨너비").replace("소매 길이", "소매길이")
        .lineSequence().filter(String::isNotBlank).map { line ->
            line.trim().split(Regex("""[\s|]+""")).map { it.lowercase() }
        }.toList()
    if (lines.isEmpty() || lines.first().first() !in setOf("사이즈", "size", "cm")) return emptyMap()
    val tokens = lines.flatten().drop(1)
    val sizes = linkedMapOf<String, FlatSize>()
    fun add(size: String, width: String, length: String): Boolean {
        if (!labelPattern.matches(size) || size.uppercase() in sizes) return false
        sizes[size.uppercase()] = FlatSize.read(width, length) ?: return false
        return true
    }
    if (tokens.firstOrNull() in columns) {
        val names = tokens.takeWhile { it in columns }
        val w = names.indices.singleOrNull { names[it] in widthNames } ?: return emptyMap()
        val h = names.indices.singleOrNull { names[it] in lengths } ?: return emptyMap()
        if (names.any { it in (if (category == Category.BOTTOM) chest else waist) }) return emptyMap()
        val stride = names.size + 1
        if (lines.size > 1 && lines.any { it.size != 1 } && lines.any { it.size != stride }) return emptyMap()
        for (row in tokens.drop(names.size).chunked(stride)) {
            if (row.size != stride || row.drop(1).any { !decimal.matches(it) } ||
                !add(row[0], row[w + 1], row[h + 1])) return emptyMap()
        }
    } else {
        val labels = lines.first().drop(1)
        val rows = lines.drop(1)
        if (rows.any { it.size != labels.size + 1 || it[0] !in columns ||
                it.drop(1).any { cell -> !decimal.matches(cell) } }) return emptyMap()
        val widths = rows.singleOrNull { it[0] in widthNames } ?: return emptyMap()
        val heights = rows.singleOrNull { it[0] in lengths } ?: return emptyMap()
        for (i in labels.indices) {
            if (!add(labels[i], widths[i + 1], heights[i + 1])) return emptyMap()
        }
    }
    return sizes.takeIf { it.size in 1..40 } ?: emptyMap()
}

data class SizeDifference(val label: String, val widthDelta: Double, val lengthDelta: Double) {
    // Flat width affects both sides of the garment. This is a comparison, not a fit model.
    val distance get() = abs(widthDelta) * 2 + abs(lengthDelta)
}

fun compareSizes(sizes: Map<String, FlatSize>, reference: FlatSize) =
    sizes.map { (label, size) -> SizeDifference(label, size.width - reference.width, size.length - reference.length) }
        .sortedBy { it.distance }
