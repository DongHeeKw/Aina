package dev.aina.app

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.*
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.aina.domain.*
import java.util.Locale

internal val Shirt.photoRes get() = if (navy) R.drawable.navy_polo else R.drawable.cotton_shirt

@Composable
internal fun shadeIndex(): Map<String, Shade> {
    val english = stringResource(R.string.shade_names_en)
    val korean = stringResource(R.string.shade_names_ko)
    return remember(english, korean) {
        buildMap {
            for (names in listOf(english, korean)) {
                names.split('|').zip(Shade.entries).forEach { (label, hue) -> put(label.lowercase(), hue) }
            }
        }
    }
}

@Composable
internal fun ShoppingHome(model: StudioModel, pieces: List<Piece>) {
    val owned = pieces.count { it.owned }
    val colors = shadeIndex()
    var palette by rememberSaveable { mutableStateOf(Palette.CONTRAST) }
    val samples = remember(model.shirts) {
        model.shirts.map { Piece.create(it.title, Category.TOP, it.color, false, it.url, it.id) }
    }
    val candidates = remember(pieces, samples) { pieces + samples }
    val picks = remember(candidates, colors, palette) { shoppingPicks(candidates, colors, palette) }
    Column(Modifier.fillMaxSize().background(Paper).safeDrawingPadding()
        .then(if (model.panel == null) Modifier else Modifier.clearAndSetSemantics {})) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
            .widthIn(max = 640.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 20.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text("Aina", color = Ink, fontSize = 40.sp, letterSpacing = (-2).sp,
                    fontStyle = FontStyle.Italic, fontFamily = FontFamily.Serif)
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { model.edit() }, modifier = Modifier.testTag("manual"),
                    colors = ButtonDefaults.textButtonColors(contentColor = Ink)) {
                    Symbol(Mark.CAMERA, 20)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.add_clothing), fontWeight = FontWeight.Medium)
                }
            }
            Box(Modifier.widthIn(max = 640.dp).fillMaxWidth().testTag("open-link")
                .clickable { model.open(Panel.LINK) }) {
                Image(painterResource(R.drawable.edit_cover), null, Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop, alignment = Alignment.CenterStart)
                Box(Modifier.matchParentSize().background(Brush.horizontalGradient(
                    listOf(Color(0x60220809), Color.Transparent))))
                Column(Modifier.fillMaxWidth().heightIn(min = 275.dp).padding(24.dp)) {
                    Text("THE WARDROBE EDIT", color = Paper, fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold, letterSpacing = 2.sp)
                    Spacer(Modifier.height(16.dp))
                    Text(stringResource(R.string.cover_title), color = Paper, fontSize = 32.sp,
                        lineHeight = 39.sp, letterSpacing = (-1.1).sp, fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.Serif)
                    Spacer(Modifier.height(38.dp))
                    Row(Modifier.background(Paper, CircleShape).heightIn(min = 48.dp)
                        .padding(horizontal = 17.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Symbol(Mark.LINK, 19)
                        Text(stringResource(R.string.check_link), Modifier.padding(horizontal = 10.dp),
                            color = Ink, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Symbol(Mark.ARROW, 15)
                    }
                }
            }
            Column(Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(if (picks.isEmpty()) R.string.sample_edit else R.string.pairings),
                        color = Ink, fontSize = 23.sp, fontWeight = FontWeight.SemiBold,
                        letterSpacing = (-.6).sp, modifier = Modifier.weight(1f))
                    if (owned > 0) Text(stringResource(R.string.closet_total, owned),
                        color = Accent, style = MaterialTheme.typography.labelLarge)
                }
                if (picks.isEmpty()) {
                    Text(stringResource(R.string.start_edit), color = Muted, fontSize = 14.sp,
                        lineHeight = 20.sp, modifier = Modifier.padding(top = 6.dp))
                } else {
                    Row(Modifier.horizontalScroll(rememberScrollState()).padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (choice in Palette.entries) FilterChip(choice == palette, { palette = choice },
                            label = { Text(stringResource(if (choice == Palette.CONTRAST)
                                R.string.contrast else R.string.tonal)) }, shape = CircleShape)
                    }
                    Crossfade(picks.take(3), label = "pairings") { current ->
                        Column {
                            for (pick in current) {
                                val demo = model.shirts.find { it.id == pick.product.id }
                                Pairing(pick, demo, palette) {
                                    if (demo != null) model.review(demo.url) else model.edit(pick.product)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    Text(stringResource(R.string.sample_edit), color = Ink, fontWeight = FontWeight.SemiBold,
                        fontSize = 20.sp)
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    for (shirt in model.shirts) Column(Modifier.weight(1f).testTag("demo-" + shirt.color)
                        .clickable { model.review(shirt.url) }) {
                        Image(painterResource(shirt.photoRes), null, Modifier.fillMaxWidth().aspectRatio(1f)
                            .clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
                        Text(stringResource(shirt.swatch) + "  /  " + stringResource(shirt.label),
                            Modifier.padding(top = 10.dp), fontWeight = FontWeight.Medium, color = Ink,
                            fontSize = 14.sp, lineHeight = 18.sp)
                        Text(String.format(Locale.KOREA, "₩%,d", shirt.priceKrw), color = Muted, fontSize = 14.sp)
                    }
                }
            }
        }
        HorizontalDivider(color = Ink.copy(.13f))
        Row(Modifier.fillMaxWidth().heightIn(min = 68.dp), verticalAlignment = Alignment.CenterVertically) {
            DockButton(Mark.LINK, R.string.link_tab, "link-tab") { model.open(Panel.LINK) }
            DockButton(Mark.HANGER, R.string.collection, "wardrobe") { model.open(Panel.WARDROBE) }
            DockButton(Mark.STUDIO, R.string.studio, "studio") { model.showStudio(true) }
        }
    }
}

@Composable
private fun RowScope.DockButton(mark: Mark, title: Int, tag: String, action: () -> Unit) {
    Column(Modifier.weight(1f).testTag(tag).clickable(onClick = action)
        .padding(vertical = 9.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Symbol(mark, 22)
        Spacer(Modifier.height(5.dp))
        Text(stringResource(title), color = Ink, fontSize = 12.sp, lineHeight = 16.sp)
    }
}

@Composable
private fun Pairing(pick: ShoppingPick, demo: Shirt?, palette: Palette, open: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = open).padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(width = 96.dp, height = 90.dp)) {
            if (demo != null) Image(painterResource(demo.photoRes), null,
                Modifier.size(75.dp).clip(RoundedCornerShape(10.dp)))
            else Thumbnail(pick.product.thumbnail, Modifier.size(75.dp))
            Thumbnail(pick.companion.thumbnail, Modifier.align(Alignment.BottomEnd).size(49.dp)
                .border(2.dp, Paper, RoundedCornerShape(14.dp)))
        }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            val reason = when {
                !pick.paletteMatch -> R.string.slot_match
                palette == Palette.TONAL -> R.string.similar_pair
                else -> R.string.contrast_pair
            }
            Text(stringResource(if (demo == null) R.string.wish else R.string.demo),
                color = Accent, style = MaterialTheme.typography.labelMedium)
            Text(if (demo == null) pick.product.title else stringResource(demo.swatch) + " " + stringResource(demo.label),
                color = Ink, fontWeight = FontWeight.SemiBold, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(stringResource(reason, pick.companion.title), fontSize = 13.sp, color = Muted, lineHeight = 18.sp)
        }
        Symbol(Mark.RIGHT, 17)
    }
    HorizontalDivider(color = Ink.copy(.12f))
}
