package dev.aina.rendering

import org.junit.Assert.*
import org.junit.Test
import java.io.File
import java.security.MessageDigest

class BundleTest {
    @Test fun bothOriginalOutfitsMatchManifestAndRejectDamage() {
        val base = File("../../../../assets/studio")
        val manifest = File(base, "manifest.json").readText()
        for (number in 1..2) {
            val id = "demo-outfit-0$number"
            val data = File(base, "$id.glb").readBytes()
            val digest = MessageDigest.getInstance("SHA-256").digest(data).joinToString("") { "%02x".format(it) }
            assertTrue(manifest.contains(digest))
            assertTrue(verified(data, data.size, digest))
            assertFalse(verified(data, data.size + 1, digest))
            data[data.lastIndex] = data.last().inc()
            assertFalse(verified(data, data.size, digest))
            assertFalse(verified(byteArrayOf(), 0, digest))
        }
    }
}
