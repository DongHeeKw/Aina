package dev.aina.app

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aina.domain.*
import kotlin.math.abs
import java.util.Locale

internal data class SizeInput(val measurement: FlatSize? = null, val table: String = "", val valid: Boolean = true)

private fun Double.cm() = String.format(Locale.ROOT, "%.2f", this).trimEnd('0').trimEnd('.')
private fun Double.delta() = (if (this > 0) "+" else "") + cm()

/** A reference entered during shopping is temporary. Only an owned item's own dimensions persist. */
@Composable
internal fun SizeComparison(category: Category?, owned: Boolean, pieces: List<Piece>,
    original: Piece? = null, sharedTable: String = "", demoTable: String? = null): SizeInput {
    if (category == null || !category.hasMeasurements) return SizeInput()
    val initial = original?.takeIf { it.category == category && it.owned == owned }
    val incoming = if (owned) "" else initial?.sizeTable ?: sharedTable
    var table by rememberSaveable(incoming) { mutableStateOf(incoming) }
    var width by rememberSaveable(category, owned) { mutableStateOf(initial?.measurement?.width?.cm().orEmpty()) }
    var length by rememberSaveable(category, owned) { mutableStateOf(initial?.measurement?.length?.cm().orEmpty()) }
    var expanded by rememberSaveable(owned, incoming) { mutableStateOf(incoming.isNotEmpty() || initial?.measurement != null) }
    val data = demoTable ?: table
    val sizes = remember(data, category) { parseSizes(data, category) }
    val reference = FlatSize.read(width, length)
    val invalidReference = (width.isNotBlank() || length.isNotBlank()) && reference == null
    val invalidTable = !owned && data.isNotBlank() && sizes.isEmpty()
    val widthLabel = stringResource(if (category == Category.BOTTOM) R.string.waist else R.string.chest)
    val title = stringResource(if (owned) R.string.measure_item else R.string.compare_size)
    Column(Modifier.fillMaxWidth().background(Blush, RoundedCornerShape(14.dp)).animateContentSize()
        .padding(horizontal = 14.dp)) {
        Row(Modifier.fillMaxWidth().testTag("size-toggle").clickable { expanded = !expanded }
            .heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(title, Modifier.weight(1f), color = Accent, fontWeight = FontWeight.SemiBold)
            Text(if (expanded) "−" else "+", color = Accent, fontSize = 22.sp)
        }
        if (expanded) Column(Modifier.padding(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (!owned && demoTable == null) {
                Text(stringResource(R.string.table_hint), style = MaterialTheme.typography.bodySmall)
                OutlinedTextField(table, { table = it.take(4097) }, Modifier.fillMaxWidth().testTag("size-table"),
                    label = { Text(stringResource(R.string.copy_size)) }, minLines = 3, maxLines = 5,
                    isError = invalidTable,
                    placeholder = { Text(stringResource(R.string.chart_example, widthLabel)) })
                if (invalidTable) Text(stringResource(R.string.table_error, widthLabel),
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
            }
            if (demoTable != null) Text(stringResource(R.string.demo_sizes), style = MaterialTheme.typography.bodySmall)
            if (owned || sizes.isNotEmpty()) {
                Text(stringResource(if (owned) R.string.owned_measure else R.string.reference_measure),
                    style = MaterialTheme.typography.bodyMedium)
                if (!owned) {
                    val references = pieces.filter { it.owned && it.category == category && it.measurement != null }
                    if (references.isNotEmpty()) Row(Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        references.forEach { item ->
                            val size = requireNotNull(item.measurement)
                            FilterChip(reference == size, {
                                width = size.width.cm()
                                length = size.length.cm()
                            }, label = { Text(item.title) })
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MeasureField(widthLabel, "size-width", width) { width = it }
                    MeasureField(stringResource(R.string.length_cm), "size-length", length) { length = it }
                }
                if (invalidReference) Text(stringResource(R.string.invalid_measure),
                    color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }
            if (!owned && sizes.isNotEmpty()) {
                val ranked = reference?.let { compareSizes(sizes, it) }.orEmpty()
                val best = ranked.firstOrNull()
                if (best != null) {
                    val closest = ranked.takeWhile { abs(it.distance - best.distance) < .0001 }
                    Text(stringResource(R.string.closest, closest.joinToString(" / ") { it.label }),
                        Modifier.testTag("size-best"), color = Accent, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                }
                SizeRow("cm", widthLabel, stringResource(R.string.length_cm))
                HorizontalDivider(color = Accent.copy(.23f))
                for ((label, size) in sizes) {
                    val difference = ranked.find { it.label == label }
                    SizeRow(label, size.width.cm() + (difference?.let { "  (" + it.widthDelta.delta() + ")" } ?: ""),
                        size.length.cm() + (difference?.let { "  (" + it.lengthDelta.delta() + ")" } ?: ""))
                }
                Text(stringResource(R.string.comparison_note), style = MaterialTheme.typography.bodySmall, color = Muted)
            }
        }
    }
    return if (owned) SizeInput(measurement = reference, valid = !invalidReference)
    else SizeInput(table = table.trim(), valid = !invalidTable)
}

@Composable
private fun RowScope.MeasureField(label: String, tag: String, value: String, set: (String) -> Unit) {
    OutlinedTextField(value, { set(it.take(8)) }, Modifier.weight(1f).testTag(tag), singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), label = { Text(label) })
}

@Composable
private fun SizeRow(label: String, width: String, length: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(label, Modifier.weight(.62f), style = MaterialTheme.typography.labelLarge)
        Text(width, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
        Text(length, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
    }
}
