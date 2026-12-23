package dev.aina.app

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import dev.aina.data.openWardrobe
import dev.aina.data.readCatalog
import dev.aina.domain.Category
import dev.aina.domain.FlatSize
import dev.aina.domain.Piece
import dev.aina.domain.Shade
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WardrobeTest {
    private val ctx = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun garmentMeasurementsSurviveReopenAndClearWithTheirItem() = runBlocking {
        val name = "measurement-storage-test"
        ctx.deleteDatabase(name)
        val shirt = Piece.create("Cotton shirt", Category.TOP, "Ivory", true, "")
            .copy(measurement = FlatSize(53.5, 71.0))
        val wish = Piece.create("Oxford", Category.TOP, "Blue", false, "")
            .copy(sizeTable = "Size chest length\nM 54 71")
        val first = openWardrobe(ctx, name)
        try {
            first.put(shirt)
            first.put(wish)
        } finally { first.close() }
        val next = openWardrobe(ctx, name)
        try {
            val rows = next.pieces.first()
            assertEquals(shirt, rows.single { it.owned })
            assertEquals(wish, rows.single { !it.owned })
            next.clear()
            assertTrue(next.pieces.first().isEmpty())
        } finally {
            next.close()
            ctx.deleteDatabase(name)
        }
    }

    @Test fun savedColorsSurviveRestartWithoutReplacingTheOriginal() = runBlocking {
        val name = "look-storage-test"
        ctx.deleteDatabase(name)
        val catalog = readCatalog(ctx.assets)
        val shirt = catalog.shirts.first()
        val initial = openWardrobe(ctx, name)
        try {
            initial.save(shirt)
            initial.save(shirt, Shade.SAGE)
            initial.save(shirt, Shade.SAGE)
        } finally {
            initial.close()
        }
        val restored = openWardrobe(ctx, name)
        try {
            val looks = restored.savedVariants.first().map { requireNotNull(catalog.restoreLook(it)) }
            assertEquals(2, looks.size)
            val recolored = looks.single { it.shade == Shade.SAGE }
            restored.remove(recolored.key)
            assertEquals(listOf(shirt.variant), restored.savedVariants.first())
        } finally {
            restored.close()
            ctx.deleteDatabase(name)
        }
    }

    @Test fun savesOneOutfitAcrossReopenAndDeletes() = runBlocking {
        val name = "wardrobe-test"
        ctx.deleteDatabase(name)
        val shirt = readCatalog(ctx.assets).shirts.last()
        val first = openWardrobe(ctx, name)
        try {
            first.save(shirt)
            first.save(shirt)
        } finally {
            first.close()
        }
        val reopened = openWardrobe(ctx, name)
        try {
            assertEquals(listOf(shirt.variant), reopened.savedVariants.first())
            reopened.remove(shirt.variant)
            assertTrue(reopened.savedVariants.first().isEmpty())
        } finally {
            reopened.close()
        }
        ctx.deleteDatabase(name)
        Unit
    }

    @Test fun upgradeKeepsSavedOutfitsAndManualItemsSurviveRestart() = runBlocking {
        val name = "upgrade-test"
        ctx.deleteDatabase(name)
        ctx.openOrCreateDatabase(name, Context.MODE_PRIVATE, null).use { db ->
            db.execSQL("CREATE TABLE outfits (variant TEXT NOT NULL, savedAt INTEGER NOT NULL, PRIMARY KEY(variant))")
            db.execSQL("INSERT INTO outfits VALUES ('demo-top-002-navy', 100)")
            db.version = 1
        }
        val photo = byteArrayOf(1, 2, 3)
        val piece = Piece.create("Court sneakers", Category.SHOES, "Cream", true, "", thumbnail = photo)
        val db = openWardrobe(ctx, name)
        try {
            assertEquals(listOf("demo-top-002-navy"), db.savedVariants.first())
            db.put(piece)
            db.put(piece.copy(owned = false))
        } finally {
            db.close()
        }
        val restored = openWardrobe(ctx, name)
        try {
            val row = restored.pieces.first().single()
            assertEquals(piece.title, row.title)
            assertFalse(row.owned)
            assertArrayEquals(photo, row.thumbnail)
            restored.deletePiece(row.id)
            assertTrue(restored.pieces.first().isEmpty())
            assertEquals(1, restored.savedVariants.first().size)
            restored.put(piece)
            restored.clear()
            assertTrue(restored.pieces.first().isEmpty() && restored.savedVariants.first().isEmpty())
        } finally {
            restored.close()
            ctx.deleteDatabase(name)
        }
    }

    @Test fun aFreshGarmentRetainsFinePatternDetailWithoutEnlargingTheStoredThumbnail() {
        val file = File.createTempFile("garment-detail", ".png", ctx.cacheDir)
        try {
            val source = Bitmap.createBitmap(960, 640, Bitmap.Config.ARGB_8888)
            source.eraseColor(android.graphics.Color.WHITE)
            val canvas = android.graphics.Canvas(source)
            val paint = android.graphics.Paint()
            paint.color = android.graphics.Color.BLACK
            canvas.drawRect(120f, 160f, 840f, 300f, paint)
            canvas.drawRect(260f, 160f, 700f, 500f, paint)
            paint.color = android.graphics.Color.RED
            canvas.drawRect(480f, 160f, 481f, 500f, paint)
            file.outputStream().use { source.compress(Bitmap.CompressFormat.PNG, 100, it) }
            source.recycle()

            val input = readGarment(ctx.contentResolver, Uri.fromFile(file))
            assertTrue(input.thumbnail.size <= 131072)
            val fresh = garmentLayer(input.thumbnail, input.detail)
            val reopened = garmentLayer(input.thumbnail, null)
            assertTrue(fresh.separated && reopened.separated)
            assertTrue(reopened.bitmap.width <= 320)
            val cut = fresh.bitmap
            assertTrue(cut.width > 650)
            assertEquals(0, cut.getPixel(0, cut.height - 1))
            val row = IntArray(cut.width)
            cut.getPixels(row, 0, row.size, 0, cut.height / 2, row.size, 1)
            assertEquals(1, row.count { it == android.graphics.Color.RED })
        } finally {
            file.delete()
        }
    }

    @Test fun photoImportBoundsThumbnailAndRejectsUnreadableContent() {
        val file = File.createTempFile("garment", ".png", ctx.cacheDir)
        try {
            val source = Bitmap.createBitmap(800, 400, Bitmap.Config.ARGB_8888)
            file.outputStream().use { source.compress(Bitmap.CompressFormat.PNG, 100, it) }
            source.recycle()
            val thumbnail = readGarment(ctx.contentResolver, Uri.fromFile(file)).thumbnail
            val decoded = BitmapFactory.decodeByteArray(thumbnail, 0, thumbnail.size)
            assertTrue(decoded.width in 1..320)
            assertEquals(decoded.width, 2 * decoded.height)
            decoded.recycle()
            file.writeText("not an image")
            assertTrue(runCatching { readGarment(ctx.contentResolver, Uri.fromFile(file)) }.isFailure)
        } finally {
            file.delete()
        }
    }
}
