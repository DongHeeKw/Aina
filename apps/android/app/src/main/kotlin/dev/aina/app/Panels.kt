package dev.aina.app

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aina.domain.Shirt
import dev.aina.domain.Category
import dev.aina.domain.Shade
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Dialogs(model: StudioModel, saved: List<String>) {
    val context = LocalContext.current
    if (model.failed) LaunchedEffect(model.failed) {
        Toast.makeText(context, R.string.failed, Toast.LENGTH_LONG).show()
        model.failed = false
    }
    val panel = model.panel ?: return
    val dismiss = { model.open(null) }
    ModalBottomSheet(onDismissRequest = dismiss, modifier = Modifier.statusBarsPadding(),
        containerColor = Paper, dragHandle = null,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(Modifier.fillMaxWidth().imePadding().verticalScroll(key(panel) { rememberScrollState() })
            .padding(horizontal = 24.dp, vertical = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            val title = when (panel) {
                Panel.WARDROBE -> R.string.collection
                Panel.REVIEW -> R.string.review
                Panel.EDITOR -> if (model.draft == null) R.string.add_item else R.string.edit_item
                Panel.LINK -> R.string.add
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(title), Modifier.weight(1f), fontSize = 23.sp,
                    fontWeight = FontWeight.SemiBold)
                Control(Mark.CLOSE, R.string.close, Modifier.testTag("cancel"), dismiss)
            }
            when (panel) {
                Panel.EDITOR -> {
                    key(model.draft?.id, model.suggestedLink) { PieceEditor(model) }
                    model.incomingLink?.let { link ->
                        val keep = { model.incomingLink = null }
                        AlertDialog(
                            onDismissRequest = keep,
                            title = { Text(stringResource(R.string.new_share)) },
                            text = { Text(stringResource(R.string.discard_note)) },
                            confirmButton = {
                                TextButton(onClick = { model.review(link) }, modifier = Modifier.testTag("replace-draft")) {
                                    Text(stringResource(R.string.open_shared))
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = keep, modifier = Modifier.testTag("keep-editing")) {
                                    Text(stringResource(R.string.keep_editing))
                                }
                            },
                        )
                    }
                }
                Panel.WARDROBE -> WardrobePanel(model, saved)
                Panel.LINK -> LinkPanel(model)
                Panel.REVIEW -> ReviewPanel(model, model.item, model.item.variant in saved)
            }
        }
    }
}

@Composable
private fun LinkPanel(model: StudioModel) {
    var value by remember { mutableStateOf("") }
    OutlinedTextField(value, { value = it.take(4097) }, modifier = Modifier.fillMaxWidth().testTag("link-input"),
        label = { Text(stringResource(R.string.paste_product)) },
        placeholder = { Text("https://www.musinsa.com/products/…") },
        supportingText = { Text(stringResource(R.string.link_help)) },
        maxLines = 4,
        isError = model.message != 0)
    if (model.message != 0) Text(stringResource(model.message), color = MaterialTheme.colorScheme.error)
    Primary(R.string.open, Modifier.testTag("review-link"), click = { model.review(value) })
    Text(stringResource(R.string.sample), color = Muted)
    for (shirt in model.shirts) {
        Row(Modifier.fillMaxWidth().clickable { model.review(shirt.url) },
            verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(shirt.photoRes), null, Modifier.size(60.dp))
            Text(stringResource(shirt.swatch) + " · " + stringResource(shirt.label),
                Modifier.weight(1f).padding(horizontal = 14.dp), fontSize = 16.sp)
            Symbol(Mark.RIGHT)
        }
    }
}

@Composable
private fun ReviewPanel(model: StudioModel, shirt: Shirt, stored: Boolean) {
    val pieces by model.pieces.collectAsStateWithLifecycle()
    val resources = LocalContext.current.resources
    val garment by produceState<GarmentInput?>(null, shirt) {
        value = withContext(Dispatchers.IO) {
            garmentInput(android.graphics.BitmapFactory.decodeResource(resources, shirt.photoRes))
        }
    }
    Row(Modifier.fillMaxWidth().background(Color(0xffefeee8), RoundedCornerShape(16.dp)).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(shirt.photoRes), null, Modifier.size(104.dp))
        Column(Modifier.padding(start = 16.dp)) {
            Text(stringResource(R.string.demo), color = Accent, fontSize = 13.sp)
            Text(stringResource(shirt.label), fontWeight = FontWeight.Medium, fontSize = 20.sp)
            Text(stringResource(shirt.swatch) + "  ·  " + String.format(Locale.KOREA, "₩%,d", shirt.priceKrw))
        }
    }
    Text(stringResource(R.string.origin), color = Muted, fontSize = 14.sp)
    garment?.let { TryPhotoButton(it.thumbnail, it.detail, Category.TOP) }
    SizeComparison(Category.TOP, false, pieces, demoTable = shirt.sizeTable)
    Text(stringResource(R.string.fit))
    if (model.look.shade != null) Text(stringResource(R.string.preview_only), color = Accent)
    Primary(R.string.preview, Modifier.testTag("preview"), { model.preview(shirt) })
    TextButton(onClick = {
        if (!stored) model.save(shirt)
        model.open(Panel.WARDROBE)
    }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(if (stored) R.string.saved else R.string.save)) }
}

@Composable
private fun WardrobePanel(model: StudioModel, saved: List<String>) {
    val context = LocalContext.current
    val pieces by model.pieces.collectAsStateWithLifecycle()
    val shadeNames = shadeIndex()
    var query by rememberSaveable { mutableStateOf("") }
    var filter by rememberSaveable { mutableStateOf<Boolean?>(null) }
    var confirm by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            val ok = withContext(Dispatchers.IO) {
                runCatching {
                    val items = JSONArray()
                    pieces.forEach { item ->
                        items.put(JSONObject().put("id", item.id).put("title", item.title)
                            .put("category", item.category.name).put("color", item.color)
                            .put("owned", item.owned).put("link", item.link ?: JSONObject.NULL)
                            .put("flatWidthCm", item.measurement?.width)
                            .put("lengthCm", item.measurement?.length)
                            .put("sizeTable", item.sizeTable.ifEmpty { null }))
                    }
                    val previews = JSONArray()
                    val variants = JSONArray()
                    for (key in saved) {
                        val look = model.restoreLook(key) ?: continue
                        if (look.shade == null) variants.put(look.shirt.variant)
                        else previews.put(JSONObject().put("baseVariant", look.shirt.variant)
                            .put("shade", look.shade?.name))
                    }
                    val json = JSONObject().put("version", 4).put("savedVariants", variants)
                        .put("colorPreviews", previews)
                        .put("items", items)
                    checkNotNull(context.contentResolver.openOutputStream(uri)).bufferedWriter().use {
                        it.write(json.toString(2))
                    }
                }.isSuccess
            }
            Toast.makeText(context, if (ok) R.string.exported else R.string.failed, Toast.LENGTH_LONG).show()
        }
    }
    val owned = pieces.count { it.owned }
    Text(stringResource(R.string.closet_count, owned, pieces.size - owned, saved.size),
        color = Accent, style = MaterialTheme.typography.labelLarge)
    Primary(R.string.add_item, Modifier.testTag("add-item"), { model.edit() })
    if (saved.isEmpty() && pieces.isEmpty()) Text(stringResource(R.string.empty))
    if (pieces.isNotEmpty()) {
        OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth().testTag("piece-search"),
            placeholder = { Text(stringResource(R.string.search)) }, singleLine = true, shape = RoundedCornerShape(16.dp))
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            for ((value, label) in listOf(null to R.string.everything, true to R.string.owned, false to R.string.wish)) {
                FilterChip(filter == value, { filter = value }, { Text(stringResource(label)) })
            }
        }
        val matches = pieces.filter { it.matches(query, filter) }
        if (matches.isEmpty()) Text(stringResource(R.string.none), color = Muted)
        for (item in matches) key(item.id) {
            Row(Modifier.fillMaxWidth().background(Color(0xfff4f3ee), RoundedCornerShape(18.dp))
                .clickable { model.edit(item) }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                Thumbnail(item.thumbnail, Modifier.size(72.dp))
                Column(Modifier.weight(1f).padding(horizontal = 14.dp)) {
                    Text(item.title, fontWeight = FontWeight.SemiBold)
                    Text(listOf(stringResource(item.category.label), item.color,
                        stringResource(if (item.owned) R.string.owned else R.string.wish))
                        .filter { it.isNotBlank() }.joinToString(" · "), color = Muted, fontSize = 13.sp)
                    if (item.category == Category.TOP) shadeNames[item.color.trim().lowercase()]?.let { hue ->
                        TextButton(onClick = { model.preview(model.selected, hue) },
                            contentPadding = PaddingValues(horizontal = 2.dp), modifier = Modifier.testTag("try-${item.id}")) {
                            Box(Modifier.size(14.dp).background(hue.paint, RoundedCornerShape(8.dp)))
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.try_color))
                        }
                    }
                }
                Symbol(Mark.RIGHT, 18)
            }
        }
    }
    Text(stringResource(R.string.item_note), color = Muted, fontSize = 13.sp)
    if (saved.isNotEmpty()) Text(stringResource(R.string.demo_looks), fontWeight = FontWeight.SemiBold)
    for (variant in saved) {
        val look = model.restoreLook(variant) ?: continue
        val shirt = look.shirt
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f).clickable { model.preview(shirt, look.shade) }, verticalAlignment = Alignment.CenterVertically) {
                Garment(shirt.navy, Modifier.size(68.dp), look.shade?.paint)
                Column(Modifier.padding(horizontal = 14.dp)) {
                    Text(stringResource(shirt.label), fontWeight = FontWeight.SemiBold)
                    Text(look.shade?.labelText() ?: stringResource(shirt.swatch), color = Muted)
                }
            }
            Control(Mark.DELETE, R.string.remove) { model.remove(variant) }
        }
    }
    Text(stringResource(R.string.local), color = Muted)
    if (saved.isNotEmpty() || pieces.isNotEmpty()) Text(stringResource(R.string.export_note), color = Muted, fontSize = 13.sp)
    if (saved.isNotEmpty() || pieces.isNotEmpty()) Row {
        TextButton(onClick = { export.launch("aina-outfits.json") }) { Text(stringResource(R.string.export)) }
        Spacer(Modifier.weight(1f))
        TextButton(onClick = { confirm = true }) { Text(stringResource(R.string.clear)) }
    }
    if (confirm) AlertDialog(
        onDismissRequest = { confirm = false },
        text = { Text(stringResource(R.string.confirm)) },
        confirmButton = { TextButton(onClick = { model.clear(); confirm = false }) { Text(stringResource(R.string.clear)) } },
        dismissButton = { TextButton(onClick = { confirm = false }) { Text(stringResource(R.string.cancel)) } }
    )
}
