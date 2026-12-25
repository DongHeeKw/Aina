package dev.aina.app

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import androidx.core.graphics.createBitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PhotoForegroundTest {
    @Test fun aStrokeRevealsTheOriginalAndStaysFixedWhenClothingMoves() {
        val bitmap = createBitmap(120, 180)
        val canvas = Canvas(bitmap)
        val area = RectF(10f, 30f, 110f, 150f)
        val fabric = Paint().apply { color = Color.BLUE }
        val mask = PhotoForeground()
        mask.begin(.5f, .25f, .06f)
        mask.extend(.5f, .75f)
        mask.begin(.34f, .50f, .04f)
        fun draw(left: Float) {
            canvas.drawColor(Color.GREEN)
            mask.draw(canvas, area) { canvas.drawRect(left, 0f, left + 80f, 180f, fabric) }
        }
        draw(10f)
        assertEquals(Color.GREEN, bitmap.getPixel(60, 90))
        assertEquals(Color.GREEN, bitmap.getPixel(44, 90))
        assertEquals(Color.BLUE, bitmap.getPixel(74, 90))
        mask.undo()
        draw(25f)
        assertEquals(Color.BLUE, bitmap.getPixel(44, 90))
        assertEquals(Color.GREEN, bitmap.getPixel(60, 90))
        assertEquals(Color.BLUE, bitmap.getPixel(75, 90))
        mask.clear()
        draw(25f)
        assertEquals(Color.BLUE, bitmap.getPixel(60, 90))
        assertFalse(mask.canUndo)
        bitmap.recycle()
    }
}
