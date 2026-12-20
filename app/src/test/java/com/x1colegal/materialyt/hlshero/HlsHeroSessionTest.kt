package com.x1colegal.materialyt.hlshero

import org.junit.Assert.assertEquals
import org.junit.Test

class HlsHeroSessionTest {

    private fun playlist(
        durationsMs: List<Long>,
        mediaSequence: Long = 0L,
        uris: List<String> = durationsMs.indices.map { "https://example.com/seg-$it.m4s" },
    ) = HlsHeroSession.MediaPlaylist(
        mediaSequence = mediaSequence,
        targetDurationMs = durationsMs.maxOrNull() ?: 4_000L,
        hasEndList = true,
        mapUri = "https://example.com/init.mp4",
        segmentUris = uris,
        segmentDurationsMs = durationsMs,
    )

    @Test
    fun `target at total duration selects last segment with its start offset`() {
        val pl = playlist(listOf(4_000L, 4_000L, 4_000L), mediaSequence = 10L)
        assertEquals(12L to 8_000L, HlsHeroSession.findStartSegment(pl, 12_000L))
    }

    @Test
    fun `target beyond total duration clamps to last segment start offset`() {
        val pl = playlist(listOf(4_000L, 4_000L, 4_000L), mediaSequence = 5L)
        assertEquals(7L to 8_000L, HlsHeroSession.findStartSegment(pl, 25_000L))
    }

    @Test
    fun `precise seek and history resume select expected segment and offset`() {
        val pl = playlist(listOf(4_000L, 4_000L, 4_000L), mediaSequence = 100L)
        assertEquals(100L to 0L, HlsHeroSession.findStartSegment(pl, 2_500L))
        assertEquals(101L to 4_000L, HlsHeroSession.findStartSegment(pl, 4_000L))
        assertEquals(101L to 4_000L, HlsHeroSession.findStartSegment(pl, 6_250L))
        assertEquals(102L to 8_000L, HlsHeroSession.findStartSegment(pl, 8_000L))
        assertEquals(102L to 8_000L, HlsHeroSession.findStartSegment(pl, 11_999L))
    }

    @Test
    fun `playlist boundaries handle zero negative empty single and mismatched sizes`() {
        val pl = playlist(listOf(4_000L, 4_000L, 4_000L), mediaSequence = 7L)
        assertEquals(7L to 0L, HlsHeroSession.findStartSegment(pl, 0L))
        assertEquals(7L to 0L, HlsHeroSession.findStartSegment(pl, -1_500L))

        val empty = playlist(emptyList(), mediaSequence = 3L)
        assertEquals(3L to 0L, HlsHeroSession.findStartSegment(empty, 5_000L))

        val single = playlist(listOf(4_000L), mediaSequence = 9L)
        assertEquals(9L to 0L, HlsHeroSession.findStartSegment(single, 4_000L))
        assertEquals(9L to 0L, HlsHeroSession.findStartSegment(single, 10_000L))

        val mismatched = playlist(listOf(4_000L, 4_000L), mediaSequence = 4L, uris = listOf("https://example.com/0.m4s"))
        assertEquals(4L to 0L, HlsHeroSession.findStartSegment(mismatched, 5_000L))
    }
}

