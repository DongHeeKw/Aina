package dev.aina.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.aina.domain.Shirt
import dev.aina.domain.Look
import dev.aina.domain.Shade
import dev.aina.rendering.RenderState
import dev.aina.rendering.StudioView

val Shirt.navy get() = color == "navy"
val Shirt.label get() = if (navy) R.string.polo else R.string.cotton
val Shirt.swatch get() = if (navy) R.string.navy else R.string.ivory
val Shade.paint get() = Color(rgb or 0xff000000.toInt())

@Composable
fun Shade.labelText(): String = stringResource(R.string.shade_names).split('|')[ordinal]

@Composable
fun Studio(model: StudioModel) {
    val saved by model.saved.collectAsStateWithLifecycle()
    val selected = model.selected
    val pieces by model.pieces.collectAsStateWithLifecycle()
    val stored = model.look.key in saved
    MaterialTheme(colorScheme = lightColorScheme(primary = Accent, surface = Paper, onSurface = Ink,
        secondaryContainer = Blush, onSecondaryContainer = Accent, primaryContainer = Blush,
        surfaceContainer = Paper, surfaceContainerHigh = Paper, surfaceVariant = Blush,
        outline = Color(0xff958781), onSurfaceVariant = Muted)) {
        BackHandler(model.inStudio && model.panel == null) { model.showStudio(false) }
        if (!model.inStudio) {
            ShoppingHome(model, pieces)
        } else {
        // A cold share opens directly in review. Avoid starting a hidden
        // GL engine until the studio is shown. Keep it alive for warm shares.
        var studioStarted by remember { mutableStateOf(false) }
        BoxWithConstraints(Modifier.fillMaxSize().background(Paper)) {
            if (!studioStarted && model.panel != null) return@BoxWithConstraints
            SideEffect { studioStarted = true }
            val landscape = maxWidth > maxHeight
            val stage = Modifier.background(
                Brush.linearGradient(listOf(Color(0xffece8df), Color(0xfff7f5f0), Color(0xffdfdcd3)))
            )
            val chooser = @Composable {
                Picker(model, stored) {
                    if (stored) model.open(Panel.WARDROBE) else model.save(selected, model.look.shade)
                }
            }
            if (landscape) {
                Row(Modifier.fillMaxSize().safeDrawingPadding()) {
                    Stage(model, saved.isNotEmpty() || pieces.isNotEmpty(), Modifier.weight(1f).then(stage))
                    Box(Modifier.weight(.87f).align(Alignment.CenterVertically)) { chooser() }
                }
            } else {
                Column(Modifier.fillMaxSize().then(stage).safeDrawingPadding()) {
                    Stage(model, saved.isNotEmpty() || pieces.isNotEmpty(), Modifier.weight(1f).fillMaxWidth())
                    Box(Modifier.fillMaxWidth().heightIn(max = this@BoxWithConstraints.maxHeight * .48f)
                        .background(Paper, RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp))) {
                        chooser()
                    }
                }
                Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                    .windowInsetsBottomHeight(WindowInsets.navigationBars).background(Paper))
            }
        }
        }
        Dialogs(model, saved)
    }
}

@Composable
fun Control(mark: Mark, label: Int, modifier: Modifier = Modifier, click: () -> Unit) {
    val description = stringResource(label)
    IconButton(onClick = click, modifier = modifier.semantics { contentDescription = description }) {
        Symbol(mark)
    }
}

@Composable
private fun Stage(model: StudioModel, hasSaved: Boolean, modifier: Modifier) {
    var angle by rememberSaveable { mutableFloatStateOf(-12f) }
    var zoom by rememberSaveable { mutableFloatStateOf(1f) }
    var state by remember { mutableStateOf(RenderState.LOADING) }
    var studioView by remember { mutableStateOf<StudioView?>(null) }
    val selected = model.selected
    val viewerLabel = stringResource(R.string.viewer)
    Column(modifier) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp).heightIn(min = 58.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Control(Mark.LEFT, R.string.home, Modifier.testTag("back-home")) { model.showStudio(false) }
            Text(stringResource(R.string.studio), fontFamily = FontFamily.Serif,
                fontSize = 23.sp, color = Ink)
            Spacer(Modifier.weight(1f))
            Control(Mark.CAMERA, R.string.add_item, Modifier.testTag("manual")) { model.edit() }
            Control(Mark.LINK, R.string.add) { model.open(Panel.LINK) }
            Box {
                Control(Mark.HANGER, R.string.collection, Modifier.testTag("wardrobe")) { model.open(Panel.WARDROBE) }
                if (hasSaved) Box(Modifier.align(Alignment.TopEnd).padding(8.dp).size(7.dp)
                    .background(Accent, CircleShape))
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth().drawBehind {
            val floor = Offset(size.width * .5f, size.height * .946f)
            val width = minOf(size.width * .78f, size.height * .84f)
            val height = size.height * .93f
            val backdrop = model.look.shade?.let { lerp(Paper, it.paint, .35f) }
                ?: if (selected.navy) Color(0xffcddad7) else Color(0xffdfcdb6)
            drawRoundRect(Brush.verticalGradient(listOf(backdrop, Color(0xfff5f3ec)), endY = height),
                topLeft = Offset((size.width - width) * .5f, size.height * .027f),
                size = Size(width, height), cornerRadius = CornerRadius(width / 2))
            if (zoom < 1.08f && state == RenderState.READY) {
                scale(1f, .137f, pivot = floor) {
                    drawCircle(Brush.radialGradient(listOf(Color(0x62282018),Color.Transparent),
                        floor, size.height * .225f), size.height * .225f, floor)
                }
            }
        }.pointerInput(Unit) {
            detectTransformGestures { _, pan, scale, _ ->
                angle = (angle + pan.x * 290 / size.width) % 360
                zoom = (zoom * scale).coerceIn(1f, 2.35f)
            }
        }) {
            AndroidView(
                factory = { ctx -> StudioView(ctx).also { view ->
                    studioView = view
                    view.onState = { state = it }
                } },
                modifier = Modifier.fillMaxSize().semantics { contentDescription = viewerLabel },
                update = { it.show(selected.asset, angle, zoom, model.look.shade) }
            )
            when (state) {
                RenderState.LOADING -> CircularProgressIndicator(Modifier.align(Alignment.Center).size(32.dp))
                RenderState.ERROR -> Column(Modifier.align(Alignment.Center).background(Paper).padding(16.dp)) {
                    Text(stringResource(R.string.load_error))
                    TextButton(onClick = { studioView?.retry() }) { Text(stringResource(R.string.retry)) }
                }
                RenderState.READY -> Unit
            }
            Column(Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = 12.dp)
                .background(Paper.copy(alpha = .88f), CircleShape)) {
                Control(if (zoom == 1f) Mark.ZOOM else Mark.MINUS, R.string.zoom) {
                    zoom = if (zoom == 1f) 1.75f else 1f
                }
                Control(Mark.RESET, R.string.reset) { angle = 0f; zoom = 1f }
            }
        }
        Row(Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically) {
            Control(Mark.LEFT, R.string.rotate_left) { angle = (angle - 45) % 360 }
            Text("360°", Modifier.background(Paper.copy(.8f), CircleShape).padding(horizontal = 16.dp, vertical = 6.dp),
                fontSize = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = .9.sp, color = Ink)
            Control(Mark.RIGHT, R.string.rotate_right) { angle = (angle + 45) % 360 }
        }
    }
}

@Composable
private fun Picker(model: StudioModel, stored: Boolean, save: () -> Unit) {
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
        .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 16.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(stringResource(if (model.look.shade == null) R.string.studio_looks else R.string.color_preview),
                fontSize = 23.sp, fontFamily = FontFamily.Serif, fontWeight = FontWeight.SemiBold,
                letterSpacing = (-.5).sp, color = Ink)
            Spacer(Modifier.weight(1f))
            Row(Modifier.heightIn(min = 48.dp).clickable { model.open(Panel.REVIEW) }
                .padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.approx), color = Muted, fontSize = 13.sp)
                Spacer(Modifier.width(6.dp))
                Symbol(Mark.INFO, 16, Muted)
            }
        }
        Row(Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            model.shirts.forEach { shirt ->
                val active = model.selected == shirt
                val shape = RoundedCornerShape(18.dp)
                Box(Modifier.weight(1f).testTag(shirt.color).clip(shape)
                    .background(if (active) Blush else Color(0xfff4f3ef))
                    .then(if (active) Modifier.border(1.5.dp, Accent, shape) else Modifier)
                    .selectable(active, role = Role.RadioButton) { model.select(model.look.copy(shirt = shirt)) }) {
                    Row(Modifier.fillMaxWidth().heightIn(min = 88.dp).padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Garment(shirt.navy, Modifier.fillMaxWidth(.37f).aspectRatio(1f), model.look.shade?.paint)
                        Spacer(Modifier.width(9.dp))
                        Column {
                            Text(stringResource(shirt.label), color = Ink, fontWeight = FontWeight.Medium,
                                fontSize = 14.sp, lineHeight = 16.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(10.dp).background(model.look.shade?.paint ?: if (shirt.navy) Color(0xff213655) else Color(0xffeee5d0), CircleShape)
                                    .border(1.dp, Ink.copy(.12f), CircleShape))
                                Spacer(Modifier.width(5.dp))
                                Text(model.look.shade?.labelText() ?: stringResource(shirt.swatch), fontSize = 13.sp, color = Muted)
                            }
                        }
                    }
                    if (active) Box(Modifier.align(Alignment.TopEnd).padding(7.dp).size(15.dp)
                        .background(Accent, CircleShape), contentAlignment = Alignment.Center) {
                        Symbol(Mark.CHECK, 11, Color.White)
                    }
                }
            }
        }
        ColorPicker(model.look) { model.select(model.look.copy(shade = it)) }
        Primary(if (stored) R.string.saved else R.string.save, click = save) {
            Symbol(if (stored) Mark.CHECK else Mark.SAVE, 19, Paper)
        }
    }
}

@Composable
private fun ColorPicker(look: Look, select: (Shade?) -> Unit) {
    val shades = remember {
        (listOf(Shade.SAGE, Shade.BURGUNDY, Shade.SKY, Shade.BEIGE, Shade.NAVY, Shade.PINK) + Shade.entries).distinct()
    }
    val scroll = rememberScrollState()
    Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = { select(null) }, modifier = Modifier.testTag("sample-color")) {
            Text(stringResource(R.string.original_color), color = Accent)
        }
        Row(Modifier.weight(1f).horizontalScroll(scroll)) {
            for (shade in shades) {
                val label = shade.labelText()
                val active = shade == look.shade
                Box(Modifier.size(48.dp).testTag("color-${shade.name}")
                    .semantics { contentDescription = label }
                    .selectable(active, role = Role.RadioButton) { select(shade) },
                    contentAlignment = Alignment.Center) {
                    Box(Modifier.size(34.dp)
                        .then(if (active) Modifier.border(2.dp, Ink, CircleShape) else Modifier)
                        .padding(4.dp).background(shade.paint, CircleShape)
                        .border(1.dp, Ink.copy(.14f), CircleShape))
                }
            }
        }
    }
}

@Composable
fun Primary(label: Int, modifier: Modifier = Modifier, click: () -> Unit, enabled: Boolean = true, icon: (@Composable () -> Unit)? = null) {
    Button(onClick = click, enabled = enabled, modifier = modifier.fillMaxWidth().heightIn(min = 54.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Ink, contentColor = Paper)) {
        if (icon != null) {
            icon()
            Spacer(Modifier.width(9.dp))
        }
        Text(stringResource(label), fontSize = 16.sp)
    }
}
