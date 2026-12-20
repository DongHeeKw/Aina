package dev.aina.rendering

import android.content.res.AssetManager
import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.security.MessageDigest

private const val LIMIT = 4 * 1024 * 1024

internal fun verified(data: ByteArray, length: Int, digest: String): Boolean {
    if (data.size != length || length !in 20..LIMIT) return false
    val header = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN)
    if (header.int != 0x46546C67 || header.int != 2 || header.int != length) return false
    return MessageDigest.getInstance("SHA-256").digest(data).joinToString("") { "%02x".format(it) } == digest
}

// Only the two signed-in-package fixtures are eligible. No external model or URL loader.
internal fun AssetManager.outfit(id: String): ByteBuffer {
    require(id == "demo-outfit-01" || id == "demo-outfit-02")
    val manifest = JSONObject(open("manifest.json").bufferedReader().use { it.readText() })
    require(manifest.getString("rigVersion") == "aina-rig-v1")
    val entry = manifest.getJSONObject(id)
    val length = entry.getInt("byteLength")
    require(length in 20..LIMIT)
    val data = open("$id.glb").use {
        require(it.available() == length)
        it.readBytes()
    }
    require(verified(data, length, entry.getString("sha256")))
    return ByteBuffer.wrap(data)
}
