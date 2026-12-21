package com.x1colegal.materialyt.sabrmodern

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.io.path.createTempDirectory

class SabrBufferEvictionTest {
    @Test
    fun evictsOldChunksBehindPlaybackWhilePinningHeaderChunk() {
        val dir = createTempDirectory("sabr-evict-test").toFile()
        try {
            val base = File(dir, "test-video.part")
            val totalBytes = 20L * 1024 * 1024 // 5 chunks of 4 MiB
            val buf = SabrBuffer(totalBytes, base, retainBehindBytes = 4L * 1024 * 1024)
            val block = ByteArray(1024 * 1024) { 0x2A }
            for (mb in 0 until 20) {
                buf.writeAt(mb * 1024L * 1024L, block, 0, block.size)
            }
            val readBuf = ByteArray(1024 * 1024)
            // Read sequentially up to 16 MiB (chunks 0, 1, 2, 3)
            for (mb in 0 until 16) {
                val n = buf.readCovered(mb * 1024L * 1024L, readBuf, 0, readBuf.size)
                assertTrue(n > 0)
            }
            // Chunk 0 (header/init) must remain pinned; chunk 1 & 2 (4..12 MiB) are > 4 MiB behind 16 MiB so evicted
            assertTrue(File(dir, "test-video.part.c0").exists())
            assertFalse(File(dir, "test-video.part.c1").exists())
            assertFalse(File(dir, "test-video.part.c2").exists())
            assertFalse(buf.coveredAt(5L * 1024 * 1024))
            assertTrue(buf.coveredAt(0L))
            assertTrue(buf.coveredAt(15L * 1024 * 1024))
            buf.release(deleteFile = true)
            assertFalse(File(dir, "test-video.part.c0").exists())
        } finally {
            dir.deleteRecursively()
        }
    }
}

