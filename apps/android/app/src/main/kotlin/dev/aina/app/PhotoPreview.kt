package dev.aina.app

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.aina.domain.GarmentPhotoModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

private class PreviewLayers(val base: ImageBitmap, val garment: ImageBitmap, val separated: Boolean)

private fun garmentLayer(photo: Bitmap, bytes: ByteArray): PreviewLayers {
    val item = requireNotNull(BitmapFactory.decodeByteArray(bytes, 0, bytes.size))
    val w = item.width
    val h = item.height
    val pixels = IntArray(w * h)
    item.getPixels(pixels, 0, w, 0, 0, w, h)
    val foreground = GarmentPhotoModel.cutout(pixels, w, h)
    val layer = if (foreground == null) item else {
        val cut = Bitmap.createBitmap(foreground, w, h, Bitmap.Config.ARGB_8888)
        item.recycle()
        cut
    }
    return PreviewLayers(photo.asImageBitmap(), layer.asImageBitmap(), foreground != null)
}

@Composable
internal fun TryPhotoButton(garment: ByteArray) {
    // No saved state for the personal photo, URI or overlay controls.
    var reference by remember { mutableStateOf<Uri?>(null) }
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { reference = it }
    Column {
        OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
            modifier = Modifier.fillMaxWidth().testTag("try-photo")) {
            Text(stringResource(R.string.try_photo))
        }
        Text(stringResource(R.string.photo_privacy), style = MaterialTheme.typography.bodySmall, color = Muted)
    }
    reference?.let { uri ->
        val close = { reference = null }
        LifecycleStartEffect(uri) { onStopOrDispose { close() } }
        Dialog(close, properties = DialogProperties(usePlatformDefaultWidth = false, securePolicy = SecureFlagPolicy.SecureOn)) {
            val resolver = LocalContext.current.contentResolver
            var layers by remember(uri) { mutableStateOf<PreviewLayers?>(null) }
            var failed by remember(uri) { mutableStateOf(false) }
            LaunchedEffect(uri) {
                layers = withContext(Dispatchers.IO) {
                    runCatching { garmentLayer(decodeLocalPhoto(resolver, uri, 1280), garment) }.getOrNull()
                }
                failed = layers == null
            }
            Surface(Modifier.fillMaxWidth(.95f).fillMaxHeight(.92f), color = Paper,
                shape = RoundedCornerShape(24.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(stringResource(R.string.photo_preview), style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.weight(1f))
                        Control(Mark.CLOSE, R.string.close, Modifier.testTag("close-photo"), close)
                    }
                    val images = layers
                    when {
                        failed -> Text(stringResource(R.string.photo_fail))
                        images == null -> LinearProgressIndicator(Modifier.fillMaxWidth())
                        else -> PhotoCanvas(images)
                    }
                }
            }
        }
    }
}

@Composable
private fun ColumnScope.PhotoCanvas(layers: PreviewLayers) {
    var center by remember { mutableStateOf(Offset(.5f, .45f)) }
    var scale by remember { mutableFloatStateOf(.56f) }
    var angle by remember { mutableFloatStateOf(0f) }
    var visible by remember { mutableStateOf(true) }
    val base = layers.base
    val layer = layers.garment
    val description = stringResource(if (layers.separated) R.string.photo_cut else R.string.photo_full)
    Canvas(Modifier.fillMaxWidth().weight(1f).background(Paper, RoundedCornerShape(16.dp))
        .testTag("photo-canvas").semantics { contentDescription = description }
        .pointerInput(base, visible) {
            if (visible) detectTransformGestures { _, pan, zoom, rotation ->
                val fit = minOf(size.width.toFloat() / base.width, size.height.toFloat() / base.height)
                center = Offset((center.x + pan.x / (base.width * fit)).coerceIn(0f, 1f),
                    (center.y + pan.y / (base.height * fit)).coerceIn(0f, 1f))
                scale = (scale * zoom).coerceIn(.08f, 1.6f)
                angle = (angle + rotation).coerceIn(-90f, 90f)
            }
        }) {
        val fit = minOf(size.width / base.width, size.height / base.height)
        val w = base.width * fit
        val h = base.height * fit
        val x = (size.width - w) / 2
        val y = (size.height - h) / 2
        drawImage(base, dstOffset = IntOffset(x.roundToInt(), y.roundToInt()),
            dstSize = IntSize(w.roundToInt(), h.roundToInt()))
        if (visible) {
            val position = Offset(x + center.x * w, y + center.y * h)
            val factor = scale * minOf(w, h) / maxOf(layer.width, layer.height)
            val dw = (layer.width * factor).roundToInt().coerceAtLeast(1)
            val dh = (layer.height * factor).roundToInt().coerceAtLeast(1)
            clipRect(x, y, x + w, y + h) {
                rotate(angle, position) {
                    drawImage(layer, dstOffset = IntOffset(position.x.roundToInt() - dw/2, position.y.roundToInt() - dh/2),
                        dstSize = IntSize(dw, dh))
                }
            }
        }
    }
    Text(stringResource(if (layers.separated) R.string.photo_move else R.string.photo_fallback),
        color = Muted, style = MaterialTheme.typography.bodySmall)
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(stringResource(R.string.photo_size), style = MaterialTheme.typography.labelLarge)
        Slider(scale, { scale = it }, Modifier.weight(1f).padding(horizontal = 12.dp), enabled = visible,
            valueRange = .08f..1.6f)
        TextButton({ scale = .56f; angle = 0f; center = Offset(.5f, .45f); visible = true }) {
            Text(stringResource(R.string.photo_reset))
        }
    }
    OutlinedButton({ visible = !visible }, Modifier.fillMaxWidth().testTag("photo-compare")) {
        Text(stringResource(if (visible) R.string.photo_original else R.string.photo_show))
    }
}
