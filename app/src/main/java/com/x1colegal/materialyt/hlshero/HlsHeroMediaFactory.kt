package com.x1colegal.materialyt.hlshero

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.google.android.exoplayer2.C
import com.google.android.exoplayer2.FormatHolder
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.SeekParameters
import com.google.android.exoplayer2.Timeline
import com.google.android.exoplayer2.decoder.DecoderInputBuffer
import com.google.android.exoplayer2.extractor.DefaultExtractorsFactory
import com.google.android.exoplayer2.source.CompositeMediaSource
import com.google.android.exoplayer2.source.CompositeSequenceableLoaderFactory
import com.google.android.exoplayer2.source.ForwardingTimeline
import com.google.android.exoplayer2.source.MediaPeriod
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.source.MergingMediaSource
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.source.SampleStream
import com.google.android.exoplayer2.source.SequenceableLoader
import com.google.android.exoplayer2.source.TrackGroupArray
import com.google.android.exoplayer2.trackselection.ExoTrackSelection
import com.google.android.exoplayer2.upstream.Allocator
import com.google.android.exoplayer2.upstream.TransferListener
import com.google.android.exoplayer2.util.Util
import com.x1colegal.materialyt.classicdash.ClassicDashMediaFactory
import com.x1colegal.materialyt.sabrmodern.SabrBuffer
import java.io.File
import kotlin.math.abs

internal object HlsHeroMediaFactory {
    private val liveLoaderFactory = CompositeSequenceableLoaderFactory { loaders ->
        object : SequenceableLoader {
            override fun getBufferedPositionUs(): Long =
                loaders.minOfOrNull { it.bufferedPositionUs } ?: C.TIME_END_OF_SOURCE

            override fun getNextLoadPositionUs(): Long =
                loaders.minOfOrNull { it.nextLoadPositionUs } ?: C.TIME_END_OF_SOURCE

            override fun continueLoading(positionUs: Long): Boolean {
                var continued = false
                for (loader in loaders) {
                    if (loader.continueLoading(positionUs)) continued = true
                }
                return continued
            }

            override fun isLoading(): Boolean = loaders.any { it.isLoading }
            override fun reevaluateBuffer(positionUs: Long) = loaders.forEach { it.reevaluateBuffer(positionUs) }
        }
    }

    fun releaseVideo(videoId: String) {
        HlsHeroRegistry.destroyForVideo(videoId)
    }

    fun create(
        context: Context,
        videoId: String,
        hlsManifestUrl: String,
        isLive: Boolean,
        preferredHeight: Int = 0,
        preferredAudioLang: String? = null,
        durationMs: Long = 0L,
        initialStartMs: Long = 0L,
    ): MediaSource {
        val dir = File(context.cacheDir, "hlshero").apply { mkdirs() }
        val id = "$videoId-hls-$preferredHeight-${preferredAudioLang.orEmpty()}"
        return HlsHeroCompositeMediaSource(
            id = id,
            cacheDir = dir,
            hlsManifestUrl = hlsManifestUrl,
            isLive = isLive,
            audioOnly = false,
            durationMs = durationMs,
            initialStartMs = initialStartMs,
            preferredHeight = preferredHeight,
            preferredAudioLang = preferredAudioLang,
        )
    }

    fun createAudio(
        context: Context,
        trackId: String,
        hlsManifestUrl: String,
        isLive: Boolean,
        preferredAudioLang: String? = null,
        durationMs: Long = 0L,
    ): MediaSource {
        val dir = File(context.cacheDir, "hlshero").apply { mkdirs() }
        val id = "$trackId-audio-hls-${preferredAudioLang.orEmpty()}"
        return HlsHeroCompositeMediaSource(
            id = id,
            cacheDir = dir,
            hlsManifestUrl = hlsManifestUrl,
            isLive = isLive,
            audioOnly = true,
            durationMs = durationMs,
            initialStartMs = 0L,
            preferredHeight = 0,
            preferredAudioLang = preferredAudioLang,
        )
    }

    private class HlsHeroCompositeMediaSource(
        private val id: String,
        private val cacheDir: File,
        private val hlsManifestUrl: String,
        private val isLive: Boolean,
        private val audioOnly: Boolean,
        private val durationMs: Long,
        private val initialStartMs: Long,
        private val preferredHeight: Int,
        private val preferredAudioLang: String?,
    ) : CompositeMediaSource<Void>() {
        private var childSource: MediaSource? = null
        private var mediaItem: MediaItem = MediaItem.fromUri("hlshero://$id")
        private var handler: Handler? = null
        @Volatile
        private var released = false
        @Volatile
        private var activeBaseTimeUs = 0L
        @Volatile
        private var seekEpoch = 0L

        override fun getMediaItem(): MediaItem = mediaItem

        override fun prepareSourceInternal(mediaTransferListener: TransferListener?) {
            super.prepareSourceInternal(mediaTransferListener)
            released = false
            handler = Handler(Looper.myLooper() ?: Looper.getMainLooper())
            startSession(initialStartMs)
        }

        private fun startSession(startMs: Long) {
            val currentHandler = handler ?: return
            val epoch = ++seekEpoch
            val videoBuf = if (audioOnly) null else SabrBuffer(SabrBuffer.MAX_BUFFER_BYTES, File(cacheDir, "$id-video-$epoch.part"), growable = true)
            val audioBuf = SabrBuffer(SabrBuffer.MAX_BUFFER_BYTES, File(cacheDir, "$id-audio-$epoch.part"), growable = true)
            val session = HlsHeroSession(
                id = id,
                client = ClassicDashMediaFactory.mediaHttpClient,
                masterUrl = hlsManifestUrl,
                isLive = isLive,
                audioOnly = audioOnly,
                initialStartMs = startMs,
                videoBuffer = videoBuf,
                audioBuffer = audioBuf,
                preferredHeight = preferredHeight,
                preferredAudioLang = preferredAudioLang,
            ) { hasSeparateAudio, baseTimeUs ->
                currentHandler.post {
                    if (released || epoch != seekEpoch) return@post
                    activeBaseTimeUs = baseTimeUs
                    if (childSource != null) {
                        releaseChildSource(null)
                    }
                    val source = buildChildSource(hasSeparateAudio)
                    childSource = source
                    prepareChildSource(null, source)
                }
            }
            HlsHeroRegistry.put(HlsHeroStream(id, isLive, videoBuf, audioBuf, session))
            session.start()
        }

        private fun buildChildSource(hasSeparateAudio: Boolean): MediaSource {
            if (audioOnly) {
                val factory = ProgressiveMediaSource.Factory(HlsHeroDataSource.Factory(false), DefaultExtractorsFactory())
                if (isLive) factory.setContinueLoadingCheckIntervalBytes(Int.MAX_VALUE)
                return factory.createMediaSource(MediaItem.fromUri("hlshero://$id/audio"))
            }
            val videoFactory = ProgressiveMediaSource.Factory(HlsHeroDataSource.Factory(true), DefaultExtractorsFactory())
            if (isLive) videoFactory.setContinueLoadingCheckIntervalBytes(Int.MAX_VALUE)
            val videoSource = videoFactory.createMediaSource(MediaItem.fromUri("hlshero://$id/video"))
            if (!hasSeparateAudio) return videoSource

            val audioFactory = ProgressiveMediaSource.Factory(HlsHeroDataSource.Factory(false), DefaultExtractorsFactory())
            if (isLive) audioFactory.setContinueLoadingCheckIntervalBytes(Int.MAX_VALUE)
            val audioSource = audioFactory.createMediaSource(MediaItem.fromUri("hlshero://$id/audio"))
            return if (isLive) {
                MergingMediaSource(true, false, liveLoaderFactory, videoSource, audioSource)
            } else {
                MergingMediaSource(true, videoSource, audioSource)
            }
        }

        override fun onChildSourceInfoRefreshed(
            childSourceId: Void?,
            mediaSource: MediaSource,
            newTimeline: Timeline,
        ) {
            if (!isLive && durationMs > 0L) {
                val durationUs = Util.msToUs(durationMs)
                refreshSourceInfo(object : ForwardingTimeline(newTimeline) {
                    override fun getWindow(windowIndex: Int, window: Window, defaultPositionProjectionUs: Long): Window {
                        super.getWindow(windowIndex, window, defaultPositionProjectionUs)
                        window.durationUs = durationUs
                        window.isDynamic = false
                        window.isSeekable = true
                        return window
                    }

                    override fun getPeriod(periodIndex: Int, period: Period, setIds: Boolean): Period {
                        super.getPeriod(periodIndex, period, setIds)
                        period.durationUs = durationUs
                        return period
                    }
                })
            } else {
                refreshSourceInfo(newTimeline)
            }
        }

        override fun createPeriod(
            id: MediaSource.MediaPeriodId,
            allocator: Allocator,
            startPositionUs: Long,
        ): MediaPeriod {
            val delegate = requireNotNull(childSource).createPeriod(id, allocator, 0L)
            if (isLive) return delegate
            return HlsHeroTimelineMediaPeriod(
                delegate = delegate,
                baseTimeUs = activeBaseTimeUs,
                initialTargetUs = startPositionUs.coerceAtLeast(activeBaseTimeUs),
                onSeekRequested = { targetUs ->
                    val targetMs = (targetUs / 1000L).coerceAtLeast(0L)
                    handler?.post {
                        if (!released) startSession(targetMs)
                    }
                },
            )
        }

        override fun releasePeriod(mediaPeriod: MediaPeriod) {
            val inner = (mediaPeriod as? HlsHeroTimelineMediaPeriod)?.delegate ?: mediaPeriod
            childSource?.releasePeriod(inner)
        }

        override fun releaseSourceInternal() {
            released = true
            childSource = null
            handler = null
            super.releaseSourceInternal()
        }
    }

    private class HlsHeroTimelineMediaPeriod(
        val delegate: MediaPeriod,
        private val baseTimeUs: Long,
        initialTargetUs: Long,
        private val onSeekRequested: (Long) -> Unit,
    ) : MediaPeriod, MediaPeriod.Callback {
        private var callback: MediaPeriod.Callback? = null
        private var initialSeekDone = false
        private var seekTriggered = false
        @Volatile
        private var targetStartUs = initialTargetUs

        override fun prepare(callback: MediaPeriod.Callback, positionUs: Long) {
            this.callback = callback
            delegate.prepare(this, 0L)
        }

        override fun onPrepared(mediaPeriod: MediaPeriod) {
            callback?.onPrepared(this)
        }

        override fun onContinueLoadingRequested(source: MediaPeriod) {
            callback?.onContinueLoadingRequested(this)
        }

        override fun maybeThrowPrepareError() = delegate.maybeThrowPrepareError()

        override fun getTrackGroups(): TrackGroupArray = delegate.trackGroups

        override fun selectTracks(
            selections: Array<out ExoTrackSelection>,
            mayRetainStreamFlags: BooleanArray,
            streams: Array<SampleStream>,
            streamResetFlags: BooleanArray,
            positionUs: Long,
        ): Long {
            @Suppress("UNCHECKED_CAST")
            val nullableStreams = streams as Array<SampleStream?>
            @Suppress("UNCHECKED_CAST")
            val innerStreams = Array<SampleStream?>(streams.size) { i ->
                (nullableStreams[i] as? OffsetSampleStream)?.delegate ?: nullableStreams[i]
            } as Array<SampleStream>
            val selectedUs = delegate.selectTracks(
                selections,
                mayRetainStreamFlags,
                innerStreams,
                streamResetFlags,
                (positionUs - baseTimeUs).coerceAtLeast(0L),
            )
            @Suppress("UNCHECKED_CAST")
            val innerNullable = innerStreams as Array<SampleStream?>
            for (i in streams.indices) {
                val inner = innerNullable[i]
                nullableStreams[i] = inner?.let { OffsetSampleStream(it, baseTimeUs) { targetStartUs } }
            }
            if (!initialSeekDone && positionUs >= baseTimeUs && positionUs - baseTimeUs <= 12_000_000L) {
                targetStartUs = positionUs
            }
            if (selectedUs == C.TIME_UNSET) return C.TIME_UNSET
            val shifted = selectedUs + baseTimeUs
            return if (shifted < targetStartUs) targetStartUs else shifted
        }

        override fun discardBuffer(positionUs: Long, toKeyframe: Boolean) {
            delegate.discardBuffer((positionUs - baseTimeUs).coerceAtLeast(0L), toKeyframe)
        }

        override fun readDiscontinuity(): Long = delegate.readDiscontinuity()

        override fun seekToUs(positionUs: Long): Long {
            if (!initialSeekDone && positionUs >= baseTimeUs && positionUs - baseTimeUs <= 12_000_000L) {
                initialSeekDone = true
                targetStartUs = positionUs
                delegate.seekToUs(0L)
                return positionUs
            }
            if (!seekTriggered) {
                seekTriggered = true
                onSeekRequested(positionUs)
            }
            return positionUs
        }

        override fun getAdjustedSeekPositionUs(positionUs: Long, seekParameters: SeekParameters): Long = positionUs

        override fun getBufferedPositionUs(): Long {
            val b = delegate.bufferedPositionUs
            return if (b == C.TIME_END_OF_SOURCE || b == C.TIME_UNSET) b else b + baseTimeUs
        }

        override fun getNextLoadPositionUs(): Long {
            val n = delegate.nextLoadPositionUs
            return if (n == C.TIME_END_OF_SOURCE || n == C.TIME_UNSET) n else n + baseTimeUs
        }

        override fun continueLoading(positionUs: Long): Boolean =
            delegate.continueLoading((positionUs - baseTimeUs).coerceAtLeast(0L))

        override fun isLoading(): Boolean = delegate.isLoading

        override fun reevaluateBuffer(positionUs: Long) {
            delegate.reevaluateBuffer((positionUs - baseTimeUs).coerceAtLeast(0L))
        }
    }

    private class OffsetSampleStream(
        val delegate: SampleStream,
        private val baseTimeUs: Long,
        private val targetStartUs: () -> Long,
    ) : SampleStream {
        override fun isReady(): Boolean = delegate.isReady

        override fun maybeThrowError() = delegate.maybeThrowError()

        override fun readData(
            formatHolder: FormatHolder,
            buffer: DecoderInputBuffer,
            readFlags: Int,
        ): Int {
            val result = delegate.readData(formatHolder, buffer, readFlags)
            if (result == C.RESULT_BUFFER_READ && !buffer.isEndOfStream && buffer.timeUs != C.TIME_END_OF_SOURCE) {
                buffer.timeUs += baseTimeUs
                if (buffer.timeUs < targetStartUs()) {
                    buffer.addFlag(C.BUFFER_FLAG_DECODE_ONLY)
                }
            }
            return result
        }

        override fun skipData(positionUs: Long): Int =
            delegate.skipData((positionUs - baseTimeUs).coerceAtLeast(0L))
    }
}
