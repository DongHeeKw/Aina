package dev.aina.app

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.core.graphics.scale
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.TakePicturePreview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aina.domain.Category
import dev.aina.domain.GarmentHints
import dev.aina.domain.GarmentPhotoModel
import dev.aina.domain.PhotoHints
import dev.aina.domain.PhotoIssue
import dev.aina.domain.Piece
import dev.aina.domain.Market
import dev.aina.domain.shoppingShare
import java.io.ByteArrayOutputStream
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal val Category.label get() = when (this) {
    Category.TOP -> R.string.tops
    Category.BOTTOM -> R.string.bottom
    Category.OUTER -> R.string.outer
    Category.ONE_PIECE -> R.string.one_piece
    Category.SHOES -> R.string.shoes
    Category.ACCESSORY -> R.string.accessory
}

internal fun decodeLocalPhoto(resolver: ContentResolver, uri: Uri, limit: Int): Bitmap {
    return if (Build.VERSION.SDK_INT >= 28) {
        ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri)) { decoder, info, _ ->
            val size = info.size
            val longest = maxOf(size.width, size.height)
            require(longest in 1..20000)
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            if (longest > limit) decoder.setTargetSize(
                (size.width * limit / longest).coerceAtLeast(1),
                (size.height * limit / longest).coerceAtLeast(1),
            )
        }
    } else {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
        val longest = maxOf(options.outWidth, options.outHeight)
        require(longest in 1..20000)
        options.inJustDecodeBounds = false
        while (longest / options.inSampleSize.coerceAtLeast(1) > limit) {
            options.inSampleSize = options.inSampleSize.coerceAtLeast(1) * 2
        }
        requireNotNull(resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) })
    }
}

internal class GarmentInput(val thumbnail: ByteArray, val detail: Bitmap)

// Read the picker grant once. Only the small JPEG enters saved state or Room.
internal fun readGarment(resolver: ContentResolver, uri: Uri): GarmentInput =
    garmentInput(decodeLocalPhoto(resolver, uri, 1280))

internal fun garmentInput(detail: Bitmap): GarmentInput {
    val longest = maxOf(320, detail.width, detail.height)
    val small = detail.scale((detail.width * 320 / longest).coerceAtLeast(1),
        (detail.height * 320 / longest).coerceAtLeast(1), true)
    try {
        val bytes = ByteArrayOutputStream()
        check(small.compress(Bitmap.CompressFormat.JPEG, 84, bytes))
        require(bytes.size() in 1..131072)
        return GarmentInput(bytes.toByteArray(), detail)
    } finally {
        if (small !== detail) small.recycle()
    }
}

/** The camera returns a small in-memory bitmap. Never grant storage access or write a portrait file. */
@Composable
internal fun CaptureButton(label: Int, enabled: Boolean = true, onPicture: (Bitmap) -> Unit) {
    val camera = rememberLauncherForActivityResult(TakePicturePreview()) { image ->
        image?.let(onPicture)
    }
    var unavailable by remember { mutableStateOf(false) }
    TextButton(onClick = {
        try {
            camera.launch(null)
        } catch (_: android.content.ActivityNotFoundException) {
            unavailable = true
        } catch (_: SecurityException) {
            unavailable = true
        }
    }, enabled = enabled, modifier = Modifier.testTag("capture-" + label)) {
        Symbol(Mark.CAMERA, 18, Accent)
        Spacer(Modifier.width(7.dp))
        Text(stringResource(label))
    }
    if (unavailable) Text(stringResource(R.string.no_camera), style = MaterialTheme.typography.bodySmall, color = Muted)
}

private fun suggestPhoto(bytes: ByteArray): PhotoHints? {
    val image = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
    try {
        val scale = maxOf(64, image.width, image.height)
        val width = (image.width * 64 / scale).coerceAtLeast(1)
        val height = (image.height * 64 / scale).coerceAtLeast(1)
        val pixels = IntArray(width * height)
        val small = image.scale(width, height, true)
        try {
            small.getPixels(pixels, 0, width, 0, 0, width, height)
        } finally {
            if (small !== image) small.recycle()
        }
        return GarmentPhotoModel.analyze(pixels, width, height)
    } finally {
        image.recycle()
    }
}

@Composable
internal fun Thumbnail(bytes: ByteArray?, modifier: Modifier) {
    val image = remember(bytes) { bytes?.let { BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap() } }
    Box(modifier.clip(RoundedCornerShape(14.dp)).background(Color(0xffefeee8)), contentAlignment = Alignment.Center) {
        if (image == null) Symbol(Mark.HANGER, 28, Muted)
        else Image(image, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PieceEditor(model: StudioModel) {
    val original = model.draft
    val pieces by model.pieces.collectAsStateWithLifecycle()
    val resolver = LocalContext.current.contentResolver
    val scope = rememberCoroutineScope()
    val id = rememberSaveable { original?.id ?: UUID.randomUUID().toString() }
    var name by rememberSaveable { mutableStateOf(original?.title ?: model.sharedProduct?.title.orEmpty()) }
    var color by rememberSaveable { mutableStateOf(original?.color.orEmpty()) }
    // Initialize only once. Typing a different name or selecting a photo
    // later must never override the user's category choice.
    var category by rememberSaveable {
        val share = model.sharedProduct
        mutableStateOf(original?.category ?: if (share == null) Category.TOP else GarmentHints.category(share.title))
    }
    var owned by rememberSaveable { mutableStateOf(original?.owned ?: model.suggestedLink.isBlank()) }
    var link by rememberSaveable { mutableStateOf(original?.link ?: model.suggestedLink) }
    var photo by rememberSaveable { mutableStateOf(original?.thumbnail) }
    var detail by remember { mutableStateOf<Bitmap?>(null) }
    var reading by remember { mutableStateOf(false) }
    var error by remember { mutableIntStateOf(0) }
    var duplicate by remember { mutableStateOf<Piece?>(null) }
    var deleting by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            reading = true
            error = 0
            withContext(Dispatchers.IO) { runCatching { readGarment(resolver, uri) } }
                .onSuccess { selection ->
                    detail = selection.detail
                    photo = selection.thumbnail
                }.onFailure { error = R.string.photo_fail }
            reading = false
        }
    }
    val product = remember(link) { shoppingShare(link) }
    if (product != null) {
        Column(Modifier.fillMaxWidth().background(Blush, RoundedCornerShape(16.dp)).padding(14.dp)) {
            val source = when (product.market) {
                Market.NAVER -> stringResource(R.string.naver_source, product.store, product.productId)
                Market.MUSINSA -> stringResource(R.string.musinsa_source, product.productId)
            }
            Text(source, modifier = Modifier.testTag("product-source"),
                color = Accent, fontWeight = FontWeight.SemiBold)
            Text(stringResource(R.string.share_note), color = Muted, style = MaterialTheme.typography.bodySmall)
        }
    } else if (model.suggestedLink.isNotEmpty()) Text(stringResource(R.string.link_note), color = Muted)
    Row(Modifier.fillMaxWidth().background(Color(0xfff4f3ee), RoundedCornerShape(22.dp)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Thumbnail(photo, Modifier.size(112.dp))
        Column(Modifier.padding(start = 12.dp)) {
            CaptureButton(R.string.capture_garment, !reading) { bitmap ->
                scope.launch {
                    reading = true
                    error = 0
                    withContext(Dispatchers.Default) { runCatching { garmentInput(bitmap) } }
                        .onSuccess { detail = it.detail; photo = it.thumbnail }
                        .onFailure { error = R.string.photo_fail }
                    reading = false
                }
            }
            TextButton(
                onClick = { picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
                enabled = !reading,
            ) { Text(stringResource(if (photo == null) R.string.add_photo else R.string.change_photo)) }
            if (photo != null) TextButton(onClick = { photo = null; detail = null }, enabled = !reading) { Text(stringResource(R.string.remove_photo)) }
            else Text(stringResource(R.string.photo_hint), color = Muted, style = MaterialTheme.typography.bodySmall)
        }
    }
    photo?.let { garment -> key(garment) { TryPhotoButton(garment, detail, category) } }
    if (reading) LinearProgressIndicator(Modifier.fillMaxWidth())
    val size = SizeComparison(category, owned, pieces, original, model.sharedProduct?.sizeTable.orEmpty())
    OutlinedTextField(name, { name = it.take(80) }, Modifier.fillMaxWidth().testTag("piece-name"),
        label = { Text(stringResource(R.string.name)) }, singleLine = true, shape = RoundedCornerShape(14.dp))
    val namedCategory = remember(name) { GarmentHints.category(name) }
    val hints by key(photo) {
        produceState<PhotoHints?>(null) {
            val bytes = photo ?: return@produceState
            value = withContext(Dispatchers.Default) { suggestPhoto(bytes) }
        }
    }
    val suggestedCategory = namedCategory ?: hints?.category
    val shade = hints?.shade
    if (suggestedCategory != null || shade != null) {
        Column(Modifier.fillMaxWidth().background(Blush, RoundedCornerShape(18.dp)).padding(14.dp)) {
            val title = when {
                namedCategory == null -> R.string.photo_suggestions
                shade != null -> R.string.combined_suggestions
                else -> R.string.suggestions
            }
            Text(stringResource(title), color = Ink, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                suggestedCategory?.let { suggestion ->
                    FilterChip(category == suggestion, { category = suggestion },
                        { Text(stringResource(suggestion.label)) }, Modifier.testTag("hint-category"),
                        leadingIcon = { if (category == suggestion) Symbol(Mark.CHECK, 16, Accent) })
                }
                shade?.let { hue ->
                    val tag = hue.labelText()
                    FilterChip(color.equals(tag, true), { color = tag }, { Text(tag) },
                        Modifier.testTag("hint-color"), leadingIcon = {
                            Box(Modifier.size(16.dp).background(hue.paint, CircleShape)
                                .border(1.dp, Color.Black.copy(.15f), CircleShape))
                        })
                }
            }
            Text(stringResource(R.string.local_hint), color = Muted, style = MaterialTheme.typography.bodySmall)
        }
    }
    if (namedCategory == null && hints?.issue != null) {
        val tip = when (hints?.issue) {
            PhotoIssue.BACKGROUND -> R.string.photo_background
            PhotoIssue.LOW_CONTRAST -> R.string.photo_contrast
            PhotoIssue.MULTIPLE_ITEMS -> R.string.photo_multiple
            PhotoIssue.CROPPED -> R.string.photo_crop
            else -> R.string.unclear_photo
        }
        Text(stringResource(tip), color = Muted, style = MaterialTheme.typography.bodySmall)
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(owned, { owned = true }, { Text(stringResource(R.string.owned)) }, Modifier.testTag("owned"))
        FilterChip(!owned, { owned = false }, { Text(stringResource(R.string.wish)) }, Modifier.testTag("wish"))
    }
    Column {
        Text(stringResource(if (category == null) R.string.choose_category else R.string.category),
            color = Muted, fontSize = 13.sp)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Category.entries.forEach { value ->
                FilterChip(category == value, { category = value }, { Text(stringResource(value.label)) },
                    Modifier.testTag("category-$value"))
            }
        }
    }
    OutlinedTextField(color, { color = it.take(40) }, Modifier.fillMaxWidth(),
        label = { Text(stringResource(R.string.color)) }, singleLine = true, shape = RoundedCornerShape(14.dp))
    OutlinedTextField(link, { link = it.take(4097) }, Modifier.fillMaxWidth().testTag("piece-link"),
        label = { Text(stringResource(R.string.item_link)) }, singleLine = true, shape = RoundedCornerShape(14.dp))
    if (error != 0) Text(stringResource(error), color = MaterialTheme.colorScheme.error)
    Primary(R.string.item_save, Modifier.testTag("piece-save"), click = {
        val item = runCatching {
            Piece.create(name, requireNotNull(category), color, owned, product?.url ?: link, id, photo)
                .copy(measurement = size.measurement, sizeTable = size.table)
        }.getOrNull()
        when {
            item == null -> error = R.string.fields_invalid
            model.pieces.value.any { item.duplicates(it) } -> duplicate = item
            else -> model.store(item)
        }
    }, enabled = category != null && size.valid && !reading && !model.saving)
    if (original != null) TextButton(onClick = { deleting = true }, modifier = Modifier.testTag("piece-remove")) {
        Text(stringResource(R.string.remove_item), color = MaterialTheme.colorScheme.error)
    }
    if (deleting || duplicate != null) {
        val dismiss = { deleting = false; duplicate = null }
        AlertDialog(
            onDismissRequest = dismiss,
            text = { Text(stringResource(if (deleting) R.string.delete_note else R.string.duplicate)) },
            confirmButton = {
                TextButton(onClick = {
                    if (deleting) model.removePiece(id) else model.store(requireNotNull(duplicate))
                    dismiss()
                }, modifier = Modifier.testTag("confirm-piece")) {
                    Text(stringResource(if (deleting) R.string.remove_item else R.string.save_copy))
                }
            },
            dismissButton = { TextButton(onClick = dismiss) { Text(stringResource(R.string.cancel)) } },
        )
    }
}
