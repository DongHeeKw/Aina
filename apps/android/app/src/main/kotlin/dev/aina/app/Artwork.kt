package dev.aina.app

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

val Ink = Color(0xff211d1b)
val Muted = Color(0xff6a605b)
val Accent = Color(0xff822d37)
val Paper = Color(0xfffffcf6)
val Blush = Color(0xfff5e8e4)

enum class Mark(val path: String) {
    CAMERA("M3 7H7L9 4H15L17 7H21Q22 7 22 8V19Q22 20 21 20H3Q2 20 2 19V8Q2 7 3 7M16 13A4 4 0 1 1 8 13A4 4 0 1 1 16 13"),
    HOME("M3 10L12 3L21 10V21H15V14H9V21H3Z"),
    STUDIO("M12 2L21 7V17L12 22L3 17V7ZM3 7L12 12L21 7M12 12V22"),
    ARROW("M5 19L19 5M6 5H19V18"),
    LINK("M10 13.8Q7 10.8 11 7L14 4A4.4 4.4 0 0 1 20 10L17 13 M14 10.2Q17 13.2 13 17L10 20A4.4 4.4 0 0 1 4 14L7 11"),
    HANGER("M9 6A3 3 0 1 1 13 8.8Q12 9 12 10L12 11L22 17Q23 19 21 19L3 19Q1 19 2 17L12 11"),
    SAVE("M6 4Q6 3 7 3H17Q18 3 18 4V21L12 17L6 21Z"),
    CHECK("M4 12L10 18L20 6"),
    LEFT("M14.5 6L8.5 12L14.5 18"),
    RIGHT("M9.5 6L15.5 12L9.5 18"),
    RESET("M3.5 10A8.5 8.5 0 1 1 5 17M3.5 4V10H9.5"),
    ZOOM("M18 10.5A7.5 7.5 0 1 1 3 10.5A7.5 7.5 0 1 1 18 10.5M16 16L21.5 21.5M7.5 10.5H13.5M10.5 7.5V13.5"),
    MINUS("M18 10.5A7.5 7.5 0 1 1 3 10.5A7.5 7.5 0 1 1 18 10.5M16 16L21.5 21.5M7.5 10.5H13.5"),
    CLOSE("M5 5L19 19M19 5L5 19"),
    INFO("M22 12A10 10 0 1 1 2 12A10 10 0 1 1 22 12M12 11V16M12 7.6V8"),
    DELETE("M3 6H21M9 5V3H15V5M5 6L6 21H18L19 6M10 10V17M14 10V17");

    val shape = PathParser().parsePathString(path).toPath()
}

@Composable
fun Symbol(mark: Mark, size: Int = 22, color: Color = Ink) {
    Canvas(Modifier.size(size.dp)) {
        scale(this.size.width / 24, pivot = Offset.Zero) {
            drawPath(mark.shape, color, style = Stroke(1.75f, cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
    }
}

@Composable
fun Garment(navy: Boolean, modifier: Modifier, tint: Color? = null) {
    Canvas(modifier) {
        val base = tint ?: if (navy) Color(0xff354866) else Color(0xfffffcf2)
        val shade = tint?.let { lerp(it, Color.Black, .22f) } ?: if (navy) Color(0xff152033) else Color(0xffc6bca9)
        val seam = tint?.let { lerp(it, Color.Black, .32f) } ?: if (navy) Color(0xff131e32) else Color(0xffa19a8a)
        val sleeve = if (navy) "L99 39L83 46L77 36" else "L98 77L85 81L77 39"
        val half = "M50 12L63 7L85 17L90 23$sleeve L79 88Q68 93 50 93"
        fun outline(data: String) = PathParser().parsePathString(data).toPath()
        scale(size.minDimension / 100, pivot = Offset.Zero) {
            drawOval(Color(0x18000000), Offset(15f,85f), androidx.compose.ui.geometry.Size(70f,12f))
            for (dir in listOf(1f,-1f)) {
                scale(dir, 1f, Offset(50f,50f)) {
                    drawPath(outline(half), Brush.horizontalGradient(listOf(base, base, shade, base, shade),50f,97f))
                    drawPath(outline(half), seam.copy(.6f), style = Stroke(1.4f))
                    drawPath(outline("M50 19L64 6L71 21L58 26Z"), base)
                    drawPath(outline("M50 19L64 6L71 21L58 26Z"), seam, style = Stroke(1f))
                    if (navy) drawLine(Paper,Offset(83f,42f),Offset(97f,36f),2f)
                }
            }
            drawPath(outline("M37 7Q50 4 63 7L50 19Z"),shade)
            if (!navy) drawPath(outline("M57 34H72V48L64 50L57 48Z"),seam.copy(.65f),style=Stroke(1f))
            for (i in 0..(if (navy) 1 else 5)) drawCircle(if (navy) Paper else seam,1.5f,Offset(50f,26f+11*i))
        }
    }
}
