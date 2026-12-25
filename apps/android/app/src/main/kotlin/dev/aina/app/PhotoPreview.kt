package dev.aina.app

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.Rect
import android.graphics.RectF
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.SecureFlagPolicy
import androidx.core.graphics.createBitmap
import androidx.core.graphics.scale
import androidx.lifecycle.compose.LifecycleStartEffect
import dev.aina.domain.GarmentPhotoModel
import dev.aina.domain.Category
import dev.aina.domain.PhotoPlacement
import dev.aina.domain.suggestPlacement
import dev.aina.domain.LayerQuad
import dev.aina.domain.visibleBounds
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private class PreviewLayers(val base: ImageBitmap, val garment: ImageBitmap, val separated: Boolean,
    val placement: PhotoPlacement?)

private class Reference(val uri: Uri? = null, val picture: Bitmap? = null)

private fun initialPlacement(photo: Bitmap, category: Category?): PhotoPlacement? {
    val longest = maxOf(192, photo.width, photo.height)
    val w = (photo.width * 192 / longest).coerceAtLeast(1)
    val h = (photo.height * 192 / longest).coerceAtLeast(1)
    val small = photo.scale(w, h, true)
    val pixels = IntArray(w * h)
    small.getPixels(pixels, 0, w, 0, 0, w, h)
    if (small !== photo) small.recycle()
    return suggestPlacement(pixels, w, h, category)
}

internal class GarmentLayer(val bitmap: Bitmap, val separated: Boolean)

internal fun garmentLayer(bytes: ByteArray, detail: Bitmap?): GarmentLayer {
    val item = requireNotNull(BitmapFactory.decodeByteArray(bytes, 0, bytes.size))
    val w = item.width
    val h = item.height
    val pixels = IntArray(w * h)
    item.getPixels(pixels, 0, w, 0, 0, w, h)
    val foreground = GarmentPhotoModel.cutout(pixels, w, h)
    if (foreground == null) {
        if (detail != null) item.recycle()
        return GarmentLayer(detail ?: item, false)
    }
    item.recycle()
    val crop = requireNotNull(visibleBounds(foreground, w, h))
    val mask = Bitmap.createBitmap(foreground, crop.y * w + crop.x, w,
        crop.width, crop.height, Bitmap.Config.ARGB_8888)
    if (detail == null) return GarmentLayer(mask, true)

    // Scale the mask, never the thumbnail's colors. The original pixels
    // preserve small lettering and patterns inside the cutout.
    val left = crop.x * detail.width / w
    val top = crop.y * detail.height / h
    val right = (crop.x + crop.width) * detail.width / w
    val bottom = (crop.y + crop.height) * detail.height / h
    val layer = createBitmap(right - left, bottom - top)
    val canvas = android.graphics.Canvas(layer)
    val paint = Paint(Paint.FILTER_BITMAP_FLAG)
    canvas.drawBitmap(mask, null, Rect(0, 0, layer.width, layer.height), paint)
    mask.recycle()
    paint.xfermode = PorterDuffXfermode(PorterDuff.Mode.SRC_IN)
    canvas.drawBitmap(detail, Rect(left, top, right, bottom), Rect(0, 0, layer.width, layer.height), paint)
    return GarmentLayer(layer, true)
}

@Composable
internal fun TryPhotoButton(garment: ByteArray, detail: Bitmap?, category: Category?) {
    // No saved state for the personal photo, URI or overlay controls.
    var reference by remember { mutableStateOf<Reference?>(null) }
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        reference = uri?.let { Reference(uri = it) }
    }
    Column {
        Text(stringResource(R.string.photo_preview), style = MaterialTheme.typography.titleMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            CaptureButton(R.string.capture_self) { reference = Reference(picture = it) }
            OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
                modifier = Modifier.weight(1f).testTag("try-photo")) {
                Text(stringResource(R.string.try_photo))
            }
        }
        Text(stringResource(R.string.photo_privacy), style = MaterialTheme.typography.bodySmall, color = Muted)
    }
    reference?.let { input ->
        val close = { reference = null }
        LifecycleStartEffect(input) { onStopOrDispose { close() } }
        Dialog(close, properties = DialogProperties(usePlatformDefaultWidth = false, securePolicy = SecureFlagPolicy.SecureOn)) {
            val resolver = LocalContext.current.contentResolver
            var layers by remember(input) { mutableStateOf<PreviewLayers?>(null) }
            var failed by remember(input) { mutableStateOf(false) }
            LaunchedEffect(input) {
                layers = withContext(Dispatchers.IO) {
                    runCatching {
                        val photo = input.picture ?: decodeLocalPhoto(resolver, requireNotNull(input.uri), 1280)
                        val layer = garmentLayer(garment, detail)
                        PreviewLayers(photo.asImageBitmap(), layer.bitmap.asImageBitmap(), layer.separated,
                            if (layer.separated) initialPlacement(photo, category) else null)
                    }.getOrNull()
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

private class Placement(
    width: Float, height: Float, base: ImageBitmap, layer: ImageBitmap,
    center: Offset, scale: Float, angle: Float,
) {
    private val fit = minOf(width / base.width, height / base.height)
    val w = base.width * fit
    val h = base.height * fit
    val x = (width - w) / 2
    val y = (height - h) / 2
    val pivot = Offset(x + center.x * w, y + center.y * h)
    private val factor = scale * minOf(w, h) / maxOf(layer.width, layer.height)
    private val dw = layer.width * factor
    private val dh = layer.height * factor
    private val radians = Math.toRadians(angle.toDouble())
    private val c = cos(radians).toFloat()
    private val s = sin(radians).toFloat()

    fun corners(quad: LayerQuad) = quad.points.map {
        pivot + Offset((it.x - .5f) * dw, (it.y - .5f) * dh)
    }

    fun unrotate(point: Offset): Offset {
        val delta = point - pivot
        return pivot + Offset(c * delta.x + s * delta.y, -s * delta.x + c * delta.y)
    }

    fun drag(quad: LayerQuad, index: Int, delta: Offset): LayerQuad {
        val p = quad.points[index]
        return quad.move(index, p.x + (c * delta.x + s * delta.y) / dw,
            p.y + (c * delta.y - s * delta.x) / dh)
    }
}

private enum class PhotoTool { MOVE, CORNERS, REVEAL }

@Composable
private fun PhotoToolLabel(shortLabel: Int, action: Int) {
    val label = stringResource(action)
    Text(stringResource(shortLabel), Modifier.clearAndSetSemantics { contentDescription = label })
}

@Composable
private fun ColumnScope.PhotoCanvas(layers: PreviewLayers) {
    val start = layers.placement?.let { Offset(it.centerX, it.centerY) } ?: Offset(.5f, .45f)
    val span = layers.placement?.span ?: .56f
    var center by remember { mutableStateOf(start) }
    var scale by remember { mutableFloatStateOf(span) }
    var angle by remember { mutableFloatStateOf(0f) }
    var visible by remember { mutableStateOf(true) }
    val base = layers.base
    val layer = layers.garment
    var quad by remember { mutableStateOf(LayerQuad()) }
    var tool by remember(base) { mutableStateOf(PhotoTool.MOVE) }
    val editing = tool == PhotoTool.CORNERS
    val revealing = tool == PhotoTool.REVEAL
    val foreground = remember(base) { PhotoForeground() }
    var radius by remember { mutableFloatStateOf(.035f) }
    val paint = remember { Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG) }
    val matrix = remember { Matrix() }
    val source = remember(layer) {
        val w = layer.width.toFloat()
        val h = layer.height.toFloat()
        floatArrayOf(0f, 0f, w, 0f, w, h, 0f, h)
    }
    val description = stringResource(when {
        !visible -> R.string.photo_original_short
        layers.separated -> R.string.photo_cut
        else -> R.string.photo_full
    })
    Canvas(Modifier.fillMaxWidth().weight(1f).background(Paper, RoundedCornerShape(16.dp))
        .testTag("photo-canvas").semantics { contentDescription = description }
        .pointerInput(base, visible, tool, radius) {
            if (!visible) return@pointerInput
            if (revealing) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val frame = Placement(size.width.toFloat(), size.height.toFloat(), base, layer, center, scale, angle)
                    down.consume()
                    foreground.begin((down.position.x - frame.x) / frame.w, (down.position.y - frame.y) / frame.h, radius)
                    while (true) {
                        val touch = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                        if (!touch.pressed) break
                        touch.consume()
                        foreground.extend((touch.position.x - frame.x) / frame.w, (touch.position.y - frame.y) / frame.h)
                    }
                }
            } else if (editing) {
                var active = -1
                val placement = Placement(size.width.toFloat(), size.height.toFloat(), base, layer, center, scale, angle)
                detectDragGestures(
                    onDragStart = { touch ->
                        val corners = placement.corners(quad)
                        val point = placement.unrotate(touch)
                        val nearest = corners.indices.minBy { (point - corners[it]).getDistance() }
                        active = if ((point - corners[nearest]).getDistance() <= 36.dp.toPx()) nearest else -1
                    },
                    onDrag = { change, delta ->
                        if (active >= 0) {
                            change.consume()
                            quad = placement.drag(quad, active, delta)
                        }
                    },
                )
            } else detectTransformGestures { _, pan, zoom, rotation ->
                val fit = minOf(size.width.toFloat() / base.width, size.height.toFloat() / base.height)
                center = Offset((center.x + pan.x / (base.width * fit)).coerceIn(0f, 1f),
                    (center.y + pan.y / (base.height * fit)).coerceIn(0f, 1f))
                scale = (scale * zoom).coerceIn(.08f, 1.6f)
                angle = (angle + rotation).coerceIn(-90f, 90f)
            }
        }) {
        val frame = Placement(size.width, size.height, base, layer, center, scale, angle)
        drawImage(base, dstOffset = IntOffset(frame.x.roundToInt(), frame.y.roundToInt()),
            dstSize = IntSize(frame.w.roundToInt(), frame.h.roundToInt()))
        if (visible) {
            val points = frame.corners(quad)
            val target = FloatArray(8) { i -> if (i % 2 == 0) points[i / 2].x else points[i / 2].y }
            if (matrix.setPolyToPoly(source, 0, target, 0, 4)) {
                clipRect(frame.x, frame.y, frame.x + frame.w, frame.y + frame.h) {
                    drawIntoCanvas {
                        val canvas = it.nativeCanvas
                        val area = RectF(frame.x, frame.y, frame.x + frame.w, frame.y + frame.h)
                        foreground.draw(canvas, area) {
                            val saved = canvas.save()
                            try {
                                canvas.rotate(angle, frame.pivot.x, frame.pivot.y)
                                canvas.drawBitmap(layer.asAndroidBitmap(), matrix, paint)
                            } finally {
                                canvas.restoreToCount(saved)
                            }
                        }
                    }
                }
            }
            if (editing) rotate(angle, frame.pivot) {
                points.forEachIndexed { i, point ->
                    drawLine(Paper, point, points[(i + 1) % 4], 1.5.dp.toPx())
                }
                for (point in points) {
                    drawCircle(Paper, 10.dp.toPx(), point)
                    drawCircle(Accent, 7.dp.toPx(), point)
                }
            }
        }
    }
    Text(stringResource(when {
        !visible -> R.string.photo_comparing
        revealing -> R.string.photo_reveal_help
        editing -> R.string.photo_guide
        layers.placement != null -> R.string.auto_position
        layers.separated -> R.string.photo_move
        else -> R.string.photo_fallback
    }), color = Muted, style = MaterialTheme.typography.bodySmall)
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (revealing) {
            Text(stringResource(R.string.photo_brush), style = MaterialTheme.typography.labelLarge)
            Slider(radius, { radius = it }, Modifier.weight(1f).padding(horizontal = 12.dp),
                enabled = visible, valueRange = PhotoForeground.BRUSH_RANGE)
            TextButton(foreground::undo, Modifier.testTag("photo-undo"), enabled = visible && foreground.canUndo) {
                Text(stringResource(R.string.photo_undo))
            }
        } else {
            Text(stringResource(R.string.photo_size), style = MaterialTheme.typography.labelLarge)
            Slider(scale, { scale = it }, Modifier.weight(1f).padding(horizontal = 12.dp),
                enabled = visible && !editing, valueRange = .08f..1.6f)
            TextButton({
                scale = span
                angle = 0f
                center = start
                visible = true
                tool = PhotoTool.MOVE
                quad = LayerQuad()
                foreground.clear()
            }) {
                Text(stringResource(R.string.photo_reset))
            }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        val padding = PaddingValues(horizontal = 6.dp, vertical = 8.dp)
        if (layers.separated) {
            FilledTonalButton({ tool = if (editing) PhotoTool.MOVE else PhotoTool.CORNERS },
                Modifier.weight(1f).testTag("photo-align"), enabled = visible, contentPadding = padding) {
                if (editing) Text(stringResource(R.string.photo_done))
                else PhotoToolLabel(R.string.photo_corners_short, R.string.photo_align)
            }
            FilledTonalButton({ tool = if (revealing) PhotoTool.MOVE else PhotoTool.REVEAL },
                Modifier.weight(1f).testTag("photo-reveal"), enabled = visible, contentPadding = padding) {
                Text(stringResource(if (revealing) R.string.photo_done else R.string.photo_reveal))
            }
        }
        OutlinedButton({ visible = !visible }, Modifier.weight(1f).testTag("photo-compare"), contentPadding = padding) {
            if (visible) PhotoToolLabel(R.string.photo_original_short, R.string.photo_original)
            else PhotoToolLabel(R.string.photo_clothing_short, R.string.photo_show)
        }
    }
}
