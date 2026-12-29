package com.x1colegal.materialyt
import androidx.compose.ui.platform.LocalFocusManager

import android.app.PictureInPictureParams
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.RemoteAction
import android.content.Intent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.util.Rational
import android.text.Html
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.support.v4.media.MediaMetadataCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import androidx.activity.ComponentActivity
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.toArgb
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media.app.NotificationCompat.MediaStyle
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.WindowInsets as ComposeWindowInsets
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color as ComposeColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.ClickableText
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.android.exoplayer2.C
import com.google.android.exoplayer2.ExoPlayer
import com.google.android.exoplayer2.DefaultRenderersFactory
import com.google.android.exoplayer2.ForwardingPlayer
import com.google.android.exoplayer2.mediacodec.MediaCodecSelector
import com.google.android.exoplayer2.DefaultLoadControl
import com.google.android.exoplayer2.MediaItem
import com.google.android.exoplayer2.PlaybackException
import com.google.android.exoplayer2.Player
import com.google.android.exoplayer2.Timeline
import com.google.android.exoplayer2.source.MediaSource
import com.google.android.exoplayer2.source.ProgressiveMediaSource
import com.google.android.exoplayer2.source.MergingMediaSource
import com.x1colegal.materialyt.classicdash.ClassicDashMediaFactory
import com.x1colegal.materialyt.hlshero.HlsHeroMediaFactory
import com.google.android.exoplayer2.util.Util
import com.google.android.exoplayer2.upstream.ByteArrayDataSource
import com.google.android.exoplayer2.upstream.DefaultHttpDataSource
import com.google.android.exoplayer2.upstream.HttpDataSource
import com.google.android.exoplayer2.upstream.DataSource
import com.google.android.exoplayer2.upstream.DataSpec
import com.google.android.exoplayer2.ext.okhttp.OkHttpDataSource
import com.google.android.exoplayer2.ui.AspectRatioFrameLayout
import com.google.android.exoplayer2.ui.PlayerControlView
import com.google.android.exoplayer2.ui.PlayerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import okhttp3.OkHttpClient
import okhttp3.Protocol
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

enum class ThemeMode { SYSTEM, LIGHT, DARK, OLED }
enum class CodecChoice(val label: String, val tokens: List<String>) {
    H264("AVC", listOf("avc1", "h264")),
    AV1("AV1", listOf("av01", "av1")), VP9("VP9", listOf("vp9", "vp09"))
}
enum class AudioCodecChoice(val label: String, val tokens: List<String>) {
    MP4A("MP4A / AAC", listOf("mp4a", "aac")), OPUS("Opus", listOf("opus")), VORBIS("Vorbis", listOf("vorbis"))
}
enum class QualityChoice(val label: String, val height: Int) {
    AUTO("Auto", 0), UHD2160("2160p", 2160), QHD1440("1440p", 1440), FHD1080("1080p", 1080), HD720("720p", 720), SD480("480p", 480), SD360("360p", 360)
}

private data class PlayerChoice(val url: String, val codec: String, val height: Int, val fps: Int, val bitrate: Int, val videoOnly: Boolean, val audioTrackName: String = "", val audioTrackId: String = "", val originalAudio: Boolean = false, val sabrFormat: SabrFormat? = null, val isLive: Boolean = false, val visionOsFormat: VisionOsFormat? = null)
private enum class VideoPhonePanel { MAIN, DETAILS, COMMENTS, LIVE_CHAT }

private fun shareVideoLink(context: Context, url: String) {
    if (Build.VERSION.SDK_INT >= 29) {
        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, url)
        }, "Share video"))
    } else {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("YouTube video", url))
        android.widget.Toast.makeText(context, "Video link copied", android.widget.Toast.LENGTH_SHORT).show()
    }
}

private val videoHttpClient by lazy {
    with(HttpBackend) {
        OkHttpClient.Builder()
            .configurePostQuantumTls()
            .protocols(listOf(Protocol.HTTP_2, Protocol.HTTP_1_1))
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }
}

internal fun videoDataSourceFactory(streamUrl: String): DataSource.Factory = ChunkedDataSource.Factory(
    OkHttpDataSource.Factory(videoHttpClient)
        .setDefaultRequestProperties(YouTubeRepository.mediaHeaders(streamUrl))
)

/** SABR uses protobuf POST requests; applying progressive-download Range chunking breaks them. */
internal fun sabrDataSourceFactory(streamUrl: String): DataSource.Factory =
    OkHttpDataSource.Factory(videoHttpClient)
        .setDefaultRequestProperties(YouTubeRepository.mediaHeaders(streamUrl))

private fun selectVideoStream(
    streams: List<PlayerChoice>,
    codec: CodecChoice,
    quality: QualityChoice,
    prioritizeQualityOverCodec: Boolean = PlaybackPreferences.prioritizeQualityOverCodec,
): PlayerChoice? {
    val valid = streams.filter { it.url.startsWith("http") }
    if (valid.isEmpty()) return null
    fun matchesCodec(stream: PlayerChoice): Boolean =
        codec.tokens.any { stream.codec.lowercase().contains(it) }
    if (prioritizeQualityOverCodec) {
        val comparator = if (quality == QualityChoice.AUTO) {
            compareBy<PlayerChoice> { it.height }
                .thenBy { it.fps }
                .thenBy { matchesCodec(it) }
                .thenBy { it.bitrate }
        } else {
            compareBy<PlayerChoice> { -kotlin.math.abs(it.height - quality.height) }
                .thenBy { it.height }
                .thenBy { it.fps }
                .thenBy { matchesCodec(it) }
                .thenBy { it.bitrate }
        }
        return valid.maxWithOrNull(comparator)
    }
    val matchingCodec = valid.filter(::matchesCodec)
    if (quality == QualityChoice.AUTO) return (matchingCodec.ifEmpty { valid }).maxByOrNull { it.height }
    matchingCodec.firstOrNull { it.height == quality.height }?.let { return it }
    matchingCodec.minByOrNull { kotlin.math.abs(it.height - quality.height) }?.let { return it }
    valid.firstOrNull { it.height == quality.height }?.let { return it }
    return valid.minByOrNull { kotlin.math.abs(it.height - quality.height) }
}

private fun selectAudioStream(streams: List<PlayerChoice>, preferredCodec: AudioCodecChoice): PlayerChoice? {
    val valid = streams.filter { it.url.startsWith("http") }
    val originals = valid.filter { it.originalAudio || it.audioTrackName.contains("original", true) }.ifEmpty { valid }
    val matching = originals.filter { track -> preferredCodec.tokens.any { token -> track.codec.contains(token, true) } }
    return matching.maxByOrNull { it.bitrate } ?: originals.maxByOrNull { it.bitrate } ?: valid.maxByOrNull { it.bitrate }
}

private fun dedupeAudioChoices(streams: List<PlayerChoice>): List<PlayerChoice> =
    streams.sortedByDescending { it.bitrate }
        .distinctBy { stream ->
            val trackKey = stream.audioTrackName.ifBlank { stream.audioTrackId }.lowercase()
            val codecFamily = stream.codec.substringBefore('.').lowercase()
            "$trackKey|$codecFamily"
        }

private fun audioChoiceKey(stream: PlayerChoice): String = when {
    stream.audioTrackName.isNotBlank() -> "name:${stream.audioTrackName.lowercase()}|${stream.codec.substringBefore('.').lowercase()}"
    stream.audioTrackId.isNotBlank() -> "id:${stream.audioTrackId}|${stream.codec.substringBefore('.').lowercase()}"
    stream.sabrFormat != null -> "itag:${stream.sabrFormat.itag}"
    stream.visionOsFormat != null -> "visionos:${stream.visionOsFormat.itag}"
    else -> "stream:${stream.url}|${stream.codec.lowercase()}|${stream.bitrate}"
}

private fun visibleAudioChoices(streams: List<PlayerChoice>, selected: PlayerChoice?): List<PlayerChoice> =
    (streams + listOfNotNull(selected)).distinctBy(::audioChoiceKey)

private fun audioChoiceLabel(stream: PlayerChoice): String = stream.audioTrackName.ifBlank {
    if (stream.originalAudio) "Original audio" else "Default audio"
}

private fun formatTime(milliseconds: Long): String {
    val totalSeconds = (milliseconds.coerceAtLeast(0L) / 1000)
    return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
}

private fun unwrapYouTubeRedirect(url: String): String {
    val uri = runCatching { android.net.Uri.parse(url) }.getOrNull() ?: return url
    val youtubeHost = uri.host.orEmpty().lowercase().let { it == "youtube.com" || it.endsWith(".youtube.com") }
    if (!youtubeHost || uri.path != "/redirect") return url
    return uri.getQueryParameter("q")?.takeIf(String::isNotBlank)
        ?: uri.getQueryParameter("url")?.takeIf(String::isNotBlank)
        ?: url
}

@OptIn(ExperimentalFoundationApi::class)
private fun Modifier.autoMarquee(): Modifier = basicMarquee(
    iterations = Int.MAX_VALUE,
    initialDelayMillis = 1_500,
    repeatDelayMillis = 2_000
)

@Composable
private fun CenteredMusicTitle(text: String, style: TextStyle, modifier: Modifier = Modifier) {
    val measurer = rememberTextMeasurer()
    BoxWithConstraints(Modifier.fillMaxWidth().then(modifier), contentAlignment = Alignment.Center) {
        val availableWidth = with(androidx.compose.ui.platform.LocalDensity.current) { maxWidth.roundToPx() }
        val overflows = remember(text, style, availableWidth) {
            measurer.measure(text = text, style = style, maxLines = 1, softWrap = false).size.width > availableWidth
        }
        Text(
            text,
            modifier = if (overflows) Modifier.fillMaxWidth().autoMarquee() else Modifier.fillMaxWidth(),
            color = ComposeColor.White,
            style = style,
            maxLines = 1,
            softWrap = false,
            textAlign = if (overflows) TextAlign.Start else TextAlign.Center,
        )
    }
}
enum class AppColor(val title: String, val seed: Long) {
    PURPLE("Purple", 0xFF8B5CF6), RED("YouTube Red", 0xFFFF1744), BLUE("Bright Blue", 0xFF2196F3), BLUE_CYAN("Blue Cyan", 0xFF00B8D4),
    GREEN("Forest", 0xFF43A047), ORANGE("Amber", 0xFFFF8F00), PINK("Rose", 0xFFFF4081), TEAL("Teal", 0xFF00A896),
    INDIGO("Indigo", 0xFF4555A5), CYAN("Cyan", 0xFF006874), LIME("Lime", 0xFF526600),
    BROWN("Cocoa", 0xFF805610), MAGENTA("Magenta", 0xFF9C3D88), SLATE("Slate", 0xFF526070)
}

class MainActivity : ComponentActivity() {
    companion object { private const val ACTION_PIP_TOGGLE = "com.x1colegal.materialyt.PIP_TOGGLE" }
    private var player: ExoPlayer? = null
    fun registerCurrentPlayer(p: ExoPlayer) {
        if (player !== p) pipAspectRatio = Rational(16, 9)
        player = p
    }
    fun unregisterCurrentPlayer(p: ExoPlayer) {
        if (player === p) player = null
    }
    fun isCurrentPlayer(p: ExoPlayer): Boolean = player === p
    fun resetPipAspectRatioForNewVideo() {
        pipAspectRatio = Rational(16, 9)
    }
    private var visiblePlayerView: PlayerView? = null
    private var videoPlayerActive = false
    private var playerUiActive = false
    private var musicSystemBarsActive by mutableStateOf(false)
    private var musicSystemBarsOwners = 0
    private var savedStatusBarColor: Int? = null
    private var savedNavigationBarColor: Int? = null
    private var savedLightNavigationBars: Boolean? = null
    private var savedNavigationBarContrast: Boolean? = null
    private var immersiveActive = false
    private var suppressNextAutoPip = false
    private var pipAspectRatio = Rational(16, 9)
    var isFullscreen by mutableStateOf(false)
        private set
    var pipMode by mutableStateOf(false)
        private set
    var incomingYouTubeUrl by mutableStateOf<String?>(null)
        private set
    fun consumeIncomingYouTubeUrl() { incomingYouTubeUrl = null }
    fun openExternalLink(uri: android.net.Uri) {
        suppressNextAutoPip = true
        runCatching { startActivity(Intent(Intent.ACTION_VIEW, uri)) }
            .onFailure { suppressNextAutoPip = false }
        window.decorView.postDelayed({ suppressNextAutoPip = false }, 1_500L)
    }
    private fun isPipPlaying(p: ExoPlayer?): Boolean =
        p != null && (p.isPlaying || (p.playWhenReady && p.playbackState != Player.STATE_ENDED))

    private val pipReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == ACTION_PIP_TOGGLE) {
                player?.let {
                    if (isPipPlaying(it)) {
                        it.pause()
                    } else {
                        if (it.playbackState == Player.STATE_ENDED) it.seekTo(0L)
                        it.play()
                    }
                }
                updatePipAction()
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppLog.init(this)
        // Establish the edge-to-edge decor before Compose creates the app surface. On Android
        // 5-7, opting in only after opening a player can leave that surface permanently inset
        // below the status bar, exposing the light theme's white window background.
        enableEdgeToEdge()
        incomingYouTubeUrl = intent?.takeIf { it.action == Intent.ACTION_VIEW }?.dataString
        CookieManager.getInstance().setAcceptCookie(true)
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(pipReceiver, IntentFilter(ACTION_PIP_TOGGLE), RECEIVER_NOT_EXPORTED)
        else @Suppress("DEPRECATION") registerReceiver(pipReceiver, IntentFilter(ACTION_PIP_TOGGLE))
        if (Build.VERSION.SDK_INT >= 33) requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS), 71)
        setContent { MaterialYtRoot(this) { player = it } }
        ensureDecorContentEdgeToEdge()
    }

    private fun ensureDecorContentEdgeToEdge() {
        // Android 5+'s internal screen_simple(_overlay_action_mode) layout marks the parent of
        // android.R.id.content as fitsSystemWindows=true. WindowCompat only sets the legacy
        // layout flags on legacy releases, so that internal parent can still consume the status-bar inset
        // before Compose receives it. Compose owns all insets in this app; stop the decor parent
        // from consuming them first.
        val content = window.findViewById<View>(android.R.id.content)
        val decorContentRoot = content?.parent as? View ?: return
        decorContentRoot.fitsSystemWindows = false
        decorContentRoot.requestApplyInsets()
        decorContentRoot.requestLayout()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == Intent.ACTION_VIEW) incomingYouTubeUrl = intent.dataString
    }

    private val artworkCache = mutableMapOf<String, android.graphics.Bitmap>()
    private val playbackNotificationScope = kotlinx.coroutines.CoroutineScope(Dispatchers.Main + kotlinx.coroutines.SupervisorJob())

    fun showPlaybackNotification(session: MediaSessionCompat, title: String, subtitle: String, thumbnailUrl: String?, playing: Boolean) {
        val channelId = "materialyt_app_playback"
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) manager.createNotificationChannel(NotificationChannel(channelId, "Playback", NotificationManager.IMPORTANCE_LOW))
        val launch = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0)

        fun notifyWithBitmap(bitmap: android.graphics.Bitmap?) {
            val builder = NotificationCompat.Builder(this, channelId).setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title).setContentText(subtitle).setContentIntent(launch).setOnlyAlertOnce(true)
                .setOngoing(playing).setVisibility(NotificationCompat.VISIBILITY_PUBLIC).setCategory(NotificationCompat.CATEGORY_TRANSPORT)
                .setStyle(MediaStyle().setMediaSession(session.sessionToken))
            val metaBuilder = MediaMetadataCompat.Builder()
                .putString(MediaMetadataCompat.METADATA_KEY_TITLE, title)
                .putString(MediaMetadataCompat.METADATA_KEY_DISPLAY_TITLE, title)
                .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, subtitle)
                .putString(MediaMetadataCompat.METADATA_KEY_DISPLAY_SUBTITLE, subtitle)
            if (bitmap != null) {
                builder.setLargeIcon(bitmap)
                metaBuilder.putBitmap(MediaMetadataCompat.METADATA_KEY_ALBUM_ART, bitmap)
                metaBuilder.putBitmap(MediaMetadataCompat.METADATA_KEY_ART, bitmap)
                metaBuilder.putBitmap(MediaMetadataCompat.METADATA_KEY_DISPLAY_ICON, bitmap)
            }
            if (!thumbnailUrl.isNullOrBlank()) {
                metaBuilder.putString(MediaMetadataCompat.METADATA_KEY_ALBUM_ART_URI, thumbnailUrl)
                metaBuilder.putString(MediaMetadataCompat.METADATA_KEY_DISPLAY_ICON_URI, thumbnailUrl)
            }
            session.setMetadata(metaBuilder.build())
            manager.notify(72, builder.build())
        }

        val cached = thumbnailUrl?.let { artworkCache[it] }
        notifyWithBitmap(cached)
        if (cached == null && !thumbnailUrl.isNullOrBlank()) {
            playbackNotificationScope.launch {
                val loaded = withContext(Dispatchers.IO) {
                    runCatching {
                        val conn = java.net.URL(thumbnailUrl).openConnection()
                        conn.connectTimeout = 5000
                        conn.readTimeout = 5000
                        android.graphics.BitmapFactory.decodeStream(conn.getInputStream())
                    }.getOrNull()
                }
                if (loaded != null) {
                    artworkCache[thumbnailUrl] = loaded
                    notifyWithBitmap(loaded)
                }
            }
        }
    }

    fun stopPlaybackNotification() { getSystemService(NotificationManager::class.java).cancel(72) }
    fun showMusicNotification(session: MediaSessionCompat, track: FeedItem, playing: Boolean) {
        showPlaybackNotification(session, track.title, track.subtitle, track.thumbnail, playing)
    }
    fun stopMusicNotification() { stopPlaybackNotification() }

    fun fullscreen(enabled: Boolean) {
        isFullscreen = enabled
        requestedOrientation = if (enabled) ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE else ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        if (enabled) {
            WindowCompat.setDecorFitsSystemWindows(window, false)
            applyFullscreenState()
        } else {
            applyRequestedSystemBars()
            // Orientation/configuration changes can reapply the old fullscreen window flags
            // after this call. Restore the fitted viewport again on the following frames.
            window.decorView.post { if (!isFullscreen && !pipMode) applyRequestedSystemBars() }
            window.decorView.postDelayed({ if (!isFullscreen && !pipMode) applyRequestedSystemBars() }, 300L)
        }
    }

    private var appUsesDarkSystemBars = true

    fun appThemeDark(dark: Boolean) {
        appUsesDarkSystemBars = dark
        // The music player owns both system bars and intentionally keeps its existing treatment.
        if (!musicSystemBarsActive && !isFullscreen && !pipMode) {
            WindowCompat.getInsetsController(window, window.decorView)
                .isAppearanceLightNavigationBars = !dark
        }
    }

    private fun restoreNormalSystemBars() {
        window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_VISIBLE
        // Edge-to-edge is established once in onCreate. Toggling decor fitting back to true and
        // then false when a player opens leaves the Android 5-7 decor surface inset permanently.
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightNavigationBars = !appUsesDarkSystemBars
            show(WindowInsetsCompat.Type.systemBars())
        }
        window.decorView.requestApplyInsets()
    }

    private fun applyFullscreenState() {
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        if (isFullscreen) {
            insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            insetsController.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            insetsController.show(WindowInsetsCompat.Type.systemBars())
        }
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = if (isFullscreen) {
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or
                View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        } else View.SYSTEM_UI_FLAG_VISIBLE
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        // Gesture-navigation app switching takes its transition snapshot after focus is lost,
        // not after the activity is resumed. Preserve the same edge-to-edge viewport on both
        // sides of that focus transition so the snapshot never contains fitted black bars.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        ensureDecorContentEdgeToEdge()
        applyRequestedSystemBars()
    }

    override fun onStart() {
        super.onStart()
        // Recents/slide-to-open may restore the platform's fitted black system bars before
        // onResume. Keep the decor edge-to-edge throughout that transition so Compose never
        // receives a smaller viewport for an intermediate frame.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        ensureDecorContentEdgeToEdge()
        applyRequestedSystemBars()
    }

    override fun onResume() {
        super.onResume()
        WindowCompat.setDecorFitsSystemWindows(window, false)
        ensureDecorContentEdgeToEdge()
        applyRequestedSystemBars()
        // Android may restore its navigation bar after this activity regains focus,
        // after onWindowFocusChanged has already fired. Reapply the player-owned
        // state on the next frame and once more after the system transition settles.
        window.decorView.post { applyRequestedSystemBars() }
        window.decorView.postDelayed({ applyRequestedSystemBars() }, 250L)
    }

    override fun onPause() {
        // A horizontal swipe on the gesture navigation handle pauses the activity while its
        // window remains visible. Reassert the player-owned transparent bars before Android
        // captures/scales that live window for the switch animation.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        ensureDecorContentEdgeToEdge()
        applyRequestedSystemBars()
        super.onPause()
    }

    private var lastLoggedSystemBarsSummary: String? = null

    private fun applyRequestedSystemBars() {
        if (pipMode) return
        val state = when {
            isFullscreen -> "fullscreen"
            musicSystemBarsActive -> "music"
            immersiveActive -> "immersive"
            playerUiActive -> "player-ui"
            else -> "normal"
        }
        val summary = "system bars apply state=$state fullscreen=$isFullscreen music=$musicSystemBarsActive " +
            "immersive=$immersiveActive video=$videoPlayerActive playerUi=$playerUiActive"
        if (summary != lastLoggedSystemBarsSummary) {
            lastLoggedSystemBarsSummary = summary
            AppLog.event(summary)
        }
        when (state) {
            "fullscreen" -> applyFullscreenState()
            "music" -> applyMusicPlayerSystemBars()
            "player-ui" -> applyVideoPlayerSystemBars()
            "immersive" -> applyImmersiveState()
            else -> restoreNormalSystemBars()
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        window.decorView.post {
            applyRequestedSystemBars()
        }
    }

    override fun onStop() {
        super.onStop()
        if (!pipMode && !getSharedPreferences("settings", 0).getBoolean("background_play", false)) {
            player?.pause()
            
        }
    }

    fun pip() {
        visiblePlayerView?.hideController()
        // Never carry a stale aspect ratio from a previous video into a new PiP window.
        // ExoPlayer may briefly report an empty VideoSize while its Surface is moving.
        pipAspectRatio = currentVideoAspectRatio() ?: Rational(16, 9)
        if (Build.VERSION.SDK_INT >= 26) enterPictureInPictureMode(pipParams())
    }

    private fun currentVideoAspectRatio(): Rational? {
        val videoSize = player?.videoSize ?: return null
        if (videoSize.width <= 0 || videoSize.height <= 0) return null
        val ratio = normalizedPipRatio(videoSize.width, videoSize.height, videoSize.pixelWidthHeightRatio) ?: return null
        return Rational((ratio * 1_000).roundToInt(), 1_000)
    }

    private fun normalizedPipRatio(width: Int, height: Int, pixelRatio: Float): Float? {
        if (width <= 0 || height <= 0) return null
        val ratio = width.toFloat() * pixelRatio / height
        if (!ratio.isFinite() || ratio <= 0f) return null
        // Android accepts PiP windows from roughly 1:2.39 through 2.39:1.
        // Preserve the real ratio inside that range; clamp only genuinely wider/taller
        // media so PlayerView letterboxes it instead of falling back to a 16:9 window.
        return ratio.coerceIn(1f / 2.39f, 2.39f)
    }

    fun updatePipAspectRatio(width: Int, height: Int, pixelRatio: Float) {
        val ratio = normalizedPipRatio(width, height, pixelRatio) ?: return
        pipAspectRatio = Rational((ratio * 1_000).roundToInt(), 1_000)
        if (Build.VERSION.SDK_INT >= 26 && isInPictureInPictureMode) {
            setPictureInPictureParams(pipParams())
        }
    }

    private fun pipParams(): PictureInPictureParams {
        val playing = isPipPlaying(player)
        val intent = PendingIntent.getBroadcast(this, 73, Intent(ACTION_PIP_TOGGLE).setPackage(packageName),
            PendingIntent.FLAG_UPDATE_CURRENT or if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0)
        val action = RemoteAction(
            android.graphics.drawable.Icon.createWithResource(this, if (playing) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play),
            if (playing) "Pause" else "Play", if (playing) "Pause video" else "Play video", intent
        )
        return PictureInPictureParams.Builder().setAspectRatio(pipAspectRatio).setActions(listOf(action)).build()
    }

    fun updatePipAction() {
        if (Build.VERSION.SDK_INT >= 26 && isInPictureInPictureMode) setPictureInPictureParams(pipParams())
    }


    fun visiblePlayerView(view: PlayerView?) { visiblePlayerView = view }
    fun clearVisiblePlayerView(owner: ExoPlayer) {
        // Disposal of the previous video's effect may run after the replacement player has
        // already registered its reused AndroidView. Never clear that new PiP surface.
        if (player === owner) visiblePlayerView = null
    }

    val isMusicPlayerActive: Boolean get() = musicSystemBarsActive

    override fun onPictureInPictureModeChanged(isInPictureInPictureMode: Boolean, newConfig: Configuration) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        pipMode = isInPictureInPictureMode
        if (isInPictureInPictureMode) {
            visiblePlayerView?.hideController()
            // The decoder can publish its final dimensions during the PiP transition.
            // Reapply them after Android has created the PiP task so the window cannot
            // remain square or retain the previous video's shape.
            window.decorView.post {
                currentVideoAspectRatio()?.let { pipAspectRatio = it }
                if (Build.VERSION.SDK_INT >= 26 && this.isInPictureInPictureMode) {
                    setPictureInPictureParams(pipParams())
                }
            }
        } else {
            applyRequestedSystemBars()
        }
    }

    fun videoPlayerActive(value: Boolean) {
        videoPlayerActive = value
        if (!isFullscreen && !pipMode) applyRequestedSystemBars()
    }

    fun playerUiActive(value: Boolean) {
        playerUiActive = value
        if (!isFullscreen && !pipMode) applyRequestedSystemBars()
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (suppressNextAutoPip) {
            suppressNextAutoPip = false
            return
        }
        if (Build.VERSION.SDK_INT >= 26 && videoPlayerActive && player?.isPlaying == true && !isInPictureInPictureMode) pip()
    }

    fun immersive(enabled: Boolean) {
        immersiveActive = enabled
        if (enabled) {
            musicSystemBarsOwners = 0
            musicSystemBarsActive = false
        }
        if (enabled) applyImmersiveState() else restoreNormalSystemBars()
    }

    private fun applyImmersiveState() {
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        insetsController.hide(WindowInsetsCompat.Type.systemBars())
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
    }

    fun musicPlayerSystemBars(enabled: Boolean) {
        val wasActive = musicSystemBarsOwners > 0
        musicSystemBarsOwners = if (enabled) musicSystemBarsOwners + 1
            else (musicSystemBarsOwners - 1).coerceAtLeast(0)
        val active = musicSystemBarsOwners > 0
        if (active && !wasActive) {
            savedStatusBarColor = window.statusBarColor
            savedNavigationBarColor = window.navigationBarColor
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            savedLightNavigationBars = controller.isAppearanceLightNavigationBars
            if (Build.VERSION.SDK_INT >= 29) savedNavigationBarContrast = window.isNavigationBarContrastEnforced
        }
        musicSystemBarsActive = active
        if (!active) {
            immersiveActive = false
            savedStatusBarColor?.let { window.statusBarColor = it }
            savedNavigationBarColor?.let { window.navigationBarColor = it }
            savedLightNavigationBars?.let {
                WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightNavigationBars = it
            }
            if (Build.VERSION.SDK_INT >= 29) savedNavigationBarContrast?.let { window.isNavigationBarContrastEnforced = it }
            savedStatusBarColor = null
            savedNavigationBarColor = null
            savedLightNavigationBars = null
            savedNavigationBarContrast = null
            immersive(false)
            return
        }
        immersiveActive = false
        applyMusicPlayerSystemBars()
    }

    private fun applyMusicPlayerSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        ensureDecorContentEdgeToEdge()
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS)
        window.addFlags(android.view.WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
        insetsController.isAppearanceLightStatusBars = false
        insetsController.isAppearanceLightNavigationBars = false
        insetsController.show(WindowInsetsCompat.Type.systemBars())
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE or
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
    }

    private fun applyVideoPlayerSystemBars() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        insetsController.isAppearanceLightNavigationBars = !appUsesDarkSystemBars
        insetsController.show(WindowInsetsCompat.Type.systemBars())
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
    }

    override fun onDestroy() { runCatching { unregisterReceiver(pipReceiver) }; player?.release(); super.onDestroy() }
}

private fun colorScheme(seed: ComposeColor, dark: Boolean, oled: Boolean): ColorScheme {
    fun mix(color: ComposeColor, target: ComposeColor, amount: Float) = ComposeColor(
        red = color.red + (target.red - color.red) * amount,
        green = color.green + (target.green - color.green) * amount,
        blue = color.blue + (target.blue - color.blue) * amount,
        alpha = 1f
    )
    val primary = seed
    val secondary = mix(seed, if (dark) ComposeColor.White else ComposeColor(0xFF203040), if (dark) .12f else .20f)
    val tertiary = mix(seed, ComposeColor(0xFFFF4081), .24f)
    return if (dark) darkColorScheme(
        primary = primary, onPrimary = ComposeColor.Black, primaryContainer = mix(seed, ComposeColor.Black, .48f),
        onPrimaryContainer = mix(seed, ComposeColor.White, .78f),
        secondary = secondary, onSecondary = ComposeColor.Black,
        secondaryContainer = mix(seed, ComposeColor.Black, .58f), onSecondaryContainer = mix(seed, ComposeColor.White, .84f),
        tertiary = tertiary, onTertiary = ComposeColor.Black,
        tertiaryContainer = mix(tertiary, ComposeColor.Black, .58f), onTertiaryContainer = mix(tertiary, ComposeColor.White, .84f),
        background = if (oled) ComposeColor.Black else ComposeColor(0xFF111318),
        surface = if (oled) ComposeColor.Black else ComposeColor(0xFF111318),
        surfaceVariant = if (oled) ComposeColor(0xFF121212) else mix(seed, ComposeColor(0xFF202124), .8f)
    ) else lightColorScheme(
        primary = primary, onPrimary = ComposeColor.White, primaryContainer = mix(seed, ComposeColor.White, .80f),
        onPrimaryContainer = mix(seed, ComposeColor.Black, .55f),
        secondary = secondary, onSecondary = ComposeColor.White,
        secondaryContainer = mix(seed, ComposeColor.White, .82f), onSecondaryContainer = mix(seed, ComposeColor.Black, .58f),
        tertiary = tertiary, onTertiary = ComposeColor.White,
        tertiaryContainer = mix(tertiary, ComposeColor.White, .82f), onTertiaryContainer = mix(tertiary, ComposeColor.Black, .58f),
        background = mix(seed, ComposeColor.White, .96f), surface = mix(seed, ComposeColor.White, .96f),
        surfaceVariant = mix(seed, ComposeColor.White, .88f)
    )
}

private fun Throwable.isExpectedCancellation(): Boolean =
    this is kotlinx.coroutines.CancellationException ||
        message.equals("Canceled", ignoreCase = true) ||
        message?.contains("Superseded feed", ignoreCase = true) == true ||
        cause?.takeIf { it !== this }?.isExpectedCancellation() == true

@Composable
private fun KeyboardDismissContainer(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    val imeVisible = ComposeWindowInsets.ime.getBottom(density) > 0
    var wasImeVisible by remember { mutableStateOf(false) }
    LaunchedEffect(imeVisible) {
        if (wasImeVisible && !imeVisible) {
            focusManager.clearFocus(force = true)
        }
        wasImeVisible = imeVisible
    }
    Box(
        modifier = modifier.pointerInput(Unit) {
            awaitPointerEventScope {
                var downPos: androidx.compose.ui.geometry.Offset? = null
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Final)
                    val change = event.changes.firstOrNull() ?: continue
                    if (event.type == PointerEventType.Press && change.changedToDownIgnoreConsumed()) {
                        downPos = change.position
                    } else if (event.type == PointerEventType.Release && change.changedToUpIgnoreConsumed()) {
                        val start = downPos
                        downPos = null
                        if (start != null && (change.position - start).getDistance() < viewConfiguration.touchSlop && !change.isConsumed) {
                            focusManager.clearFocus(force = true)
                            keyboardController?.hide()
                        }
                    }
                }
            }
        },
        content = content,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AutoScrollOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    singleLine: Boolean = false,
    placeholder: (@Composable () -> Unit)? = null,
    label: (@Composable () -> Unit)? = null,
    shape: androidx.compose.ui.graphics.Shape = OutlinedTextFieldDefaults.shape,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else 6,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: androidx.compose.foundation.text.input.KeyboardActionHandler? = null,
) {
    val state = androidx.compose.foundation.text.input.rememberTextFieldState(value)
    val latestOnValueChange by rememberUpdatedState(onValueChange)
    LaunchedEffect(value) {
        if (value != state.text.toString()) {
            state.edit {
                replace(0, length, value)
            }
        }
    }
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }.collect { current ->
            if (current != value) latestOnValueChange(current)
        }
    }
    val scrollState = rememberScrollState()
    val interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val textColor = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
    androidx.compose.foundation.text.BasicTextField(
        state = state,
        modifier = modifier,
        enabled = enabled,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = textColor),
        cursorBrush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary),
        lineLimits = if (singleLine) androidx.compose.foundation.text.input.TextFieldLineLimits.SingleLine
        else androidx.compose.foundation.text.input.TextFieldLineLimits.MultiLine(
            minHeightInLines = minLines,
            maxHeightInLines = maxLines,
        ),
        scrollState = scrollState,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = keyboardActions,
        interactionSource = interactionSource,
        decorator = androidx.compose.foundation.text.input.TextFieldDecorator { innerTextField ->
            OutlinedTextFieldDefaults.DecorationBox(
                value = state.text.toString(),
                innerTextField = innerTextField,
                enabled = enabled,
                singleLine = singleLine,
                visualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
                interactionSource = interactionSource,
                placeholder = placeholder,
                label = label,
                container = {
                    OutlinedTextFieldDefaults.Container(
                        enabled = enabled,
                        isError = false,
                        interactionSource = interactionSource,
                        shape = shape,
                    )
                },
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            )
        },
    )
}

@Composable
private fun MaterialYtRoot(activity: MainActivity, onPlayer: (ExoPlayer) -> Unit) {
    val registerPlayer: (ExoPlayer) -> Unit = { p ->
        activity.registerCurrentPlayer(p)
        onPlayer(p)
    }
    val prefs = remember { activity.getSharedPreferences("settings", 0) }
    var theme by remember { mutableStateOf(runCatching { ThemeMode.valueOf(prefs.getString("theme", "OLED")!!) }.getOrDefault(ThemeMode.OLED)) }
    var color by remember { mutableStateOf(runCatching { AppColor.valueOf(prefs.getString("color", "PURPLE")!!) }.getOrDefault(AppColor.PURPLE)) }
    var codec by remember { mutableStateOf(runCatching { CodecChoice.valueOf(prefs.getString("codec", "H264")!!) }.getOrDefault(CodecChoice.H264)) }
    var audioCodec by remember { mutableStateOf(runCatching { AudioCodecChoice.valueOf(prefs.getString("audio_codec", "MP4A")!!) }.getOrDefault(AudioCodecChoice.MP4A)) }
    var quality by remember { mutableStateOf(runCatching { QualityChoice.valueOf(prefs.getString("quality", "AUTO")!!) }.getOrDefault(QualityChoice.AUTO)) }
    var videoDecoderMode by remember { mutableStateOf(runCatching { DecoderMode.valueOf(prefs.getString("video_decoder_mode", "AUTO")!!) }.getOrDefault(DecoderMode.AUTO)) }
    var audioDecoderMode by remember { mutableStateOf(runCatching { DecoderMode.valueOf(prefs.getString("audio_decoder_mode", "AUTO")!!) }.getOrDefault(DecoderMode.AUTO)) }
    var vodTransport by remember { mutableStateOf(runCatching { VodTransport.valueOf(prefs.getString("vod_transport", "SABR")!!) }.getOrDefault(VodTransport.SABR)) }
    remember {
        PlaybackPreferences.prioritizeQualityOverCodec = prefs.getBoolean("prioritize_quality_over_codec", false)
        PlaybackPreferences.showSabrBackoffDuringBuffering = prefs.getBoolean("show_sabr_backoff_during_buffering", false)
        PlaybackPreferences.shortsPreBuffer = prefs.getBoolean("shorts_pre_buffer", true)
        PlaybackPreferences.shortsEarlierList = prefs.getBoolean("shorts_earlier_list", true)
        PlaybackPreferences.vodTransport = vodTransport
        PlaybackPreferences.separateLiveTransport = prefs.getBoolean("separate_live_transport", false)
        PlaybackPreferences.liveTransport = runCatching { VodTransport.valueOf(prefs.getString("live_transport", "SABR")!!) }.getOrDefault(VodTransport.SABR)
        PlaybackPreferences.separateMusicTransport = prefs.getBoolean("separate_music_transport", false)
        PlaybackPreferences.musicVodTransport = runCatching { VodTransport.valueOf(prefs.getString("music_vod_transport", "SABR")!!) }.getOrDefault(VodTransport.SABR)
    }
    PlaybackPreferences.videoDecoderMode = videoDecoderMode
    PlaybackPreferences.audioDecoderMode = audioDecoderMode
    
    val systemDark = (activity.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    val dark = theme == ThemeMode.DARK || theme == ThemeMode.OLED || (theme == ThemeMode.SYSTEM && systemDark)
    val base = ComposeColor(color.seed)
    val scheme = colorScheme(base, dark, theme == ThemeMode.OLED)
    val musicBarsActive = activity.isMusicPlayerActive
    SideEffect {
        activity.appThemeDark(dark)
        // Player-owned system bars must not be overwritten by a theme recomposition after the
        // player has made them transparent.
        if (!musicBarsActive && !activity.isFullscreen) {
            activity.window.statusBarColor = if (theme == ThemeMode.OLED) Color.BLACK else scheme.background.toArgb()
            activity.window.navigationBarColor = if (theme == ThemeMode.OLED) Color.BLACK else scheme.surfaceContainer.toArgb()
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                activity.window.isNavigationBarContrastEnforced = false
            }
            WindowCompat.getInsetsController(activity.window, activity.window.decorView).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    MaterialTheme(colorScheme = scheme) {
        KeyboardDismissContainer(Modifier.fillMaxSize()) {
        AppScaffold(activity, theme, color, codec, audioCodec, quality, videoDecoderMode, audioDecoderMode, vodTransport, onTheme = { theme = it; prefs.edit().putString("theme", it.name).apply() },
            onColor = { color = it; prefs.edit().putString("color", it.name).apply() },
            onCodec = { codec = it; prefs.edit().putString("codec", it.name).apply() },
            onAudioCodec = { audioCodec = it; prefs.edit().putString("audio_codec", it.name).apply() },
            onQuality = { quality = it; prefs.edit().putString("quality", it.name).apply() },
            onVideoDecoderMode = { videoDecoderMode = it; PlaybackPreferences.videoDecoderMode = it; prefs.edit().putString("video_decoder_mode", it.name).apply() }, onAudioDecoderMode = { audioDecoderMode = it; PlaybackPreferences.audioDecoderMode = it; prefs.edit().putString("audio_decoder_mode", it.name).apply() }, onVodTransport = { vodTransport = it; PlaybackPreferences.vodTransport = it; prefs.edit().putString("vod_transport", it.name).apply() }, registerPlayer)
        }
    }
}

private val LocalOpenChannel = staticCompositionLocalOf<((String) -> Unit)?> { null }

@Composable
private fun AppScaffold(
    activity: MainActivity, theme: ThemeMode, color: AppColor, codec: CodecChoice, audioCodec: AudioCodecChoice, quality: QualityChoice, videoDecoderMode: DecoderMode, audioDecoderMode: DecoderMode, vodTransport: VodTransport,
    onTheme: (ThemeMode) -> Unit, onColor: (AppColor) -> Unit, onCodec: (CodecChoice) -> Unit, onAudioCodec: (AudioCodecChoice) -> Unit, onQuality: (QualityChoice) -> Unit,
    onVideoDecoderMode: (DecoderMode) -> Unit, onAudioDecoderMode: (DecoderMode) -> Unit, onVodTransport: (VodTransport) -> Unit,
    onPlayer: (ExoPlayer) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    var reopenMusicPlayer by remember { mutableIntStateOf(0) }
    var authenticated by remember { mutableStateOf(YouTubeRepository.signedIn()) }
    var accountEpoch by remember { mutableIntStateOf(0) }
    var expiredSessionWarning by remember { mutableStateOf(false) }
    var playerMode by remember { mutableStateOf(false) }
    var activeVideoUrl by remember { mutableStateOf<String?>(null) }
    var activePlaylistItems by remember { mutableStateOf<List<FeedItem>>(emptyList()) }
    var activePlaylistIndex by remember { mutableIntStateOf(-1) }
    var activeChannelUrl by remember { mutableStateOf<String?>(null) }
    var activePlaylistUrl by remember { mutableStateOf<String?>(null) }
    val onOpenVideoWithPlaylist: (String, List<FeedItem>, Int) -> Unit = { videoUrl, items, index ->
        activePlaylistItems = items
        activePlaylistIndex = index
        activeVideoUrl = videoUrl
        playerMode = true
    }
    val musicPlayerActive = activity.isMusicPlayerActive
    val hideNavigation = playerMode || activity.isFullscreen || musicPlayerActive
    LaunchedEffect(playerMode) { activity.playerUiActive(playerMode) }
    DisposableEffect(Unit) {
        onDispose { activity.playerUiActive(false) }
    }
    val tabs = buildList {
        add("Home" to Icons.Default.OndemandVideo)
        add("Shorts" to Icons.Default.SmartDisplay)
        add("YT Music" to Icons.Default.Album)
        if (authenticated) add("Subs" to Icons.Default.Subscriptions)
        add("Account" to Icons.Default.AccountCircle)
    }
    LaunchedEffect(authenticated, accountEpoch) {
        expiredSessionWarning = if (authenticated) {
            withContext(Dispatchers.IO) { YouTubeRepository.accountSessionExpired() }
        } else {
            false
        }
    }
    LaunchedEffect(activity.incomingYouTubeUrl) {
        val originalIncoming = activity.incomingYouTubeUrl ?: return@LaunchedEffect
        val incoming = unwrapYouTubeRedirect(originalIncoming)
        val uri = runCatching { android.net.Uri.parse(incoming) }.getOrNull()
        val host = uri?.host.orEmpty().lowercase()
        val path = uri?.path.orEmpty()
        val youtubeHost = host == "youtu.be" || host == "youtube.com" || host.endsWith(".youtube.com") || host.endsWith(".youtube-nocookie.com")
        if (incoming != originalIncoming && !youtubeHost) {
            uri?.let(activity::openExternalLink)
            activity.consumeIncomingYouTubeUrl()
            return@LaunchedEffect
        }
        when {
            path.startsWith("/@") || path.startsWith("/channel/") || path.startsWith("/c/") || path.startsWith("/user/") -> {
                activeVideoUrl = null
                activePlaylistUrl = null
                activeChannelUrl = incoming
                playerMode = false
            }
            path == "/playlist" && !uri?.getQueryParameter("list").isNullOrBlank() -> {
                activeVideoUrl = null
                activeChannelUrl = null
                activePlaylistUrl = incoming
                playerMode = false
            }
            host == "youtu.be" || path == "/watch" || path.startsWith("/shorts/") || path.startsWith("/live/") || path.startsWith("/embed/") -> {
                val id = when {
                    host == "youtu.be" -> path.trim('/').substringBefore('/')
                    path == "/watch" -> uri?.getQueryParameter("v").orEmpty()
                    else -> path.trim('/').substringAfter('/').substringBefore('/')
                }
                if (id.isNotBlank()) {
                    val start = uri?.getQueryParameter("t")?.takeIf { it.matches(Regex("\\d+")) }
                    activeChannelUrl = null
                    activePlaylistUrl = null
                    activeVideoUrl = "https://www.youtube.com/watch?v=$id${start?.let { "&t=$it" }.orEmpty()}"
                    playerMode = true
                }
            }
        }
        activity.consumeIncomingYouTubeUrl()
    }
    if (expiredSessionWarning) {
        AlertDialog(
            onDismissRequest = { expiredSessionWarning = false },
            icon = { Icon(Icons.Default.Warning, null) },
            title = { Text("Your sign-in has expired") },
            text = {
                Text("Home may still work with public recommendations, but History, playlists, comments, and other account features require you to sign in again.")
            },
            confirmButton = {
                Button(onClick = {
                    expiredSessionWarning = false
                    playerMode = false
                    tab = tabs.indexOfFirst { it.first == "Account" }.coerceAtLeast(0)
                }) { Text("Open Account") }
            },
            dismissButton = {
                TextButton(onClick = { expiredSessionWarning = false }) { Text("Not now") }
            }
        )
    }
    val tablet = LocalConfiguration.current.smallestScreenWidthDp >= 600
    val content: @Composable (PaddingValues) -> Unit = { padding ->
        val effectivePadding = if (activity.isFullscreen) PaddingValues(0.dp) else padding
        CompositionLocalProvider(LocalOpenChannel provides { chUrl ->
            activeChannelUrl = chUrl
            activeVideoUrl = null
            activePlaylistUrl = null
            playerMode = false
        }) {
        Box(Modifier.padding(effectivePadding).fillMaxSize()) {
            when (tabs.getOrNull(tab)?.first) {
                "Home" -> key(accountEpoch) { HomeScreen(activity, codec, audioCodec, quality, onPlayer, { playerMode = it }, onOpenVideoWithPlaylist) { tab = tabs.indexOfFirst { it.first == "Account" } } }
                "Shorts" -> key(accountEpoch) { ShortsScreen(activity, codec, audioCodec, quality, onPlayer, { videoUrl ->
                    activePlaylistItems = emptyList()
                    activePlaylistIndex = -1
                    activeVideoUrl = videoUrl
                    playerMode = true
                }) { playerMode = it } }
                "Subs" -> key(accountEpoch) { SubscriptionsScreen(activity, codec, audioCodec, quality, onPlayer, { playerMode = it }, onOpenVideoWithPlaylist) }
                "YT Music" -> key(accountEpoch) { MusicScreen(activity, audioCodec, reopenMusicPlayer) { playerMode = it } }
                else -> AccountScreen(activity, theme, color, codec, audioCodec, quality, videoDecoderMode, audioDecoderMode, vodTransport, onTheme, onColor, onCodec, onAudioCodec, onQuality, onVideoDecoderMode, onAudioDecoderMode, onVodTransport, onPlayer, { playerMode = it }, onOpenVideoWithPlaylist) {
                    authenticated = it
                    accountEpoch++
                    tab = tabs.indexOfFirst { entry -> entry.first == "Account" }.coerceAtLeast(0)
                }
            }
            activeVideoUrl?.let { videoUrl ->
                VideoScreen(activity, videoUrl, codec, audioCodec, quality, onPlayer,
                    playlistItems = activePlaylistItems,
                    playlistIndex = activePlaylistIndex,
                    onPlaylistIndex = { nextIndex ->
                        activePlaylistIndex = nextIndex
                        activePlaylistItems.getOrNull(nextIndex)?.let { nextItem ->
                            activeVideoUrl = nextItem.url
                        }
                    },
                    onPlayerMode = { playerMode = it },
                    onOpenVideo = { nextUrl ->
                        activePlaylistItems = emptyList()
                        activePlaylistIndex = -1
                        activeVideoUrl = nextUrl
                        playerMode = true
                    },
                    onOpenChannel = { channelUrl ->
                        activeChannelUrl = channelUrl
                    },
                    onOpenPlaylist = { playlistUrl ->
                        activePlaylistUrl = playlistUrl
                    }) {
                    activeVideoUrl = null
                    activePlaylistItems = emptyList()
                    activePlaylistIndex = -1
                    playerMode = false
                }
            }
            activePlaylistUrl?.let { playlistUrl ->
                PlaylistScreen(activity, playlistUrl, codec, audioCodec, quality, onPlayer, { playerMode = it }, onOpenVideoWithPlaylist) {
                    activePlaylistUrl = null
                    if (activeVideoUrl != null) playerMode = true
                }
            }
            activeChannelUrl?.let { channelUrl ->
                ChannelScreen(activity, channelUrl, codec, audioCodec, quality, onPlayer, onOpenVideoWithPlaylist) {
                    activeChannelUrl = null
                    if (activeVideoUrl != null) playerMode = true
                }
            }
        }
        }
    }
    Box(Modifier.fillMaxSize().background(ComposeColor.Black)) {
    if (tablet) {
        Row(Modifier.fillMaxSize()) {
            if (!hideNavigation) NavigationRail {
                Spacer(Modifier.weight(1f))
                tabs.forEachIndexed { index, item ->
                    NavigationRailItem(
                        selected = tab == index,
                        onClick = {
                            activeChannelUrl = null
                            activePlaylistUrl = null
                            // Keep the root-owned player alive while navigating. Clearing the
                            // URL here released the player instead of collapsing it to MiniPlayer.
                            playerMode = false
                            tab = index
                        },
                        icon = { Icon(item.second, null) },
                        label = { Text(item.first) },
                    )
                }
                Spacer(Modifier.weight(1f))
            }
            Scaffold(
                Modifier.weight(1f),
                contentWindowInsets = if (musicPlayerActive) ComposeWindowInsets(0, 0, 0, 0)
                    else ScaffoldDefaults.contentWindowInsets,
                bottomBar = { if (!hideNavigation) MiniPlayer { tab = tabs.indexOfFirst { it.first == "YT Music" }; reopenMusicPlayer++ } },
                content = content,
            )
        }
    } else {
        Scaffold(
            contentWindowInsets = if (musicPlayerActive) ComposeWindowInsets(0, 0, 0, 0)
                else ScaffoldDefaults.contentWindowInsets,
            bottomBar = {
            if (!hideNavigation) Column {
                MiniPlayer { tab = tabs.indexOfFirst { it.first == "YT Music" }; reopenMusicPlayer++ }
                NavigationBar(
                    containerColor = if (theme == ThemeMode.OLED) ComposeColor.Black else NavigationBarDefaults.containerColor,
                ) {
                    tabs.forEachIndexed { index, item ->
                        NavigationBarItem(
                            selected = tab == index,
                            onClick = {
                                activeChannelUrl = null
                                activePlaylistUrl = null
                                // Playback is intentionally hoisted above individual tabs.
                                // Switching destinations must only minimize it, never dispose it.
                                playerMode = false
                                tab = index
                            },
                            icon = { Icon(item.second, null) },
                            label = { Text(item.first, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 10.sp, softWrap = false) },
                        )
                    }
                }
            }
        }, content = content)
    }
    if (!tablet && !musicPlayerActive && !activity.isFullscreen && !activity.pipMode) {
        Spacer(
            Modifier.align(Alignment.TopCenter).fillMaxWidth()
                .height(ComposeWindowInsets.statusBars.asPaddingValues().calculateTopPadding())
                .background(if (theme == ThemeMode.OLED) ComposeColor.Black else MaterialTheme.colorScheme.background)
        )
    }
    }
}

@Composable
private fun MiniPlayer(openMusic: () -> Unit) {
    val track = AutoMusicService.nowPlaying.value ?: return
    var downwardDrag by remember { mutableFloatStateOf(0f) }
    val animatedOffset by animateFloatAsState(
        targetValue = downwardDrag.coerceAtLeast(0f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "miniplayer_drag"
    )
    val alpha = (1f - (animatedOffset / 100f)).coerceIn(0f, 1f)

    AnimatedVisibility(
        visible = true,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut()
    ) {
        Surface(
            Modifier
                .fillMaxWidth()
                .offset { IntOffset(0, animatedOffset.roundToInt()) }
                .graphicsLayer { this.alpha = alpha }
                .height(66.dp)
                .pointerInput(track.id) {
                    detectVerticalDragGestures(
                        onDragStart = { downwardDrag = 0f },
                        onVerticalDrag = { change, amount ->
                            change.consume()
                            downwardDrag += amount
                        },
                        onDragEnd = {
                            if (downwardDrag > 48f) AutoMusicService.close()
                            downwardDrag = 0f
                        },
                        onDragCancel = { downwardDrag = 0f }
                    )
                }
                .clickable(onClick = openMusic),
            tonalElevation = 6.dp
        ) {
            Row(Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                AsyncImage(track.thumbnail, null, Modifier.size(50.dp).clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
                Column(Modifier.padding(horizontal = 10.dp).weight(1f)) {
                    Text(track.title, Modifier.autoMarquee(), maxLines = 1, softWrap = false, style = MaterialTheme.typography.titleSmall)
                    Text(track.subtitle, Modifier.autoMarquee(), maxLines = 1, softWrap = false, style = MaterialTheme.typography.bodySmall)
                }
                IconButton(onClick = { AutoMusicService.toggle() }) {
                    Icon(if (AutoMusicService.playing.value) Icons.Default.Pause else Icons.Default.PlayArrow, "Play or pause")
                }
                IconButton(onClick = { AutoMusicService.close() }) {
                    Icon(Icons.Default.Close, "Close")
                }
            }
        }
    }
}

@Composable
private fun DedicatedSearchScreen(
    title: String,
    initialQuery: String,
    music: Boolean,
    onDismiss: () -> Unit,
    onSearch: (String) -> Unit,
) {
    var query by remember(initialQuery) { mutableStateOf(initialQuery) }
    var suggestions by remember { mutableStateOf<List<String>>(emptyList()) }
    var history by remember(music) { mutableStateOf<List<AccountSearchEntry>>(emptyList()) }
    var loadingHistory by remember { mutableStateOf(false) }
    var historyError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    fun submit(value: String) {
        val clean = value.trim()
        if (clean.isBlank()) return
        focusManager.clearFocus()
        keyboardController?.hide()
        onSearch(clean)
    }
    LaunchedEffect(query) {
        val requested = query.trim()
        if (requested.isBlank()) {
            suggestions = emptyList()
        } else {
            delay(180)
            suggestions = runCatching { withContext(Dispatchers.IO) { YouTubeRepository.searchSuggestions(requested, music) } }
                .getOrDefault(emptyList())
        }
    }
    LaunchedEffect(music) {
        if (!YouTubeRepository.signedIn()) return@LaunchedEffect
        loadingHistory = true
        historyError = null
        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.accountSearchHistory(music) } }
            .onSuccess { history = it }
            .onFailure { if (!it.isExpectedCancellation()) historyError = it.message ?: "Could not load search history" }
        loadingHistory = false
    }
    LaunchedEffect(Unit) {
        delay(100)
        focusRequester.requestFocus()
        keyboardController?.show()
    }
    BackHandler(onBack = onDismiss)
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Close search") }
            AutoScrollOutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.weight(1f).focusRequester(focusRequester),
                singleLine = true,
                placeholder = { Text(title) },
                shape = CircleShape,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = androidx.compose.foundation.text.input.KeyboardActionHandler { submit(query) },
            )
            IconButton(onClick = { submit(query) }, enabled = query.isNotBlank()) {
                Icon(Icons.Default.Search, "Search")
            }
        }
        HorizontalDivider()
        var removingSearchKeys by remember { mutableStateOf<Set<String>>(emptySet()) }
        LazyColumn(Modifier.fillMaxSize()) {
            if (query.isBlank() && history.isNotEmpty()) {
                item {
                    Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("Recent searches", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                        TextButton(onClick = {
                            val snapshot = history
                            scope.launch {
                                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.clearAccountSearchHistory(music, snapshot) } }
                                    .onSuccess { cleared ->
                                        if (cleared) history = emptyList()
                                        else historyError = "Could not clear search history"
                                    }
                                    .onFailure { historyError = it.message ?: "Could not clear search history" }
                            }
                        }) { Text("Clear all") }
                    }
                }
            }
            if (query.isBlank() && loadingHistory) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            if (query.isBlank() && historyError != null) item {
                Text(historyError!!, Modifier.padding(20.dp), color = MaterialTheme.colorScheme.error)
            }
            val displayed = if (query.isBlank()) history else suggestions.map { AccountSearchEntry(it) }
            items(displayed, key = { "${it.text}:${it.feedbackToken.orEmpty()}" }) { suggestion ->
                val itemKey = "${suggestion.text}:${suggestion.feedbackToken.orEmpty()}"
                val removing = itemKey in removingSearchKeys
                Row(
                    Modifier.fillMaxWidth().clickable { submit(suggestion.text) }.padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(if (query.isBlank()) Icons.Default.History else Icons.Default.Search, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(suggestion.text, Modifier.padding(start = 18.dp).weight(1f), style = MaterialTheme.typography.bodyLarge)
                    if (query.isBlank()) IconButton(
                        enabled = !removing,
                        onClick = {
                            removingSearchKeys = removingSearchKeys + itemKey
                            scope.launch {
                                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.removeSearchHistoryEntry(suggestion, music) } }
                                    .onSuccess { removed -> if (removed) history = history.filterNot { it == suggestion } }
                                    .onFailure { historyError = it.message ?: "Could not remove search" }
                                removingSearchKeys = removingSearchKeys - itemKey
                            }
                        },
                    ) {
                        if (removing) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        else Icon(Icons.Default.Close, "Remove from search history")
                    }
                    else Icon(Icons.Default.NorthWest, "Use suggestion", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun ShortsShelf(items: List<FeedItem>, tablet: Boolean, onClick: (FeedItem) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(
            "Shorts",
            Modifier.padding(horizontal = if (tablet) 8.dp else 16.dp, vertical = 8.dp),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = if (tablet) 8.dp else 12.dp),
            horizontalArrangement = Arrangement.spacedBy(if (tablet) 16.dp else 10.dp),
        ) {
            items(items, key = { "home-short-${it.id}" }) { item ->
                Column(Modifier.width(if (tablet) 180.dp else 142.dp).clickable { onClick(item) }) {
                    AsyncImage(
                        item.thumbnail,
                        item.title,
                        Modifier.fillMaxWidth().aspectRatio(9f / 16f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentScale = ContentScale.Crop,
                    )
                    Text(item.title, Modifier.padding(top = 8.dp), maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall)
                    if (item.channelUrl.isNotBlank() && item.subtitle.isNotBlank()) VerifiedChannelName(item.subtitle, item.channelVerified, modifier = Modifier.padding(top = 3.dp))
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(activity: MainActivity, codec: CodecChoice, audioCodec: AudioCodecChoice = AudioCodecChoice.MP4A, quality: QualityChoice, onPlayer: (ExoPlayer) -> Unit, onPlayerMode: (Boolean) -> Unit, openVideo: (String, List<FeedItem>, Int) -> Unit, openAccount: () -> Unit) {
    val scope = rememberCoroutineScope()
    var query by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(false) }
    var pullingRefresh by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var homeFeed by remember { mutableStateOf<List<FeedItem>>(emptyList()) }
    var feed by remember { mutableStateOf<List<FeedItem>>(emptyList()) }
    var selectedPlaylist by remember { mutableStateOf<String?>(null) }
    var selectedChannel by remember { mutableStateOf<String?>(null) }
    var notificationsOpen by remember { mutableStateOf(false) }
    var unseenNotifications by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        if (YouTubeRepository.signedIn()) {
            unseenNotifications = withContext(Dispatchers.IO) { YouTubeRepository.unseenNotificationCount() }
        }
    }
    var selectedPostItem by remember { mutableStateOf<FeedItem?>(null) }
    var selectedShortShelf by remember { mutableStateOf<Pair<List<FeedItem>, Int>?>(null) }
    var searchOpen by remember { mutableStateOf(false) }
    var loadingMore by remember { mutableStateOf(false) }
    val initialContentFocus = remember { FocusRequester() }
    val homeListState = rememberLazyListState()
    val homeGridState = rememberLazyGridState()
    fun scrollHomeToTop() = scope.launch {
        homeListState.scrollToItem(0)
        homeGridState.scrollToItem(0)
    }
    if (selectedPlaylist != null) { PlaylistScreen(activity, selectedPlaylist!!, codec, audioCodec, quality, onPlayer, onPlayerMode = onPlayerMode, openVideo = openVideo, onDeleted = { id ->
        feed = feed.filterNot { it.id.removePrefix("VL") == id }
        homeFeed = homeFeed.filterNot { it.id.removePrefix("VL") == id }
    }) { selectedPlaylist = null }; return }
    if (selectedChannel != null) { ChannelScreen(activity, selectedChannel!!, codec, audioCodec, quality, onPlayer, openVideo) { selectedChannel = null }; return }
    if (notificationsOpen) {
        var notifPost by remember { mutableStateOf<Triple<CommunityPost, String, String>?>(null) }
        var notifChannel by remember { mutableStateOf<String?>(null) }
        if (notifChannel != null) {
            ChannelScreen(activity, notifChannel!!, codec, audioCodec, quality, onPlayer, openVideo) { notifChannel = null }
            return
        }
        notifPost?.let { (post, author, avatar) ->
            CommunityPostScreen(
                post = post,
                channelName = author,
                channelAvatar = avatar,
                isOwnPost = post.isOwn,
                onOpenVideo = { video -> openVideo(video.url, emptyList(), -1) },
            ) { notifPost = null }
            return
        }
        NotificationsScreen(
            onOpenVideo = { videoUrl -> openVideo(videoUrl, emptyList(), -1) },
            onOpenChannel = { chUrl -> notifChannel = chUrl },
            onOpenPost = { post, author, avatar -> notifPost = Triple(post, author, avatar) },
            onBack = {
                notificationsOpen = false
                scope.launch {
                    unseenNotifications = withContext(Dispatchers.IO) { YouTubeRepository.unseenNotificationCount() }
                }
            },
        )
        return
    }
    selectedPostItem?.let { postItem ->
        val post = postItem.communityPost
        if (post != null) {
            CommunityPostScreen(
                post = post,
                channelName = postItem.subtitle,
                channelAvatar = postItem.channelThumbnail,
                isOwnPost = post.isOwn,
                onOpenVideo = { video -> openVideo(video.url, emptyList(), -1) },
                onPostUpdated = { updated ->
                    feed = feed.map { if (it.id == postItem.id) it.copy(communityPost = updated) else it }
                    homeFeed = homeFeed.map { if (it.id == postItem.id) it.copy(communityPost = updated) else it }
                    selectedPostItem = postItem.copy(communityPost = updated)
                },
            ) { selectedPostItem = null }
            return
        }
    }
    selectedShortShelf?.let { (shorts, initialIndex) ->
        BackHandler { selectedShortShelf = null }
        Box(Modifier.fillMaxSize().background(ComposeColor.Black)) {
            ShelfShortsPlayer(activity, shorts, initialIndex, codec, audioCodec, quality, onPlayer) { channelUrl ->
                selectedShortShelf = null
                selectedChannel = channelUrl
            }
            IconButton(
                onClick = { selectedShortShelf = null },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp),
            ) {
                Icon(Icons.Default.ArrowBack, "Back", tint = ComposeColor.White)
            }
        }
        return
    }
    var homeGeneration by remember { mutableIntStateOf(0) }
    fun enrichHomeFeed(rawItems: List<FeedItem>, expectedQuery: String, generation: Int) {
        scope.launch {
            enrichItemsProgressively(rawItems) { updated ->
                if (homeGeneration != generation) return@enrichItemsProgressively
                if (expectedQuery.isBlank()) {
                    homeFeed = updated
                    if (query.isBlank()) feed = updated
                } else if (query == expectedQuery) {
                    feed = updated
                }
            }
        }
    }
    if (searchOpen) {
        DedicatedSearchScreen("Search YouTube", query, false, { searchOpen = false }) { requested ->
            query = requested
            searchOpen = false
            scrollHomeToTop()
            val gen = ++homeGeneration
            scope.launch {
                loading = true; error = null
                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.search(requested) } }
                    .onSuccess { raw ->
                        feed = raw
                        loading = false
                        enrichHomeFeed(raw, requested, gen)
                    }
                    .onFailure {
                        if (!it.isExpectedCancellation()) error = it.message ?: "Search failed"
                        loading = false
                    }
            }
        }
        return
    }
    LaunchedEffect(Unit) {
        if (YouTubeRepository.signedIn() && homeFeed.isEmpty()) {
            loading = true
            val gen = ++homeGeneration
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.home() } }
                .onSuccess { raw ->
                    homeFeed = raw
                    if (query.isBlank()) feed = raw
                    loading = false
                    enrichHomeFeed(raw, "", gen)
                }
                .onFailure {
                    if (!it.isExpectedCancellation()) error = it.message
                    loading = false
                }
        }
    }
    fun loadMore() {
        if (loadingMore || feed.isEmpty()) return
        loadingMore = true
        val activeQuery = query
        val gen = homeGeneration
        scope.launch {
            val more = runCatching { withContext(Dispatchers.IO) {
                if (activeQuery.isBlank()) YouTubeRepository.homeContinuation() else YouTubeRepository.searchContinuation(activeQuery)
            } }.getOrDefault(emptyList())
            if (more.isNotEmpty() && homeGeneration == gen && query == activeQuery) {
                val combined = (feed + more).distinctBy { it.id }
                feed = combined
                if (activeQuery.isBlank()) homeFeed = combined
                scope.launch {
                    enrichItemsProgressively(more) { resolvedMore ->
                        if (homeGeneration != gen || query != activeQuery) return@enrichItemsProgressively
                        val byId = resolvedMore.associateBy { it.id }
                        val updated = feed.map { byId[it.id] ?: it }
                        feed = updated
                        if (activeQuery.isBlank()) homeFeed = updated
                    }
                }
            }
            loadingMore = false
        }
    }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
        val keyboardController = LocalSoftwareKeyboardController.current
        val focusManager = LocalFocusManager.current
        LaunchedEffect(Unit) {
            delay(80)
            focusManager.clearFocus(force = true)
            keyboardController?.hide()
            runCatching { initialContentFocus.requestFocus() }
        }
        Box(Modifier.size(1.dp).focusRequester(initialContentFocus).focusable())
        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.ic_launcher_foreground), "MaterialYT", Modifier.size(56.dp))
            Spacer(Modifier.weight(1f))
            if (query.isNotBlank()) IconButton(onClick = {
                scrollHomeToTop(); query = ""; error = null; feed = homeFeed
            }) { Icon(Icons.Default.Close, "Clear search results") }
            IconButton(onClick = { searchOpen = true }) { Icon(Icons.Default.Search, "Search YouTube") }
            if (YouTubeRepository.signedIn()) {
                Box(
                    modifier = Modifier.size(48.dp).clip(CircleShape).clickable { notificationsOpen = true },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.Notifications, "Notifications")
                    if (unseenNotifications > 0) {
                        val badgeLabel = if (unseenNotifications > 99) "99+" else unseenNotifications.toString()
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 5.dp, end = 5.dp)
                                .defaultMinSize(minWidth = 18.dp, minHeight = 18.dp)
                                .background(MaterialTheme.colorScheme.error, CircleShape)
                                .padding(horizontal = if (badgeLabel.length > 1) 4.dp else 0.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = badgeLabel,
                                color = MaterialTheme.colorScheme.onError,
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) }
        @OptIn(ExperimentalMaterial3Api::class)
        androidx.compose.material3.pulltorefresh.PullToRefreshBox(
            isRefreshing = pullingRefresh,
            onRefresh = {
                scope.launch {
                    pullingRefresh = true; loading = true; error = null
                    val gen = ++homeGeneration
                    val targetQuery = query
                    val fetcher = { if (targetQuery.isBlank()) YouTubeRepository.home() else YouTubeRepository.search(targetQuery) }
                    runCatching { withContext(Dispatchers.IO) { fetcher() } }
                        .onSuccess { raw ->
                            if (targetQuery.isBlank()) homeFeed = raw
                            feed = raw
                            loading = false
                            pullingRefresh = false
                            enrichHomeFeed(raw, targetQuery, gen)
                        }
                        .onFailure {
                            if (!it.isExpectedCancellation()) error = it.message
                            loading = false
                            pullingRefresh = false
                        }
                }
            },
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
        if (!loading && feed.isEmpty()) {
            Column(Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally) {
                Icon(Icons.Default.PlayCircle, null, Modifier.size(68.dp), tint = MaterialTheme.colorScheme.primary)
                Text(if (YouTubeRepository.signedIn()) "Your feed is currently empty" else "Search YouTube", Modifier.padding(16.dp))
            }
        } else {
            val tablet = LocalConfiguration.current.smallestScreenWidthDp >= 600
            val feedBlocks = groupFeedBlocks(feed)
            if (tablet) {
                LaunchedEffect(homeGridState, feedBlocks.size, query) {
                    snapshotFlow { homeGridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }.collect { last ->
                        if (feedBlocks.isNotEmpty() && last >= feedBlocks.lastIndex - 3) loadMore()
                    }
                }
                LazyVerticalGrid(GridCells.Adaptive(320.dp), state = homeGridState, contentPadding = PaddingValues(16.dp)) {
                    feedBlocks.forEachIndexed { index, block ->
                        if (block.first().short) {
                            item(key = "shorts-$index", span = { GridItemSpan(maxLineSpan) }) { ShortsShelf(block, true) { selected -> selectedShortShelf = block to block.indexOfFirst { it.id == selected.id }.coerceAtLeast(0) } }
                        } else {
                            val item = block.first()
                            item(key = "feed-${item.id}", span = { if (item.channel || item.communityPost != null) GridItemSpan(maxLineSpan) else GridItemSpan(1) }) {
                                Box(Modifier.padding(8.dp)) {
                                    FeedRow(
                                        item,
                                        onChannelClick = item.channelUrl.takeIf(String::isNotBlank)?.let { channelUrl -> { selectedChannel = channelUrl } },
                                        onPostUpdated = { updated ->
                                            feed = feed.map { if (it.id == item.id) it.copy(communityPost = updated) else it }
                                            homeFeed = homeFeed.map { if (it.id == item.id) it.copy(communityPost = updated) else it }
                                        },
                                        onOpenVideo = { video -> openVideo(video.url, emptyList(), -1) },
                                    ) {
                                        when {
                                            item.communityPost != null -> selectedPostItem = item
                                            item.channel -> selectedChannel = item.url
                                            item.playlist -> selectedPlaylist = item.url
                                            else -> openVideo(item.url, emptyList(), -1)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (loadingMore) item(span = { GridItemSpan(maxLineSpan) }) { Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
                }
            } else {
                LaunchedEffect(homeListState, feedBlocks.size, query) {
                    snapshotFlow { homeListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }.collect { last ->
                        if (feedBlocks.isNotEmpty() && last >= feedBlocks.lastIndex - 3) loadMore()
                    }
                }
                LazyColumn(state = homeListState) {
                    feedBlocks.forEachIndexed { index, block ->
                        if (block.first().short) item(key = "shorts-$index") { ShortsShelf(block, false) { selected -> selectedShortShelf = block to block.indexOfFirst { it.id == selected.id }.coerceAtLeast(0) } }
                        else {
                            val item = block.first()
                            item(key = "feed-${item.id}") {
                                FeedRow(
                                    item,
                                    onChannelClick = item.channelUrl.takeIf(String::isNotBlank)?.let { channelUrl -> { selectedChannel = channelUrl } },
                                    onPostUpdated = { updated ->
                                        feed = feed.map { if (it.id == item.id) it.copy(communityPost = updated) else it }
                                        homeFeed = homeFeed.map { if (it.id == item.id) it.copy(communityPost = updated) else it }
                                    },
                                    onOpenVideo = { video -> openVideo(video.url, emptyList(), -1) },
                                ) {
                                    when {
                                        item.communityPost != null -> selectedPostItem = item
                                        item.channel -> selectedChannel = item.url
                                        item.playlist -> selectedPlaylist = item.url
                                        else -> openVideo(item.url, emptyList(), -1)
                                    }
                                }
                            }
                        }
                    }
                    if (loadingMore) item { Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
                }
            }
        }
        }
        }
    }
}
private fun groupFeedBlocks(feed: List<FeedItem>): List<List<FeedItem>> = buildList {
    val pendingShorts = mutableListOf<FeedItem>()
    var pendingShelfKey = ""
    fun flushShorts() {
        if (pendingShorts.isNotEmpty()) add(pendingShorts.toList())
        pendingShorts.clear()
        pendingShelfKey = ""
    }
    feed.forEach { item ->
        if (item.short) {
            if (pendingShorts.isNotEmpty() && item.shelfKey != pendingShelfKey) flushShorts()
            if (pendingShorts.isEmpty()) pendingShelfKey = item.shelfKey
            pendingShorts += item
        } else {
            flushShorts()
            add(listOf(item))
        }
    }
    flushShorts()
}

@Composable
private fun SubscriptionsScreen(
    activity: MainActivity,
    codec: CodecChoice,
    audioCodec: AudioCodecChoice = AudioCodecChoice.MP4A,
    quality: QualityChoice,
    onPlayer: (ExoPlayer) -> Unit,
    onPlayerMode: (Boolean) -> Unit,
    openVideo: (String, List<FeedItem>, Int) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var mode by remember { mutableStateOf("feed") }
    var feed by remember { mutableStateOf<List<FeedItem>>(emptyList()) }
    var continuation by remember { mutableStateOf<String?>(null) }
    var channels by remember { mutableStateOf<List<FeedItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var loadingMore by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var selectedChannel by remember { mutableStateOf<String?>(null) }
    var selectedPlaylist by remember { mutableStateOf<String?>(null) }
    var selectedPostItem by remember { mutableStateOf<FeedItem?>(null) }
    var selectedShortShelf by remember { mutableStateOf<Pair<List<FeedItem>, Int>?>(null) }

    if (selectedPlaylist != null) {
        PlaylistScreen(activity, selectedPlaylist!!, codec, audioCodec, quality, onPlayer, onPlayerMode = onPlayerMode, openVideo = openVideo) { selectedPlaylist = null }
        return
    }
    if (selectedChannel != null) {
        ChannelScreen(activity, selectedChannel!!, codec, audioCodec, quality, onPlayer, openVideo) { selectedChannel = null }
        return
    }
    selectedPostItem?.let { postItem ->
        val post = postItem.communityPost
        if (post != null) {
            CommunityPostScreen(
                post = post,
                channelName = postItem.subtitle,
                channelAvatar = postItem.channelThumbnail,
                isOwnPost = post.isOwn,
                onOpenVideo = { openVideo(it.url, emptyList(), -1) },
                onPostUpdated = { updated ->
                    feed = feed.map { if (it.id == postItem.id) it.copy(communityPost = updated) else it }
                    selectedPostItem = postItem.copy(communityPost = updated)
                },
            ) { selectedPostItem = null }
            return
        }
    }
    selectedShortShelf?.let { (shorts, initialIndex) ->
        BackHandler { selectedShortShelf = null }
        Box(Modifier.fillMaxSize().background(ComposeColor.Black)) {
            ShelfShortsPlayer(activity, shorts, initialIndex, codec, audioCodec, quality, onPlayer) { channelUrl ->
                selectedShortShelf = null
                selectedChannel = channelUrl
            }
            IconButton(
                onClick = { selectedShortShelf = null },
                modifier = Modifier.align(Alignment.TopStart).padding(4.dp),
            ) { Icon(Icons.Default.ArrowBack, "Back", tint = ComposeColor.White) }
        }
        return
    }

    LaunchedEffect(mode, refreshKey) {
        loading = true
        error = null
        if (mode == "feed") {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.subscriptionsFeed() } }
                .onSuccess { page ->
                    feed = page.items
                    continuation = page.continuation
                }
                .onFailure { if (!it.isExpectedCancellation()) error = it.message }
        } else {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.subscribedChannels() } }
                .onSuccess { channels = it }
                .onFailure { if (!it.isExpectedCancellation()) error = it.message }
        }
        loading = false
    }

    fun loadMore() {
        val token = continuation ?: return
        if (loadingMore || mode != "feed") return
        loadingMore = true
        scope.launch {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.subscriptionsFeed(token) } }
                .onSuccess { page ->
                    val existing = feed.mapTo(mutableSetOf()) { it.id }
                    feed = feed + page.items.filterNot { it.id in existing }
                    continuation = page.continuation
                }
            loadingMore = false
        }
    }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 0.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Subscriptions, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(8.dp))
            Text("Subscriptions", Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium)
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(mode == "feed", { mode = "feed" }, { Text("Feed") })
            FilterChip(mode == "channels", { mode = "channels" }, { Text("Channels") })
        }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) }
        @OptIn(ExperimentalMaterial3Api::class)
        androidx.compose.material3.pulltorefresh.PullToRefreshBox(
            isRefreshing = loading && (feed.isNotEmpty() || channels.isNotEmpty()),
            onRefresh = { refreshKey++ },
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
        if (mode == "channels") {
            val listState = rememberLazyListState()
            LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                if (!loading && channels.isEmpty() && error == null) {
                    item { Text("No subscribed channels found.", Modifier.padding(24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                items(channels, key = { it.id }) { ch ->
                    ChannelRow(ch) { selectedChannel = ch.url }
                }
            }
        } else {
            val listState = rememberLazyListState()
            val feedBlocks = remember(feed) { groupFeedBlocks(feed) }
            LaunchedEffect(listState, feedBlocks.size) {
                snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }.collect { last ->
                    if (feedBlocks.isNotEmpty() && last >= feedBlocks.lastIndex - 3) loadMore()
                }
            }
            LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
                if (!loading && feed.isEmpty() && error == null) {
                    item { Text("No subscription updates found.", Modifier.padding(24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                feedBlocks.forEachIndexed { index, block ->
                    if (block.first().short) {
                        item(key = "subs-shorts-$index") {
                            ShortsShelf(block, false) { selected -> selectedShortShelf = block to block.indexOfFirst { it.id == selected.id }.coerceAtLeast(0) }
                        }
                    } else {
                        val item = block.first()
                        item(key = "subs-${item.id}") {
                            FeedRow(
                                item,
                                onChannelClick = item.channelUrl.takeIf(String::isNotBlank)?.let { chUrl -> { selectedChannel = chUrl } },
                                onPostUpdated = { updated -> feed = feed.map { if (it.id == item.id) it.copy(communityPost = updated) else it } },
                                onOpenVideo = { video -> openVideo(video.url, emptyList(), -1) },
                            ) {
                                when {
                                    item.communityPost != null -> selectedPostItem = item
                                    item.channel -> selectedChannel = item.url
                                    item.playlist -> selectedPlaylist = item.url
                                    else -> openVideo(item.url, emptyList(), -1)
                                }
                            }
                        }
                    }
                }
                if (loadingMore) item { Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
            }
        }
        }
    }
}
@Composable
private fun NotificationsScreen(
    onOpenVideo: (String) -> Unit,
    onOpenChannel: (String) -> Unit,
    onOpenPost: (CommunityPost, String, String) -> Unit,
    onBack: () -> Unit,
    title: String = "Notifications",
    loader: (String?) -> NotificationPage = { YouTubeRepository.notifications(it) },
) {
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    var items by remember { mutableStateOf<List<YouTubeNotification>>(emptyList()) }
    var continuation by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    var loadingMore by remember { mutableStateOf(false) }
    var openingPostId by remember { mutableStateOf<String?>(null) }
    var hidingIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var error by remember { mutableStateOf<String?>(null) }
    var refreshKey by remember { mutableIntStateOf(0) }
    val listState = rememberLazyListState()

    BackHandler(onBack = onBack)

    LaunchedEffect(refreshKey) {
        loading = true
        error = null
        runCatching { withContext(Dispatchers.IO) { loader(null) } }
            .onSuccess { page ->
                items = page.items
                continuation = page.continuation
            }
            .onFailure { if (!it.isExpectedCancellation()) error = it.message ?: "Could not load notifications" }
        loading = false
    }

    LaunchedEffect(listState, items.size) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }.collect { last ->
            val token = continuation ?: return@collect
            if (loadingMore || loading || items.isEmpty() || last < items.lastIndex - 3) return@collect
            loadingMore = true
            runCatching { withContext(Dispatchers.IO) { loader(token) } }
                .onSuccess { page ->
                    val existing = items.mapTo(mutableSetOf()) { it.id }
                    items = items + page.items.filterNot { it.id in existing }
                    continuation = page.continuation
                }
            loadingMore = false
        }
    }

    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
        }
        if (loading || openingPostId != null) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) }
        @OptIn(ExperimentalMaterial3Api::class)
        androidx.compose.material3.pulltorefresh.PullToRefreshBox(
            isRefreshing = loading && items.isNotEmpty(),
            onRefresh = { refreshKey++ },
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
        LazyColumn(state = listState, modifier = Modifier.fillMaxSize()) {
            if (!loading && items.isEmpty() && error == null) {
                item { Text("No notifications.", Modifier.padding(24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            items(items, key = { it.id }) { notif ->
                val hiding = notif.id in hidingIds
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clickable(enabled = openingPostId == null) {
                            notif.recordClickAction?.let { token ->
                                scope.launch(Dispatchers.IO) {
                                    runCatching { YouTubeRepository.recordNotificationInteraction(token) }
                                }
                            }
                            items = items.map { if (it.id == notif.id) it.copy(read = true) else it }
                            when (notif.targetType) {
                                NotificationTargetType.VIDEO, NotificationTargetType.SHORT -> onOpenVideo(notif.targetUrl)
                                NotificationTargetType.CHANNEL -> onOpenChannel(notif.targetUrl)
                                NotificationTargetType.POST -> {
                                    openingPostId = notif.targetId
                                    scope.launch {
                                        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.communityPostById(notif.targetId) } }
                                            .onSuccess { resolved ->
                                                if (resolved != null) onOpenPost(resolved.first, resolved.second, resolved.third)
                                                else android.widget.Toast.makeText(context, "Could not open post", android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                            .onFailure { android.widget.Toast.makeText(context, it.message ?: "Could not open post", android.widget.Toast.LENGTH_SHORT).show() }
                                        openingPostId = null
                                    }
                                }
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (!notif.read) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                    } else {
                        Spacer(Modifier.size(8.dp))
                    }
                    if (notif.avatar.isNotBlank()) {
                        AsyncImage(notif.avatar, null, Modifier.size(40.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                    } else {
                        Surface(Modifier.size(40.dp), CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                            Icon(Icons.Default.Notifications, null, Modifier.padding(9.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(notif.message, style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        if (notif.sentTime.isNotBlank()) {
                            Text(notif.sentTime, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (notif.videoThumbnail.isNotBlank()) {
                        AsyncImage(notif.videoThumbnail, null, Modifier.size(width = 76.dp, height = 44.dp).clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
                    }
                    NotificationMenuButton(notif) {
                        items = items.filterNot { it.id == notif.id }
                    }
                }
                HorizontalDivider()
            }
            if (loadingMore) item { Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
        }
        }
    }
}
@Composable
private fun NativeFeedScreen(activity: MainActivity, title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, codec: CodecChoice, audioCodec: AudioCodecChoice = AudioCodecChoice.MP4A, quality: QualityChoice, onPlayer: (ExoPlayer) -> Unit, onPlayerMode: (Boolean) -> Unit, openVideo: (String, List<FeedItem>, Int) -> Unit, onBack: (() -> Unit)? = null, allowCreatePlaylist: Boolean = false, allowRemoveFromHistory: Boolean = false, loader: () -> List<FeedItem>) {
    val scope = rememberCoroutineScope()
    var feed by remember { mutableStateOf<List<FeedItem>>(emptyList()) }
    var selectedPlaylist by remember { mutableStateOf<String?>(null) }
    var selectedChannel by remember { mutableStateOf<String?>(null) }
    var selectedPostItem by remember { mutableStateOf<FeedItem?>(null) }
    var selectedShortShelf by remember { mutableStateOf<Pair<List<FeedItem>, Int>?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var refreshKey by remember { mutableIntStateOf(0) }
    var showCreatePlaylist by remember { mutableStateOf(false) }
    if (selectedPlaylist != null) { PlaylistScreen(activity, selectedPlaylist!!, codec, audioCodec, quality, onPlayer, onPlayerMode = onPlayerMode, openVideo = openVideo, onDeleted = { id ->
        feed = feed.filterNot { it.id.removePrefix("VL") == id }
    }) { selectedPlaylist = null }; return }
    if (selectedChannel != null) { ChannelScreen(activity, selectedChannel!!, codec, audioCodec, quality, onPlayer, openVideo) { selectedChannel = null }; return }
    selectedPostItem?.let { postItem ->
        val post = postItem.communityPost
        if (post != null) {
            CommunityPostScreen(
                post = post,
                channelName = postItem.subtitle,
                channelAvatar = postItem.channelThumbnail,
                isOwnPost = post.isOwn,
                onOpenVideo = { video -> openVideo(video.url, emptyList(), -1) },
                onPostUpdated = { updated ->
                    feed = feed.map { if (it.id == postItem.id) it.copy(communityPost = updated) else it }
                    selectedPostItem = postItem.copy(communityPost = updated)
                },
            ) { selectedPostItem = null }
            return
        }
    }
    selectedShortShelf?.let { (shorts, initialIndex) ->
        BackHandler { selectedShortShelf = null }
        Box(Modifier.fillMaxSize().background(ComposeColor.Black)) {
            ShelfShortsPlayer(activity, shorts, initialIndex, codec, audioCodec, quality, onPlayer) { channelUrl ->
                selectedShortShelf = null
                selectedChannel = channelUrl
            }
            IconButton(
                onClick = { selectedShortShelf = null },
                modifier = Modifier.align(Alignment.TopStart).padding(4.dp),
            ) { Icon(Icons.Default.ArrowBack, "Back", tint = ComposeColor.White) }
        }
        return
    }
    LaunchedEffect(refreshKey) {
        loading = true; error = null
        val raw = runCatching { withContext(Dispatchers.IO) { loader() } }
            .onFailure { if (!it.isExpectedCancellation()) error = it.message }
            .getOrNull()
        if (raw != null) {
            feed = raw
            loading = false
            enrichItemsProgressively(raw) { updated -> feed = updated }
        } else {
            loading = false
        }
    }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) { if (onBack != null) IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } else Icon(icon, null, tint = MaterialTheme.colorScheme.primary); Spacer(Modifier.width(8.dp)); Text(title, Modifier.weight(1f), style = MaterialTheme.typography.headlineMedium); if (allowCreatePlaylist) IconButton(onClick = { showCreatePlaylist = true }) { Icon(Icons.Default.PlaylistAdd, "Create playlist") } }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) }
        if (!loading && !YouTubeRepository.signedIn()) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Sign in from Account to load your $title recommendations.") }
        val tablet = LocalConfiguration.current.smallestScreenWidthDp >= 600
        val feedBlocks = remember(feed) { groupFeedBlocks(feed) }
        var removingHistoryIds by remember { mutableStateOf<Set<String>>(emptySet()) }
        @OptIn(ExperimentalMaterial3Api::class)
        androidx.compose.material3.pulltorefresh.PullToRefreshBox(
            isRefreshing = loading && feed.isNotEmpty(),
            onRefresh = { refreshKey++ },
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
        if (tablet) {
            LazyVerticalGrid(GridCells.Adaptive(320.dp), contentPadding = PaddingValues(8.dp)) {
                feedBlocks.forEachIndexed { index, block ->
                    if (block.first().short) {
                        item(key = "shorts-$index", span = { GridItemSpan(maxLineSpan) }) {
                            ShortsShelf(block, true) { selected -> selectedShortShelf = block to block.indexOfFirst { it.id == selected.id }.coerceAtLeast(0) }
                        }
                    } else {
                        val item = block.first()
                        item(key = "feed-${item.id}", span = { if (item.channel) GridItemSpan(maxLineSpan) else GridItemSpan(1) }) {
                            Box(Modifier.padding(8.dp)) {
                                FeedRow(
                                    item,
                                    onChannelClick = item.channelUrl.takeIf(String::isNotBlank)?.let { chUrl -> { selectedChannel = chUrl } },
                                    removing = item.id in removingHistoryIds,
                                    onRemoveItem = if (allowRemoveFromHistory && item.feedbackToken.isNotBlank()) ({
                                        removingHistoryIds = removingHistoryIds + item.id
                                        scope.launch {
                                            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.removeWatchHistoryItem(item) } }
                                                .onSuccess { removed -> if (removed) feed = feed.filterNot { it === item } }
                                                .onFailure { error = it.message ?: "Could not remove from history" }
                                            removingHistoryIds = removingHistoryIds - item.id
                                        }
                                    }) else null,
                                ) {
                                    when { item.channel -> selectedChannel = item.url; item.playlist -> selectedPlaylist = item.url; else -> openVideo(item.url, emptyList(), -1) }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            LazyColumn {
                feedBlocks.forEachIndexed { index, block ->
                    if (block.first().short) {
                        item(key = "shorts-$index") {
                            ShortsShelf(block, false) { selected -> selectedShortShelf = block to block.indexOfFirst { it.id == selected.id }.coerceAtLeast(0) }
                        }
                    } else {
                        val item = block.first()
                        item(key = "feed-${item.id}") {
                            FeedRow(
                                item,
                                onChannelClick = item.channelUrl.takeIf(String::isNotBlank)?.let { chUrl -> { selectedChannel = chUrl } },
                                removing = item.id in removingHistoryIds,
                                onRemoveItem = if (allowRemoveFromHistory && item.feedbackToken.isNotBlank()) ({
                                    removingHistoryIds = removingHistoryIds + item.id
                                    scope.launch {
                                        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.removeWatchHistoryItem(item) } }
                                            .onSuccess { removed -> if (removed) feed = feed.filterNot { it === item } }
                                            .onFailure { error = it.message ?: "Could not remove from history" }
                                        removingHistoryIds = removingHistoryIds - item.id
                                    }
                                }) else null,
                            ) {
                                when { item.channel -> selectedChannel = item.url; item.playlist -> selectedPlaylist = item.url; else -> openVideo(item.url, emptyList(), -1) }
                            }
                        }
                    }
                }
            }
            }
        }
        }
    }
    if (showCreatePlaylist) CreatePlaylistDialog(
        onDismiss = { showCreatePlaylist = false },
        onCreated = { id, name ->
            val created = FeedItem(id, name, "Private playlist", "", 16, 9, "", "https://www.youtube.com/playlist?list=$id", playlist = true)
            feed = listOf(created) + feed.filterNot { it.id == id }
            showCreatePlaylist = false
        },
    )
}

@Composable
private fun CreatePlaylistDialog(onDismiss: () -> Unit, onCreated: (String, String) -> Unit) {
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var privacy by remember { mutableStateOf("PRIVATE") }
    var working by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    AlertDialog(
        onDismissRequest = { if (!working) onDismiss() },
        title = { Text("Create playlist") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("Playlist name") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("PRIVATE" to "Private", "UNLISTED" to "Unlisted", "PUBLIC" to "Public").forEach { (value, label) ->
                        FilterChip(selected = privacy == value, onClick = { privacy = value }, label = { Text(label) })
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss, enabled = !working) { Text("Cancel") } },
        confirmButton = {
            Button(onClick = {
                working = true; error = null
                scope.launch {
                    val cleanTitle = title.trim()
                    runCatching { withContext(Dispatchers.IO) { YouTubeRepository.createPlaylist(cleanTitle, privacy) } }
                        .onSuccess { id -> onCreated(id, cleanTitle) }
                        .onFailure { error = it.message ?: "Could not create playlist" }
                    working = false
                }
            }, enabled = title.isNotBlank() && !working) { Text(if (working) "Creating…" else "Create") }
        },
    )
}

@Composable
private fun MusicScreen(activity: MainActivity, audioCodec: AudioCodecChoice, reopenPlayerRequest: Int, onPlayerMode: (Boolean) -> Unit) {
    val scope = rememberCoroutineScope()
    val initialContentFocus = remember { FocusRequester() }
    var query by remember { mutableStateOf("") }
    var tracks by remember { mutableStateOf<List<FeedItem>>(emptyList()) }
    var homeTracks by remember { mutableStateOf<List<FeedItem>>(emptyList()) }
    var musicHome by remember { mutableStateOf(MusicHomePage(emptyList(), emptyList())) }
    var musicSearchSections by remember { mutableStateOf<List<MusicHomeSection>>(emptyList()) }
    var selected by remember { mutableStateOf<FeedItem?>(null) }
    var selectedPlaylist by remember { mutableStateOf<FeedItem?>(null) }
    var selectedArtist by remember { mutableStateOf<String?>(null) }
    var viewingSection by remember { mutableStateOf<MusicHomeSection?>(null) }
    var showCreatePlaylist by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var loadingMore by remember { mutableStateOf(false) }
    var loadingHomeMore by remember { mutableStateOf(false) }
    var homeContinuationError by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var searchOpen by remember { mutableStateOf(false) }
    val musicListState = rememberLazyListState()
    val musicGridState = rememberLazyGridState()
    fun selectTrack(track: FeedItem) {
        AutoMusicService.play(activity, track, audioCodec)
        selected = track
    }
    fun scrollMusicToTop() = scope.launch {
        musicListState.scrollToItem(0)
        musicGridState.scrollToItem(0)
    }
    LaunchedEffect(reopenPlayerRequest) {
        if (reopenPlayerRequest > 0) selected = AutoMusicService.nowPlaying.value
    }
    LaunchedEffect(selected, selectedArtist) { onPlayerMode(selected != null && selectedArtist == null) }
    fun load(block: () -> List<FeedItem>) {
        scope.launch {
            loading = true; error = null
            runCatching { withContext(Dispatchers.IO) { block() } }
                .onSuccess { raw ->
                    tracks = raw
                    loading = false
                    enrichItemsProgressively(raw) { updated -> tracks = updated }
                }
                .onFailure {
                    if (!it.isExpectedCancellation()) error = it.message
                    loading = false
                }
        }
    }
    suspend fun loadHome() {
        loading = true; error = null
        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.musicHome() } }
            .onSuccess { page ->
                musicHome = page
                homeTracks = page.sections.flatMap { it.items }.distinctBy { it.id }
                tracks = homeTracks
                loading = false
                scope.launch {
                    val normalizedSections = page.sections.toMutableList()
                    for (i in normalizedSections.indices) {
                        val sec = normalizedSections[i]
                        val resolved = originalMetadataItems(sec.items)
                        normalizedSections[i] = sec.copy(items = resolved)
                        musicHome = musicHome.copy(sections = normalizedSections.toList())
                        homeTracks = normalizedSections.flatMap { it.items }.distinctBy { it.id }
                        if (query.isBlank()) tracks = homeTracks
                    }
                }
            }.onFailure {
                if (!it.isExpectedCancellation()) error = it.message
                loading = false
            }
    }
    LaunchedEffect(Unit) { if (YouTubeRepository.signedIn()) loadHome() else loading = false }
    fun loadMore() {
        if (query.isBlank() || loadingMore || tracks.isEmpty()) return
        loadingMore = true
        scope.launch {
            val more = runCatching { withContext(Dispatchers.IO) { YouTubeRepository.musicContinuation(query) } }.getOrDefault(emptyList())
            if (more.isNotEmpty()) {
                tracks = (tracks + more).distinctBy { it.id }
                if (query.isBlank()) homeTracks = tracks
                loadingMore = false
                enrichItemsProgressively(more) { resolvedMore ->
                    val byId = resolvedMore.associateBy { it.id }
                    tracks = tracks.map { byId[it.id] ?: it }
                    if (query.isBlank()) homeTracks = tracks
                }
            } else {
                loadingMore = false
            }
        }
    }
    fun loadMoreHome() {
        if (loadingHomeMore || !musicHome.hasMore) return
        loadingHomeMore = true
        homeContinuationError = null
        scope.launch {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.musicHomeContinuation() } }
                .onSuccess { next ->
                    val startIdx = musicHome.sections.size
                    musicHome = musicHome.copy(
                        sections = (musicHome.sections + next.sections).distinctBy { section -> section.title to section.items.firstOrNull()?.id },
                        hasMore = next.hasMore,
                    )
                    loadingHomeMore = false
                    scope.launch {
                        val current = musicHome.sections.toMutableList()
                        for (i in startIdx until current.size) {
                            val sec = current[i]
                            current[i] = sec.copy(items = originalMetadataItems(sec.items))
                            musicHome = musicHome.copy(sections = current.toList())
                        }
                    }
                }.onFailure {
                    if (!it.isExpectedCancellation()) homeContinuationError = it.message ?: "Could not load more music"
                    loadingHomeMore = false
                }
        }
    }
    selectedPlaylist?.let { playlist ->
        MusicPlaylistScreen(activity, playlist, audioCodec, onPlayerMode, onChannelClick = { selectedArtist = it }, onDeleted = { id ->
            fun withoutDeleted(items: List<FeedItem>) = items.filterNot { it.id.removePrefix("VL") == id }
            musicHome = musicHome.copy(sections = musicHome.sections.map { it.copy(items = withoutDeleted(it.items)) })
            homeTracks = withoutDeleted(homeTracks)
            tracks = withoutDeleted(tracks)
            viewingSection = viewingSection?.copy(items = withoutDeleted(viewingSection!!.items))
        }) { selectedPlaylist = null }
        return
    }
    viewingSection?.let { section ->
        BackHandler { viewingSection = null }
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewingSection = null }) { Icon(Icons.Default.ArrowBack, "Back") }
                Spacer(Modifier.width(8.dp))
                Text(section.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                if (section.title.contains("Playlist", ignoreCase = true)) {
                    IconButton(onClick = { showCreatePlaylist = true }) {
                        Icon(Icons.Default.Add, "New playlist")
                    }
                }
            }
            val playlists = section.items.filter { it.playlist }
            if (playlists.isNotEmpty()) {
                val tablet = LocalConfiguration.current.smallestScreenWidthDp >= 600
                if (tablet) {
                    LazyVerticalGrid(
                        GridCells.Adaptive(minSize = 180.dp),
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        gridItems(playlists) { playlist ->
                            Column(
                                Modifier.clickable { selectedPlaylist = playlist }
                            ) {
                                AsyncImage(
                                    playlist.thumbnail,
                                    null,
                                    Modifier.fillMaxWidth().aspectRatio(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(playlist.title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
                                Text(if (playlist.subtitle.isNotBlank()) playlist.subtitle else "Playlist", maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                } else {
                    LazyColumn(contentPadding = PaddingValues(bottom = 24.dp), modifier = Modifier.fillMaxSize()) {
                        items(playlists) { playlist ->
                            Row(
                                Modifier.fillMaxWidth().clickable { selectedPlaylist = playlist }.padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    playlist.thumbnail,
                                    null,
                                    Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(Modifier.width(16.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(playlist.title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
                                    Text(if (playlist.subtitle.isNotBlank()) playlist.subtitle else "Playlist", maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(bottom = 24.dp), modifier = Modifier.fillMaxSize()) {
                    items(section.items) { track ->
                        MusicTrackRow(track, onChannelClick = {
                            viewingSection = null
                            selectedArtist = it
                        }) {
                            if (track.channel) {
                                viewingSection = null
                                selectedArtist = track.id.ifBlank { track.url }
                            } else selectTrack(track)
                        }
                    }
                }
            }
        }
        if (showCreatePlaylist) CreatePlaylistDialog(
            onDismiss = { showCreatePlaylist = false },
            onCreated = { _, _ ->
                showCreatePlaylist = false
                scope.launch {
                    loadHome()
                    viewingSection = musicHome.sections.firstOrNull { it.title.contains("Playlist", ignoreCase = true) }
                        ?: viewingSection
                }
            },
        )
        return
    }
    selectedArtist?.let { artistIdOrUrl ->
        MusicArtistScreen(
            activity = activity,
            artistBrowseId = artistIdOrUrl,
            preferredCodec = audioCodec,
            onPlayerMode = onPlayerMode,
            onTrack = { track ->
                selectTrack(track)
                selectedArtist = null
            },
            onPlaylist = { selectedPlaylist = it },
            onArtist = { selectedArtist = it },
            onBack = { selectedArtist = null },
        )
        return
    }
    selected?.let { selectedTrack ->
        MusicPlayer(
            activity,
            selectedTrack,
            audioCodec,
            onAutoplayTrack = { selected = it },
            onChannelClick = { selectedArtist = it },
            onBack = { selected = null },
        )
        return
    }
    if (searchOpen) {
        DedicatedSearchScreen("Search YT Music", query, true, { searchOpen = false }) { requested ->
            query = requested
            searchOpen = false
            scrollMusicToTop()
            // Do not render the still-cached Home shelves through the generic
            // search layout while the network request is in flight. That made
            // Continue Hearing briefly turn into synthetic Songs/Playlists.
            tracks = emptyList()
            musicSearchSections = emptyList()
            scope.launch {
                loading = true
                error = null
                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.musicSearchPage(requested) } }
                    .onSuccess { page ->
                        musicSearchSections = page.sections
                        tracks = page.sections.flatMap { it.items }.distinctBy { "${it.playlist}:${it.channel}:${it.id}" }
                        loading = false
                        scope.launch {
                            val current = page.sections.toMutableList()
                            for (i in current.indices) {
                                if (query != requested) return@launch
                                val sec = current[i]
                                current[i] = sec.copy(items = originalMetadataItems(sec.items))
                                musicSearchSections = current.toList()
                                tracks = current.flatMap { it.items }.distinctBy { "${it.playlist}:${it.channel}:${it.id}" }
                            }
                        }
                    }
                    .onFailure {
                        if (!it.isExpectedCancellation()) error = it.message ?: "Search failed"
                        loading = false
                    }
            }
        }
        return
    }
    Column(Modifier.fillMaxSize()) {
        val keyboardController = LocalSoftwareKeyboardController.current
        val focusManager = LocalFocusManager.current
        LaunchedEffect(Unit) {
            delay(80)
            focusManager.clearFocus(force = true)
            keyboardController?.hide()
            runCatching { initialContentFocus.requestFocus() }
        }
        Box(Modifier.size(1.dp).focusRequester(initialContentFocus).focusable())
        Row(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(painterResource(R.drawable.ic_launcher_foreground), "MaterialYT", Modifier.size(56.dp))
            Spacer(Modifier.weight(1f))
            if (query.isNotBlank()) IconButton(onClick = {
                scrollMusicToTop(); query = ""; error = null; tracks = homeTracks; musicSearchSections = emptyList()
            }) { Icon(Icons.Default.Close, "Clear search results") }
            IconButton(onClick = { searchOpen = true }) { Icon(Icons.Default.Search, "Search YT Music") }
        }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) }
        val tablet = LocalConfiguration.current.smallestScreenWidthDp >= 600
        @OptIn(ExperimentalMaterial3Api::class)
        androidx.compose.material3.pulltorefresh.PullToRefreshBox(
            isRefreshing = loading && (tracks.isNotEmpty() || musicHome.sections.isNotEmpty()),
            onRefresh = {
                scope.launch {
                    if (query.isBlank()) loadHome()
                    else load { YouTubeRepository.musicSearch(query) }
                }
            },
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
        if (query.isBlank() && musicHome.sections.isNotEmpty()) {
            LaunchedEffect(musicListState, musicHome.sections.size, musicHome.hasMore) {
                snapshotFlow { musicListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }.collect { last ->
                    if (last >= musicHome.sections.lastIndex - 1) loadMoreHome()
                }
            }
            LazyColumn(state = musicListState, contentPadding = PaddingValues(top = 4.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                items(musicHome.sections, key = { "section-${it.title}-${it.items.firstOrNull()?.id}" }) { section ->
                    MusicHomeSectionView(
                        section,
                        tablet,
                        ::selectTrack,
                        { selectedPlaylist = it },
                        { selectedArtist = it.id.ifBlank { it.url } },
                        onSeeAll = { viewingSection = it }
                    )
                }
                if (loadingHomeMore) item { Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
                if (homeContinuationError != null) item {
                    Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                        TextButton(onClick = { loadMoreHome() }) { Text("Retry loading more") }
                    }
                }
            }
        } else if (query.isNotBlank() && musicSearchSections.isNotEmpty()) {
            LazyColumn(
                state = musicListState,
                contentPadding = PaddingValues(top = 4.dp, bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                items(musicSearchSections, key = { "search-${it.title}-${it.items.firstOrNull()?.id}" }) { section ->
                    MusicHomeSectionView(
                        section,
                        tablet,
                        ::selectTrack,
                        { selectedPlaylist = it },
                        { selectedArtist = it.id.ifBlank { it.url } },
                        onSeeAll = { section ->
                            viewingSection = section
                            if (!section.browseId.isNullOrBlank() || section.endpointQuery.isNotBlank()) {
                                scope.launch {
                                    runCatching { withContext(Dispatchers.IO) { YouTubeRepository.musicSearchSection(section) } }
                                        .onSuccess { expanded ->
                                            viewingSection = expanded
                                            enrichItemsProgressively(expanded.items) { resolved ->
                                                if (viewingSection?.title == expanded.title) {
                                                    viewingSection = expanded.copy(items = resolved)
                                                }
                                            }
                                        }
                                        .onFailure { if (!it.isExpectedCancellation()) error = it.message ?: "Could not load section" }
                                }
                            }
                        },
                    )
                }
                if (loadingMore) item {
                    Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                }
            }
        } else {
        val musicPlaylists = tracks.filter { it.playlist }
        val musicChannels = tracks.filter { it.channel }
        val musicSongs = tracks.filterNot { it.playlist || it.channel }
        if (tablet) {
            LaunchedEffect(musicGridState, tracks.size, query) {
                snapshotFlow { musicGridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }.collect { last ->
                    if (query.isNotBlank() && tracks.isNotEmpty() && last >= tracks.lastIndex - 3) loadMore()
                }
            }
            LazyVerticalGrid(
                GridCells.Adaptive(minSize = 300.dp),
                state = musicGridState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (musicChannels.isNotEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
                    MusicChannelShelf(musicChannels, cardWidth = 184.dp) { selectedArtist = it.id.ifBlank { it.url } }
                }
                if (musicPlaylists.isNotEmpty()) item(span = { GridItemSpan(maxLineSpan) }) {
                    MusicCollectionShelf(musicPlaylists, cardWidth = 184.dp) { selectedPlaylist = it }
                }
                gridItems(musicSongs) { track -> MusicTrackRow(track, onChannelClick = { selectedArtist = it }) { selectTrack(track) } }
                if (loadingMore) item(span = { GridItemSpan(maxLineSpan) }) { Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
            }
        } else {
            LaunchedEffect(musicListState, tracks.size, query) {
                snapshotFlow { musicListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }.collect { last ->
                    if (query.isNotBlank() && tracks.isNotEmpty() && last >= tracks.lastIndex - 3) loadMore()
                }
            }
            LazyColumn(state = musicListState, contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp)) {
                if (musicChannels.isNotEmpty()) item { MusicChannelShelf(musicChannels, cardWidth = 148.dp) { selectedArtist = it.id.ifBlank { it.url } } }
                if (musicPlaylists.isNotEmpty()) item { MusicCollectionShelf(musicPlaylists, cardWidth = 148.dp) { selectedPlaylist = it } }
                if (musicSongs.isNotEmpty()) item { Text("Songs", Modifier.padding(horizontal = 16.dp, vertical = 12.dp), style = MaterialTheme.typography.titleLarge) }
                items(musicSongs, key = { "music-${it.id}" }) { track -> MusicTrackRow(track, onChannelClick = { selectedArtist = it }) { selectTrack(track) } }
                if (loadingMore) item { Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
            }
        }
        }
        }
    }
    if (showCreatePlaylist) CreatePlaylistDialog(
        onDismiss = { showCreatePlaylist = false },
        onCreated = { id, name ->
            showCreatePlaylist = false
            scope.launch { loadHome() }
        }
    )
}

@Composable
private fun MusicHomeSectionView(
    section: MusicHomeSection,
    tablet: Boolean,
    onTrack: (FeedItem) -> Unit,
    onPlaylist: (FeedItem) -> Unit,
    onChannel: (FeedItem) -> Unit = {},
    onSeeAll: ((MusicHomeSection) -> Unit)? = null,
) {
    val scope = rememberCoroutineScope()
    val rowState = rememberLazyListState()
    var visibleItems by remember(section.title) { mutableStateOf(section.items) }
    var continuation by remember(section.title) { mutableStateOf(section.continuation) }
    var loadingMore by remember(section.title) { mutableStateOf(false) }
    LaunchedEffect(section.items, section.continuation) {
        visibleItems = section.items
        continuation = section.continuation
        loadingMore = false
    }
    val isTitleClickable = onSeeAll != null

    Column(Modifier.fillMaxWidth()) {
        if (section.strapline.isNotBlank()) Text(section.strapline.uppercase(), Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isTitleClickable) Modifier.clickable {
                        onSeeAll?.invoke(section)
                    } else Modifier
                )
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                section.title,
                modifier = Modifier.weight(1f, fill = false),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            if (isTitleClickable) {
                Spacer(Modifier.width(6.dp))
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = "See all",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
            }
        }
        val horizontalSongs = section.horizontal || section.title.contains("continue", true) || section.title.contains("listen again", true) || section.title.contains("quick picks", true)
        val collections = section.items.count { it.playlist || it.channel } >= section.items.size / 2
        if (collections || horizontalSongs) {
            LaunchedEffect(rowState, visibleItems.size, continuation) {
                snapshotFlow { rowState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }.collect { last ->
                    val token = continuation
                    if (token != null && !loadingMore && last >= visibleItems.lastIndex - 2) {
                        loadingMore = true
                        scope.launch {
                            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.musicSectionContinuation(token) } }
                                .onSuccess { page ->
                                    visibleItems = (visibleItems + page.items).distinctBy { "${it.playlist}:${it.channel}:${it.id}" }
                                    continuation = page.continuation
                                }
                                .onFailure { AppLog.failure("music shelf continuation title=${section.title}", it) }
                            loadingMore = false
                        }
                    }
                }
            }
            LazyRow(state = rowState, contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(visibleItems, key = { "${section.title}-${it.id}" }) { item ->
                    val width = if (tablet) 208.dp else 168.dp
                    Column(Modifier.width(width).clickable { when { item.channel -> onChannel(item); item.playlist -> onPlaylist(item); else -> onTrack(item) } }) {
                        AsyncImage(
                            item.thumbnail,
                            null,
                            Modifier.fillMaxWidth().aspectRatio(1f)
                                .clip(if (item.channel) CircleShape else RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant),
                            contentScale = ContentScale.Crop,
                        )
                        var cardSaveId by remember(item.id) { mutableStateOf<String?>(null) }
                        cardSaveId?.let { vid -> SaveVideoToPlaylistDialog(vid) { cardSaveId = null } }
                        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(item.title, Modifier.height(24.dp).autoMarquee(), maxLines = 1, softWrap = false, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    item.subtitle,
                                    Modifier.height(20.dp).then(
                                        if (item.channelUrl.isNotBlank()) Modifier.clickable {
                                            onChannel(item.copy(url = item.channelUrl, id = item.channelUrl.substringAfterLast("/").substringAfterLast("=")))
                                        } else Modifier
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            FeedItemMenuButton(
                                item = item.copy(isMusicItem = true),
                                onRemoved = { visibleItems = visibleItems.filterNot { it.id == item.id } },
                                onSaveToPlaylist = { cardSaveId = it },
                                onOpenAlbum = { albumId -> onPlaylist(item.copy(id = albumId, title = "Album", subtitle = "", playlist = true, url = "https://music.youtube.com/playlist?list=$albumId")) },
                                onOpenArtist = { artistId -> onChannel(item.copy(id = artistId, channel = true, url = "https://music.youtube.com/channel/$artistId")) },
                                compact = true,
                            )
                        }
                    }
                }
                if (loadingMore) item { Box(Modifier.width(72.dp).height(184.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() } }
            }
        } else section.items.take(if (tablet) 12 else 8).forEach { item ->
            MusicTrackRow(item, onChannelClick = { target -> onChannel(item.copy(url = target, id = target.substringAfterLast("/").substringAfterLast("="))) }) {
                if (item.channel) onChannel(item) else onTrack(item)
            }
        }
    }
}

@Composable
private fun MusicChannelShelf(items: List<FeedItem>, cardWidth: androidx.compose.ui.unit.Dp, onClick: (FeedItem) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Text("Artists & Channels", Modifier.padding(horizontal = 16.dp, vertical = 10.dp), style = MaterialTheme.typography.titleLarge)
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            items(items, key = { "music-channel-${it.id}" }) { item ->
                Column(
                    Modifier.width(cardWidth).clickable { onClick(item) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AsyncImage(
                        item.thumbnail,
                        null,
                        Modifier.fillMaxWidth().aspectRatio(1f).clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentScale = ContentScale.Crop,
                    )
                    Text(item.title, Modifier.padding(top = 8.dp).height(24.dp).autoMarquee(), maxLines = 1, softWrap = false, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
                    Text(item.subtitle, Modifier.height(20.dp), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun MusicCollectionShelf(items: List<FeedItem>, cardWidth: androidx.compose.ui.unit.Dp, onClick: (FeedItem) -> Unit) {
    Column(Modifier.fillMaxWidth()) {
        Text("Playlists", Modifier.padding(horizontal = 16.dp, vertical = 10.dp), style = MaterialTheme.typography.titleLarge)
        LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(items, key = { "music-playlist-${it.id}" }) { item ->
                Column(Modifier.width(cardWidth).clickable { onClick(item) }) {
                    AsyncImage(
                        item.thumbnail,
                        null,
                        Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentScale = ContentScale.Crop,
                    )
                    Text(item.title, Modifier.padding(top = 8.dp).height(24.dp).autoMarquee(), maxLines = 1, softWrap = false, style = MaterialTheme.typography.titleSmall)
                    Text(item.subtitle, Modifier.height(20.dp), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun MusicTrackRow(
    item: FeedItem,
    onChannelClick: ((String) -> Unit)? = null,
    onOpenAlbum: ((String) -> Unit)? = null,
    onClick: () -> Unit,
) {
    var savePlaylistId by remember(item.id) { mutableStateOf<String?>(null) }
    var dismissed by remember(item.id) { mutableStateOf(false) }
    if (dismissed) return
    savePlaylistId?.let { vid -> SaveVideoToPlaylistDialog(vid) { savePlaylistId = null } }
    Row(
        Modifier.fillMaxWidth()
            .clickable {
                if (item.channel && onChannelClick != null) onChannelClick(item.url.ifBlank { item.id })
                else onClick()
            }
            .padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            item.thumbnail,
            null,
            Modifier.size(64.dp)
                .clip(if (item.channel) CircleShape else RoundedCornerShape(6.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentScale = ContentScale.Crop,
        )
        Column(Modifier.padding(start = 12.dp).weight(1f)) {
            Text(item.title, Modifier.autoMarquee(), maxLines = 1, softWrap = false, style = MaterialTheme.typography.titleMedium)
            Text(
                item.subtitle,
                modifier = if (onChannelClick != null && (item.channelUrl.isNotBlank() || item.subtitle.isNotBlank())) {
                    Modifier.clickable {
                        val target = item.channelUrl.ifBlank { item.id.takeIf { item.channel } }.orEmpty().ifBlank { item.subtitle }
                        onChannelClick(target)
                    }
                } else Modifier,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Icon(if (item.channel) Icons.Default.AccountCircle else Icons.Default.PlayArrow, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        FeedItemMenuButton(
            item = item.copy(isMusicItem = true),
            onRemoved = { dismissed = true },
            onSaveToPlaylist = { savePlaylistId = it },
            onOpenAlbum = onOpenAlbum,
            onOpenArtist = onChannelClick,
        )
    }
}

@Composable
private fun MusicArtistScreen(
    activity: MainActivity,
    artistBrowseId: String,
    preferredCodec: AudioCodecChoice,
    onPlayerMode: (Boolean) -> Unit,
    onTrack: (FeedItem) -> Unit,
    onPlaylist: (FeedItem) -> Unit,
    onArtist: (String) -> Unit,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val tablet = LocalConfiguration.current.smallestScreenWidthDp >= 600
    var artistPage by remember(artistBrowseId) { mutableStateOf<MusicArtistPage?>(null) }
    var loading by remember(artistBrowseId) { mutableStateOf(true) }
    var error by remember(artistBrowseId) { mutableStateOf<String?>(null) }
    var subscribedState by remember(artistBrowseId) { mutableStateOf<Boolean?>(null) }
    var subLoading by remember(artistBrowseId) { mutableStateOf(false) }
    var selectedTrack by remember(artistBrowseId) { mutableStateOf<FeedItem?>(null) }
    var selectedPlaylist by remember(artistBrowseId) { mutableStateOf<FeedItem?>(null) }
    var showBioDialog by remember(artistBrowseId) { mutableStateOf(false) }
    BackHandler { onBack() }

    fun selectArtistTrack(track: FeedItem, queue: List<FeedItem>) {
        val finalQueue = if (queue.isNotEmpty()) queue else listOf(track)
        val index = finalQueue.indexOfFirst { it.id == track.id }
        AutoMusicService.play(activity, track, preferredCodec, finalQueue, index)
        selectedTrack = track
    }

    LaunchedEffect(artistBrowseId) {
        loading = true
        error = null
        val cleanId = artistBrowseId.substringAfterLast("/").substringAfterLast("=")
        runCatching {
            withContext(Dispatchers.IO) {
                val targetId = if (cleanId.startsWith("UC")) cleanId
                    else YouTubeRepository.searchArtistBrowseId(cleanId) ?: cleanId
                YouTubeRepository.musicArtistPage(targetId)
            }
        }.onSuccess { page ->
            artistPage = page
            subscribedState = page.subscribed
            loading = false
        }.onFailure { e ->
            if (!e.isExpectedCancellation()) {
                error = e.message ?: "Failed to load artist"
            }
            loading = false
        }
    }

    LaunchedEffect(selectedTrack) { if (selectedTrack != null) onPlayerMode(true) }

    selectedTrack?.let { track ->
        val allArtistSongs = artistPage?.sections?.flatMap { it.items }?.filterNot { it.playlist || it.channel }.orEmpty()
        val queue = if (allArtistSongs.any { it.id == track.id }) allArtistSongs else listOf(track)
        val currentIndex = queue.indexOfFirst { it.id == track.id }
        MusicPlayer(
            activity,
            track,
            preferredCodec,
            queue = queue,
            queueIndex = currentIndex,
            onQueueIndex = { index -> queue.getOrNull(index)?.let { selectedTrack = it } },
            onAutoplayTrack = { next ->
                val queued = queue.firstOrNull { it.id == next.id }
                selectedTrack = queued ?: next
            },
            onChannelClick = { onArtist(it) },
            onBack = { selectedTrack = null },
        )
        return
    }

    selectedPlaylist?.let { playlist ->
        MusicPlaylistScreen(
            activity,
            playlist,
            preferredCodec,
            onPlayerMode,
            onChannelClick = { onArtist(it) },
            onBack = { selectedPlaylist = null },
        )
        return
    }

    if (showBioDialog && artistPage?.description?.isNotBlank() == true) {
        AlertDialog(
            onDismissRequest = { showBioDialog = false },
            title = { Text(artistPage?.name ?: "About") },
            text = {
                LazyColumn(Modifier.fillMaxWidth().heightIn(max = 350.dp)) {
                    item { Text(artistPage?.description.orEmpty(), style = MaterialTheme.typography.bodyMedium) }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBioDialog = false }) { Text("Close") }
            }
        )
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back")
            }
            Text(
                artistPage?.name ?: "Artist",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
            )
        }

        if (loading) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
        }

        error?.let { err ->
            Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(err, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = {
                        loading = true
                        error = null
                        scope.launch {
                            val cleanId = artistBrowseId.substringAfterLast("/").substringAfterLast("=")
                            runCatching {
                                withContext(Dispatchers.IO) {
                                    val targetId = if (cleanId.startsWith("UC")) cleanId
                                        else YouTubeRepository.searchArtistBrowseId(cleanId) ?: cleanId
                                    YouTubeRepository.musicArtistPage(targetId)
                                }
                            }.onSuccess {
                                artistPage = it
                                subscribedState = it.subscribed
                                loading = false
                            }.onFailure {
                                error = it.message ?: "Failed to load artist"
                                loading = false
                            }
                        }
                    }) {
                        Text("Retry")
                    }
                }
            }
            return
        }

        artistPage?.let { artist ->
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    Column(Modifier.fillMaxWidth()) {
                        Box(Modifier.fillMaxWidth()) {
                            if (artist.banner.isNotBlank()) {
                                AsyncImage(
                                    artist.banner,
                                    null,
                                    Modifier.fillMaxWidth().height(if (tablet) 220.dp else 160.dp),
                                    contentScale = ContentScale.Crop,
                                )
                                Box(
                                    Modifier.fillMaxWidth().height(if (tablet) 220.dp else 160.dp)
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(ComposeColor.Transparent, MaterialTheme.colorScheme.background.copy(alpha = 0.85f), MaterialTheme.colorScheme.background)
                                            )
                                        )
                                )
                            }
                        }
                        Column(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val avatarUrl = artist.avatar.ifBlank { artist.banner }
                            if (avatarUrl.isNotBlank()) {
                                AsyncImage(
                                    avatarUrl,
                                    artist.name,
                                    Modifier.size(110.dp).clip(CircleShape).border(2.dp, MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                                    contentScale = ContentScale.Crop,
                                )
                                Spacer(Modifier.height(12.dp))
                            }
                            Text(
                                artist.name,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                            )
                            if (artist.subscribers.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    artist.subscribers,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                            if (artist.channelId.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                val isSub = subscribedState == true
                                Button(
                                    enabled = YouTubeRepository.signedIn() && !subLoading,
                                    onClick = {
                                        if (subLoading) return@Button
                                        if (!YouTubeRepository.signedIn()) {
                                            android.widget.Toast.makeText(activity, "Sign in to subscribe", android.widget.Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }
                                        val newSub = !isSub
                                        subscribedState = newSub
                                        subLoading = true
                                        scope.launch {
                                            runCatching {
                                                withContext(Dispatchers.IO) {
                                                    YouTubeRepository.setSubscription(artist.channelId, newSub)
                                                }
                                            }.onFailure { e ->
                                                subscribedState = isSub
                                                android.widget.Toast.makeText(activity, e.message ?: "Subscription update failed", android.widget.Toast.LENGTH_SHORT).show()
                                            }
                                            subLoading = false
                                        }
                                    },
                                    colors = if (isSub) ButtonDefaults.outlinedButtonColors() else ButtonDefaults.buttonColors(),
                                    shape = RoundedCornerShape(20.dp),
                                ) {
                                    Icon(
                                        if (isSub) Icons.Default.Check else Icons.Default.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (!YouTubeRepository.signedIn()) "Sign in to subscribe" else if (isSub) "Subscribed" else "Subscribe")
                                }
                            }
                            if (artist.description.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    artist.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.clickable { showBioDialog = true },
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }

                items(artist.sections, key = { "artist-sec-${it.title}-${it.items.firstOrNull()?.id}" }) { section ->
                    MusicHomeSectionView(
                        section = section,
                        tablet = tablet,
                        onTrack = { track -> selectArtistTrack(track, section.items.filterNot { it.playlist || it.channel }) },
                        onPlaylist = onPlaylist,
                        onChannel = { onArtist(it.id.ifBlank { it.url }) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MusicPlaylistScreen(
    activity: MainActivity,
    playlist: FeedItem,
    preferredCodec: AudioCodecChoice,
    onPlayerMode: (Boolean) -> Unit,
    onChannelClick: ((String) -> Unit)? = null,
    onDeleted: (String) -> Unit = {},
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    val playlistId = remember(playlist.id, playlist.url) {
        (Regex("[?&]list=([^&]+)").find(playlist.url)?.groupValues?.get(1) ?: playlist.id.substringAfterLast('/')).removePrefix("VL")
    }
    var tracks by remember(playlist.id) { mutableStateOf<List<FeedItem>>(emptyList()) }
    var editable by remember(playlist.id) { mutableStateOf(false) }
    var deletable by remember(playlist.id) { mutableStateOf(false) }
    var selected by remember(playlist.id) { mutableStateOf<FeedItem?>(null) }
    var loading by remember(playlist.id) { mutableStateOf(true) }
    var refreshKey by remember(playlist.id) { mutableIntStateOf(0) }
    var error by remember(playlist.id) { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    var pendingRemoval by remember { mutableStateOf<FeedItem?>(null) }
    var removing by remember { mutableStateOf(false) }
    var saveTrackId by remember { mutableStateOf<String?>(null) }
    var continuation by remember(playlist.id) { mutableStateOf<String?>(null) }
    var resolvedTitle by remember(playlist.id) { mutableStateOf(playlist.title) }
    var resolvedSubtitle by remember(playlist.id) { mutableStateOf(playlist.subtitle) }
    var resolvedThumb by remember(playlist.id) { mutableStateOf(playlist.thumbnail) }
    var loadingMore by remember(playlist.id) { mutableStateOf(false) }
    val seenContinuations = remember(playlist.id) { mutableSetOf<String>() }
    val trackListState = rememberLazyListState()
    val tablet = LocalConfiguration.current.smallestScreenWidthDp >= 600

    val seedVideoId = remember(playlist.url, playlist.thumbnail) {
        Regex("[?&]v=([^&]+)").find(playlist.url)?.groupValues?.get(1)
            ?: Regex("/vi(?:_webp)?/([a-zA-Z0-9_-]{11})/").find(playlist.url)?.groupValues?.get(1)
            ?: Regex("/vi(?:_webp)?/([a-zA-Z0-9_-]{11})/").find(playlist.thumbnail)?.groupValues?.get(1)
    }
    BackHandler { onBack() }
    fun selectTrack(track: FeedItem, queue: List<FeedItem> = tracks) {
        val index = queue.indexOfFirst { it.id == track.id }
        AutoMusicService.play(activity, track, preferredCodec, queue, index)
        selected = track
    }
    LaunchedEffect(playlist.id, refreshKey) {
        seenContinuations.clear()
        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.musicPlaylistPage(playlistId, seedVideoId) } }
            .onSuccess { page ->
                tracks = page.items
                editable = page.editable
                deletable = page.deletable
                continuation = page.continuation
                if (page.title.isNotBlank()) resolvedTitle = page.title
                if (page.subtitle.isNotBlank()) resolvedSubtitle = page.subtitle
                if (page.thumbnail.isNotBlank()) resolvedThumb = page.thumbnail
            }
            .onFailure { if (!it.isExpectedCancellation()) error = it.message ?: "Could not load playlist" }
        loading = false
    }
    fun loadMoreTracks() {
        val token = continuation ?: return
        if (loadingMore || !seenContinuations.add(token)) return
        loadingMore = true
        scope.launch {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.musicPlaylistContinuation(token) } }
                .onSuccess { page ->
                    val existingIds = tracks.mapTo(mutableSetOf()) { it.id }
                    val newItems = page.items.filter { it.id !in existingIds }
                    tracks = tracks + newItems
                    continuation = page.continuation?.takeIf { newItems.isNotEmpty() && it !in seenContinuations }
                }
                .onFailure { if (!it.isExpectedCancellation()) error = it.message ?: "Could not load more tracks" }
            loadingMore = false
        }
    }
    LaunchedEffect(trackListState, tracks.size, continuation) {
        snapshotFlow { trackListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }.collect { last ->
            if (continuation != null && tracks.isNotEmpty() && last >= (tracks.lastIndex - 12).coerceAtLeast(0)) loadMoreTracks()
        }
    }
    LaunchedEffect(selected) { onPlayerMode(selected != null) }
    selected?.let { track ->
        val currentIndex = tracks.indexOfFirst { it.id == track.id }
        MusicPlayer(
            activity,
            track,
            preferredCodec,
            queue = tracks,
            queueIndex = currentIndex,
            onQueueIndex = { index -> tracks.getOrNull(index)?.let { selected = it } },
            onAutoplayTrack = { next ->
                val queued = tracks.firstOrNull { it.id == next.id }
                selected = queued ?: next
            },
            onChannelClick = onChannelClick,
        ) { selected = null }
        return
    }

    val coverThumbnail = YouTubeRepository.highResolutionPlaylistArtwork(
        resolvedThumb.ifBlank { tracks.firstOrNull()?.thumbnail.orEmpty() }
    )

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back to YT Music") }
                Text("Playlist", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                if (deletable) IconButton(onClick = { confirmDelete = true }) {
                    Icon(Icons.Default.Delete, "Delete playlist")
                }
            }
            if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
            error?.let { Text(it, Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error) }

            @OptIn(ExperimentalMaterial3Api::class)
            androidx.compose.material3.pulltorefresh.PullToRefreshBox(
                isRefreshing = loading && tracks.isNotEmpty(),
                onRefresh = { refreshKey++ },
                modifier = Modifier.weight(1f).fillMaxWidth(),
            ) {
            if ((!loading || tracks.isNotEmpty()) && tablet) {
                Row(Modifier.fillMaxSize()) {
                    Column(
                        Modifier.widthIn(min = 300.dp, max = 380.dp).fillMaxHeight().verticalScroll(rememberScrollState()).padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        if (coverThumbnail.isNotBlank()) {
                            HighResPlaylistCover(
                                coverThumbnail,
                                Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                            )
                        }
                        Text(resolvedTitle, style = MaterialTheme.typography.headlineMedium)
                        if (resolvedSubtitle.isNotBlank()) {
                            Text(resolvedSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text("${tracks.size} tracks loaded", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (tracks.isNotEmpty()) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { selectTrack(tracks.first()) }, Modifier.weight(1f)) {
                                    Icon(Icons.Default.PlayArrow, null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Play all")
                                }
                                FilledTonalButton(onClick = {
                                    val shuffled = tracks.shuffled()
                                    selectTrack(shuffled.first(), shuffled)
                                }, Modifier.weight(1f)) {
                                    Icon(Icons.Default.Shuffle, null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Shuffle")
                                }
                            }
                        }
                    }
                    VerticalDivider(Modifier.fillMaxHeight())
                    LazyColumn(Modifier.weight(1f), state = trackListState, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
                        items(tracks.size) { index ->
                            val item = tracks[index]
                            Row(
                                Modifier.fillMaxWidth().clickable { selectTrack(item) }.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${index + 1}", Modifier.width(48.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
                                AsyncImage(item.thumbnail, null, Modifier.size(56.dp).clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceVariant), contentScale = ContentScale.Crop)
                                Column(Modifier.padding(start = 14.dp).weight(1f)) {
                                    Text(item.title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
                                    Text(item.subtitle, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                                }
                                FeedItemMenuButton(
                                    item = item.copy(isMusicItem = true),
                                    onSaveToPlaylist = { saveTrackId = it },
                                    onOpenArtist = onChannelClick,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (editable && item.setVideoId.isNotBlank()) IconButton(onClick = { pendingRemoval = item }) { Icon(Icons.Default.Delete, "Remove from playlist", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                            }
                        }
                        if (continuation != null || loadingMore) item {
                            LaunchedEffect(continuation) { if (!loadingMore) loadMoreTracks() }
                            Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                        }
                    }
                }
            } else if (!loading || tracks.isNotEmpty()) {
                LazyColumn(Modifier.fillMaxSize(), state = trackListState, contentPadding = PaddingValues(bottom = 24.dp)) {
                    item {
                        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (coverThumbnail.isNotBlank()) {
                                HighResPlaylistCover(
                                    coverThumbnail,
                                    Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.surfaceVariant),
                                )
                            }
                            Text(resolvedTitle, style = MaterialTheme.typography.headlineMedium)
                            if (playlist.subtitle.isNotBlank()) {
                                Text(playlist.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("${tracks.size} tracks loaded", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (tracks.isNotEmpty()) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(onClick = { selectTrack(tracks.first()) }, Modifier.weight(1f)) {
                                        Icon(Icons.Default.PlayArrow, null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Play all")
                                    }
                                    FilledTonalButton(onClick = {
                                        val shuffled = tracks.shuffled()
                                        selectTrack(shuffled.first(), shuffled)
                                    }, Modifier.weight(1f)) {
                                        Icon(Icons.Default.Shuffle, null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Shuffle")
                                    }
                                }
                            }
                        }
                    }
                    items(tracks.size) { index ->
                        val item = tracks[index]
                        Row(
                            Modifier.fillMaxWidth().clickable { selectTrack(item) }.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${index + 1}", Modifier.width(48.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false)
                            AsyncImage(item.thumbnail, null, Modifier.size(56.dp).clip(RoundedCornerShape(8.dp)).background(MaterialTheme.colorScheme.surfaceVariant), contentScale = ContentScale.Crop)
                            Column(Modifier.padding(start = 12.dp).weight(1f)) {
                                Text(item.title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
                                Text(item.subtitle, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
                            }
                            FeedItemMenuButton(
                                    item = item.copy(isMusicItem = true),
                                    onSaveToPlaylist = { saveTrackId = it },
                                    onOpenArtist = onChannelClick,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            if (editable && item.setVideoId.isNotBlank()) IconButton(onClick = { pendingRemoval = item }) { Icon(Icons.Default.Delete, "Remove from playlist", tint = MaterialTheme.colorScheme.onSurfaceVariant) }
                        }
                    }
                    if (continuation != null || loadingMore) item {
                        LaunchedEffect(continuation) { if (!loadingMore) loadMoreTracks() }
                        Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                    }
                }
            }
        }
    }

    }

    if (confirmDelete) AlertDialog(
        onDismissRequest = { if (!deleting) confirmDelete = false },
        title = { Text("Delete playlist?") },
        text = { Text("This playlist will be permanently deleted from your YouTube account.") },
        dismissButton = { TextButton(onClick = { confirmDelete = false }, enabled = !deleting) { Text("Cancel") } },
        confirmButton = {
            Button(onClick = {
                deleting = true
                scope.launch {
                    runCatching { withContext(Dispatchers.IO) { YouTubeRepository.deletePlaylist(playlistId) } }
                        .onSuccess { confirmDelete = false; onDeleted(playlistId); onBack() }
                        .onFailure { error = it.message ?: "Could not delete playlist"; confirmDelete = false }
                    deleting = false
                }
            }, enabled = !deleting, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                Text(if (deleting) "Deleting…" else "Delete")
            }
        },
    )
    pendingRemoval?.let { item ->
        AlertDialog(
            onDismissRequest = { if (!removing) pendingRemoval = null },
            title = { Text("Remove track?") },
            text = { Text("Remove “${item.title}” from this playlist?") },
            dismissButton = { TextButton(onClick = { pendingRemoval = null }, enabled = !removing) { Text("Cancel") } },
            confirmButton = {
                Button(onClick = {
                    removing = true
                    scope.launch {
                        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.removeVideoFromPlaylist(playlistId, item.setVideoId) } }
                            .onSuccess {
                                tracks = tracks.filterNot { it.setVideoId == item.setVideoId }
                                pendingRemoval = null
                            }
                            .onFailure { error = it.message ?: "Could not remove track"; pendingRemoval = null }
                        removing = false
                    }
                }, enabled = !removing, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                    Text(if (removing) "Removing…" else "Remove")
                }
            },
        )
    }
    saveTrackId?.let { videoId ->
        SaveVideoToPlaylistDialog(videoId) { saveTrackId = null }
    }
}

@Composable
private fun MusicSeekProgressBar(duration: Long) {
    Canvas(
        Modifier.fillMaxWidth().height(36.dp).pointerInput(duration) {
            detectTapGestures { point ->
                if (duration > 0) AutoMusicService.seekTo((duration * (point.x / size.width)).toLong())
            }
        }
    ) {
        val total = duration.coerceAtLeast(1L).toFloat()
        val y = center.y
        val stroke = 9.dp.toPx()
        val buffered = AutoMusicService.bufferedPosition.longValue
        val position = AutoMusicService.position.longValue
        drawLine(ComposeColor.Gray.copy(alpha = .48f), androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(ComposeColor.LightGray.copy(alpha = .78f), androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width * (buffered / total).coerceIn(0f, 1f), y), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(ComposeColor.White, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width * (position / total).coerceIn(0f, 1f), y), strokeWidth = stroke, cap = StrokeCap.Round)
    }
    val positionSec by remember { derivedStateOf { AutoMusicService.position.longValue / 1000L } }
    Row(Modifier.fillMaxWidth()) {
        Text(formatTime(positionSec * 1000L), color = ComposeColor.White.copy(alpha = .75f))
        Spacer(Modifier.weight(1f))
        Text(formatTime(duration), color = ComposeColor.White.copy(alpha = .75f))
    }
}

@Composable
private fun MusicPlayer(
    activity: MainActivity,
    track: FeedItem,
    preferredCodec: AudioCodecChoice,
    queue: List<FeedItem> = emptyList(),
    queueIndex: Int = -1,
    onQueueIndex: (Int) -> Unit = {},
    onAutoplayTrack: (FeedItem) -> Unit = {},
    onChannelClick: ((String) -> Unit)? = null,
    onBack: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var showQueue by remember { mutableStateOf(false) }
    var showLyrics by remember { mutableStateOf(false) }
    var showComments by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showSavePlaylist by remember(track.id) { mutableStateOf(false) }
    
    // Lyrics belong to one media ID. Keeping this state across an automatic
    // queue advance can display the previous song until the player is reopened.
    var lyrics by remember(track.id) { mutableStateOf<List<LyricLine>?>(null) }
    var lyricsError by remember(track.id) { mutableStateOf<String?>(null) }
    var lyricsRequest by remember(track.id) { mutableIntStateOf(0) }
    var interactions by remember(track.id) { mutableStateOf(VideoInteractionState()) }
    var interactionBusy by remember(track.id) { mutableStateOf(false) }
    var comments by remember(track.id) { mutableStateOf<List<VideoComment>>(emptyList()) }
    var commentsContinuation by remember(track.id) { mutableStateOf<String?>(null) }
    var createCommentParams by remember(track.id) { mutableStateOf<String?>(null) }
    var commentsLoading by remember(track.id) { mutableStateOf(false) }
    var commentsError by remember(track.id) { mutableStateOf<String?>(null) }
    var commentsRefresh by remember(track.id) { mutableIntStateOf(0) }
    
    val lyricsState = key(track.id) { rememberLazyListState() }
    val duration = AutoMusicService.duration.longValue
    val playing = AutoMusicService.playing.value
    val audioTracks = AutoMusicService.availableAudioTracks.value
    val selectedAudioTrack = AutoMusicService.selectedAudioTrack.value
    val serviceTrack = AutoMusicService.nowPlaying.value
    val currentQueue = (if (queue.isNotEmpty()) queue else AutoMusicService.queue.value).ifEmpty { listOf(track) }
    val currentQueueIndex = if (queueIndex >= 0) queueIndex else AutoMusicService.queueIndex.intValue
    val hasPrev by remember(currentQueueIndex) { derivedStateOf { currentQueueIndex > 0 || AutoMusicService.position.longValue > 5_000L } }
    val hasNext = (currentQueueIndex >= 0 && currentQueueIndex < currentQueue.lastIndex) || AutoMusicService.hasNext
    val musicLoadStatus by PlaybackLoadStatus.message.collectAsState()
    val musicLoadMessage = musicLoadStatus?.takeIf {
        it.mediaId == track.id &&
            (!PlaybackLoadStatus.hasPlaybackStarted(track.id) ||
                (PlaybackPreferences.showSabrBackoffDuringBuffering &&
                    it.text.startsWith("SABR requested backoff")))
    }?.text
    BackHandler { onBack() }
    DisposableEffect(Unit) {
        activity.musicPlayerSystemBars(true)
        activity.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            activity.window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            activity.musicPlayerSystemBars(false)
        }
    }
    LaunchedEffect(track.id, preferredCodec) {
        // Starting playback belongs to explicit selection handlers. A stale UI
        // restored after background autoplay must never replace the service's
        // newer now-playing item with the previous track.
        if (AutoMusicService.nowPlaying.value == null) {
            AutoMusicService.play(activity, track, preferredCodec, queue, queueIndex)
        }
    }
    LaunchedEffect(serviceTrack?.id, track.id, queueIndex, queue.size) {
        val active = serviceTrack ?: return@LaunchedEffect
        if (active.id == track.id) return@LaunchedEffect
        val queuedIndex = queue.indexOfFirst { it.id == active.id }
        if (queuedIndex >= 0) onQueueIndex(queuedIndex) else onAutoplayTrack(active)
    }
    LaunchedEffect(track.id) {
        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.videoInteractions(track.id) } }
            .onSuccess { interactions = it }
            .onFailure { AppLog.failure("music interactions video=${track.id}", it) }
    }
    fun rate(target: VideoRating) {
        if (interactionBusy) return
        val next = if (interactions.rating == target) VideoRating.NONE else target
        val previous = interactions
        val updatedLikes = optimisticLikeText(previous.likeText, previous.rating, next)
        interactionBusy = true
        scope.launch {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.rateVideo(track.id, next) } }
                .onSuccess { interactions = previous.copy(rating = next, likeText = updatedLikes) }
                .onFailure { AppLog.failure("music rating video=${track.id}", it); android.widget.Toast.makeText(activity, it.message ?: "Could not update rating", android.widget.Toast.LENGTH_SHORT).show() }
            interactionBusy = false
        }
    }
    LaunchedEffect(track.id, showComments, commentsRefresh) {
        if (!showComments || (commentsRefresh == 0 && comments.isNotEmpty()) || commentsLoading) return@LaunchedEffect
        commentsLoading = true
        if (commentsRefresh > 0) delay(350)
        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.videoComments(track.id) } }
            .onSuccess { page -> comments = page.items; commentsContinuation = page.continuation; createCommentParams = page.createCommentParams }
            .onFailure { if (!it.isExpectedCancellation()) commentsError = it.message ?: "Could not load comments" }
        commentsLoading = false
    }
    fun loadMoreMusicComments() {
        val token = commentsContinuation ?: return
        if (commentsLoading) return
        commentsLoading = true
        commentsContinuation = null
        scope.launch {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.videoCommentsPage(token) } }
                .onSuccess { page -> comments = (comments + page.items).distinctBy { it.id }; commentsContinuation = page.continuation }
                .onFailure { commentsContinuation = token; commentsError = it.message ?: "Could not load more comments" }
            commentsLoading = false
        }
    }
    fun retryLyrics() {
        lyrics = null
        lyricsError = null
        lyricsRequest++
    }
    if ((showLyrics || LocalConfiguration.current.smallestScreenWidthDp >= 600) && lyrics == null && lyricsError == null) LaunchedEffect(track.id, lyricsRequest) {
        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.lyrics(track.id) } }
            .onSuccess { lyrics = it }.onFailure { if (it !is kotlinx.coroutines.CancellationException) lyricsError = it.message ?: "Lyrics unavailable" }
    }
    val lines = lyrics.orEmpty()
    val timed = remember(lines) { lines.any { it.startMs >= 0 } }
    val currentLine by remember(lines, timed, duration) {
        derivedStateOf {
            val pos = AutoMusicService.position.longValue
            if (lines.isEmpty()) 0
            else if (timed) lines.indexOfLast { it.startMs in 0..pos }.coerceAtLeast(0)
            else if (duration > 0) ((pos.toDouble() / duration) * lines.size).toInt().coerceIn(lines.indices)
            else 0
        }
    }
    LaunchedEffect(currentLine, showLyrics, lines.size) {
        if (lines.isNotEmpty()) {
            val offset = -((lyricsState.layoutInfo.viewportSize.height * 0.25f).toInt()).coerceIn(0, 240)
            lyricsState.animateScrollToItem(currentLine, offset)
        }
    }
    val tablet = LocalConfiguration.current.smallestScreenWidthDp >= 600
    val backgroundArtwork = remember(track.thumbnail) {
        if (Build.VERSION.SDK_INT >= 31) track.thumbnail
        else ImageRequest.Builder(activity)
            .data(track.thumbnail)
            .transformations(LegacyBlurTransformation(activity, radius = 12f, sampling = 2f))
            .build()
    }
    Box(Modifier.fillMaxSize()) {
        AsyncImage(
            backgroundArtwork,
            null,
            if (Build.VERSION.SDK_INT >= 31) Modifier.matchParentSize().blur(22.dp) else Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
        )
        Box(Modifier.matchParentSize().background(ComposeColor.Black.copy(alpha = .64f)))
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().displayCutoutPadding().statusBarsPadding()
                    .padding(start = 10.dp, top = 8.dp, end = 10.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) { Icon(Icons.Default.Close, "Close player", tint = ComposeColor.White) }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { rate(VideoRating.LIKE) }, enabled = YouTubeRepository.signedIn() && !interactionBusy) {
                    Icon(Icons.Default.ThumbUp, "Like", tint = if (interactions.rating == VideoRating.LIKE) MaterialTheme.colorScheme.primary else if (YouTubeRepository.signedIn()) ComposeColor.White else ComposeColor.White.copy(alpha = 0.4f))
                }
                IconButton(onClick = { rate(VideoRating.DISLIKE) }, enabled = YouTubeRepository.signedIn() && !interactionBusy) {
                    Icon(Icons.Default.ThumbDown, "Dislike", tint = if (interactions.rating == VideoRating.DISLIKE) MaterialTheme.colorScheme.primary else if (YouTubeRepository.signedIn()) ComposeColor.White else ComposeColor.White.copy(alpha = 0.4f))
                }
                IconButton(onClick = { showSavePlaylist = true }, enabled = YouTubeRepository.signedIn()) {
                    Icon(Icons.Default.PlaylistAdd, "Save to playlist", tint = if (YouTubeRepository.signedIn()) ComposeColor.White else ComposeColor.White.copy(alpha = 0.4f))
                }
                IconButton(onClick = { showSettings = true }) { Icon(Icons.Default.Settings, "Playback settings", tint = ComposeColor.White) }
            }
            if (tablet) {
                Row(Modifier.weight(1f).fillMaxWidth().padding(horizontal = 24.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                    Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Box(Modifier.sizeIn(maxWidth = 360.dp, maxHeight = 360.dp).aspectRatio(1f).clip(RoundedCornerShape(20.dp))) {
                            AsyncImage(track.thumbnail, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            if (musicLoadMessage != null) MusicPlaybackLoadingStatus(musicLoadMessage, Modifier.align(Alignment.TopCenter).padding(top = 18.dp))
                        }
                        Spacer(Modifier.height(18.dp))
                        CenteredMusicTitle(
                            track.title,
                            MaterialTheme.typography.headlineSmall,
                            modifier = if (track.channel && onChannelClick != null) Modifier.clickable { onChannelClick(track.url.ifBlank { track.id }) } else Modifier
                        )
                        Text(
                            track.subtitle,
                            modifier = if (onChannelClick != null && (track.channelUrl.isNotBlank() || track.subtitle.isNotBlank())) Modifier.clickable {
                                val target = track.channelUrl.ifBlank { track.id.takeIf { track.channel } }.orEmpty().ifBlank { track.subtitle }
                                onChannelClick(target)
                            } else Modifier,
                            color = ComposeColor.White.copy(alpha = .72f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(Modifier.height(14.dp))
                        MusicSeekProgressBar(duration)
                        Spacer(Modifier.height(8.dp))
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = { AutoMusicService.previous() }, enabled = hasPrev, modifier = Modifier.size(54.dp)) {
                                Icon(Icons.Default.SkipPrevious, "Previous", Modifier.size(36.dp), tint = if (hasPrev) ComposeColor.White else ComposeColor.White.copy(alpha = .35f))
                            }
                            IconButton(onClick = { AutoMusicService.toggle() }, Modifier.size(76.dp)) {
                                Icon(if (playing) Icons.Default.PauseCircle else Icons.Default.PlayCircle, "Play or pause", Modifier.fillMaxSize(), tint = ComposeColor.White)
                            }
                            IconButton(onClick = { AutoMusicService.next() }, enabled = hasNext, modifier = Modifier.size(54.dp)) {
                                Icon(Icons.Default.SkipNext, "Next", Modifier.size(36.dp), tint = if (hasNext) ComposeColor.White else ComposeColor.White.copy(alpha = .35f))
                            }
                        }
                    }
                    Column(Modifier.weight(1f).fillMaxHeight().background(ComposeColor.Black.copy(alpha = .28f), RoundedCornerShape(20.dp)).padding(16.dp)) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(if (showQueue) "Queue" else if (showComments) "Comments" else "Lyrics", Modifier.weight(1f), color = ComposeColor.White, style = MaterialTheme.typography.titleLarge)
                            TextButton(onClick = { showQueue = true; showComments = false }) { Text("Queue", color = if (showQueue) ComposeColor.White else ComposeColor.White.copy(alpha = .55f)) }
                            TextButton(onClick = { if (lyricsError != null) retryLyrics(); showQueue = false; showComments = false }) { Text("Lyrics", color = if (!showQueue && !showComments) ComposeColor.White else ComposeColor.White.copy(alpha = .55f)) }
                            TextButton(onClick = { showQueue = false; showComments = true }) { Text("Comments", color = if (showComments) ComposeColor.White else ComposeColor.White.copy(alpha = .55f)) }
                            if (showComments) IconButton(onClick = { commentsRefresh++ }, enabled = !commentsLoading) { Icon(Icons.Default.Refresh, "Refresh comments", tint = ComposeColor.White) }
                        }
                        HorizontalDivider(color = ComposeColor.White.copy(alpha = .18f), modifier = Modifier.padding(bottom = 12.dp))
                        if (showQueue) {
                            LazyColumn(Modifier.fillMaxSize()) {
                                item {
                                    Text(
                                        "Playing next (${currentQueue.size} songs)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = ComposeColor.White,
                                        modifier = Modifier.padding(bottom = 12.dp)
                                    )
                                }
                                items(currentQueue.size) { idx ->
                                    val qItem = currentQueue[idx]
                                    val isCurrent = (idx == currentQueueIndex) || (qItem.id == track.id)
                                    Row(
                                        Modifier.fillMaxWidth()
                                            .clickable {
                                                AutoMusicService.skipToQueueItem(idx)
                                                onQueueIndex(idx)
                                            }
                                            .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (isCurrent) {
                                            Icon(Icons.Default.GraphicEq, "Playing", Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary)
                                            Spacer(Modifier.width(12.dp))
                                        } else {
                                            Text("${idx + 1}", Modifier.width(28.dp), color = ComposeColor.White.copy(alpha = .6f), style = MaterialTheme.typography.bodyMedium)
                                            Spacer(Modifier.width(8.dp))
                                        }
                                        AsyncImage(
                                            qItem.thumbnail,
                                            null,
                                            Modifier.size(48.dp).clip(RoundedCornerShape(6.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                        Column(Modifier.padding(start = 12.dp).weight(1f)) {
                                            Text(
                                                qItem.title,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                color = if (isCurrent) MaterialTheme.colorScheme.primary else ComposeColor.White,
                                                style = MaterialTheme.typography.titleSmall
                                            )
                                            Text(
                                                qItem.subtitle,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                color = ComposeColor.White.copy(alpha = .7f),
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }
                                    }
                                }
                            }
                        } else if (showComments) {
                            val musicCommentsState = rememberLazyListState()
                            val isMusicCommentsScrollingUp by rememberScrollDirection(musicCommentsState)
                            Column(Modifier.fillMaxSize()) {
                                AnimatedVisibility(
                                    visible = isMusicCommentsScrollingUp,
                                    enter = expandVertically() + fadeIn(),
                                    exit = shrinkVertically() + fadeOut(),
                                ) {
                                    CommentComposer(createCommentParams, commentsLoading, onPosted = { posted ->
                                        if (posted.id.startsWith("local-")) commentsRefresh++
                                        else comments = (listOf(posted) + comments).distinctBy { it.id }
                                    }) { params, text -> withContext(Dispatchers.IO) { YouTubeRepository.postCommentWithParams(params, text) } }
                                }
                                LazyColumn(state = musicCommentsState, modifier = Modifier.fillMaxSize()) {
                                    items(comments, key = { it.id }) { comment -> VideoCommentNode(track.id, comment) { changed ->
                                        comments = if (changed == null) comments.filterNot { it.id == comment.id }
                                        else comments.map { if (it.id == comment.id) changed else it }
                                    } }
                                    item { CommentPaginationFooter(commentsLoading, commentsContinuation, commentsError, ::loadMoreMusicComments) }
                                }
                            }
                        } else LazyColumn(state = lyricsState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 48.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (lines.isEmpty()) item {
                                Column {
                                    Text(lyricsError ?: if (lyrics == null) "Loading lyrics…" else "Lyrics unavailable", color = ComposeColor.White.copy(alpha = .7f), style = MaterialTheme.typography.bodyLarge)
                                    if (lyricsError != null) TextButton(onClick = ::retryLyrics) { Text("Retry") }
                                }
                            }
                            else items(lines.size) { index ->
                                val isActive = index == currentLine
                                val lineAlpha by androidx.compose.animation.core.animateFloatAsState(
                                    if (isActive) 1f else 0.45f,
                                    animationSpec = androidx.compose.animation.core.tween(320),
                                    label = "tablet lyric alpha",
                                )
                                val lineScale by androidx.compose.animation.core.animateFloatAsState(
                                    if (isActive) 1f else 0.88f,
                                    animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.82f, stiffness = androidx.compose.animation.core.Spring.StiffnessLow),
                                    label = "tablet lyric scale",
                                )
                                Text(
                                    lines[index].text,
                                    Modifier
                                        .fillMaxWidth()
                                        .graphicsLayer {
                                            alpha = lineAlpha
                                            scaleX = lineScale
                                            scaleY = lineScale
                                            transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                                        }
                                        .clickable(enabled = lines[index].startMs >= 0) { AutoMusicService.seekTo(lines[index].startMs) },
                                    color = ComposeColor.White,
                                    style = MaterialTheme.typography.headlineSmall,
                                )
                            }
                        }
                    }
                }
            } else {
                Crossfade(if (showComments) 3 else if (showLyrics) 2 else if (showQueue) 1 else 0, label = "music page", modifier = Modifier.weight(1f)) { page ->
                    if (page == 3) {
                        val musicCommentsState = rememberLazyListState()
                        val isMusicCommentsScrollingUp by rememberScrollDirection(musicCommentsState)
                        Column(Modifier.fillMaxSize()) {
                            Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("Comments", Modifier.weight(1f), color = ComposeColor.White, style = MaterialTheme.typography.headlineSmall)
                                IconButton(onClick = { commentsRefresh++ }, enabled = !commentsLoading) { Icon(Icons.Default.Refresh, "Refresh comments", tint = ComposeColor.White) }
                            }
                            AnimatedVisibility(
                                visible = isMusicCommentsScrollingUp,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut(),
                            ) {
                                CommentComposer(createCommentParams, commentsLoading, onPosted = { posted ->
                                    if (posted.id.startsWith("local-")) commentsRefresh++
                                    else comments = (listOf(posted) + comments).distinctBy { it.id }
                                }) { params, text ->
                                    withContext(Dispatchers.IO) { YouTubeRepository.postCommentWithParams(params, text) }
                                }
                            }
                            LazyColumn(state = musicCommentsState, modifier = Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(vertical = 12.dp)) {
                                items(comments, key = { it.id }) { comment -> VideoCommentNode(track.id, comment) { changed -> comments = if (changed == null) comments.filterNot { it.id == comment.id } else comments.map { if (it.id == comment.id) changed else it } } }
                                item { CommentPaginationFooter(commentsLoading, commentsContinuation, commentsError, ::loadMoreMusicComments) }
                            }
                        }
                    } else if (page == 2) LazyColumn(state = lyricsState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 8.dp, bottom = 100.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        if (lines.isEmpty()) item {
                            Column {
                                Text(lyricsError ?: "Loading lyrics…", color = ComposeColor.White, style = MaterialTheme.typography.headlineSmall)
                                if (lyricsError != null) TextButton(onClick = ::retryLyrics) { Text("Retry") }
                            }
                        }
                        else items(lines.size) { index ->
                            val isActive = index == currentLine
                            val lineAlpha by androidx.compose.animation.core.animateFloatAsState(
                                if (isActive) 1f else 0.45f,
                                animationSpec = androidx.compose.animation.core.tween(320),
                                label = "phone lyric alpha",
                            )
                            val lineScale by androidx.compose.animation.core.animateFloatAsState(
                                if (isActive) 1f else 0.88f,
                                animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.82f, stiffness = androidx.compose.animation.core.Spring.StiffnessLow),
                                label = "phone lyric scale",
                            )
                            Text(
                                lines[index].text,
                                Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        alpha = lineAlpha
                                        scaleX = lineScale
                                        scaleY = lineScale
                                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                                    }
                                    .clickable(enabled = lines[index].startMs >= 0) { AutoMusicService.seekTo(lines[index].startMs) },
                                color = ComposeColor.White,
                                style = MaterialTheme.typography.headlineMedium,
                            )
                        }
                    } else if (page == 1) LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp), modifier = Modifier.fillMaxSize()) {
                        item {
                            Text(
                                "Playing next (${currentQueue.size} songs)",
                                style = MaterialTheme.typography.titleMedium,
                                color = ComposeColor.White,
                                modifier = Modifier.padding(bottom = 12.dp, top = 4.dp)
                            )
                        }
                        items(currentQueue.size) { idx ->
                            val qItem = currentQueue[idx]
                            val isCurrent = (idx == currentQueueIndex) || (qItem.id == track.id)
                            Row(
                                Modifier.fillMaxWidth()
                                    .clickable {
                                        AutoMusicService.skipToQueueItem(idx)
                                        onQueueIndex(idx)
                                    }
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (isCurrent) {
                                    Icon(Icons.Default.GraphicEq, "Playing", Modifier.size(24.dp), tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(12.dp))
                                } else {
                                    Text("${idx + 1}", Modifier.width(28.dp), color = ComposeColor.White.copy(alpha = .6f), style = MaterialTheme.typography.bodyMedium)
                                    Spacer(Modifier.width(8.dp))
                                }
                                AsyncImage(
                                    qItem.thumbnail,
                                    null,
                                    Modifier.size(48.dp).clip(RoundedCornerShape(6.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Column(Modifier.padding(start = 12.dp).weight(1f)) {
                                    Text(
                                        qItem.title,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = if (isCurrent) MaterialTheme.colorScheme.primary else ComposeColor.White,
                                        style = MaterialTheme.typography.titleSmall
                                    )
                                    Text(
                                        qItem.subtitle,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        color = ComposeColor.White.copy(alpha = .7f),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    } else Column(
                        Modifier.fillMaxSize().padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Box(Modifier.sizeIn(maxWidth = 320.dp, maxHeight = 320.dp).aspectRatio(1f).clip(RoundedCornerShape(20.dp))) {
                            AsyncImage(track.thumbnail, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                            if (musicLoadMessage != null) MusicPlaybackLoadingStatus(musicLoadMessage, Modifier.align(Alignment.TopCenter).padding(top = 18.dp))
                        }
                        Spacer(Modifier.height(22.dp))
                        CenteredMusicTitle(
                            track.title,
                            MaterialTheme.typography.headlineSmall,
                            modifier = if (track.channel && onChannelClick != null) Modifier.clickable { onChannelClick(track.url.ifBlank { track.id }) } else Modifier
                        )
                        Text(
                            track.subtitle,
                            modifier = if (onChannelClick != null && (track.channelUrl.isNotBlank() || track.subtitle.isNotBlank())) Modifier.clickable {
                                val target = track.channelUrl.ifBlank { track.id.takeIf { track.channel } }.orEmpty().ifBlank { track.subtitle }
                                onChannelClick(target)
                            } else Modifier,
                            color = ComposeColor.White.copy(alpha = .72f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center,
                        )
                        MusicSeekProgressBar(duration)
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            IconButton(onClick = { AutoMusicService.previous() }, enabled = hasPrev, modifier = Modifier.size(54.dp)) {
                                Icon(Icons.Default.SkipPrevious, "Previous", Modifier.size(36.dp), tint = if (hasPrev) ComposeColor.White else ComposeColor.White.copy(alpha = .35f))
                            }
                            IconButton(onClick = { AutoMusicService.toggle() }, Modifier.size(82.dp)) {
                                Icon(if (playing) Icons.Default.PauseCircle else Icons.Default.PlayCircle, "Play or pause", Modifier.fillMaxSize(), tint = ComposeColor.White)
                            }
                            IconButton(onClick = { AutoMusicService.next() }, enabled = hasNext, modifier = Modifier.size(54.dp)) {
                                Icon(Icons.Default.SkipNext, "Next", Modifier.size(36.dp), tint = if (hasNext) ComposeColor.White else ComposeColor.White.copy(alpha = .35f))
                            }
                        }
                    }
                }
                NavigationBar(containerColor = ComposeColor.Black.copy(alpha = .38f)) {
                    val musicNavigationColors = NavigationBarItemDefaults.colors(
                        selectedIconColor = ComposeColor.White,
                        selectedTextColor = ComposeColor.White,
                        indicatorColor = ComposeColor.White.copy(alpha = .18f),
                        unselectedIconColor = ComposeColor.White.copy(alpha = .68f),
                        unselectedTextColor = ComposeColor.White.copy(alpha = .68f),
                    )
                    NavigationBarItem(!showQueue && !showLyrics && !showComments, { showQueue = false; showLyrics = false; showComments = false }, { Icon(Icons.Default.GraphicEq, null) }, label = { Text("Player") }, colors = musicNavigationColors)
                    NavigationBarItem(showQueue, { showQueue = true; showLyrics = false; showComments = false }, { Icon(Icons.Default.QueueMusic, null) }, label = { Text("Queue") }, colors = musicNavigationColors)
                    NavigationBarItem(showLyrics, { if (lyricsError != null) retryLyrics(); showLyrics = true; showQueue = false; showComments = false }, { Icon(Icons.Default.Lyrics, null) }, label = { Text("Lyrics") }, colors = musicNavigationColors)
                    NavigationBarItem(showComments, { showQueue = false; showLyrics = false; showComments = true }, { Icon(Icons.Default.Comment, null) }, label = { Text("Comments") }, colors = musicNavigationColors)
                }
            }
        }
    }
    if (showSavePlaylist) SaveVideoToPlaylistDialog(track.id) { showSavePlaylist = false }
    if (showSettings) AlertDialog(
        onDismissRequest = { showSettings = false },
        confirmButton = { TextButton(onClick = { showSettings = false }) { Text("Done") } },
        title = { Text("Playback settings") },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState())) {
                Text("Audio track", style = MaterialTheme.typography.titleMedium)
                if (audioTracks.isEmpty()) {
                    Text("Audio tracks are still loading.", Modifier.padding(vertical = 16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else audioTracks.forEach { audio ->
                    val selected = selectedAudioTrack?.let { current ->
                        when {
                            current.audioTrackId.isNotBlank() && audio.audioTrackId.isNotBlank() -> current.audioTrackId == audio.audioTrackId && current.codec.substringBefore('.').equals(audio.codec.substringBefore('.'), true)
                            current.visionOsFormat != null && audio.visionOsFormat != null -> current.visionOsFormat.itag == audio.visionOsFormat.itag
                            current.sabrFormat != null && audio.sabrFormat != null -> current.sabrFormat.itag == audio.sabrFormat.itag
                            else -> current.url == audio.url && current.codec.equals(audio.codec, true) && current.bitrate == audio.bitrate
                        }
                    } == true
                    val label = audio.audioTrackName.ifBlank { if (audio.originalAudio) "Original audio" else "Default audio" }
                    val bitrate = if (audio.bitrate > 0) "${audio.bitrate / 1000} kbps" else "Unknown bitrate"
                    ListItem(
                        headlineContent = { Text(label) },
                        supportingContent = { Text("${audio.codec.uppercase()} • $bitrate") },
                        leadingContent = { RadioButton(selected = selected, onClick = null) },
                        modifier = Modifier.clickable { AutoMusicService.selectAudioTrack(audio) },
                    )
                }
            }
        },
    )
}

@Composable
private fun MusicPlaybackLoadingStatus(message: String, modifier: Modifier = Modifier) {
    Row(
        modifier.background(ComposeColor.Black, CircleShape)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = ComposeColor.White,
            strokeWidth = 2.dp,
        )
        Spacer(Modifier.width(9.dp))
        Text(message, color = ComposeColor.White, style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}

@Composable
private fun PlaybackLoadingStatus(message: String, modifier: Modifier = Modifier) {
    Text(
        message,
        modifier.background(ComposeColor.Black, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        color = ComposeColor.White,
        style = MaterialTheme.typography.labelMedium,
    )
}

// Upcoming renderer text follows the account locale and may contain unresolved YouTube
// placeholders. Keep the app UI deterministic and English instead of displaying it verbatim.
private fun safeUpcomingLabel(): String = "UPCOMING"

@Composable
private fun PremiereCountdownOverlay(
    videoId: String,
    details: VideoDetails?,
    hasStartedPlayback: Boolean = false,
    modifier: Modifier = Modifier,
) {
    if (hasStartedPlayback || details?.isUpcoming != true || details.isLive || details.scheduledStartTimeMs <= 0L) return
    val remainingMs by produceState(
        initialValue = (details.scheduledStartTimeMs - System.currentTimeMillis()).coerceAtLeast(0L),
        key1 = details.scheduledStartTimeMs,
    ) {
        while (true) {
            value = (details.scheduledStartTimeMs - System.currentTimeMillis()).coerceAtLeast(0L)
            delay(1_000L)
        }
    }
    val totalSeconds = remainingMs / 1_000L
    val days = totalSeconds / 86_400L
    val hours = totalSeconds % 86_400L / 3_600L
    val minutes = totalSeconds % 3_600L / 60L
    val seconds = totalSeconds % 60L
    val remaining = when {
        totalSeconds <= 0L -> "Starting soon"
        days > 0L -> "${days}d ${hours}h ${minutes}m"
        hours > 0L -> "${hours}h ${minutes}m ${seconds}s"
        else -> "${minutes}m ${seconds}s"
    }
    val exactTime = remember(details.scheduledStartTimeMs) {
        SimpleDateFormat("EEE, MMM d, yyyy 'at' h:mm a", Locale.ENGLISH)
            .format(Date(details.scheduledStartTimeMs))
    }
    Box(modifier.background(ComposeColor.Black).pointerInput(Unit) { detectTapGestures { } }) {
        var thumbUrl by remember(videoId) { mutableStateOf("https://i.ytimg.com/vi/$videoId/maxresdefault.jpg") }
        AsyncImage(
            model = thumbUrl,
            contentDescription = null,
            modifier = Modifier.matchParentSize(),
            contentScale = ContentScale.Crop,
            onError = {
                val fallback = "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
                if (thumbUrl != fallback) thumbUrl = fallback
            },
        )
        Column(
            Modifier.align(Alignment.BottomStart).fillMaxWidth()
                .background(ComposeColor.Black.copy(alpha = .64f))
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(
                if (totalSeconds <= 0L) "Starting soon" else "Live in $remaining",
                color = ComposeColor.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(exactTime, color = ComposeColor.White.copy(alpha = .86f), style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun AutoplayCountdownOverlay(next: FeedItem, seconds: Int, onCancel: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier.background(ComposeColor.Black.copy(alpha = .88f))) {
        LinearProgressIndicator(
            progress = { ((5 - seconds).coerceIn(0, 5) / 5f) },
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
            color = ComposeColor.White,
            trackColor = ComposeColor.White.copy(alpha = .25f),
        )
        Row(
            Modifier.align(Alignment.Center).fillMaxWidth().padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            if (next.thumbnail.isNotBlank()) {
                AsyncImage(
                    next.thumbnail,
                    null,
                    Modifier.width(128.dp).aspectRatio(16f / 9f),
                    contentScale = ContentScale.Crop,
                )
                Spacer(Modifier.width(16.dp))
            }
            Column(Modifier.weight(1f, fill = false).widthIn(max = 360.dp)) {
                Text("Up next in $seconds", color = ComposeColor.White, style = MaterialTheme.typography.titleMedium)
                Text(next.title, color = ComposeColor.White, style = MaterialTheme.typography.titleLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (next.subtitle.isNotBlank()) Text(next.subtitle, color = ComposeColor.White.copy(alpha = .72f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                TextButton(onClick = onCancel, contentPadding = PaddingValues(horizontal = 0.dp)) { Text("Cancel autoplay", color = ComposeColor.White) }
            }
        }
    }
}

@Composable
private fun MusicPlayerLegacy(activity: MainActivity, track: FeedItem, onPlayer: (ExoPlayer) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    var error by remember { mutableStateOf<String?>(null) }
    var lyrics by remember(track.id) { mutableStateOf<List<LyricLine>?>(null) }
    var lyricsRequest by remember(track.id) { mutableIntStateOf(0) }
    var showLyrics by remember { mutableStateOf(false) }
    var position by remember { mutableLongStateOf(0L) }
    var bufferedPosition by remember { mutableLongStateOf(0L) }
    var mediaLoaded by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    val player = remember { PlayerFactory.musicPlayer(context).also(onPlayer) }
    val mediaSession = remember { MediaSessionCompat(context, "MaterialYT Player") }
    val lyricsState = key(track.id) { rememberLazyListState() }
    BackHandler { onBack() }
    DisposableEffect(Unit) {
        context.stopService(Intent(context, AutoMusicService::class.java))
        activity.immersive(true)
        mediaSession.setCallback(object : MediaSessionCompat.Callback() {
            override fun onPlay() = player.play()
            override fun onPause() = player.pause()
            override fun onStop() = player.stop()
            override fun onSeekTo(pos: Long) = player.seekTo(pos)
        })
        mediaSession.setMetadata(MediaMetadataCompat.Builder()
            .putString(MediaMetadataCompat.METADATA_KEY_MEDIA_ID, track.id)
            .putString(MediaMetadataCompat.METADATA_KEY_TITLE, track.title)
            .putString(MediaMetadataCompat.METADATA_KEY_ARTIST, track.subtitle)
            .putString(MediaMetadataCompat.METADATA_KEY_ALBUM_ART_URI, track.thumbnail).build())
        mediaSession.isActive = true
        activity.showMusicNotification(mediaSession, track, false)
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(value: Boolean) { isPlaying = value; activity.showMusicNotification(mediaSession, track, value); mediaSession.setPlaybackState(PlaybackStateCompat.Builder()
                .setActions(PlaybackStateCompat.ACTION_PLAY or PlaybackStateCompat.ACTION_PAUSE or PlaybackStateCompat.ACTION_SEEK_TO or PlaybackStateCompat.ACTION_STOP)
                .setState(if (value) PlaybackStateCompat.STATE_PLAYING else PlaybackStateCompat.STATE_PAUSED, player.currentPosition.coerceAtLeast(0L), if (value) 1f else 0f).build()) }
            override fun onPlayerError(cause: PlaybackException) { Log.e("MaterialYT", "music player ${cause.errorCodeName}", cause); error = "${cause.errorCodeName}: ${cause.cause?.message ?: cause.localizedMessage}" }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener); activity.stopMusicNotification(); mediaSession.isActive = false; mediaSession.release(); activity.immersive(false); activity.unregisterCurrentPlayer(player); player.release() }
    }
    LaunchedEffect(track.id) {
        val audioStreams = runCatching { withContext(Dispatchers.IO) { YouTubeRepository.playerStreams(track.id, music = true) } }
            .getOrNull()?.filter { it.audio }.orEmpty()
        val audio = audioStreams.maxByOrNull { it.bitrate }
        if (audio != null) {
            val source = ProgressiveMediaSource.Factory(DefaultHttpDataSource.Factory().setDefaultRequestProperties(YouTubeRepository.mediaHeaders(audio.url)))
                .createMediaSource(MediaItem.fromUri(audio.url))
            player.setMediaSource(source); player.prepare(); player.playWhenReady = true; mediaLoaded = true
        } else if (error == null) error = "No playable audio stream was found"
    }
    LaunchedEffect(Unit) { while (true) { position = player.currentPosition.coerceAtLeast(0L); bufferedPosition = player.bufferedPosition.coerceAtLeast(position); mediaSession.setPlaybackState(PlaybackStateCompat.Builder()
        .setActions(PlaybackStateCompat.ACTION_PLAY or PlaybackStateCompat.ACTION_PAUSE or PlaybackStateCompat.ACTION_SEEK_TO or PlaybackStateCompat.ACTION_STOP)
        .setState(if (player.isPlaying) PlaybackStateCompat.STATE_PLAYING else PlaybackStateCompat.STATE_PAUSED, position, if (player.isPlaying) 1f else 0f).build()); delay(500) } }
    LaunchedEffect(track.id) {
        var lastReported = 0L
        while (true) {
            delay(10_000)
            val current = player.currentPosition.coerceAtLeast(0L)
            if (player.isPlaying && current > lastReported) {
                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.reportPlayback(track.id, lastReported, current) } }
                lastReported = current
            } else if (current < lastReported) lastReported = current
        }
    }
    var lyricsError by remember(track.id) { mutableStateOf<String?>(null) }
    fun retryLyrics() { lyrics = null; lyricsError = null; lyricsRequest++ }
    if (showLyrics && lyrics == null && lyricsError == null) LaunchedEffect(track.id, lyricsRequest) { runCatching { withContext(Dispatchers.IO) { YouTubeRepository.lyrics(track.id) } }.onSuccess { lyrics = it }.onFailure { if (it !is kotlinx.coroutines.CancellationException) lyricsError = it.message ?: "Lyrics unavailable" } }
    val lines = lyrics.orEmpty()
    val hasRealTiming = lines.any { it.startMs >= 0 }
    val currentLine = if (lines.isEmpty()) 0 else if (hasRealTiming) lines.indexOfLast { it.startMs in 0..position }.coerceAtLeast(0)
        else if (player.duration > 0) ((position.toDouble() / player.duration) * lines.size).toInt().coerceIn(lines.indices) else 0
    LaunchedEffect(currentLine, showLyrics, lines.size) {
        if (showLyrics && lines.isNotEmpty()) {
            val offset = -((lyricsState.layoutInfo.viewportSize.height * 0.25f).toInt()).coerceIn(0, 240)
            lyricsState.animateScrollToItem(currentLine, offset)
        }
    }
    Box(Modifier.fillMaxSize()) {
        AsyncImage(track.thumbnail, null, Modifier.matchParentSize().blur(42.dp), contentScale = ContentScale.Crop)
        Box(Modifier.matchParentSize().background(ComposeColor.Black.copy(alpha = .62f)))
        Column(Modifier.fillMaxSize()) {
            Row(Modifier.fillMaxWidth().displayCutoutPadding().statusBarsPadding().padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.Default.Close, "Close player", tint = ComposeColor.White) }
                Spacer(Modifier.weight(1f))
            }
            Crossfade(showLyrics, label = "player page", modifier = Modifier.weight(1f)) { lyricsPage ->
                if (lyricsPage) {
                    LazyColumn(state = lyricsState, modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(start = 22.dp, end = 22.dp, top = 8.dp, bottom = 100.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        if (lines.isEmpty()) item { Column { Text(lyricsError ?: "Loading lyrics…", color = ComposeColor.White, style = MaterialTheme.typography.headlineSmall); if (lyricsError != null) TextButton(onClick = ::retryLyrics) { Text("Retry") } } }
                        else items(lines.size) { index ->
                            val isActive = index == currentLine
                            val lineAlpha by androidx.compose.animation.core.animateFloatAsState(
                                if (isActive) 1f else 0.45f,
                                animationSpec = androidx.compose.animation.core.tween(320),
                                label = "mini lyric alpha",
                            )
                            val lineScale by androidx.compose.animation.core.animateFloatAsState(
                                if (isActive) 1f else 0.88f,
                                animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.82f, stiffness = androidx.compose.animation.core.Spring.StiffnessLow),
                                label = "mini lyric scale",
                            )
                            Text(
                                lines[index].text,
                                Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        alpha = lineAlpha
                                        scaleX = lineScale
                                        scaleY = lineScale
                                        transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                                    }
                                    .clickable(enabled = lines[index].startMs >= 0) { player.seekTo(lines[index].startMs) },
                                color = ComposeColor.White,
                                style = MaterialTheme.typography.headlineMedium,
                            )
                        }
                    }
                } else {
                    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        AsyncImage(track.thumbnail, null, Modifier.fillMaxWidth().aspectRatio(track.thumbnailWidth.toFloat() / track.thumbnailHeight.coerceAtLeast(1)).clip(RoundedCornerShape(20.dp)), contentScale = ContentScale.Crop)
                        Spacer(Modifier.height(24.dp)); Text(track.title, Modifier.fillMaxWidth().autoMarquee(), color = ComposeColor.White, style = MaterialTheme.typography.headlineSmall, maxLines = 1, softWrap = false); Text(track.subtitle, color = ComposeColor.White.copy(alpha = .72f), style = MaterialTheme.typography.bodyLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        AnimatedVisibility(error != null, enter = fadeIn(), exit = fadeOut()) { Text(error.orEmpty(), color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(12.dp)) }
                        val duration = player.duration.takeIf { it > 0 } ?: 0L
                        Box(Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
                            Canvas(Modifier.fillMaxWidth().height(4.dp)) {
                                val total = duration.coerceAtLeast(1L).toFloat()
                                drawLine(ComposeColor.White.copy(alpha = .18f), androidx.compose.ui.geometry.Offset(0f, center.y), androidx.compose.ui.geometry.Offset(size.width, center.y), strokeWidth = size.height)
                                drawLine(ComposeColor.White.copy(alpha = .48f), androidx.compose.ui.geometry.Offset(0f, center.y), androidx.compose.ui.geometry.Offset(size.width * (bufferedPosition / total).coerceIn(0f, 1f), center.y), strokeWidth = size.height)
                            }
                            Slider(value = position.coerceAtMost(duration).toFloat(), onValueChange = { player.seekTo(it.toLong()) }, valueRange = 0f..duration.coerceAtLeast(1L).toFloat(), colors = SliderDefaults.colors(inactiveTrackColor = ComposeColor.Transparent))
                        }
                        Row(Modifier.fillMaxWidth()) { Text(formatTime(position), color = ComposeColor.White.copy(alpha = .75f), style = MaterialTheme.typography.labelSmall); Spacer(Modifier.weight(1f)); Text("Buffered ${formatTime(bufferedPosition)} • ${formatTime(duration)}", color = ComposeColor.White.copy(alpha = .75f), style = MaterialTheme.typography.labelSmall) }
                        IconButton(onClick = { if (isPlaying) player.pause() else player.play() }, Modifier.size(82.dp)) {
                            Icon(if (isPlaying) Icons.Default.PauseCircle else Icons.Default.PlayCircle, "Play or pause", Modifier.fillMaxSize(), tint = ComposeColor.White)
                        }
                    }
                }
            }
            NavigationBar(containerColor = ComposeColor.Black.copy(alpha = .38f)) { NavigationBarItem(!showLyrics, { showLyrics = false }, { Icon(Icons.Default.GraphicEq, null) }, label = { Text("Player") }); NavigationBarItem(showLyrics, { if (lyricsError != null) retryLyrics(); showLyrics = true }, { Icon(Icons.Default.Lyrics, null) }, label = { Text("Lyrics") }) }
        }
    }
}

private fun formatCount(count: Long): String = when {
    count < 0L -> ""
    count < 1_000L -> count.toString()
    count < 1_000_000L -> {
        val k = count / 1_000.0
        if (count % 1_000L == 0L || k >= 100.0) {
            "${count / 1_000L}K"
        } else {
            val formatted = String.format(java.util.Locale.US, "%.1f", k)
            if (formatted.endsWith(".0")) "${count / 1_000L}K" else "${formatted}K"
        }
    }
    count < 1_000_000_000L -> {
        val m = count / 1_000_000.0
        if (count % 1_000_000L == 0L || m >= 100.0) {
            "${count / 1_000_000L}M"
        } else {
            val formatted = String.format(java.util.Locale.US, "%.1f", m)
            if (formatted.endsWith(".0")) "${count / 1_000_000L}M" else "${formatted}M"
        }
    }
    else -> {
        val b = count / 1_000_000_000.0
        val formatted = String.format(java.util.Locale.US, "%.1f", b)
        if (formatted.endsWith(".0")) "${count / 1_000_000_000L}B" else "${formatted}B"
    }
}

private fun videoAudienceText(details: VideoDetails?): String = when {
    details == null -> ""
    details.isLive && details.concurrentViewers >= 0L -> "${formatCount(details.concurrentViewers)} watching now"
    else -> "${formatCount(details.viewCount)} views"
}

private fun videoAudienceCount(details: VideoDetails?): Long =
    if (details?.isLive == true && details.concurrentViewers >= 0L) details.concurrentViewers else details?.viewCount ?: -1L

private fun videoAudienceLabel(details: VideoDetails?): String =
    if (details?.isLive == true && details.concurrentViewers >= 0L) "Watching now" else "Views"

private fun cleanChannelDisplayName(value: String?): String? {
    val raw = value?.trim()?.takeIf { it.isNotBlank() } ?: return null
    val clean = if ('•' in raw && !raw.startsWith("@")) raw.substringBefore('•').trim() else raw
    val lower = clean.lowercase()
    if (clean.isBlank() || lower == "unknown channel") return null
    if ((clean.startsWith("@") && '•' in clean) || " subscriber" in lower || " subscribers" in lower) return null
    if (Regex("^(?:[\\d.,]+\\s*[KMBkmb]?|no)\\s+(?:views?|visualiza[çc][õo]es?)$", RegexOption.IGNORE_CASE).matches(clean)) return null
    return clean
}

private fun displayChannelName(vararg candidates: String?): String =
    candidates.firstNotNullOfOrNull(::cleanChannelDisplayName) ?: "Loading channel…"

private fun displayShortTitle(metadataTitle: String?, fallback: String): String {
    val candidate = metadataTitle?.trim().orEmpty()
    val actionLabel = candidate.lowercase() in setOf("add to queue", "save to playlist", "watch later", "share", "more actions", "play next")
    return candidate.takeIf { it.isNotBlank() && !actionLabel } ?: fallback
}

@Composable
private fun VerifiedChannelName(
    name: String,
    verified: Boolean,
    style: TextStyle = MaterialTheme.typography.bodySmall,
    color: ComposeColor = MaterialTheme.colorScheme.onSurfaceVariant,
    modifier: Modifier = Modifier,
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(name, Modifier.weight(1f, fill = false), style = style, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
        if (verified) {
            Spacer(Modifier.width(4.dp))
            Icon(Icons.Default.Verified, "Verified channel", Modifier.size(15.dp), tint = color)
        }
    }
}

private val PUBLISHED_DATE_PATTERNS = listOf(
    "MMM d, yyyy",
    "MMMM d, yyyy",
    "d MMM yyyy",
    "d MMMM yyyy",
    "MMM dd, yyyy",
    "MMMM dd, yyyy",
    "dd MMM yyyy",
    "dd MMMM yyyy",
    "yyyy-MM-dd",
)

private val TARGET_PUBLISHED_DATE_FORMATTER =
    java.time.format.DateTimeFormatter.ofPattern("MMMM d, yyyy", java.util.Locale.ENGLISH)

private fun displayPublishedDate(value: String?): String? {
    val clean = value?.trim()?.takeIf { it.isNotBlank() } ?: return null
    // Relative NEXT labels are transient and localized. Hide them until the canonical
    // player microformat date arrives so the UI never changes from "20 hours ago" (or
    // "Started streaming ... ago") to a fixed calendar date in front of the user.
    if (Regex("(?i)\\b(?:ago|minute(?:s)?|hour(?:s)?|day(?:s)?|week(?:s)?|month(?:s)?)\\b").containsMatchIn(clean) &&
        !Regex("\\d{4}-\\d{2}-\\d{2}").containsMatchIn(clean)) return null
    if (Regex("(?i)(?:started\\s+streaming|transmiss[aã]o\\s+iniciada|h[aá]\\s+\\d+)").containsMatchIn(clean)) return null
    val isoDate = Regex("\\d{4}-\\d{2}-\\d{2}").find(clean)?.value
    if (isoDate != null) {
        val formatted = runCatching {
            java.time.LocalDate.parse(isoDate).format(TARGET_PUBLISHED_DATE_FORMATTER)
        }.getOrNull()
        if (formatted != null) return formatted
    }
    val stripped = clean.replace(Regex("(?i)^(?:premiered|published|streamed(?:\\s+live)?|uploaded)(?:\\s+on)?\\s*:?\\s*"), "").trim()
    for (pattern in PUBLISHED_DATE_PATTERNS) {
        val parsed = runCatching {
            val formatter = java.time.format.DateTimeFormatter.ofPattern(pattern, java.util.Locale.ENGLISH)
            java.time.LocalDate.parse(stripped, formatter).format(TARGET_PUBLISHED_DATE_FORMATTER)
        }.getOrNull()
        if (parsed != null) return parsed
    }
    return stripped.ifBlank { clean }
}

private fun adjustCountText(text: String, delta: Int): String {
    if (delta == 0) return text
    val match = Regex("^([0-9]{1,3}(?:,[0-9]{3})*|[0-9]+)(\\s+.*)?$").matchEntire(text.trim()) ?: return text
    val numberPart = match.groupValues[1]
    val suffixPart = match.groupValues[2]
    val count = numberPart.replace(",", "").toLongOrNull() ?: return text
    val formatted = java.text.NumberFormat.getIntegerInstance(java.util.Locale.US).format((count + delta).coerceAtLeast(0L))
    return formatted + suffixPart
}

private fun optimisticLikeText(text: String, previous: VideoRating, next: VideoRating): String {
    val delta = (if (next == VideoRating.LIKE) 1 else 0) - (if (previous == VideoRating.LIKE) 1 else 0)
    return adjustCountText(text, delta)
}

private fun optimisticSubscriberText(text: String, subscribed: Boolean): String =
    adjustCountText(text, if (subscribed) 1 else -1)

private fun descriptionText(raw: String): String {
    if (!Regex("<[/!a-zA-Z][^>]*>").containsMatchIn(raw)) return raw
    return if (Build.VERSION.SDK_INT >= 24) Html.fromHtml(raw, Html.FROM_HTML_MODE_LEGACY).toString()
    else @Suppress("DEPRECATION") Html.fromHtml(raw).toString()
}

private fun descriptionLinks(text: String, explicit: List<DescriptionLinkTarget>): List<DescriptionLinkTarget> {
    val links = explicit.filter { it.start >= 0 && it.end > it.start && it.end <= text.length }.toMutableList()
    fun overlaps(start: Int, end: Int) = links.any { start < it.end && end > it.start }

    Regex("(?i)(?:https?://|www\\.)[^\\s<>]+|(?<![\\p{L}\\p{N}_])/\\s?@[\\p{L}\\p{N}._-]+|(?<![@\\p{L}\\p{N}._-])(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,62}[A-Za-z0-9])?\\.)+[A-Za-z]{2,}(?:/[^\\s<>]*)?")
        .findAll(text).forEach { match ->
            if (overlaps(match.range.first, match.range.last + 1)) return@forEach
            val visible = match.value.trimEnd('.', ',', ';', '!', '?', ')', ']')
            if (visible.isEmpty()) return@forEach
            val end = match.range.first + visible.length
            val compact = visible.replace(Regex("^/\\s?@"), "/@")
            val target = when {
                compact.startsWith("/@") -> "https://www.youtube.com$compact"
                compact.startsWith("www.", true) -> "https://$compact"
                !compact.contains("://") -> "https://$compact"
                else -> compact
            }
            links += DescriptionLinkTarget(match.range.first, end, target)
        }

    Regex("(?<![\\d:])(?:(\\d{1,2}):)?([0-5]?\\d):([0-5]\\d)(?![\\d:])")
        .findAll(text).forEach { match ->
            if (overlaps(match.range.first, match.range.last + 1)) return@forEach
            val hours = match.groupValues[1].toLongOrNull() ?: 0L
            val minutes = match.groupValues[2].toLongOrNull() ?: return@forEach
            val seconds = match.groupValues[3].toLongOrNull() ?: return@forEach
            links += DescriptionLinkTarget(match.range.first, match.range.last + 1,
                "seek:${hours * 3600L + minutes * 60L + seconds}")
        }
    return links.sortedBy(DescriptionLinkTarget::start)
}

@Composable
private fun InteractiveDescription(text: String, explicitLinks: List<DescriptionLinkTarget>, onSeek: (Long) -> Unit, onOpenUrl: (String) -> Unit) {
    val linkColor = MaterialTheme.colorScheme.primary
    val openChannel = LocalOpenChannel.current
    val annotated = remember(text, explicitLinks, linkColor) {
        buildAnnotatedString {
            append(text)
            val baseLinks = descriptionLinks(text, explicitLinks)
            baseLinks.forEach { link ->
                addStyle(SpanStyle(color = linkColor, textDecoration = TextDecoration.Underline), link.start, link.end)
                addStringAnnotation("descriptionLink", link.target, link.start, link.end)
            }
            val mentionRegex = Regex("(?<![\\p{L}\\p{N}._-])@([\\p{L}\\p{N}._-]+)")
            for (m in mentionRegex.findAll(text)) {
                val start = m.range.first
                val end = m.range.last + 1
                if (baseLinks.any { it.start < end && it.end > start }) continue
                val handle = m.groupValues[1].trimEnd('.')
                val mentionEnd = start + 1 + handle.length
                addStyle(SpanStyle(color = linkColor, fontWeight = FontWeight.Medium), start, mentionEnd)
                addStringAnnotation("descriptionMention", "https://www.youtube.com/@$handle", start, mentionEnd)
            }
        }
    }
    @Suppress("DEPRECATION")
    ClickableText(
        text = annotated,
        style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
        onClick = { offset ->
            annotated.getStringAnnotations("descriptionMention", offset, offset).firstOrNull()?.item?.let { chUrl ->
                if (openChannel != null) openChannel(chUrl) else onOpenUrl(chUrl)
                return@ClickableText
            }
            annotated.getStringAnnotations("descriptionLink", offset, offset).firstOrNull()?.item?.let { target ->
                target.removePrefix("seek:").toLongOrNull()?.let(onSeek) ?: onOpenUrl(target)
            }
        },
    )
}

@Composable
private fun ChannelRow(item: FeedItem, click: () -> Unit) {
    val avatar = item.channelThumbnail.ifBlank { item.thumbnail }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = click)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (avatar.isNotBlank()) {
            AsyncImage(
                model = avatar,
                contentDescription = null,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                contentScale = ContentScale.Crop
            )
        } else {
            Surface(
                modifier = Modifier.size(72.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.padding(16.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            VerifiedChannelName(
                item.title,
                item.channelVerified,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (item.subtitle.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = item.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(Modifier.width(8.dp))
        FilledTonalButton(
            onClick = click,
            shape = CircleShape,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
        ) {
            Text("Channel", style = MaterialTheme.typography.labelMedium)
        }
    }
}

internal suspend fun enrichItemsProgressively(
    items: List<FeedItem>,
    chunkSize: Int = 8,
    onUpdate: (List<FeedItem>) -> Unit,
) {
    if (items.isEmpty()) return
    val current = items.toMutableList()
    var start = 0
    while (start < current.size) {
        val end = minOf(start + chunkSize, current.size)
        val resolved = originalMetadataItems(current.subList(start, end).toList())
        for (i in resolved.indices) current[start + i] = resolved[i]
        onUpdate(current.toList())
        start = end
    }
}

internal suspend fun originalMetadataItems(items: List<FeedItem>): List<FeedItem> = coroutineScope {
    val requests = Semaphore(4)
    items.map { item ->
        async(Dispatchers.IO) {
            if (item.channel) return@async item
            if (item.playlist) {
                if (item.id.startsWith("RD") || item.channelThumbnail.isNotBlank() || item.channelUrl.isBlank()) return@async item
                return@async requests.withPermit {
                    val owner = runCatching { YouTubeRepository.channelPage(item.channelUrl) }.getOrNull()
                    item.copy(channelThumbnail = owner?.avatar.orEmpty())
                }
            }
            if (item.short && (item.channelUrl.isBlank() || cleanChannelDisplayName(item.subtitle) == null)) {
                return@async requests.withPermit {
                    val canonical = runCatching { YouTubeRepository.canonicalVideoMetadata(item.id) }.getOrNull()
                    val details = YouTubeRepository.videoDetails(item.id)
                    val author = canonical?.author?.trim().orEmpty().ifBlank { details?.author?.trim().orEmpty() }
                    if (author.isNotBlank()) {
                        item.copy(
                            subtitle = author,
                            channelVerified = item.channelVerified || details?.authorVerified == true,
                            channelUrl = item.channelUrl.ifBlank { details?.authorUrl.orEmpty() }.ifBlank { "https://www.youtube.com/shorts/${item.id}" },
                            channelThumbnail = item.channelThumbnail.ifBlank { details?.authorAvatar.orEmpty() },
                        )
                    } else {
                        item
                    }
                }
            }
            return@async item
        }
    }.awaitAll()
}

@Composable
private fun HighResPlaylistCover(
    url: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val hdUrl = remember(url) { YouTubeRepository.highResolutionPlaylistArtwork(url) }
    var modelUrl by remember(url) { mutableStateOf(hdUrl) }
    AsyncImage(
        model = modelUrl,
        contentDescription = null,
        modifier = modifier,
        contentScale = contentScale,
        onError = {
            modelUrl = when {
                modelUrl.contains("/maxresdefault.jpg") -> modelUrl.replace("/maxresdefault.jpg", "/hq720.jpg")
                modelUrl.contains("/hq720.jpg") -> modelUrl.replace("/hq720.jpg", "/sddefault.jpg")
                modelUrl.contains("/sddefault.jpg") -> modelUrl.replace("/sddefault.jpg", "/hqdefault.jpg")
                modelUrl != url -> url
                else -> modelUrl
            }
        },
    )
}

@Composable
private fun VideoThumbImage(
    item: FeedItem,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val hdUrl = remember(item.id, item.channel, item.playlist, item.musicVideo, item.thumbnail) {
        when {
            !item.channel && !item.playlist && !item.musicVideo && item.id.length == 11 ->
                "https://i.ytimg.com/vi/${item.id}/maxresdefault.jpg"
            item.playlist && item.thumbnail.isNotBlank() ->
                YouTubeRepository.highResolutionPlaylistArtwork(item.thumbnail)
            else -> item.thumbnail
        }
    }
    var modelUrl by remember(item.id, item.thumbnail) { mutableStateOf(hdUrl) }
    AsyncImage(
        model = modelUrl,
        contentDescription = null,
        modifier = modifier,
        contentScale = contentScale,
        onError = {
            modelUrl = when {
                modelUrl.endsWith("/maxresdefault.jpg") -> modelUrl.replace("/maxresdefault.jpg", "/hq720.jpg")
                modelUrl.endsWith("/hq720.jpg") -> modelUrl.replace("/hq720.jpg", "/sddefault.jpg")
                modelUrl.endsWith("/sddefault.jpg") -> modelUrl.replace("/sddefault.jpg", "/hqdefault.jpg")
                modelUrl != item.thumbnail && item.thumbnail.isNotBlank() -> item.thumbnail
                else -> modelUrl
            }
        },
    )
}

@Composable
private fun FeedRow(
    item: FeedItem,
    onChannelClick: (() -> Unit)? = null,
    removing: Boolean = false,
    onRemoveItem: (() -> Unit)? = null,
    onPostUpdated: ((CommunityPost) -> Unit)? = null,
    onOpenVideo: ((FeedItem) -> Unit)? = null,
    showChannelInfo: Boolean = true,
    click: () -> Unit,
) {
    var dismissedLocally by remember(item.id) { mutableStateOf(false) }
    if (dismissedLocally) return
    var savePlaylistVideoId by remember(item.id) { mutableStateOf<String?>(null) }
    var reportTarget by remember(item.id) { mutableStateOf<Triple<String, String, String>?>(null) }
    savePlaylistVideoId?.let { vid -> SaveVideoToPlaylistDialog(vid) { savePlaylistVideoId = null } }
    reportTarget?.let { (params, flowType, cid) ->
        ReportContentDialog(params, flowType, cid, onDismiss = { reportTarget = null }) {
            dismissedLocally = true
        }
    }
    item.communityPost?.let { post ->
        val scope = rememberCoroutineScope()
        val context = LocalContext.current
        ElevatedCard(
            onClick = click,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    val avatarMod = Modifier.size(38.dp).clip(CircleShape).then(
                        if (onChannelClick != null) Modifier.clickable(onClick = onChannelClick) else Modifier
                    )
                    if (item.channelThumbnail.isNotBlank()) AsyncImage(item.channelThumbnail, "Open channel", avatarMod, contentScale = ContentScale.Crop)
                    else Surface(avatarMod, CircleShape, color = MaterialTheme.colorScheme.primaryContainer) { Icon(Icons.Default.Person, null, Modifier.padding(8.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer) }
                    Column(Modifier.weight(1f).then(if (onChannelClick != null) Modifier.clickable(onClick = onChannelClick) else Modifier)) {
                        Text(item.subtitle.ifBlank { "YouTube channel" }, style = MaterialTheme.typography.titleSmall)
                        Text(post.published, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    FeedItemMenuButton(
                        item = item.copy(
                            reportParams = item.reportParams ?: post.reportParams,
                            reportFlowType = item.reportFlowType.ifBlank { post.reportFlowType },
                        ),
                        onRemoved = { dismissedLocally = true },
                        onReport = if (!post.isOwn) ({ p, f, id -> reportTarget = Triple(p, f, id) }) else null,
                    )
                }
                if (post.text.isNotBlank()) Text(post.text, style = MaterialTheme.typography.bodyLarge)
                CommunityPostMedia(
                    post = post,
                    onOpenVideo = onOpenVideo,
                    onVotePoll = if (YouTubeRepository.signedIn()) { choiceIdx ->
                        scope.launch {
                            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.voteCommunityPoll(post, choiceIdx) } }
                                .onSuccess { updated -> onPostUpdated?.invoke(updated) }
                                .onFailure { android.widget.Toast.makeText(context, it.message ?: "Could not vote", android.widget.Toast.LENGTH_SHORT).show() }
                        }
                    } else null,
                )
                Row(
                    Modifier.fillMaxWidth().padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = YouTubeRepository.signedIn()) {
                                scope.launch {
                                    runCatching { withContext(Dispatchers.IO) { YouTubeRepository.reactToCommunityPost(post, true) } }
                                        .onSuccess { updated -> onPostUpdated?.invoke(updated) }
                                        .onFailure { android.widget.Toast.makeText(context, it.message ?: "Could not update like", android.widget.Toast.LENGTH_SHORT).show() }
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Default.ThumbUp,
                            "Like post",
                            Modifier.size(18.dp),
                            tint = if (post.isLiked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            post.likes.ifBlank { "0 likes" },
                            color = if (post.isLiked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                    Row(
                        Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(enabled = YouTubeRepository.signedIn()) {
                                scope.launch {
                                    runCatching { withContext(Dispatchers.IO) { YouTubeRepository.reactToCommunityPost(post, false) } }
                                        .onSuccess { updated -> onPostUpdated?.invoke(updated) }
                                        .onFailure { android.widget.Toast.makeText(context, it.message ?: "Could not update dislike", android.widget.Toast.LENGTH_SHORT).show() }
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Default.ThumbDown,
                            "Dislike post",
                            Modifier.size(18.dp),
                            tint = if (post.isDisliked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        post.comments.ifBlank { "0 comments" },
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
        return
    }
    if (item.channel) {
        ChannelRow(item, click)
        return
    }
    Column(Modifier.fillMaxWidth().padding(bottom = if (showChannelInfo) 18.dp else 10.dp).clickable(onClick = click)) {
        Box {
            VideoThumbImage(item, Modifier.fillMaxWidth().aspectRatio(item.thumbnailWidth.toFloat() / item.thumbnailHeight.coerceAtLeast(1)).background(MaterialTheme.colorScheme.surfaceVariant))
            if (item.upcoming) {
                Surface(
                    color = ComposeColor(0xCC000000),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
                ) {
                    Text(
                        text = safeUpcomingLabel(),
                        color = ComposeColor.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
        Row(Modifier.padding(horizontal = 12.dp, vertical = if (showChannelInfo) 12.dp else 8.dp), verticalAlignment = Alignment.Top) {
            if (showChannelInfo) {
                val avatarModifier = Modifier.size(38.dp).clip(CircleShape).then(
                    if (onChannelClick != null) Modifier.clickable(onClick = onChannelClick) else Modifier
                )
                if (item.channelThumbnail.isNotBlank()) AsyncImage(item.channelThumbnail, "Open channel", avatarModifier, contentScale = ContentScale.Crop)
                else Surface(avatarModifier, CircleShape, color = MaterialTheme.colorScheme.primaryContainer) { Icon(Icons.Default.Person, null, Modifier.padding(8.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer) }
            }
            Column(Modifier.padding(start = if (showChannelInfo) 12.dp else 0.dp).weight(1f)) {
                Text(item.title, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                val metaTail = listOf(item.viewCountText, item.published, item.statusLabel)
                    .filter { it.isNotBlank() }
                    .joinToString(" • ")
                val visibleSubtitle = if (showChannelInfo) item.subtitle else ""
                if (visibleSubtitle.isNotBlank() || metaTail.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (visibleSubtitle.isNotBlank()) {
                            VerifiedChannelName(
                                visibleSubtitle,
                                item.channelVerified,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                        }
                        if (metaTail.isNotBlank()) {
                            Text(
                                text = if (visibleSubtitle.isNotBlank()) " • $metaTail" else metaTail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
            if (onRemoveItem != null) {
                IconButton(onClick = onRemoveItem, enabled = !removing) {
                    if (removing) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    else Icon(Icons.Default.Close, "Remove from history", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                FeedItemMenuButton(
                    item = item,
                    onRemoved = { dismissedLocally = true },
                    onSaveToPlaylist = { savePlaylistVideoId = it },
                    onReport = { p, f, id -> reportTarget = Triple(p, f, id) },
                )
            }
        }
    }
}

@Composable
private fun VideoActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    selected: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.filledTonalButtonColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
            contentColor = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Icon(icon, null, Modifier.size(20.dp))
        Spacer(Modifier.width(7.dp))
        Text(label, maxLines = 1)
    }
}

@Composable
private fun YouTubeHeader(title: String, music: Boolean = false) {
    Surface(tonalElevation = 2.dp) {
        Row(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(Modifier.size(32.dp), RoundedCornerShape(9.dp), color = ComposeColor(0xFFFF0033)) {
                Icon(if (music) Icons.Default.MusicNote else Icons.Default.PlayArrow, null, Modifier.padding(6.dp), tint = ComposeColor.White)
            }
            Text(title, Modifier.padding(start = 10.dp).weight(1f), style = MaterialTheme.typography.titleLarge)
            IconButton({}) { Icon(Icons.Default.Cast, "Cast") }
            IconButton({}) { Icon(Icons.Default.Notifications, "Notifications") }
            Surface(Modifier.size(30.dp), CircleShape, color = MaterialTheme.colorScheme.primary) {
                Icon(Icons.Default.Person, "Account", Modifier.padding(6.dp), tint = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}

@Composable
private fun TopicChips(labels: List<String>) {
    LazyRow(contentPadding = PaddingValues(horizontal = 12.dp, vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(labels) { label ->
            SuggestionChip(onClick = {}, label = { Text(label) }, shape = RoundedCornerShape(8.dp))
        }
    }
}

@Composable
private fun PlaylistScreen(activity: MainActivity, url: String, codec: CodecChoice, audioCodec: AudioCodecChoice = AudioCodecChoice.MP4A, quality: QualityChoice, onPlayer: (ExoPlayer) -> Unit, onPlayerMode: (Boolean) -> Unit = {}, openVideo: (String, List<FeedItem>, Int) -> Unit, onDeleted: (String) -> Unit = {}, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val seedVideoId = remember(url) {
        Regex("[?&]v=([^&]+)").find(url)?.groupValues?.get(1)
            ?: Regex("/vi(?:_webp)?/([a-zA-Z0-9_-]{11})/").find(url)?.groupValues?.get(1)
    }
    val playlistId = remember(url) { (Regex("[?&]list=([^&]+)").find(url)?.groupValues?.get(1) ?: url.substringAfterLast('/')).removePrefix("VL") }
    var playlistItems by remember { mutableStateOf<List<FeedItem>>(emptyList()) }
    var editable by remember { mutableStateOf(false) }
    var deletable by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    var pendingRemoval by remember { mutableStateOf<FeedItem?>(null) }
    var removing by remember { mutableStateOf(false) }
    var playlistTitle by remember(url) { mutableStateOf("YouTube playlist") }
    var playlistSubtitle by remember(url) { mutableStateOf("") }
    var playlistThumbnail by remember(url) { mutableStateOf("") }
    var saveVideoId by remember { mutableStateOf<String?>(null) }
    var continuation by remember(url) { mutableStateOf<String?>(null) }
    var loadingMore by remember(url) { mutableStateOf(false) }
    var refreshKey by remember(url) { mutableIntStateOf(0) }
    var showUnavailable by remember(url) { mutableStateOf(true) }
    val playlistListState = rememberLazyListState()
    val tablet = LocalConfiguration.current.smallestScreenWidthDp >= 600
    BackHandler { onBack() }
    LaunchedEffect(url, refreshKey, showUnavailable) {
        loading = true; error = null
        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.playlistPage(playlistId, seedVideoId, showUnavailable = showUnavailable) } }
            .onSuccess { page ->
                playlistItems = page.items
                editable = page.editable
                deletable = page.deletable
                playlistTitle = page.title.ifBlank { "YouTube playlist" }
                playlistSubtitle = page.subtitle
                playlistThumbnail = page.thumbnail.ifBlank { page.items.firstOrNull()?.thumbnail.orEmpty() }
                continuation = page.continuation
                loading = false
                if (!playlistId.startsWith("RD")) {
                    playlistItems = originalMetadataItems(page.items)
                }
            }
            .onFailure { if (it !is kotlinx.coroutines.CancellationException) error = it.message }
        loading = false
    }
    fun loadMoreVideos() {
        val token = continuation ?: return
        if (loadingMore) return
        loadingMore = true
        scope.launch {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.playlistContinuation(token) } }
                .onSuccess { page ->
                    playlistItems = (playlistItems + page.items).distinctBy { it.setVideoId.ifBlank { it.id } }
                    continuation = page.continuation.takeIf { page.items.isNotEmpty() }
                    loadingMore = false
                    if (!playlistId.startsWith("RD")) {
                        val resolvedItems = withContext(Dispatchers.IO) { originalMetadataItems(page.items) }
                        val resolvedByKey = resolvedItems.associateBy { it.setVideoId.ifBlank { it.id } }
                        playlistItems = playlistItems.map { item ->
                            resolvedByKey[item.setVideoId.ifBlank { item.id }] ?: item
                        }
                    }
                }
                .onFailure { failure -> if (!failure.isExpectedCancellation()) error = failure.message ?: "Could not load more videos" }
            loadingMore = false
        }
    }
    LaunchedEffect(playlistListState, playlistItems.size, continuation) {
        snapshotFlow { playlistListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0 }.collect { last ->
            if (continuation != null && playlistItems.isNotEmpty() && last >= playlistItems.lastIndex - 3) loadMoreVideos()
        }
    }
    Box(Modifier.fillMaxSize()) {
      Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }; Text("Playlist", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge); if (deletable) IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Default.Delete, "Delete playlist") } }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        error?.let { Text(it, Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error) }
        @OptIn(ExperimentalMaterial3Api::class)
        androidx.compose.material3.pulltorefresh.PullToRefreshBox(
            isRefreshing = loading && playlistItems.isNotEmpty(),
            onRefresh = { refreshKey++ },
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) {
        if ((!loading || playlistItems.isNotEmpty()) && tablet) Row(Modifier.fillMaxSize()) {
            Column(
                Modifier.widthIn(min = 300.dp, max = 380.dp).fillMaxHeight().verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                playlistThumbnail.takeIf(String::isNotBlank)?.let {
                    HighResPlaylistCover(it, Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(16.dp)).background(MaterialTheme.colorScheme.surfaceVariant))
                }
                Text(playlistTitle, style = MaterialTheme.typography.headlineMedium)
                if (playlistSubtitle.isNotBlank()) Text(playlistSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${playlistItems.size} videos loaded", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FilterChip(showUnavailable, { showUnavailable = !showUnavailable }, { Text("Show unavailable") })
                }
                if (playlistItems.isNotEmpty()) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { openVideo(playlistItems.first().url, playlistItems, 0) }, Modifier.weight(1f)) {
                        Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(6.dp)); Text("Play all")
                    }
                    FilledTonalButton(onClick = {
                        val shuffled = playlistItems.shuffled()
                        openVideo(shuffled.first().url, shuffled, 0)
                    }, Modifier.weight(1f)) {
                        Icon(Icons.Default.Shuffle, null); Spacer(Modifier.width(6.dp)); Text("Shuffle")
                    }
                }
            }
            VerticalDivider(Modifier.fillMaxHeight())
            LazyColumn(Modifier.weight(1f), state = playlistListState, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)) {
                items(playlistItems.size) { index ->
                    val item = playlistItems[index]
                    Row(Modifier.fillMaxWidth().clickable { openVideo(item.url, playlistItems, index) }.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("${index + 1}", Modifier.width(48.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false)
                        AsyncImage(item.thumbnail, null, Modifier.width(180.dp).aspectRatio(16f / 9f), contentScale = ContentScale.Crop)
                        Column(Modifier.padding(start = 16.dp).weight(1f)) {
                            Text(item.title, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleMedium)
                            Text(if (item.unavailable) item.subtitle.ifBlank { "Unavailable / Private" } else item.subtitle, maxLines = 1, overflow = TextOverflow.Ellipsis, color = if (item.unavailable) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { saveVideoId = item.id }) { Icon(Icons.Default.PlaylistAdd, "Save to playlist") }
                        if (editable && item.setVideoId.isNotBlank()) IconButton(onClick = { pendingRemoval = item }) { Icon(Icons.Default.Delete, "Remove from playlist") }
                    }
                }
                if (continuation != null || loadingMore) item {
                    LaunchedEffect(continuation) { if (!loadingMore) loadMoreVideos() }
                    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                }
            }
        } else if (!loading || playlistItems.isNotEmpty()) LazyColumn(Modifier.fillMaxSize(), state = playlistListState, contentPadding = PaddingValues(bottom = 24.dp)) {
            item { Column(Modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                playlistThumbnail.takeIf(String::isNotBlank)?.let { HighResPlaylistCover(it, Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(20.dp)).background(MaterialTheme.colorScheme.surfaceVariant)) }
                Text(playlistTitle, style = MaterialTheme.typography.headlineMedium)
                if (playlistSubtitle.isNotBlank()) Text(playlistSubtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${playlistItems.size} videos loaded", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FilterChip(showUnavailable, { showUnavailable = !showUnavailable }, { Text("Show unavailable") })
                }
                if (playlistItems.isNotEmpty()) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = { openVideo(playlistItems.first().url, playlistItems, 0) }, Modifier.weight(1f)) { Icon(Icons.Default.PlayArrow, null); Spacer(Modifier.width(6.dp)); Text("Play all") }
                    FilledTonalButton(onClick = { val shuffled = playlistItems.shuffled(); openVideo(shuffled.first().url, shuffled, 0) }, Modifier.weight(1f)) { Icon(Icons.Default.Shuffle, null); Spacer(Modifier.width(6.dp)); Text("Shuffle") }
                }
            } }
            items(playlistItems.size) { index -> val item = playlistItems[index]; Row(Modifier.fillMaxWidth().clickable { openVideo(item.url, playlistItems, index) }.padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) { Text("${index + 1}", Modifier.width(48.dp), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false); AsyncImage(item.thumbnail, null, Modifier.size(128.dp, 72.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop); Column(Modifier.padding(start = 12.dp).weight(1f)) { Text(item.title, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall); Text(if (item.unavailable) item.subtitle.ifBlank { "Unavailable / Private" } else item.subtitle, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall, color = if (item.unavailable) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant) }; IconButton(onClick = { saveVideoId = item.id }) { Icon(Icons.Default.PlaylistAdd, "Save to playlist") }; if (editable && item.setVideoId.isNotBlank()) IconButton(onClick = { pendingRemoval = item }) { Icon(Icons.Default.Delete, "Remove from playlist") } } }
            if (continuation != null || loadingMore) item {
                LaunchedEffect(continuation) { if (!loadingMore) loadMoreVideos() }
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            }
        }
        }
      }
    }
    if (confirmDelete) AlertDialog(
        onDismissRequest = { if (!deleting) confirmDelete = false },
        title = { Text("Delete playlist?") },
        text = { Text("This playlist will be permanently deleted from your YouTube account.") },
        dismissButton = { TextButton(onClick = { confirmDelete = false }, enabled = !deleting) { Text("Cancel") } },
        confirmButton = { Button(onClick = {
            deleting = true
            scope.launch {
                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.deletePlaylist(playlistId) } }
                    .onSuccess { confirmDelete = false; onDeleted(playlistId); onBack() }
                    .onFailure { error = it.message ?: "Could not delete playlist"; confirmDelete = false }
                deleting = false
            }
        }, enabled = !deleting, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text(if (deleting) "Deleting…" else "Delete") } },
    )
    pendingRemoval?.let { item -> AlertDialog(
        onDismissRequest = { if (!removing) pendingRemoval = null },
        title = { Text("Remove video?") },
        text = { Text("Remove “${item.title}” from this playlist?") },
        dismissButton = { TextButton(onClick = { pendingRemoval = null }, enabled = !removing) { Text("Cancel") } },
        confirmButton = { Button(onClick = {
            removing = true
            scope.launch {
                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.removeVideoFromPlaylist(playlistId, item.setVideoId) } }
                    .onSuccess { playlistItems = playlistItems.filterNot { it.setVideoId == item.setVideoId }; pendingRemoval = null }
                    .onFailure { error = it.message ?: "Could not remove video"; pendingRemoval = null }
                removing = false
            }
        }, enabled = !removing, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text(if (removing) "Removing…" else "Remove") } },
    ) }
    saveVideoId?.let { videoId -> SaveVideoToPlaylistDialog(videoId) { saveVideoId = null } }
}

@Composable
private fun ChannelDescriptionScreen(
    channelName: String,
    description: String,
    subscribers: String,
    avatar: String,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back to channel")
            }
            Text(
                "About $channelName",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
            )
        }
        HorizontalDivider()
        val aboutScroll = rememberScrollState()
        val aboutText = remember(description) { description.ifBlank { "No description provided." } }
        var aboutTfv by remember(aboutText) { mutableStateOf(androidx.compose.ui.text.input.TextFieldValue(aboutText)) }
        var aboutLayout by remember { mutableStateOf<androidx.compose.ui.text.TextLayoutResult?>(null) }
        var aboutViewportHeight by remember { mutableFloatStateOf(0f) }
        var aboutTextTop by remember { mutableFloatStateOf(0f) }

        Column(
            Modifier
                .fillMaxSize()
                .onSizeChanged { aboutViewportHeight = it.height.toFloat() }
                .verticalScroll(aboutScroll)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (avatar.isNotBlank()) {
                    AsyncImage(
                        avatar,
                        null,
                        Modifier.size(56.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop,
                    )
                }
                Column {
                    Text(channelName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (subscribers.isNotBlank()) {
                        Text(subscribers, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Text(
                "Description",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            androidx.compose.foundation.text.BasicTextField(
                value = aboutTfv,
                onValueChange = { next -> aboutTfv = next.copy(text = aboutText) },
                readOnly = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                cursorBrush = androidx.compose.ui.graphics.SolidColor(ComposeColor.Transparent),
                onTextLayout = { aboutLayout = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coords -> aboutTextTop = coords.positionInParent().y },
            )
        }
    }
}

@Composable
private fun ChannelScreen(activity: MainActivity, url: String, codec: CodecChoice, audioCodec: AudioCodecChoice = AudioCodecChoice.MP4A, quality: QualityChoice, onPlayer: (ExoPlayer) -> Unit, openVideo: (String, List<FeedItem>, Int) -> Unit, onBack: () -> Unit) {
    var channel by remember { mutableStateOf<NativeChannelPage?>(null) }
    var homePage by remember(url) { mutableStateOf<NativeChannelPage?>(null) }
    var channelItems by remember { mutableStateOf<List<FeedItem>>(emptyList()) }
    var channelContinuation by remember { mutableStateOf<String?>(null) }
    var posts by remember { mutableStateOf<List<CommunityPost>>(emptyList()) }
    var postsContinuation by remember { mutableStateOf<String?>(null) }
    var selectedPost by remember { mutableStateOf<CommunityPost?>(null) }
    var showCreatePost by remember { mutableStateOf(false) }
    var editingPost by remember { mutableStateOf<CommunityPost?>(null) }
    var deletingPost by remember { mutableStateOf<CommunityPost?>(null) }
    var postsRefreshKey by remember { mutableIntStateOf(0) }
    var loadingTab by remember { mutableStateOf(true) }
    var loadingMore by remember { mutableStateOf(false) }
    var refreshing by remember { mutableStateOf(false) }
    var selectedTab by remember(url) { mutableStateOf<String?>(null) }
    var nestedChannel by remember(url) { mutableStateOf<String?>(null) }
    var channelTabs by remember(url) { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var selectedShort by remember { mutableStateOf<FeedItem?>(null) }
    var selectedPlaylist by remember { mutableStateOf<String?>(null) }
    var showDescriptionScreen by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var subscribed by remember(url) { mutableStateOf<Boolean?>(null) }
    var isOwnChannel by remember(url) { mutableStateOf(false) }
    var subscriptionBusy by remember(url) { mutableStateOf(false) }
    val tablet = LocalConfiguration.current.smallestScreenWidthDp >= 600
    val scope = rememberCoroutineScope()
    if (nestedChannel != null) {
        ChannelScreen(activity, nestedChannel!!, codec, audioCodec, quality, onPlayer, openVideo) { nestedChannel = null }
        return
    }
    if (selectedPlaylist != null) {
        PlaylistScreen(activity, selectedPlaylist!!, codec, audioCodec, quality, onPlayer, openVideo = openVideo) {
            selectedPlaylist = null
        }
        return
    }
    BackHandler {
        when {
            selectedPlaylist != null -> selectedPlaylist = null
            showCreatePost -> showCreatePost = false
            showDescriptionScreen -> showDescriptionScreen = false
            selectedPost != null -> selectedPost = null
            selectedShort != null -> selectedShort = null
            else -> onBack()
        }
    }
    if (showDescriptionScreen) {
        channel?.let { data ->
            ChannelDescriptionScreen(
                channelName = data.name,
                description = data.description,
                subscribers = data.subscribers,
                avatar = data.avatar,
                onBack = { showDescriptionScreen = false },
            )
            return
        }
    }
    LaunchedEffect(url) { runCatching { withContext(Dispatchers.IO) { YouTubeRepository.channelPage(url, "home") } }
        .onSuccess {
            val own = if (it.id.isNotBlank() && YouTubeRepository.signedIn()) {
                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.isSignedInChannel(it.id) } }.getOrDefault(false)
            } else false
            isOwnChannel = own
            val baseTabs = it.availableTabs.ifEmpty { listOf("videos" to "Videos") }
            channelTabs = if (own && baseTabs.none { (k, _) -> k == "posts" }) {
                baseTabs + ("posts" to "Posts")
            } else {
                baseTabs
            }
            val initialTab = if (it.availableTabs.any { (k, _) -> k == "home" } || it.homeSections.isNotEmpty()) "home"
            else it.availableTabs.firstOrNull()?.first ?: "videos"
            if (initialTab == "home") {
                homePage = it
                channelItems = it.items
                channelContinuation = it.continuation
                loadingTab = false
            }
            channel = it
            selectedTab = initialTab
            if (!own && it.id.isNotBlank() && YouTubeRepository.signedIn()) {
                runCatching {
                    withContext(Dispatchers.IO) { YouTubeRepository.channelSubscriptionState(it.id) }
                }.onSuccess { state -> subscribed = state }
            }
        }.onFailure { if (it !is kotlinx.coroutines.CancellationException) error = it.message; loadingTab = false } }
    LaunchedEffect(selectedTab, postsRefreshKey) {
        val tab = selectedTab ?: return@LaunchedEffect
        if (tab == "home" && postsRefreshKey == 0 && homePage != null) {
            channel = homePage
            channelItems = homePage!!.items
            channelContinuation = homePage!!.continuation
            loadingTab = false
            return@LaunchedEffect
        }
        error = null
        loadingMore = false
        loadingTab = true
        if (postsRefreshKey > 0) refreshing = true
        if (tab == "posts") {
            if (postsRefreshKey == 0) posts = emptyList()
            postsContinuation = null
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.channelPostsPage(url) } }
                .onSuccess { (loaded, next) ->
                    posts = loaded
                    postsContinuation = next
                }.onFailure { if (it !is kotlinx.coroutines.CancellationException) error = it.message }
        } else {
            if (postsRefreshKey == 0) channelItems = emptyList()
            channelContinuation = null
            val currentChannel = channel
            if (isOwnChannel && (tab == "videos" || tab == "shorts") && currentChannel != null && currentChannel.id.isNotBlank()) {
                runCatching {
                    withContext(Dispatchers.IO) {
                        YouTubeRepository.creatorVideos(currentChannel.id, currentChannel.name, currentChannel.avatar, shorts = tab == "shorts")
                            .ifEmpty { YouTubeRepository.channelPage(url, tab).items }
                    }
                }.onSuccess { items ->
                    channelItems = items
                    channelContinuation = null
                    loadingTab = false
                    refreshing = false
                }.onFailure { if (!it.isExpectedCancellation()) error = it.message }
            } else {
                runCatching {
                    withContext(Dispatchers.IO) { YouTubeRepository.channelPage(url, tab) }
                }.onSuccess { page ->
                    if (tab == "home") {
                        homePage = page
                        channel = page
                    } else {
                        channel = page.copy(homeSections = homePage?.homeSections ?: page.homeSections)
                    }
                    channelItems = page.items
                    channelContinuation = page.continuation
                    loadingTab = false
                    refreshing = false
                }.onFailure { if (!it.isExpectedCancellation()) error = it.message }
            }
        }
        loadingTab = false
        refreshing = false
    }
    selectedPost?.let { post ->
        CommunityPostScreen(
            post,
            channel?.name.orEmpty(),
            channel?.avatar.orEmpty(),
            isOwnPost = isOwnChannel || post.isOwn,
            onOpenVideo = { video -> openVideo(video.url, emptyList(), -1) },
            onPostUpdated = { updated ->
                posts = posts.map { if (it.id == updated.id) updated else it }
                selectedPost = updated
            },
        ) { selectedPost = null }
        return
    }
    if (showCreatePost) {
        CreateCommunityPostScreen(
            activity = activity,
            onDismiss = { showCreatePost = false },
            onPublish = { text, images, videoId, pollType, pollOptions, scheduledSec ->
                val created = withContext(Dispatchers.IO) {
                    YouTubeRepository.createCommunityPost(url, text, images, videoId, pollType, pollOptions, scheduledSec)
                }
                showCreatePost = false
                if (scheduledSec != null) {
                    android.widget.Toast.makeText(activity, "Post scheduled", android.widget.Toast.LENGTH_SHORT).show()
                    return@CreateCommunityPostScreen
                }
                if (created != null) {
                    posts = listOf(created) + posts.filterNot { it.id == created.id }
                }
                delay(1200)
                val refreshed = runCatching {
                    withContext(Dispatchers.IO) { YouTubeRepository.channelPosts(url) }
                }.getOrNull()
                if (refreshed != null) {
                    posts = if (created != null && refreshed.none { it.id == created.id }) {
                        listOf(created) + refreshed
                    } else {
                        refreshed
                    }
                } else if (created == null) {
                    postsRefreshKey++
                }
            },
        )
        return
    }
    val listState = rememberLazyListState()
    val currentChannelContinuation by rememberUpdatedState(channelContinuation)
    val currentPostsContinuation by rememberUpdatedState(postsContinuation)
    LaunchedEffect(listState, selectedTab) {
        snapshotFlow {
            val info = listState.layoutInfo
            Triple(info.visibleItemsInfo.lastOrNull()?.index ?: 0, info.totalItemsCount, loadingMore || loadingTab)
        }.collect { (last, total, busy) ->
            if (busy || total <= 2 || last < total - 3) return@collect
            val curTab = selectedTab ?: return@collect
            if (curTab == "home") return@collect
            if (curTab == "posts") {
                val token = currentPostsContinuation ?: return@collect
                loadingMore = true
                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.channelPostsPage(url, token) } }
                    .onSuccess { (more, next) ->
                        val existing = posts.mapTo(mutableSetOf()) { it.id }
                        val fresh = more.filterNot { it.id in existing }
                        posts = posts + fresh
                        AppLog.event("channelPagination tab=posts more=${more.size} fresh=${fresh.size} next=${next != null}")
                        postsContinuation = if (next == token) null else next
                    }
                    .onFailure {
                        AppLog.failure("channelPaginationPosts", it)
                        postsContinuation = null
                    }
                loadingMore = false
            } else {
                val token = currentChannelContinuation ?: return@collect
                val tab = curTab
                loadingMore = true
                runCatching {
                    withContext(Dispatchers.IO) {
                        YouTubeRepository.channelPageMore(url, tab, token, channel?.name.orEmpty(), channel?.avatar.orEmpty(), channel?.verified == true)
                    }
                }.onSuccess { (more, next) ->
                    if (selectedTab == tab) {
                        val existing = channelItems.mapTo(mutableSetOf()) { it.id }
                        val fresh = more.filterNot { it.id in existing }
                        channelItems = channelItems + fresh
                        AppLog.event("channelPagination tab=$tab more=${more.size} fresh=${fresh.size} next=${next != null}")
                        channelContinuation = if (next == token) null else next
                    }
                }.onFailure {
                    AppLog.failure("channelPaginationTab", it)
                    channelContinuation = null
                }
                loadingMore = false
            }
        }
    }
    @OptIn(ExperimentalMaterial3Api::class)
    androidx.compose.material3.pulltorefresh.PullToRefreshBox(
        isRefreshing = refreshing,
        onRefresh = { postsRefreshKey++ },
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
    ) {
    LazyColumn(Modifier.fillMaxSize(), state = listState, contentPadding = PaddingValues(bottom = 24.dp)) {
        item { Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } } }
        if (channel == null && error == null) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
        error?.let { message -> item { Text(message, Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error) } }
        channel?.let { data ->
            item {
                Column(Modifier.fillMaxWidth()) {
                    data.banner.takeIf(String::isNotBlank)?.let {
                        AsyncImage(it, null, Modifier.fillMaxWidth().aspectRatio(if (tablet) 6f else 4f), contentScale = ContentScale.Crop)
                    }
                    val subscriptionButton: @Composable () -> Unit = {
                        val current = subscribed
                        Button(
                            onClick = {
                                val previous = subscribed ?: return@Button
                                if (subscriptionBusy) return@Button
                                subscriptionBusy = true
                                scope.launch {
                                    runCatching { withContext(Dispatchers.IO) { YouTubeRepository.setSubscription(data.id, !previous) } }
                                        .onSuccess {
                                            val next = !previous
                                            subscribed = next
                                            channel = channel?.let { it.copy(subscribers = optimisticSubscriberText(it.subscribers, next)) }
                                        }
                                        .onFailure { android.widget.Toast.makeText(activity, it.message ?: "Could not update subscription", android.widget.Toast.LENGTH_SHORT).show() }
                                    subscriptionBusy = false
                                }
                            },
                            enabled = YouTubeRepository.signedIn() && !subscriptionBusy && current != null && data.id.isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = if (current == true) MaterialTheme.colorScheme.surfaceVariant else ComposeColor(0xFFFF0000), contentColor = if (current == true) MaterialTheme.colorScheme.onSurfaceVariant else ComposeColor.White),
                            modifier = if (tablet) Modifier else Modifier.fillMaxWidth(),
                        ) { Text(when { !YouTubeRepository.signedIn() -> "Sign in to subscribe"; subscriptionBusy -> "Updating…"; current == null -> "Checking…"; current == true -> "Subscribed"; else -> "Subscribe" }) }
                    }
                    if (tablet) Row(
                        Modifier.fillMaxWidth().padding(horizontal = 40.dp, vertical = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        data.avatar.takeIf(String::isNotBlank)?.let { AsyncImage(it, null, Modifier.size(120.dp).clip(CircleShape), contentScale = ContentScale.Crop) }
                        Column(Modifier.padding(start = 20.dp).weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            VerifiedChannelName(
                                data.name,
                                data.verified,
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (data.subscribers.isNotBlank()) Text(data.subscribers, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (data.description.isNotBlank()) {
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { showDescriptionScreen = true }
                                        .padding(vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(data.description, modifier = Modifier.weight(1f, fill = false), style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis)
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.Default.ChevronRight, "About channel", Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        Spacer(Modifier.width(20.dp))
                        if (!isOwnChannel) subscriptionButton()
                    } else Column(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        data.avatar.takeIf(String::isNotBlank)?.let { AsyncImage(it, null, Modifier.size(88.dp).clip(CircleShape), contentScale = ContentScale.Crop) }
                        VerifiedChannelName(
                            data.name,
                            data.verified,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (data.subscribers.isNotBlank()) Text(data.subscribers, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (data.description.isNotBlank()) {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { showDescriptionScreen = true }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(data.description, modifier = Modifier.weight(1f, fill = false), style = MaterialTheme.typography.bodyMedium, maxLines = 3, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.Default.ChevronRight, "About channel", Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (!isOwnChannel) subscriptionButton()
                    }
                }
            }
            item {
                if (channelTabs.isNotEmpty()) {
                    LazyRow(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(channelTabs.size) { tIdx ->
                            val (key, label) = channelTabs[tIdx]
                            FilterChip(selectedTab == key, { selectedTab = key }, { Text(label) })
                        }
                    }
                }
            }
            if (loadingTab && error == null) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            if (selectedTab == null) {
                // Waiting for initial channel metadata & tabs
            } else if (selectedTab == "home") {
                val sections = channel?.homeSections.orEmpty()
                if (sections.isEmpty() && channelItems.isEmpty() && !loadingTab && error == null) {
                    item { Text("No home sections were found.", Modifier.padding(24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                items(sections.size) { sIdx ->
                    val section = sections[sIdx]
                    Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                        Text(
                            section.title,
                            Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(section.items, key = { "ch-home-$sIdx-${it.id}" }) { item ->
                                if (item.channel) {
                                    Column(
                                        Modifier.width(120.dp).clickable {
                                            nestedChannel = item.url
                                        },
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        AsyncImage(item.thumbnail, null, Modifier.size(84.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceVariant), contentScale = ContentScale.Crop)
                                        Spacer(Modifier.height(6.dp))
                                        Text(item.title, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.labelLarge)
                                    }
                                } else if (item.short) {
                                    Column(
                                        Modifier.width(136.dp).clickable { selectedShort = item },
                                    ) {
                                        VideoThumbImage(item, Modifier.fillMaxWidth().aspectRatio(9f / 16f).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant))
                                        Spacer(Modifier.height(6.dp))
                                        Text(item.title, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
                                    }
                                } else {
                                    Column(
                                        Modifier.width(220.dp).clickable {
                                            if (item.playlist) selectedPlaylist = item.url
                                            else openVideo(item.url, section.items.filterNot { it.playlist || it.channel || it.short }, section.items.filterNot { it.playlist || it.channel || it.short }.indexOfFirst { it.id == item.id })
                                        },
                                    ) {
                                        VideoThumbImage(item, Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.surfaceVariant))
                                        Spacer(Modifier.height(6.dp))
                                        Text(item.title, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.titleSmall)
                                        if (item.published.isNotBlank() || item.viewCountText.isNotBlank() || item.statusLabel.isNotBlank()) {
                                            Text(
                                                listOf(item.viewCountText, item.published, item.statusLabel).filter(String::isNotBlank).joinToString(" • "),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else if (selectedTab == "posts") {
                item {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        OutlinedButton(onClick = { postsRefreshKey++ }) {
                            Icon(Icons.Default.Refresh, null)
                            Spacer(Modifier.width(6.dp))
                            Text("Refresh")
                        }
                        if (isOwnChannel) {
                            FilledTonalButton(onClick = { showCreatePost = true }) {
                                Icon(Icons.Default.Add, null)
                                Spacer(Modifier.width(8.dp))
                                Text("Create post")
                            }
                        }
                    }
                }
                if (posts.isEmpty() && error == null) item { Text("No community posts were found.", Modifier.padding(24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                items(posts, key = { it.id }) { post ->
                    ElevatedCard(
                        onClick = { selectedPost = post },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                post.avatar.ifBlank { channel?.avatar.orEmpty() }.takeIf(String::isNotBlank)?.let { AsyncImage(it, null, Modifier.size(38.dp).clip(CircleShape), contentScale = ContentScale.Crop) }
                                Column(Modifier.weight(1f)) {
                                    Text(channel?.name.orEmpty().ifBlank { "YouTube channel" }, style = MaterialTheme.typography.titleSmall)
                                    Text(post.published, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (isOwnChannel || post.isOwn) {
                                    if (post.editParams != null) {
                                        IconButton(onClick = { editingPost = post }) {
                                            Icon(Icons.Default.Edit, "Edit post", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    if (post.deleteAction != null) {
                                        IconButton(onClick = { deletingPost = post }) {
                                            Icon(Icons.Default.Delete, "Delete post", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            }
                            if (post.text.isNotBlank()) Text(post.text, style = MaterialTheme.typography.bodyLarge)
                            CommunityPostMedia(
                                post = post,
                                onOpenVideo = { video -> openVideo(video.url, emptyList(), -1) },
                                onVotePoll = if (YouTubeRepository.signedIn()) { choiceIdx ->
                                    scope.launch {
                                        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.voteCommunityPoll(post, choiceIdx) } }
                                            .onSuccess { updated -> posts = posts.map { if (it.id == updated.id) updated else it } }
                                            .onFailure { android.widget.Toast.makeText(activity, it.message ?: "Could not vote", android.widget.Toast.LENGTH_SHORT).show() }
                                    }
                                } else null,
                            )
                            Row(
                                Modifier.fillMaxWidth().padding(top = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Row(
                                    Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(enabled = YouTubeRepository.signedIn()) {
                                            scope.launch {
                                                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.reactToCommunityPost(post, true) } }
                                                    .onSuccess { updated -> posts = posts.map { if (it.id == updated.id) updated else it } }
                                                    .onFailure { android.widget.Toast.makeText(activity, it.message ?: "Could not update like", android.widget.Toast.LENGTH_SHORT).show() }
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        Icons.Default.ThumbUp,
                                        "Like post",
                                        Modifier.size(18.dp),
                                        tint = if (post.isLiked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        post.likes.ifBlank { "0 likes" },
                                        color = if (post.isLiked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        style = MaterialTheme.typography.labelLarge,
                                    )
                                }
                                Row(
                                    Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable(enabled = YouTubeRepository.signedIn()) {
                                            scope.launch {
                                                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.reactToCommunityPost(post, false) } }
                                                    .onSuccess { updated -> posts = posts.map { if (it.id == updated.id) updated else it } }
                                                    .onFailure { android.widget.Toast.makeText(activity, it.message ?: "Could not update dislike", android.widget.Toast.LENGTH_SHORT).show() }
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        Icons.Default.ThumbDown,
                                        "Dislike post",
                                        Modifier.size(18.dp),
                                        tint = if (post.isDisliked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Spacer(Modifier.weight(1f))
                                Row(
                                    Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Default.Comment, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
                                    Spacer(Modifier.width(6.dp))
                                    Text(post.comments.ifBlank { "Open post" }, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            } else {
                if (!loadingTab && channelItems.isEmpty() && error == null) item {
                    val emptyMsg = if (selectedTab == "live") "No live streams were found." else if (selectedTab == "channels") "No channels were found." else if (selectedTab == "playlists") "No playlists were found." else "No videos were found."
                    Text(emptyMsg, Modifier.padding(24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (selectedTab == "shorts") {
                    val cols = if (tablet) 5 else 3
                    items(channelItems.chunked(cols)) { rowItems ->
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            rowItems.forEach { item ->
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .aspectRatio(9f / 16f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(MaterialTheme.colorScheme.surfaceVariant)
                                        .clickable { selectedShort = item },
                                ) {
                                    AsyncImage(
                                        item.thumbnail.ifBlank { "https://i.ytimg.com/vi/${item.id}/hqdefault.jpg" },
                                        null,
                                        Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop,
                                    )
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .align(Alignment.BottomCenter)
                                            .background(ComposeColor.Black.copy(alpha = 0.55f))
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                    ) {
                                        Text(
                                            item.title,
                                            color = ComposeColor.White,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                            repeat(cols - rowItems.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                } else if (tablet) items(channelItems.chunked(2)) { rowItems ->
                    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        rowItems.forEach { item -> ChannelTabletItem(item, Modifier.weight(1f)) {
                            when {
                                item.playlist -> selectedPlaylist = item.url
                                else -> {
                                    YouTubeRepository.seedVideoDetails(item.id, item.title, channel?.name.orEmpty(), url, channel?.avatar.orEmpty(), isUpcoming = item.upcoming)
                                    openVideo(item.url, emptyList(), -1)
                                }
                            }
                        } }
                        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                    }
                } else items(channelItems) { item -> FeedRow(item, showChannelInfo = false) {
                    when {
                        item.channel -> nestedChannel = item.url
                        item.playlist -> selectedPlaylist = item.url
                        item.id.startsWith("store_") && item.url.isNotBlank() -> activity.openExternalLink(android.net.Uri.parse(item.url))
                        else -> {
                            YouTubeRepository.seedVideoDetails(item.id, item.title, channel?.name.orEmpty(), url, channel?.avatar.orEmpty(), isUpcoming = item.upcoming)
                            openVideo(item.url, emptyList(), -1)
                        }
                    }
                } }
            }
            if (loadingMore) {
                item {
                    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                    }
                }
            } else if (!loadingTab && error == null && (
                (selectedTab == "posts" && posts.isNotEmpty() && postsContinuation == null) ||
                (selectedTab != "posts" && channelItems.isNotEmpty() && channelContinuation == null)
            )) {
                item {
                    Box(Modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
                        Text("End of list", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
    selectedShort?.let { selected ->
        Box(Modifier.fillMaxSize().background(ComposeColor.Black)) {
            ShelfShortsPlayer(
                activity = activity,
                shorts = channelItems.ifEmpty { listOf(selected) },
                initialIndex = channelItems.indexOfFirst { it.id == selected.id }.coerceAtLeast(0),
                codec = codec,
                audioCodec = audioCodec,
                quality = quality,
                onPlayer = onPlayer,
                onOpenChannel = { },
            )
            IconButton(
                onClick = { selectedShort = null },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp),
            ) {
                Icon(Icons.Default.ArrowBack, "Back", tint = ComposeColor.White)
            }
        }
    }
    editingPost?.let { post ->
        var editDraft by remember(post.id) { mutableStateOf(post.text) }
        var saving by remember(post.id) { mutableStateOf(false) }
        var editError by remember(post.id) { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { if (!saving) editingPost = null },
            title = { Text("Edit post") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MentionSuggestionsBar(editDraft, onTextChange = { editDraft = it })
                    AutoScrollOutlinedTextField(
                        value = editDraft,
                        onValueChange = { editDraft = it },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        maxLines = 8,
                        placeholder = { Text("Post text") },
                    )
                    editError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !saving && editDraft.isNotBlank(),
                    onClick = {
                        saving = true
                        editError = null
                        scope.launch {
                            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.updateCommunityPost(post, editDraft) } }
                                .onSuccess { updated ->
                                    posts = posts.map { if (it.id == post.id) updated else it }
                                    editingPost = null
                                }
                                .onFailure { editError = it.message ?: "Could not update post" }
                            saving = false
                        }
                    },
                ) { Text(if (saving) "Saving…" else "Save") }
            },
            dismissButton = {
                TextButton(enabled = !saving, onClick = { editingPost = null }) { Text("Cancel") }
            },
        )
    }
    deletingPost?.let { post ->
        var deleting by remember(post.id) { mutableStateOf(false) }
        var deleteError by remember(post.id) { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { if (!deleting) deletingPost = null },
            title = { Text("Delete post") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Delete this community post permanently?")
                    deleteError?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !deleting,
                    onClick = {
                        deleting = true
                        deleteError = null
                        scope.launch {
                            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.deleteCommunityPost(post) } }
                                .onSuccess {
                                    posts = posts.filterNot { it.id == post.id }
                                    deletingPost = null
                                }
                                .onFailure { deleteError = it.message ?: "Could not delete post" }
                            deleting = false
                        }
                    },
                ) { Text(if (deleting) "Deleting…" else "Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(enabled = !deleting, onClick = { deletingPost = null }) { Text("Cancel") }
            },
        )
    }
    }
}

private fun extractYouTubeVideoId(input: String): String? {
    val trimmed = input.trim()
    if (trimmed.matches(Regex("[a-zA-Z0-9_-]{11}"))) return trimmed
    return listOf(
        Regex("[?&]v=([a-zA-Z0-9_-]{11})"),
        Regex("youtu\\.be/([a-zA-Z0-9_-]{11})"),
        Regex("/(?:shorts|live|embed)/([a-zA-Z0-9_-]{11})"),
    ).firstNotNullOfOrNull { it.find(trimmed)?.groupValues?.getOrNull(1) }
}

private data class PollDraftOption(
    val text: String = "",
    val isCorrect: Boolean = false,
    val explanation: String = "",
    val imageUri: android.net.Uri? = null,
)

private data class EncodedPostImage(
    val bytes: ByteArray,
    val mimeType: String,
    val width: Int,
    val height: Int,
)

private fun readPostImagePayload(activity: MainActivity, uri: android.net.Uri): EncodedPostImage? {
    val mime = activity.contentResolver.getType(uri)?.takeIf { it.startsWith("image/") } ?: "image/jpeg"
    val rawBytes = activity.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        ?.takeIf { it.isNotEmpty() } ?: return null
    val bounds = android.graphics.BitmapFactory.Options().apply { inJustDecodeBounds = true }
    android.graphics.BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, bounds)
    val origW = bounds.outWidth.coerceAtLeast(100)
    val origH = bounds.outHeight.coerceAtLeast(100)
    if (rawBytes.size > 1_200_000 || mime != "image/jpeg") {
        val decoded = android.graphics.BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
        if (decoded != null) {
            val maxSide = maxOf(decoded.width, decoded.height)
            val scaled = if (maxSide > 1920) {
                val ratio = 1920f / maxSide
                android.graphics.Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * ratio).toInt().coerceAtLeast(1),
                    (decoded.height * ratio).toInt().coerceAtLeast(1),
                    true,
                ).also { if (it !== decoded) decoded.recycle() }
            } else {
                decoded
            }
            val finalW = scaled.width
            val finalH = scaled.height
            val out = java.io.ByteArrayOutputStream()
            scaled.compress(android.graphics.Bitmap.CompressFormat.JPEG, 90, out)
            scaled.recycle()
            return EncodedPostImage(out.toByteArray(), "image/jpeg", finalW, finalH)
        }
    }
    return EncodedPostImage(rawBytes, mime, origW, origH)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CreateCommunityPostScreen(
    activity: MainActivity,
    attachedVideo: FeedItem? = null,
    onDismiss: () -> Unit,
    onPublish: suspend (
        text: String,
        images: List<Pair<ByteArray, String>>,
        videoId: String?,
        pollType: String,
        pollOptions: List<CreatePollOptionInput>,
        scheduledPublishTimeSec: Long?,
    ) -> Unit,
) {
    val scope = rememberCoroutineScope()
    var postText by remember { mutableStateOf("") }
    var selectedUris by remember { mutableStateOf<List<android.net.Uri>>(emptyList()) }
    var pollType by remember { mutableStateOf("none") }
    var pollOptions by remember {
        mutableStateOf(listOf(PollDraftOption(isCorrect = true), PollDraftOption()))
    }
    var quizExplanation by remember { mutableStateOf("") }
    var activePollImageIndex by remember { mutableIntStateOf(-1) }
    var scheduleEnabled by remember { mutableStateOf(false) }
    val initialSchedule = remember {
        java.util.Calendar.getInstance().apply {
            add(java.util.Calendar.HOUR_OF_DAY, 1)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
    }
    var scheduledMillis by remember { mutableLongStateOf(initialSchedule.timeInMillis) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var publishing by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val multiPhotoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(10),
    ) { uris ->
        if (uris.isNotEmpty()) {
            selectedUris = (selectedUris + uris).distinct().take(10)
        }
    }
    val singlePhotoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            selectedUris = (selectedUris + uri).distinct().take(10)
        }
    }
    val pollImagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        val idx = activePollImageIndex
        if (uri != null && idx in pollOptions.indices) {
            pollOptions = pollOptions.mapIndexed { i, opt -> if (i == idx) opt.copy(imageUri = uri) else opt }
        }
        activePollImageIndex = -1
    }
    val pollValid = when (pollType) {
        "text_poll" -> pollOptions.count { it.text.isNotBlank() } >= 2
        "quiz" -> pollOptions.count { it.text.isNotBlank() } >= 2 && pollOptions.any { it.isCorrect && it.text.isNotBlank() }
        "image_poll" -> pollOptions.count { it.imageUri != null } >= 2 && pollOptions.all { it.imageUri == null || it.text.isNotBlank() }
        else -> true
    }
    val scheduleValid = !scheduleEnabled || (scheduledMillis / 1000L) > (System.currentTimeMillis() / 1000L + 60L)
    val canPost = !publishing &&
        scheduleValid &&
        when {
            attachedVideo != null -> true
            pollType == "none" -> postText.isNotBlank() || selectedUris.isNotEmpty()
            else -> pollValid
        }
    BackHandler(enabled = !publishing, onBack = onDismiss)
    if (showDatePicker) {
        val dateState = rememberDatePickerState(initialSelectedDateMillis = scheduledMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let { picked ->
                        val utc = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply { timeInMillis = picked }
                        val local = java.util.Calendar.getInstance().apply {
                            timeInMillis = scheduledMillis
                            set(java.util.Calendar.YEAR, utc.get(java.util.Calendar.YEAR))
                            set(java.util.Calendar.MONTH, utc.get(java.util.Calendar.MONTH))
                            set(java.util.Calendar.DAY_OF_MONTH, utc.get(java.util.Calendar.DAY_OF_MONTH))
                        }
                        scheduledMillis = local.timeInMillis
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Cancel") } },
        ) {
            DatePicker(state = dateState)
        }
    }
    if (showTimePicker) {
        val cal = remember(scheduledMillis) { java.util.Calendar.getInstance().apply { timeInMillis = scheduledMillis } }
        val timeState = rememberTimePickerState(
            initialHour = cal.get(java.util.Calendar.HOUR_OF_DAY),
            initialMinute = cal.get(java.util.Calendar.MINUTE),
        )
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text("Select time") },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(onClick = {
                    val updated = java.util.Calendar.getInstance().apply {
                        timeInMillis = scheduledMillis
                        set(java.util.Calendar.HOUR_OF_DAY, timeState.hour)
                        set(java.util.Calendar.MINUTE, timeState.minute)
                        set(java.util.Calendar.SECOND, 0)
                        set(java.util.Calendar.MILLISECOND, 0)
                    }
                    scheduledMillis = updated.timeInMillis
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showTimePicker = false }) { Text("Cancel") } },
        )
    }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(enabled = !publishing, onClick = onDismiss) {
                    Icon(Icons.Default.Close, "Close")
                }
                Text("Create post", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                Button(
                    enabled = canPost,
                    onClick = {
                        publishing = true
                        error = null
                        scope.launch {
                            runCatching {
                                val imagePayloads = if (attachedVideo == null && pollType == "none") {
                                    withContext(Dispatchers.IO) {
                                        selectedUris.take(10).mapNotNull { uri ->
                                            readPostImagePayload(activity, uri)?.let { it.bytes to it.mimeType }
                                        }
                                    }
                                } else emptyList()
                                val resolvedPollOptions = if (attachedVideo == null && pollType != "none") {
                                    withContext(Dispatchers.IO) {
                                        pollOptions.take(4).mapNotNull { opt ->
                                            when (pollType) {
                                                "image_poll" -> {
                                                    val uri = opt.imageUri ?: return@mapNotNull null
                                                    val encoded = readPostImagePayload(activity, uri) ?: return@mapNotNull null
                                                    CreatePollOptionInput(
                                                        text = opt.text,
                                                        imageBytes = encoded.bytes,
                                                        imageMimeType = encoded.mimeType,
                                                        imageWidth = encoded.width,
                                                        imageHeight = encoded.height,
                                                    )
                                                }
                                                "quiz" -> opt.text.takeIf(String::isNotBlank)?.let {
                                                    CreatePollOptionInput(
                                                        text = it,
                                                        isCorrect = opt.isCorrect,
                                                        explanation = if (opt.isCorrect) quizExplanation.trim() else "",
                                                    )
                                                }
                                                else -> opt.text.takeIf(String::isNotBlank)?.let {
                                                    CreatePollOptionInput(text = it)
                                                }
                                            }
                                        }
                                    }
                                } else emptyList()
                                val schedSec = if (scheduleEnabled) scheduledMillis / 1000L else null
                                onPublish(
                                    postText,
                                    imagePayloads,
                                    attachedVideo?.id,
                                    if (attachedVideo != null) "none" else pollType,
                                    resolvedPollOptions,
                                    schedSec,
                                )
                            }.onFailure { error = it.message ?: "Could not publish post" }
                            publishing = false
                        }
                    },
                ) { Text(if (publishing) "Posting…" else if (scheduleEnabled) "Schedule" else "Post") }
            }
            if (publishing) LinearProgressIndicator(Modifier.fillMaxWidth())
            HorizontalDivider()
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (attachedVideo == null) LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val types = listOf(
                        "none" to "Text / Photos",
                        "text_poll" to "Text poll",
                        "image_poll" to "Image poll",
                        "quiz" to "Quiz",
                    )
                    items(types.size) { idx ->
                        val (key, label) = types[idx]
                        FilterChip(
                            selected = pollType == key,
                            onClick = { if (!publishing) pollType = key },
                            label = { Text(label) },
                        )
                    }
                }
                MentionSuggestionsBar(postText, onTextChange = { postText = it })
                AutoScrollOutlinedTextField(
                    value = postText,
                    onValueChange = { postText = it },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 4,
                    maxLines = 12,
                    placeholder = { Text(if (pollType == "quiz") "Ask your community a question…" else "Share an update…") },
                )
                if (attachedVideo != null) {
                    AttachedVideoCard(attachedVideo)
                } else if (pollType == "none") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            enabled = !publishing && selectedUris.size < 10,
                            onClick = {
                                val req = androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                if (selectedUris.size >= 9) singlePhotoPicker.launch(req) else multiPhotoPicker.launch(req)
                            },
                        ) {
                            Icon(Icons.Default.Add, null)
                            Spacer(Modifier.width(6.dp))
                            Text("Photos (${selectedUris.size}/10)")
                        }
                    }
                    if (selectedUris.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(selectedUris.size) { index ->
                                val uri = selectedUris[index]
                                Box(Modifier.size(110.dp)) {
                                    AsyncImage(
                                        uri,
                                        null,
                                        Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)),
                                        contentScale = ContentScale.Crop,
                                    )
                                    Surface(
                                        shape = CircleShape,
                                        color = ComposeColor(0xCC000000),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .clickable(enabled = !publishing) {
                                                selectedUris = selectedUris.filterIndexed { i, _ -> i != index }
                                            },
                                    ) {
                                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Close, "Remove photo", tint = ComposeColor.White, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            if (pollType == "quiz") "Quiz options (max 4)" else "Poll options (max 4)",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        pollOptions.forEachIndexed { idx, opt ->
                            OutlinedCard(Modifier.fillMaxWidth()) {
                                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (pollType == "quiz") {
                                            RadioButton(
                                                selected = opt.isCorrect,
                                                onClick = {
                                                    if (!publishing) {
                                                        pollOptions = pollOptions.mapIndexed { i, cur -> cur.copy(isCorrect = i == idx) }
                                                    }
                                                },
                                            )
                                        }
                                        if (pollType == "image_poll") {
                                            Box(
                                                Modifier
                                                    .size(56.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                                    .clickable(enabled = !publishing) {
                                                        activePollImageIndex = idx
                                                        pollImagePicker.launch(
                                                            androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                                        )
                                                    },
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                if (opt.imageUri != null) {
                                                    AsyncImage(opt.imageUri, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                                } else {
                                                    Icon(Icons.Default.Add, "Pick option image", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        }
                                        OutlinedTextField(
                                            value = opt.text,
                                            onValueChange = { value ->
                                                pollOptions = pollOptions.mapIndexed { i, cur -> if (i == idx) cur.copy(text = value) else cur }
                                            },
                                            modifier = Modifier.weight(1f),
                                            singleLine = true,
                                            label = { Text("Option ${idx + 1}") },
                                        )
                                        if (pollOptions.size > 2) {
                                            IconButton(
                                                enabled = !publishing,
                                                onClick = {
                                                    val remaining = pollOptions.filterIndexed { i, _ -> i != idx }
                                                    pollOptions = if (pollType == "quiz" && remaining.none { it.isCorrect }) {
                                                        remaining.mapIndexed { i, cur -> cur.copy(isCorrect = i == 0) }
                                                    } else remaining
                                                },
                                            ) {
                                                Icon(Icons.Default.Close, "Remove option")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        if (pollType == "quiz") {
                            OutlinedTextField(
                                value = quizExplanation,
                                onValueChange = { quizExplanation = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = false,
                                maxLines = 3,
                                label = { Text("Explanation (optional)") },
                                placeholder = { Text("Explain why the correct answer is right") },
                            )
                        }
                        if (pollOptions.size < 4) {
                            OutlinedButton(
                                enabled = !publishing,
                                onClick = { pollOptions = pollOptions + PollDraftOption() },
                            ) {
                                Icon(Icons.Default.Add, null)
                                Spacer(Modifier.width(6.dp))
                                Text("Add option (${pollOptions.size}/4)")
                            }
                        }
                    }
                }
                HorizontalDivider()
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Schedule, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Schedule post", style = MaterialTheme.typography.titleSmall)
                    }
                    Switch(checked = scheduleEnabled, onCheckedChange = { if (!publishing) scheduleEnabled = it })
                }
                if (scheduleEnabled) {
                    val formattedDate = remember(scheduledMillis) {
                        java.text.SimpleDateFormat("MMM d, yyyy", java.util.Locale.getDefault()).format(java.util.Date(scheduledMillis))
                    }
                    val formattedTime = remember(scheduledMillis) {
                        java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date(scheduledMillis))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(enabled = !publishing, onClick = { showDatePicker = true }, modifier = Modifier.weight(1f)) {
                            Text(formattedDate)
                        }
                        OutlinedButton(enabled = !publishing, onClick = { showTimePicker = true }, modifier = Modifier.weight(1f)) {
                            Text(formattedTime)
                        }
                    }
                    if (!scheduleValid) {
                        Text("Scheduled time must be in the future", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}

@Composable
private fun AttachedVideoCard(
    video: FeedItem,
    onClick: () -> Unit = {},
) {
    OutlinedCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                video.thumbnail,
                null,
                Modifier.size(width = 120.dp, height = 68.dp).clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop,
            )
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(video.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (video.subtitle.isNotBlank()) {
                    Text(video.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun CommunityPostMedia(
    post: CommunityPost,
    onOpenVideo: ((FeedItem) -> Unit)? = null,
    onVotePoll: ((Int) -> Unit)? = null,
) {
    val allImages = post.images.ifEmpty { if (post.image.isNotBlank()) listOf(post.image) else emptyList() }
    var previewImageIndex by remember(post.id) { mutableStateOf<Int?>(null) }
    if (allImages.size > 1) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(allImages.size) { idx ->
                AsyncImage(
                    allImages[idx],
                    null,
                    Modifier
                        .size(width = 280.dp, height = 280.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { previewImageIndex = idx },
                    contentScale = ContentScale.Crop,
                )
            }
        }
    } else if (allImages.size == 1) {
        AsyncImage(
            allImages.first(),
            null,
            Modifier
                .fillMaxWidth()
                .heightIn(max = 420.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable { previewImageIndex = 0 },
            contentScale = ContentScale.Fit,
        )
    }
    previewImageIndex?.let { initialIdx ->
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { previewImageIndex = null },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        ) {
            val pagerState = rememberPagerState(
                initialPage = initialIdx.coerceIn(0, allImages.lastIndex.coerceAtLeast(0)),
                pageCount = { allImages.size },
            )
            Box(
                Modifier
                    .fillMaxSize()
                    .background(ComposeColor.Black)
                    .clickable { previewImageIndex = null },
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                ) { page ->
                    AsyncImage(
                        allImages[page],
                        null,
                        Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = ComposeColor(0x99000000),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(12.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable { previewImageIndex = null },
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Close, "Close image", tint = ComposeColor.White)
                    }
                }
            }
        }
    }
    post.attachedVideo?.let { video ->
        AttachedVideoCard(video) { onOpenVideo?.invoke(video) }
    }
    post.poll?.let { poll ->
        val hasVoted = poll.options.any { it.selected }
        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            poll.options.forEachIndexed { idx, opt ->
                val isCorrectChoice = poll.isQuiz && opt.isCorrect == true
                val isWrongSelected = poll.isQuiz && opt.selected && opt.isCorrect == false
                val borderColor = when {
                    hasVoted && isCorrectChoice -> ComposeColor(0xFF2E7D32)
                    hasVoted && isWrongSelected -> MaterialTheme.colorScheme.error
                    opt.selected -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.outlineVariant
                }
                OutlinedCard(
                    onClick = { onVotePoll?.invoke(idx) },
                    enabled = onVotePoll != null && (if (opt.selected) opt.unvoteAction != null else opt.voteAction != null),
                    border = androidx.compose.foundation.BorderStroke(if (opt.selected || (hasVoted && isCorrectChoice)) 1.5.dp else 1.dp, borderColor),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(Modifier.fillMaxWidth()) {
                        if (hasVoted && opt.voteRatio > 0f) {
                            Box(Modifier.matchParentSize()) {
                                Box(
                                    Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(opt.voteRatio.coerceIn(0f, 1f))
                                        .background(
                                            when {
                                                isCorrectChoice -> ComposeColor(0xFF2E7D32).copy(alpha = 0.22f)
                                                isWrongSelected -> MaterialTheme.colorScheme.error.copy(alpha = 0.22f)
                                                opt.selected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                                else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
                                            },
                                        ),
                                )
                            }
                        }
                        Row(
                            Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            if (opt.image.isNotBlank()) {
                                AsyncImage(
                                    opt.image,
                                    null,
                                    Modifier.size(48.dp).clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop,
                                )
                            }
                            Text(
                                opt.text,
                                Modifier.weight(1f),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (opt.selected) FontWeight.SemiBold else FontWeight.Normal,
                            )
                            if (hasVoted && opt.votePercentage.isNotBlank()) {
                                Text(
                                    opt.votePercentage,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (opt.selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
            if (poll.isQuiz && hasVoted) {
                val explanation = poll.options.firstOrNull { it.isCorrect == true && it.explanation.isNotBlank() }?.explanation
                    ?: poll.options.firstOrNull { it.explanation.isNotBlank() }?.explanation
                if (!explanation.isNullOrBlank()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Explanation", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                explanation,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
            if (poll.totalVotes.isNotBlank()) {
                Text(
                    poll.totalVotes,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ChannelTabletItem(item: FeedItem, modifier: Modifier = Modifier, click: () -> Unit) {
    Column(modifier.clickable(onClick = click)) {
        Box {
            VideoThumbImage(
                item,
                Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(MaterialTheme.colorScheme.surfaceVariant),
            )
            if (item.upcoming) {
                Surface(
                    color = ComposeColor(0xCC000000),
                    shape = RoundedCornerShape(4.dp),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
                ) {
                    Text(
                        text = safeUpcomingLabel(),
                        color = ComposeColor.White,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
        Text(item.title, Modifier.padding(start = 4.dp, end = 4.dp, top = 10.dp), style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        if (item.subtitle.isNotBlank()) {
            Spacer(Modifier.height(2.dp))
            VerifiedChannelName(
                item.subtitle,
                item.channelVerified,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
        if (item.published.isNotBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(
                item.published,
                Modifier.padding(start = 4.dp, end = 4.dp, bottom = 8.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private data class PendingCommunityItem(val comment: CommunityComment, val existingIds: Set<String>)

@Composable
private fun CommunityPostScreen(post: CommunityPost, channelName: String, channelAvatar: String, isOwnPost: Boolean = false, onOpenVideo: ((FeedItem) -> Unit)? = null, onPostUpdated: ((CommunityPost) -> Unit)? = null, onBack: () -> Unit) {
    var currentPost by remember(post.id) { mutableStateOf(post) }
    LaunchedEffect(post) { currentPost = post }
    var thread by remember(post.id) { mutableStateOf<CommunityPostThread?>(null) }
    var pendingComments by remember(post.id) { mutableStateOf<List<PendingCommunityItem>>(emptyList()) }
    var loading by remember(post.id) { mutableStateOf(true) }
    var posting by remember(post.id) { mutableStateOf(false) }
    var draft by remember(post.id) { mutableStateOf("") }
    var refreshKey by remember(post.id) { mutableIntStateOf(0) }
    var error by remember(post.id) { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    fun mergeThread(fresh: CommunityPostThread) {
        fun confirmation(pending: PendingCommunityItem): CommunityComment? = fresh.comments.firstOrNull { remote ->
            remote.id == pending.comment.id || (pending.comment.id.startsWith("local-") &&
                remote.id !in pending.existingIds && remote.text == pending.comment.text)
        }?.let { if (!it.isOwn && pending.comment.isOwn) it.copy(isOwn = true) else it }
        val confirmations = pendingComments.mapNotNull { pending -> confirmation(pending)?.let { pending.comment.id to it } }.toMap()
        pendingComments = pendingComments.filterNot { it.comment.id in confirmations }
        val freshById = fresh.comments.associateBy { it.id }
        val pendingById = pendingComments.associateBy { it.comment.id }
        val ordered = thread?.comments.orEmpty().mapNotNull { current ->
            confirmations[current.id] ?: freshById[current.id] ?: pendingById[current.id]?.comment
        }.toMutableList()
        val used = ordered.mapTo(mutableSetOf()) { it.id }
        fresh.comments.filterTo(ordered) { used.add(it.id) }
        pendingComments.map { it.comment }.filterTo(ordered) { used.add(it.id) }
        thread = fresh.copy(comments = ordered)
    }
    LaunchedEffect(post.id, refreshKey) {
        loading = true
        error = null
        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.communityPostThread(post.id) } }
            .onSuccess(::mergeThread)
            .onFailure { error = it.message ?: "Could not load this post" }
        loading = false
    }
    fun submitComment() {
        val params = thread?.createCommentParams ?: return
        val text = draft.trim()
        if (text.isEmpty() || posting) return
        posting = true
        error = null
        scope.launch {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.postCommunityComment(params, text) } }
                .onSuccess { comment ->
                    val existingIds = thread?.comments.orEmpty().mapTo(linkedSetOf()) { it.id }
                    pendingComments = (listOf(PendingCommunityItem(comment, existingIds)) + pendingComments)
                        .distinctBy { it.comment.id }
                    thread = thread?.copy(comments = (listOf(comment) + thread!!.comments).distinctBy { it.id })
                    draft = ""
                    scope.launch {
                        repeat(2) { attempt ->
                            delay(900L * (attempt + 1))
                            val fresh = runCatching { withContext(Dispatchers.IO) { YouTubeRepository.communityPostThread(post.id) } }.getOrNull()
                                ?: return@repeat
                            mergeThread(fresh)
                            if (pendingComments.none { it.comment.id == comment.id }) return@launch
                        }
                    }
                }
                .onFailure { error = it.message ?: "Could not publish the comment" }
            posting = false
        }
    }
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") }
            Text("Community post", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            IconButton(onClick = { refreshKey++ }, enabled = !loading) { Icon(Icons.Default.Refresh, "Reload comments") }
        }
        LazyColumn(Modifier.weight(1f), contentPadding = PaddingValues(bottom = 16.dp)) {
            item {
                Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        post.avatar.ifBlank { channelAvatar }.takeIf(String::isNotBlank)?.let { AsyncImage(it, null, Modifier.size(46.dp).clip(CircleShape), contentScale = ContentScale.Crop) }
                        Column {
                            Text(channelName.ifBlank { "YouTube channel" }, style = MaterialTheme.typography.titleMedium)
                            Text(post.published, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (currentPost.text.isNotBlank()) Text(currentPost.text, style = MaterialTheme.typography.bodyLarge)
                    CommunityPostMedia(
                        post = currentPost,
                        onOpenVideo = onOpenVideo,
                        onVotePoll = if (YouTubeRepository.signedIn()) { choiceIdx ->
                            scope.launch {
                                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.voteCommunityPoll(currentPost, choiceIdx) } }
                                    .onSuccess { updated ->
                                        currentPost = updated
                                        onPostUpdated?.invoke(updated)
                                    }
                                    .onFailure { error = it.message ?: "Could not vote" }
                            }
                        } else null,
                    )
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TextButton(
                            enabled = YouTubeRepository.signedIn(),
                            onClick = {
                                scope.launch {
                                    runCatching { withContext(Dispatchers.IO) { YouTubeRepository.reactToCommunityPost(currentPost, true) } }
                                        .onSuccess { updated ->
                                            currentPost = updated
                                            onPostUpdated?.invoke(updated)
                                        }
                                        .onFailure { error = it.message ?: "Could not update like" }
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            Icon(
                                Icons.Default.ThumbUp,
                                "Like post",
                                Modifier.size(18.dp),
                                tint = if (currentPost.isLiked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                currentPost.likes.ifBlank { "0 likes" },
                                color = if (currentPost.isLiked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                        IconButton(
                            enabled = YouTubeRepository.signedIn(),
                            onClick = {
                                scope.launch {
                                    runCatching { withContext(Dispatchers.IO) { YouTubeRepository.reactToCommunityPost(currentPost, false) } }
                                        .onSuccess { updated ->
                                            currentPost = updated
                                            onPostUpdated?.invoke(updated)
                                        }
                                        .onFailure { error = it.message ?: "Could not update dislike" }
                                }
                            },
                        ) {
                            Icon(
                                Icons.Default.ThumbDown,
                                "Dislike post",
                                Modifier.size(18.dp),
                                tint = if (currentPost.isDisliked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        if (currentPost.comments.isNotBlank()) {
                            Spacer(Modifier.weight(1f))
                            Text(currentPost.comments, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    HorizontalDivider()
                    Text("Comments", style = MaterialTheme.typography.titleMedium)
                }
            }
            if (loading) item { LinearProgressIndicator(Modifier.fillMaxWidth()) }
            error?.let { message -> item { Text(message, Modifier.padding(18.dp), color = MaterialTheme.colorScheme.error) } }
            if (!loading && thread?.comments?.isEmpty() == true) item { Text("No comments were returned.", Modifier.padding(18.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
            items(thread?.comments.orEmpty(), key = { it.id }) { comment ->
                CommunityCommentNode(post.id, comment, isOwnPost = isOwnPost) { changed ->
                    thread = thread?.copy(comments = if (changed == null) thread!!.comments.filterNot { it.id == comment.id }
                    else thread!!.comments.map { if (it.id == comment.id) changed else it })
                    pendingComments = if (changed == null) pendingComments.filterNot { it.comment.id == comment.id }
                    else pendingComments.map { if (it.comment.id == comment.id) it.copy(comment = changed) else it }
                }
            }
        }
        if (YouTubeRepository.signedIn()) {
            Surface(tonalElevation = 3.dp) {
                Column(Modifier.fillMaxWidth()) {
                MentionSuggestionsBar(draft, onTextChange = { draft = it }, Modifier.padding(horizontal = 10.dp))
                Row(Modifier.fillMaxWidth().padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AutoScrollOutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Add a comment") },
                        maxLines = 4,
                        enabled = !posting,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = androidx.compose.foundation.text.input.KeyboardActionHandler { submitComment() },
                    )
                    IconButton(
                        onClick = { submitComment() },
                        enabled = draft.isNotBlank() && !posting && thread?.createCommentParams != null,
                    ) { if (posting) CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp) else Icon(Icons.Default.Send, "Publish comment") }
                }
                }
            }
        }
    }
}

@Composable
private fun CommunityCommentNode(postId: String, comment: CommunityComment, isOwnPost: Boolean = false, onChanged: (CommunityComment?) -> Unit) {
    var showReplies by remember(comment.id) { mutableStateOf(false) }
    Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        if (comment.avatar.isNotBlank()) AsyncImage(comment.avatar, null, Modifier.size(38.dp).clip(CircleShape), contentScale = ContentScale.Crop)
        else Icon(Icons.Default.AccountCircle, null, Modifier.size(38.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(comment.author, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                CommunityCommentActions(postId, comment, isOwnPost = isOwnPost, onChanged = onChanged)
            }
            ExpandableCommentText(comment.text)
            if (comment.published.isNotBlank() || comment.creatorHeart) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (comment.published.isNotBlank()) Text(comment.published, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (comment.creatorHeart) CreatorHeartBadge(comment.creatorHeartAvatar)
                }
            }
            if (comment.replyCount > 0 || comment.repliesContinuation != null || comment.createReplyParams != null) {
                TextButton(onClick = { showReplies = true }) {
                    Text(if (comment.replyCount > 0) "View ${comment.replyCount} replies" else "View replies")
                }
            }
        }
    }
    if (showReplies) CommunityRepliesSheet(postId, comment, isOwnPost = isOwnPost, onParentChanged = onChanged, onDismiss = { showReplies = false })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommunityRepliesSheet(postId: String, parent: CommunityComment, isOwnPost: Boolean = false, onParentChanged: (CommunityComment?) -> Unit, onDismiss: () -> Unit) {
    var parentComment by remember(parent.id) { mutableStateOf(parent) }
    var replies by remember(parent.id) { mutableStateOf<List<CommunityComment>>(emptyList()) }
    var sessionReplies by remember(parent.id) { mutableStateOf<List<PendingCommunityItem>>(emptyList()) }
    var continuation by remember(parent.id) { mutableStateOf(parent.repliesContinuation) }
    var replyParams by remember(parent.id) { mutableStateOf(parent.createReplyParams) }
    var loading by remember(parent.id) { mutableStateOf(false) }
    var error by remember(parent.id) { mutableStateOf<String?>(null) }
    var draft by remember(parent.id) { mutableStateOf("") }
    var posting by remember(parent.id) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    fun mergeReplyPage(page: CommunityReplyPage, replace: Boolean) {
        fun confirmation(pending: PendingCommunityItem): CommunityComment? = page.replies.firstOrNull { remote ->
            pending.comment.id == remote.id || (pending.comment.id.startsWith("local-") &&
                remote.id !in pending.existingIds && remote.isOwn && pending.comment.text == remote.text)
        }
        val confirmations = sessionReplies.mapNotNull { pending -> confirmation(pending)?.let { pending.comment.id to it } }.toMap()
        sessionReplies = sessionReplies.filterNot { it.comment.id in confirmations }
        val serverById = page.replies.associateBy { it.id }
        val pendingById = sessionReplies.associateBy { it.comment.id }
        val ordered = replies.mapNotNull { current ->
            confirmations[current.id] ?: serverById[current.id] ?: pendingById[current.id]?.comment
        }.toMutableList()
        val used = ordered.mapTo(mutableSetOf()) { it.id }
        page.replies.filterTo(ordered) { used.add(it.id) }
        sessionReplies.map { it.comment }.filterTo(ordered) { used.add(it.id) }
        replies = ordered
        continuation = page.continuation
        replyParams = replyParams ?: page.createReplyParams
    }

    fun loadMore(token: String, replace: Boolean = false) {
        if (loading) return
        loading = true
        error = null
        continuation = null
        scope.launch {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.communityRepliesPage(token) } }
                .onSuccess { page -> mergeReplyPage(page, replace) }
                .onFailure { failure -> continuation = token; error = failure.message ?: "Could not load replies" }
            loading = false
        }
    }

    suspend fun fetchFreshThread(): Pair<CommunityComment, CommunityReplyPage?> {
        val freshParent = withContext(Dispatchers.IO) {
            YouTubeRepository.communityPostThread(postId).comments.firstOrNull { it.id == parent.id }
        } ?: error("YouTube did not return this comment")
        val token = freshParent.repliesContinuation
        val page = token?.let { withContext(Dispatchers.IO) { YouTubeRepository.communityRepliesPage(it) } }
        return freshParent to page
    }

    fun applyFreshThread(freshParent: CommunityComment, page: CommunityReplyPage?) {
        parentComment = freshParent.copy(
            replyCount = maxOf(freshParent.replyCount, parentComment.replyCount, replies.size),
            createReplyParams = freshParent.createReplyParams ?: parentComment.createReplyParams,
            repliesContinuation = freshParent.repliesContinuation ?: parentComment.repliesContinuation,
        )
        replyParams = parentComment.createReplyParams ?: replyParams
        onParentChanged(parentComment)
        page?.let { mergeReplyPage(it, replace = true) }
    }

    fun refreshReplies() {
        if (loading) return
        loading = true
        error = null
        scope.launch {
            runCatching { fetchFreshThread() }
                .onSuccess { (freshParent, page) -> applyFreshThread(freshParent, page) }
                .onFailure { error = it.message ?: "Could not reload replies" }
            loading = false
        }
    }

    val outerOpenChannel = LocalOpenChannel.current
    val replyFocus = remember(parent.id) { FocusRequester() }
    LaunchedEffect(parent.id) { continuation?.let { loadMore(it) } }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalOpenChannel provides outerOpenChannel?.let { open ->
            { chUrl -> onDismiss(); open(chUrl) }
        }) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Close replies") }
            Text("Replies", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            IconButton(onClick = { refreshReplies() }, enabled = !loading) { Icon(Icons.Default.Refresh, "Reload replies") }
        }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        HorizontalDivider()
        if (YouTubeRepository.signedIn()) {
            MentionSuggestionsBar(draft, onTextChange = { draft = it }, Modifier.padding(horizontal = 16.dp))
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                AutoScrollOutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it; error = null },
                    modifier = Modifier.weight(1f).focusRequester(replyFocus),
                    placeholder = { Text(if (replyParams == null) "Replying is unavailable" else "Add a reply") },
                    enabled = replyParams != null && !posting,
                    maxLines = 4,
                )
                Spacer(Modifier.width(8.dp))
                Button(enabled = replyParams != null && draft.isNotBlank() && !posting, onClick = {
                    val params = replyParams ?: return@Button
                    val text = draft.trim()
                    posting = true
                    scope.launch {
                        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.postCommunityReply(params, text) } }
                            .onSuccess { reply ->
                                val existingIds = replies.mapTo(linkedSetOf()) { it.id }
                                sessionReplies = (listOf(PendingCommunityItem(reply, existingIds)) + sessionReplies)
                                    .distinctBy { it.comment.id }
                                replies = (listOf(reply) + replies).distinctBy { it.id }
                                parentComment = parentComment.copy(replyCount = maxOf(parentComment.replyCount + 1, replies.size))
                                onParentChanged(parentComment)
                                draft = ""
                                // Create responses often omit edit/delete commands. Reconcile
                                // briefly with the authenticated thread until its confirmed row
                                // replaces the optimistic one; the reply stays visible meanwhile.
                                scope.launch {
                                    repeat(2) { attempt ->
                                        delay(900L * (attempt + 1))
                                        val fresh = runCatching { fetchFreshThread() }.getOrNull() ?: return@repeat
                                        applyFreshThread(fresh.first, fresh.second)
                                        if (replies.any { it.id == reply.id && it.updateParams != null }) return@launch
                                    }
                                }
                            }
                            .onFailure { error = it.message ?: "Could not post reply" }
                        posting = false
                    }
                }) { if (posting) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Reply") }
            }
            HorizontalDivider()
        }
        LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
            item(key = "parent_${parentComment.id}") {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    CommunityReplyRow(postId, parentComment) { changed ->
                        if (changed == null) {
                            onParentChanged(null)
                            onDismiss()
                        } else {
                            parentComment = changed
                            onParentChanged(changed)
                        }
                    }
                }
                HorizontalDivider()
            }
            items(replies, key = { it.id }) { reply ->
                CommunityReplyRow(
                    postId = postId,
                    comment = reply,
                    isOwnPost = isOwnPost,
                    onReply = if (replyParams != null && YouTubeRepository.signedIn()) {
                        { handle ->
                            draft = "@${handle.trim().removePrefix("@")} "
                            scope.launch { runCatching { replyFocus.requestFocus() } }
                        }
                    } else null,
                ) { changed ->
                    replies = if (changed == null) replies.filterNot { it.id == reply.id }
                    else replies.map { if (it.id == reply.id) changed else it }
                    sessionReplies = if (changed == null) sessionReplies.filterNot { it.comment.id == reply.id }
                    else sessionReplies.map { if (it.comment.id == reply.id) it.copy(comment = changed) else it }
                }
            }
            item {
                if (continuation != null && error == null && !loading) LaunchedEffect(continuation) { continuation?.let { loadMore(it) } }
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    when {
                        loading -> CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 3.dp)
                        error != null && continuation != null -> TextButton(onClick = { continuation?.let { loadMore(it) } }) { Text("Retry loading replies") }
                        error != null -> Text(error.orEmpty(), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun CommunityReplyRow(postId: String, comment: CommunityComment, isOwnPost: Boolean = false, onReply: ((String) -> Unit)? = null, onChanged: (CommunityComment?) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (comment.avatar.isNotBlank()) AsyncImage(comment.avatar, null, Modifier.size(34.dp).clip(CircleShape), contentScale = ContentScale.Crop)
        else Icon(Icons.Default.Person, null, Modifier.size(34.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(comment.author, Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                CommunityCommentActions(postId, comment, isOwnPost = isOwnPost, onChanged = onChanged)
            }
            ExpandableCommentText(comment.text)
            if (comment.published.isNotBlank() || comment.creatorHeart || (onReply != null && !comment.id.startsWith("local-"))) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (comment.published.isNotBlank()) Text(comment.published, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (comment.creatorHeart) CreatorHeartBadge(comment.creatorHeartAvatar)
                    if (onReply != null && !comment.id.startsWith("local-")) {
                        TextButton(
                            onClick = { onReply(comment.author) },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        ) { Text("Reply", style = MaterialTheme.typography.labelMedium) }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommunityCommentActions(postId: String, comment: CommunityComment, isOwnPost: Boolean = false, onChanged: (CommunityComment?) -> Unit) {
    val canDeleteAsPostOwner = isOwnPost && !comment.id.startsWith("local-") && YouTubeRepository.signedIn()
    val canModRemove = !comment.isOwn && !canDeleteAsPostOwner && !comment.moderateRemoveAction.isNullOrBlank() && !comment.id.startsWith("local-") && YouTubeRepository.signedIn()
    val canHideUser = !comment.isOwn && !comment.hideUserAction.isNullOrBlank() && !comment.id.startsWith("local-") && YouTubeRepository.signedIn()
    val canReport = !comment.isOwn && !comment.reportParams.isNullOrBlank() && YouTubeRepository.signedIn()
    val canToggleHeart = YouTubeRepository.signedIn() && !comment.id.startsWith("local-") &&
        (if (comment.creatorHeart) !comment.unheartAction.isNullOrBlank() else !comment.heartAction.isNullOrBlank())
    if (!comment.isOwn && !canDeleteAsPostOwner && !canModRemove && !canHideUser && !canReport && !canToggleHeart) return
    val syncing = comment.id.startsWith("local-")
    var menu by remember(comment.id) { mutableStateOf(false) }
    var editing by remember(comment.id) { mutableStateOf(false) }
    var confirmingDelete by remember(comment.id) { mutableStateOf(false) }
    var confirmingModRemove by remember(comment.id) { mutableStateOf(false) }
    var confirmingHideUser by remember(comment.id) { mutableStateOf(false) }
    var reporting by remember(comment.id) { mutableStateOf(false) }
    var editText by remember(comment.id, comment.text) { mutableStateOf(comment.text) }
    var working by remember(comment.id) { mutableStateOf(false) }
    var error by remember(comment.id) { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    if (reporting && comment.reportParams != null) {
        ReportContentDialog(comment.reportParams, comment.reportFlowType, comment.id, onDismiss = { reporting = false })
    }

    Box {
        IconButton(onClick = { menu = true }, enabled = !working) { Icon(Icons.Default.MoreVert, "Comment actions") }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            if (syncing) DropdownMenuItem(
                text = { Text("Syncing with YouTube…") },
                onClick = {},
                enabled = false,
            )
            if (canToggleHeart) DropdownMenuItem(
                text = { Text(if (comment.creatorHeart) "Remove heart" else "Heart comment") },
                leadingIcon = { Icon(if (comment.creatorHeart) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = if (comment.creatorHeart) ComposeColor(0xFFFF0033) else LocalContentColor.current) },
                onClick = {
                    menu = false
                    working = true
                    error = null
                    val targetHeart = !comment.creatorHeart
                    scope.launch {
                        runCatching {
                            withContext(Dispatchers.IO) {
                                YouTubeRepository.toggleCreatorHeart(targetHeart, comment.heartAction, comment.unheartAction)
                            }
                        }.onSuccess { nextHeart ->
                            val nextAvatar = if (nextHeart) {
                                comment.creatorHeartAvatar.ifBlank {
                                    withContext(Dispatchers.IO) { YouTubeRepository.currentAccountProfile()?.avatarUrl.orEmpty() }
                                }
                            } else comment.creatorHeartAvatar
                            onChanged(comment.copy(creatorHeart = nextHeart, creatorHeartAvatar = nextAvatar))
                        }.onFailure { error = it.message ?: "Failed to update heart" }
                        working = false
                    }
                },
            )
            if (comment.updateParams != null) DropdownMenuItem(
                text = { Text("Edit") },
                leadingIcon = { Icon(Icons.Default.Edit, null) },
                onClick = { menu = false; editText = comment.text; error = null; editing = true },
            )
            if (!syncing && (comment.isOwn || canDeleteAsPostOwner)) DropdownMenuItem(
                text = { Text("Delete") },
                leadingIcon = { Icon(Icons.Default.Delete, null) },
                onClick = { menu = false; error = null; confirmingDelete = true },
            )
            if (canModRemove) DropdownMenuItem(
                text = { Text("Remove") },
                leadingIcon = { Icon(Icons.Default.Delete, null) },
                onClick = { menu = false; error = null; confirmingModRemove = true },
            )
            if (canHideUser) DropdownMenuItem(
                text = { Text("Hide user from channel") },
                leadingIcon = { Icon(Icons.Default.Block, null) },
                onClick = { menu = false; error = null; confirmingHideUser = true },
            )
            if (canReport) DropdownMenuItem(
                text = { Text("Report") },
                leadingIcon = { Icon(Icons.Default.Flag, null) },
                onClick = { menu = false; reporting = true },
            )
        }
    }

    if (confirmingModRemove) AlertDialog(
        onDismissRequest = { if (!working) confirmingModRemove = false },
        title = { Text("Hold for review") },
        text = { Column {
            Text("This comment will be held for review in YouTube Studio.")
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        } },
        dismissButton = { TextButton(onClick = { confirmingModRemove = false }, enabled = !working) { Text("Cancel") } },
        confirmButton = { Button(onClick = {
            val action = comment.moderateRemoveAction ?: return@Button
            working = true
            scope.launch {
                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.performCommentModerationAction(action) } }
                    .onSuccess { confirmingModRemove = false; onChanged(null) }
                    .onFailure { error = it.message ?: "Could not remove comment" }
                working = false
            }
        }, enabled = !working) {
            if (working) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Remove")
        } },
    )

    if (confirmingHideUser) AlertDialog(
        onDismissRequest = { if (!working) confirmingHideUser = false },
        title = { Text("Hide user") },
        text = { Column {
            Text("Hide this comment and all future comments from this user on the channel?")
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        } },
        dismissButton = { TextButton(onClick = { confirmingHideUser = false }, enabled = !working) { Text("Cancel") } },
        confirmButton = { Button(onClick = {
            val action = comment.hideUserAction ?: return@Button
            working = true
            scope.launch {
                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.performCommentModerationAction(action) } }
                    .onSuccess { confirmingHideUser = false; onChanged(null) }
                    .onFailure { error = it.message ?: "Could not hide user" }
                working = false
            }
        }, enabled = !working) {
            if (working) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Hide user")
        } },
    )

    if (editing) AlertDialog(
        onDismissRequest = { if (!working) editing = false },
        title = { Text(if (comment.updateIsReply) "Edit reply" else "Edit comment") },
        text = { Column {
            OutlinedTextField(editText, { editText = it; error = null }, enabled = !working, minLines = 2, maxLines = 6)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        } },
        dismissButton = { TextButton(onClick = { editing = false }, enabled = !working) { Text("Cancel") } },
        confirmButton = { Button(onClick = {
            working = true
            scope.launch {
                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.updateCommunityComment(comment, editText) } }
                    .onSuccess { updated -> onChanged(updated); editing = false }
                    .onFailure { error = it.message ?: "Could not edit comment" }
                working = false
            }
        }, enabled = editText.isNotBlank() && editText.trim() != comment.text && !working) {
            if (working) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Save")
        } },
    )

    if (confirmingDelete) AlertDialog(
        onDismissRequest = { if (!working) confirmingDelete = false },
        title = { Text(if (comment.updateIsReply) "Delete reply?" else "Delete comment?") },
        text = { Column {
            Text("This permanently removes it from YouTube.")
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        } },
        dismissButton = { TextButton(onClick = { confirmingDelete = false }, enabled = !working) { Text("Cancel") } },
        confirmButton = { Button(onClick = {
            working = true
            scope.launch {
                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.deleteCommunityComment(postId, comment, allowModeration = isOwnPost) } }
                    .onSuccess { confirmingDelete = false; onChanged(null) }
                    .onFailure { error = it.message ?: "Could not delete comment" }
                working = false
            }
        }, enabled = !working) {
            if (working) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Delete")
        } },
    )
}

@Composable
private fun ShelfShortsPlayer(
    activity: MainActivity,
    shorts: List<FeedItem>,
    initialIndex: Int,
    codec: CodecChoice,
    audioCodec: AudioCodecChoice,
    quality: QualityChoice,
    onPlayer: (ExoPlayer) -> Unit,
    onOpenChannel: (String) -> Unit,
) {
    val pager = rememberPagerState(
        initialPage = initialIndex.coerceIn(0, shorts.lastIndex.coerceAtLeast(0)),
        pageCount = { shorts.size },
    )
    val preBuffer = PlaybackPreferences.shortsPreBuffer
    val shortsTransport = PlaybackPreferences.vodTransport
    LaunchedEffect(pager.currentPage, shorts.size, preBuffer, shortsTransport) {
        if (!preBuffer || shorts.isEmpty()) return@LaunchedEffect
        val start = (pager.currentPage + 2).coerceAtMost(shorts.size)
        val end = (pager.currentPage + 10).coerceAtMost(shorts.lastIndex)
        if (start > end) return@LaunchedEffect
        delay(1_500)
        for (idx in start..end) {
            val upcomingId = shorts[idx].id
            withContext(Dispatchers.IO) {
                runCatching {
                    if (shortsTransport == VodTransport.SABR) YouTubeRepository.sabrPlaybackInfo(upcomingId)
                    else YouTubeRepository.visionOsVodPlayback(upcomingId)
                }
            }
        }
    }
    VerticalPager(state = pager, beyondViewportPageCount = if (preBuffer) 1 else 0, modifier = Modifier.fillMaxSize()) { page ->
        ShortPlayer(
            activity = activity,
            item = shorts[page],
            active = page == pager.currentPage,
            preload = preBuffer && page == pager.currentPage + 1,
            codec = codec,
            audioCodec = audioCodec,
            quality = quality,
            onPlayer = onPlayer,
            reserveDetailsBackSpace = true,
            onOpenChannel = onOpenChannel,
        )
    }
}

@Composable
private fun ShortsScreen(activity: MainActivity, codec: CodecChoice, audioCodec: AudioCodecChoice, quality: QualityChoice, onPlayer: (ExoPlayer) -> Unit, openVideo: (String) -> Unit, onPlayerMode: (Boolean) -> Unit) {
    var shorts by remember { mutableStateOf<List<FeedItem>>(emptyList()) }
    var error by remember { mutableStateOf<String?>(null) }
    var channelUrl by remember { mutableStateOf<String?>(null) }
    var loadingMore by remember { mutableStateOf(false) }
    if (channelUrl != null) {
        ChannelScreen(activity, channelUrl!!, codec, audioCodec, quality, onPlayer, { url, _, _ -> openVideo(url) }) { channelUrl = null }
        return
    }
    LaunchedEffect(Unit) {
        onPlayerMode(false)
        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.shorts() } }
            .onSuccess { shorts = it; if (it.isEmpty()) error = "YouTube did not return Shorts" }
            .onFailure { if (!it.isExpectedCancellation()) error = it.message }
    }
    if (shorts.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (error == null) CircularProgressIndicator() else Text(error.orEmpty(), color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(24.dp))
        }
        return
    }
    val pager = rememberPagerState(pageCount = { shorts.size })
    LaunchedEffect(pager) {
        snapshotFlow { pager.currentPage to shorts.size }.collect { (page, _) ->
            val lookahead = if (PlaybackPreferences.shortsEarlierList) 15 else 1
            if (page < shorts.lastIndex - lookahead || loadingMore) return@collect
            loadingMore = true
            var attempts = 0
            while (pager.currentPage >= shorts.lastIndex - lookahead && attempts < 4) {
                val before = shorts.size
                val more = runCatching { withContext(Dispatchers.IO) { YouTubeRepository.shortsContinuation() } }
                    .onFailure { AppLog.failure("shorts UI continuation", it) }
                    .getOrDefault(emptyList())
                val wasAtEnd = pager.currentPage == before - 1
                if (more.isNotEmpty()) shorts = (shorts + more).distinctBy { it.id }
                if (shorts.size > before) {
                    attempts = 0
                    if (wasAtEnd) {
                        pager.animateScrollToPage(before)
                    }
                } else {
                    attempts++
                    delay(750L * attempts)
                }
            }
            loadingMore = false
        }
    }
    val preBuffer = PlaybackPreferences.shortsPreBuffer
    VerticalPager(state = pager, beyondViewportPageCount = if (preBuffer) 2 else 1, modifier = Modifier.fillMaxSize()) { page ->
        ShortPlayer(activity, shorts[page], page == pager.currentPage, preload = (preBuffer && page == pager.currentPage + 1) || page == pager.currentPage - 1, codec = codec, audioCodec = audioCodec, quality = quality, onPlayer = onPlayer,
            waitingForNext = loadingMore && page == pager.currentPage && page == shorts.lastIndex) { channelUrl = it }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ShortPlayer(activity: MainActivity, item: FeedItem, active: Boolean, preload: Boolean = false, codec: CodecChoice, audioCodec: AudioCodecChoice, quality: QualityChoice, onPlayer: (ExoPlayer) -> Unit, waitingForNext: Boolean = false, reserveDetailsBackSpace: Boolean = false, onOpenChannel: (String) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val currentActive by rememberUpdatedState(active)
    DisposableEffect(activity, active) {
        if (active) activity.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            if (active) activity.window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }
    val player = remember(item.id) { PlayerFactory.bufferedPlayer(context).apply { repeatMode = Player.REPEAT_MODE_ONE } }
    var streams by remember(item.id) { mutableStateOf<List<PlayerChoice>>(emptyList()) }
    var selected by remember(item.id) { mutableStateOf<PlayerChoice?>(null) }
    var audio by remember(item.id) { mutableStateOf<PlayerChoice?>(null) }
    var audioTracks by remember(item.id) { mutableStateOf<List<PlayerChoice>>(emptyList()) }
    var sabrPlayback by remember(item.id) { mutableStateOf<SabrPlaybackInfo?>(null) }
    var visionOsPlayback by remember(item.id) { mutableStateOf<VisionOsVodPlayback?>(null) }
    val vodTransport = PlaybackPreferences.vodTransport
    val liveTransport = PlaybackPreferences.effectiveLiveTransport()
    val preferredAudioCodec = audioCodec
    var shortMetadata by remember(item.id) { mutableStateOf<VideoDetails?>(YouTubeRepository.videoDetails(item.id)) }
    var speed by remember { mutableFloatStateOf(1f) }
    var expandedTitle by remember { mutableStateOf(false) }
    
    var showComments by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showSavePlaylist by remember(item.id) { mutableStateOf(false) }
    var shortReportTarget by remember(item.id) { mutableStateOf<Triple<String, String, String>?>(null) }
    var error by remember(item.id) { mutableStateOf<String?>(null) }
    var hasStartedPlayback by remember(item.id) { mutableStateOf(false) }
    var shortLoadMessage by remember(item.id) { mutableStateOf<String?>(null) }
    var showPlayPauseIndicator by remember { mutableStateOf(false) }
    var lastActionWasPlay by remember { mutableStateOf(false) }
    var indicatorKey by remember { mutableIntStateOf(0) }
    var interactions by remember(item.id) { mutableStateOf(VideoInteractionState()) }
    var shortPosition by remember(item.id) { mutableLongStateOf(0L) }
    var shortBufferedPosition by remember(item.id) { mutableLongStateOf(0L) }
    var shortDuration by remember(item.id) { mutableLongStateOf(0L) }
    LaunchedEffect(player, active) {
        if (!active) return@LaunchedEffect
        while (true) {
            val pos = player.currentPosition.coerceAtLeast(0L)
            shortPosition = pos
            shortBufferedPosition = player.bufferedPosition.coerceAtLeast(pos)
            shortDuration = player.duration.takeIf { it > 0L } ?: (shortMetadata?.durationSeconds?.times(1_000L) ?: 0L)
            delay(250)
        }
    }
    var interactionBusy by remember(item.id) { mutableStateOf(false) }

    LaunchedEffect(item.id) {
        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.videoInteractions(item.id) } }
            .onSuccess { interactions = it }
            .onFailure { AppLog.failure("shorts interactions video=${item.id}", it) }
    }
    LaunchedEffect(item.id, expandedTitle) {
        if (!expandedTitle && cleanChannelDisplayName(item.subtitle) != null && (shortMetadata?.authorAvatar?.isNotBlank() == true || item.channelThumbnail.isNotBlank())) return@LaunchedEffect
        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.refreshVideoDetails(item.id) } }
            .onSuccess { shortMetadata = it }
            .onFailure { AppLog.failure("shorts details video=${item.id}", it) }
    }
    fun toggleLike() {
        if (interactionBusy) return
        val next = if (interactions.rating == VideoRating.LIKE) VideoRating.NONE else VideoRating.LIKE
        val previous = interactions
        val updatedLikes = optimisticLikeText(previous.likeText, previous.rating, next)
        interactionBusy = true
        scope.launch {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.rateVideo(item.id, next) } }
                .onSuccess { interactions = previous.copy(rating = next, likeText = updatedLikes) }
                .onFailure { AppLog.failure("shorts rating video=${item.id}", it); android.widget.Toast.makeText(context, it.message ?: "Could not update like", android.widget.Toast.LENGTH_SHORT).show() }
            interactionBusy = false
        }
    }

    LaunchedEffect(item.id) {
        PlaybackLoadStatus.message.collect { status ->
            val allowBackoffAfterStart = PlaybackPreferences.showSabrBackoffDuringBuffering &&
                status?.text?.startsWith("SABR requested backoff") == true
            if (status?.mediaId == item.id &&
                (!hasStartedPlayback || allowBackoffAfterStart)) {
                shortLoadMessage = status.text
            } else if (shortLoadMessage?.startsWith("SABR requested backoff") == true) {
                shortLoadMessage = null
            }
        }
    }

    fun play(stream: PlayerChoice) {
        val sabr = sabrPlayback
        val visionOs = visionOsPlayback
        val activeTransport = if (stream.isLive) liveTransport else vodTransport
        val source = if (visionOs != null && activeTransport == VodTransport.HLS && visionOs.hlsManifestUrl.isNotBlank()) {
            val lang = audio?.audioTrackId?.substringBefore('.')?.takeIf(String::isNotBlank)
            player.trackSelectionParameters = player.trackSelectionParameters.buildUpon().clearVideoSizeConstraints().build()
            HlsHeroMediaFactory.create(context, item.id, visionOs.hlsManifestUrl, stream.isLive, stream.height, lang, visionOs.durationMs)
        } else if (visionOs != null && activeTransport == VodTransport.DASH && (stream.visionOsFormat != null || visionOs.dashManifestUrl.isNotBlank())) {
            val lang = audio?.audioTrackId?.substringBefore('.')?.takeIf(String::isNotBlank)
            player.trackSelectionParameters = player.trackSelectionParameters.buildUpon().clearVideoSizeConstraints().build()
            ClassicDashMediaFactory.create(context, visionOs, stream.visionOsFormat, audio?.visionOsFormat, stream.height, lang)
        } else if (sabr != null && stream.sabrFormat != null && audio?.sabrFormat != null) {
            player.trackSelectionParameters = player.trackSelectionParameters.buildUpon().clearVideoSizeConstraints().build()
            SabrMediaFactory.create(sabr, stream.sabrFormat, audio!!.sabrFormat!!,
                sabrDataSourceFactory(sabr.serverAbrStreamingUrl), showStatus = currentActive)
        } else {
            player.trackSelectionParameters = player.trackSelectionParameters.buildUpon().clearVideoSizeConstraints().build()
            val video = ProgressiveMediaSource.Factory(videoDataSourceFactory(stream.url)).createMediaSource(MediaItem.fromUri(stream.url))
            if (stream.videoOnly && audio != null) MergingMediaSource(true, video,
                ProgressiveMediaSource.Factory(videoDataSourceFactory(audio!!.url)).createMediaSource(MediaItem.fromUri(audio!!.url))) else video
        }
        player.setMediaSource(source); player.prepare(); player.setPlaybackSpeed(speed); player.playWhenReady = currentActive
        selected = stream
    }
    val prioritizeQualityOverCodec = PlaybackPreferences.prioritizeQualityOverCodec
    val shouldLoad = active || preload
    LaunchedEffect(player, active) {
        if (active) {
            onPlayer(player)
            if (player.currentPosition > 0L) {
                player.seekTo(0L)
            }
            player.playWhenReady = true
            if (player.playbackState == Player.STATE_READY && !player.isPlaying) {
                player.play()
            }
        } else {
            player.playWhenReady = false
            player.pause()
        }
    }
    LaunchedEffect(item.id, shouldLoad, codec, preferredAudioCodec, quality, prioritizeQualityOverCodec, vodTransport, liveTransport) {
        if (!shouldLoad) {
            player.stop()
            player.clearMediaItems()
            return@LaunchedEffect
        }
        if (!currentActive) delay(400)
        hasStartedPlayback = false
        if (currentActive) PlaybackLoadStatus.beginInitialLoad(item.id)
        streams = emptyList(); audioTracks = emptyList(); selected = null; audio = null; sabrPlayback = null; visionOsPlayback = null; error = null
        var useSabrPath = vodTransport == VodTransport.SABR
        if (!useSabrPath) {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.visionOsVodPlayback(item.id) } }.onSuccess { extracted ->
                shortMetadata = YouTubeRepository.videoDetails(item.id)
                val activeTransport = if (extracted.isLive) liveTransport else vodTransport
                if (activeTransport == VodTransport.SABR) {
                    useSabrPath = true
                } else if (activeTransport == VodTransport.HLS) {
                    if (extracted.hlsManifestUrl.isBlank()) {
                        error = "VISIONOS returned no HLS manifest for this Short"
                    } else {
                        visionOsPlayback = extracted
                        audioTracks = dedupeAudioChoices(extracted.formats.filter { it.audio }.map {
                            PlayerChoice(extracted.hlsManifestUrl, it.codec, 0, 0, it.bitrate, false, it.audioTrackName, it.audioTrackId, it.originalAudio, visionOsFormat = it, isLive = extracted.isLive)
                        })
                        audio = selectAudioStream(audioTracks, preferredAudioCodec)
                        val hlsChoices = extracted.formats.filter { !it.audio && it.height > 0 }.map {
                            PlayerChoice(extracted.hlsManifestUrl, it.codec, it.height, it.fps, it.bitrate, false, isLive = extracted.isLive)
                        }.distinctBy { "${it.height}-${it.fps}-${it.codec}" }.sortedByDescending { it.height }
                        streams = hlsChoices.ifEmpty {
                            listOf(PlayerChoice(extracted.hlsManifestUrl, "HLS", 0, 0, 0, false, isLive = extracted.isLive))
                        }
                        selectVideoStream(streams, codec, quality, prioritizeQualityOverCodec)?.let { stream -> error = null; play(stream) }
                        AppLog.event("shorts VISIONOS HLS video=${item.id} isLive=${extracted.isLive} streams=${streams.size} audio=${audioTracks.size}")
                    }
                } else if (activeTransport == VodTransport.DASH) {
                    if (extracted.isLive && extracted.dashManifestUrl.isNotBlank()) {
                        visionOsPlayback = extracted
                        audioTracks = dedupeAudioChoices(extracted.formats.filter { it.audio }.map {
                            PlayerChoice(extracted.dashManifestUrl, it.codec, 0, 0, it.bitrate, false, it.audioTrackName, it.audioTrackId, it.originalAudio, isLive = true)
                        })
                        audio = selectAudioStream(audioTracks, preferredAudioCodec)
                        val dashChoices = extracted.formats.filter { !it.audio && it.height > 0 }.map {
                            PlayerChoice(extracted.dashManifestUrl, it.codec, it.height, it.fps, it.bitrate, false, isLive = true)
                        }.distinctBy { "${it.height}-${it.fps}-${it.codec}" }.sortedByDescending { it.height }
                        streams = dashChoices.ifEmpty {
                            listOf(PlayerChoice(extracted.dashManifestUrl, "DASH", 0, 0, 0, false, isLive = true))
                        }
                        selectVideoStream(streams, codec, quality, prioritizeQualityOverCodec)?.let { stream -> error = null; play(stream) }
                        AppLog.event("shorts VISIONOS live DASH video=${item.id} streams=${streams.size} audio=${audioTracks.size}")
                    } else {
                        val dashFormats = extracted.formats.filter { it.indexEnd > 0L && it.initEnd >= 0L }
                        val dashAudio = dedupeAudioChoices(dashFormats.filter { it.audio }.map {
                            PlayerChoice(it.url, it.codec, 0, 0, it.bitrate, false, it.audioTrackName, it.audioTrackId, it.originalAudio, visionOsFormat = it, isLive = extracted.isLive)
                        })
                        val dashVideo = dashFormats.filter { !it.audio && it.height > 0 }.map {
                            PlayerChoice(it.url, it.codec, it.height, it.fps, it.bitrate, true, visionOsFormat = it, isLive = extracted.isLive)
                        }.distinctBy { "${it.height}-${it.fps}-${it.codec}" }.sortedByDescending { it.height }
                        if (dashVideo.isEmpty() || dashAudio.isEmpty()) {
                            error = if (extracted.isLive) "ANDROID_VR returned no DASH manifest for this live Short" else "VISIONOS returned no DASH formats for this Short"
                        } else {
                            visionOsPlayback = extracted
                            audioTracks = dashAudio
                            audio = selectAudioStream(audioTracks, preferredAudioCodec)
                            streams = dashVideo
                            selectVideoStream(streams, codec, quality, prioritizeQualityOverCodec)?.let { stream -> error = null; play(stream) }
                            AppLog.event("shorts VISIONOS DASH video=${item.id} videoStreams=${streams.size} audioStreams=${audioTracks.size}")
                        }
                    }
                }
            }.onFailure {
                AppLog.failure("shorts VISIONOS VOD video=${item.id}", it)
                error = it.message ?: "VISIONOS playback failed"
            }
        }
        if (useSabrPath && streams.isEmpty()) {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.sabrPlaybackInfo(item.id) } }.onSuccess { playback ->
                sabrPlayback = playback
                audioTracks = playback.formats.filter { it.audio }.map {
                    PlayerChoice(playback.serverAbrStreamingUrl, it.codec, 0, 0, it.bitrate,
                        false, it.audioTrackName, it.audioTrackId, it.originalAudio, it)
                }
                audio = selectAudioStream(audioTracks, preferredAudioCodec)
                streams = playback.formats.filter { !it.audio && it.height > 0 }.map {
                    PlayerChoice(playback.serverAbrStreamingUrl, it.codec, it.height, it.fps,
                        it.bitrate, true, sabrFormat = it)
                }.distinctBy { "${it.height}-${it.fps}-${it.codec}" }.sortedByDescending { it.height }
                selectVideoStream(streams, codec, quality, prioritizeQualityOverCodec)?.let { stream -> error = null; play(stream) }
                shortMetadata = YouTubeRepository.videoDetails(item.id)
                AppLog.event("shorts SABR primary video=${item.id} videoStreams=${streams.size} audioStreams=${audioTracks.size}")
            }.onFailure { AppLog.failure("shorts SABR primary video=${item.id}", it) }
        }
        if (useSabrPath && streams.isEmpty()) {
            val extracted = runCatching { withContext(Dispatchers.IO) { YouTubeRepository.playerStreams(item.id) } }
            extracted.onSuccess { result ->
                audioTracks = result.filter { it.audio }.map { PlayerChoice(it.url, it.codec, 0, 0, it.bitrate, false, it.audioTrackName, it.audioTrackId, it.originalAudio) }
                audio = selectAudioStream(audioTracks, preferredAudioCodec)
                streams = result.filter { !it.audio && it.height > 0 }.map { PlayerChoice(it.url, it.codec, it.height, it.fps, it.bitrate, it.videoOnly) }
                    .distinctBy { "${it.height}-${it.fps}-${it.codec}" }.sortedByDescending { it.height }
                selectVideoStream(streams, codec, quality, prioritizeQualityOverCodec)?.let { stream -> error = null; play(stream) }
            }.onFailure { if (streams.isEmpty()) error = it.message }
        }
    }
    LaunchedEffect(active, selected) {
        if (active && selected != null) {
            player.playWhenReady = true
            player.play()
        } else if (!active) player.pause()
    }
    LaunchedEffect(active, item.id) {
        if (!active) return@LaunchedEffect
        var last = 0L
        while (true) {
            delay(if (last == 0L) 1_500 else 10_000)
            val current = player.currentPosition.coerceAtLeast(0L)
            if (player.isPlaying && current > last) {
                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.reportPlayback(item.id, last, current) } }
                last = current
            }
        }
    }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, player) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_PAUSE || event == androidx.lifecycle.Lifecycle.Event.ON_STOP) {
                player.pause()
            } else if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                if (currentActive) {
                    player.play()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        val playbackListener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying) {
                    hasStartedPlayback = true
                    shortLoadMessage = null
                    PlaybackLoadStatus.markPlaybackStarted(item.id)
                }
                if (!isPlaying) {
                    val pos = player.currentPosition
                    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch { runCatching { YouTubeRepository.reportPlayback(item.id, maxOf(0, pos - 1000L), pos, paused = true) } }
                }
            }
            override fun onRenderedFirstFrame() {
                hasStartedPlayback = true
                shortLoadMessage = null
                PlaybackLoadStatus.markPlaybackStarted(item.id)
            }
            override fun onPlaybackStateChanged(state: Int) {
                PlaybackLoadStatus.setBuffering(item.id, state == Player.STATE_BUFFERING)
                if (state == Player.STATE_READY) {
                    hasStartedPlayback = true
                    shortLoadMessage = null
                    PlaybackLoadStatus.markPlaybackStarted(item.id)
                    if (currentActive && !player.isPlaying) {
                        player.playWhenReady = true
                        player.play()
                    }
                }
                else if (currentActive && !hasStartedPlayback && state == Player.STATE_BUFFERING && PlaybackLoadStatus.message.value?.mediaId == item.id &&
                    PlaybackLoadStatus.message.value?.text?.startsWith("SABR requested backoff") != true) {
                    PlaybackLoadStatus.show(item.id, "Buffering media…")
                }
                if (state == Player.STATE_ENDED) {
                    player.seekTo(0L)
                    player.play()
                }
            }
            override fun onPlayerError(cause: PlaybackException) {
                Log.e("MaterialYT", "shorts player ${cause.errorCodeName}", cause)
                PlaybackLoadStatus.setBuffering(item.id, false)
                PlaybackLoadStatus.clear(item.id)
                error = "${cause.errorCodeName}: ${cause.cause?.message ?: cause.localizedMessage}"
            }
        }
        player.addListener(playbackListener)
        onDispose {
            PlaybackLoadStatus.setBuffering(item.id, false)
            PlaybackLoadStatus.clear(item.id)
            lifecycleOwner.lifecycle.removeObserver(observer)
            player.removeListener(playbackListener)
            player.pause()
            player.stop()
            SabrMediaFactory.releaseVideo(item.id)
            ClassicDashMediaFactory.releaseVideo(item.id)
            HlsHeroMediaFactory.releaseVideo(item.id)
            (context as? MainActivity)?.unregisterCurrentPlayer(player)
            player.release()
        }
    }

    val tablet = LocalConfiguration.current.smallestScreenWidthDp >= 600
    Box(Modifier.fillMaxSize().background(ComposeColor.Black), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxHeight().padding(bottom = if (waitingForNext) 72.dp else 0.dp)
            .then(if (tablet) Modifier.widthIn(max = 480.dp).aspectRatio(9f / 16f) else Modifier.fillMaxWidth())) {
            AndroidView(factory = { PlayerView(it).apply {
                this.player = player; useController = false; resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS); hideController()
            } }, update = { it.useController = false; it.hideController() }, modifier = Modifier.fillMaxSize())
            Box(Modifier.fillMaxSize().clickable {
                if (player.isPlaying) {
                    player.pause()
                    lastActionWasPlay = false
                } else {
                    player.play()
                    lastActionWasPlay = true
                }
                indicatorKey++
                showPlayPauseIndicator = true
            })
            LaunchedEffect(indicatorKey) {
                if (indicatorKey > 0) {
                    delay(650)
                    showPlayPauseIndicator = false
                }
            }
            AnimatedVisibility(
                visible = showPlayPauseIndicator,
                enter = scaleIn(initialScale = 0.5f) + fadeIn(),
                exit = scaleOut(targetScale = 1.3f) + fadeOut(),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Surface(
                    shape = CircleShape,
                    color = ComposeColor.Black.copy(alpha = 0.6f),
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (lastActionWasPlay) Icons.Default.PlayArrow else Icons.Default.Pause,
                            contentDescription = null,
                            tint = ComposeColor.White,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }
            }
            error?.let { Text(it, color = ComposeColor.White, modifier = Modifier.align(Alignment.Center).background(ComposeColor.Black.copy(alpha = .7f)).padding(16.dp)) }
            if (!hasStartedPlayback || shortLoadMessage?.startsWith("SABR requested backoff") == true) shortLoadMessage?.let { message ->
                PlaybackLoadingStatus(message, Modifier.align(Alignment.TopCenter).padding(top = 12.dp))
            }
            Row(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 28.dp), verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val target = item.channelUrl.ifBlank { shortMetadata?.authorUrl.orEmpty() }
                                if (target.isNotBlank()) onOpenChannel(target)
                            }
                            .padding(vertical = 4.dp, horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val shortAvatar = shortMetadata?.authorAvatar.orEmpty().ifBlank { item.channelThumbnail }
                        if (shortAvatar.isNotBlank()) AsyncImage(shortAvatar, null, Modifier.size(38.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                        Spacer(Modifier.width(10.dp))
                        VerifiedChannelName(
                            name = displayChannelName(shortMetadata?.author, item.subtitle),
                            verified = shortMetadata?.authorVerified == true || item.channelVerified,
                            style = MaterialTheme.typography.titleSmall,
                            color = ComposeColor.White,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    ExpandableCommentText(displayShortTitle(shortMetadata?.title, item.title), style = LocalTextStyle.current.copy(color = ComposeColor.White), collapsedMaxLines = 2, modifier = Modifier.clickable { expandedTitle = true })
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(onClick = { toggleLike() }, enabled = !interactionBusy) {
                        Icon(Icons.Default.ThumbUp, "Like", tint = if (interactions.rating == VideoRating.LIKE) MaterialTheme.colorScheme.primary else ComposeColor.White)
                    }
                    val shortLikeText = interactions.likeText.trim().takeUnless { value ->
                        value.isBlank() || value.matches(Regex("^0(?:[.,]0+)?(?:\\s+likes?)?$", RegexOption.IGNORE_CASE))
                    } ?: "Like"
                    Text(shortLikeText, color = ComposeColor.White, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                    IconButton(onClick = {
                        showComments = true
                    }) { Icon(Icons.Default.Comment, "Comments", tint = ComposeColor.White) }
                    IconButton(onClick = { showSavePlaylist = true }) { Icon(Icons.Default.PlaylistAdd, "Save to playlist", tint = ComposeColor.White) }
                    IconButton(onClick = { showSettings = true }) { Icon(Icons.Default.Settings, "Playback settings", tint = ComposeColor.White) }
                    val effectiveShortReportParams = item.reportParams ?: interactions.reportParams
                    val effectiveShortReportFlow = item.reportFlowType.ifBlank { interactions.reportFlowType }
                    FeedItemMenuButton(
                        item = item.copy(
                            url = "https://www.youtube.com/shorts/${item.id}",
                            reportParams = effectiveShortReportParams,
                            reportFlowType = effectiveShortReportFlow,
                        ),
                        onSaveToPlaylist = { showSavePlaylist = true },
                        onReport = { p, f, id -> shortReportTarget = Triple(p, f, id) },
                        tint = ComposeColor.White,
                    )
                }
            }
            val totalMs = shortDuration.coerceAtLeast(1L)
            Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp)) {
                    Text(formatTime(shortPosition), color = ComposeColor.White.copy(alpha = .78f), style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.weight(1f))
                    Text("Buffered ${formatTime(shortBufferedPosition)} • ${formatTime(shortDuration)}", color = ComposeColor.White.copy(alpha = .78f), style = MaterialTheme.typography.labelSmall)
                }
                Canvas(
                    Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .pointerInput(item.id, totalMs) {
                            detectTapGestures { offset ->
                                val frac = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                val ms = (frac * totalMs).toLong()
                                shortPosition = ms
                                player.seekTo(ms)
                            }
                        }
                        .pointerInput(item.id, totalMs) {
                            detectHorizontalDragGestures { change, _ ->
                                change.consume()
                                val frac = (change.position.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                                val ms = (frac * totalMs).toLong()
                                shortPosition = ms
                                player.seekTo(ms)
                            }
                        }
                ) {
                    val total = totalMs.toFloat()
                    val stroke = 3.dp.toPx()
                    val y = size.height - stroke / 2f
                    drawLine(ComposeColor.White.copy(alpha = .24f), androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), strokeWidth = stroke)
                    drawLine(ComposeColor.White.copy(alpha = .55f), androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width * (shortBufferedPosition / total).coerceIn(0f, 1f), y), strokeWidth = stroke)
                    drawLine(ComposeColor.White, androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width * (shortPosition / total).coerceIn(0f, 1f), y), strokeWidth = stroke)
                }
            }
            if (expandedTitle) Surface(Modifier.fillMaxSize(), color = ComposeColor.Black.copy(alpha = .94f)) {
                val views = shortMetadata?.viewCount ?: -1L
                val likes = interactions.likeText.ifBlank { shortMetadata?.likeText.orEmpty().ifBlank { "—" } }
                val published = displayPublishedDate(shortMetadata?.publishedDate)
                val description = descriptionText(shortMetadata?.description.orEmpty())
                Column(
                    Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(
                        start = 24.dp,
                        end = 24.dp,
                        top = 4.dp,
                        bottom = 24.dp,
                    )
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "Details",
                            Modifier.padding(start = if (reserveDetailsBackSpace) 28.dp else 0.dp).weight(1f),
                            color = ComposeColor.White,
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        IconButton(onClick = { expandedTitle = false }) { Icon(Icons.Default.Close, "Close details", tint = ComposeColor.White) }
                    }
                    ExpandableCommentText(displayShortTitle(shortMetadata?.title, item.title), style = MaterialTheme.typography.titleLarge.copy(color = ComposeColor.White), collapsedMaxLines = 10)
                    Row(Modifier.padding(vertical = 18.dp), horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                        Column { Text(if (views >= 0) formatCount(views) else "—", color = ComposeColor.White, style = MaterialTheme.typography.titleLarge); Text("Views", color = ComposeColor.LightGray) }
                        Column { Text(likes, color = ComposeColor.White, style = MaterialTheme.typography.titleLarge); Text("Likes", color = ComposeColor.LightGray) }
                        Column { Text(published ?: "—", color = ComposeColor.White, style = MaterialTheme.typography.titleMedium); Text("Published", color = ComposeColor.LightGray) }
                    }
                    OutlinedButton(onClick = {
                        val link = "https://youtube.com/shorts/${item.id}"
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("YouTube Short", link))
                        android.widget.Toast.makeText(context, "Short link copied", android.widget.Toast.LENGTH_SHORT).show()
                    }) { Icon(Icons.Default.Share, null); Spacer(Modifier.width(8.dp)); Text("Copy link") }
                    HorizontalDivider(Modifier.padding(vertical = 16.dp), color = ComposeColor.DarkGray)
                    Text("Description", color = ComposeColor.White, style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    if (description.isBlank()) Text("No description was provided.", color = ComposeColor.LightGray)
                    else InteractiveDescription(description, shortMetadata?.descriptionLinks.orEmpty(), { seconds -> expandedTitle = false; player.seekTo(seconds * 1_000L) }, { target ->
                        expandedTitle = false
                        val resolved = unwrapYouTubeRedirect(target)
                        val uri = android.net.Uri.parse(resolved)
                        val channelPath = uri.host?.endsWith("youtube.com", true) == true && (uri.path.orEmpty().startsWith("/@") || uri.path.orEmpty().startsWith("/channel/"))
                        if (channelPath) onOpenChannel(resolved) else activity.openExternalLink(uri)
                    })
                }
            }
        }
        if (waitingForNext) Row(
            Modifier.align(Alignment.BottomCenter).height(72.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CircularProgressIndicator(Modifier.size(22.dp), color = ComposeColor.White, strokeWidth = 2.dp)
            Spacer(Modifier.width(12.dp))
            Text("Loading more Shorts…", color = ComposeColor.White, style = MaterialTheme.typography.labelLarge)
        }
    }
    if (showComments) VideoCommentsSheet(item.id) { showComments = false }
    if (showSavePlaylist) SaveVideoToPlaylistDialog(item.id) { showSavePlaylist = false }
    shortReportTarget?.let { (params, flowType, cid) ->
        ReportContentDialog(params, flowType, cid, onDismiss = { shortReportTarget = null })
    }
    if (showSettings) AlertDialog(onDismissRequest = { showSettings = false }, confirmButton = { TextButton(onClick = { showSettings = false }) { Text("Done") } }, title = { Text("Playback settings") }, text = {
        Column(Modifier.fillMaxWidth().heightIn(max = 520.dp).verticalScroll(rememberScrollState())) {
            Text("Speed", style = MaterialTheme.typography.titleMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { items(listOf(.5f, .75f, 1f, 1.25f, 1.5f, 2f)) { value ->
                FilterChip(speed == value, { speed = value; player.setPlaybackSpeed(value) }, { Text("${value}×") })
            } }
            Spacer(Modifier.height(16.dp)); Text("Quality", style = MaterialTheme.typography.titleMedium)
            streams.forEach { stream ->
                val bitrate = if (stream.bitrate > 0) " • ${"%.1f".format(stream.bitrate / 1_000_000.0)} Mbps" else ""
                val label = if (stream.height == 0) "Auto" else "${stream.height}p • ${if (stream.fps > 0) stream.fps else "?"} FPS • ${stream.codec.uppercase()}$bitrate"
                ListItem(headlineContent = { Text(label) },
                    leadingContent = { RadioButton(selected == stream, null) }, modifier = Modifier.clickable { play(stream) })
            }
            Spacer(Modifier.height(16.dp)); Text("Audio track", style = MaterialTheme.typography.titleMedium)
            visibleAudioChoices(audioTracks, audio).forEach { track ->
                val bitrate = if (track.bitrate > 0) "${track.bitrate / 1000} kbps" else "Unknown bitrate"
                ListItem(headlineContent = { Text(audioChoiceLabel(track)) }, supportingContent = { Text("${track.codec.uppercase()} • $bitrate") },
                    leadingContent = { RadioButton(audio?.let(::audioChoiceKey) == audioChoiceKey(track), null) }, modifier = Modifier.clickable { audio = track; selected?.let(::play) })
            }
        }
    })
}

@Composable
private fun SaveVideoToPlaylistDialog(videoId: String, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var playlists by remember { mutableStateOf<List<FeedItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var savingId by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        runCatching {
            withContext(Dispatchers.IO) {
                val regular = runCatching { YouTubeRepository.library().filter { it.playlist } }.getOrDefault(emptyList())
                val music = runCatching { YouTubeRepository.musicLibraryPlaylists() }.getOrDefault(emptyList())
                (music + regular).distinctBy { it.id.removePrefix("VL") }
            }
        }
            .onSuccess { playlists = it }
            .onFailure { error = it.message ?: "Could not load playlists" }
        loading = false
    }
    AlertDialog(
        onDismissRequest = { if (savingId == null) onDismiss() },
        title = { Text("Save to playlist") },
        text = {
            Column {
                if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 8.dp)) }
                if (!loading && playlists.isEmpty() && error == null) Text("No playlists found. Create one from Account → Playlists.")
                LazyColumn(Modifier.heightIn(max = 420.dp)) {
                    items(playlists, key = { it.id }) { playlist ->
                        ListItem(
                            headlineContent = { Text(playlist.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            supportingContent = { playlist.subtitle.takeIf(String::isNotBlank)?.let { Text(it, maxLines = 1, overflow = TextOverflow.Ellipsis) } },
                            leadingContent = {
                                if (playlist.thumbnail.isNotBlank()) AsyncImage(playlist.thumbnail, null, Modifier.size(56.dp), contentScale = ContentScale.Crop)
                                else Icon(Icons.Default.PlaylistPlay, null)
                            },
                            trailingContent = { if (savingId == playlist.id) CircularProgressIndicator(Modifier.size(24.dp)) },
                            modifier = Modifier.clickable(enabled = savingId == null) {
                                savingId = playlist.id; error = null
                                scope.launch {
                                    runCatching { withContext(Dispatchers.IO) { YouTubeRepository.addVideoToPlaylist(playlist.id, videoId) } }
                                        .onSuccess {
                                            android.widget.Toast.makeText(context, "Saved to ${playlist.title}", android.widget.Toast.LENGTH_SHORT).show()
                                            onDismiss()
                                        }
                                        .onFailure { error = it.message ?: "Could not save video" }
                                    savingId = null
                                }
                            },
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss, enabled = savingId == null) { Text("Close") } },
    )
}

@Composable
private fun VideoScreen(activity: MainActivity, url: String, codec: CodecChoice, audioCodec: AudioCodecChoice = AudioCodecChoice.MP4A, quality: QualityChoice, onPlayer: (ExoPlayer) -> Unit, playlistItems: List<FeedItem> = emptyList(), playlistIndex: Int = -1, onPlaylistIndex: (Int) -> Unit = {}, onPlayerMode: ((Boolean) -> Unit)? = null, onOpenChannel: ((String) -> Unit)? = null, onOpenPlaylist: ((String) -> Unit)? = null, onOpenVideo: ((String) -> Unit)? = null, onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val videoId = Regex("[?&]v=([^&]+)").find(url)?.groupValues?.get(1) ?: url.substringAfterLast('/')
    val requestedStartMs = Regex("[?&]t=(\\d+)").find(url)?.groupValues?.getOrNull(1)?.toLongOrNull()?.times(1_000L) ?: 0L
    val autoplayRequest = Regex("[?&]autoplay=1(?:&|$)").containsMatchIn(url)
    var resumeStartMs by remember(videoId, requestedStartMs) { mutableLongStateOf(requestedStartMs) }
    var videoMetadata by remember(videoId) { mutableStateOf(YouTubeRepository.videoDetails(videoId)) }
    var channelInfo by remember { mutableStateOf<ChannelInfo?>(null) }
    var interactions by remember(videoId) { mutableStateOf(VideoInteractionState()) }
    var isOwnChannel by remember(videoId) { mutableStateOf(false) }
    var interactionBusy by remember(videoId) { mutableStateOf(false) }
    var subscriptionBusy by remember(videoId) { mutableStateOf(false) }
    var relatedLoading by remember(videoId) { mutableStateOf(false) }
    var relatedError by remember(videoId) { mutableStateOf<String?>(null) }
    var comments by remember(videoId) { mutableStateOf<List<VideoComment>>(emptyList()) }
    var commentsContinuation by remember(videoId) { mutableStateOf<String?>(null) }
    var createCommentParams by remember(videoId) { mutableStateOf<String?>(null) }
    var commentsLoading by remember(videoId) { mutableStateOf(false) }
    var commentsError by remember(videoId) { mutableStateOf<String?>(null) }
    var commentsRefresh by remember(videoId) { mutableIntStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    var availableStreams by remember { mutableStateOf<List<PlayerChoice>>(emptyList()) }
    var audioStreams by remember { mutableStateOf<List<PlayerChoice>>(emptyList()) }
    var selectedAudio by remember { mutableStateOf<PlayerChoice?>(null) }
    var selectedStream by remember { mutableStateOf<PlayerChoice?>(null) }
    var sabrPlayback by remember { mutableStateOf<SabrPlaybackInfo?>(null) }
    var visionOsPlayback by remember { mutableStateOf<VisionOsVodPlayback?>(null) }
    val vodTransport = PlaybackPreferences.vodTransport
    val liveTransport = PlaybackPreferences.effectiveLiveTransport()
    var playbackState by remember { mutableIntStateOf(Player.STATE_IDLE) }
    var hasStartedPlayback by remember(videoId) { mutableStateOf(false) }
    val videoLoadStatus by PlaybackLoadStatus.message.collectAsState()
    val videoLoadMessage = videoLoadStatus?.takeIf { it.mediaId == videoId }?.text
    var playerPosition by remember { mutableLongStateOf(0L) }
    var playerBuffered by remember { mutableLongStateOf(0L) }
    var playerDuration by remember { mutableLongStateOf(0L) }
    var showPlayerSettings by remember { mutableStateOf(false) }
    var showVideoDetails by remember { mutableStateOf(false) }
    var showSavePlaylist by remember(videoId) { mutableStateOf(false) }
    var videoReportTarget by remember(videoId) { mutableStateOf<Triple<String, String, String>?>(null) }
    videoReportTarget?.let { (params, flowType, cid) ->
        ReportContentDialog(params, flowType, cid, onDismiss = { videoReportTarget = null })
    }
    var showSharePost by remember(videoId) { mutableStateOf(false) }
    var phonePanel by remember(videoId) { mutableStateOf(VideoPhonePanel.MAIN) }
    var fullscreen by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(1f) }
    var playerGeneration by remember { mutableIntStateOf(0) }
    var decoderRecoveryPosition by remember(videoId) { mutableStateOf<Long?>(null) }
    var playbackTrigger by remember(videoId) { mutableStateOf(0) }
    var initialStartApplied by remember(videoId) { mutableStateOf(false) }
    val player = remember(playerGeneration) { PlayerFactory.bufferedPlayer(context).also(onPlayer) }
    var isMinimized by remember { mutableStateOf(false) }
    var miniplayerDismissed by remember { mutableStateOf(false) }
    var currentPlayerView by remember { mutableStateOf<PlayerView?>(null) }
    val currentPlaylistIndex by rememberUpdatedState(playlistIndex)
    val currentPlaylistItems by rememberUpdatedState(playlistItems)
    val currentOnPlaylistIndex by rememberUpdatedState(onPlaylistIndex)
    var liveElapsedMs by remember(videoId) { mutableLongStateOf(0L) }
    var liveElapsedStartedAtMs by remember(videoId) { mutableLongStateOf(0L) }
    fun currentLiveElapsedMs(): Long {
        val running = if (liveElapsedStartedAtMs > 0L) (android.os.SystemClock.elapsedRealtime() - liveElapsedStartedAtMs).coerceAtLeast(0L) else 0L
        return liveElapsedMs + running
    }
    val uiPlayer = remember(player) {
        object : ForwardingPlayer(player) {
            private fun hasPrevPlaylistItem(): Boolean = currentPlaylistIndex > 0
            private fun hasNextPlaylistItem(): Boolean =
                currentPlaylistIndex >= 0 && currentPlaylistIndex < currentPlaylistItems.lastIndex
            override fun isCommandAvailable(command: Int): Boolean = when (command) {
                Player.COMMAND_SEEK_TO_PREVIOUS, Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM -> hasPrevPlaylistItem()
                Player.COMMAND_SEEK_TO_NEXT, Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM -> hasNextPlaylistItem()
                else -> super.isCommandAvailable(command)
            }
            override fun getAvailableCommands(): Player.Commands =
                super.getAvailableCommands().buildUpon()
                    .apply {
                        if (!hasPrevPlaylistItem()) {
                            remove(Player.COMMAND_SEEK_TO_PREVIOUS)
                            remove(Player.COMMAND_SEEK_TO_PREVIOUS_MEDIA_ITEM)
                        }
                        if (!hasNextPlaylistItem()) {
                            remove(Player.COMMAND_SEEK_TO_NEXT)
                            remove(Player.COMMAND_SEEK_TO_NEXT_MEDIA_ITEM)
                        }
                    }.build()
            override fun getDuration(): Long = if (selectedStream?.isLive == true) C.TIME_UNSET else super.getDuration()
            override fun getCurrentPosition(): Long {
                if (selectedStream?.isLive == true && sabrPlayback == null) return currentLiveElapsedMs()
                return super.getCurrentPosition()
            }
            override fun getContentPosition(): Long =
                if (selectedStream?.isLive == true && sabrPlayback == null) currentLiveElapsedMs() else super.getContentPosition()
            override fun getBufferedPosition(): Long {
                if (selectedStream?.isLive == true && sabrPlayback == null) return currentLiveElapsedMs()
                return super.getBufferedPosition()
            }
            override fun getContentBufferedPosition(): Long =
                if (selectedStream?.isLive == true && sabrPlayback == null) currentLiveElapsedMs() else super.getContentBufferedPosition()
        }
    }
    fun attachPlayerView(view: PlayerView) {
        if (currentPlayerView !== view) {
            PlayerView.switchTargetView(uiPlayer, currentPlayerView, view)
            currentPlayerView = view
        } else if (view.player !== uiPlayer) {
            view.player = uiPlayer
        }
        activity.visiblePlayerView(view)
    }
    LaunchedEffect(url) {
        miniplayerDismissed = false
        if (!activity.pipMode) isMinimized = false
        activity.resetPipAspectRatioForNewVideo()
    }
    LaunchedEffect(isMinimized, fullscreen) {
        if (!fullscreen) activity.fullscreen(false)
        onPlayerMode?.invoke(!isMinimized)
    }
    var controllerVisible by remember { mutableStateOf(true) }
    var autoplayPending by remember(videoId) { mutableStateOf(false) }
    var autoplaySeconds by remember(videoId) { mutableIntStateOf(5) }
    fun stableMetadata(latest: VideoDetails?): VideoDetails? {
        latest ?: return videoMetadata
        val current = videoMetadata ?: return latest
        val stableTitle = current.title.trim().takeIf {
            it.isNotBlank() && !it.equals("Video", true) && !it.equals("Up Next", true)
        }
        val stableAuthor = cleanChannelDisplayName(current.author)
        val currentPublished = displayPublishedDate(current.publishedDate)
        val latestPublished = displayPublishedDate(latest.publishedDate)
        val stablePublished = if (!currentPublished.isNullOrBlank() && currentPublished == latestPublished) {
            current.publishedDate
        } else if (!currentPublished.isNullOrBlank() && latestPublished.isNullOrBlank()) {
            current.publishedDate
        } else {
            latest.publishedDate
        }
        return latest.copy(
            title = stableTitle ?: latest.title,
            author = stableAuthor ?: latest.author,
            publishedDate = stablePublished,
        )
    }
    fun bindPlaylistControls(view: PlayerView) {
        val previous = view.findViewById<View>(com.google.android.exoplayer2.ui.R.id.exo_prev)
        val next = view.findViewById<View>(com.google.android.exoplayer2.ui.R.id.exo_next)
        val idx = currentPlaylistIndex
        val items = currentPlaylistItems
        val hasPrev = idx > 0
        val hasNext = idx >= 0 && idx < items.lastIndex
        previous?.isEnabled = hasPrev
        previous?.isClickable = hasPrev
        previous?.alpha = if (hasPrev) 1f else .35f
        previous?.setOnClickListener {
            val i = currentPlaylistIndex
            if (i > 0) currentOnPlaylistIndex(i - 1)
        }
        next?.isEnabled = hasNext
        next?.isClickable = hasNext
        next?.alpha = if (hasNext) 1f else .35f
        next?.setOnClickListener {
            val i = currentPlaylistIndex
            val list = currentPlaylistItems
            if (i >= 0 && i < list.lastIndex) currentOnPlaylistIndex(i + 1)
        }
    }
    LaunchedEffect(playlistIndex, playlistItems.size) {
        currentPlayerView?.let(::bindPlaylistControls)
    }
    fun play(stream: PlayerChoice) {
        val currentPosition = if (selectedStream != null) player.currentPosition.coerceAtLeast(0L) else 0L
        val position = if (stream.isLive) 0L else if (currentPosition > 0L) currentPosition else resumeStartMs.takeIf { !initialStartApplied } ?: 0L
        val audio = if (stream.videoOnly) selectedAudio ?: audioStreams.maxByOrNull { it.bitrate } else null
        val sabr = sabrPlayback
        val visionOs = visionOsPlayback
        val activeTransport = if (stream.isLive) liveTransport else vodTransport
        val source = if (visionOs != null && activeTransport == VodTransport.HLS && visionOs.hlsManifestUrl.isNotBlank()) {
            val lang = selectedAudio?.audioTrackId?.substringBefore('.')?.takeIf(String::isNotBlank)
            player.trackSelectionParameters = player.trackSelectionParameters.buildUpon().clearVideoSizeConstraints().build()
            HlsHeroMediaFactory.create(context, videoId, visionOs.hlsManifestUrl, stream.isLive, stream.height, lang, visionOs.durationMs, initialStartMs = position)
        } else if (visionOs != null && activeTransport == VodTransport.DASH && (stream.visionOsFormat != null || visionOs.dashManifestUrl.isNotBlank())) {
            val lang = selectedAudio?.audioTrackId?.substringBefore('.')?.takeIf(String::isNotBlank)
            player.trackSelectionParameters = player.trackSelectionParameters.buildUpon().clearVideoSizeConstraints().build()
            ClassicDashMediaFactory.create(
                context, visionOs, stream.visionOsFormat, audio?.visionOsFormat,
                stream.height, lang, initialStartMs = position,
            )
        } else if (sabr != null && stream.sabrFormat != null && audio?.sabrFormat != null) {
            player.trackSelectionParameters = player.trackSelectionParameters.buildUpon().clearVideoSizeConstraints().build()
            SabrMediaFactory.create(sabr, stream.sabrFormat, audio.sabrFormat,
                sabrDataSourceFactory(sabr.serverAbrStreamingUrl), initialStartMs = position)
        } else {
            player.trackSelectionParameters = player.trackSelectionParameters.buildUpon().clearVideoSizeConstraints().build()
            val videoSource = ProgressiveMediaSource.Factory(videoDataSourceFactory(stream.url)).createMediaSource(MediaItem.fromUri(stream.url))
            if (audio != null) {
                val audioSource = ProgressiveMediaSource.Factory(videoDataSourceFactory(audio.url)).createMediaSource(MediaItem.fromUri(audio.url))
                // YouTube's separate adaptive tracks may start on very different media
                // timestamps. Align their periods so ExoPlayer can render immediately.
                MergingMediaSource(true, videoSource, audioSource)
            } else videoSource
        }
        player.setMediaSource(source); player.prepare(); if (position > 0 && !stream.isLive) player.seekTo(position)
        player.setPlaybackSpeed(speed); player.playWhenReady = true
        selectedStream = stream
        currentPlayerView?.let { view ->
            attachPlayerView(view)
            view.requestLayout()
            view.invalidate()
        }
    }
    val mediaSession = remember(player) { MediaSessionCompat(context, "MaterialYT Video") }
    LaunchedEffect(videoMetadata, channelInfo) {
        if (videoMetadata != null) {
            val title = videoMetadata?.title ?: "Video"
            val author = displayChannelName(videoMetadata?.author, channelInfo?.name)
            val thumb = videoMetadata?.let { "https://i.ytimg.com/vi/$videoId/hqdefault.jpg" }
            activity.showPlaybackNotification(mediaSession, title, author, thumb, player.isPlaying)
        }
    }
    DisposableEffect(player) {
        activity.window.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        activity.videoPlayerActive(true)
        mediaSession.setCallback(object : MediaSessionCompat.Callback() {
            override fun onPlay() = player.play()
            override fun onPause() = player.pause()
            override fun onStop() = player.stop()
            override fun onSeekTo(pos: Long) = player.seekTo(pos)
        })
        mediaSession.isActive = true
        onDispose {
            mediaSession.isActive = false
            mediaSession.release()
            if (activity.isCurrentPlayer(player)) {
                activity.window.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                activity.stopPlaybackNotification()
                activity.fullscreen(false)
                activity.videoPlayerActive(false)
            }
            activity.clearVisiblePlayerView(player)
            activity.unregisterCurrentPlayer(player)
            player.release()
        }
    }
    DisposableEffect(player, videoId) {
        val listener = object : Player.Listener {
            override fun onPositionDiscontinuity(oldPosition: Player.PositionInfo, newPosition: Player.PositionInfo, reason: Int) {
                if (reason != Player.DISCONTINUITY_REASON_SEEK) return
                val duration = player.duration
                if (duration > 0L && newPosition.positionMs >= duration) {
                    // The exact duration is one position past the final playable sample. Opening a
                    // SABR DataSource there produces a zero-length range and ExoPlayer can remain
                    // buffering forever. Land on the last playable second instead.
                    val lastPlayablePosition = (duration - 1_000L).coerceAtLeast(0L)
                    AppLog.event("SABR endpoint seek clamped video=$videoId requested=${newPosition.positionMs} target=$lastPlayablePosition duration=$duration")
                    player.seekTo(lastPlayablePosition)
                    return
                }
                val seekPos = newPosition.positionMs.coerceAtLeast(0L)
                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    runCatching { YouTubeRepository.reportPlayback(videoId, seekPos, seekPos, paused = !player.isPlaying) }
                }
                if (selectedStream?.visionOsFormat != null) {
                    ClassicDashMediaFactory.hintSeek(videoId, newPosition.positionMs)
                }
                val sabr = sabrPlayback ?: return
                val video = selectedStream?.sabrFormat ?: return
                val audio = selectedAudio?.sabrFormat ?: return
                SabrMediaFactory.hintSeek(sabr, video, audio, newPosition.positionMs)
            }
            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                activity.updatePipAction()
            }
            override fun onPlaybackStateChanged(state: Int) {
                playbackState = state
                activity.updatePipAction()
                AppLog.event(
                    "video player state video=$videoId state=${when (state) { Player.STATE_IDLE -> "IDLE"; Player.STATE_BUFFERING -> "BUFFERING"; Player.STATE_READY -> "READY"; Player.STATE_ENDED -> "ENDED"; else -> state.toString() }} " +
                        "position=${player.currentPosition} buffered=${player.bufferedPosition} duration=${player.duration} " +
                        "playWhenReady=${player.playWhenReady} isPlaying=${player.isPlaying} suppression=${player.playbackSuppressionReason}"
                )
                PlaybackLoadStatus.setBuffering(videoId, state == Player.STATE_BUFFERING)
                if (state == Player.STATE_READY) {
                    hasStartedPlayback = true
                    PlaybackLoadStatus.markPlaybackStarted(videoId)
                }
                else if (!hasStartedPlayback && state == Player.STATE_BUFFERING && PlaybackLoadStatus.message.value?.mediaId == videoId &&
                    PlaybackLoadStatus.message.value?.text?.startsWith("SABR requested backoff") != true) {
                    PlaybackLoadStatus.show(videoId, "Buffering media…")
                }
                if (state == Player.STATE_ENDED && selectedStream?.isLive != true) autoplayPending = true
                mediaSession.setPlaybackState(PlaybackStateCompat.Builder()
                    .setActions(PlaybackStateCompat.ACTION_PLAY or PlaybackStateCompat.ACTION_PAUSE or PlaybackStateCompat.ACTION_SEEK_TO)
                    .setState(if (player.isPlaying) PlaybackStateCompat.STATE_PLAYING else PlaybackStateCompat.STATE_PAUSED, player.currentPosition.coerceAtLeast(0L), if (player.isPlaying) 1f else 0f).build())
            }
            override fun onTimelineChanged(timeline: Timeline, reason: Int) {
                currentPlayerView?.let { v -> v.post { bindPlaylistControls(v) } }
            }
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (selectedStream?.isLive == true && sabrPlayback == null) {
                    if (isPlaying) {
                        if (liveElapsedStartedAtMs == 0L) liveElapsedStartedAtMs = android.os.SystemClock.elapsedRealtime()
                    } else if (liveElapsedStartedAtMs > 0L) {
                        liveElapsedMs += (android.os.SystemClock.elapsedRealtime() - liveElapsedStartedAtMs).coerceAtLeast(0L)
                        liveElapsedStartedAtMs = 0L
                    }
                }
                AppLog.event(
                    "video player playing video=$videoId isPlaying=$isPlaying state=${player.playbackState} " +
                        "playWhenReady=${player.playWhenReady} suppression=${player.playbackSuppressionReason} " +
                        "position=${player.currentPosition} buffered=${player.bufferedPosition}",
                )
                if (isPlaying) {
                    hasStartedPlayback = true
                    PlaybackLoadStatus.markPlaybackStarted(videoId)
                }
                activity.updatePipAction()
                if (!isPlaying) {
                    val pos = player.currentPosition.coerceAtLeast(0L)
                    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch { runCatching { YouTubeRepository.reportPlayback(videoId, pos, pos, paused = true) } }
                }
                val title = videoMetadata?.title ?: "Video"
                val author = displayChannelName(videoMetadata?.author, channelInfo?.name)
                val thumb = videoMetadata?.let { "https://i.ytimg.com/vi/$videoId/hqdefault.jpg" }
                activity.showPlaybackNotification(mediaSession, title, author, thumb, isPlaying)
                mediaSession.setPlaybackState(PlaybackStateCompat.Builder()
                    .setActions(PlaybackStateCompat.ACTION_PLAY or PlaybackStateCompat.ACTION_PAUSE or PlaybackStateCompat.ACTION_SEEK_TO)
                    .setState(if (isPlaying) PlaybackStateCompat.STATE_PLAYING else PlaybackStateCompat.STATE_PAUSED, player.currentPosition.coerceAtLeast(0L), if (isPlaying) 1f else 0f).build())
            }
            override fun onRenderedFirstFrame() {
                AppLog.event(
                    "video first frame video=$videoId state=${player.playbackState} playWhenReady=${player.playWhenReady} " +
                        "isPlaying=${player.isPlaying} suppression=${player.playbackSuppressionReason} " +
                        "position=${player.currentPosition} buffered=${player.bufferedPosition}",
                )
                hasStartedPlayback = true
                if (resumeStartMs > 0L) initialStartApplied = true
                decoderRecoveryPosition = null
                PlaybackLoadStatus.markPlaybackStarted(videoId)
                currentPlayerView?.findViewById<View>(com.google.android.exoplayer2.ui.R.id.exo_shutter)?.visibility = View.INVISIBLE
            }
            override fun onVideoSizeChanged(videoSize: com.google.android.exoplayer2.video.VideoSize) {
                activity.updatePipAspectRatio(videoSize.width, videoSize.height, videoSize.pixelWidthHeightRatio)
            }
            override fun onPlayerError(cause: PlaybackException) {
                Log.e("MaterialYT", "video player ${cause.errorCodeName}", cause)
                if (cause.errorCode == PlaybackException.ERROR_CODE_DECODING_FAILED && selectedStream != null) {
                    // A runtime MediaCodec failure cannot be recovered by preparing the same
                    // ExoPlayer instance: its renderer still owns the failed codec. Recreate the
                    // player, then rebuild the exact same video/audio source at the current point.
                    // Deliberately do not select another format, codec, or decoder mode here.
                    decoderRecoveryPosition = player.currentPosition.coerceAtLeast(playerPosition)
                    error = null
                    AppLog.event("video decoder restart video=$videoId position=${decoderRecoveryPosition} codec=${selectedStream?.codec}")
                    PlaybackLoadStatus.show(videoId, "Restarting video decoder…")
                    playerGeneration++
                } else {
                    error = "${cause.errorCodeName}: ${cause.cause?.message ?: cause.localizedMessage}"
                }
            }
        }
        player.addListener(listener)
        onDispose {
            val finalPos = player.currentPosition.coerceAtLeast(0L)
            if (hasStartedPlayback && finalPos > 1_000L) {
                kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                    runCatching { YouTubeRepository.reportPlayback(videoId, finalPos, finalPos, paused = true) }
                }
            }
            SabrMediaFactory.releaseVideo(videoId)
            ClassicDashMediaFactory.releaseVideo(videoId)
            HlsHeroMediaFactory.releaseVideo(videoId)
            PlaybackLoadStatus.setBuffering(videoId, false)
            player.removeListener(listener)
        }
    }
    val autoplayNext = if (playlistIndex >= 0 && playlistIndex < playlistItems.lastIndex) {
        playlistItems[playlistIndex + 1]
    } else {
        interactions.related.firstOrNull { it.id.isNotBlank() && it.id != videoId && !it.channel && !it.playlist }
    }
    LaunchedEffect(autoplayPending, autoplayNext?.id) {
        val next = autoplayNext ?: return@LaunchedEffect
        if (!autoplayPending) return@LaunchedEffect
        autoplaySeconds = 5
        while (autoplaySeconds > 0 && autoplayPending) {
            delay(1_000L)
            if (autoplayPending) autoplaySeconds--
        }
        if (!autoplayPending) return@LaunchedEffect
        autoplayPending = false
        if (playlistIndex >= 0 && playlistIndex < playlistItems.lastIndex) onPlaylistIndex(playlistIndex + 1)
        else onOpenVideo?.invoke(next.url + if ('?' in next.url) "&autoplay=1" else "?autoplay=1")
    }
    BackHandler {
        if (fullscreen) {
            fullscreen = false
            activity.fullscreen(false)
        } else if (phonePanel != VideoPhonePanel.MAIN) {
            phonePanel = VideoPhonePanel.MAIN
        } else if (!isMinimized) {
            isMinimized = true
        } else {
            miniplayerDismissed = true
            onBack()
        }
    }
    LaunchedEffect(player) {
        while (true) {
            playerPosition = player.currentPosition.coerceAtLeast(0L)
            playerBuffered = player.bufferedPosition.coerceAtLeast(playerPosition)
            playerDuration = player.duration.coerceAtLeast(0L)
            val liveSabr = sabrPlayback
            val liveVideo = selectedStream?.sabrFormat
            val liveAudio = selectedAudio?.sabrFormat
            if (liveSabr != null && liveSabr.durationMs <= 0L && liveVideo != null && liveAudio != null) {
                SabrMediaFactory.reportPlaybackTime(liveSabr, liveVideo, liveAudio, playerPosition)
            }
            YouTubeRepository.videoDetails(videoId)?.let { latest ->
                val stable = stableMetadata(latest)
                if (stable != videoMetadata) videoMetadata = stable
            }
            if (!hasStartedPlayback && playerPosition > 0L) {
                hasStartedPlayback = true
                PlaybackLoadStatus.clear(videoId)
            }
            currentPlayerView?.let(::bindPlaylistControls)
            delay(250)
        }
    }
    LaunchedEffect(player, playerGeneration) {
        val recoveryPosition = decoderRecoveryPosition ?: return@LaunchedEffect
        val stream = selectedStream ?: return@LaunchedEffect
        play(stream)
        player.seekTo(recoveryPosition)
        // AndroidView can still point at the released decoder generation while the app is
        // already in PiP. Wait until Compose has applied the new player, then force a fresh
        // Surface/Player attachment so video rendering resumes without reopening the screen.
        delay(50)
        currentPlayerView?.let { view ->
            view.player = null
            view.player = player
            view.requestLayout()
            view.invalidate()
            activity.visiblePlayerView(view)
        }
    }
    // Metadata must not wait for the much heavier format/PoToken/player pipeline.
    // Feed/search parsing usually seeds the cache synchronously; these independent requests
    // enrich it while playback is still preparing on slower tablets.
    LaunchedEffect(videoId) {
        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.refreshVideoDetails(videoId) } }
            .onSuccess { videoMetadata = stableMetadata(it) }
            .onFailure { AppLog.failure("video metadata video=$videoId", it) }
    }
    LaunchedEffect(videoId) {
        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.channelInfo(videoId) } }
            .onSuccess { channelInfo = it }
            .onFailure { AppLog.failure("video channel metadata video=$videoId", it) }
    }
    LaunchedEffect(videoId, videoMetadata?.isUpcoming, videoMetadata?.isLive) {
        if (videoMetadata?.isUpcoming == true && videoMetadata?.isLive != true) {
            while (isActive && videoMetadata?.isUpcoming == true && videoMetadata?.isLive != true) {
                val startMs = videoMetadata?.scheduledStartTimeMs ?: 0L
                val now = System.currentTimeMillis()
                val remainingMs = if (startMs > 0L) startMs - now else -1L
                val pollDelay = when {
                    remainingMs in 0L..10_000L -> 2_000L
                    remainingMs in 10_001L..60_000L -> 5_000L
                    remainingMs > 60_000L -> 15_000L
                    else -> 3_000L
                }
                delay(pollDelay)
                val updated = withContext(Dispatchers.IO) {
                    runCatching { YouTubeRepository.refreshLiveStatus(videoId) }.getOrNull()
                }
                if (updated != null) {
                    videoMetadata = stableMetadata(updated)
                    if (updated.isLive || !updated.isUpcoming) {
                        AppLog.event("premiere watcher: video went live! triggering playback video=$videoId")
                        playbackTrigger++
                        break
                    }
                }
            }
        }
    }
    val prioritizeQualityOverCodec = PlaybackPreferences.prioritizeQualityOverCodec
    LaunchedEffect(url, codec, audioCodec, quality, prioritizeQualityOverCodec, vodTransport, liveTransport, playbackTrigger) {
        val videoId = Regex("[?&]v=([^&]+)").find(url)?.groupValues?.get(1) ?: url.substringAfterLast('/')
        hasStartedPlayback = false
        val cachedDetails = YouTubeRepository.videoDetails(videoId)
        val isUpcomingCurrently = (videoMetadata?.isUpcoming == true || cachedDetails?.isUpcoming == true) &&
            videoMetadata?.isLive != true && cachedDetails?.isLive != true
        val scheduledStart = videoMetadata?.scheduledStartTimeMs ?: cachedDetails?.scheduledStartTimeMs ?: 0L
        val now = System.currentTimeMillis()
        if (isUpcomingCurrently && scheduledStart > now + 3_000L) {
            player.stop()
            player.clearMediaItems()
            availableStreams = emptyList()
            audioStreams = emptyList()
            selectedStream = null
            selectedAudio = null
            sabrPlayback = null
            error = null
            PlaybackLoadStatus.clear(videoId)
            return@LaunchedEffect
        }
        PlaybackLoadStatus.beginInitialLoad(videoId)
        resumeStartMs = if (autoplayRequest) 0L else if (requestedStartMs > 0L || !YouTubeRepository.signedIn()) requestedStartMs else {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.historyResumePosition(videoId) } }
                .onFailure { AppLog.failure("history resume lookup video=$videoId", it) }
                .getOrDefault(0L)
                .also { position -> AppLog.event("history resume video=$videoId positionMs=$position") }
        }
        player.stop(); player.clearMediaItems(); availableStreams = emptyList(); audioStreams = emptyList(); selectedStream = null; selectedAudio = null; sabrPlayback = null; visionOsPlayback = null; error = null
        val isKnownLive = videoMetadata?.isLive == true || cachedDetails?.isLive == true
        val initialTransport = if (isKnownLive) liveTransport else vodTransport
        var useSabrPath = initialTransport == VodTransport.SABR
        if (!useSabrPath) {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.visionOsVodPlayback(videoId) } }.onSuccess { extracted ->
                YouTubeRepository.videoDetails(videoId)?.let { videoMetadata = stableMetadata(it) }
                val activeTransport = if (extracted.isLive) liveTransport else vodTransport
                if (activeTransport == VodTransport.SABR) {
                    useSabrPath = true
                } else if (activeTransport == VodTransport.HLS) {
                    if (extracted.hlsManifestUrl.isBlank()) {
                        error = "VISIONOS returned no HLS manifest for this video"
                    } else {
                        visionOsPlayback = extracted
                        val hlsAudio = dedupeAudioChoices(extracted.formats.filter { it.audio }.map {
                            PlayerChoice(extracted.hlsManifestUrl, it.codec, 0, 0, it.bitrate, false, it.audioTrackName, it.audioTrackId, it.originalAudio, visionOsFormat = it, isLive = extracted.isLive)
                        })
                        audioStreams = hlsAudio
                        selectedAudio = selectAudioStream(audioStreams, audioCodec)
                        val hlsChoices = extracted.formats.filter { !it.audio && it.height > 0 }.map {
                            PlayerChoice(extracted.hlsManifestUrl, it.codec, it.height, it.fps, it.bitrate, false, isLive = extracted.isLive)
                        }.distinctBy { "${it.height}-${it.fps}-${it.codec}" }.sortedByDescending { it.height }
                        availableStreams = hlsChoices.ifEmpty {
                            listOf(PlayerChoice(extracted.hlsManifestUrl, "HLS", 0, 0, 0, false, isLive = extracted.isLive))
                        }
                        selectVideoStream(availableStreams, codec, quality, prioritizeQualityOverCodec)?.let { chosen -> error = null; play(chosen) }
                        AppLog.event("player VISIONOS HLS video=$videoId isLive=${extracted.isLive} streams=${availableStreams.size} audio=${audioStreams.size}")
                    }
                } else if (activeTransport == VodTransport.DASH) {
                    if (extracted.isLive && extracted.dashManifestUrl.isNotBlank()) {
                        visionOsPlayback = extracted
                        audioStreams = dedupeAudioChoices(extracted.formats.filter { it.audio }.map {
                            PlayerChoice(extracted.dashManifestUrl, it.codec, 0, 0, it.bitrate, false, it.audioTrackName, it.audioTrackId, it.originalAudio, isLive = true)
                        })
                        selectedAudio = selectAudioStream(audioStreams, audioCodec)
                        val dashChoices = extracted.formats.filter { !it.audio && it.height > 0 }.map {
                            PlayerChoice(extracted.dashManifestUrl, it.codec, it.height, it.fps, it.bitrate, false, isLive = true)
                        }.distinctBy { "${it.height}-${it.fps}-${it.codec}" }.sortedByDescending { it.height }
                        availableStreams = dashChoices.ifEmpty {
                            listOf(PlayerChoice(extracted.dashManifestUrl, "DASH", 0, 0, 0, false, isLive = true))
                        }
                        selectVideoStream(availableStreams, codec, quality, prioritizeQualityOverCodec)?.let { chosen -> error = null; play(chosen) }
                        AppLog.event("player VISIONOS live DASH video=$videoId streams=${availableStreams.size} audio=${audioStreams.size}")
                    } else {
                        val dashFormats = extracted.formats.filter { it.indexEnd > 0L && it.initEnd >= 0L }
                        val dashAudio = dedupeAudioChoices(dashFormats.filter { it.audio }.map {
                            PlayerChoice(it.url, it.codec, 0, 0, it.bitrate, false, it.audioTrackName, it.audioTrackId, it.originalAudio, visionOsFormat = it, isLive = extracted.isLive)
                        })
                        val dashVideo = dashFormats.filter { !it.audio && it.height > 0 }.map {
                            PlayerChoice(it.url, it.codec, it.height, it.fps, it.bitrate, true, visionOsFormat = it, isLive = extracted.isLive)
                        }.distinctBy { "${it.height}-${it.fps}-${it.codec}" }.sortedByDescending { it.height }
                        if (dashVideo.isEmpty() || dashAudio.isEmpty()) {
                            error = if (extracted.isLive) "ANDROID_VR returned no DASH manifest for this live stream" else "VISIONOS returned no DASH formats for this video"
                        } else {
                            visionOsPlayback = extracted
                            audioStreams = dashAudio
                            selectedAudio = selectAudioStream(audioStreams, audioCodec)
                            availableStreams = dashVideo
                            selectVideoStream(availableStreams, codec, quality, prioritizeQualityOverCodec)?.let { chosen -> error = null; play(chosen) }
                            AppLog.event("player VISIONOS DASH video=$videoId videoStreams=${availableStreams.size} audioStreams=${audioStreams.size}")
                        }
                    }
                }
            }.onFailure {
                AppLog.failure("player VISIONOS VOD video=$videoId", it)
                error = it.message ?: "VISIONOS playback failed"
            }
        }
        if (useSabrPath && availableStreams.isEmpty()) {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.sabrPlaybackInfo(videoId) } }.onSuccess { extracted ->
                sabrPlayback = extracted
                YouTubeRepository.videoDetails(videoId)?.let { videoMetadata = stableMetadata(it) }
                // A completed live replay may temporarily have no reported duration. Only the
                // explicit player live state may enable live UI and writable live chat.
                val isLiveVideo = videoMetadata?.isLive == true
                audioStreams = extracted.formats.filter { it.audio }.map {
                    PlayerChoice(extracted.serverAbrStreamingUrl, it.codec, 0, 0, it.bitrate,
                        false, it.audioTrackName, it.audioTrackId, it.originalAudio, it, isLive = isLiveVideo)
                }
                selectedAudio = selectAudioStream(audioStreams, audioCodec)
                availableStreams = extracted.formats.filter { !it.audio && it.height > 0 }.map {
                    PlayerChoice(extracted.serverAbrStreamingUrl, it.codec, it.height, it.fps,
                        it.bitrate, true, sabrFormat = it, isLive = isLiveVideo)
                }.distinctBy { "${it.height}-${it.fps}-${it.codec}" }.sortedByDescending { it.height }
                selectVideoStream(availableStreams, codec, quality, prioritizeQualityOverCodec)?.let { chosen -> error = null; play(chosen) }
                AppLog.event("player SABR primary video=$videoId videoStreams=${availableStreams.size} audioStreams=${audioStreams.size}")
            }.onFailure {
                val freshDetails = runCatching { withContext(Dispatchers.IO) { YouTubeRepository.refreshLiveStatus(videoId) } }.getOrNull()
                    ?: YouTubeRepository.videoDetails(videoId)
                videoMetadata = stableMetadata(freshDetails)
                if (videoMetadata?.isUpcoming == true && videoMetadata?.isLive != true) {
                    error = null
                    PlaybackLoadStatus.clear(videoId)
                } else {
                    AppLog.failure("player SABR primary video=$videoId", it)
                }
            }
        }
        if (useSabrPath && availableStreams.isEmpty() && videoMetadata?.isUpcoming != true) {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.playerStreams(videoId) } }.onSuccess { extracted ->
                audioStreams = extracted.filter { it.audio }.map { PlayerChoice(it.url, it.codec, 0, 0, it.bitrate, false, it.audioTrackName, it.audioTrackId, it.originalAudio, isLive = it.isLive) }
                selectedAudio = selectAudioStream(audioStreams, audioCodec)
                availableStreams = extracted.filter { !it.audio && (it.height > 0 || it.isLive) }
                    .map { PlayerChoice(it.url, it.codec, it.height, it.fps, it.bitrate, it.videoOnly, isLive = it.isLive) }
                    .sortedWith(compareByDescending<PlayerChoice> { it.videoOnly }.thenByDescending { it.height })
                    .distinctBy { "${it.height}-${it.fps}-${it.codec}" }
                    .sortedByDescending { it.height }
                YouTubeRepository.videoDetails(videoId)?.let { videoMetadata = stableMetadata(it) }
                selectVideoStream(availableStreams, codec, quality, prioritizeQualityOverCodec)?.let { chosen -> error = null; play(chosen) }
            }.onFailure { e ->
                AppLog.failure("player repository fallback video=$videoId", e)
                if (availableStreams.isEmpty()) error = e.message.orEmpty()
            }
        }
    }
    LaunchedEffect(videoId, commentsRefresh) {
        commentsLoading = true
        commentsError = null
        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.videoComments(videoId) } }
            .onSuccess { page ->
                comments = page.items
                commentsContinuation = page.continuation
                createCommentParams = page.createCommentParams
            }
            .onFailure { if (!it.isExpectedCancellation()) commentsError = it.message ?: "Could not load comments" }
        commentsLoading = false
    }
    fun loadMoreComments() {
        val token = commentsContinuation ?: return
        if (commentsLoading) return
        commentsLoading = true
        commentsError = null
        commentsContinuation = null
        scope.launch {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.videoCommentsPage(token) } }
                .onSuccess { page ->
                    comments = (comments + page.items).distinctBy { it.id }
                    commentsContinuation = page.continuation
                }
                .onFailure { failure ->
                    commentsContinuation = token
                    commentsError = failure.message ?: "Could not load more comments"
                }
            commentsLoading = false
        }
    }
    fun updateRating(target: VideoRating) {
        if (interactionBusy) return
        val next = if (interactions.rating == target) VideoRating.NONE else target
        val previous = interactions
        val updatedLikes = optimisticLikeText(previous.likeText, previous.rating, next)
        interactionBusy = true
        scope.launch {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.rateVideo(videoId, next) } }
                .onSuccess { interactions = previous.copy(rating = next, likeText = updatedLikes) }
                .onFailure { AppLog.failure("video rating video=$videoId", it); android.widget.Toast.makeText(context, it.message ?: "Could not update rating", android.widget.Toast.LENGTH_SHORT).show() }
            interactionBusy = false
        }
    }
    fun updateSubscription() {
        if (subscriptionBusy) return
        val next = !interactions.subscribed
        val previous = interactions
        interactions = interactions.copy(subscribed = next)
        subscriptionBusy = true
        scope.launch {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.setSubscription(previous.channelId, next) } }
                .onSuccess {
                    interactions = interactions.copy(
                        subscribed = next,
                        subscriberText = optimisticSubscriberText(previous.subscriberText, next),
                    )
                }
                .onFailure { interactions = previous; AppLog.failure("video subscription channel=${previous.channelId}", it); android.widget.Toast.makeText(context, it.message ?: "Could not update subscription", android.widget.Toast.LENGTH_SHORT).show() }
            subscriptionBusy = false
        }
    }
    fun loadMoreRelated() {
        val token = interactions.relatedContinuation ?: return
        if (relatedLoading) return
        relatedLoading = true
        relatedError = null
        interactions = interactions.copy(relatedContinuation = null)
        scope.launch {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.relatedVideosPage(token) } }
                .onSuccess { page ->
                    interactions = interactions.copy(
                        related = (interactions.related + page.items).filter { it.id != videoId }.distinctBy { it.id },
                        relatedContinuation = page.continuation,
                    )
                }
                .onFailure {
                    interactions = interactions.copy(relatedContinuation = token)
                    relatedError = it.message ?: "Could not load more recommendations"
                }
            relatedLoading = false
        }
    }
    LaunchedEffect(videoId) {
        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.videoInteractions(videoId) } }
            .onSuccess { state ->
                interactions = state
                isOwnChannel = runCatching {
                    withContext(Dispatchers.IO) { YouTubeRepository.isSignedInChannel(state.channelId) }
                }.onFailure { AppLog.failure("video own-channel check channel=${state.channelId}", it) }
                    .getOrDefault(false)
            }
            .onFailure { AppLog.failure("video interactions video=$videoId", it) }
    }
    LaunchedEffect(url) {
        val videoId = Regex("[?&]v=([^&]+)").find(url)?.groupValues?.get(1) ?: url.substringAfterLast('/')
        // Unknown until playback actually starts. Initializing this to zero made a resumed video send
        // an impossible first interval such as 0:00 -> 10:01, which YouTube silently ignored along
        // with the rest of that tracking session.
        var lastReported = -1L
        var trackingPrepared = false
        while (true) {
            delay(if (lastReported < 0L) 1_500 else 10_000)
            val current = player.currentPosition.coerceAtLeast(0L)
            if (player.isPlaying && !trackingPrepared) {
                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.preparePlaybackTracking(videoId) } }
                    .onFailure { AppLog.failure("playback tracking prepare video=$videoId", it) }
                trackingPrepared = true
            }
            if (player.isPlaying && lastReported < 0L) {
                // Start the watch interval at the actual playback point. A one-second lead gives the
                // first beacon a real non-empty range without pretending the skipped head was watched.
                lastReported = (current - 1_000L).coerceAtLeast(0L)
            }
            if (player.isPlaying && current > lastReported) {
                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.reportPlayback(videoId, lastReported, current) } }
                lastReported = current
            } else if (current < lastReported) lastReported = current
        }
    }
    val tablet = LocalConfiguration.current.smallestScreenWidthDp >= 600
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, player) {
        var stoppedOutsideApp = false
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP) {
                stoppedOutsideApp = true
                if (!activity.getSharedPreferences("settings", 0).getBoolean("background_play", false)) {
                    player.pause()
                }
            } else if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME && stoppedOutsideApp) {
                // Some devices keep MediaCodec bound to the destroyed background SurfaceView. Merely
                // assigning PlayerView again leaves that codec rendering audio with a frozen frame.
                // Toggle only the video track so ExoPlayer recreates its video renderer/codec while
                // retaining the active media source, SABR buffers, audio renderer and position.
                val position = player.currentPosition.coerceAtLeast(0L)
                val trackParameters = player.trackSelectionParameters
                player.trackSelectionParameters = trackParameters.buildUpon()
                    .setTrackTypeDisabled(com.google.android.exoplayer2.C.TRACK_TYPE_VIDEO, true)
                    .build()
                currentPlayerView?.let { view ->
                    view.player = null
                    view.player = player
                    activity.visiblePlayerView(view)
                }
                player.trackSelectionParameters = trackParameters
                player.seekTo(position)
                stoppedOutsideApp = false
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (miniplayerDismissed) {
        LaunchedEffect(Unit) { onBack() }
        return
    }

    if (activity.pipMode) {
        Box(Modifier.fillMaxSize().background(ComposeColor.Black)) {
            if (videoMetadata?.isUpcoming != true || videoMetadata?.isLive == true || hasStartedPlayback) AndroidView(
                factory = { context -> PlayerView(context).apply {
                    setBackgroundColor(Color.BLACK)
                    setShutterBackgroundColor(Color.BLACK)
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                    attachPlayerView(this)
                } },
                modifier = Modifier.fillMaxSize().background(ComposeColor.Black),
                update = {
                    it.setBackgroundColor(Color.BLACK)
                    it.setShutterBackgroundColor(Color.BLACK)
                    it.useController = false
                    it.hideController()
                    attachPlayerView(it)
                }
            )
            if (autoplayPending && autoplayNext != null) Box(Modifier.matchParentSize().background(ComposeColor.Black))
        }
        return
    }

    if (isMinimized) {
        var downwardDrag by remember { mutableFloatStateOf(0f) }
        val animatedOffset by animateFloatAsState(
            targetValue = downwardDrag.coerceAtLeast(0f),
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "video_mini_drag"
        )
        val miniAlpha = (1f - (animatedOffset / 100f)).coerceIn(0f, 1f)

        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(66.dp)
                    .offset { IntOffset(0, animatedOffset.roundToInt()) }
                    .graphicsLayer { alpha = miniAlpha }
                    .pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragStart = { downwardDrag = 0f },
                            onVerticalDrag = { change, amount ->
                                change.consume()
                                downwardDrag += amount
                            },
                            onDragEnd = {
                                if (downwardDrag > 48f) {
                                    miniplayerDismissed = true
                                    onBack()
                                }
                                downwardDrag = 0f
                            },
                            onDragCancel = { downwardDrag = 0f }
                        )
                    }
                    .clickable {
                        isMinimized = false
                        onPlayerMode?.invoke(true)
                    },
                tonalElevation = 6.dp
            ) {
                Row(Modifier.padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ComposeColor.Black)
                    ) {
                        AndroidView(
                            factory = {
                                PlayerView(it).apply {
                                    useController = false
                                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                                    setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                                    attachPlayerView(this)
                                }
                            },
                            modifier = Modifier.fillMaxSize(),
                            update = {
                                it.useController = false
                                it.hideController()
                                attachPlayerView(it)
                            }
                        )
                    }
                    Column(Modifier.padding(horizontal = 10.dp).weight(1f)) {
                        Text(videoMetadata?.title ?: "Video", Modifier.autoMarquee(), maxLines = 1, softWrap = false, style = MaterialTheme.typography.titleSmall)
                        VerifiedChannelName(
                            displayChannelName(videoMetadata?.author, channelInfo?.name),
                            channelInfo?.verified == true || videoMetadata?.authorVerified == true,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    var playing by remember { mutableStateOf(player.isPlaying) }
                    DisposableEffect(player) {
                        val playListener = object : Player.Listener {
                            override fun onIsPlayingChanged(isPlaying: Boolean) { playing = isPlaying }
                        }
                        player.addListener(playListener)
                        onDispose { player.removeListener(playListener) }
                    }
                    IconButton(onClick = { if (playing) player.pause() else player.play() }) {
                        Icon(if (playing) Icons.Default.Pause else Icons.Default.PlayArrow, "Play or pause")
                    }
                    IconButton(onClick = { miniplayerDismissed = true; onBack() }) {
                        Icon(Icons.Default.Close, "Close")
                    }
                }
            }
        }
        return
    }

    if (fullscreen) {
        Box(Modifier.fillMaxSize().background(ComposeColor.Black)) {
            AndroidView(
                factory = { context -> PlayerView(context).apply { useController = true; controllerShowTimeoutMs = 3_000; resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT; setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS); setControllerVisibilityListener(PlayerControlView.VisibilityListener { visibility -> controllerVisible = visibility == View.VISIBLE; if (visibility == View.VISIBLE) bindPlaylistControls(this) }); attachPlayerView(this); post { bindPlaylistControls(this); (findViewById<View>(com.google.android.exoplayer2.ui.R.id.exo_position)?.parent as? View)?.let { bottomControls -> val inset = (8f * context.resources.displayMetrics.density).roundToInt(); bottomControls.setPadding(bottomControls.paddingLeft, bottomControls.paddingTop, bottomControls.paddingRight, maxOf(bottomControls.paddingBottom, inset)) }; hideController(); controllerVisible = false } } },
                update = { attachPlayerView(it); bindPlaylistControls(it) },
                modifier = Modifier.fillMaxSize()
            )
            if (!hasStartedPlayback || (PlaybackPreferences.showSabrBackoffDuringBuffering && playbackState == Player.STATE_BUFFERING && videoLoadMessage?.startsWith("SABR requested backoff") == true)) videoLoadMessage?.let { message ->
                PlaybackLoadingStatus(message, Modifier.align(Alignment.TopCenter).padding(top = 12.dp))
            }
            PremiereCountdownOverlay(videoId, videoMetadata, hasStartedPlayback, Modifier.matchParentSize())
            if (autoplayPending && autoplayNext != null) AutoplayCountdownOverlay(autoplayNext, autoplaySeconds, { autoplayPending = false }, Modifier.matchParentSize())
            AnimatedVisibility(controllerVisible, modifier = Modifier.align(Alignment.TopCenter)) { Row(
                Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 2.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { fullscreen = false; activity.fullscreen(false) }) {
                    Icon(Icons.Default.FullscreenExit, "Exit fullscreen", tint = ComposeColor.White)
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = { showPlayerSettings = true }) { Icon(Icons.Default.Settings, "Player settings", tint = ComposeColor.White) }
                if (Build.VERSION.SDK_INT >= 26) IconButton(onClick = { activity.pip() }) { Icon(Icons.Default.PictureInPicture, "Picture in picture", tint = ComposeColor.White) }
            } }
        }
    } else {
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            if (tablet) {
                Row(Modifier.fillMaxSize()) {
                    Column(Modifier.weight(1.15f).verticalScroll(rememberScrollState())) {
                        Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(ComposeColor.Black)) {
                            if (videoMetadata?.isUpcoming != true || videoMetadata?.isLive == true || hasStartedPlayback) AndroidView({ PlayerView(it).apply { useController = true; resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT; setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS); setControllerVisibilityListener(PlayerControlView.VisibilityListener { visibility -> if (visibility == View.VISIBLE) bindPlaylistControls(this) }); attachPlayerView(this); post { bindPlaylistControls(this) } } }, Modifier.fillMaxSize(), update = { attachPlayerView(it); bindPlaylistControls(it) })
                            if (!hasStartedPlayback || (PlaybackPreferences.showSabrBackoffDuringBuffering && playbackState == Player.STATE_BUFFERING && videoLoadMessage?.startsWith("SABR requested backoff") == true)) videoLoadMessage?.let { message ->
                                PlaybackLoadingStatus(message, Modifier.align(Alignment.TopCenter).padding(top = 12.dp))
                            }
                            PremiereCountdownOverlay(videoId, videoMetadata, hasStartedPlayback, Modifier.matchParentSize())
                            if (autoplayPending && autoplayNext != null) AutoplayCountdownOverlay(autoplayNext, autoplaySeconds, { autoplayPending = false }, Modifier.matchParentSize())
                        }
                        Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { isMinimized = true }) { Icon(Icons.Default.ArrowBack, "Back") }
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = { showPlayerSettings = true }) { Icon(Icons.Default.Settings, "Player settings") }
                            IconButton(onClick = { fullscreen = true; activity.fullscreen(true) }) { Icon(Icons.Default.Fullscreen, "Fullscreen") }
                            if (Build.VERSION.SDK_INT >= 26) IconButton(onClick = { activity.pip() }) { Icon(Icons.Default.PictureInPicture, "Picture in picture") }
                        }
                        ExpandableCommentText(
                            videoMetadata?.title ?: "Video",
                            Modifier.fillMaxWidth().clickable { phonePanel = VideoPhonePanel.DETAILS }.padding(horizontal = 16.dp, vertical = 12.dp),
                            style = MaterialTheme.typography.titleLarge,
                            collapsedMaxLines = 3,
                        )
                        Text(
                            if (videoMetadata == null) "" else listOfNotNull(
                                videoAudienceText(videoMetadata),
                                displayPublishedDate(videoMetadata?.publishedDate),
                            ).joinToString(" • "),
                            Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) }
                        LazyRow(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            item { VideoActionButton(Icons.Default.ThumbUp, interactions.likeText.ifBlank { videoMetadata?.likeText.orEmpty().ifBlank { "Like" } }, interactions.rating == VideoRating.LIKE, YouTubeRepository.signedIn() && !interactionBusy) { updateRating(VideoRating.LIKE) } }
                            item { VideoActionButton(Icons.Default.ThumbDown, "Dislike", interactions.rating == VideoRating.DISLIKE, YouTubeRepository.signedIn() && !interactionBusy) { updateRating(VideoRating.DISLIKE) } }
                            item { VideoActionButton(Icons.Default.Share, "Share") { shareVideoLink(context, "https://youtu.be/$videoId") } }
                            item { VideoActionButton(Icons.Default.Create, "Share in a Community Post", enabled = YouTubeRepository.signedIn()) { showSharePost = true } }
                            item { VideoActionButton(Icons.Default.PlaylistAdd, "Save", enabled = YouTubeRepository.signedIn()) { showSavePlaylist = true } }
                            if (YouTubeRepository.signedIn() && !interactions.reportParams.isNullOrBlank()) {
                                item { VideoActionButton(Icons.Default.Flag, "Report") { videoReportTarget = Triple(interactions.reportParams!!, interactions.reportFlowType, videoId) } }
                            }
                        }
                        HorizontalDivider()
                        val phoneChannelTarget = videoMetadata?.authorUrl?.takeIf { it.isNotBlank() }
                            ?: channelInfo?.channelId?.takeIf { it.isNotBlank() }?.let { "https://www.youtube.com/channel/$it" }
                            ?: interactions.channelId.takeIf { it.isNotBlank() }?.let { "https://www.youtube.com/channel/$it" }
                        Row(Modifier.fillMaxWidth().clickable(enabled = onOpenChannel != null && phoneChannelTarget != null) {
                            phoneChannelTarget?.let { onOpenChannel?.invoke(it) }
                        }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            val avatar = channelInfo?.thumbnail?.takeIf { it.isNotBlank() } ?: videoMetadata?.authorAvatar
                            if (!avatar.isNullOrBlank()) AsyncImage(avatar, null, Modifier.size(42.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                            else Surface(Modifier.size(42.dp), CircleShape, color = MaterialTheme.colorScheme.primaryContainer) { Icon(Icons.Default.Person, null, Modifier.padding(9.dp)) }
                            Column(Modifier.padding(horizontal = 12.dp).weight(1f)) {
                                VerifiedChannelName(
                                    displayChannelName(videoMetadata?.author, channelInfo?.name),
                                    channelInfo?.verified == true || videoMetadata?.authorVerified == true,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                if (interactions.subscriberText.isNotBlank()) {
                                    Text(interactions.subscriberText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            if (!isOwnChannel) Button(onClick = { updateSubscription() }, enabled = YouTubeRepository.signedIn() && !subscriptionBusy && interactions.channelId.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = if (interactions.subscribed) MaterialTheme.colorScheme.surfaceVariant else ComposeColor(0xFFFF0000), contentColor = if (interactions.subscribed) MaterialTheme.colorScheme.onSurfaceVariant else ComposeColor.White), contentPadding = PaddingValues(horizontal = 14.dp)) { Text(if (!YouTubeRepository.signedIn()) "Sign in to subscribe" else if (interactions.subscribed) "Subscribed" else "Subscribe") }
                        }
                        HorizontalDivider()
                        val isLiveVideo = videoMetadata?.isLive == true || videoMetadata?.isUpcoming == true || selectedStream?.isLive == true || availableStreams.any { it.isLive }
                        LiveOrCommentsPreviewCard(
                            isLiveVideo = isLiveVideo,
                            comments = comments,
                            commentsLoading = commentsLoading,
                            onOpen = { page -> phonePanel = if (page == 0) VideoPhonePanel.LIVE_CHAT else VideoPhonePanel.COMMENTS }
                        )
                    }
                    Box(Modifier.width(1.dp).fillMaxHeight().background(MaterialTheme.colorScheme.outlineVariant))
                    when (phonePanel) {
                        VideoPhonePanel.MAIN -> Column(Modifier.weight(0.85f).fillMaxHeight()) {
                            Text("Recommended", Modifier.padding(horizontal = 16.dp, vertical = 18.dp), style = MaterialTheme.typography.titleLarge)
                            HorizontalDivider()
                            LazyColumn(Modifier.fillMaxSize()) {
                                items(interactions.related, key = { "tablet-related-${it.id}" }) { related ->
                                    FeedRow(related) {
                                        if (related.playlist && onOpenPlaylist != null) onOpenPlaylist(related.url)
                                        else onOpenVideo?.invoke(related.url)
                                    }
                                }
                                item {
                                    if (interactions.relatedContinuation != null && !relatedLoading && relatedError == null) LaunchedEffect(interactions.relatedContinuation) { loadMoreRelated() }
                                    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                        when {
                                            relatedLoading -> CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 3.dp)
                                            relatedError != null -> TextButton(onClick = { loadMoreRelated() }) { Text("Retry loading recommendations") }
                                        }
                                    }
                                }
                            }
                        }
                        VideoPhonePanel.LIVE_CHAT, VideoPhonePanel.COMMENTS -> {
                            val isLiveVideo = videoMetadata?.isLive == true || videoMetadata?.isUpcoming == true || selectedStream?.isLive == true || availableStreams.any { it.isLive }
                            LiveAndCommentsPanel(
                                videoId = videoId,
                                isLiveVideo = isLiveVideo,
                                initialPage = if (phonePanel == VideoPhonePanel.LIVE_CHAT) 0 else 1,
                                comments = comments,
                                commentsLoading = commentsLoading,
                                commentsContinuation = commentsContinuation,
                                commentsError = commentsError,
                                createCommentParams = createCommentParams,
                                commentsRefresh = { commentsRefresh++ },
                                onCommentPosted = { posted ->
                                    if (posted.id.startsWith("local-")) commentsRefresh++
                                    else comments = (listOf(posted) + comments).distinctBy { it.id }
                                },
                                onCommentsChanged = { comments = it },
                                onLoadMore = ::loadMoreComments,
                                onClose = { phonePanel = VideoPhonePanel.MAIN },
                                modifier = Modifier.weight(0.85f).fillMaxHeight()
                            )
                        }
                        VideoPhonePanel.DETAILS -> Column(Modifier.weight(0.85f).fillMaxHeight()) {
                            val views = videoAudienceCount(videoMetadata)
                            val likesText = interactions.likeText.ifBlank { videoMetadata?.likeText.orEmpty().ifBlank { "—" } }
                            val published = displayPublishedDate(videoMetadata?.publishedDate)
                            val description = descriptionText(videoMetadata?.description.orEmpty())
                            Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("Description", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                                IconButton(onClick = { phonePanel = VideoPhonePanel.MAIN }) { Icon(Icons.Default.Close, "Close details") }
                            }
                            HorizontalDivider()
                            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
                                ExpandableCommentText(videoMetadata?.title ?: "Video", style = MaterialTheme.typography.titleMedium, collapsedMaxLines = 10)
                                Row(Modifier.padding(vertical = 18.dp), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                                    Column { Text(if (views >= 0) formatCount(views) else "—", style = MaterialTheme.typography.titleLarge); Text(videoAudienceLabel(videoMetadata), style = MaterialTheme.typography.labelMedium) }
                                    Column { Text(likesText, style = MaterialTheme.typography.titleLarge); Text("Likes", style = MaterialTheme.typography.labelMedium) }
                                    Column { Text(published ?: "—", style = MaterialTheme.typography.titleMedium); Text("Published", style = MaterialTheme.typography.labelMedium) }
                                }
                                HorizontalDivider(Modifier.padding(bottom = 16.dp))
                                if (description.isBlank()) Text("No description was provided.") else InteractiveDescription(
                                    description, videoMetadata?.descriptionLinks.orEmpty(),
                                    { seconds -> player.seekTo(seconds * 1_000L) },
                                    { target ->
                                        val resolved = unwrapYouTubeRedirect(target)
                                        val uri = android.net.Uri.parse(resolved)
                                        val channelPath = uri.host?.endsWith("youtube.com", true) == true && (uri.path.orEmpty().startsWith("/@") || uri.path.orEmpty().startsWith("/channel/"))
                                        val isPlaylist = uri.host?.endsWith("youtube.com", true) == true &&
                                            (uri.path == "/playlist" || !uri.getQueryParameter("list").isNullOrBlank())
                                        if (channelPath && onOpenChannel != null) { phonePanel = VideoPhonePanel.MAIN; onOpenChannel(resolved) }
                                        else if (isPlaylist && onOpenPlaylist != null) { phonePanel = VideoPhonePanel.MAIN; onOpenPlaylist(resolved) }
                                        else activity.openExternalLink(uri)
                                    },
                                )
                            }
                        }
                    }
                }
            } else Column(Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).background(ComposeColor.Black)) {
                        if (videoMetadata?.isUpcoming != true || videoMetadata?.isLive == true || hasStartedPlayback) AndroidView({ PlayerView(it).apply { useController = true; resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT; setShowBuffering(PlayerView.SHOW_BUFFERING_ALWAYS); setControllerVisibilityListener(PlayerControlView.VisibilityListener { visibility -> if (visibility == View.VISIBLE) bindPlaylistControls(this) }); attachPlayerView(this); post { bindPlaylistControls(this) } } }, Modifier.fillMaxSize(), update = { attachPlayerView(it); bindPlaylistControls(it) })
                        if (!hasStartedPlayback || (PlaybackPreferences.showSabrBackoffDuringBuffering && playbackState == Player.STATE_BUFFERING && videoLoadMessage?.startsWith("SABR requested backoff") == true)) videoLoadMessage?.let { message -> PlaybackLoadingStatus(message, Modifier.align(Alignment.TopCenter).padding(top = 12.dp)) }
                        PremiereCountdownOverlay(videoId, videoMetadata, hasStartedPlayback, Modifier.matchParentSize())
                        if (autoplayPending && autoplayNext != null) AutoplayCountdownOverlay(autoplayNext, autoplaySeconds, { autoplayPending = false }, Modifier.matchParentSize())
                    }
                    Row(Modifier.fillMaxWidth().padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (phonePanel == VideoPhonePanel.MAIN) isMinimized = true else phonePanel = VideoPhonePanel.MAIN }) { Icon(Icons.Default.ArrowBack, "Back") }
                        Spacer(Modifier.weight(1f))
                        IconButton(onClick = { showPlayerSettings = true }) { Icon(Icons.Default.Settings, "Player settings") }
                        IconButton(onClick = { fullscreen = true; activity.fullscreen(true) }) { Icon(Icons.Default.Fullscreen, "Fullscreen") }
                        if (Build.VERSION.SDK_INT >= 26) IconButton(onClick = { activity.pip() }) { Icon(Icons.Default.PictureInPicture, "Picture in picture") }
                    }
                val isLiveVideo = videoMetadata?.isLive == true || videoMetadata?.isUpcoming == true || selectedStream?.isLive == true || availableStreams.any { it.isLive }
                if (phonePanel == VideoPhonePanel.LIVE_CHAT || phonePanel == VideoPhonePanel.COMMENTS) {
                    LiveAndCommentsPanel(
                        videoId = videoId,
                        isLiveVideo = isLiveVideo,
                        initialPage = if (phonePanel == VideoPhonePanel.LIVE_CHAT) 0 else 1,
                        comments = comments,
                        commentsLoading = commentsLoading,
                        commentsContinuation = commentsContinuation,
                        commentsError = commentsError,
                        createCommentParams = createCommentParams,
                        commentsRefresh = { commentsRefresh++ },
                        onCommentPosted = { posted ->
                            if (posted.id.startsWith("local-")) commentsRefresh++
                            else comments = (listOf(posted) + comments).distinctBy { it.id }
                        },
                        onCommentsChanged = { comments = it },
                        onLoadMore = ::loadMoreComments,
                        onClose = { phonePanel = VideoPhonePanel.MAIN },
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    )
                } else {
                    LazyColumn(Modifier.weight(1f).fillMaxWidth()) {
                        item {
                        when (phonePanel) {
                            VideoPhonePanel.DETAILS -> {
                                val views = videoAudienceCount(videoMetadata)
                                val likesText = interactions.likeText.ifBlank { videoMetadata?.likeText.orEmpty().ifBlank { "—" } }
                                val published = displayPublishedDate(videoMetadata?.publishedDate)
                                val description = descriptionText(videoMetadata?.description.orEmpty())
                                Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("Description", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                                    IconButton(onClick = { phonePanel = VideoPhonePanel.MAIN }) { Icon(Icons.Default.Close, "Close details") }
                                }
                                ExpandableCommentText(videoMetadata?.title ?: "Video", Modifier.padding(horizontal = 16.dp), style = MaterialTheme.typography.titleMedium, collapsedMaxLines = 10)
                                Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(28.dp)) {
                                    Column { Text(if (views >= 0) formatCount(views) else "—", style = MaterialTheme.typography.titleLarge); Text(videoAudienceLabel(videoMetadata), style = MaterialTheme.typography.labelMedium) }
                                    Column { Text(likesText, style = MaterialTheme.typography.titleLarge); Text("Likes", style = MaterialTheme.typography.labelMedium) }
                                    Column { Text(published ?: "—", style = MaterialTheme.typography.titleMedium); Text("Published", style = MaterialTheme.typography.labelMedium) }
                                }
                                HorizontalDivider()
                                if (description.isBlank()) Text("No description was provided.", Modifier.padding(16.dp))
                                else Box(Modifier.padding(16.dp)) {
                                    InteractiveDescription(
                                        description,
                                        videoMetadata?.descriptionLinks.orEmpty(),
                                        { seconds -> player.seekTo(seconds * 1_000L) },
                                        { target ->
                                            val resolved = unwrapYouTubeRedirect(target)
                                            val uri = android.net.Uri.parse(resolved)
                                            val channelPath = uri.host?.endsWith("youtube.com", true) == true &&
                                                (uri.path.orEmpty().startsWith("/@") || uri.path.orEmpty().startsWith("/channel/"))
                                            val isPlaylist = uri.host?.endsWith("youtube.com", true) == true &&
                                                (uri.path == "/playlist" || !uri.getQueryParameter("list").isNullOrBlank())
                                            if (channelPath && onOpenChannel != null) {
                                                phonePanel = VideoPhonePanel.MAIN
                                                onOpenChannel(resolved)
                                            } else if (isPlaylist && onOpenPlaylist != null) {
                                                phonePanel = VideoPhonePanel.MAIN
                                                onOpenPlaylist(resolved)
                                            } else activity.openExternalLink(uri)
                                        },
                                    )
                                }
                            }
                            VideoPhonePanel.COMMENTS, VideoPhonePanel.LIVE_CHAT -> {}
                            VideoPhonePanel.MAIN -> {
                                Text(videoMetadata?.title ?: "Video", Modifier.fillMaxWidth().clickable { phonePanel = VideoPhonePanel.DETAILS }.padding(horizontal = 16.dp, vertical = 12.dp), style = MaterialTheme.typography.titleLarge)
                                Text(if (videoMetadata == null) "" else listOfNotNull(videoAudienceText(videoMetadata), displayPublishedDate(videoMetadata?.publishedDate)).joinToString(" • "), Modifier.padding(horizontal = 16.dp, vertical = 2.dp), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) }
                                LazyRow(Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    item { VideoActionButton(Icons.Default.ThumbUp, interactions.likeText.ifBlank { videoMetadata?.likeText.orEmpty().ifBlank { "Like" } }, interactions.rating == VideoRating.LIKE, YouTubeRepository.signedIn() && !interactionBusy) { updateRating(VideoRating.LIKE) } }
                                    item { VideoActionButton(Icons.Default.ThumbDown, "Dislike", interactions.rating == VideoRating.DISLIKE, YouTubeRepository.signedIn() && !interactionBusy) { updateRating(VideoRating.DISLIKE) } }
                                    item { VideoActionButton(Icons.Default.Share, "Share") { shareVideoLink(context, "https://youtu.be/$videoId") } }
                                    item { VideoActionButton(Icons.Default.Create, "Share in a Community Post", enabled = YouTubeRepository.signedIn()) { showSharePost = true } }
                                    item { VideoActionButton(Icons.Default.PlaylistAdd, "Save", enabled = YouTubeRepository.signedIn()) { showSavePlaylist = true } }
                                    if (YouTubeRepository.signedIn() && !interactions.reportParams.isNullOrBlank()) {
                                        item { VideoActionButton(Icons.Default.Flag, "Report") { videoReportTarget = Triple(interactions.reportParams!!, interactions.reportFlowType, videoId) } }
                                    }
                                }
                                HorizontalDivider()
                                val tabletChannelTarget = videoMetadata?.authorUrl?.takeIf { it.isNotBlank() }
                                    ?: channelInfo?.channelId?.takeIf { it.isNotBlank() }?.let { "https://www.youtube.com/channel/$it" }
                                    ?: interactions.channelId.takeIf { it.isNotBlank() }?.let { "https://www.youtube.com/channel/$it" }
                                Row(Modifier.fillMaxWidth().clickable(enabled = onOpenChannel != null && tabletChannelTarget != null) { tabletChannelTarget?.let { onOpenChannel?.invoke(it) } }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    val avatar = channelInfo?.thumbnail?.takeIf { it.isNotBlank() } ?: videoMetadata?.authorAvatar
                                    if (!avatar.isNullOrBlank()) AsyncImage(avatar, null, Modifier.size(42.dp).clip(CircleShape), contentScale = ContentScale.Crop) else Surface(Modifier.size(42.dp), CircleShape, color = MaterialTheme.colorScheme.primaryContainer) { Icon(Icons.Default.Person, null, Modifier.padding(9.dp)) }
                                    Column(Modifier.padding(horizontal = 12.dp).weight(1f)) {
                                        VerifiedChannelName(
                                            displayChannelName(videoMetadata?.author, null, channelInfo?.name),
                                            channelInfo?.verified == true || videoMetadata?.authorVerified == true,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        if (interactions.subscriberText.isNotBlank()) {
                                            Text(interactions.subscriberText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    if (!isOwnChannel) Button(onClick = { updateSubscription() }, enabled = YouTubeRepository.signedIn() && !subscriptionBusy && interactions.channelId.isNotBlank(), colors = ButtonDefaults.buttonColors(containerColor = if (interactions.subscribed) MaterialTheme.colorScheme.surfaceVariant else ComposeColor(0xFFFF0000), contentColor = if (interactions.subscribed) MaterialTheme.colorScheme.onSurfaceVariant else ComposeColor.White), contentPadding = PaddingValues(horizontal = 14.dp)) { Text(if (!YouTubeRepository.signedIn()) "Sign in to subscribe" else if (interactions.subscribed) "Subscribed" else "Subscribe") }
                                }
                                HorizontalDivider()
                                LiveOrCommentsPreviewCard(
                                    isLiveVideo = isLiveVideo,
                                    comments = comments,
                                    commentsLoading = commentsLoading,
                                    onOpen = { page -> phonePanel = if (page == 0) VideoPhonePanel.LIVE_CHAT else VideoPhonePanel.COMMENTS }
                                )
                            }
                        }
                    }
                    if (phonePanel == VideoPhonePanel.MAIN && interactions.related.isNotEmpty()) {
                        item { HorizontalDivider(); Text("Recommended", Modifier.padding(horizontal = 16.dp, vertical = 14.dp), style = MaterialTheme.typography.titleLarge) }
                        items(interactions.related, key = { "related-${it.id}" }) { related ->
                            FeedRow(related) {
                                if (related.playlist && onOpenPlaylist != null) onOpenPlaylist(related.url)
                                else onOpenVideo?.invoke(related.url)
                            }
                        }
                        item {
                            if (interactions.relatedContinuation != null && !relatedLoading && relatedError == null) LaunchedEffect(interactions.relatedContinuation) { loadMoreRelated() }
                            Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                when {
                                    relatedLoading -> CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 3.dp)
                                    relatedError != null -> TextButton(onClick = { loadMoreRelated() }) { Text("Retry loading recommendations") }
                                }
                            }
                        }
                    }
                }
                }
            }
        }
    }
    if (showVideoDetails) AlertDialog(
        onDismissRequest = { showVideoDetails = false },
        confirmButton = { TextButton(onClick = { showVideoDetails = false }) { Text("Close") } },
        title = { Text("Video details") },
        text = {
            val views = videoAudienceCount(videoMetadata)
            val likesText = videoMetadata?.likeText?.takeIf { it.isNotBlank() } ?: "—"
            val publishedDate = displayPublishedDate(videoMetadata?.publishedDate)
            val rawDescription = videoMetadata?.description.orEmpty()
            val description = descriptionText(rawDescription)
            Column(Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState())) {
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Column { Text(if (views >= 0) formatCount(views) else "—", style = MaterialTheme.typography.titleLarge); Text(videoAudienceLabel(videoMetadata), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    Column { Text(likesText, style = MaterialTheme.typography.titleLarge); Text("Likes", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                Spacer(Modifier.height(16.dp))
                Text("Published", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(publishedDate ?: "Date unavailable", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = {
                        val link = "https://youtu.be/$videoId"
                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        clipboard.setPrimaryClip(android.content.ClipData.newPlainText("YouTube video", link))
                        android.widget.Toast.makeText(context, "Video link copied", android.widget.Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Default.Share, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Copy link")
                }
                HorizontalDivider(Modifier.padding(vertical = 16.dp))
                Text("Description", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                if (description.isBlank()) Text("No description was provided.", style = MaterialTheme.typography.bodyMedium)
                else InteractiveDescription(
                    text = description,
                    explicitLinks = videoMetadata?.descriptionLinks.orEmpty(),
                    onSeek = { seconds ->
                        showVideoDetails = false
                        player.seekTo(seconds * 1_000L)
                    },
                    onOpenUrl = { target ->
                        showVideoDetails = false
                        val resolvedTarget = unwrapYouTubeRedirect(target)
                        val uri = android.net.Uri.parse(resolvedTarget)
                        val channelPath = uri.host?.endsWith("youtube.com", true) == true &&
                            (uri.path.orEmpty().startsWith("/@") || uri.path.orEmpty().startsWith("/channel/"))
                        if (channelPath && onOpenChannel != null) {
                            showVideoDetails = false
                            onOpenChannel(resolvedTarget)
                        } else {
                            activity.openExternalLink(uri)
                        }
                    },
                )
            }
        }
    )
    if (showSavePlaylist) SaveVideoToPlaylistDialog(videoId) { showSavePlaylist = false }
    if (showSharePost) {
        val sharePreview = FeedItem(
            id = videoId,
            title = videoMetadata?.title.orEmpty().ifBlank { "Video" },
            subtitle = displayChannelName(videoMetadata?.author, channelInfo?.name),
            thumbnail = "https://i.ytimg.com/vi/$videoId/hqdefault.jpg",
            thumbnailWidth = 16,
            thumbnailHeight = 9,
            channelThumbnail = "",
            url = "https://youtu.be/$videoId",
        )
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { showSharePost = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        ) {
            CreateCommunityPostScreen(
                activity = activity,
                attachedVideo = sharePreview,
                onDismiss = { showSharePost = false },
                onPublish = { text, images, vid, pollType, pollOptions, schedSec ->
                    withContext(Dispatchers.IO) {
                        val ownUrl = YouTubeRepository.ownChannelUrl()
                        YouTubeRepository.createCommunityPost(ownUrl, text, images, vid, pollType, pollOptions, schedSec)
                    }
                    showSharePost = false
                    android.widget.Toast.makeText(
                        activity,
                        if (schedSec != null) "Post scheduled" else "Community post published",
                        android.widget.Toast.LENGTH_SHORT,
                    ).show()
                },
            )
        }
    }
    if (showPlayerSettings) AlertDialog(onDismissRequest = { showPlayerSettings = false }, confirmButton = { TextButton(onClick = { showPlayerSettings = false }) { Text("Done") } }, title = { Text("Playback settings") }, text = {
        Column(Modifier.fillMaxWidth().heightIn(max = 560.dp).verticalScroll(rememberScrollState())) {
            Text("Speed", style = MaterialTheme.typography.titleMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) { items(listOf(.5f, .75f, 1f, 1.25f, 1.5f, 2f)) { value -> FilterChip(speed == value, { speed = value; player.setPlaybackSpeed(value) }, { Text("${value}×") }) } }
            Spacer(Modifier.height(16.dp)); Text("Quality", style = MaterialTheme.typography.titleMedium)
            availableStreams.forEach { stream ->
                val bitrate = if (stream.bitrate > 0) " • ${"%.1f".format(stream.bitrate / 1_000_000.0)} Mbps" else ""
                val label = if (stream.height == 0) "Auto" else "${stream.height}p • ${if (stream.fps > 0) stream.fps else "?"} FPS • ${stream.codec.uppercase()}$bitrate"
                ListItem(headlineContent = { Text(label) }, leadingContent = { RadioButton(selectedStream == stream, onClick = null) }, modifier = Modifier.clickable { play(stream) })
            }
            Spacer(Modifier.height(16.dp)); Text("Audio track", style = MaterialTheme.typography.titleMedium)
            visibleAudioChoices(audioStreams, selectedAudio).forEach { audio ->
                val bitrate = if (audio.bitrate > 0) "${audio.bitrate / 1000} kbps" else "Unknown bitrate"
                ListItem(headlineContent = { Text(audioChoiceLabel(audio)) }, supportingContent = { Text("${audio.codec.uppercase()} • $bitrate") }, leadingContent = { RadioButton(selectedAudio?.let(::audioChoiceKey) == audioChoiceKey(audio), onClick = null) }, modifier = Modifier.clickable { selectedAudio = audio; selectedStream?.let(::play) })
            }
        }
    })
}

@Composable
private fun LoginScreen(clearCookies: Boolean = true, onBack: () -> Unit, onSignedIn: () -> Unit) {
    var loading by remember { mutableStateOf(true) }
    var completed by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onBack) { Icon(Icons.Default.Close, "Close login") }; Text("Sign in", style = MaterialTheme.typography.titleLarge) }
        if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
        AndroidView(factory = { context ->
            GoogleAccountStore.prepareForNewSignIn(clearCookies = clearCookies)
            WebView(context).apply {
                settings.javaScriptEnabled = true; settings.domStorageEnabled = true
                settings.userAgentString = settings.userAgentString.replace("; wv", "")
                CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        loading = false
                        val host = runCatching { android.net.Uri.parse(url.orEmpty()).host.orEmpty() }.getOrDefault("")
                        if (!completed && (host == "youtube.com" || host.endsWith(".youtube.com"))) {
                            CookieManager.getInstance().flush()
                            if (YouTubeRepository.signedIn()) {
                                completed = true
                                scope.launch {
                                    withContext(Dispatchers.IO) {
                                        YouTubeRepository.resetAccountSession()
                                        val profile = YouTubeRepository.currentAccountProfile()
                                        GoogleAccountStore.saveSignedInAccount(
                                            name = profile?.name ?: "Account",
                                            handle = profile?.handle.orEmpty(),
                                            email = profile?.email.orEmpty(),
                                            avatarUrl = profile?.avatarUrl.orEmpty(),
                                            updateActiveIfMatched = !clearCookies,
                                        )
                                    }
                                    onSignedIn()
                                }
                            }
                        }
                    }
                }
                webChromeClient = WebChromeClient()
                loadUrl("https://accounts.google.com/ServiceLogin?continue=https%3A%2F%2Fwww.youtube.com%2F")
            }
        }, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun OwnAccountScreen(activity: MainActivity, codec: CodecChoice, audioCodec: AudioCodecChoice = AudioCodecChoice.MP4A, quality: QualityChoice, onPlayer: (ExoPlayer) -> Unit, openVideo: (String, List<FeedItem>, Int) -> Unit, onBack: () -> Unit) {
    var channelUrl by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.ownChannelUrl() } }
            .onSuccess { channelUrl = it }
            .onFailure { if (it !is kotlinx.coroutines.CancellationException) error = it.message }
    }
    channelUrl?.let { ChannelScreen(activity, it, codec, audioCodec, quality, onPlayer, openVideo, onBack); return }
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } }
        if (error == null) LinearProgressIndicator(Modifier.fillMaxWidth()) else Text(error.orEmpty(), Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error)
    }
}

@Composable
private fun AccountScreen(activity: MainActivity, theme: ThemeMode, color: AppColor, codec: CodecChoice, audioCodec: AudioCodecChoice, quality: QualityChoice, videoDecoderMode: DecoderMode, audioDecoderMode: DecoderMode, vodTransport: VodTransport, onTheme: (ThemeMode) -> Unit, onColor: (AppColor) -> Unit, onCodec: (CodecChoice) -> Unit, onAudioCodec: (AudioCodecChoice) -> Unit, onQuality: (QualityChoice) -> Unit, onVideoDecoderMode: (DecoderMode) -> Unit, onAudioDecoderMode: (DecoderMode) -> Unit, onVodTransport: (VodTransport) -> Unit, onPlayer: (ExoPlayer) -> Unit, onPlayerMode: (Boolean) -> Unit, openVideo: (String, List<FeedItem>, Int) -> Unit, onAuth: (Boolean) -> Unit) {
    var destination by remember { mutableStateOf("account") }
    var signedIn by remember { mutableStateOf(YouTubeRepository.signedIn()) }
    var loginClearCookies by remember { mutableStateOf(true) }
    var savedAccounts by remember { mutableStateOf(GoogleAccountStore.accounts()) }
    var activeAccountId by remember { mutableStateOf(GoogleAccountStore.activeAccountId()) }
    var showAccountsPopup by remember { mutableStateOf(false) }
    LaunchedEffect(signedIn, activeAccountId) {
        val currentAcc = GoogleAccountStore.activeAccount()
        if (signedIn && (currentAcc == null || currentAcc.email.isBlank() || currentAcc.name == "Account" || currentAcc.name.startsWith("{") || currentAcc.handle.startsWith("{"))) {
            withContext(Dispatchers.IO) {
                val profile = YouTubeRepository.currentAccountProfile()
                if (profile != null || currentAcc == null) {
                    GoogleAccountStore.saveSignedInAccount(
                        name = profile?.name ?: currentAcc?.name ?: "Account",
                        handle = profile?.handle ?: currentAcc?.handle.orEmpty(),
                        email = profile?.email ?: currentAcc?.email.orEmpty(),
                        avatarUrl = profile?.avatarUrl ?: currentAcc?.avatarUrl.orEmpty(),
                        updateActiveIfMatched = currentAcc != null,
                    )
                }
            }
        }
        savedAccounts = GoogleAccountStore.accounts()
        activeAccountId = GoogleAccountStore.activeAccountId()
    }
    if (destination == "login") {
        LoginScreen(clearCookies = loginClearCookies, onBack = { destination = "account" }) {
            signedIn = true
            savedAccounts = GoogleAccountStore.accounts()
            activeAccountId = GoogleAccountStore.activeAccountId()
            onAuth(true)
            destination = "account"
        }
        return
    }
    if (destination == "your_account") { OwnAccountScreen(activity, codec, audioCodec, quality, onPlayer, openVideo) { destination = "account" }; return }
    if (destination == "history") { NativeFeedScreen(activity, "History", Icons.Default.History, codec, audioCodec, quality, onPlayer, onPlayerMode, openVideo, onBack = { destination = "account" }, allowRemoveFromHistory = true) { YouTubeRepository.history() }; return }
    if (destination == "notifications") {
        var notifPost by remember { mutableStateOf<Triple<CommunityPost, String, String>?>(null) }
        var notifChannel by remember { mutableStateOf<String?>(null) }
        if (notifChannel != null) {
            ChannelScreen(activity, notifChannel!!, codec, audioCodec, quality, onPlayer, openVideo) { notifChannel = null }
            return
        }
        notifPost?.let { (post, author, avatar) ->
            CommunityPostScreen(post, author, avatar, isOwnPost = post.isOwn, onOpenVideo = { openVideo(it.url, emptyList(), -1) }) { notifPost = null }
            return
        }
        NotificationsScreen(
            onOpenVideo = { openVideo(it, emptyList(), -1) },
            onOpenChannel = { notifChannel = it },
            onOpenPost = { post, author, avatar -> notifPost = Triple(post, author, avatar) },
            onBack = { destination = "account" },
        )
        return
    }
    if (destination == "playlists") { NativeFeedScreen(activity, "Playlists", Icons.Default.PlaylistPlay, codec, audioCodec, quality, onPlayer, onPlayerMode, openVideo, onBack = { destination = "account" }, allowCreatePlaylist = true) { YouTubeRepository.library() }; return }
    if (destination == "manage_accounts") {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { destination = "account" }) { Icon(Icons.Default.ArrowBack, "Back to Account") }
                    Text("Manage Accounts", style = MaterialTheme.typography.headlineMedium)
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { loginClearCookies = true; destination = "login" }) { Text("Sign in") }
                    if (signedIn) {
                        OutlinedButton(onClick = { loginClearCookies = true; destination = "login" }) { Text("Refresh sign-in") }
                        TextButton(onClick = {
                            GoogleAccountStore.signOutCurrent()
                            signedIn = false
                            savedAccounts = GoogleAccountStore.accounts()
                            activeAccountId = GoogleAccountStore.activeAccountId()
                            onAuth(false)
                        }) { Text("Sign out") }
                    }
                }
            }
            if (savedAccounts.isEmpty()) {
                item { Text("No saved accounts yet. Tap Sign in to add an account.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            } else {
                items(savedAccounts, key = { it.id }) { acc ->
                    val isActive = acc.id == activeAccountId && signedIn
                    ElevatedCard(Modifier.fillMaxWidth().clickable {
                        if (!isActive && GoogleAccountStore.switchTo(acc.id)) {
                            signedIn = YouTubeRepository.signedIn()
                            savedAccounts = GoogleAccountStore.accounts()
                            activeAccountId = GoogleAccountStore.activeAccountId()
                            onAuth(signedIn)
                        }
                    }) {
                        ListItem(
                            headlineContent = { Text(acc.name) },
                            supportingContent = {
                                Text(listOfNotNull(
                                    acc.email.takeIf(String::isNotBlank),
                                    acc.handle.takeIf(String::isNotBlank),
                                    if (isActive) "Active" else "Tap to switch",
                                ).joinToString(" • "))
                            },
                            leadingContent = {
                                if (acc.avatarUrl.isNotBlank()) AsyncImage(acc.avatarUrl, acc.name, Modifier.size(40.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                                else Icon(Icons.Default.AccountCircle, null, Modifier.size(40.dp))
                            },
                            trailingContent = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isActive) Icon(Icons.Default.Check, "Active", tint = MaterialTheme.colorScheme.primary)
                                    IconButton(onClick = {
                                        val wasActive = acc.id == activeAccountId
                                        GoogleAccountStore.removeAccount(acc.id)
                                        savedAccounts = GoogleAccountStore.accounts()
                                        activeAccountId = GoogleAccountStore.activeAccountId()
                                        if (wasActive) { signedIn = YouTubeRepository.signedIn(); onAuth(signedIn) }
                                    }) { Icon(Icons.Default.Delete, "Remove account") }
                                }
                            },
                        )
                    }
                }
            }
        }
        return
    }
    if (destination == "account") {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item { Text("Account", style = MaterialTheme.typography.headlineMedium) }
            item {
                val activeAcc = savedAccounts.firstOrNull { it.id == activeAccountId }
                ElevatedCard(Modifier.fillMaxWidth().clickable { showAccountsPopup = true }, shape = RoundedCornerShape(28.dp)) {
                    Column(Modifier.padding(22.dp)) {
                        if (activeAcc != null && activeAcc.avatarUrl.isNotBlank()) AsyncImage(activeAcc.avatarUrl, activeAcc.name, Modifier.size(54.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                        else Icon(Icons.Default.AccountCircle, null, Modifier.size(54.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(12.dp))
                        Text(if (signedIn) (activeAcc?.name ?: "Signed in") else "Make MaterialYT yours", style = MaterialTheme.typography.titleLarge)
                        val identityParts = listOfNotNull(activeAcc?.email?.takeIf(String::isNotBlank), activeAcc?.handle?.takeIf(String::isNotBlank))
                        Text(when {
                            signedIn && identityParts.isNotEmpty() -> "${identityParts.joinToString(" • ")} • Your session powers native Home, History, YT Music, playback and comments."
                            signedIn -> "Your session powers native Home, History, YT Music, playback and comments."
                            else -> "Sign in once. Only the Google login screen uses the web; your content stays in MaterialYT's native UI."
                        })
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { showAccountsPopup = true }) { Text(if (savedAccounts.size > 1) "Switch account (${savedAccounts.size})" else "Accounts") }
                            OutlinedButton(onClick = { destination = "manage_accounts" }) { Text("Manage Accounts") }
                        }
                    }
                }
            }
            if (signedIn) item { ListItem(headlineContent = { Text("Your Account") }, supportingContent = { Text("Open your channel") }, leadingContent = { Icon(Icons.Default.AccountCircle, null) }, trailingContent = { Icon(Icons.Default.ChevronRight, null) }, modifier = Modifier.clickable { destination = "your_account" }) }
            if (signedIn) item { ListItem(headlineContent = { Text("History") }, leadingContent = { Icon(Icons.Default.History, null) }, trailingContent = { Icon(Icons.Default.ChevronRight, null) }, modifier = Modifier.clickable { destination = "history" }) }
            if (signedIn) item { ListItem(headlineContent = { Text("Playlists") }, leadingContent = { Icon(Icons.Default.PlaylistPlay, null) }, trailingContent = { Icon(Icons.Default.ChevronRight, null) }, modifier = Modifier.clickable { destination = "playlists" }) }
            item { ListItem(headlineContent = { Text("Manage Accounts") }, supportingContent = { Text("${savedAccounts.size} saved account(s)") }, leadingContent = { Icon(Icons.Default.AccountCircle, null) }, trailingContent = { Icon(Icons.Default.ChevronRight, null) }, modifier = Modifier.clickable { destination = "manage_accounts" }) }
            item { ListItem(headlineContent = { Text("Settings") }, supportingContent = { Text("Appearance, codec and backend protocol") }, leadingContent = { Icon(Icons.Default.Settings, null) }, trailingContent = { Icon(Icons.Default.ChevronRight, null) }, modifier = Modifier.clickable { destination = "settings" }) }
        }
        if (showAccountsPopup) {
            AlertDialog(
                onDismissRequest = { showAccountsPopup = false },
                title = { Text("Accounts") },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (savedAccounts.isEmpty()) {
                            Text("No accounts signed in yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            savedAccounts.forEach { acc ->
                                val isActive = acc.id == activeAccountId && signedIn
                                ListItem(
                                    headlineContent = { Text(acc.name) },
                                    supportingContent = {
                                        Text(listOfNotNull(
                                            acc.email.takeIf(String::isNotBlank),
                                            acc.handle.takeIf(String::isNotBlank),
                                            if (isActive) "Active" else "Tap to switch",
                                        ).joinToString(" • "))
                                    },
                                    leadingContent = {
                                        if (acc.avatarUrl.isNotBlank()) AsyncImage(acc.avatarUrl, acc.name, Modifier.size(36.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                                        else Icon(Icons.Default.AccountCircle, null, Modifier.size(36.dp))
                                    },
                                    trailingContent = { if (isActive) Icon(Icons.Default.Check, "Active", tint = MaterialTheme.colorScheme.primary) },
                                    modifier = Modifier.clickable {
                                        showAccountsPopup = false
                                        if (!isActive && GoogleAccountStore.switchTo(acc.id)) {
                                            signedIn = YouTubeRepository.signedIn()
                                            savedAccounts = GoogleAccountStore.accounts()
                                            activeAccountId = GoogleAccountStore.activeAccountId()
                                            onAuth(signedIn)
                                        }
                                    },
                                )
                            }
                        }
                        HorizontalDivider()
                        ListItem(headlineContent = { Text("Sign in") }, supportingContent = { Text("Add or sign into an account") }, leadingContent = { Icon(Icons.Default.Add, null) }, modifier = Modifier.clickable { showAccountsPopup = false; loginClearCookies = true; destination = "login" })
                        if (signedIn) ListItem(headlineContent = { Text("Refresh sign-in") }, leadingContent = { Icon(Icons.Default.Refresh, null) }, modifier = Modifier.clickable { showAccountsPopup = false; loginClearCookies = true; destination = "login" })
                        ListItem(headlineContent = { Text("Manage Accounts") }, leadingContent = { Icon(Icons.Default.Settings, null) }, modifier = Modifier.clickable { showAccountsPopup = false; destination = "manage_accounts" })
                        if (signedIn) ListItem(headlineContent = { Text("Sign out") }, leadingContent = { Icon(Icons.Default.ExitToApp, null) }, modifier = Modifier.clickable {
                            showAccountsPopup = false
                            GoogleAccountStore.signOutCurrent()
                            signedIn = false
                            savedAccounts = GoogleAccountStore.accounts()
                            activeAccountId = GoogleAccountStore.activeAccountId()
                            onAuth(false)
                        })
                    }
                },
                confirmButton = { TextButton(onClick = { showAccountsPopup = false }) { Text("Close") } },
            )
        }
        return
    }
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Row(verticalAlignment = Alignment.CenterVertically) { IconButton(onClick = { destination = "account" }) { Icon(Icons.Default.ArrowBack, "Back to Account") }; Text("Settings", style = MaterialTheme.typography.headlineMedium) } }
        item {
            val prefs = activity.getSharedPreferences("settings", 0)
            var backgroundPlay by remember { mutableStateOf(prefs.getBoolean("background_play", false)) }
            Row(Modifier.fillMaxWidth().clickable {
                backgroundPlay = !backgroundPlay
                prefs.edit().putBoolean("background_play", backgroundPlay).apply()
            }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Continue Playing while not in PiP or app in foreground", style = MaterialTheme.typography.titleMedium)
                    Text("Keep audio playing when app is minimized", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = backgroundPlay, onCheckedChange = {
                    backgroundPlay = it
                    prefs.edit().putBoolean("background_play", it).apply()
                })
            }
        }
        item { ChoiceSection("Theme", ThemeMode.entries, theme, { it.name.lowercase().replaceFirstChar(Char::uppercase) }, onTheme) }
        item { ChoiceSection("Material color", AppColor.entries, color, { it.title }, onColor) }
        item { ChoiceSection("Preferred video codec", CodecChoice.entries, codec, { it.label }, onCodec) }
        item { ChoiceSection("Preferred audio codec", AudioCodecChoice.entries, audioCodec, { it.label }, onAudioCodec) }
        item { ChoiceSection("Default video quality", QualityChoice.entries, quality, { it.label }, onQuality) }
        item {
            val prefs = activity.getSharedPreferences("settings", 0)
            val prioritizeQuality = PlaybackPreferences.prioritizeQualityOverCodec
            Row(Modifier.fillMaxWidth().clickable {
                val updated = !prioritizeQuality
                PlaybackPreferences.prioritizeQualityOverCodec = updated
                prefs.edit().putBoolean("prioritize_quality_over_codec", updated).apply()
            }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Prioritize video quality over preferred codec", style = MaterialTheme.typography.titleMedium)
                    Text("Select a higher-quality variant in another codec when the preferred codec only has lower quality", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = prioritizeQuality, onCheckedChange = {
                    PlaybackPreferences.prioritizeQualityOverCodec = it
                    prefs.edit().putBoolean("prioritize_quality_over_codec", it).apply()
                })
            }
        }
        item {
            val prefs = activity.getSharedPreferences("settings", 0)
            val showBackoffBuffering = PlaybackPreferences.showSabrBackoffDuringBuffering
            Row(Modifier.fillMaxWidth().clickable {
                val updated = !showBackoffBuffering
                PlaybackPreferences.showSabrBackoffDuringBuffering = updated
                prefs.edit().putBoolean("show_sabr_backoff_during_buffering", updated).apply()
            }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Show SABR backoff while buffering", style = MaterialTheme.typography.titleMedium)
                    Text("Display the SABR backoff countdown whenever playback is buffering, not only during initial video startup", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = showBackoffBuffering, onCheckedChange = {
                    PlaybackPreferences.showSabrBackoffDuringBuffering = it
                    prefs.edit().putBoolean("show_sabr_backoff_during_buffering", it).apply()
                })
            }
        }
        item {
            val separateLive = PlaybackPreferences.separateLiveTransport
            val separateMusic = PlaybackPreferences.separateMusicTransport
            val mainTransportTitle = when {
                !separateLive && !separateMusic -> "Stream transport"
                separateMusic && !separateLive -> "VOD & Live transport"
                separateLive && !separateMusic -> "YT Music & VOD transport"
                else -> "VOD transport"
            }
            ChoiceSection(mainTransportTitle, VodTransport.entries, vodTransport, { it.label }, onVodTransport)
        }
        item { Text("SABR uses the WEB player session and is recommended. HLS uses VISIONOS (cannot play Made for Kids videos); DASH uses VISIONOS for VOD and ANDROID_VR for live streams, and both may return LOGIN_REQUIRED in some situations.", style = MaterialTheme.typography.bodySmall) }
        item {
            val prefs = activity.getSharedPreferences("settings", 0)
            val separateLive = PlaybackPreferences.separateLiveTransport
            Row(Modifier.fillMaxWidth().clickable {
                val updated = !separateLive
                PlaybackPreferences.separateLiveTransport = updated
                prefs.edit().putBoolean("separate_live_transport", updated).apply()
            }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Separate Live transport", style = MaterialTheme.typography.titleMedium)
                    Text("Use a different transport for live streams instead of the main transport", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = separateLive, onCheckedChange = {
                    PlaybackPreferences.separateLiveTransport = it
                    prefs.edit().putBoolean("separate_live_transport", it).apply()
                })
            }
        }
        if (PlaybackPreferences.separateLiveTransport) {
            item {
                val prefs = activity.getSharedPreferences("settings", 0)
                ChoiceSection("Live transport", VodTransport.entries, PlaybackPreferences.liveTransport, { it.label }) { selected ->
                    PlaybackPreferences.liveTransport = selected
                    prefs.edit().putString("live_transport", selected.name).apply()
                }
            }
            item { Text("SABR uses the WEB player session and is recommended. HLS uses VISIONOS and DASH uses ANDROID_VR for live streams, and both may return LOGIN_REQUIRED in some situations.", style = MaterialTheme.typography.bodySmall) }
        }
        item {
            val prefs = activity.getSharedPreferences("settings", 0)
            val separateMusic = PlaybackPreferences.separateMusicTransport
            Row(Modifier.fillMaxWidth().clickable {
                val updated = !separateMusic
                PlaybackPreferences.separateMusicTransport = updated
                prefs.edit().putBoolean("separate_music_transport", updated).apply()
            }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Separate YT Music transport", style = MaterialTheme.typography.titleMedium)
                    Text("Use a different transport for YT Music instead of the main transport", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = separateMusic, onCheckedChange = {
                    PlaybackPreferences.separateMusicTransport = it
                    prefs.edit().putBoolean("separate_music_transport", it).apply()
                })
            }
        }
        if (PlaybackPreferences.separateMusicTransport) {
            item {
                val prefs = activity.getSharedPreferences("settings", 0)
                ChoiceSection("YT Music transport", VodTransport.entries, PlaybackPreferences.musicVodTransport, { it.label }) { selected ->
                    PlaybackPreferences.musicVodTransport = selected
                    prefs.edit().putString("music_vod_transport", selected.name).apply()
                }
            }
        }
        item { ChoiceSection("Video decoder", DecoderMode.entries, videoDecoderMode, { it.label }, onVideoDecoderMode) }
        item { ChoiceSection("Audio decoder", DecoderMode.entries, audioDecoderMode, { it.label }, onAudioDecoderMode) }
        item { ChoiceSection("Backend HTTP", HttpBackend.Mode.entries, HttpBackend.mode, { it.label }, { HttpBackend.setMode(it) }) }
        item { Text("HTTP/2 is preferred and automatically falls back to HTTP/1.1 when a server does not negotiate it. Select HTTP/1.1 to disable HTTP/2 for backend and media requests.", style = MaterialTheme.typography.bodySmall) }
        item {
            OutlinedButton(
                onClick = {
                    val message = runCatching { "Logs saved to ${AppLog.exportToDownloads(activity)}" }
                        .getOrElse { it.message ?: "Failed to export logs" }
                    android.widget.Toast.makeText(activity, message, android.widget.Toast.LENGTH_LONG).show()
                },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Export logs to Downloads")
            }
        }
    }
}

@Composable
private fun <T> ChoiceSection(title: String, values: Iterable<T>, selected: T, label: (T) -> String, select: (T) -> Unit) {
    Column { Text(title, style = MaterialTheme.typography.titleMedium); Spacer(Modifier.height(6.dp)); LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) { items(values.toList()) { value -> FilterChip(selected == value, { select(value) }, { Text(label(value), maxLines = 1) }) } } }
}

@Composable
private fun rememberScrollDirection(listState: LazyListState): State<Boolean> {
    val isScrollingUp = remember { mutableStateOf(true) }
    var previousIndex by remember { mutableIntStateOf(listState.firstVisibleItemIndex) }
    var previousOffset by remember { mutableIntStateOf(listState.firstVisibleItemScrollOffset) }

    LaunchedEffect(listState) {
        snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
            .collect { (currentIndex, currentOffset) ->
                if (currentIndex == 0 && currentOffset <= 20) {
                    isScrollingUp.value = true
                } else if (currentIndex < previousIndex) {
                    isScrollingUp.value = true
                } else if (currentIndex > previousIndex) {
                    isScrollingUp.value = false
                } else {
                    val delta = currentOffset - previousOffset
                    if (delta < -15) {
                        isScrollingUp.value = true
                    } else if (delta > 15) {
                        isScrollingUp.value = false
                    }
                }
                previousIndex = currentIndex
                previousOffset = currentOffset
            }
    }
    return isScrollingUp
}

@Composable
private fun CommentComposer(
    params: String?,
    busy: Boolean,
    placeholder: String = "Add a comment",
    actionLabel: String = "Post",
    prefill: String = "",
    prefillKey: Int = 0,
    focusRequester: FocusRequester? = null,
    onKeyboardDismissed: (() -> Unit)? = null,
    onPosted: (VideoComment) -> Unit = {},
    onSubmit: suspend (String, String) -> VideoComment,
) {
    var value by remember(params, prefillKey) { mutableStateOf(prefill) }
    var sending by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val density = androidx.compose.ui.platform.LocalDensity.current
    val imeBottom = androidx.compose.foundation.layout.WindowInsets.ime.getBottom(density)
    var sawKeyboard by remember(prefillKey) { mutableStateOf(false) }
    LaunchedEffect(imeBottom) {
        if (imeBottom > 0) sawKeyboard = true
        else if (sawKeyboard && onKeyboardDismissed != null) onKeyboardDismissed()
    }
    if (!YouTubeRepository.signedIn()) return
    MentionSuggestionsBar(value, onTextChange = { value = it; status = null }, Modifier.padding(horizontal = 16.dp))
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = value,
            onValueChange = { value = it; status = null },
            modifier = Modifier.weight(1f).let { if (focusRequester != null) it.focusRequester(focusRequester) else it },
            placeholder = { Text(if (params == null) "Replying is unavailable" else placeholder) },
            enabled = params != null && !sending,
            maxLines = 4,
        )
        Spacer(Modifier.width(8.dp))
        Button(enabled = params != null && value.isNotBlank() && !sending && !busy, onClick = {
            val command = params ?: return@Button
            val submitted = value.trim()
            sending = true
            scope.launch {
                runCatching { onSubmit(command, submitted) }
                    .onSuccess { posted -> value = ""; status = null; onPosted(posted) }
                    .onFailure { status = it.message ?: "Could not post" }
                sending = false
            }
        }) { if (sending) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text(actionLabel) }
    }
    status?.let { Text(it, Modifier.padding(horizontal = 16.dp, vertical = 2.dp), style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error) }
}

@Composable
private fun CommentPaginationFooter(loading: Boolean, continuation: String?, error: String?, loadMore: () -> Unit) {
    if (continuation != null && error == null && !loading) LaunchedEffect(continuation) { loadMore() }
    Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
        when {
            loading -> CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 3.dp)
            error != null && continuation != null -> TextButton(onClick = loadMore) { Text("Retry loading comments") }
            error != null -> Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VideoCommentsSheet(videoId: String, onDismiss: () -> Unit) {
    var comments by remember(videoId) { mutableStateOf<List<VideoComment>>(emptyList()) }
    var continuation by remember(videoId) { mutableStateOf<String?>(null) }
    var createParams by remember(videoId) { mutableStateOf<String?>(null) }
    var loading by remember(videoId) { mutableStateOf(false) }
    var error by remember(videoId) { mutableStateOf<String?>(null) }
    var refresh by remember(videoId) { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()

    fun loadMore() {
        val token = continuation ?: return
        if (loading) return
        loading = true
        error = null
        continuation = null
        scope.launch {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.videoCommentsPage(token) } }
                .onSuccess { page -> comments = (comments + page.items).distinctBy { it.id }; continuation = page.continuation }
                .onFailure { failure -> continuation = token; error = failure.message ?: "Could not load more comments" }
            loading = false
        }
    }

    LaunchedEffect(videoId, refresh) {
        loading = true
        error = null
        if (refresh > 0) delay(350)
        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.videoComments(videoId) } }
            .onSuccess { page -> comments = page.items; continuation = page.continuation; createParams = page.createCommentParams }
            .onFailure { error = it.message ?: "Could not load comments" }
        loading = false
    }

    val outerOpenChannel = LocalOpenChannel.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalOpenChannel provides outerOpenChannel?.let { open ->
            { chUrl -> onDismiss(); open(chUrl) }
        }) {
        val sheetListState = rememberLazyListState()
        val isSheetScrollingUp by rememberScrollDirection(sheetListState)
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Close comments") }
            Text("Comments", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            IconButton(onClick = { refresh++ }, enabled = !loading) { Icon(Icons.Default.Refresh, "Refresh comments") }
        }
        AnimatedVisibility(
            visible = isSheetScrollingUp,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            CommentComposer(createParams, loading, onPosted = { posted ->
                if (posted.id.startsWith("local-")) refresh++
                else comments = (listOf(posted) + comments).distinctBy { it.id }
            }) { params, text ->
                withContext(Dispatchers.IO) { YouTubeRepository.postCommentWithParams(params, text) }
            }
        }
        LazyColumn(state = sheetListState, modifier = Modifier.fillMaxWidth().weight(1f)) {
            items(comments, key = { it.id }) { comment -> VideoCommentNode(videoId, comment) { changed ->
                comments = if (changed == null) comments.filterNot { it.id == comment.id }
                else comments.map { if (it.id == comment.id) changed else it }
            } }
            item { CommentPaginationFooter(loading, continuation, error, ::loadMore) }
        }
        }
    }
}

@Composable
private fun CommentsViewContent(
    videoId: String,
    comments: List<VideoComment>,
    commentsLoading: Boolean,
    commentsContinuation: String?,
    commentsError: String?,
    createCommentParams: String?,
    commentsRefresh: () -> Unit,
    onCommentPosted: (VideoComment) -> Unit,
    onCommentsChanged: (List<VideoComment>) -> Unit,
    onLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val commentsListState = rememberLazyListState()
    val isScrollingUp by rememberScrollDirection(commentsListState)
    Column(modifier = modifier) {
        AnimatedVisibility(
            visible = isScrollingUp,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            CommentComposer(createCommentParams, commentsLoading, onPosted = onCommentPosted) { params, text ->
                withContext(Dispatchers.IO) { YouTubeRepository.postCommentWithParams(params, text) }
            }
        }
        LazyColumn(state = commentsListState, modifier = Modifier.fillMaxSize()) {
            items(comments, key = { it.id }) { comment ->
                VideoCommentNode(videoId, comment) { changed ->
                    val updated = if (changed == null) comments.filterNot { it.id == comment.id }
                    else comments.map { if (it.id == comment.id) changed else it }
                    onCommentsChanged(updated)
                }
            }
            item {
                CommentPaginationFooter(commentsLoading, commentsContinuation, commentsError, onLoadMore)
            }
        }
    }
}

@Composable
private fun LiveAndCommentsPanel(
    videoId: String,
    isLiveVideo: Boolean,
    initialPage: Int,
    comments: List<VideoComment>,
    commentsLoading: Boolean,
    commentsContinuation: String?,
    commentsError: String?,
    createCommentParams: String?,
    commentsRefresh: () -> Unit,
    onCommentPosted: (VideoComment) -> Unit,
    onCommentsChanged: (List<VideoComment>) -> Unit,
    onLoadMore: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    if (isLiveVideo) {
        val pagerState = rememberPagerState(initialPage = initialPage.coerceIn(0, 1)) { 2 }
        Column(modifier = modifier) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) { Icon(Icons.Default.Close, "Close") }
                TabRow(
                    selectedTabIndex = pagerState.currentPage,
                    modifier = Modifier.weight(1f),
                    containerColor = ComposeColor.Transparent,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    Tab(
                        selected = pagerState.currentPage == 0,
                        onClick = { scope.launch { pagerState.animateScrollToPage(0) } },
                        text = { Text("Live chat") }
                    )
                    Tab(
                        selected = pagerState.currentPage == 1,
                        onClick = { scope.launch { pagerState.animateScrollToPage(1) } },
                        text = { Text("Comments") }
                    )
                }
                if (pagerState.currentPage == 1) {
                    IconButton(onClick = commentsRefresh, enabled = !commentsLoading) {
                        Icon(Icons.Default.Refresh, "Refresh comments")
                    }
                } else {
                    Spacer(Modifier.width(48.dp))
                }
            }
            HorizontalDivider()
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth()
            ) { page ->
                if (page == 0) {
                    LiveChatPanel(videoId, Modifier.fillMaxSize(), showHeader = false, onClose = onClose)
                } else {
                    CommentsViewContent(
                        videoId = videoId,
                        comments = comments,
                        commentsLoading = commentsLoading,
                        commentsContinuation = commentsContinuation,
                        commentsError = commentsError,
                        createCommentParams = createCommentParams,
                        commentsRefresh = commentsRefresh,
                        onCommentPosted = onCommentPosted,
                        onCommentsChanged = onCommentsChanged,
                        onLoadMore = onLoadMore,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    } else {
        Column(modifier = modifier) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Comments", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                IconButton(onClick = commentsRefresh, enabled = !commentsLoading) {
                    Icon(Icons.Default.Refresh, "Refresh comments")
                }
                IconButton(onClick = onClose) { Icon(Icons.Default.Close, "Close comments") }
            }
            HorizontalDivider()
            CommentsViewContent(
                videoId = videoId,
                comments = comments,
                commentsLoading = commentsLoading,
                commentsContinuation = commentsContinuation,
                commentsError = commentsError,
                createCommentParams = createCommentParams,
                commentsRefresh = commentsRefresh,
                onCommentPosted = onCommentPosted,
                onCommentsChanged = onCommentsChanged,
                onLoadMore = onLoadMore,
                modifier = Modifier.weight(1f).fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun LiveOrCommentsPreviewCard(
    isLiveVideo: Boolean,
    comments: List<VideoComment>,
    commentsLoading: Boolean,
    onOpen: (initialPage: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (isLiveVideo) {
        val cardPagerState = rememberPagerState { 2 }
        Surface(
            modifier = modifier.fillMaxWidth().padding(12.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Column(Modifier.padding(14.dp)) {
                HorizontalPager(state = cardPagerState, modifier = Modifier.fillMaxWidth()) { page ->
                    if (page == 0) {
                        Column(Modifier.fillMaxWidth().clickable { onOpen(0) }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Live Chat", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                Text("Swipe for comments ›", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text("Tap to open live chat", Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        Column(Modifier.fillMaxWidth().clickable { onOpen(1) }) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Comments", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                Text("‹ Swipe for chat", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            comments.firstOrNull()?.let { comment ->
                                Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (comment.avatar.isNotBlank()) AsyncImage(comment.avatar, null, Modifier.size(34.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                                    else Surface(Modifier.size(34.dp), CircleShape, color = MaterialTheme.colorScheme.primaryContainer) { Icon(Icons.Default.Person, null, Modifier.padding(7.dp)) }
                                    Column(Modifier.padding(start = 10.dp).weight(1f)) {
                                        Text(comment.author, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(comment.text, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            } ?: Text(if (commentsLoading) "Loading comments…" else "View comments", Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    } else {
        Surface(
            modifier = modifier.fillMaxWidth().padding(12.dp).clickable { onOpen(1) },
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
        ) {
            Column(Modifier.padding(14.dp)) {
                Text("Comments", style = MaterialTheme.typography.titleMedium)
                comments.firstOrNull()?.let { comment ->
                    Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (comment.avatar.isNotBlank()) AsyncImage(comment.avatar, null, Modifier.size(34.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                        else Surface(Modifier.size(34.dp), CircleShape, color = MaterialTheme.colorScheme.primaryContainer) { Icon(Icons.Default.Person, null, Modifier.padding(7.dp)) }
                        Column(Modifier.padding(start = 10.dp).weight(1f)) {
                            Text(comment.author, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(comment.text, maxLines = 2, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                } ?: Text(if (commentsLoading) "Loading comments…" else "View comments", Modifier.padding(top = 8.dp), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun LiveChatPanel(
    videoId: String,
    modifier: Modifier = Modifier,
    showHeader: Boolean = true,
    onClose: () -> Unit,
) {
    var messages by remember(videoId) { mutableStateOf<List<LiveChatMessage>>(emptyList()) }
    var continuationToken by remember(videoId) { mutableStateOf<String?>(null) }
    var access by remember(videoId) { mutableStateOf<LiveChatAccess?>(null) }
    var loading by remember(videoId) { mutableStateOf(true) }
    var error by remember(videoId) { mutableStateOf<String?>(null) }
    var messageText by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    LaunchedEffect(videoId) {
        loading = true
        error = null
        val bootstrap = withContext(Dispatchers.IO) {
            val token = YouTubeRepository.liveChatContinuation(videoId)
            token to YouTubeRepository.liveChatAccess(videoId)
        }
        continuationToken = bootstrap.first
        loading = false
        if (continuationToken == null) {
            access = bootstrap.second
            error = bootstrap.second.status ?: "Chat is unavailable"
        }
    }

    LaunchedEffect(videoId, continuationToken) {
        var token = continuationToken ?: return@LaunchedEffect
        while (isActive) {
            val page = runCatching {
                withContext(Dispatchers.IO) { YouTubeRepository.liveChatMessages(videoId, token) }
            }.getOrNull()
            if (page != null) {
                access = LiveChatAccess(page.participationStatus, page.canSend)
                if (page.messages.isNotEmpty()) {
                    messages = (messages + page.messages).distinctBy { it.id }
                        .sortedBy { it.timestampUsec }.takeLast(250)
                }
                token = page.nextContinuation ?: token
                delay(page.pollIntervalMs)
            } else {
                delay(4000L)
            }
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    Column(modifier = modifier) {
        if (showHeader) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Live Chat", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                IconButton(onClick = onClose) { Icon(Icons.Default.Close, "Close live chat") }
            }
            HorizontalDivider()
        }

        if (loading) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(Modifier.size(32.dp))
            }
        } else if (error != null && messages.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f).padding(24.dp), contentAlignment = Alignment.Center) {
                Text(error.orEmpty(), color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxWidth().weight(1f),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    LiveChatMessageRow(msg)
                }
            }
        }

        HorizontalDivider()
        if (access == null) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(10.dp))
                Text("Checking chat access…", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
        } else if (access?.canSend == true) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = { Text("Chat…", style = MaterialTheme.typography.bodyMedium) },
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                    shape = RoundedCornerShape(24.dp),
                    enabled = !sending,
                )
                IconButton(
                    onClick = {
                        val text = messageText.trim()
                        if (text.isNotBlank()) {
                            sending = true
                            scope.launch {
                                val success = withContext(Dispatchers.IO) {
                                    YouTubeRepository.sendLiveChatMessage(videoId, text)
                                }
                                if (success) messageText = ""
                                sending = false
                            }
                        }
                    },
                    enabled = !sending && messageText.isNotBlank()
                ) {
                    if (sending) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    else Icon(Icons.Default.Send, "Send message")
                }
            }
        } else {
            Text(
                access?.status ?: "Chat is unavailable",
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 14.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun LiveChatMessageRow(message: LiveChatMessage) {
    if (message.superChatAmount != null) {
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
        ) {
            Column(Modifier.padding(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (message.authorAvatar.isNotBlank()) {
                        AsyncImage(message.authorAvatar, null, Modifier.size(24.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                    }
                    Text(message.authorName, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text(message.superChatAmount, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                if (message.message.isNotBlank()) {
                    Text(message.message, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }
    } else {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 2.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (message.authorAvatar.isNotBlank()) {
                AsyncImage(message.authorAvatar, null, Modifier.size(24.dp).clip(CircleShape), contentScale = ContentScale.Crop)
            } else {
                Surface(Modifier.size(24.dp), CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                    Icon(Icons.Default.Person, null, Modifier.padding(4.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        message.authorName,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            message.isOwner -> ComposeColor(0xFFFFD700)
                            message.isModerator -> ComposeColor(0xFF5E97F6)
                            message.isSponsor -> ComposeColor(0xFF0F9D58)
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                    if (message.isModerator) {
                        Text("MOD", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = ComposeColor(0xFF5E97F6), modifier = Modifier.background(ComposeColor(0x225E97F6), RoundedCornerShape(4.dp)).padding(horizontal = 3.dp))
                    }
                    if (message.isOwner) {
                        Text("OWNER", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.ExtraBold, color = ComposeColor(0xFFFFD700), modifier = Modifier.background(ComposeColor(0x22FFD700), RoundedCornerShape(4.dp)).padding(horizontal = 3.dp))
                    }
                }
                Text(message.message, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun CreatorHeartBadge(avatarUrl: String) {
    Box(Modifier.size(22.dp)) {
        if (avatarUrl.isNotBlank()) {
            AsyncImage(model = avatarUrl, contentDescription = "Hearted by creator", modifier = Modifier.size(18.dp).clip(CircleShape).align(Alignment.TopStart), contentScale = ContentScale.Crop)
        } else {
            Icon(Icons.Default.AccountCircle, contentDescription = "Hearted by creator", modifier = Modifier.size(18.dp).align(Alignment.TopStart), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Box(modifier = Modifier.size(12.dp).align(Alignment.BottomEnd).background(MaterialTheme.colorScheme.surface, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(10.dp), tint = ComposeColor(0xFFFF0033))
        }
    }
}

@Composable
private fun MentionSuggestionsBar(
    text: String,
    onTextChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val match = remember(text) { Regex("(?:^|\\s)@([\\p{L}\\p{N}._-]*)$").find(text) }
    val query = match?.groupValues?.getOrNull(1)
    if (query == null) return

    var suggestions by remember { mutableStateOf<List<Pair<MentionSuggestion, Boolean>>>(emptyList()) }
    LaunchedEffect(query) {
        val local = MentionHistoryStore.history(query).map { it to true }
        suggestions = local
        if (YouTubeRepository.signedIn()) {
            delay(120)
            val remote = withContext(Dispatchers.IO) { YouTubeRepository.userMentionSuggestions(query) }
            val seen = local.map { it.first.handle.lowercase() }.toMutableSet()
            val merged = local.toMutableList()
            remote.forEach { item ->
                if (seen.add(item.handle.lowercase())) merged.add(item to false)
            }
            suggestions = merged
        }
    }
    if (suggestions.isEmpty()) return

    Surface(modifier = modifier.fillMaxWidth().padding(vertical = 4.dp), shape = RoundedCornerShape(14.dp), tonalElevation = 4.dp) {
        LazyRow(contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(suggestions, key = { (s, rec) -> "${s.channelId}-${s.handle}-$rec" }) { (item, isRecent) ->
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.clickable {
                        MentionHistoryStore.record(item)
                        val atStart = text.lastIndexOf('@')
                        if (atStart >= 0) onTextChange(text.substring(0, atStart) + "@${item.handle} ")
                    },
                ) {
                    Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (item.avatarUrl.isNotBlank()) AsyncImage(item.avatarUrl, item.displayName, Modifier.size(22.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                        else Icon(Icons.Default.AccountCircle, null, Modifier.size(22.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(item.displayName, style = MaterialTheme.typography.labelMedium, maxLines = 1)
                                if (item.isVerified) Icon(Icons.Default.Verified, null, Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
                            }
                            Text(if (isRecent) "@${item.handle} • Recent" else "@${item.handle}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpandableCommentText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.bodyMedium,
    collapsedMaxLines: Int = 6,
) {
    var expanded by remember(text) { mutableStateOf(false) }
    var hasOverflow by remember(text) { mutableStateOf(false) }
    val openChannel = LocalOpenChannel.current
    val primaryColor = MaterialTheme.colorScheme.primary
    val annotated = remember(text, primaryColor, openChannel) {
        androidx.compose.ui.text.buildAnnotatedString {
            val regex = Regex("(?<![\\p{L}\\p{N}._-])@([\\p{L}\\p{N}._-]+)")
            var cursor = 0
            for (m in regex.findAll(text)) {
                if (m.range.first > cursor) append(text.substring(cursor, m.range.first))
                val handle = m.groupValues[1].trimEnd('.')
                val trailing = m.value.substring(1 + handle.length)
                if (openChannel != null && handle.isNotEmpty()) {
                    pushLink(
                        androidx.compose.ui.text.LinkAnnotation.Clickable(
                            tag = "mention:$handle",
                            styles = androidx.compose.ui.text.TextLinkStyles(
                                style = androidx.compose.ui.text.SpanStyle(color = primaryColor, fontWeight = FontWeight.Medium)
                            ),
                            linkInteractionListener = { openChannel("https://www.youtube.com/@$handle") },
                        )
                    )
                    append("@$handle")
                    pop()
                    if (trailing.isNotEmpty()) append(trailing)
                } else append(m.value)
                cursor = m.range.last + 1
            }
            if (cursor < text.length) append(text.substring(cursor))
        }
    }

    Column(modifier = modifier) {
        Text(
            text = annotated,
            maxLines = if (expanded) Int.MAX_VALUE else collapsedMaxLines,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { textLayoutResult ->
                if (!expanded && textLayoutResult.hasVisualOverflow) {
                    hasOverflow = true
                }
            },
            style = style,
        )
        if (hasOverflow || expanded) {
            Text(
                text = if (expanded) "Show less" else "Read more",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .clickable { expanded = !expanded }
                    .padding(vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun VideoCommentNode(videoId: String, comment: VideoComment, isOwnVideo: Boolean = false, onChanged: (VideoComment?) -> Unit) {
    var showReplies by remember(comment.id) { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (comment.avatar.isNotBlank()) AsyncImage(comment.avatar, null, Modifier.size(36.dp).clip(CircleShape), contentScale = ContentScale.Crop)
            else Surface(Modifier.size(36.dp), CircleShape, color = MaterialTheme.colorScheme.primaryContainer) { Icon(Icons.Default.Person, null, Modifier.padding(8.dp)) }
            Column(Modifier.padding(start = 10.dp).weight(1f)) {
                Text(comment.author, style = MaterialTheme.typography.labelLarge)
                if (comment.published.isNotBlank()) Text(comment.published, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            CommentActions(videoId, comment, isOwnVideo = isOwnVideo, onChanged = onChanged)
        }
        Spacer(Modifier.height(6.dp))
        ExpandableCommentText(comment.text)
        if (comment.likes.isNotBlank() || comment.creatorHeart) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (comment.likes.isNotBlank()) Text("${comment.likes} likes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (comment.creatorHeart) CreatorHeartBadge(comment.creatorHeartAvatar)
            }
        }
        if (comment.replyCount > 0 || comment.repliesContinuation != null || comment.createReplyParams != null) {
            TextButton(onClick = { showReplies = true }) {
                Text(if (comment.replyCount > 0) "View ${comment.replyCount} replies" else "View replies")
            }
        }
    }

    if (showReplies) CommentRepliesSheet(videoId, comment, isOwnVideo = isOwnVideo, onDismiss = { showReplies = false })
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommentRepliesSheet(videoId: String, comment: VideoComment, isOwnVideo: Boolean = false, onDismiss: () -> Unit) {
    var parentComment by remember(comment.id) { mutableStateOf(comment) }
    var replies by remember(comment.id) { mutableStateOf<List<VideoComment>>(emptyList()) }
    var continuation by remember(comment.id) { mutableStateOf(comment.repliesContinuation) }
    var loading by remember(comment.id) { mutableStateOf(false) }
    var error by remember(comment.id) { mutableStateOf<String?>(null) }
    var refresh by remember(comment.id) { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val initialFocus = remember(comment.id) { FocusRequester() }

    fun loadMore() {
        val token = continuation ?: return
        if (loading) return
        loading = true
        error = null
        continuation = null
        scope.launch {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.videoCommentsPage(token) } }
                .onSuccess { page -> replies = (replies + page.items).distinctBy { it.id }; continuation = page.continuation }
                .onFailure { failure -> continuation = token; error = failure.message ?: "Could not load replies" }
            loading = false
        }
    }

    LaunchedEffect(comment.id, refresh) {
        replies = emptyList()
        error = null
        var refreshedParent = parentComment
        if (refresh > 0) {
            delay(500)
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.videoComments(videoId) } }
                .onSuccess { page ->
                    page.items.firstOrNull { it.id == comment.id }?.let { updated ->
                        refreshedParent = updated
                        parentComment = updated
                    }
                }
                .onFailure { error = it.message ?: "Could not refresh replies" }
        }
        continuation = refreshedParent.repliesContinuation
        if (continuation != null) loadMore()
    }
    LaunchedEffect(comment.id) {
        delay(100)
        initialFocus.requestFocus()
    }

    val outerOpenChannel = LocalOpenChannel.current
    ModalBottomSheet(onDismissRequest = onDismiss) {
        CompositionLocalProvider(LocalOpenChannel provides outerOpenChannel?.let { open ->
            { chUrl -> onDismiss(); open(chUrl) }
        }) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDismiss, modifier = Modifier.focusRequester(initialFocus)) { Icon(Icons.Default.ArrowBack, "Back to comments") }
            Text("Replies", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
            IconButton(onClick = { refresh++ }, enabled = !loading) { Icon(Icons.Default.Refresh, "Refresh replies") }
        }
        HorizontalDivider()
        var replyPrefill by remember(parentComment.id) { mutableStateOf("") }
        var replyPrefillKey by remember(parentComment.id) { mutableIntStateOf(0) }
        var showReplyComposer by remember(parentComment.id) { mutableStateOf(false) }
        val replyFocus = remember { FocusRequester() }
        LaunchedEffect(replyPrefillKey) {
            if (showReplyComposer) runCatching { replyFocus.requestFocus() }
        }
        if (showReplyComposer || parentComment.createReplyParams != null) {
            CommentComposer(
                params = parentComment.createReplyParams,
                busy = loading,
                placeholder = if (replyPrefill.isNotBlank()) "Reply to ${replyPrefill.trim()}…" else "Add a reply",
                actionLabel = "Reply",
                prefill = replyPrefill,
                prefillKey = replyPrefillKey,
                focusRequester = if (showReplyComposer) replyFocus else null,
                onKeyboardDismissed = if (showReplyComposer) { { showReplyComposer = false; replyPrefill = ""; replyPrefillKey++ } } else null,
                onPosted = { posted ->
                    showReplyComposer = false; replyPrefill = ""; replyPrefillKey++
                    if (posted.id.startsWith("local-")) refresh++
                    else replies = (listOf(posted) + replies).distinctBy { it.id }
                },
            ) { params, text ->
                withContext(Dispatchers.IO) { YouTubeRepository.postCommentReply(params, text) }
            }
        }
        HorizontalDivider()
        LazyColumn(Modifier.fillMaxWidth().weight(1f)) {
            item(key = "parent_${parentComment.id}") {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    VideoCommentNodeSummary(videoId, parentComment, isOwnVideo = isOwnVideo) { changed ->
                        if (changed != null) parentComment = changed
                    }
                }
                HorizontalDivider()
            }
            items(replies, key = { it.id }) { reply ->
                VideoCommentNodeSummary(
                    videoId = videoId,
                    comment = reply,
                    isOwnVideo = isOwnVideo,
                    onReply = if (parentComment.createReplyParams != null && YouTubeRepository.signedIn()) {
                        { handle ->
                            replyPrefill = "@${handle.trim().removePrefix("@")} "
                            showReplyComposer = true
                            replyPrefillKey++
                        }
                    } else null,
                ) { changed ->
                    replies = if (changed == null) replies.filterNot { it.id == reply.id }
                    else replies.map { if (it.id == reply.id) changed else it }
                }
            }
            item { CommentPaginationFooter(loading, continuation, error, ::loadMore) }
        }
        }
    }
}

@Composable
private fun VideoCommentNodeSummary(videoId: String, comment: VideoComment, isOwnVideo: Boolean = false, onReply: ((String) -> Unit)? = null, onChanged: (VideoComment?) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (comment.avatar.isNotBlank()) AsyncImage(comment.avatar, null, Modifier.size(34.dp).clip(CircleShape), contentScale = ContentScale.Crop)
            else Icon(Icons.Default.Person, null, Modifier.size(34.dp))
            Column(Modifier.padding(start = 10.dp).weight(1f)) {
                Text(comment.author, style = MaterialTheme.typography.labelLarge)
                if (comment.published.isNotBlank()) Text(comment.published, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            CommentActions(videoId, comment, isOwnVideo = isOwnVideo, onChanged = onChanged)
        }
        ExpandableCommentText(comment.text, Modifier.padding(top = 6.dp))
        if (comment.likes.isNotBlank() || comment.creatorHeart || (YouTubeRepository.signedIn() && !comment.id.startsWith("local-"))) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (comment.likes.isNotBlank()) Text("${comment.likes} likes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (comment.creatorHeart) CreatorHeartBadge(comment.creatorHeartAvatar)
                if (onReply != null && !comment.id.startsWith("local-")) {
                    TextButton(
                        onClick = { onReply(comment.author) },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    ) { Text("Reply", style = MaterialTheme.typography.labelMedium) }
                }
            }
        }
    }
}

@Composable
private fun CommentActions(videoId: String, comment: VideoComment, isOwnVideo: Boolean = false, onChanged: (VideoComment?) -> Unit) {
    val canDeleteAsVideoOwner = isOwnVideo && !comment.id.startsWith("local-") && YouTubeRepository.signedIn()
    val canModRemove = !comment.isOwn && !canDeleteAsVideoOwner && !comment.moderateRemoveAction.isNullOrBlank() && !comment.id.startsWith("local-") && YouTubeRepository.signedIn()
    val canHideUser = !comment.isOwn && !comment.hideUserAction.isNullOrBlank() && !comment.id.startsWith("local-") && YouTubeRepository.signedIn()
    val canReport = !comment.isOwn && !comment.reportParams.isNullOrBlank() && YouTubeRepository.signedIn()
    val canToggleHeart = YouTubeRepository.signedIn() && !comment.id.startsWith("local-") &&
        (if (comment.creatorHeart) !comment.unheartAction.isNullOrBlank() else !comment.heartAction.isNullOrBlank())
    if ((!comment.isOwn && !canDeleteAsVideoOwner && !canModRemove && !canHideUser && !canReport && !canToggleHeart) || comment.id.startsWith("local-")) return
    var menu by remember(comment.id) { mutableStateOf(false) }
    var editing by remember(comment.id) { mutableStateOf(false) }
    var confirmingDelete by remember(comment.id) { mutableStateOf(false) }
    var confirmingModRemove by remember(comment.id) { mutableStateOf(false) }
    var confirmingHideUser by remember(comment.id) { mutableStateOf(false) }
    var reporting by remember(comment.id) { mutableStateOf(false) }
    var editText by remember(comment.id, comment.text) { mutableStateOf(comment.text) }
    var working by remember(comment.id) { mutableStateOf(false) }
    var error by remember(comment.id) { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    if (reporting && comment.reportParams != null) {
        ReportContentDialog(comment.reportParams, comment.reportFlowType, comment.id, onDismiss = { reporting = false })
    }

    Box {
        IconButton(onClick = { menu = true }, enabled = !working) { Icon(Icons.Default.MoreVert, "Comment actions") }
        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
            if (canToggleHeart) DropdownMenuItem(
                text = { Text(if (comment.creatorHeart) "Remove heart" else "Heart comment") },
                leadingIcon = { Icon(if (comment.creatorHeart) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = if (comment.creatorHeart) ComposeColor(0xFFFF0033) else LocalContentColor.current) },
                onClick = {
                    menu = false; working = true; error = null
                    val targetHeart = !comment.creatorHeart
                    scope.launch {
                        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.toggleCreatorHeart(targetHeart, comment.heartAction, comment.unheartAction) } }
                            .onSuccess { nextHeart ->
                                val nextAvatar = if (nextHeart) {
                                    comment.creatorHeartAvatar.ifBlank {
                                        withContext(Dispatchers.IO) { YouTubeRepository.currentAccountProfile()?.avatarUrl.orEmpty() }
                                    }
                                } else comment.creatorHeartAvatar
                                onChanged(comment.copy(creatorHeart = nextHeart, creatorHeartAvatar = nextAvatar))
                            }
                            .onFailure { error = it.message ?: "Failed to update heart" }
                        working = false
                    }
                },
            )
            if (comment.isOwn && comment.updateParams != null) DropdownMenuItem(
                text = { Text("Edit") },
                leadingIcon = { Icon(Icons.Default.Edit, null) },
                onClick = { menu = false; editText = comment.text; error = null; editing = true },
            )
            if (comment.isOwn || canDeleteAsVideoOwner) DropdownMenuItem(
                text = { Text("Delete") },
                leadingIcon = { Icon(Icons.Default.Delete, null) },
                onClick = { menu = false; error = null; confirmingDelete = true },
            )
            if (canModRemove) DropdownMenuItem(
                text = { Text("Remove") },
                leadingIcon = { Icon(Icons.Default.Delete, null) },
                onClick = { menu = false; error = null; confirmingModRemove = true },
            )
            if (canHideUser) DropdownMenuItem(
                text = { Text("Hide user from channel") },
                leadingIcon = { Icon(Icons.Default.Block, null) },
                onClick = { menu = false; error = null; confirmingHideUser = true },
            )
            if (canReport) DropdownMenuItem(
                text = { Text("Report") },
                leadingIcon = { Icon(Icons.Default.Flag, null) },
                onClick = { menu = false; reporting = true },
            )
        }
    }

    if (confirmingModRemove) AlertDialog(
        onDismissRequest = { if (!working) confirmingModRemove = false },
        title = { Text("Hold for review") },
        text = { Column {
            Text("This comment will be held for review in YouTube Studio.")
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        } },
        dismissButton = { TextButton(onClick = { confirmingModRemove = false }, enabled = !working) { Text("Cancel") } },
        confirmButton = { Button(onClick = {
            val action = comment.moderateRemoveAction ?: return@Button
            working = true
            scope.launch {
                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.performCommentModerationAction(action) } }
                    .onSuccess { confirmingModRemove = false; onChanged(null) }
                    .onFailure { error = it.message ?: "Could not remove comment" }
                working = false
            }
        }, enabled = !working) {
            if (working) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Remove")
        } },
    )

    if (confirmingHideUser) AlertDialog(
        onDismissRequest = { if (!working) confirmingHideUser = false },
        title = { Text("Hide user") },
        text = { Column {
            Text("Hide this comment and all future comments from this user on the channel?")
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        } },
        dismissButton = { TextButton(onClick = { confirmingHideUser = false }, enabled = !working) { Text("Cancel") } },
        confirmButton = { Button(onClick = {
            val action = comment.hideUserAction ?: return@Button
            working = true
            scope.launch {
                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.performCommentModerationAction(action) } }
                    .onSuccess { confirmingHideUser = false; onChanged(null) }
                    .onFailure { error = it.message ?: "Could not hide user" }
                working = false
            }
        }, enabled = !working) {
            if (working) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Hide user")
        } },
    )

    if (editing) AlertDialog(
        onDismissRequest = { if (!working) editing = false },
        title = { Text("Edit comment") },
        text = { Column {
            OutlinedTextField(editText, { editText = it; error = null }, enabled = !working, minLines = 2, maxLines = 6)
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        } },
        dismissButton = { TextButton(onClick = { editing = false }, enabled = !working) { Text("Cancel") } },
        confirmButton = { Button(onClick = {
            val params = comment.updateParams ?: return@Button
            working = true
            scope.launch {
                runCatching { withContext(Dispatchers.IO) {
                    YouTubeRepository.updateComment(params, editText, comment.updateIsReply, comment.updateApiUrl)
                } }
                    .onSuccess { returned ->
                        onChanged(comment.copy(text = returned.text.ifBlank { editText.trim() }, published = returned.published.ifBlank { comment.published }))
                        editing = false
                    }
                    .onFailure { error = it.message ?: "Could not edit comment" }
                working = false
            }
        }, enabled = editText.isNotBlank() && editText.trim() != comment.text && !working) {
            if (working) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Save")
        } },
    )

    if (confirmingDelete) AlertDialog(
        onDismissRequest = { if (!working) confirmingDelete = false },
        title = { Text("Delete comment?") },
        text = { Column {
            Text("This permanently removes the comment from YouTube.")
            error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        } },
        dismissButton = { TextButton(onClick = { confirmingDelete = false }, enabled = !working) { Text("Cancel") } },
        confirmButton = { Button(onClick = {
            working = true
            scope.launch {
                runCatching { withContext(Dispatchers.IO) { YouTubeRepository.deleteComment(videoId, comment, allowModeration = canDeleteAsVideoOwner && !comment.isOwn) } }
                    .onSuccess { confirmingDelete = false; onChanged(null) }
                    .onFailure { error = it.message ?: "Could not delete comment" }
                working = false
            }
        }, enabled = !working) {
            if (working) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp) else Text("Delete")
        } },
    )
}
