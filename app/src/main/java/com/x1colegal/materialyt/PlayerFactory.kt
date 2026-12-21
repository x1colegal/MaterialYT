package com.x1colegal.materialyt

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.google.android.exoplayer2.DefaultLoadControl
import com.google.android.exoplayer2.DefaultRenderersFactory
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.mediacodec.MediaCodecSelector

enum class DecoderMode(val label: String) { AUTO("Auto"), HARDWARE("Force HW"), SOFTWARE("Force SW") }
enum class VodTransport(val label: String) { SABR("SABR"), DASH("DASH"), HLS("HLS") }

object PlaybackPreferences {
    @Volatile var videoDecoderMode = DecoderMode.AUTO
    @Volatile var audioDecoderMode = DecoderMode.AUTO
    var vodTransport by mutableStateOf(VodTransport.SABR)
    var separateLiveTransport by mutableStateOf(false)
    var liveTransport by mutableStateOf(VodTransport.SABR)
    var separateMusicTransport by mutableStateOf(false)
    var musicVodTransport by mutableStateOf(VodTransport.SABR)
    var prioritizeQualityOverCodec by mutableStateOf(false)
    var showSabrBackoffDuringBuffering by mutableStateOf(false)
    var shortsPreBuffer by mutableStateOf(true)
    var shortsEarlierList by mutableStateOf(true)

    fun effectiveLiveTransport(): VodTransport = if (separateLiveTransport) liveTransport else vodTransport
    fun effectiveMusicTransport(): VodTransport = if (separateMusicTransport) musicVodTransport else vodTransport
}

object PlayerFactory {
    fun bufferedPlayer(context: Context): ExoPlayer = createPlayer(context, 180_000)

    /** Audio tracks are small enough to keep loading through the end of the item. */
    fun musicPlayer(context: Context): ExoPlayer = createPlayer(context, Int.MAX_VALUE)

    private fun createPlayer(context: Context, maxBufferMs: Int): ExoPlayer {
        val renderers = DefaultRenderersFactory(context)
            .setEnableDecoderFallback(PlaybackPreferences.videoDecoderMode == DecoderMode.AUTO || PlaybackPreferences.audioDecoderMode == DecoderMode.AUTO)
            .setMediaCodecSelector(MediaCodecSelector { mimeType, secure, tunneling ->
                val decoders = MediaCodecSelector.DEFAULT.getDecoderInfos(mimeType, secure, tunneling)
                val mode = if (mimeType.startsWith("audio/")) PlaybackPreferences.audioDecoderMode else PlaybackPreferences.videoDecoderMode
                when (mode) {
                    DecoderMode.AUTO -> decoders.sortedBy { it.softwareOnly }
                    DecoderMode.HARDWARE -> decoders.filter { it.hardwareAccelerated && !it.softwareOnly }
                    DecoderMode.SOFTWARE -> decoders.filter { it.softwareOnly || !it.hardwareAccelerated }
                }
            })
        return ExoPlayer.Builder(context, renderers)
            .setLoadControl(DefaultLoadControl.Builder()
                .setBufferDurationsMs(
                    12_000,
                    maxBufferMs,
                    1_500,
                    2_500,
                )
                .setTargetBufferBytes(48 * 1024 * 1024)
                .setPrioritizeTimeOverSizeThresholds(true)
                .build())
            .build()
    }
}
