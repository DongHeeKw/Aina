package dev.aina.app

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.geometry.Offset

/** Brush positions belong to the reference photo, independent of garment transforms. */
internal class PhotoForeground {
    companion object { val BRUSH_RANGE = 0.01f..0.09f }

    private class Stroke(val radius: Float, start: Offset) {
        val points = mutableStateListOf(start)
    }

    private val strokes = mutableStateListOf<Stroke>()
    private var active: Stroke? = null
    private val path = Path()
    private val erase = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        xfermode = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
    }

    val canUndo get() = strokes.isNotEmpty()

    fun begin(x: Float, y: Float, radius: Float) {
        active = null
        if (x !in 0f..1f || y !in 0f..1f || radius !in BRUSH_RANGE) return
        if (strokes.size >= 128) return
        active = Stroke(radius, Offset(x, y)).also { strokes.add(it) }
    }

    fun extend(x: Float, y: Float) {
        val stroke = active ?: return
        if (x !in 0f..1f || y !in 0f..1f || stroke.points.size >= 1024) {
            active = null
            return
        }
        val next = Offset(x, y)
        if (next != stroke.points.last()) stroke.points.add(next)
    }

    fun undo() {
        active = null
        if (canUndo) strokes.removeAt(strokes.lastIndex)
    }

    fun clear() {
        active = null
        strokes.clear()
    }

    fun draw(canvas: Canvas, area: RectF, clothing: () -> Unit) {
        if (strokes.isEmpty()) return clothing()
        // CLEAR acts on this temporary layer only. The reference underneath stays intact.
        val checkpoint = canvas.saveLayer(area, null)
        try {
            clothing()
            for (stroke in strokes) {
                val radius = stroke.radius * minOf(area.width(), area.height())
                val first = stroke.points.first()
                val x = area.left + first.x * area.width()
                val y = area.top + first.y * area.height()
                if (stroke.points.size == 1) {
                    erase.style = Paint.Style.FILL
                    canvas.drawCircle(x, y, radius, erase)
                } else {
                    path.rewind()
                    path.moveTo(x, y)
                    for (i in 1 until stroke.points.size) {
                        val p = stroke.points[i]
                        path.lineTo(area.left + p.x * area.width(), area.top + p.y * area.height())
                    }
                    erase.style = Paint.Style.STROKE
                    erase.strokeWidth = 2 * radius
                    canvas.drawPath(path, erase)
                }
            }
        } finally {
            canvas.restoreToCount(checkpoint)
        }
    }
}
