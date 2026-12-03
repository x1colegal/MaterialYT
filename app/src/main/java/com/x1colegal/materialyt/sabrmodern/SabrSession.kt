package com.x1colegal.materialyt.sabrmodern

import com.x1colegal.materialyt.AppLog
import com.x1colegal.materialyt.PlaybackLoadStatus
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import timber.log.Timber

/**
 * Everything one SABR session needs, derived from the /player response (see [SabrStreamResolver]).
 *
 * [nTransform] applies the cipher n-parameter transform to a googlevideo URL. Web clients'
 * `serverAbrStreamingUrl` is CIPHERED, so its `n=` parameter must be transformed before POSTing.
 */
internal class SabrRefreshedPlayer(
    val url: String,
    val ustreamerConfig: ByteArray,
    val poToken: ByteArray? = null,
)

internal class SabrConfig(
    val mediaId: String,
    val sabrUrl: String,
    val ustreamerConfig: ByteArray,
    val format: SabrMessages.Format,
    val poToken: ByteArray,
    val clientInfo: SabrMessages.ClientInfo,
    val userAgent: String,
    val nTransform: (String) -> String,
    // Display metadata surfaced in the song-details sheet (persisted as a FormatEntity by MusicService).
    val streamClientLabel: String = "SABR",
    val mimeType: String = "",
    val bitrate: Int = 0,
    val audioSampleRate: Int? = null,
    /** The roster key of the client this config resolved over (the stall-fallback bookkeeping id). */
    val clientKey: String? = null,
    /** approxDurationMs from the /player format — the byte<->time estimate a seek-restart needs. */
    val durationMs: Long = 0,
    /**
     * The listen's client playback nonce for the watch-time CDN correlation (DIRECT's stampCpn parity):
     * every SABR media POST carries the SAME cpn the stats-beacon session uses, so the CDN sees a
     * consistent playback identity. Read PER REQUEST (the reporter mints per listen). Proven CDN-safe by
     * the harness `CPN=` knob (whole drain with cpn stamped). Null (downloads) stamps nothing.
     */
    val cpn: () -> String? = { null },
    val reloadPlayer: ((String) -> Pair<String, ByteArray>)? = null,
    val refreshPlayer: (() -> SabrRefreshedPlayer)? = null,
    /** Returns the same fresh streaming PoToken in its URL-safe and decoded protobuf forms. */
    val refreshPoToken: (() -> Pair<String, ByteArray>)? = null,
)

/**
 * Drives the SABR continuation loop on a background thread, reassembling the audio stream into
 * [buffer] at absolute offsets: POST a [SabrMessages.abrRequest] -> parse the UMP response -> write new
 * segments -> re-POST with the advanced playerTimeMs + bufferedRange (echoing playback cookies + SABR
 * context updates) until the stream's TAIL (from this session's first byte to contentLength) is covered.
 * A faithful port of the proven `tests/sabr-stream.mjs` drain. Two proven extensions:
 *
 *  - SEEK ([startTimeMs] > 0): the session cold-starts at that playerTimeMs and the server serves the
 *    segment containing it (absolute startRange — positional reassembly Just Works); the range echo
 *    anchors at OUR first segment. NOTE: a seeked session may get NO end_segment_number, so completion
 *    is judged by BYTE coverage reaching contentLength (both proven in tests/sabr-seek.mjs).
 *  - DEMAND PACING ([paceAheadBytes] > 0): between POSTs the session waits until the reader has consumed
 *    to within the ahead-window, so playback drains at listening speed (a skip stops the spend); the
 *    server session survives the idle gaps (proven live with 90s pauses).
 */
internal class SabrSession(
    private val config: SabrConfig,
    private val client: OkHttpClient,
    private val buffer: SabrBuffer,
    /** Cold-start playerTimeMs (0 = the plain from-the-top drain). */
    private val startTimeMs: Long = 0,
    /** Optional per-iteration progress hook (contiguous bytes reassembled) — the download UI ring. */
    private val onProgress: ((Long) -> Unit)? = null,
    /** Demand-pacing window; 0 = full-speed drain (downloads). */
    private val paceAheadBytes: Long = 0,
    /** Fired on an incomplete drain (the stall-fallback bookkeeping — see SabrPlayerResolver.recordStall). */
    private val onIncomplete: (() -> Unit)? = null,
    /**
     * True when a STREAM owns this session's lifecycle and retries (playback — [SabrAudioStream]). A
     * restartable session NEVER marks the shared buffer errored on its own failure: the buffer is reused
     * by the replacement session a seek-restart starts, and a one-way markError from this dying session
     * would poison it (writes refused forever) even though a valid session was launched. It only wakes
     * the reader so the stream re-aims; the stream is the sole terminal-error authority (its
     * MAX_SEEK_RESTARTS / destroy paths markError). A standalone (download) session keeps marking so the
     * caller sees the failure.
     */
    private val restartable: Boolean = false,
) : Runnable {

    @Volatile private var cancelled = false
    fun cancel() { cancelled = true }

    // POST-count ceiling — a backstop against a pathological progressing-but-never-completing loop
    // (the dry counter below is the real stall guard). Derived from the track duration so a long
    // podcast/audiobook whose drain legitimately needs many round-trips is never cut off mid-tail.
    private val maxIter: Int = if (config.durationMs <= 0L) Int.MAX_VALUE
        else ((config.durationMs / 1000L) * 3L + 1000L).coerceIn(1000L, 200_000L).toInt()

    /**
     * Terminal failure of THIS session. A [restartable] (playback) session leaves the buffer unmarked so
     * the stream can restart on the SAME buffer — it only wakes the parked reader to re-aim; a standalone
     * (download) session marks the buffer so its caller sees the failure. [stall] records the client stall
     * (roster-fallback bookkeeping); an HTTP failure passes false (usually an expired url, not this
     * client's fault).
     */
    private fun failStream(message: String, stall: Boolean) {
        if (stall) onIncomplete?.invoke()
        if (restartable) buffer.notifyWaiters() else buffer.markError(message)
    }

    /** Absolute byte offset of this session's FIRST media segment (-1 until known) — the seek anchor. */
    @Volatile var firstWrittenOffset: Long = -1L
        private set

    /** Start time this session was asked to serve from. */
    val requestedStartMs: Long get() = startTimeMs

    private val protobuf = "application/x-protobuf".toMediaType()

    private fun prepared(rawUrl: String): String {
        var u = config.nTransform(rawUrl)
        // Stamp the watch-time cpn on every media POST (DIRECT's stampCpn parity) — CDN-safe (harness).
        config.cpn()?.let { u += (if (u.contains("?")) "&" else "?") + "cpn=" + it }
        return u
    }

    override fun run() {
        try {
            loop()
        } catch (e: Exception) {
            // A thread interrupt IS a cancellation (runInterruptible on a cancelled download Job), not
            // a stream failure — no error mark, no stall record; the caller discards the buffer.
            val interrupted = e is java.io.InterruptedIOException || e is InterruptedException || Thread.currentThread().isInterrupted
            if (!cancelled && !interrupted) failStream(e.message ?: e.javaClass.simpleName, stall = false)
        }
    }

    /** Whether this session's tail — first written byte to contentLength — is fully covered. */
    private fun tailDone(): Boolean {
        if (config.durationMs <= 0L) return false
        val first = firstWrittenOffset
        return first >= 0 && buffer.coverageEndFrom(first) >= config.format.contentLength
    }

    private fun loop() {
        var url = prepared(config.sabrUrl)
        var ustreamerConfig = config.ustreamerConfig
        var poToken = config.poToken
        val isLive = config.durationMs <= 0L
        var playerTimeMs = if (isLive) LIVE_EDGE_SENTINEL_MS else startTimeMs
        var bufEndMs = if (isLive) 0L else startTimeMs
        val sessionStartedAt = android.os.SystemClock.elapsedRealtime()
        var firstSeq = 0
        var firstMs = 0L
        var lastSeq = 0
        var endSeg = 0
        var cookie: ByteArray? = null
        var initWritten = false
        val seen = HashSet<Int>()
        val ctxByType = LinkedHashMap<Long, SabrMessages.ContextUpdate>()
        val ctxToSend = LinkedHashSet<Long>()
        var iter = 0
        var requestNumber = 0
        var dry = 0
        var attestationStalls = 0
        var emptySessionRefreshes = 0
        var midStreamRefreshes = 0
        var consecutivePendingResponses = 0
        var protectionSessionRefreshes = 0
        var startupEmptyResponses = 0
        var lastProtectionRefreshAt = 0L
        var lastProtectionRefreshStatus = 0L
        var backoffTimeMs = 0L
        var activeProtectionStatus = 0L
        val pendingPoToken = java.util.concurrent.atomic.AtomicReference<Pair<String, ByteArray>?>(null)
        val poTokenRefreshRunning = java.util.concurrent.atomic.AtomicBoolean(false)
        val pendingPlayerRefresh = java.util.concurrent.atomic.AtomicReference<SabrRefreshedPlayer?>(null)
        val playerRefreshRunning = java.util.concurrent.atomic.AtomicBoolean(false)
        val playerRefreshEpoch = java.util.concurrent.atomic.AtomicLong(0L)
        val poTokenGeneration = java.util.concurrent.atomic.AtomicLong(0L)
        var protectionRejectCount = 0L

        // Match googlevideo's setupStreaming(): mint the definitive proof before the first SABR
        // request. Cold-start media can keep flowing while this runs; the next loop replaces only
        // StreamerContext.poToken, preserving endpoint, cookie, contexts and buffered media.
        config.refreshPoToken?.let { refresh ->
            if (poTokenRefreshRunning.compareAndSet(false, true)) {
                Thread({
                    runCatching { refresh() }
                        .onSuccess { refreshed ->
                            pendingPoToken.set(refreshed)
                            AppLog.event("SABR audio definitive PoToken minted during cold start")
                        }
                        .onFailure { AppLog.failure("SABR audio cold-start definitive PoToken", it) }
                    poTokenRefreshRunning.set(false)
                }, "materialyt-audio-pot-start-${config.mediaId}").apply { isDaemon = true; start() }
            }
        }

        val maxDry = if (isLive) 40 else 6
        while (!cancelled && (
            isLive ||
                (iter < maxIter && dry < maxDry) ||
                activeProtectionStatus >= SabrProtection.ATTESTATION_PENDING ||
                poTokenRefreshRunning.get()
            )) {
            pendingPlayerRefresh.getAndSet(null)?.let { refreshed ->
                url = refreshed.url
                ustreamerConfig = refreshed.ustreamerConfig
                val updatedPot = refreshed.poToken?.takeIf { it.isNotEmpty() } ?: refreshed.url.toHttpUrlOrNull()?.queryParameter("pot")?.let { pot ->
                    runCatching { android.util.Base64.decode(pot, android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING) }
                        .getOrNull()?.takeIf { it.isNotEmpty() }
                }
                if (updatedPot != null) {
                    poToken = updatedPot
                    poTokenGeneration.incrementAndGet()
                }
                requestNumber = 0
                cookie = null
                ctxByType.clear()
                ctxToSend.clear()
                dry = 0
                attestationStalls = 0
                backoffTimeMs = 0
                lastProtectionRefreshStatus = 0
                consecutivePendingResponses = 0
                AppLog.event("SABR audio installed asynchronously refreshed player session hasPot=${updatedPot != null}")
            }
            // Keep requesting while WebView mints the replacement proof. YouTube deliberately
            // serves a short grace window of playable media with protection=2; consuming all of
            // it keeps playback alive on slower devices. Dry protection responses are excluded
            // from the stall budget below, and protection=3 media remains withheld.
            if (backoffTimeMs > 0) {
                val delay = backoffTimeMs.coerceAtMost(30_000L)
                backoffTimeMs = 0
                AppLog.event("SABR audio policy backoff=${delay}ms")
                var remaining = delay
                var shown = ""
                while (remaining > 0 && !cancelled) {
                    shown = "SABR requested backoff, waiting ${(remaining + 999L) / 1_000L}s"
                    PlaybackLoadStatus.showSabrBackoff(config.mediaId, shown)
                    val step = minOf(remaining, 1_000L)
                    Thread.sleep(step)
                    remaining -= step
                }
                PlaybackLoadStatus.clear(config.mediaId, shown)
                if (cancelled) return
            }
            iter++
            if (paceAheadBytes > 0) buffer.awaitDemand(paceAheadBytes) { cancelled }
            if (cancelled) return
            // Bind every response to the exact proof generation serialized in its request. A
            // delayed status for an older proof must not trigger another mint after a newer proof
            // has already become active (googlevideo parity).
            // Install the pending proof after pacing and backoff, at serialization time.
            pendingPoToken.getAndSet(null)?.let { refreshed ->
                poToken = refreshed.second
                val generation = poTokenGeneration.incrementAndGet()
                attestationStalls = 0
                dry = 0
                AppLog.event("SABR audio installed asynchronously refreshed streamer-context PoToken generation=$generation")
            }
            val requestPoTokenGeneration = poTokenGeneration.get()
            val body = SabrMessages.abrRequest(
                ustreamerConfig = ustreamerConfig,
                format = config.format,
                poToken = poToken,
                clientInfo = config.clientInfo,
                playerTimeMs = playerTimeMs,
                range = if (lastSeq > 0) SabrMessages.TrackState(config.format, bufEndMs, lastSeq, firstMs, firstSeq) else null,
                cookie = cookie,
                sabrContexts = ctxToSend.mapNotNull { ctxByType[it]?.encoded() },
                unsentSabrContexts = ctxByType.keys.filterNot { it in ctxToSend },
                initialized = initWritten,
                elapsedMs = android.os.SystemClock.elapsedRealtime() - sessionStartedAt,
                live = isLive,
            )
            val requestUrl = url.toHttpUrlOrNull()?.newBuilder()
                ?.setQueryParameter("rn", requestNumber.toString())
                ?.build()?.toString() ?: url
            requestNumber++
            val req = Request.Builder()
                .url(requestUrl)
                .header("User-Agent", config.userAgent)
                .header("Accept", "application/vnd.yt-ump")
                .header("Accept-Encoding", "identity")
                .header("Origin", "https://www.youtube.com")
                .header("Referer", "https://www.youtube.com/")
                .post(body.toRequestBody(protobuf))
                .build()
            // An HTTP failure is NOT recorded as a client stall — a 403 is usually an expired URL, not
            // this client's fault; the error mark surfaces it and the refresh path re-resolves fresh.
            val bytes = try {
                client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        val errBody = try { resp.body?.string() } catch (_: Exception) { null }
                        val respHdrs = resp.headers.joinToString("; ") { "${it.first}=${it.second}" }
                        val reqHdrs = req.headers.joinToString("; ") { "${it.first}=${it.second}" }
                        AppLog.event("SABR audio HTTP ${resp.code} msg=${resp.message} iter=$iter bodySize=${body.size} url=$requestUrl reqHdrs=[$reqHdrs] respHdrs=[$respHdrs] body=$errBody")
                        failStream("HTTP ${resp.code}", stall = false); return
                    }
                    resp.body?.bytes() ?: ByteArray(0)
                }
            } catch (e: java.io.IOException) {
                if (cancelled) return
                AppLog.event("SABR audio HTTP transient network error video=${config.mediaId} iter=$iter error=${e.message} — retrying")
                dry++
                Thread.sleep(1500L)
                continue
            }
            if (cancelled) return

            val parts = SabrUmp.parse(bytes)
            val headers = HashMap<Int, SabrMessages.MediaHeader>()
            var redirect: String? = null
            val sabrErrors = ArrayList<String>()
            var gotContext = false
            var protStatus = 0L
            var protMaxRetries = 0L
            var reloadToken: String? = null
            var snackbarPayload: String? = null
            for (p in parts) when (p.type) {
                SabrUmp.MEDIA_HEADER -> { val h = SabrMessages.parseMediaHeader(p.payload); headers[h.headerId] = h }
                SabrUmp.FORMAT_INITIALIZATION_METADATA -> SabrMessages.parseEndSegment(p.payload).let { if (it > 0) endSeg = it }
                SabrUmp.NEXT_REQUEST_POLICY -> {
                    val policy = SabrMessages.parseNextRequestPolicy(p.payload)
                    policy.playbackCookie?.let { cookie = it }
                    backoffTimeMs = policy.backoffTimeMs
                    if (iter == 1) AppLog.event(
                        "SABR audio policy target=${policy.targetAudioReadaheadMs} max=${policy.maxTimeSinceLastRequestMs} " +
                            "backoff=${policy.backoffTimeMs}"
                    )
                }
                SabrUmp.SABR_CONTEXT_UPDATE -> {
                    val update = SabrMessages.parseContextUpdate(p.payload)
                    val old = ctxByType[update.type]
                    if (update.type != 0L && update.value.isNotEmpty() && update.writePolicy != 0L
                        && !(update.writePolicy == 2L && old != null)) {
                        gotContext = gotContext || old == null || !old.value.contentEquals(update.value)
                        ctxByType[update.type] = update
                        if (update.sendByDefault) ctxToSend += update.type
                    }
                    if (iter == 1) AppLog.event(
                        "SABR audio context type=${update.type} scope=${update.scope} sendPresent=${update.hasSendByDefault} " +
                            "send=${update.sendByDefault} write=${update.writePolicy} value=${update.value.size}"
                    )
                }
                SabrUmp.SABR_CONTEXT_SENDING_POLICY -> {
                    val policy = SabrMessages.parseContextSendingPolicy(p.payload)
                    ctxToSend += policy.start
                    ctxToSend -= policy.stop.toSet()
                    policy.discard.forEach { ctxToSend -= it; ctxByType.remove(it) }
                }
                SabrUmp.SABR_REDIRECT -> redirect = SabrMessages.parseRedirectUrl(p.payload)
                SabrUmp.SABR_ERROR -> sabrErrors += SabrUmp.errorDescription(p.payload)
                SabrUmp.RELOAD_PLAYER_RESPONSE -> reloadToken = SabrUmp.reloadToken(p.payload)
                SabrUmp.SNACKBAR_MESSAGE -> snackbarPayload = p.payload.joinToString("") { "%02x".format(it) }
                SabrUmp.STREAM_PROTECTION_STATUS -> {
                    val status = SabrProto.read(p.payload)
                    protStatus = status.longAt(1)
                    protMaxRetries = status.longAt(2)
                    if (protStatus != 1L || iter <= 3) AppLog.event(
                        "SABR audio protection=$protStatus iter=$iter requestGeneration=$requestPoTokenGeneration " +
                            "currentGeneration=${poTokenGeneration.get()} maxRetries=$protMaxRetries"
                    )
                    Timber.tag(TAG).d("STREAM_PROTECTION_STATUS=$protStatus (1=OK,2=pending,3=attestation-required)")
                }
            }
            val staleProtectionResponse = protStatus >= SabrProtection.ATTESTATION_PENDING &&
                requestPoTokenGeneration != poTokenGeneration.get()
            if (staleProtectionResponse) {
                AppLog.event(
                    "SABR audio ignored stale protection=$protStatus requestGeneration=$requestPoTokenGeneration " +
                        "currentGeneration=${poTokenGeneration.get()}"
                )
                protStatus = 0L
            } else if (protStatus > 0L) {
                activeProtectionStatus = protStatus
                if (protStatus == 1L) protectionRejectCount = 0L
                if (protStatus == SabrProtection.ATTESTATION_REQUIRED) protectionRejectCount++
            }
            if (sabrErrors.isNotEmpty()) {
                AppLog.event("SABR audio error frame iter=$iter parts=${parts.size} headers=${headers.size} ${sabrErrors.joinToString()}")
                Timber.tag(TAG).w("SABR_ERROR at iter=$iter (segs so far: $lastSeq/$endSeg) — server rejected the request")
                failStream("SABR_ERROR", stall = true); return
            }
            // A required-attestation response rejects this complete player epoch. Rotate the WEB
            // player/CPN/BotGuard session instead of repeatedly minting from the rejected minter.
            // The existing disk spool remains intact, so playback can consume its grace buffer
            // while the replacement endpoint and proof are prepared.
            if (protStatus == SabrProtection.ATTESTATION_REQUIRED &&
                config.refreshPlayer != null && protectionSessionRefreshes < MAX_PROTECTION_SESSION_REFRESHES) {
                protectionSessionRefreshes++
                playerRefreshEpoch.incrementAndGet()
                pendingPlayerRefresh.set(null)
                pendingPoToken.set(null)
                AppLog.event(
                    "SABR audio rebuilding rejected protection session " +
                        "attempt=$protectionSessionRefreshes serverMaxRetries=$protMaxRetries",
                )
                val refreshed = runCatching { config.refreshPlayer?.invoke() }
                    .onFailure { AppLog.failure("SABR audio protection session refresh", it) }
                    .getOrNull()
                if (refreshed != null) {
                    url = refreshed.url
                    ustreamerConfig = refreshed.ustreamerConfig
                    val updatedPot = refreshed.poToken?.takeIf { it.isNotEmpty() }
                    if (updatedPot != null) {
                        poToken = updatedPot
                        poTokenGeneration.incrementAndGet()
                    } else {
                        config.refreshPoToken?.let { refresh ->
                            runCatching { refresh() }.onSuccess { proof ->
                                poToken = proof.second
                                poTokenGeneration.incrementAndGet()
                            }.onFailure { AppLog.failure("SABR audio proof after session refresh", it) }
                        }
                    }
                    requestNumber = 0
                    cookie = null
                    ctxByType.clear()
                    ctxToSend.clear()
                    dry = 0
                    startupEmptyResponses = 0
                    attestationStalls = 0
                    backoffTimeMs = 0L
                    activeProtectionStatus = 0L
                    lastProtectionRefreshStatus = 0L
                    protectionRejectCount = 0L
                    continue
                }
            }
            if (protStatus == SabrProtection.ATTESTATION_REQUIRED) {
                val baseRetries = protMaxRetries.takeIf { it > 0L } ?: 5L
                val allowedRetries = if (protectionSessionRefreshes >= MAX_PROTECTION_SESSION_REFRESHES) baseRetries.coerceAtMost(3L) else baseRetries
                if (protectionRejectCount >= allowedRetries) {
                    failStream("stream protection rejected after $protectionRejectCount attempts", stall = true)
                    return
                }
            }
            if (!reloadToken.isNullOrBlank() && config.reloadPlayer != null) {
                AppLog.event("SABR audio reloading player iter=$iter token=${reloadToken.length}")
                val refreshed = config.reloadPlayer.invoke(reloadToken)
                url = refreshed.first
                ustreamerConfig = refreshed.second
                url.toHttpUrlOrNull()?.queryParameter("pot")?.let { pot ->
                    runCatching { android.util.Base64.decode(pot, android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING) }
                        .getOrNull()?.takeIf { it.isNotEmpty() }?.let { poToken = it }
                }
                requestNumber = 0
                startupEmptyResponses = 0
                dry = 0
                continue
            }
            // Give a newly supplied SABR context one request to be echoed before replacing the
            // player session; refreshing here used to discard the server's CONTENT_ADS context.
            if (headers.isEmpty() && snackbarPayload != null && !gotContext && lastSeq == 0
                && emptySessionRefreshes < 2 && config.refreshPlayer != null) {
                emptySessionRefreshes++
                AppLog.event("SABR audio empty session; refreshing player attempt=$emptySessionRefreshes snackbar=$snackbarPayload")
                val refreshed = config.refreshPlayer.invoke()
                url = refreshed.url
                ustreamerConfig = refreshed.ustreamerConfig
                (refreshed.poToken?.takeIf { it.isNotEmpty() } ?: url.toHttpUrlOrNull()?.queryParameter("pot")?.let { pot ->
                    runCatching { android.util.Base64.decode(pot, android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING) }
                        .getOrNull()?.takeIf { it.isNotEmpty() }
                })?.let {
                    poToken = it
                    poTokenGeneration.incrementAndGet()
                }
                requestNumber = 0
                cookie = null
                ctxByType.clear()
                ctxToSend.clear()
                startupEmptyResponses = 0
                backoffTimeMs = 0
                dry = 0
                continue
            }
            var refreshedProtectionDuringStartup = false
            val startupResponseWithoutMedia = headers.isEmpty() && !initWritten && lastSeq == 0
            if (startupResponseWithoutMedia && protStatus >= SabrProtection.ATTESTATION_PENDING &&
                protStatus > lastProtectionRefreshStatus) {
                config.refreshPoToken?.let { refresh ->
                    lastProtectionRefreshAt = System.currentTimeMillis()
                    lastProtectionRefreshStatus = protStatus
                    runCatching { refresh() }
                        .onSuccess { refreshed ->
                            poToken = refreshed.second
                            poTokenGeneration.incrementAndGet()
                            attestationStalls = 0
                            refreshedProtectionDuringStartup = true
                            AppLog.event("SABR audio installed streamer-context PoToken during startup protection=$protStatus")
                        }
                        .onFailure { AppLog.failure("SABR audio startup streaming PoToken refresh", it) }
                }
            }
            if (startupResponseWithoutMedia && !refreshedProtectionDuringStartup) {
                startupEmptyResponses++
                AppLog.event(
                    "SABR audio startup empty response=$startupEmptyResponses refreshes=$emptySessionRefreshes " +
                        "context=$gotContext snackbar=${snackbarPayload != null} backoff=$backoffTimeMs"
                )
                // The first context-only response is normal: echo its SABR context on the next POST.
                // A second empty response means that handshake made no progress. Resolve a fresh
                // player session instead of allowing changing contexts to reset `dry` forever.
                if (startupEmptyResponses >= STARTUP_EMPTY_LIMIT) {
                    if (emptySessionRefreshes < MAX_STARTUP_REFRESHES && config.refreshPlayer != null) {
                        emptySessionRefreshes++
                        AppLog.event("SABR audio startup stalled; refreshing player attempt=$emptySessionRefreshes")
                        val refreshed = config.refreshPlayer.invoke()
                        url = refreshed.url
                        ustreamerConfig = refreshed.ustreamerConfig
                        (refreshed.poToken?.takeIf { it.isNotEmpty() } ?: url.toHttpUrlOrNull()?.queryParameter("pot")?.let { pot ->
                            runCatching { android.util.Base64.decode(pot, android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING) }
                                .getOrNull()?.takeIf { it.isNotEmpty() }
                        })?.let {
                            poToken = it
                            poTokenGeneration.incrementAndGet()
                        }
                        requestNumber = 0
                        cookie = null
                        ctxByType.clear()
                        ctxToSend.clear()
                        startupEmptyResponses = 0
                        backoffTimeMs = 0
                        dry = 0
                        continue
                    }
                    AppLog.event("SABR audio startup stalled after $emptySessionRefreshes refreshes")
                    failStream("startup context produced no media", stall = true)
                    return
                }
            } else if (headers.isNotEmpty()) {
                startupEmptyResponses = 0
            }
            if (iter == 1) AppLog.event("SABR audio first response bytes=${bytes.size} parts=${parts.size} headers=${headers.size} redirect=${redirect != null} protection=$protStatus types=${parts.joinToString { "${it.type}:${it.payload.size}" }}")
            if (iter == 1) Timber.tag(TAG).d("SABR first response: parts=${parts.size}, mediaHeaders=${headers.size}, endSeg=$endSeg, startTimeMs=$startTimeMs")

            // Pending protection still carries a valid grace window. Required protection does not:
            // never commit media returned with status 3, because it belongs to the rejected proof.
            val mediaAllowed = protStatus < SabrProtection.ATTESTATION_REQUIRED
            if (!mediaAllowed && headers.isNotEmpty()) AppLog.event(
                "SABR audio withholding media while protection=$protStatus headers=${headers.size} seq=$lastSeq",
            )
            // Which headers are NEW (not yet written): the init segment once, each sequence number once.
            // Resends of an already-written segment are skipped so a byte is never written twice.
            val newIds = if (!mediaAllowed) hashSetOf() else headers.values
                .filter { if (it.isInit) !initWritten else !seen.contains(it.seq) }
                .mapTo(hashSetOf()) { it.headerId }
            // Write each new segment's media bytes at its ABSOLUTE offset (startRange, then advance per part)
            // so reassembly is byte-exact regardless of arrival order - matches the proven harness.
            val writeCursor = HashMap<Int, Long>()
            var newSeg = false
            for (p in parts) {
                if (p.type != SabrUmp.MEDIA) continue
                val (id, prefix) = SabrMessages.mediaHeaderId(p.payload)
                if (id !in newIds) continue
                val header = headers[id] ?: continue
                val cursor = writeCursor.getOrPut(id) { header.startRange }
                val len = p.payload.size - prefix
                buffer.writeAt(cursor, p.payload, prefix, len)
                writeCursor[id] = cursor + len
            }
            for (h in headers.values) {
                if (h.headerId !in newIds) continue
                if (h.isInit) { initWritten = true } else {
                    seen.add(h.seq)
                    if (firstSeq == 0 || h.seq < firstSeq) { firstSeq = h.seq; firstMs = h.startMs }
                    if (firstWrittenOffset < 0 || h.startRange < firstWrittenOffset) {
                        val firstLanding = firstWrittenOffset < 0
                        firstWrittenOffset = h.startRange
                        if (firstLanding && firstWrittenOffset > 0) buffer.raiseDemandTo(firstWrittenOffset)
                    }
                    if (h.seq > lastSeq) lastSeq = h.seq
                    val end = h.startMs + h.durMs
                    if (end > bufEndMs) bufEndMs = end
                    newSeg = true
                }
            }
            playerTimeMs = if (isLive) {
                if (lastSeq > 0) bufEndMs else LIVE_EDGE_SENTINEL_MS
            } else maxOf(startTimeMs, bufEndMs)
            onProgress?.invoke(buffer.available())

            if (redirect != null && !newSeg) { url = prepared(redirect); continue }
            dry = if (newSeg || gotContext) 0
                else if (poTokenRefreshRunning.get()) dry
                else dry + 1
            if (poTokenRefreshRunning.get() && !newSeg) Thread.sleep(100L)
            if (isLive && !newSeg) {
                val waitMs = when {
                    backoffTimeMs > 0L -> backoffTimeMs.coerceIn(500L, 3_000L)
                    dry in 1..2 -> 1_000L
                    else -> 1_500L
                }
                Thread.sleep(waitMs)
            }
            // Attestation cap: a session whose PoToken can't satisfy stream protection gets a
            // small free window, then the server serves ONLY STREAM_PROTECTION_STATUS>=2 with no media
            // (proven live: tests/probe-mweb-sabr.mjs). Bail FAST with a clear reason instead of grinding
            // to the dry cap — the roster/stall fallback then moves to a client that can attest.
            attestationStalls = if (poTokenRefreshRunning.get()) 0 else
                SabrProtection.nextStalls(protStatus, madeProgress = newSeg, prev = attestationStalls)
            // Status 2 is an active request for a fresh proof, even when this response still
            // contains media. Mint on the transition instead of waiting for playback to exhaust
            // those last segments, then re-arm once YouTube accepts the proof with status 1.
            if (protStatus < SabrProtection.ATTESTATION_PENDING) {
                lastProtectionRefreshStatus = 0L
                consecutivePendingResponses = 0
            } else if (protStatus == SabrProtection.ATTESTATION_PENDING) {
                consecutivePendingResponses++
            }
            val protectionEscalated = protStatus >= SabrProtection.ATTESTATION_PENDING &&
                protStatus > lastProtectionRefreshStatus
            // A pending response describes the token used to build this request. YouTube's
            // reference SABR client asks the active minter for another proof after every pending
            // response once the previous mint has completed; status 2 is not a one-shot event.
            // Gating this on a 1 -> 2 transition leaves the session stuck forever after one
            // rejected renewal, which is exactly what drained playback at ~70 seconds.
            // A completed mint may land while the request made with the previous token is still
            // in flight. Its status=2 still describes that previous token. Let the next loop
            // install the already-pending proof before deciding whether another mint is needed.
            if (protStatus == SabrProtection.ATTESTATION_PENDING && pendingPoToken.get() == null) {
                config.refreshPoToken?.let { refresh ->
                    lastProtectionRefreshAt = System.currentTimeMillis()
                    if (poTokenRefreshRunning.compareAndSet(false, true)) {
                        val refreshEpoch = playerRefreshEpoch.get()
                        Thread({
                            runCatching { refresh() }
                                .onSuccess { refreshed ->
                                    if (playerRefreshEpoch.get() == refreshEpoch) pendingPoToken.set(refreshed)
                                }
                                .onFailure { AppLog.failure("SABR audio asynchronous streaming PoToken refresh", it) }
                            poTokenRefreshRunning.set(false)
                        }, "materialyt-audio-pot-${config.mediaId}").apply { isDaemon = true; start() }
                        AppLog.event("SABR audio refreshing streaming PoToken asynchronously protection=$protStatus")
                    }
                }
            }
            val protectionRefreshDue = !poTokenRefreshRunning.get() && (
                protStatus >= SabrProtection.ATTESTATION_REQUIRED && protectionEscalated ||
                    attestationStalls >= SabrProtection.REFRESH_AFTER_STALLS &&
                    System.currentTimeMillis() - lastProtectionRefreshAt >= SabrProtection.REFRESH_COOLDOWN_MS
                )
            var protectionTokenRefreshed = false
            if (protectionRefreshDue) {
                config.refreshPoToken?.let { refresh ->
                    lastProtectionRefreshAt = System.currentTimeMillis()
                    lastProtectionRefreshStatus = protStatus
                    runCatching { refresh() }
                        .onSuccess { refreshed ->
                            poToken = refreshed.second
                            poTokenGeneration.incrementAndGet()
                            attestationStalls = 0
                            dry = 0
                            protectionTokenRefreshed = true
                            AppLog.event("SABR audio installed streamer-context PoToken protection=$protStatus")
                        }
                        .onFailure { AppLog.failure("SABR audio streaming PoToken refresh", it) }
                }
            }
            // The protection status belongs to the request made with the previous token. Send the
            // freshly minted token on this same SABR session before considering any player reload.
            if (protectionTokenRefreshed) {
                continue
            }
            val refreshPlayer = config.refreshPlayer
            if (protStatus == SabrProtection.ATTESTATION_PENDING && consecutivePendingResponses >= 4 &&
                refreshPlayer != null && midStreamRefreshes < MAX_MIDSTREAM_REFRESHES &&
                pendingPlayerRefresh.get() == null && playerRefreshRunning.compareAndSet(false, true)
            ) {
                midStreamRefreshes++
                val attempt = midStreamRefreshes
                val refreshEpoch = playerRefreshEpoch.get()
                AppLog.event("SABR audio refreshing player session asynchronously protStatus=$protStatus consecutive=$consecutivePendingResponses attempt=$attempt")
                Thread({
                    runCatching { refreshPlayer() }
                        .onSuccess { refreshed ->
                            if (playerRefreshEpoch.get() == refreshEpoch) pendingPlayerRefresh.set(refreshed)
                        }
                        .onFailure { AppLog.failure("SABR audio async player refresh", it) }
                    playerRefreshRunning.set(false)
                }, "materialyt-audio-refresh-${config.mediaId}").apply { isDaemon = true; start() }
            }
            val midStreamNeedsRefresh = protStatus < SabrProtection.ATTESTATION_PENDING && dry >= 3 &&
                lastSeq > 0 && refreshPlayer != null && midStreamRefreshes < MAX_MIDSTREAM_REFRESHES
            if (midStreamNeedsRefresh && refreshPlayer != null) {
                midStreamRefreshes++
                consecutivePendingResponses = 0
                AppLog.event("SABR audio refreshing player session mid-stream protStatus=$protStatus stalls=$attestationStalls dry=$dry attempt=$midStreamRefreshes")
                val refreshed = runCatching { refreshPlayer() }
                    .onFailure { AppLog.failure("SABR audio mid-stream player refresh", it) }
                    .getOrNull()
                if (refreshed != null) {
                    url = refreshed.url
                    ustreamerConfig = refreshed.ustreamerConfig
                    (refreshed.poToken?.takeIf { it.isNotEmpty() } ?: refreshed.url.toHttpUrlOrNull()?.queryParameter("pot")?.let { pot ->
                        runCatching { android.util.Base64.decode(pot, android.util.Base64.URL_SAFE or android.util.Base64.NO_WRAP or android.util.Base64.NO_PADDING) }
                            .getOrNull()?.takeIf { it.isNotEmpty() }
                    })?.let {
                        poToken = it
                        poTokenGeneration.incrementAndGet()
                    }
                    requestNumber = 0
                    cookie = null
                    ctxByType.clear()
                    ctxToSend.clear()
                    dry = 0
                    attestationStalls = 0
                    backoffTimeMs = 0
                    lastProtectionRefreshStatus = 0
                    continue
                }
            }
            // Completion: end_segment_number when the server sent one, else BYTE coverage reaching
            // contentLength (a seeked session gets no endSeg — proven live).
            if (endSeg > 0 && lastSeq >= endSeg) break
            if (!isLive && tailDone()) break
        }

        when {
            cancelled -> return
            !isLive && buffer.completeFromZero() -> buffer.markComplete()
            !isLive && tailDone() -> buffer.notifyWaiters()
            isLive -> {
                AppLog.event("SABR audio live loop finished iter=$iter dry=$dry cancelled=$cancelled")
                failStream("live audio stream ended (dry=$dry)", stall = false)
            }
            else -> {
                Timber.tag(TAG).w("SABR incomplete: ${buffer.available()}/${config.format.contentLength} (seq $lastSeq/$endSeg, start=$startTimeMs)")
                AppLog.event("SABR audio incomplete drain ${buffer.available()}/${config.format.contentLength}")
                failStream("incomplete drain: ${buffer.available()}/${config.format.contentLength}", stall = true)
            }
        }
    }

    companion object {
        private const val TAG = "SabrSession"
        private const val LIVE_EDGE_SENTINEL_MS = 9007199254740991L
        private const val STARTUP_EMPTY_LIMIT = 2
        private const val MAX_STARTUP_REFRESHES = 2
        private const val MAX_MIDSTREAM_REFRESHES = 3
        private const val MAX_PROTECTION_SESSION_REFRESHES = 3
    }
}
