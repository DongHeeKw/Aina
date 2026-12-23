package dev.aina.data

import android.content.Context
import android.content.res.AssetManager
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import dev.aina.domain.Category
import dev.aina.domain.FlatSize
import dev.aina.domain.Look
import dev.aina.domain.Shade
import dev.aina.domain.Piece
import kotlinx.coroutines.flow.map
import dev.aina.domain.Catalog
import dev.aina.domain.Shirt
import dev.aina.domain.Wardrobe
import kotlinx.coroutines.flow.Flow
import org.json.JSONObject

fun readCatalog(assets: AssetManager): Catalog {
    val root = JSONObject(assets.open("catalog-demo.json").bufferedReader().use { it.readText() })
    require(root.getString("source") == "DEMO" && root.getInt("schemaVersion") == 1)
    val products = root.getJSONArray("products")
    return Catalog(List(products.length()) { i ->
        val product = products.getJSONObject(i)
        val variant = product.getJSONArray("variants").getJSONObject(0)
        require(variant.getString("currency") == "KRW" && product.getString("category") == "TOP")
        Shirt(product.getString("id"), product.getString("url"), product.getString("title"),
            variant.getString("color"), variant.getString("id"), variant.getString("assetId"),
            variant.getLong("priceMinor"), product.getString("sizeTableCm"))
    })
}

// The existing key holds either a sample variant or a versioned local color preview.
@Entity(tableName = "outfits")
data class Outfit(@PrimaryKey val variant: String, val savedAt: Long)

@Entity(tableName = "pieces")
data class PieceRow(
    @PrimaryKey val id: String,
    val title: String,
    val category: String,
    val color: String,
    val owned: Boolean,
    val link: String?,
    val thumbnail: ByteArray?,
    val updatedAt: Long,
    val flatWidth: Double?,
    val flatLength: Double?,
    val sizeTable: String?,
) {
    fun toDomain() = Piece(id, title, Category.valueOf(category), color, owned, link, thumbnail,
        if (flatWidth != null && flatLength != null) FlatSize(flatWidth, flatLength) else null, sizeTable.orEmpty())
}

private val addMeasurements = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE pieces ADD COLUMN flatWidth REAL")
        db.execSQL("ALTER TABLE pieces ADD COLUMN flatLength REAL")
        db.execSQL("ALTER TABLE pieces ADD COLUMN sizeTable TEXT")
    }
}

private val addPieces = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE pieces (
                id TEXT NOT NULL PRIMARY KEY, title TEXT NOT NULL, category TEXT NOT NULL,
                color TEXT NOT NULL, owned INTEGER NOT NULL, link TEXT, thumbnail BLOB,
                updatedAt INTEGER NOT NULL
            )
        """.trimIndent())
    }
}

@Dao
interface OutfitDao {
    @Query("SELECT variant FROM outfits ORDER BY savedAt DESC, variant")
    fun observe(): Flow<List<String>>

    @Upsert suspend fun save(outfit: Outfit)
    @Query("DELETE FROM outfits WHERE variant = :id") suspend fun remove(id: String)
    @Query("DELETE FROM outfits") suspend fun clearOutfits()
    @Query("SELECT * FROM pieces ORDER BY updatedAt DESC, id") fun observePieces(): Flow<List<PieceRow>>
    @Upsert suspend fun put(row: PieceRow)
    @Query("DELETE FROM pieces WHERE id = :id") suspend fun deletePiece(id: String)
    @Query("DELETE FROM pieces") suspend fun clearPieces()

    @Transaction
    suspend fun clear() {
        clearOutfits()
        clearPieces()
    }
}

@Database(entities = [Outfit::class, PieceRow::class], version = 3)
abstract class WardrobeDatabase : RoomDatabase(), Wardrobe {
    abstract fun outfits(): OutfitDao
    override val pieces get() = outfits().observePieces().map { rows -> rows.map(PieceRow::toDomain) }
    override suspend fun put(piece: Piece) = outfits().put(
        PieceRow(piece.id, piece.title, piece.category.name, piece.color, piece.owned,
            piece.link, piece.thumbnail, System.currentTimeMillis(),
            piece.measurement?.width, piece.measurement?.length, piece.sizeTable.ifBlank { null })
    )
    override suspend fun deletePiece(id: String) = outfits().deletePiece(id)
    override val savedVariants get() = outfits().observe()
    override suspend fun save(shirt: Shirt, shade: Shade?) =
        outfits().save(Outfit(Look(shirt, shade).key, System.currentTimeMillis()))
    override suspend fun remove(variant: String) = outfits().remove(variant)
    override suspend fun clear() = outfits().clear()
}

fun openWardrobe(context: Context, name: String = "aina.db"): WardrobeDatabase =
    Room.databaseBuilder(context.applicationContext, WardrobeDatabase::class.java, name)
        .addMigrations(addPieces, addMeasurements).build()
