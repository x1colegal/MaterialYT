package com.x1colegal.materialyt

import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.os.Handler
import android.os.Looper
import android.util.Log
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.UUID
import java.util.concurrent.TimeUnit
import java.util.concurrent.CancellationException
import java.util.concurrent.atomic.AtomicLong
import java.util.concurrent.atomic.AtomicReference
import java.util.concurrent.CountDownLatch
import java.io.ByteArrayOutputStream
import java.net.URLEncoder
import java.time.Instant
import android.os.SystemClock
import okhttp3.Call
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import kotlin.math.roundToInt

data class FeedItem(val id: String, val title: String, val subtitle: String, val thumbnail: String, val thumbnailWidth: Int, val thumbnailHeight: Int, val channelThumbnail: String, val url: String, val playlist: Boolean = false, val channel: Boolean = false, val channelUrl: String = "", val resumePositionMs: Long = 0L, val short: Boolean = false, val setVideoId: String = "", val musicVideo: Boolean = false, val upcoming: Boolean = false, val upcomingText: String = "", val channelVerified: Boolean = false, val shelfKey: String = "", val feedbackToken: String = "", val published: String = "", val viewCountText: String = "", val unavailable: Boolean = false, val statusLabel: String = "", val communityPost: CommunityPost? = null, val notInterestedToken: String? = null, val dontRecommendToken: String? = null, val hideToken: String? = null, val reportParams: String? = null, val reportFlowType: String = "", val libraryFeedbackToken: String? = null, val isInLibrary: Boolean = false, val isLikedMusic: Boolean = false, val musicAlbumBrowseId: String? = null, val musicArtistBrowseId: String? = null, val isMusicItem: Boolean = false)
data class MusicCategory(val title: String, val browseId: String, val params: String = "")
data class MusicHomeSection(
    val title: String,
    val strapline: String = "",
    val items: List<FeedItem>,
    val horizontal: Boolean = false,
    val continuation: String? = null,
    val browseId: String? = null,
    val endpointParams: String = "",
    val endpointQuery: String = "",
)
data class MusicHomePage(val categories: List<MusicCategory>, val sections: List<MusicHomeSection>, val hasMore: Boolean = false)
data class MusicArtistPage(
    val id: String,
    val name: String,
    val avatar: String,
    val banner: String,
    val description: String,
    val subscribers: String,
    val channelId: String,
    val subscribed: Boolean?,
    val sections: List<MusicHomeSection>,
)
data class PlaylistPage(
    val items: List<FeedItem>,
    val editable: Boolean,
    val deletable: Boolean,
    val title: String = "",
    val subtitle: String = "",
    val thumbnail: String = "",
    val continuation: String? = null,
)
data class CanonicalVideoMetadata(val title: String, val author: String, val publishedDate: String = "")
data class PlayableStream(val url: String, val codec: String, val height: Int, val fps: Int, val bitrate: Int, val audio: Boolean, val videoOnly: Boolean, val originalAudio: Boolean = false, val audioTrackName: String = "", val audioTrackId: String = "", val sabrPlayback: SabrPlaybackInfo? = null, val sabrFormat: SabrFormat? = null, val isLive: Boolean = false, val visionOsPlayback: VisionOsVodPlayback? = null, val visionOsFormat: VisionOsFormat? = null, val hlsManifestUrl: String = "")
data class LiveChatMessage(
    val id: String,
    val authorName: String,
    val authorAvatar: String,
    val message: String,
    val timestampUsec: Long = 0L,
    val isModerator: Boolean = false,
    val isOwner: Boolean = false,
    val isSponsor: Boolean = false,
    val superChatAmount: String? = null,
)
data class LiveChatPage(
    val messages: List<LiveChatMessage>,
    val nextContinuation: String?,
    val pollIntervalMs: Long = 3000L,
    val participationStatus: String? = null,
    val canSend: Boolean = false,
)
data class LiveChatAccess(val status: String? = null, val canSend: Boolean = false)
data class SabrFormat(
    val itag: Int,
    val mimeType: String,
    val codec: String,
    val width: Int,
    val height: Int,
    val fps: Int,
    val bitrate: Int,
    val audioChannels: Int,
    val contentLength: Long,
    val lastModified: Long,
    val xtags: String,
    val audio: Boolean,
    val originalAudio: Boolean = false,
    val audioTrackName: String = "",
    val audioTrackId: String = "",
    val targetDurationMs: Long = 0L,
)
data class SabrPlaybackInfo(
    val videoId: String,
    val serverAbrStreamingUrl: String,
    val videoPlaybackUstreamerConfig: String,
    val playerPoToken: String,
    val streamingPoToken: String,
    val clientVersion: String,
    val userAgent: String,
    val clientId: Int,
    val osName: String,
    val osVersion: String,
    val deviceMake: String? = null,
    val deviceModel: String? = null,
    val attestationUrl: String,
    val poTokenVisitorData: String,
    val poTokenStreamingBinding: String,
    val heartbeatToken: String,
    val heartbeatServerData: String,
    val heartbeatIntervalMs: Long,
    val durationMs: Long,
    val formats: List<SabrFormat>
)
data class VisionOsFormat(
    val itag: Int,
    val url: String,
    val mimeType: String,
    val codec: String,
    val width: Int,
    val height: Int,
    val fps: Int,
    val bitrate: Int,
    val audioChannels: Int,
    val audioSampleRate: Int,
    val audio: Boolean,
    val originalAudio: Boolean = false,
    val audioTrackName: String = "",
    val audioTrackId: String = "",
    val initStart: Long = 0L,
    val initEnd: Long = 0L,
    val indexStart: Long = 0L,
    val indexEnd: Long = 0L,
)
data class VisionOsVodPlayback(
    val videoId: String,
    val hlsManifestUrl: String,
    val durationMs: Long,
    val isLive: Boolean,
    val formats: List<VisionOsFormat>,
    val dashManifestUrl: String = "",
)
data class ChannelInfo(val name: String, val thumbnail: String, val verified: Boolean = false, val channelId: String = "")
data class ChannelHomeSection(val title: String, val items: List<FeedItem>)
data class NativeChannelPage(
    val id: String,
    val name: String,
    val avatar: String,
    val banner: String,
    val description: String,
    val subscribers: String,
    val items: List<FeedItem>,
    val continuation: String? = null,
    val verified: Boolean = false,
    val homeSections: List<ChannelHomeSection> = emptyList(),
    val availableTabs: List<Pair<String, String>> = emptyList(),
)
data class AccountSearchEntry(val text: String, val feedbackToken: String? = null)
data class DescriptionLinkTarget(val start: Int, val end: Int, val target: String)
data class VideoDetails(val title: String, val author: String, val authorUrl: String = "", val authorAvatar: String = "", val viewCount: Long = 0L, val durationSeconds: Long = 0L, val likeText: String = "", val publishedDate: String = "", val description: String = "", val descriptionLinks: List<DescriptionLinkTarget> = emptyList(), val isLive: Boolean = false, val isUpcoming: Boolean = false, val scheduledStartTimeMs: Long = 0L, val concurrentViewers: Long = -1L, val authorVerified: Boolean = false)
enum class VideoRating { NONE, LIKE, DISLIKE }
data class VideoInteractionState(
    val rating: VideoRating = VideoRating.NONE,
    val subscribed: Boolean = false,
    val channelId: String = "",
    val likeText: String = "",
    val related: List<FeedItem> = emptyList(),
    val relatedContinuation: String? = null,
    val subscriberText: String = "",
    val reportParams: String? = null,
    val reportFlowType: String = "",
)

private fun isOriginalAudioTrack(audioTrack: JSONObject?, trackName: String, xtags: String): Boolean {
    val decodedTags = runCatching {
        val normalized = xtags.replace('-', '+').replace('_', '/')
        android.util.Base64.decode(
            normalized + "=".repeat((4 - normalized.length % 4) % 4),
            android.util.Base64.DEFAULT,
        ).toString(Charsets.UTF_8)
    }.getOrDefault("")
    return when {
        // WEB marks auto-dubbed tracks explicitly. `audioIsDefault` may still be true for one of
        // these because it describes the session's default language, not the video's source audio.
        decodedTags.contains("dubbed", ignoreCase = true) -> false
        decodedTags.contains("original", ignoreCase = true) -> true
        trackName.contains("original", ignoreCase = true) -> true
        else -> audioTrack?.optBoolean("audioIsDefault", false) == true
    }
}
data class RelatedVideoPage(val items: List<FeedItem>, val continuation: String? = null)
enum class NotificationTargetType { VIDEO, SHORT, POST, CHANNEL }
data class NotificationMenuAction(
    val label: String,
    val iconType: String = "",
    val recordInteractionsRequest: String? = null,
    val serializedOptOut: String? = null,
)
data class YouTubeNotification(
    val id: String,
    val message: String,
    val sentTime: String,
    val avatar: String,
    val videoThumbnail: String,
    val read: Boolean,
    val targetType: NotificationTargetType,
    val targetId: String,
    val targetUrl: String,
    val recordClickAction: String? = null,
    val hideAction: String? = null,
    val menuActions: List<NotificationMenuAction> = emptyList(),
)
data class ReportOption(
    val key: String,
    val label: String,
    val feedbackToken: String? = null,
    val flowId: String? = null,
    val flowStateEntityKey: String? = null,
    val params: String? = null,
)
data class ReportForm(
    val title: String,
    val flowType: String,
    val options: List<ReportOption>,
    val contentId: String = "",
    val flowStateEntityKey: String = "",
)
data class NotificationPage(val items: List<YouTubeNotification>, val continuation: String? = null)
data class LyricLine(val text: String, val startMs: Long, val endMs: Long)
data class CommunityPollOption(
    val text: String,
    val selected: Boolean = false,
    val votePercentage: String = "",
    val voteRatio: Float = 0f,
    val numVotes: String = "",
    val image: String = "",
    val isCorrect: Boolean? = null,
    val explanation: String = "",
    val voteAction: String? = null,
    val unvoteAction: String? = null,
)
data class CommunityPoll(
    val options: List<CommunityPollOption>,
    val totalVotes: String = "",
    val isQuiz: Boolean = false,
    val isImagePoll: Boolean = false,
)
data class CreatePollOptionInput(
    val text: String,
    val isCorrect: Boolean = false,
    val explanation: String = "",
    val imageBytes: ByteArray? = null,
    val imageMimeType: String = "image/jpeg",
    val imageWidth: Int = 100,
    val imageHeight: Int = 100,
)
data class CommunityPost(
    val id: String,
    val text: String,
    val published: String,
    val likes: String,
    val comments: String,
    val image: String = "",
    val avatar: String = "",
    val images: List<String> = if (image.isNotBlank()) listOf(image) else emptyList(),
    val attachedVideo: FeedItem? = null,
    val poll: CommunityPoll? = null,
    val editParams: String? = null,
    val editApiUrl: String? = null,
    val deleteAction: String? = null,
    val deleteApiUrl: String? = null,
    val isOwn: Boolean = false,
    val isLiked: Boolean = false,
    val isDisliked: Boolean = false,
    val likeAction: String? = null,
    val unlikeAction: String? = null,
    val dislikeAction: String? = null,
    val undislikeAction: String? = null,
    val reportParams: String? = null,
    val reportFlowType: String = "",
)
data class CommunityComment(
    val id: String,
    val author: String,
    val text: String,
    val published: String,
    val likes: String,
    val avatar: String = "",
    val replyCount: Int = 0,
    val repliesContinuation: String? = null,
    val createReplyParams: String? = null,
    val isOwn: Boolean = false,
    val updateParams: String? = null,
    val updateIsReply: Boolean = false,
    val updateApiUrl: String? = null,
    val deleteParams: String? = null,
    val reportParams: String? = null,
    val reportFlowType: String = "",
    val creatorHeart: Boolean = false,
    val creatorHeartAvatar: String = "",
    val heartAction: String? = null,
    val unheartAction: String? = null,
    val moderateRemoveAction: String? = null,
    val hideUserAction: String? = null,
)
data class CommunityPostThread(val comments: List<CommunityComment>, val createCommentParams: String? = null)
data class CommunityReplyPage(
    val replies: List<CommunityComment>,
    val continuation: String? = null,
    val createReplyParams: String? = null,
)
data class VideoComment(
    val id: String,
    val author: String,
    val text: String,
    val published: String,
    val likes: String,
    val avatar: String = "",
    val replyCount: Int = 0,
    val repliesContinuation: String? = null,
    val createReplyParams: String? = null,
    val isOwn: Boolean = false,
    val authorChannelId: String = "",
    val updateParams: String? = null,
    val updateIsReply: Boolean = false,
    val updateApiUrl: String? = null,
    val deleteParams: String? = null,
    val reportParams: String? = null,
    val reportFlowType: String = "",
    val creatorHeart: Boolean = false,
    val creatorHeartAvatar: String = "",
    val heartAction: String? = null,
    val unheartAction: String? = null,
    val moderateRemoveAction: String? = null,
    val hideUserAction: String? = null,
)
data class MentionSuggestion(
    val channelId: String,
    val handle: String,
    val displayName: String,
    val avatarUrl: String = "",
    val isVerified: Boolean = false,
    val details: String = "",
)

object MentionHistoryStore {
    private const val PREFS = "materialyt_mentions"
    private const val KEY = "history_json"
    private const val MAX_ITEMS = 30

    private fun prefs() = MaterialYtApp.instance.getSharedPreferences(PREFS, android.content.Context.MODE_PRIVATE)

    fun history(query: String = ""): List<MentionSuggestion> {
        val raw = prefs().getString(KEY, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        val all = runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                val handle = obj.optString("handle").trim().removePrefix("@")
                if (handle.isBlank()) return@mapNotNull null
                MentionSuggestion(
                    channelId = obj.optString("channelId", ""),
                    handle = handle,
                    displayName = obj.optString("displayName", handle),
                    avatarUrl = obj.optString("avatarUrl", ""),
                    isVerified = obj.optBoolean("isVerified", false),
                    details = obj.optString("details", ""),
                )
            }
        }.getOrDefault(emptyList())
        val q = query.trim().removePrefix("@")
        if (q.isBlank()) return all
        return all.filter {
            it.handle.contains(q, ignoreCase = true) || it.displayName.contains(q, ignoreCase = true)
        }
    }

    fun record(item: MentionSuggestion) {
        val cleanHandle = item.handle.trim().removePrefix("@")
        if (cleanHandle.isBlank()) return
        val existing = history().filterNot {
            it.handle.equals(cleanHandle, ignoreCase = true) ||
                (item.channelId.isNotBlank() && it.channelId == item.channelId)
        }
        val updated = (listOf(item.copy(handle = cleanHandle)) + existing).take(MAX_ITEMS)
        val arr = JSONArray()
        updated.forEach { m ->
            arr.put(
                JSONObject()
                    .put("channelId", m.channelId)
                    .put("handle", m.handle)
                    .put("displayName", m.displayName)
                    .put("avatarUrl", m.avatarUrl)
                    .put("isVerified", m.isVerified)
                    .put("details", m.details)
            )
        }
        prefs().edit().putString(KEY, arr.toString()).apply()
    }
}

data class VideoCommentPage(
    val items: List<VideoComment>,
    val continuation: String? = null,
    val createCommentParams: String? = null,
)

object YouTubeRepository {
    private fun audioOnlyMusicItems(items: List<FeedItem>): List<FeedItem> =
        items.filter { it.playlist || it.channel || !it.musicVideo }

    const val UA = "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/124.0 Mobile Safari/537.36"
    const val WEB_PLAYER_UA = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"
    const val VISIONOS_UA = "Mozilla/5.0 (Macintosh; Intel Mac OS X 15_7_3) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/26.0 Safari/605.1.15"
    private const val YOUTUBE_SUGGEST_EXPERIMENTS = "ytzpb5_e2,ytpo.bo.lqp.elu=1,ytpo.bo.lqp.ecsc=1,ytpo.bo.lqp.mcsc=3,ytpo.bo.lqp.mec=1,ytpo.bo.lqp.rw=0.8,ytpo.bo.lqp.fw=0.2,ytpo.bo.lqp.szp=1,ytpo.bo.lqp.mz=3,ytpo.bo.lqp.al=en_us,ytpo.bo.lqp.zrm=1,ytpo.bo.lqp.er=1,ytpo.bo.ro.erl=1,ytpo.bo.ro.mlus=3,ytpo.bo.ro.erls=3,ytpo.bo.qfo.mlus=3,ytzprp.ppp.e=1,ytzprp.ppp.st=772,ytzprp.ppp.p=5"
    private val client = with(HttpBackend) {
        OkHttpClient.Builder()
            .configurePostQuantumTls()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .followRedirects(false)
            .followSslRedirects(false)
            .addInterceptor { chain ->
                var req = chain.request()
                var resp = chain.proceed(req)
                var hops = 0
                while (resp.isRedirect && hops < 5) {
                    val rawLoc = resp.header("Location") ?: break
                    val resolved = req.url.resolve(rawLoc) ?: break
                    val safeUrl = if (!resolved.isHttps) {
                        AppLog.event("Upgraded CLEARTEXT redirect ${resolved.host}${resolved.encodedPath} to HTTPS")
                        resolved.newBuilder().scheme("https").build()
                    } else resolved
                    resp.close()
                    val builder = req.newBuilder().url(safeUrl)
                    if (resp.code in listOf(301, 302, 303) && req.method != "GET" && req.method != "HEAD") {
                        builder.method("GET", null)
                    }
                    if (safeUrl.host != req.url.host) {
                        builder.removeHeader("Authorization")
                        builder.removeHeader("Cookie")
                    }
                    req = builder.build()
                    resp = chain.proceed(req)
                    hops++
                }
                resp
            }
            .build()
    }
    private val jsonType = "application/json; charset=utf-8".toMediaType()
    private val clientVersions = mutableMapOf<String, String>()
    private val visitorData = mutableMapOf<String, String>()
    private val delegatedSessionIds = mutableMapOf<String, String>()
    private val sessionIndices = mutableMapOf<String, String>()
    private val standaloneWebVisitors = mutableMapOf<String, Pair<Long, String>>()
    private val bootstrapCache = mutableMapOf<String, Pair<Long, Bootstrap>>()
    private val feedGeneration = AtomicLong(0L)
    private val sessionOwnedCommentIds = java.util.Collections.synchronizedSet(mutableSetOf<String>())
    private val sessionOwnedCommentAuthors = java.util.Collections.synchronizedSet(mutableSetOf<String>())
    private val accountPlaylistIds = java.util.Collections.synchronizedSet(mutableSetOf<String>())
    @Volatile private var signedInCommentChannelId: String? = null
    @Volatile private var signedInChannelInfo: ChannelInfo? = null
    private val activeFeedCall = AtomicReference<Call?>(null)
    private val playerJavaScriptCache = mutableMapOf<String, String>()
    private val nChallengeCache = mutableMapOf<String, String>()
    private val videoDetailsCache = mutableMapOf<String, VideoDetails>()
    private val liveChatSendParamsCache = java.util.concurrent.ConcurrentHashMap<String, String>()
    private val liveChatAccessCache = java.util.concurrent.ConcurrentHashMap<String, LiveChatAccess>()
    private val channelNameCache = mutableMapOf<String, String>()
    private val canonicalMetadataCache = mutableMapOf<String, CanonicalVideoMetadata>()
    fun videoDetails(videoId: String): VideoDetails? = synchronized(videoDetailsCache) { videoDetailsCache[videoId] }

    private fun cachePlayerLiveDetails(videoId: String, response: JSONObject) {
        val details = response.optJSONObject("videoDetails") ?: return
        val liveDetails = response.optJSONObject("microformat")
            ?.optJSONObject("playerMicroformatRenderer")
            ?.optJSONObject("liveBroadcastDetails")
        val isLiveNow = if (liveDetails?.has("isLiveNow") == true) {
            liveDetails.optBoolean("isLiveNow")
        } else {
            details.optBoolean("isLive") && !details.optBoolean("isPostLiveDvr")
        }
        val offlineSlateStartMs = response.optJSONObject("playabilityStatus")
            ?.optJSONObject("liveStreamability")
            ?.optJSONObject("liveStreamabilityRenderer")
            ?.optJSONObject("offlineSlate")
            ?.optJSONObject("liveStreamOfflineSlateRenderer")
            ?.optString("scheduledStartTime")
            ?.toLongOrNull()?.times(1_000L) ?: 0L
        val scheduledStartTimeMs = liveDetails?.optString("startTimestamp")
            ?.takeIf(String::isNotBlank)
            ?.let { runCatching { Instant.parse(it).toEpochMilli() }.getOrNull() }
            ?.takeIf { it > 0L }
            ?: offlineSlateStartMs
        val isOffline = response.optJSONObject("playabilityStatus")?.optString("status") == "LIVE_STREAM_OFFLINE"
        val isUpcoming = !isLiveNow && (details.optBoolean("isUpcoming") || isOffline)
        val concurrentViewers = liveDetails?.optString("concurrentViewers")?.toLongOrNull() ?: -1L
        val channelId = details.optString("channelId")
        val resolvedAuthor = details.optString("author").trim()
        val resolvedTitle = details.optString("title").trim()
        synchronized(videoDetailsCache) {
            val current = videoDetailsCache[videoId] ?: VideoDetails(
                title = resolvedTitle.ifBlank { "Video" },
                author = resolvedAuthor,
            )
            videoDetailsCache[videoId] = current.copy(
                title = resolvedTitle.ifBlank { current.title },
                author = resolvedAuthor.ifBlank { current.author },
                authorUrl = channelId.takeIf(String::isNotBlank)?.let { "https://www.youtube.com/channel/$it" }
                    ?: current.authorUrl,
                isLive = isLiveNow,
                isUpcoming = isUpcoming,
                scheduledStartTimeMs = scheduledStartTimeMs,
                concurrentViewers = concurrentViewers,
            )
        }
        AppLog.event("player live state video=$videoId live=$isLiveNow upcoming=$isUpcoming startMs=$scheduledStartTimeMs")
    }

    fun canonicalVideoMetadata(videoId: String, forceRefresh: Boolean = false, music: Boolean = false): CanonicalVideoMetadata? {
        if (videoId.length != 11) return null
        val cacheKey = if (music) "music:$videoId" else videoId
        if (!forceRefresh) {
            synchronized(canonicalMetadataCache) { canonicalMetadataCache[cacheKey]?.let { return it } }
        }
        return runCatching {
            val origin = if (music) "https://music.youtube.com" else "https://www.youtube.com"
            val clientName = if (music) "WEB_REMIX" else "WEB"
            val bootstrap = bootstrap(origin, clientName)
            val response = post(
                "$origin/youtubei/v1/player?key=${bootstrap.key}&prettyPrint=false",
                JSONObject().put("context", context(clientName, bootstrap.version))
                    .put("videoId", videoId).put("contentCheckOk", true).put("racyCheckOk", true),
                origin,
            )
            if (!music) cachePlayerLiveDetails(videoId, response)
            val details = response.optJSONObject("videoDetails")
            val microformat = response.optJSONObject("microformat")
                ?.optJSONObject("playerMicroformatRenderer")
            details?.let {
                CanonicalVideoMetadata(
                    title = it.optString("title").trim(),
                    author = it.optString("author").trim(),
                    publishedDate = microformat?.optString("publishDate").orEmpty()
                        .ifBlank { microformat?.optString("uploadDate").orEmpty() },
                ).takeIf { metadata -> metadata.title.isNotBlank() || metadata.author.isNotBlank() }
            }?.also { metadata ->
                synchronized(canonicalMetadataCache) { canonicalMetadataCache[cacheKey] = metadata }
                if (!music) {
                    synchronized(videoDetailsCache) {
                        val current = videoDetailsCache[videoId] ?: VideoDetails("", "")
                        videoDetailsCache[videoId] = current.copy(
                            title = metadata.title.ifBlank { current.title },
                            author = metadata.author.ifBlank { current.author },
                            publishedDate = metadata.publishedDate.ifBlank { current.publishedDate },
                        )
                    }
                }
            }
        }.onFailure { AppLog.failure("canonical ${if (music) "WEB_REMIX" else "WEB"} Innertube metadata video=$videoId", it) }.getOrNull()
    }

    fun refreshLiveStatus(videoId: String): VideoDetails? {
        if (videoId.length != 11) return null
        canonicalVideoMetadata(videoId, forceRefresh = true)
        return videoDetails(videoId)
    }
    fun seedVideoDetails(videoId: String, title: String, author: String, authorUrl: String = "", authorAvatar: String = "", isUpcoming: Boolean = false) {
        if (videoId.isBlank()) return
        synchronized(videoDetailsCache) {
            val current = videoDetailsCache[videoId] ?: VideoDetails(title, author)
            videoDetailsCache[videoId] = current.copy(
                title = title.ifBlank { current.title },
                author = author.ifBlank { current.author },
                authorUrl = authorUrl.ifBlank { current.authorUrl },
                authorAvatar = authorAvatar.ifBlank { current.authorAvatar },
                isUpcoming = if (isUpcoming) true else current.isUpcoming,
            )
        }
    }
    private data class PlaybackTracking(
        val playbackUrl: String,
        val watchtimeUrl: String,
        val cpn: String,
        val music: Boolean,
        val startedAtMs: Long = System.currentTimeMillis(),
        var started: Boolean = false,
        var lastReportedMs: Long = -1L
    )
    private val playbackTracking = mutableMapOf<String, PlaybackTracking>()

    fun signedIn(): Boolean = cookies("https://www.youtube.com").contains("SAPISID=") || cookies("https://www.youtube.com").contains("__Secure-3PAPISID=")

    fun resetAccountSession() {
        synchronized(bootstrapCache) { bootstrapCache.clear() }
        synchronized(standaloneWebVisitors) { standaloneWebVisitors.clear() }
        synchronized(sabrPlaybackCache) { sabrPlaybackCache.clear() }
        synchronized(playerJavaScriptCache) { playerJavaScriptCache.clear() }
        synchronized(nChallengeCache) { nChallengeCache.clear() }
        synchronized(homeSeenIds) { homeSeenIds.clear() }
        synchronized(shortsSeenIds) { shortsSeenIds.clear() }
        visitorData.clear()
        delegatedSessionIds.clear()
        sessionIndices.clear()
        clientVersions.clear()
        accountPlaylistIds.clear()
        signedInCommentChannelId = null
        signedInChannelInfo = null
        homeToken = null
        searchToken = null
        activeSearchQuery = null
        shortsToken = null
        shortsTokenIsContinuation = false
        musicHomeToken = null
        musicHomeRadioSeed = null
        musicHomeRadioMode = false
        musicSearchToken = null
        lastMusicSearchSections = emptyList()
        activeMusicQuery = null
        WebPoTokenProvider.reset()
        AppLog.event("account session caches reset")
    }

    data class AccountProfile(val name: String, val handle: String, val email: String, val avatarUrl: String)

    fun currentAccountProfile(): AccountProfile? {
        if (!signedIn()) return null
        val origin = "https://www.youtube.com"
        val bootstrap = runCatching { bootstrap(origin, "WEB", forceRefresh = true) }.getOrNull()
        val menu = bootstrap?.let { bs ->
            runCatching {
                post("$origin/youtubei/v1/account/account_menu?key=${bs.key}",
                    JSONObject().put("context", context("WEB", bs.version)), origin)
            }.getOrNull()
        }
        val header = menu?.let {
            findObject(it, "activeAccountHeaderRenderer")?.optJSONObject("activeAccountHeaderRenderer")
                ?: findObject(it, "googleAccountHeaderRenderer")?.optJSONObject("googleAccountHeaderRenderer")
                ?: findObject(it, "accountItemRenderer")?.optJSONObject("accountItemRenderer")
        }
        var name = text(header?.opt("accountName")).orEmpty()
            .ifBlank { text(header?.opt("title")).orEmpty() }
        var handle = text(header?.opt("channelHandle")).orEmpty()
        val email = text(header?.opt("email")).orEmpty()
            .ifBlank { text(header?.opt("accountByline")).orEmpty() }
            .ifBlank { menu?.let { findObject(it, "email")?.opt("email")?.let(::text) }.orEmpty() }
        var avatar = findThumbnail(header?.opt("accountPhoto")).orEmpty()
        if (name.isBlank()) {
            val youHtml = runCatching { get("$origin/feed/you") }.getOrDefault("")
            val data = runCatching { initialData(youHtml) }.getOrNull()
            val profileHeader = data?.let { findObject(it, "pageHeaderViewModel") }
            name = profileHeader?.optJSONObject("title")?.let { text(it) }.orEmpty()
                .ifBlank { data?.let { findString(it, "channelName") }.orEmpty() }
            if (handle.isBlank()) handle = data?.let { findString(it, "channelHandle") }.orEmpty()
            if (avatar.isBlank()) avatar = findThumbnail(profileHeader).orEmpty()
        }
        val finalName = name.ifBlank { email.ifBlank { handle.ifBlank { "Account" } } }
        AppLog.event("account profile: name=$finalName handle=$handle email=$email hasMenu=${menu != null} hasHeader=${header != null}")
        return AccountProfile(finalName, handle, email, avatar)
    }

    fun accountSessionExpired(): Boolean {
        if (!signedIn()) return false
        val origin = "https://www.youtube.com"
        val bootstrap = runCatching { bootstrap(origin, "WEB", forceRefresh = true) }
            .onFailure { AppLog.failure("startup account session bootstrap", it) }
            .getOrNull() ?: return false
        // Check account_menu first: an active account header proves the current cookies are valid
        // and avoids false positives from secondary signInEndpoint promos in browse responses.
        val menu = runCatching {
            post("$origin/youtubei/v1/account/account_menu?key=${bootstrap.key}",
                JSONObject().put("context", context("WEB", bootstrap.version)), origin)
        }.getOrNull()
        if (menu != null && findObject(menu, "activeAccountHeaderRenderer") != null) {
            return false
        }
        val response = runCatching {
            post("$origin/youtubei/v1/browse?key=${bootstrap.key}",
                JSONObject().put("context", context("WEB", bootstrap.version)).put("browseId", "FEhistory"), origin)
        }.onFailure { AppLog.failure("startup account session check", it) }.getOrNull() ?: return false
        return findObject(response, "signInEndpoint") != null
    }

    @Volatile
    private var homeToken: String? = null
    @Volatile private var searchToken: String? = null
    @Volatile private var activeSearchQuery: String? = null
    @Volatile private var shortsToken: String? = null
    @Volatile private var shortsTokenIsContinuation = false
    @Volatile private var musicHomeToken: String? = null
    @Volatile private var musicHomeRadioSeed: String? = null
    @Volatile private var musicHomeRadioMode = false
    @Volatile private var musicSearchToken: String? = null
    @Volatile private var lastMusicSearchSections: List<MusicHomeSection> = emptyList()
    @Volatile private var activeMusicQuery: String? = null
    private val homeSeenIds = linkedSetOf<String>()
    private val shortsSeenIds = linkedSetOf<String>()

    fun home(): List<FeedItem> {
        AppLog.event("feed=home started")
        val generation = beginFeedLoad("home")
        return try {
            val started = SystemClock.elapsedRealtime()
            val bootstrap = bootstrap("https://www.youtube.com", "WEB", generation)
            val data = post("https://www.youtube.com/youtubei/v1/browse?key=${bootstrap.key}",
                JSONObject().put("context", context("WEB", bootstrap.version)).put("browseId", "FEwhat_to_watch"), bootstrap.origin, generation)
            val parseStarted = SystemClock.elapsedRealtime()
            homeToken = findContinuationToken(data)
            val uniqueItems = parseItems(data).distinctBy { it.id }
            synchronized(homeSeenIds) { homeSeenIds.clear(); homeSeenIds.addAll(uniqueItems.map { it.id }) }
            AppLog.event("feed=home success items=${uniqueItems.size} hasToken=${homeToken != null} parseMs=${SystemClock.elapsedRealtime() - parseStarted} totalMs=${SystemClock.elapsedRealtime() - started}")
            uniqueItems
        } catch (error: Throwable) {
            AppLog.failure("feed=home", error)
            throw error
        }
    }

    fun homeContinuation(): List<FeedItem> {
        val token = homeToken
        return try {
            val bootstrap = bootstrap("https://www.youtube.com", "WEB")
            val data = post("https://www.youtube.com/youtubei/v1/browse?key=${bootstrap.key}", JSONObject()
                .put("context", context("WEB", bootstrap.version)).apply {
                    if (token == null) put("browseId", "FEwhat_to_watch") else put("continuation", token)
                }, bootstrap.origin)
            val nextToken = findContinuationToken(data)
            homeToken = if (nextToken != token) nextToken else null
            parseItems(data).distinctBy { it.id }.filter { item -> synchronized(homeSeenIds) { homeSeenIds.add(item.id) } }
        } catch (error: Throwable) {
            AppLog.failure("feed=homeContinuation", error)
            emptyList()
        }
    }
    fun shorts(): List<FeedItem> {
        shortsToken = null
        shortsTokenIsContinuation = false
        synchronized(shortsSeenIds) { shortsSeenIds.clear() }
        return shortsBatch().also { items -> synchronized(shortsSeenIds) { shortsSeenIds.addAll(items.map { it.id }) } }
    }

    private fun shortsBatch(): List<FeedItem> {
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val itemEndpoint = "$origin/youtubei/v1/reel/reel_item_watch?key=${bootstrap.key}"
        val sequenceEndpoint = "$origin/youtubei/v1/reel/reel_watch_sequence?key=${bootstrap.key}"
        val seed = post(itemEndpoint, JSONObject()
            .put("context", context("WEB", bootstrap.version))
            .put("disablePlayerResponse", true)
            .put("inputType", "REEL_WATCH_INPUT_TYPE_SEEDLESS")
            .put("params", "CA8%3D"), origin)
        val result = mutableListOf<FeedItem>()
        if (!containsAdMarker(seed)) {
            reelFeedItem(seed)?.let(result::add)
        }
        val continuation = reelInitialContinuation(seed).orEmpty()
        if (continuation.isNotBlank()) result += shortsSequence(continuation, bootstrap, false)
        return result.distinctBy { it.id }.also { AppLog.event("shorts reel items=${it.size}") }
    }

    fun shortsContinuation(): List<FeedItem> {
        return runCatching {
            val bootstrap = bootstrap("https://www.youtube.com", "WEB")
            val result = mutableListOf<FeedItem>()
            var attempts = 0
            while (result.size < 8 && attempts < 6) {
                val token = shortsToken
                val batch = if (token != null) shortsSequence(token, bootstrap, shortsTokenIsContinuation) else shortsBatch()
                result += batch.filter { item -> synchronized(shortsSeenIds) { shortsSeenIds.add(item.id) } }
                attempts++
            }
            result
        }.onFailure { AppLog.failure("shorts continuation", it) }.getOrDefault(emptyList())
    }

    private fun shortsSequence(token: String, bootstrap: Bootstrap, continuationToken: Boolean): List<FeedItem> {
        val origin = "https://www.youtube.com"
        val sequence = post("$origin/youtubei/v1/reel/reel_watch_sequence?key=${bootstrap.key}", JSONObject()
            .put("context", context("WEB", bootstrap.version))
            .put(if (continuationToken) "continuation" else "sequenceParams", token), origin)
        var next = reelNextContinuation(sequence).orEmpty()
        val result = mutableListOf<FeedItem>()
        val entries = sequence.optJSONArray("entries") ?: findArray(sequence, "entries")
        if (entries != null) for (index in 0 until entries.length()) {
            val entry = entries.optJSONObject(index) ?: continue
            if (containsAdMarker(entry)) continue
            val watch = entry.optJSONObject("command")?.optJSONObject("reelWatchEndpoint") ?: continue
            if (containsAdMarker(watch)) continue
            val videoId = watch.optString("videoId")
            val params = watch.optString("params").ifBlank { watch.optString("playerParams") }
            if (videoId.length != 11 || params.isBlank()) continue
            runCatching {
                post("$origin/youtubei/v1/reel/reel_item_watch?key=${bootstrap.key}", JSONObject()
                    .put("context", context("WEB", bootstrap.version)).put("disablePlayerResponse", true)
                    .put("params", params).put("playerRequest", JSONObject().put("videoId", videoId)), origin)
            }.getOrNull()?.let { details ->
                if (!containsAdMarker(details)) {
                    reelFeedItem(details, watch)?.let(result::add)
                    if (next.isBlank()) {
                        val candidate = reelInitialContinuation(details).orEmpty()
                        if (candidate.isNotBlank() && candidate != token) next = candidate
                    }
                }
            }
        }
        shortsToken = next.takeIf { it.isNotBlank() && it != token }
        shortsTokenIsContinuation = shortsToken != null && sequence.optString("continuation").isNotBlank()
        return result.distinctBy { it.id }.also {
            AppLog.event("shorts continuation request=${if (continuationToken) "continuation" else "sequenceParams"} entries=${entries?.length() ?: 0} items=${it.size} hasNext=${shortsToken != null} nextType=${if (shortsTokenIsContinuation) "continuation" else "sequenceParams"}")
        }
    }

    private fun reelInitialContinuation(value: JSONObject): String? =
        value.optString("sequenceContinuation").takeIf(String::isNotBlank)
            ?: value.optJSONObject("continuationEndpoint")?.optJSONObject("continuationCommand")
                ?.optString("token")?.takeIf(String::isNotBlank)

    private fun reelNextContinuation(value: JSONObject): String? =
        value.optString("continuation").takeIf(String::isNotBlank)
            ?: value.optJSONObject("continuationEndpoint")?.optJSONObject("continuationCommand")
                ?.optString("token")?.takeIf(String::isNotBlank)

    private data class ShortsMetadata(val title: String, val channel: String, val avatar: String, val channelUrl: String, val verified: Boolean)

    private fun findShortsMetadata(json: Any?): ShortsMetadata? {
        var title = ""
        var channel = ""
        var avatar = ""
        var channelUrl = ""
        fun walk(value: Any?) {
            when (value) {
                is JSONObject -> {
                    if (title.isBlank()) {
                        value.optJSONObject("videoTitleHeaderViewModel")?.optJSONObject("videoTitle")?.optString("content")?.takeIf { it.isNotBlank() }?.let { title = it }
                            ?: value.optJSONObject("pageHeaderViewModel")?.optJSONObject("title")?.optJSONObject("dynamicTextViewModel")?.optJSONObject("text")?.optString("content")?.takeIf { it.isNotBlank() }?.let { title = it }
                    }
                    value.optJSONObject("videoDescriptionHeaderRenderer")?.let { desc ->
                        if (channel.isBlank()) desc.optJSONObject("channel")?.optString("simpleText")?.takeIf { it.isNotBlank() }?.let { channel = it }
                        if (avatar.isBlank()) findThumbnail(desc.optJSONObject("channelThumbnail"))?.let { avatar = it }
                        if (channelUrl.isBlank()) {
                            val ep = desc.optJSONObject("channelNavigationEndpoint")?.optJSONObject("browseEndpoint")
                            val cu = ep?.optString("canonicalBaseUrl").orEmpty().ifBlank { ep?.optString("browseId").orEmpty() }
                            if (cu.isNotBlank()) channelUrl = if (cu.startsWith("http")) cu else "https://www.youtube.com${if (cu.startsWith("/")) "" else "/"}$cu"
                        }
                    }
                    value.keys().forEach { k -> walk(value.opt(k)) }
                }
                is JSONArray -> for (i in 0 until value.length()) walk(value.opt(i))
            }
        }
        walk(json)
        return if (title.isNotBlank() || channel.isNotBlank()) ShortsMetadata(title, channel, avatar, channelUrl, hasVerifiedBadge(json)) else null
    }

    private fun isRendererActionLabel(value: String): Boolean = value.trim().lowercase() in setOf(
        "add to queue", "save to playlist", "watch later", "share", "more actions", "play next",
        "promote", "promover"
    )

    private fun reelFeedItem(response: JSONObject, fallbackWatch: JSONObject? = null): FeedItem? {
        if (containsAdMarker(response) || (fallbackWatch != null && containsAdMarker(fallbackWatch))) return null
        val watch = response.optJSONObject("replacementEndpoint")?.optJSONObject("reelWatchEndpoint") ?: fallbackWatch ?: return null
        val videoId = watch.optString("videoId").takeIf { it.length == 11 } ?: return null
        val header = response.optJSONObject("overlay")?.optJSONObject("reelPlayerOverlayRenderer")
            ?.optJSONObject("reelPlayerHeaderSupportedRenderers")?.optJSONObject("reelPlayerHeaderRenderer")
        var title = header?.let { text(it.opt("reelTitleText")) }
            ?: header?.let { text(it.optJSONObject("reelTitleOnClickCommand")?.opt("title")) }
            ?: ""
        var channel = header?.let { text(it.opt("channelTitleText")) } ?: ""
        var channelThumbnail = header?.let { findThumbnail(it.opt("channelThumbnail")) }.orEmpty()
        var channelUrl = ""

        val meta = findShortsMetadata(response)
        if (meta != null) {
            if (title.isBlank()) title = meta.title
            if (channel.isBlank()) channel = meta.channel
            if (channelThumbnail.isBlank()) channelThumbnail = meta.avatar
            if (channelUrl.isBlank()) channelUrl = meta.channelUrl
        }
        if (isAdString(title) || isAdString(channel)) return null
        if (title.isBlank() || isRendererActionLabel(title)) title = "Short"
        if (channel.isBlank()) channel = "YouTube"

        val thumbnail = findThumbnail(watch.opt("thumbnail")) ?: "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
        return FeedItem(videoId, title, channel, thumbnail, 9, 16, channelThumbnail, "https://www.youtube.com/shorts/$videoId", channelUrl = channelUrl, short = true, channelVerified = meta?.verified == true || hasVerifiedBadge(header))
    }
    fun removeWatchHistoryItem(item: FeedItem): Boolean {
        val token = item.feedbackToken.takeIf(String::isNotBlank) ?: return false
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val response = post(
            "$origin/youtubei/v1/feedback?key=${bootstrap.key}",
            JSONObject()
                .put("context", context("WEB", bootstrap.version))
                .put("feedbackTokens", JSONArray().put(token)),
            origin,
        )
        return response.optJSONArray("feedbackResponses")?.optJSONObject(0)?.optBoolean("isProcessed", true) != false
    }

    fun history(): List<FeedItem> = feed("history", "https://www.youtube.com/feed/history")

    /** Looks up YouTube's saved watch position even when the video was opened outside History. */
    fun historyResumePosition(videoId: String): Long = history()
        .firstOrNull { it.id == videoId }
        ?.resumePositionMs
        ?.coerceAtLeast(0L)
        ?: 0L
    fun ownChannelUrl(): String {
        require(signedIn()) { "Sign in with Google to view your account" }
        val origin = "https://www.youtube.com"
        val youHtml = get("$origin/feed/you")
        listOf(Regex("\\\"CHANNEL_ID\\\"\\s*:\\s*\\\"(UC[^\\\"]+)\\\""), Regex("/channel/(UC[A-Za-z0-9_-]+)"))
            .firstNotNullOfOrNull { it.find(youHtml)?.groupValues?.getOrNull(1) }
            ?.let { return "$origin/channel/$it" }
        val bootstrap = bootstrap(origin, "WEB")
        val accountMenu = runCatching {
            post("$origin/youtubei/v1/account/account_menu?key=${bootstrap.key}", JSONObject().put("context", context("WEB", bootstrap.version)), origin)
        }.getOrNull()
        accountMenu?.let(::findFirstChannelId)?.let { return "$origin/channel/$it" }
        accountMenu?.let { findString(it, "channelHandle") }?.trim()?.takeIf { it.startsWith("@") }
            ?.let { return "$origin/$it" }
        val guide = post("$origin/youtubei/v1/guide?key=${bootstrap.key}", JSONObject().put("context", context("WEB", bootstrap.version)), origin)
        val channelId = findOwnChannelId(guide) ?: findFirstChannelId(guide) ?: error("YouTube did not expose the signed-in channel")
        return "$origin/channel/$channelId"
    }
    fun yourVideos(): List<FeedItem> {
        val youHtml = runCatching { get("https://www.youtube.com/feed/you") }.getOrDefault("")
        runCatching {
            val data = initialData(youHtml)
            findSectionItems(data, "Your videos")
        }.getOrDefault(emptyList()).takeIf { it.isNotEmpty() }?.let { return it }
        val htmlChannelId = listOf(
            Regex("\\\"CHANNEL_ID\\\"\\s*:\\s*\\\"(UC[^\\\"]+)\\\""),
            Regex("/channel/(UC[A-Za-z0-9_-]+)")
        ).firstNotNullOfOrNull { it.find(youHtml)?.groupValues?.getOrNull(1) }
        if (htmlChannelId != null) return feed("your videos", "https://www.youtube.com/channel/$htmlChannelId/videos")
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val accountMenu = runCatching {
            post("$origin/youtubei/v1/account/account_menu?key=${bootstrap.key}", JSONObject().put("context", context("WEB", bootstrap.version)), origin)
        }.getOrNull()
        val handle = accountMenu?.let { findString(it, "channelHandle") }?.trim()?.takeIf { it.startsWith("@") }
        if (handle != null) return feed("your videos", "$origin/$handle/videos")
        val guide = post("$origin/youtubei/v1/guide?key=${bootstrap.key}", JSONObject().put("context", context("WEB", bootstrap.version)), origin)
        val channelId = findOwnChannelId(guide) ?: error("YouTube did not expose the signed-in channel")
        return feed("your videos", "$origin/channel/$channelId/videos")
    }
    fun library(): List<FeedItem> {
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val collected = linkedMapOf<String, FeedItem>()
        fun collectPlaylists(root: JSONObject) {
            parseItems(root)
                .filter { it.playlist && it.id.removePrefix("VL") != "YS" }
                .forEach { item ->
                    val normId = item.id.removePrefix("VL")
                    collected.putIfAbsent(normId, item.copy(id = normId))
                }
        }
        // 1. Fetch FEplaylist_aggregation and follow its continuations
        var page = post(
            "$origin/youtubei/v1/browse?key=${bootstrap.key}",
            JSONObject().put("context", context("WEB", bootstrap.version)).put("browseId", "FEplaylist_aggregation"),
            origin,
        )
        collectPlaylists(page)
        var token = findNextContinuationToken(page, null)
        var pages = 1
        while (!token.isNullOrBlank() && pages < 6) {
            val next = runCatching {
                post(
                    "$origin/youtubei/v1/browse?key=${bootstrap.key}",
                    JSONObject().put("context", context("WEB", bootstrap.version)).put("continuation", token),
                    origin,
                )
            }.getOrNull() ?: break
            collectPlaylists(next)
            token = findNextContinuationToken(next, token)
            pages++
        }
        // 2. Also check FElibrary ("You") in case some playlists or WL only appear there
        runCatching {
            post(
                "$origin/youtubei/v1/browse?key=${bootstrap.key}",
                JSONObject()
                    .put("context", context("WEB", bootstrap.version))
                    .put("browseId", "FElibrary")
                    .put("params", "KgN5b3U="),
                origin,
            )
        }.onSuccess(::collectPlaylists)
        // 3. Also merge YT Music playlists (FEmusic_liked_playlists) so all account playlists appear
        runCatching {
            val musicOrigin = "https://music.youtube.com"
            val musicBoot = bootstrap(musicOrigin, "WEB_REMIX")
            val musicRes = post(
                "$musicOrigin/youtubei/v1/browse?key=${musicBoot.key}",
                JSONObject()
                    .put("context", context("WEB_REMIX", musicBoot.version))
                    .put("browseId", "FEmusic_liked_playlists"),
                musicOrigin,
            )
            parseItems(musicRes)
                .filter { it.playlist && it.id.removePrefix("VL") !in setOf("YS", "SE", "LM") }
                .forEach { item ->
                    val normId = item.id.removePrefix("VL")
                    collected.putIfAbsent(normId, item.copy(id = normId))
                }
        }

        val fetched = collected.values.toList()
        val hasWl = collected.containsKey("WL")
        val items = if (hasWl) fetched else {
            val wlThumb = runCatching { playlistPage("WL") }.getOrNull()?.items?.firstOrNull()?.thumbnail.orEmpty()
                .let { if (it.isNotBlank()) highResolutionPlaylistArtwork(it) else "" }
            val wlItem = FeedItem(
                id = "WL",
                title = "Watch later",
                subtitle = "Playlist",
                thumbnail = wlThumb,
                thumbnailWidth = 16,
                thumbnailHeight = 9,
                channelThumbnail = "",
                url = "https://www.youtube.com/playlist?list=WL",
                playlist = true,
            )
            listOf(wlItem) + fetched
        }
        accountPlaylistIds.clear()
        accountPlaylistIds.addAll(items.filter { it.playlist }.map { it.id.removePrefix("VL") })
        AppLog.event("playlist library ${items.joinToString(" | ") { "${it.title}=${it.id}" }}")
        return items
    }

    fun createPlaylist(title: String, privacy: String = "PRIVATE"): String {
        require(signedIn()) { "Sign in again to create playlists" }
        require(title.isNotBlank()) { "Enter a playlist name" }
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val response = post("$origin/youtubei/v1/playlist/create?key=${bootstrap.key}", JSONObject()
            .put("context", context("WEB", bootstrap.version))
            .put("title", title.trim())
            .put("privacyStatus", privacy), origin)
        return response.optString("playlistId").takeIf(String::isNotBlank)
            ?: findString(response, "playlistId")
            ?: error("YouTube did not return the new playlist")
    }

    fun addVideoToPlaylist(playlistId: String, videoId: String) {
        require(signedIn()) { "Sign in again to save videos" }
        require(videoId.length == 11) { "Invalid video" }
        val normalizedId = playlistId.removePrefix("VL")
        require(normalizedId.isNotBlank()) { "Invalid playlist" }
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        post("$origin/youtubei/v1/browse/edit_playlist?key=${bootstrap.key}", JSONObject()
            .put("context", context("WEB", bootstrap.version))
            .put("playlistId", normalizedId)
            .put("actions", JSONArray().put(JSONObject()
                .put("action", "ACTION_ADD_VIDEO")
                .put("addedVideoId", videoId))), origin)
    }

    fun deletePlaylist(playlistId: String) {
        require(signedIn()) { "Sign in again to delete playlists" }
        val normalizedId = playlistId.removePrefix("VL")
        require(normalizedId.isNotBlank()) { "Invalid playlist" }
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        post("$origin/youtubei/v1/playlist/delete?key=${bootstrap.key}", JSONObject()
            .put("context", context("WEB", bootstrap.version))
            .put("playlistId", normalizedId), origin)
    }

    fun removeVideoFromPlaylist(playlistId: String, setVideoId: String) {
        require(signedIn()) { "Sign in again to edit playlists" }
        val normalizedId = playlistId.removePrefix("VL")
        require(normalizedId.isNotBlank() && setVideoId.isNotBlank()) { "YouTube did not provide permission to remove this video" }
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        post("$origin/youtubei/v1/browse/edit_playlist?key=${bootstrap.key}", JSONObject()
            .put("context", context("WEB", bootstrap.version))
            .put("playlistId", normalizedId)
            .put("actions", JSONArray().put(JSONObject()
                .put("action", "ACTION_REMOVE_VIDEO")
                .put("setVideoId", setVideoId))), origin)
    }

    fun playlistVideos(playlistId: String, seedVideoId: String? = null): List<FeedItem> = playlistPage(playlistId, seedVideoId).items

    fun playlistPage(playlistId: String, seedVideoId: String? = null, showUnavailable: Boolean = true): PlaylistPage {
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val normalizedId = playlistId.removePrefix("VL")
        if (normalizedId.startsWith("RD")) {
            val resolvedSeed = seedVideoId?.takeIf { it.length == 11 && !it.startsWith("RD") }
                ?: if (normalizedId.startsWith("RDAMVM") && normalizedId.length >= 17) normalizedId.removePrefix("RDAMVM").take(11)
                else if (normalizedId.length == 13) normalizedId.removePrefix("RD")
                else null
            val body = JSONObject()
                .put("context", context("WEB", bootstrap.version))
                .put("playlistId", normalizedId)
            if (!resolvedSeed.isNullOrBlank()) {
                body.put("videoId", resolvedSeed)
            }
            val nextResponse = runCatching {
                post(
                    "$origin/youtubei/v1/next?key=${bootstrap.key}",
                    body,
                    origin,
                )
            }.getOrNull()
            val panel = nextResponse?.optJSONObject("contents")?.optJSONObject("twoColumnWatchNextResults")
                ?.optJSONObject("playlist")?.optJSONObject("playlist")
            val playlistContents = panel?.optJSONArray("contents")
            val mixItems = if (playlistContents != null) parsePlaylistVideos(playlistContents)
                else if (panel != null) parsePlaylistVideos(panel)
                else if (nextResponse != null) parsePlaylistVideos(nextResponse)
                else emptyList()
            if (mixItems.isNotEmpty()) {
                val orderedItems = if (!resolvedSeed.isNullOrBlank()) {
                    val seedIndex = mixItems.indexOfFirst { it.id == resolvedSeed }
                    if (seedIndex > 0) {
                        listOf(mixItems[seedIndex]) + mixItems.filterIndexed { idx, _ -> idx != seedIndex }
                    } else if (seedIndex == -1) {
                        val cached = videoDetails(resolvedSeed)
                        if (cached != null) {
                            listOf(
                                FeedItem(
                                    id = resolvedSeed,
                                    title = cached.title,
                                    subtitle = cached.author,
                                    thumbnail = "https://i.ytimg.com/vi/$resolvedSeed/hqdefault.jpg",
                                    thumbnailWidth = 16,
                                    thumbnailHeight = 9,
                                    channelThumbnail = cached.authorAvatar,
                                    url = "https://www.youtube.com/watch?v=$resolvedSeed",
                                    channelUrl = cached.authorUrl,
                                )
                            ) + mixItems
                        } else mixItems
                    } else mixItems
                } else mixItems
                val title = text(panel?.opt("title")) ?: "Mix"
                AppLog.event("playlist next mix id=$normalizedId seed=$resolvedSeed title=$title items=${orderedItems.size}")
                return PlaylistPage(
                    orderedItems.distinctBy { it.id },
                    editable = false,
                    deletable = false,
                    title = title,
                    thumbnail = orderedItems.firstOrNull()?.thumbnail.orEmpty(),
                )
            }
        }
        val browseBody = JSONObject()
            .put("context", context("WEB", bootstrap.version))
            .put("browseId", "VL$normalizedId")
        if (showUnavailable) browseBody.put("params", "wgYCCAA=")
        else browseBody.put("params", "wgYCCAE=")
        var page = post("$origin/youtubei/v1/browse?key=${bootstrap.key}", browseBody, origin)
        val initialPage = page
        val playlistHeader = findObject(initialPage, "playlistHeaderRenderer")?.optJSONObject("playlistHeaderRenderer")
        val playlistMetadata = findObject(initialPage, "playlistMetadataRenderer")?.optJSONObject("playlistMetadataRenderer")
        val pageTitle = text(playlistHeader?.opt("title"))
            ?: playlistMetadata?.optString("title")?.takeIf(String::isNotBlank)
            ?: "YouTube playlist"
        val pageSubtitle = text(playlistHeader?.opt("ownerText"))
            ?: text(playlistHeader?.opt("shortBylineText"))
            ?: ""
        val pageHeader = findObject(initialPage, "pageHeaderViewModel")?.optJSONObject("pageHeaderViewModel")
        val pageThumbnail = (findThumbnail(playlistHeader?.opt("playlistHeaderBanner"))
            ?: findThumbnail(playlistHeader?.opt("heroPlaylistThumbnail"))
            ?: findThumbnail(pageHeader?.opt("heroImage")))
            ?.let(::highResolutionPlaylistArtwork)
            ?: ""
        var editable = findBoolean(page, "isEditable") == true || normalizedId in accountPlaylistIds
        var deletable = editable && normalizedId.startsWith("PL")
        var items = parseRegularPlaylistVideos(page).toMutableList()
        if (items.isEmpty() && normalizedId == "LL") {
            val richGrid = findObject(page, "richGridRenderer")?.optJSONObject("richGridRenderer")
            items = richGrid?.let(::parsePlaylistVideos).orEmpty().toMutableList()
            AppLog.event("liked videos rich grid items=${items.size}")
            if (items.isEmpty()) {
                // Liked Videos can initially return only its private playlist shell. The
                // official playlist reload command asks for the unavailable-items view;
                // that response contains the actual video lockups for the signed-in user.
                val reloaded = runCatching {
                    post(
                        "$origin/youtubei/v1/browse?key=${bootstrap.key}",
                        JSONObject()
                            .put("context", context("WEB", bootstrap.version))
                            .put("browseId", "VLLL")
                            .put("params", "wgYCCAA="),
                        origin,
                    )
                }.onFailure { AppLog.failure("liked videos unavailable-items reload", it) }.getOrNull()
                if (reloaded != null) {
                    val reloadedItems = parseRegularPlaylistVideos(reloaded)
                        .ifEmpty { parsePlaylistVideos(reloaded) }
                    if (reloadedItems.isNotEmpty()) {
                        page = reloaded
                        items += reloadedItems
                    }
                    AppLog.event("liked videos unavailable-items reload items=${reloadedItems.size}")
                }
            }
        }
        AppLog.event("playlist browse id=$normalizedId items=${items.size} continuation=${findPlaylistContinuationToken(page) != null}")
        if (items.isEmpty() && normalizedId == "YS") {
            val mobileCandidates = listOf(
                Triple("ANDROID", "20.05.35", "3"),
                Triple("MWEB", bootstrap.version, "2"),
            )
            for ((clientName, version, clientId) in mobileCandidates) {
                val mobile = runCatching {
                    postAuthenticatedClient(
                        "$origin/youtubei/v1/browse?key=${bootstrap.key}",
                        JSONObject().put("context", if (clientName == "ANDROID") {
                            context(clientName, version).also { context -> context.getJSONObject("client")
                                .put("androidSdkVersion", 34).put("platform", "MOBILE").put("clientScreen", "PLAYLIST") }
                        } else context(clientName, version)).put("browseId", "VLYS"),
                        origin, clientId, version,
                        if (clientName == "ANDROID") "com.google.android.youtube/$version (Linux; U; Android 14) gzip" else UA,
                    )
                }.onFailure { AppLog.failure("saved shorts $clientName browse", it) }.getOrNull()
                if (mobile != null) {
                    val mobileItems = parseRegularPlaylistVideos(mobile)
                    AppLog.event("saved shorts client=$clientName items=${mobileItems.size}")
                    items += mobileItems
                    if (items.isNotEmpty()) break
                }
            }
        }
        if (items.isEmpty() && normalizedId == "YS") {
            val mobileHtml = runCatching { initialData(get("https://m.youtube.com/playlist?list=YS&hl=en")) }
                .onFailure { AppLog.failure("saved shorts MWEB HTML", it) }.getOrNull()
            if (mobileHtml != null) {
                val mobileItems = parseRegularPlaylistVideos(mobileHtml)
                AppLog.event("saved shorts MWEB HTML items=${mobileItems.size}")
                items += mobileItems
            }
        }
        if (items.isEmpty()) {
            val direct = runCatching {
                post("$origin/youtubei/v1/browse?key=${bootstrap.key}", JSONObject()
                    .put("context", context("WEB", bootstrap.version))
                    .put("browseId", normalizedId), origin)
            }.getOrNull()
            if (direct != null) {
                val directItems = parseRegularPlaylistVideos(direct)
                AppLog.event("playlist direct browse id=$normalizedId items=${directItems.size}")
                items += directItems
            }
        }
        if (items.isEmpty()) {
            val remixItems = runCatching { musicPlaylistVideos(normalizedId) }
                .onFailure { AppLog.failure("playlist WEB_REMIX fallback id=$normalizedId", it) }
                .getOrDefault(emptyList())
            AppLog.event("playlist WEB_REMIX fallback id=$normalizedId items=${remixItems.size}")
            items += remixItems
        }
        if (items.isEmpty()) {
            val html = get("$origin/playlist?list=${URLEncoder.encode(normalizedId, "UTF-8")}&hl=en")
            val htmlData = runCatching { initialData(html) }
                .onFailure { AppLog.failure("playlist authenticated HTML id=$normalizedId", it) }
                .getOrNull()
            if (htmlData != null) {
                page = htmlData
                editable = editable || findBoolean(htmlData, "isEditable") == true
                deletable = deletable || (findBoolean(htmlData, "isEditable") == true && normalizedId.startsWith("PL"))
                items = parseRegularPlaylistVideos(htmlData).toMutableList()
                AppLog.event("playlist authenticated HTML id=$normalizedId bytes=${html.length} items=${items.size} continuation=${findPlaylistContinuationToken(page) != null}")
            }
        }
        // Watch Later is editable even when the current renderer generation omits the
        // old top-level isEditable bit. Only expose row removal when YouTube supplied
        // the membership token required by ACTION_REMOVE_VIDEO.
        editable = editable || normalizedId in accountPlaylistIds || (normalizedId == "WL" && items.any { it.setVideoId.isNotBlank() })
        deletable = deletable || (editable && normalizedId.startsWith("PL"))
        return PlaylistPage(
            items.distinctBy { item -> item.setVideoId.ifBlank { item.id } },
            editable,
            deletable,
            title = pageTitle,
            subtitle = pageSubtitle,
            thumbnail = pageThumbnail,
            continuation = findRegularPlaylistContinuationToken(page).takeIf { items.isNotEmpty() },
        )
    }

    fun playlistContinuation(token: String): PlaylistPage {
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val response = post(
            "$origin/youtubei/v1/browse?key=${bootstrap.key}",
            JSONObject().put("context", context("WEB", bootstrap.version)).put("continuation", token),
            origin,
        )
        val items = parseRegularPlaylistVideos(response)
        val next = findRegularPlaylistContinuationToken(response, token)
        AppLog.event("playlist continuation items=${items.size} hasMore=${next != null}")
        return PlaylistPage(items, editable = false, deletable = false, continuation = next)
    }

    private fun parsePlaylistVideos(root: Any?): List<FeedItem> {
        val output = linkedMapOf<String, FeedItem>()
        walkFeedRenderers(root) { renderer ->
            val type = renderer.optString("_materialytRendererType")
            val parsed = parseItems(JSONObject().put(type, renderer)).firstOrNull { !it.playlist && !it.channel && it.id.length == 11 }
                ?: return@walkFeedRenderers
            val short = type == "reelItemRenderer" || renderer.optString("contentType") == "LOCKUP_CONTENT_TYPE_SHORT" ||
                findStringNearKey(renderer, "url", "/shorts/") != null || findObject(renderer, "reelWatchEndpoint") != null ||
                findStringNearKey(renderer, "webPageType", "SHORTS") != null || findStringNearKey(renderer, "iconType", "SHORTS") != null
            val candidate = parsed.copy(
                short = short,
                setVideoId = renderer.optString("setVideoId")
                    .ifBlank { findString(renderer, "setVideoId").orEmpty() }
                    .ifBlank { findString(renderer, "playlistSetVideoId").orEmpty() },
                url = if (short) "https://www.youtube.com/shorts/${parsed.id}" else parsed.url,
            )
            val previous = output[parsed.id]
            if (previous == null || previous.setVideoId.isBlank() && candidate.setVideoId.isNotBlank()) output[parsed.id] = candidate
        }
        return output.values.toList()
    }

    private fun parseRegularPlaylistVideos(root: Any?): List<FeedItem> {
        val candidates = listOfNotNull(
            findObject(root, "playlistVideoListRenderer")
                ?.optJSONObject("playlistVideoListRenderer")?.optJSONArray("contents"),
            findObject(root, "playlistVideoListContinuation")
                ?.optJSONObject("playlistVideoListContinuation")?.optJSONArray("contents"),
            findObject(root, "appendContinuationItemsAction")
                ?.optJSONObject("appendContinuationItemsAction")?.optJSONArray("continuationItems"),
            findObject(root, "reloadContinuationItemsCommand")
                ?.optJSONObject("reloadContinuationItemsCommand")?.optJSONArray("continuationItems"),
        )
        val list = candidates.firstOrNull { candidate ->
            (0 until candidate.length()).any { index ->
                val item = candidate.optJSONObject(index)
                item?.has("playlistVideoRenderer") == true || item?.has("playlistPanelVideoRenderer") == true ||
                    item?.has("lockupViewModel") == true
            }
        }
        if (list != null) return parsePlaylistVideos(list)

        // Some account-owned system playlists (notably Liked Videos) omit the
        // playlistVideoListRenderer wrapper. Collect only actual playlist-row
        // renderers instead of falling back to every video renderer on the page.
        val rows = JSONArray()
        fun collectRows(value: Any?) {
            when (value) {
                is JSONObject -> {
                    value.optJSONObject("playlistVideoRenderer")?.let {
                        rows.put(JSONObject().put("playlistVideoRenderer", it))
                    }
                    value.optJSONObject("playlistPanelVideoRenderer")?.let {
                        rows.put(JSONObject().put("playlistPanelVideoRenderer", it))
                    }
                    value.optJSONObject("lockupViewModel")?.takeIf { lockup ->
                        lockup.optString("contentId").length == 11 ||
                            findString(lockup, "videoId")?.length == 11
                    }?.let {
                        rows.put(JSONObject().put("lockupViewModel", it))
                    }
                    value.keys().forEach { key ->
                        if (key != "playlistVideoRenderer" && key != "playlistPanelVideoRenderer" && key != "lockupViewModel") collectRows(value.opt(key))
                    }
                }
                is JSONArray -> for (index in 0 until value.length()) collectRows(value.opt(index))
            }
        }
        collectRows(root)
        return parsePlaylistVideos(rows)
    }

    private fun findRegularPlaylistContinuationToken(root: Any?, previous: String? = null): String? {
        val scoped = listOfNotNull(
            findObject(root, "playlistVideoListRenderer")?.optJSONObject("playlistVideoListRenderer"),
            findObject(root, "playlistVideoListContinuation")?.optJSONObject("playlistVideoListContinuation"),
            findObject(root, "appendContinuationItemsAction")?.optJSONObject("appendContinuationItemsAction"),
            findObject(root, "reloadContinuationItemsCommand")?.optJSONObject("reloadContinuationItemsCommand"),
        )
        return scoped.asSequence().mapNotNull { findNextContinuationToken(it, previous) }.firstOrNull()
            ?: findNextContinuationToken(root, previous)
    }

    private fun findPlaylistContinuationToken(value: Any?): String? = when (value) {
        is JSONObject -> {
            value.optJSONObject("continuationItemRenderer")
                ?.optJSONObject("continuationEndpoint")
                ?.let { endpoint ->
                    endpoint.optJSONObject("continuationCommand")?.optString("token")
                        ?.takeIf(String::isNotBlank)
                        ?: endpoint.optJSONObject("commandExecutorCommand")
                            ?.let { findString(it, "token") }
                }
                ?: value.keys().asSequence().mapNotNull { findPlaylistContinuationToken(value.opt(it)) }.firstOrNull()
        }
        is JSONArray -> (0 until value.length()).asSequence().mapNotNull { findPlaylistContinuationToken(value.opt(it)) }.firstOrNull()
        else -> null
    }
    fun search(query: String): List<FeedItem> {
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val data = post("$origin/youtubei/v1/search?key=${bootstrap.key}&prettyPrint=false", JSONObject()
            .put("context", context("WEB", bootstrap.version)).put("query", query), origin)
        activeSearchQuery = query
        searchToken = findContinuationToken(data)
        return parseItems(data)
    }

    fun searchContinuation(query: String): List<FeedItem> {
        if (activeSearchQuery != query) return emptyList()
        val token = searchToken ?: return emptyList()
        return try {
            val origin = "https://www.youtube.com"
            val bootstrap = bootstrap(origin, "WEB")
            val data = post("$origin/youtubei/v1/search?key=${bootstrap.key}&prettyPrint=false", JSONObject()
                .put("context", context("WEB", bootstrap.version)).put("continuation", token), origin)
            val next = findContinuationToken(data)
            searchToken = if (next != token) next else null
            parseItems(data).distinctBy { it.id }
        } catch (error: Throwable) {
            AppLog.failure("searchContinuation", error)
            emptyList()
        }
    }

    fun channelPosts(channelUrl: String): List<CommunityPost> = channelPostsPage(channelUrl).first

    fun communityPostById(postId: String): Triple<CommunityPost, String, String>? {
        val data = initialData(get("https://www.youtube.com/post/$postId?hl=en"))
        val post = parseCommunityPosts(data).firstOrNull { it.id == postId }
            ?: parseCommunityPosts(data).firstOrNull()
            ?: return null
        val renderer = findObject(data, "backstagePostRenderer")?.optJSONObject("backstagePostRenderer")
            ?: findObject(data, "postRenderer")?.optJSONObject("postRenderer")
        val author = renderer?.let { text(it.opt("authorText")) }.orEmpty()
        val avatar = post.avatar
        return Triple(post, author, avatar)
    }

    fun subscriptionsFeed(continuation: String? = null): RelatedVideoPage {
        require(signedIn()) { "Sign in to view subscriptions" }
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val body = JSONObject().put("context", context("WEB", bootstrap.version))
        if (!continuation.isNullOrBlank()) body.put("continuation", continuation)
        else body.put("browseId", "FEsubscriptions")
        val response = post("$origin/youtubei/v1/browse?key=${bootstrap.key}", body, origin)
        return RelatedVideoPage(
            items = parseItems(response),
            continuation = findNextContinuationToken(response, continuation),
        )
    }

    fun subscribedChannels(): List<FeedItem> {
        require(signedIn()) { "Sign in to view subscribed channels" }
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val response = post(
            "$origin/youtubei/v1/browse?key=${bootstrap.key}",
            JSONObject().put("context", context("WEB", bootstrap.version)).put("browseId", "FEchannels"),
            origin,
        )
        return parseItems(response).filter { it.channel }.distinctBy { it.id }
    }

    fun unseenNotificationCount(): Int {
        if (!signedIn()) return 0
        return runCatching {
            val origin = "https://www.youtube.com"
            val bootstrap = bootstrap(origin, "WEB")
            val response = post(
                "$origin/youtubei/v1/notification/get_unseen_count?key=${bootstrap.key}",
                JSONObject().put("context", context("WEB", bootstrap.version)),
                origin,
            )
            val direct = response.optInt("unseenCount", -1)
            if (direct >= 0) return@runCatching direct
            findString(response, "unseenCount")?.toIntOrNull()
                ?: findObject(response, "updateNotificationsUnseenCountAction")
                    ?.optJSONObject("updateNotificationsUnseenCountAction")
                    ?.optInt("unseenCount", 0)
                ?: 0
        }.getOrDefault(0)
    }

    fun notifications(continuation: String? = null): NotificationPage {
        require(signedIn()) { "Sign in to view notifications" }
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val body = JSONObject().put("context", context("WEB", bootstrap.version))
        if (!continuation.isNullOrBlank()) body.put("continuation", continuation)
        else body.put("browseId", "FEnotifications_inbox")
        val response = post("$origin/youtubei/v1/browse?key=${bootstrap.key}", body, origin)
        return parseNotificationPage(response, continuation)
    }

    fun musicNotifications(continuation: String? = null): NotificationPage {
        require(signedIn()) { "Sign in to view notifications" }
        val origin = "https://music.youtube.com"
        val bootstrap = bootstrap(origin, "WEB_REMIX")
        val clientVer = "7.01.05"
        val mobileContext = JSONObject().put(
            "client",
            JSONObject()
                .put("clientName", "ANDROID_MUSIC")
                .put("clientVersion", clientVer)
                .put("androidSdkVersion", 35)
                .put("hl", "en")
                .put("gl", "US"),
        )
        fun callBrowse(browseId: String?): JSONObject {
            val body = JSONObject().put("context", mobileContext)
            if (!continuation.isNullOrBlank()) body.put("continuation", continuation)
            else if (!browseId.isNullOrBlank()) body.put("browseId", browseId)
            val request = Request.Builder()
                .url("$origin/youtubei/v1/browse?key=${bootstrap.key}&prettyPrint=false")
                .header("Content-Type", "application/json")
                .apply {
                    val cookie = cookies(origin)
                    if (cookie.isNotBlank()) header("Cookie", cookie)
                    authorization(origin)?.let { header("Authorization", it) }
                    header("X-Goog-AuthUser", sessionIndices[origin] ?: "0")
                    delegatedSessionIds[origin]?.takeIf { it.isNotBlank() }?.let { header("X-Goog-PageId", it) }
                    header("User-Agent", "com.google.android.apps.youtube.music/$clientVer (Linux; U; Android 15; gzip)")
                    header("X-Youtube-Client-Name", "26")
                    header("X-Youtube-Client-Version", clientVer)
                    visitorData[origin]?.let { header("X-Goog-Visitor-Id", it) }
                }
                .post(body.toString().toRequestBody(jsonType))
                .build()
            return client.newCall(request).execute().use { res ->
                val raw = res.body?.string().orEmpty()
                if (!res.isSuccessful) {
                    AppLog.event("ANDROID_MUSIC browse=$browseId HTTP ${res.code} body=${raw.take(300)}")
                    error("YT Music notifications HTTP ${res.code}")
                }
                JSONObject(raw)
            }
        }
        val response = if (!continuation.isNullOrBlank()) {
            runCatching { callBrowse(null) }.getOrNull()
        } else {
            runCatching { callBrowse("FEmusic_activity") }
                .recoverCatching { callBrowse("FEmusic_notifications") }
                .recoverCatching { callBrowse("FEnotifications_inbox") }
                .getOrNull()
        }
        return if (response != null) parseNotificationPage(response, continuation, isMusic = true)
        else notifications(continuation)
    }

    private fun parseNotificationPage(response: JSONObject, continuation: String?, isMusic: Boolean = false): NotificationPage {
        val out = mutableListOf<YouTubeNotification>()
        val seen = linkedSetOf<String>()
        fun walk(node: Any?) {
            when (node) {
                is JSONObject -> {
                    val nr = node.optJSONObject("notificationRenderer")
                        ?: node.optJSONObject("musicNotificationRenderer")
                    if (nr != null) {
                        val rawMessage = (text(nr.opt("shortMessage"))
                            ?: text(nr.opt("title"))
                            ?: text(nr.opt("message"))
                            ?: text(nr.opt("text"))).orEmpty().trim()
                        val sentTime = text(nr.opt("sentTimeText")).orEmpty().trim()
                        val extraText = (text(nr.opt("subtitle"))
                            ?: text(nr.opt("bodyText"))
                            ?: text(nr.opt("secondaryText"))).orEmpty().trim()
                        val longMessage = text(nr.opt("longMessage")).orEmpty().trim()
                        val a11yLabel = (nr.optJSONObject("shortMessage")?.optJSONObject("accessibility")?.optJSONObject("accessibilityData")?.optString("label")
                            ?: nr.optJSONObject("accessibility")?.optJSONObject("accessibilityData")?.optString("label")).orEmpty().trim()
                        val message = when {
                            longMessage.isNotBlank() && longMessage.length > rawMessage.length && longMessage.contains(rawMessage, ignoreCase = true) -> longMessage
                            extraText.isNotBlank() && extraText != sentTime && !rawMessage.contains(extraText, ignoreCase = true) -> {
                                if (extraText.first().isLowerCase()) "$rawMessage $extraText" else "$rawMessage • $extraText"
                            }
                            a11yLabel.isNotBlank() && a11yLabel.contains("subscrib", ignoreCase = true) && !rawMessage.contains("subscrib", ignoreCase = true) -> {
                                a11yLabel.removeSuffix(sentTime).trim().trimEnd('.', ',', ';', ' ')
                            }
                            rawMessage.isNotBlank() &&
                                nr.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")?.optString("browseId")?.startsWith("UC") == true &&
                                nr.optJSONObject("videoThumbnail") == null &&
                                nr.optJSONObject("foregroundThumbnail") == null &&
                                !listOf("subscrib", "inscrev", "inscrit", "live", "stream", "upload", "post", "comment", "repl", "mention", "like", "shared").any { rawMessage.contains(it, ignoreCase = true) } ->
                                "$rawMessage subscribed to you"
                            else -> rawMessage
                        }
                        val read = nr.optBoolean("read", true)
                        val avatar = (findThumbnail(nr.opt("thumbnail"))
                            ?: findThumbnail(nr.opt("authorThumbnail"))).orEmpty()
                        val videoThumb = (findThumbnail(nr.opt("videoThumbnail"))
                            ?: findThumbnail(nr.opt("foregroundThumbnail"))).orEmpty()
                        val nav = nr.optJSONObject("navigationEndpoint")
                            ?: nr.optJSONObject("onTap")
                        val watchId = (nav?.optJSONObject("watchEndpoint")?.optString("videoId")
                            ?: findString(nav, "videoId"))?.takeIf { it.length == 11 }
                        val shortId = nav?.optJSONObject("reelWatchEndpoint")?.optString("videoId")?.takeIf { it.length == 11 }
                        val postId = nav?.optJSONObject("getCommentsFromInboxCommand")?.optString("postId")?.takeIf(String::isNotBlank)
                        val browseId = (nav?.optJSONObject("browseEndpoint")?.optString("browseId")
                            ?: findString(nav, "browseId")).orEmpty()
                        val channelId = browseId.takeIf { it.startsWith("UC") }
                        val playlistId = browseId.takeIf {
                            it.startsWith("VL") || it.startsWith("PL") || it.startsWith("MPRE")
                        }?.removePrefix("VL")
                            ?: nav?.optJSONObject("watchPlaylistEndpoint")?.optString("playlistId")?.takeIf(String::isNotBlank)
                        val (type, targetId, targetUrl) = when {
                            shortId != null -> Triple(NotificationTargetType.SHORT, shortId, "https://www.youtube.com/shorts/$shortId")
                            watchId != null -> Triple(
                                NotificationTargetType.VIDEO,
                                watchId,
                                if (isMusic) "https://music.youtube.com/watch?v=$watchId" else "https://www.youtube.com/watch?v=$watchId",
                            )
                            postId != null -> Triple(NotificationTargetType.POST, postId, "https://www.youtube.com/post/$postId")
                            channelId != null -> Triple(
                                NotificationTargetType.CHANNEL,
                                channelId,
                                if (isMusic) "https://music.youtube.com/channel/$channelId" else "https://www.youtube.com/channel/$channelId",
                            )
                            playlistId != null -> Triple(
                                NotificationTargetType.CHANNEL,
                                playlistId,
                                "https://music.youtube.com/playlist?list=$playlistId",
                            )
                            else -> Triple(null, "", "")
                        }
                        if (type != null && message.isNotBlank()) {
                            val recordClickAction = nr.optJSONObject("recordClickEndpoint")
                                ?.optJSONObject("recordNotificationInteractionsEndpoint")
                                ?.optString("serializedInteractionsRequest")
                                ?.takeIf(String::isNotBlank)
                            val menuActions = mutableListOf<NotificationMenuAction>()
                            var hideAction: String? = null
                            nr.optJSONObject("contextualMenu")
                                ?.optJSONObject("menuRenderer")
                                ?.optJSONArray("items")
                                ?.let { arr ->
                                    for (idx in 0 until arr.length()) {
                                        val svc = arr.optJSONObject(idx)?.optJSONObject("menuServiceItemRenderer") ?: continue
                                        val label = text(svc.opt("text")).orEmpty().ifBlank { "Option" }
                                        val icon = svc.optJSONObject("icon")?.optString("iconType").orEmpty()
                                        val endpoint = svc.optJSONObject("serviceEndpoint")
                                        val recToken = endpoint
                                            ?.optJSONObject("recordNotificationInteractionsEndpoint")
                                            ?.optString("serializedInteractionsRequest")
                                            ?.takeIf(String::isNotBlank)
                                        val optOutToken = endpoint
                                            ?.optJSONObject("notificationOptOutEndpoint")
                                            ?.optString("serializedOptOut")
                                            ?.takeIf(String::isNotBlank)
                                        if (hideAction == null && recToken != null && (icon == "VISIBILITY_OFF" || idx == 0)) {
                                            hideAction = recToken
                                        }
                                        if (recToken != null || optOutToken != null) {
                                            menuActions += NotificationMenuAction(
                                                label = label,
                                                iconType = icon,
                                                recordInteractionsRequest = recToken,
                                                serializedOptOut = optOutToken,
                                            )
                                        }
                                    }
                                }
                            val key = "${type.name}:${targetId}:${sentTime}:${message.hashCode()}"
                            if (seen.add(key)) {
                                out += YouTubeNotification(
                                    id = key,
                                    message = message,
                                    sentTime = sentTime,
                                    avatar = avatar,
                                    videoThumbnail = videoThumb,
                                    read = read,
                                    targetType = type,
                                    targetId = targetId,
                                    targetUrl = targetUrl,
                                    recordClickAction = recordClickAction,
                                    hideAction = hideAction,
                                    menuActions = menuActions,
                                )
                            }
                        }
                    }
                    node.keys().forEach { walk(node.opt(it)) }
                }
                is JSONArray -> for (i in 0 until node.length()) walk(node.opt(i))
            }
        }
        walk(response)
        if (isMusic && out.isEmpty()) {
            // Some ANDROID_MUSIC activity feeds return musicResponsiveListItemRenderer entries
            parseItems(response).forEach { item ->
                val type = if (item.channel || item.playlist) NotificationTargetType.CHANNEL else NotificationTargetType.VIDEO
                val key = "${type.name}:${item.id}:${item.published}:${item.title.hashCode()}"
                if (seen.add(key)) {
                    out += YouTubeNotification(
                        id = key,
                        message = listOf(item.title, item.subtitle).filter(String::isNotBlank).joinToString(" • "),
                        sentTime = item.published,
                        avatar = item.channelThumbnail.ifBlank { item.thumbnail },
                        videoThumbnail = item.thumbnail,
                        read = true,
                        targetType = type,
                        targetId = item.id,
                        targetUrl = item.url,
                    )
                }
            }
        }
        return NotificationPage(out, findNextContinuationToken(response, continuation))
    }

    fun recordNotificationInteraction(serializedRequest: String) {
        if (!signedIn() || serializedRequest.isBlank()) return
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        post(
            "$origin/youtubei/v1/notification/record_interactions?key=${bootstrap.key}",
            JSONObject()
                .put("context", context("WEB", bootstrap.version))
                .put("serializedInteractionsRequest", serializedRequest),
            origin,
        )
    }

    fun optOutNotification(serializedOptOut: String) {
        if (!signedIn() || serializedOptOut.isBlank()) return
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        post(
            "$origin/youtubei/v1/notification/opt_out?key=${bootstrap.key}",
            JSONObject()
                .put("context", context("WEB", bootstrap.version))
                .put("serializedOptOut", serializedOptOut),
            origin,
        )
    }

    fun sendFeedback(feedbackToken: String, origin: String = "https://www.youtube.com", clientName: String = "WEB"): Boolean {
        if (!signedIn() || feedbackToken.isBlank()) return false
        val bootstrap = bootstrap(origin, clientName)
        val response = post(
            "$origin/youtubei/v1/feedback?key=${bootstrap.key}",
            JSONObject()
                .put("context", context(clientName, bootstrap.version))
                .put("feedbackTokens", JSONArray().put(feedbackToken)),
            origin,
        )
        val arr = response.optJSONArray("feedbackResponses") ?: return true
        return (0 until arr.length()).any { arr.optJSONObject(it)?.optBoolean("isProcessed", true) != false }
    }

    private fun extractReportAction(node: Any?): Pair<String, String>? {
        fun findAbusePanel(cur: Any?): String? = when (cur) {
            is JSONObject -> {
                if (cur.optString("panelId") == "PAabuse_report") {
                    cur.optString("params").takeIf(String::isNotBlank)?.let { return it }
                }
                val keys = cur.keys()
                var found: String? = null
                while (keys.hasNext() && found == null) {
                    found = findAbusePanel(cur.opt(keys.next()))
                }
                found
            }
            is JSONArray -> {
                var found: String? = null
                for (i in 0 until cur.length()) {
                    found = findAbusePanel(cur.opt(i))
                    if (found != null) break
                }
                found
            }
            else -> null
        }
        findAbusePanel(node)?.let { return it to "ABUSE_PANEL" }
        val reportFormEndpoint = findObject(node, "getReportFormEndpoint")?.optJSONObject("getReportFormEndpoint")
        val reportFormParams = reportFormEndpoint?.optString("params")?.takeIf(String::isNotBlank)
        if (reportFormParams != null) return reportFormParams to "FLAG_FORM"
        val flagEndpoint = findObject(node, "flagEndpoint")?.optJSONObject("flagEndpoint")
        val flagAction = flagEndpoint?.optString("flagAction")?.takeIf(String::isNotBlank)
            ?: findString(node, "flagAction")?.takeIf(String::isNotBlank)
        if (flagAction != null) return flagAction to "FLAG_FORM"
        return null
    }

    fun fetchReportForm(params: String, flowType: String, contentId: String = ""): ReportForm {
        require(signedIn()) { "Sign in to report content" }
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        if (flowType == "FLAG_FORM") {
            val response = post(
                "$origin/youtubei/v1/flag/get_form?key=${bootstrap.key}",
                JSONObject()
                    .put("context", context("WEB", bootstrap.version))
                    .put("params", params),
                origin,
            )
            val panel = findObject(response, "optionsActionPanelRenderer")?.optJSONObject("optionsActionPanelRenderer")
            val title = text(panel?.opt("header")?.let { findObject(it, "title") ?: it })
                ?: text(panel?.opt("title"))
                ?: "Report"
            val options = mutableListOf<ReportOption>()
            fun walkOptions(node: Any?) {
                when (node) {
                    is JSONObject -> {
                        val opt = node.optJSONObject("optionSelectableItemRenderer")
                        if (opt != null) {
                            val label = text(opt.opt("text")).orEmpty()
                            val token = findString(opt.opt("submitEndpoint"), "feedbackToken")
                                ?: findString(opt, "feedbackToken")
                            if (label.isNotBlank() && !token.isNullOrBlank()) {
                                options += ReportOption(
                                    key = "FLAG_${options.size}",
                                    label = label,
                                    feedbackToken = token,
                                )
                            }
                        }
                        node.keys().forEach { walkOptions(node.opt(it)) }
                    }
                    is JSONArray -> for (i in 0 until node.length()) walkOptions(node.opt(i))
                }
            }
            walkOptions(panel ?: response)
            return ReportForm(title = title, flowType = flowType, options = options, contentId = contentId)
        }

        // Unified PAabuse_report panel + abuse_report_flow
        val response = post(
            "$origin/youtubei/v1/get_panel?key=${bootstrap.key}",
            JSONObject()
                .put("context", context("WEB", bootstrap.version))
                .put("panelId", "PAabuse_report")
                .put("params", params),
            origin,
        )
        val options = mutableListOf<ReportOption>()
        var defaultFlowKey = findString(response, "flowStateEntityKey").orEmpty()
        val flowParams = findObject(response, "abuseReportFlowState")?.optJSONObject("abuseReportFlowState")?.optString("params")
            ?: findString(response, "params")
            ?: params
        fun walkRadio(node: Any?) {
            when (node) {
                is JSONObject -> {
                    val radio = node.optJSONObject("radioButtonItemViewModel")
                    if (radio != null) {
                        val label = radio.optJSONObject("title")?.optString("content").orEmpty()
                            .ifBlank { text(radio.opt("title")).orEmpty() }
                            .ifBlank { radio.optString("accessibilityLabel") }
                        val key = radio.optString("key").ifBlank { label }
                        val flowCmd = findObject(radio, "getFlowCommand")?.optJSONObject("getFlowCommand")
                        val flowId = flowCmd?.optString("flowId")?.ifBlank { "abuse_report_flow" } ?: "abuse_report_flow"
                        val entityKey = flowCmd?.optString("flowStateEntityKey")?.ifBlank { defaultFlowKey } ?: defaultFlowKey
                        if (defaultFlowKey.isBlank() && entityKey.isNotBlank()) defaultFlowKey = entityKey
                        if (label.isNotBlank()) {
                            options += ReportOption(
                                key = key,
                                label = label,
                                flowId = flowId,
                                flowStateEntityKey = entityKey,
                                params = flowParams,
                            )
                        }
                    }
                    node.keys().forEach { walkRadio(node.opt(it)) }
                }
                is JSONArray -> for (i in 0 until node.length()) walkRadio(node.opt(i))
            }
        }
        walkRadio(response)
        val title = findObject(response, "sheetViewModel")?.optJSONObject("sheetViewModel")
            ?.optJSONObject("header")?.let { deepText(it, "content") ?: text(it) }
            ?: "Report"
        return ReportForm(title = title, flowType = "ABUSE_PANEL", options = options, contentId = contentId, flowStateEntityKey = defaultFlowKey)
    }

    fun submitReport(form: ReportForm, option: ReportOption, details: String = "") {
        require(signedIn()) { "Sign in to report content" }
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        if (form.flowType == "FLAG_FORM") {
            val token = option.feedbackToken ?: error("Missing report feedback token")
            val body = JSONObject()
                .put("context", context("WEB", bootstrap.version))
                .put("feedbackTokens", JSONArray().put(token))
            if (form.contentId.isNotBlank()) body.put("contentId", form.contentId)
            post("$origin/youtubei/v1/feedback?key=${bootstrap.key}", body, origin)
            return
        }
        val flowId = option.flowId ?: "abuse_report_flow"
        val entityKey = option.flowStateEntityKey?.takeIf(String::isNotBlank) ?: form.flowStateEntityKey
        val state = JSONObject()
            .put("params", option.params.orEmpty())
            .put("reasonKey", option.key)
            .put("navigationEnabled", true)
            .put("pageType", "REPORT_FORM_PAGE_TYPE_DIALOG")
            .put("isReportFormDirty", true)
        if (details.isNotBlank()) state.put("additionalDetails", details.take(500))
        val flowBody = JSONObject()
            .put("context", context("WEB", bootstrap.version))
            .put("flowId", flowId)
            .put("targetId", flowId)
        if (entityKey.isNotBlank()) {
            flowBody.put("flowStateEntityKey", entityKey)
            flowBody.put("flowStateEntity", JSONObject()
                .put("key", entityKey)
                .put("currentStepId", "reason_select_page_step")
                .put("abuseReportFlowState", state))
        }
        val step2 = post("$origin/youtubei/v1/flow?key=${bootstrap.key}", flowBody, origin)
        // If step 2 opened details_page_step, submit the final step
        val nextKey = findString(step2, "flowStateEntityKey")?.takeIf(String::isNotBlank) ?: entityKey
        val nextStepId = findString(step2, "currentStepId") ?: "details_page_step"
        if (nextStepId == "details_page_step") {
            val submitBody = JSONObject()
                .put("context", context("WEB", bootstrap.version))
                .put("flowId", flowId)
                .put("targetId", flowId)
            if (nextKey.isNotBlank()) {
                submitBody.put("flowStateEntityKey", nextKey)
                submitBody.put("flowStateEntity", JSONObject()
                    .put("key", nextKey)
                    .put("currentStepId", "details_page_step")
                    .put("abuseReportFlowState", state))
            }
            post("$origin/youtubei/v1/flow?key=${bootstrap.key}", submitBody, origin)
        }
    }

    fun channelPostsPage(channelUrl: String, continuation: String? = null): Pair<List<CommunityPost>, String?> {
        val base = channelUrl.substringBefore('?').trimEnd('/')
            .replace("https://music.youtube.com/", "https://www.youtube.com/")
        if (!continuation.isNullOrBlank()) {
            val origin = "https://www.youtube.com"
            val bootstrap = bootstrap(origin, "WEB")
            val response = post(
                "$origin/youtubei/v1/browse?key=${bootstrap.key}",
                JSONObject()
                    .put("context", context("WEB", bootstrap.version))
                    .put("continuation", continuation),
                origin,
            )
            val posts = parseCommunityPosts(response)
            val next = findChannelTabContinuation(response)?.takeIf { it != continuation }
            AppLog.event("channelPostsPage cont=true items=${posts.size} next=${next != null}")
            return posts to next
        }
        val pageUrl = "$base/posts?hl=en"
        var data = initialData(get(pageUrl))
        val hasPostsInHtml = findObject(data, "backstagePostRenderer") != null || findObject(data, "postRenderer") != null
        val htmlPosts = if (hasPostsInHtml) parseCommunityPosts(data, logSample = false) else emptyList()
        if ((!hasPostsInHtml || (signedIn() && htmlPosts.none { it.isOwn })) && signedIn()) {
            val channelId = Regex("/channel/(UC[A-Za-z0-9_-]+)").find(base)?.groupValues?.getOrNull(1)
                ?: findString(data, "externalId")?.takeIf { it.startsWith("UC") }
                ?: findString(data, "channelId")?.takeIf { it.startsWith("UC") }
            if (!channelId.isNullOrBlank()) {
                val origin = "https://www.youtube.com"
                val bootstrap = bootstrap(origin, "WEB")
                val browseTabParams = findPostsTabParams(data) ?: "EgVwb3N0c_IGBAoCEgA%3D"
                runCatching {
                    post(
                        "$origin/youtubei/v1/browse?key=${bootstrap.key}",
                        JSONObject()
                            .put("context", context("WEB", bootstrap.version))
                            .put("browseId", channelId)
                            .put("params", browseTabParams),
                        origin,
                    )
                }.getOrNull()?.let { browseData ->
                    if (findObject(browseData, "backstagePostRenderer") != null ||
                        findObject(browseData, "postRenderer") != null ||
                        findString(browseData, "createBackstagePostParams") != null
                    ) {
                        data = browseData
                    }
                }
            }
        }
        val posts = parseCommunityPosts(data, logSample = true)
        val next = findChannelTabContinuation(data)
        AppLog.event("channelPostsPage cont=false items=${posts.size} next=${next != null}")
        return posts to next
    }

    private fun findChannelTabContinuation(root: JSONObject?): String? {
        if (root == null) return null
        fun extractFromContinuationItem(node: Any?): String? = when (node) {
            is JSONObject -> {
                node.optJSONObject("continuationItemRenderer")?.let { cir ->
                    cir.optJSONObject("continuationEndpoint")?.optJSONObject("continuationCommand")
                        ?.optString("token")?.takeIf { it.isNotBlank() }
                        ?: findContinuationToken(cir)
                } ?: node.keys().asSequence().mapNotNull { extractFromContinuationItem(node.opt(it)) }.firstOrNull()
            }
            is JSONArray -> (node.length() - 1 downTo 0).asSequence()
                .mapNotNull { extractFromContinuationItem(node.opt(it)) }
                .firstOrNull()
            else -> null
        }
        fun findSelectedTab(node: Any?): JSONObject? = when (node) {
            is JSONObject -> {
                val tab = node.optJSONObject("tabRenderer")
                if (tab != null && tab.optBoolean("selected", false)) tab
                else node.keys().asSequence().mapNotNull { findSelectedTab(node.opt(it)) }.firstOrNull()
            }
            is JSONArray -> (0 until node.length()).asSequence().mapNotNull { findSelectedTab(node.opt(it)) }.firstOrNull()
            else -> null
        }
        findSelectedTab(root)?.let { selectedTab ->
            extractFromContinuationItem(selectedTab.opt("content"))?.let { return it }
        }
        val actions = root.optJSONArray("onResponseReceivedActions")
            ?: root.optJSONArray("onResponseReceivedEndpoints")
        if (actions != null) {
            for (i in actions.length() - 1 downTo 0) {
                val action = actions.optJSONObject(i) ?: continue
                val items = action.optJSONObject("appendContinuationItemsAction")?.optJSONArray("continuationItems")
                    ?: action.optJSONObject("reloadContinuationItemsCommand")?.optJSONArray("continuationItems")
                    ?: continue
                extractFromContinuationItem(items)?.let { return it }
            }
        }
        return null
    }

    private fun parseCommunityPosts(root: Any?, logSample: Boolean = false): List<CommunityPost> {
        val posts = linkedMapOf<String, CommunityPost>()
        fun collect(value: Any?) {
            when (value) {
                is JSONObject -> {
                    val renderer = value.optJSONObject("backstagePostRenderer") ?: value.optJSONObject("postRenderer")
                    if (renderer != null) {
                        fun nestedText(node: Any?, keys: Set<String>): String? = when (node) {
                            is JSONObject -> node.keys().asSequence().mapNotNull { key ->
                                if (key in keys) text(node.opt(key))?.takeIf { it.isNotBlank() } else nestedText(node.opt(key), keys)
                            }.firstOrNull()
                            is JSONArray -> (0 until node.length()).asSequence().mapNotNull { nestedText(node.opt(it), keys) }.firstOrNull()
                            else -> null
                        }
                        fun firstText(node: Any?): String? = when (node) {
                            is JSONObject -> text(node)?.takeIf { it.isNotBlank() }
                                ?: node.keys().asSequence().mapNotNull { firstText(node.opt(it)) }.firstOrNull()
                            is JSONArray -> (0 until node.length()).asSequence().mapNotNull { firstText(node.opt(it)) }.firstOrNull()
                            else -> null
                        }
                        fun buttonText(node: Any?, keys: Set<String>): String? = when (node) {
                            is JSONObject -> node.keys().asSequence().mapNotNull { key ->
                                if (key in keys) firstText(node.opt(key)) else buttonText(node.opt(key), keys)
                            }.firstOrNull()
                            is JSONArray -> (0 until node.length()).asSequence().mapNotNull { buttonText(node.opt(it), keys) }.firstOrNull()
                            else -> null
                        }
                        val content = text(renderer.opt("contentText")) ?: text(renderer.opt("text")).orEmpty()
                        val id = renderer.optString("postId").ifBlank { content.hashCode().toString() }
                        val actionButtons = renderer.optJSONObject("actionButtons")
                            ?.optJSONObject("commentActionButtonsRenderer")
                        val replyBtnText = text(
                            actionButtons?.optJSONObject("replyButton")
                                ?.optJSONObject("buttonRenderer")
                                ?.opt("text")
                        )?.takeIf { it.firstOrNull()?.isDigit() == true }
                        val commentCount = nestedText(renderer, setOf("replyCount", "replyCountText", "commentCount", "commentCountText"))
                            ?.takeIf { it.firstOrNull()?.isDigit() == true }
                            ?: replyBtnText
                        val attachment = renderer.opt("backstageAttachment")
                            ?: renderer.opt("attachment")
                        val poll = extractPostPoll(attachment)
                        val images = if (poll?.isImagePoll == true) emptyList() else extractPostImages(attachment)
                        val attachedVideo = extractPostVideo(attachment)
                        val menuNode = renderer.opt("actionMenu") ?: renderer
                        val editEndpoint = findObject(menuNode, "updatePostEndpoint")
                            ?: findObject(menuNode, "updateBackstagePostEndpoint")
                            ?: findObject(menuNode, "updateCommentEndpoint")
                            ?: findObject(menuNode, "editBackstagePostEndpoint")
                            ?: findObject(menuNode, "editPostEndpoint")
                        val editParams = findString(editEndpoint, "updatePostParams")
                            ?: findString(editEndpoint, "updateBackstagePostParams")
                            ?: findString(editEndpoint, "editBackstagePostParams")
                            ?: findString(editEndpoint, "updateCommentParams")
                            ?: findString(menuNode, "updatePostParams")
                            ?: findString(menuNode, "updateBackstagePostParams")
                            ?: findString(menuNode, "editBackstagePostParams")
                            ?: findString(menuNode, "updateCommentParams")
                        val editApiUrl = findString(editEndpoint, "apiUrl")
                        val deleteEndpoint = findObject(menuNode, "deleteBackstagePostEndpoint")
                            ?: findObject(menuNode, "performCommentActionEndpoint")
                            ?: findObject(menuNode, "deletePostEndpoint")
                        val deleteAction = findString(deleteEndpoint, "deletePostParams")
                            ?: findString(deleteEndpoint, "deleteBackstagePostParams")
                            ?: findString(deleteEndpoint, "action")
                            ?: findString(menuNode, "deletePostParams")
                            ?: findString(menuNode, "deleteBackstagePostParams")
                            ?: findString(menuNode, "action")
                        val deleteApiUrl = findString(deleteEndpoint, "apiUrl")
                        val likeToggle = actionButtons?.optJSONObject("likeButton")
                            ?.optJSONObject("toggleButtonRenderer")
                        val dislikeToggle = actionButtons?.optJSONObject("dislikeButton")
                            ?.optJSONObject("toggleButtonRenderer")
                        val isLiked = likeToggle?.optBoolean("isToggled", false) == true ||
                            renderer.optString("voteStatus").equals("LIKE", ignoreCase = true)
                        val isDisliked = dislikeToggle?.optBoolean("isToggled", false) == true ||
                            renderer.optString("voteStatus").equals("DISLIKE", ignoreCase = true)
                        val rawVoteCount = text(renderer.opt("voteCount"))?.takeIf { it.isNotBlank() }
                            ?: (if (isLiked) text(likeToggle?.opt("toggledText")) else text(likeToggle?.opt("defaultText")))?.takeIf { it.isNotBlank() }
                            ?: text(renderer.opt("likeCount"))?.takeIf { it.isNotBlank() }
                            ?: "0"
                        val likeAction = findString(likeToggle?.opt("defaultServiceEndpoint"), "action")
                        val unlikeAction = findString(likeToggle?.opt("toggledServiceEndpoint"), "action")
                        val dislikeAction = findString(dislikeToggle?.opt("defaultServiceEndpoint"), "action")
                        val undislikeAction = findString(dislikeToggle?.opt("toggledServiceEndpoint"), "action")
                        val postReport = extractReportAction(menuNode)
                        if (logSample && posts.size < 2) {
                            val menuItemsSummary = (menuNode as? JSONObject)
                                ?.optJSONObject("menuRenderer")
                                ?.optJSONArray("items")
                                ?.let { arr ->
                                    (0 until arr.length()).mapNotNull { idx ->
                                        val obj = arr.optJSONObject(idx) ?: return@mapNotNull null
                                        val label = text(obj.optJSONObject("menuServiceItemRenderer")?.opt("text"))
                                            ?: text(obj.optJSONObject("menuNavigationItemRenderer")?.opt("text"))
                                            ?: "?"
                                        val keys = obj.keys().asSequence().joinToString(",")
                                        "$label($keys)"
                                    }.joinToString("; ")
                                } ?: "noItems"
                            AppLog.event("channelPosts sample[$posts.size] id=$id edit=${editParams != null} del=${deleteAction != null} items=[$menuItemsSummary]")
                        }
                        if (content.isNotBlank() || images.isNotEmpty() || attachedVideo != null || poll != null) posts.putIfAbsent(id, CommunityPost(
                            id = id,
                            text = content,
                            published = englishRelativeTime(text(renderer.opt("publishedTimeText")).orEmpty()).ifBlank { "Date unavailable" },
                            likes = englishCountLabel(rawVoteCount, "likes", "0"),
                            comments = englishCountLabel(commentCount.orEmpty(), "comments", "0"),
                            // Do not recursively scan the whole renderer here: the first image is
                            // commonly the author's avatar, not the post attachment.
                            image = images.firstOrNull().orEmpty(),
                            avatar = (renderer.opt("authorThumbnail") ?: renderer.opt("authorPhoto"))
                                ?.let(::findLargestAvatar).orEmpty(),
                            images = images,
                            attachedVideo = attachedVideo,
                            poll = poll,
                            editParams = editParams,
                            editApiUrl = editApiUrl,
                            deleteAction = deleteAction,
                            deleteApiUrl = deleteApiUrl,
                            isOwn = editParams != null || deleteAction != null,
                            isLiked = isLiked,
                            isDisliked = isDisliked,
                            likeAction = likeAction,
                            unlikeAction = unlikeAction,
                            dislikeAction = dislikeAction,
                            undislikeAction = undislikeAction,
                            reportParams = postReport?.first,
                            reportFlowType = postReport?.second.orEmpty(),
                        ))
                    }
                    value.keys().forEach { collect(value.opt(it)) }
                }
                is JSONArray -> for (index in 0 until value.length()) collect(value.opt(index))
            }
        }
        collect(root)
        return posts.values.toList()
    }

    private fun findPostsTabParams(node: Any?): String? = when (node) {
        is JSONObject -> {
            val tab = node.optJSONObject("tabRenderer")
            if (tab != null) {
                val browse = tab.optJSONObject("endpoint")?.optJSONObject("browseEndpoint")
                val url = browse?.optJSONObject("commandMetadata")?.optJSONObject("webCommandMetadata")?.optString("url").orEmpty()
                val title = tab.optString("title")
                if (url.endsWith("/posts") || title.equals("Posts", ignoreCase = true) || title.equals("Community", ignoreCase = true)) {
                    browse?.optString("params")?.takeIf(String::isNotBlank)?.let { return it }
                }
            }
            node.keys().asSequence().mapNotNull { findPostsTabParams(node.opt(it)) }.firstOrNull()
        }
        is JSONArray -> (0 until node.length()).asSequence().mapNotNull { findPostsTabParams(node.opt(it)) }.firstOrNull()
        else -> null
    }

    private fun extractPostImages(attachment: Any?): List<String> {
        if (attachment == null) return emptyList()
        val multi = findObject(attachment, "postMultiImageRenderer")?.optJSONObject("postMultiImageRenderer")
        if (multi != null) {
            val array = multi.optJSONArray("images")
            if (array != null) {
                return (0 until array.length()).mapNotNull { idx ->
                    findLargestPostImage(array.opt(idx))
                }.distinct()
            }
        }
        if (findObject(attachment, "videoRenderer") != null &&
            findObject(attachment, "backstageImageRenderer") == null
        ) {
            return emptyList()
        }
        return listOfNotNull(findLargestPostImage(attachment))
    }

    private fun extractPostPoll(attachment: Any?): CommunityPoll? {
        val quizRenderer = findObject(attachment, "quizRenderer")?.optJSONObject("quizRenderer")
        val pollRenderer = quizRenderer ?: findObject(attachment, "pollRenderer")?.optJSONObject("pollRenderer") ?: return null
        val choices = pollRenderer.optJSONArray("choices") ?: return null
        val type = pollRenderer.optString("type")
        val isQuizRenderer = quizRenderer != null
        val options = (0 until choices.length()).mapNotNull { idx ->
            val choice = choices.optJSONObject(idx) ?: return@mapNotNull null
            val choiceText = text(choice.opt("text")).orEmpty()
            val selected = choice.optBoolean("selected", false) || choice.optBoolean("isSelected", false)
            val votePercentage = (text(choice.opt("votePercentage"))
                ?: (if (selected) text(choice.opt("votePercentageIfSelected")) else text(choice.opt("votePercentageIfDeselected")))).orEmpty()
            val rawRatio = if (choice.has("voteRatio")) choice.optDouble("voteRatio", 0.0)
            else if (selected && choice.has("voteRatioIfSelected")) choice.optDouble("voteRatioIfSelected", 0.0)
            else if (!selected && choice.has("voteRatioIfDeselected")) choice.optDouble("voteRatioIfDeselected", 0.0)
            else 0.0
            val voteRatio = rawRatio.toFloat().coerceIn(0f, 1f)
            val numVotes = choice.optString("numVotes").orEmpty()
            val choiceImage = choice.opt("image")?.let(::findLargestPostImage).orEmpty()
            val isCorrect = when {
                choice.has("isCorrect") -> choice.optBoolean("isCorrect", false)
                choice.optString("quizOptionType").equals("QUIZ_OPTION_TYPE_CORRECT", ignoreCase = true) -> true
                else -> null
            }
            val explanation = text(choice.opt("explanation"))
                ?: text(choice.opt("quizExplanation"))
                ?: ""
            val selectAction = findNestedObjectValue(
                choice.opt("selectServiceEndpoint") ?: choice.opt("serviceEndpoint"),
                "performCommentActionEndpoint",
            )?.optString("action")?.takeIf(String::isNotBlank)
            val deselectAction = findNestedObjectValue(choice.opt("deselectServiceEndpoint"), "performCommentActionEndpoint")
                ?.optString("action")?.takeIf(String::isNotBlank)
            val voteAction = if (!selected) selectAction else null
            val unvoteAction = if (isQuizRenderer) null else (deselectAction ?: if (selected) selectAction else null)
            CommunityPollOption(
                text = choiceText,
                selected = selected,
                votePercentage = votePercentage,
                voteRatio = voteRatio,
                numVotes = numVotes,
                image = choiceImage,
                isCorrect = isCorrect,
                explanation = explanation,
                voteAction = voteAction,
                unvoteAction = unvoteAction,
            )
        }
        if (options.isEmpty()) return null
        return CommunityPoll(
            options = options,
            totalVotes = text(pollRenderer.opt("totalVotes")).orEmpty(),
            isQuiz = isQuizRenderer || type.contains("QUIZ", ignoreCase = true) || options.any { it.isCorrect != null || it.explanation.isNotBlank() },
            isImagePoll = type.contains("IMAGE", ignoreCase = true) || options.any { it.image.isNotBlank() },
        )
    }

    fun voteCommunityPoll(post: CommunityPost, choiceIndex: Int): CommunityPost {
        require(signedIn()) { "Sign in again to vote in polls" }
        val poll = post.poll ?: error("This post does not contain a poll")
        val choice = poll.options.getOrNull(choiceIndex) ?: error("Invalid poll option")
        val action = (if (choice.selected) choice.unvoteAction else choice.voteAction)
            ?.takeIf(String::isNotBlank)
            ?: error("Voting is not available for this poll")
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val response = post(
            "$origin/youtubei/v1/comment/perform_comment_action?key=${bootstrap.key}",
            JSONObject()
                .put("context", context("WEB", bootstrap.version))
                .put("actions", JSONArray().put(action)),
            origin,
        )
        val firstResult = response.optJSONArray("actionResults")?.optJSONObject(0)
            ?: findNestedObjectValue(response, "actionResult")
        val status = firstResult?.optString("status").orEmpty()
        if (status.isNotBlank() && status != "STATUS_SUCCEEDED") {
            error(feedback(firstResult) ?: status)
        }
        val deselected = firstResult?.optString("feedback") == "FEEDBACK_DESELECT" || choice.selected
        val refreshedPoll = runCatching {
            parseCommunityPosts(initialData(get("$origin/post/${post.id}?hl=en")))
                .firstOrNull { it.id == post.id }
                ?.poll
        }.getOrNull()
        if (refreshedPoll != null && refreshedPoll.options.size == poll.options.size) {
            return post.copy(poll = refreshedPoll)
        }
        val updatedOptions = poll.options.mapIndexed { idx, opt ->
            val nowSelected = !deselected && idx == choiceIndex
            val swappedAction = if (idx == choiceIndex) {
                if (nowSelected) {
                    opt.copy(selected = true, unvoteAction = opt.unvoteAction ?: opt.voteAction, voteAction = opt.voteAction)
                } else {
                    opt.copy(selected = false, voteAction = opt.voteAction ?: opt.unvoteAction)
                }
            } else {
                opt.copy(selected = false, voteAction = opt.voteAction ?: opt.unvoteAction)
            }
            swappedAction
        }
        return post.copy(poll = poll.copy(options = updatedOptions))
    }

    private fun extractPostVideo(attachment: Any?): FeedItem? {
        val videoRenderer = findObject(attachment, "videoRenderer")?.optJSONObject("videoRenderer") ?: return null
        val vid = videoRenderer.optString("videoId").takeIf { it.length == 11 } ?: return null
        val title = text(videoRenderer.opt("title")).orEmpty().ifBlank { "Video" }
        val author = text(videoRenderer.opt("ownerText"))
            ?: text(videoRenderer.opt("shortBylineText"))
            ?: text(videoRenderer.opt("longBylineText"))
            ?: ""
        val thumb = findLargestPostImage(videoRenderer.opt("thumbnail"))
            ?: "https://i.ytimg.com/vi/$vid/hqdefault.jpg"
        return FeedItem(
            id = vid,
            title = title,
            subtitle = author,
            thumbnail = thumb,
            thumbnailWidth = 16,
            thumbnailHeight = 9,
            channelThumbnail = "",
            url = "https://www.youtube.com/watch?v=$vid",
        )
    }

    fun createCommunityPost(
        channelUrl: String,
        text: String,
        images: List<Pair<ByteArray, String>> = emptyList(),
        videoId: String? = null,
        pollType: String = "none",
        pollOptions: List<CreatePollOptionInput> = emptyList(),
        scheduledPublishTimeSec: Long? = null,
    ): CommunityPost? {
        require(signedIn()) { "Sign in again to create community posts" }
        val cleanText = text.trim()
        val cleanVideoId = videoId?.trim()?.takeIf { it.length == 11 }
        require(cleanText.isNotBlank() || images.isNotEmpty() || cleanVideoId != null) {
            "Enter post text, attach photos, or link a video"
        }
        val origin = "https://www.youtube.com"
        val base = channelUrl.substringBefore('?').trimEnd('/')
            .replace("https://music.youtube.com/", "https://www.youtube.com/")
        val pageUrl = "$base/posts?hl=en"
        val htmlData = initialData(get(pageUrl, userAgent = WEB_PLAYER_UA))
        val bootstrap = bootstrap(origin, "WEB")
        fun extractCreateParams(data: JSONObject?): String? {
            if (data == null) return null
            val dialog = findObject(data, "backstagePostDialogRenderer")?.optJSONObject("backstagePostDialogRenderer")
            val postsDialog = findObject(data, "postsCreationDialog")?.optJSONObject("postsCreationDialog")
            return findString(data, "createBackstagePostParams")
                ?: findString(data, "createPostParams")
                ?: findString(dialog, "createCommentParams")
                ?: findString(postsDialog, "createCommentParams")
        }
        var createParams = extractCreateParams(htmlData)
        if (createParams == null) {
            val communityData = runCatching { initialData(get("$base/community?hl=en", userAgent = WEB_PLAYER_UA)) }.getOrNull()
            createParams = extractCreateParams(communityData)
        }
        if (createParams == null) {
            val channelId = Regex("/channel/(UC[A-Za-z0-9_-]+)").find(base)?.groupValues?.getOrNull(1)
                ?: findString(htmlData, "externalId")?.takeIf { it.startsWith("UC") }
                ?: findString(htmlData, "channelId")?.takeIf { it.startsWith("UC") }
                ?: ownChannelUrl().substringAfterLast("/").takeIf { it.startsWith("UC") }
            if (!channelId.isNullOrBlank()) {
                val tabParams = (findPostsTabParams(htmlData) ?: "EgVwb3N0c_IGBAoCEgA=").replace("%3D", "=")
                val browseData = runCatching {
                    post(
                        "$origin/youtubei/v1/browse?key=${bootstrap.key}",
                        JSONObject()
                            .put("context", context("WEB", bootstrap.version))
                            .put("browseId", channelId)
                            .put("params", tabParams),
                        origin,
                    )
                }.getOrNull()
                createParams = extractCreateParams(browseData)
            }
        }
        if (createParams == null) {
            AppLog.event("createCommunityPost missing params base=$base hasDialog=${findObject(htmlData, "backstagePostDialogRenderer") != null}")
            error("YouTube did not expose community post creation parameters for this channel")
        }
        val resolvedChannelId = Regex("/channel/(UC[A-Za-z0-9_-]+)").find(base)?.groupValues?.getOrNull(1)
            ?: findString(htmlData, "externalId")?.takeIf { it.startsWith("UC") }
            ?: findString(htmlData, "channelId")?.takeIf { it.startsWith("UC") }
        val blobIds = if (pollType == "none") {
            images.take(10).map { (bytes, mimeType) ->
                uploadCommunityPostImage(bytes, mimeType, resolvedChannelId)
            }
        } else emptyList()
        val body = JSONObject()
            .put("context", context("WEB", bootstrap.version))
            .put("createBackstagePostParams", createParams)
            .put("commentText", cleanText)
        if (blobIds.isNotEmpty()) {
            val imagesData = JSONArray()
            blobIds.forEach { blobId ->
                imagesData.put(
                    JSONObject()
                        .put("encryptedBlobId", blobId)
                        .put(
                            "previewCoordinates",
                            JSONObject()
                                .put("top", 0)
                                .put("right", 1)
                                .put("bottom", 1)
                                .put("left", 0),
                        )
                )
            }
            body.put("imagesAttachment", JSONObject().put("imagesData", imagesData))
        }
        if (cleanVideoId != null && pollType == "none") {
            body.put("videoAttachment", JSONObject().put("videoId", cleanVideoId))
        }
        when (pollType) {
            "text_poll" -> {
                val choices = JSONArray()
                pollOptions.take(4).forEach { opt ->
                    if (opt.text.isNotBlank()) choices.put(opt.text.trim())
                }
                if (choices.length() >= 2) {
                    body.put("pollAttachment", JSONObject().put("choices", choices))
                }
            }
            "quiz" -> {
                val options = JSONArray()
                pollOptions.take(4).forEach { opt ->
                    if (opt.text.isNotBlank()) {
                        val pollOpt = JSONObject().put("text", opt.text.trim())
                        if (opt.explanation.isNotBlank()) {
                            pollOpt.put("explanation", opt.explanation.trim())
                        }
                        options.put(
                            JSONObject()
                                .put("pollOption", pollOpt)
                                .put("isCorrect", opt.isCorrect)
                        )
                    }
                }
                if (options.length() >= 2) {
                    body.put("quizAttachmentData", JSONObject().put("options", options))
                }
            }
            "image_poll" -> {
                val options = JSONArray()
                pollOptions.take(4).forEachIndexed { idx, opt ->
                    val imgBytes = opt.imageBytes
                    if (imgBytes != null && imgBytes.isNotEmpty()) {
                        val blobId = uploadCommunityPostImage(imgBytes, opt.imageMimeType, resolvedChannelId)
                        options.put(
                            JSONObject()
                                .put("text", opt.text.trim())
                                .put(
                                    "image",
                                    JSONObject()
                                        .put("id", idx)
                                        .put("naturalWidth", opt.imageWidth.coerceAtLeast(1))
                                        .put("naturalHeight", opt.imageHeight.coerceAtLeast(1))
                                        .put(
                                            "previewCoordinates",
                                            JSONObject()
                                                .put("top", 0)
                                                .put("right", 1)
                                                .put("bottom", 1)
                                                .put("left", 0),
                                        )
                                        .put("encryptedBlobId", blobId),
                                )
                        )
                    }
                }
                if (options.length() >= 2) {
                    body.put("pollAttachmentData", JSONObject().put("options", options))
                }
            }
        }
        if (scheduledPublishTimeSec != null && scheduledPublishTimeSec > 0L) {
            body.put("scheduledPublishTimeSec", scheduledPublishTimeSec.toString())
        }
        val response = post("$origin/youtubei/v1/backstage/create_post?key=${bootstrap.key}", body, origin)
        val result = findNestedObjectValue(response, "actionResult")
        val status = result?.optString("status").orEmpty()
        if (status.isNotBlank() && status != "STATUS_SUCCEEDED") {
            error(feedback(result) ?: status)
        }
        return parseCommunityPosts(response).firstOrNull()
    }

    private fun uploadCommunityPostImage(bytes: ByteArray, mimeType: String, channelId: String? = null): String {
        val origin = "https://www.youtube.com"
        val uploadEndpoint = "$origin/channel_image_upload/posts"
        val cookie = cookies(origin)
        val formMediaType = "application/x-www-form-urlencoded;charset=UTF-8".toMediaType()
        val referer = if (!channelId.isNullOrBlank()) "$origin/channel/$channelId/posts" else "$origin/"
        val startReq = Request.Builder()
            .url(uploadEndpoint)
            .header("User-Agent", UA)
            .header("Origin", origin)
            .header("Referer", referer)
            .header("Accept", "*/*")
            .header("X-Goog-Upload-Protocol", "resumable")
            .header("X-Goog-Upload-Command", "start")
            .header("X-Goog-Upload-Header-Content-Length", bytes.size.toString())
            .apply {
                channelId?.takeIf(String::isNotBlank)?.let { header("X-YouTube-ChannelId", it) }
                if (cookie.isNotBlank()) header("Cookie", cookie)
            }
            .post(ByteArray(0).toRequestBody(formMediaType))
            .build()
        var chunkGranularity = 262144
        val uploadUrl = client.newCall(startReq).execute().use { resp ->
            val raw = resp.body?.string().orEmpty()
            if (!resp.isSuccessful) {
                AppLog.event("uploadCommunityPostImage start failed code=${resp.code} body=${raw.take(250)}")
                error("Image upload start failed (HTTP ${resp.code})")
            }
            resp.header("X-Goog-Upload-Chunk-Granularity")?.toIntOrNull()?.takeIf { it > 0 }?.let { chunkGranularity = it }
            resp.header("X-Goog-Upload-URL")?.takeIf(String::isNotBlank)
                ?: runCatching { JSONObject(raw).optString("encryptedBlobId").takeIf(String::isNotBlank) }.getOrNull()
                    ?.let { return it }
                ?: error("YouTube did not return an upload URL")
        }
        val chunkSize = chunkGranularity.coerceAtLeast(262144)
        var offset = 0
        var finalRaw = ""
        while (offset < bytes.size) {
            val end = minOf(offset + chunkSize, bytes.size)
            val isLast = end >= bytes.size
            val command = if (isLast) "upload, finalize" else "upload"
            val chunk = bytes.copyOfRange(offset, end)
            val chunkReq = Request.Builder()
                .url(uploadUrl)
                .header("User-Agent", UA)
                .header("Origin", origin)
                .header("Referer", referer)
                .header("Accept", "*/*")
                .header("X-Goog-Upload-Command", command)
                .header("X-Goog-Upload-Offset", offset.toString())
                .apply {
                    channelId?.takeIf(String::isNotBlank)?.let { header("X-YouTube-ChannelId", it) }
                    if (cookie.isNotBlank()) header("Cookie", cookie)
                }
                .post(chunk.toRequestBody(formMediaType))
                .build()
            client.newCall(chunkReq).execute().use { resp ->
                val raw = resp.body?.string().orEmpty()
                if (!resp.isSuccessful) {
                    AppLog.event("uploadCommunityPostImage chunk offset=$offset/$end cmd=$command code=${resp.code} body=${raw.take(250)}")
                    error("Image upload failed (HTTP ${resp.code})")
                }
                if (isLast) finalRaw = raw
            }
            offset = end
        }
        val json = runCatching { JSONObject(finalRaw) }.getOrNull()
        return json?.optString("encryptedBlobId")?.takeIf(String::isNotBlank)
            ?: findString(json, "encryptedBlobId")
            ?: error("YouTube did not return encryptedBlobId")
    }

    fun updateCommunityPost(post: CommunityPost, newText: String): CommunityPost {
        require(signedIn()) { "Sign in again to edit community posts" }
        val params = post.editParams?.takeIf(String::isNotBlank) ?: error("This post cannot be edited")
        val clean = newText.trim()
        require(clean.isNotBlank()) { "Post text cannot be empty" }
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val apiPath = post.editApiUrl?.takeIf { it.startsWith("/") } ?: "/youtubei/v1/backstage/update_post"
        val candidates = if (apiPath.contains("comment")) {
            listOf("updateCommentParams" to "commentText")
        } else {
            listOf(
                "updateBackstagePostParams" to "commentText",
                "updatePostParams" to "postText",
                "updatePostParams" to "commentText",
            )
        }
        var response: JSONObject? = null
        var lastError: Throwable? = null
        for ((pKey, tKey) in candidates) {
            val attempt = runCatching {
                post(
                    "$origin$apiPath?key=${bootstrap.key}",
                    JSONObject()
                        .put("context", context("WEB", bootstrap.version))
                        .put(pKey, params)
                        .put(tKey, clean),
                    origin,
                )
            }
            if (attempt.isSuccess) {
                response = attempt.getOrThrow()
                break
            }
            lastError = attempt.exceptionOrNull()
        }
        val finalResponse = response ?: throw (lastError ?: IllegalStateException("Could not update post"))
        val result = findNestedObjectValue(finalResponse, "actionResult")
        val status = result?.optString("status").orEmpty()
        if (status.isNotBlank() && status != "STATUS_SUCCEEDED") {
            error(feedback(result) ?: status)
        }
        return post.copy(text = clean)
    }

    fun deleteCommunityPost(post: CommunityPost) {
        require(signedIn()) { "Sign in again to delete community posts" }
        val action = post.deleteAction?.takeIf(String::isNotBlank) ?: error("This post cannot be deleted")
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val apiPath = post.deleteApiUrl?.takeIf { it.startsWith("/") }
            ?: if (action.length > 64 && !post.deleteApiUrl.orEmpty().contains("delete_post")) {
                "/youtubei/v1/comment/perform_comment_action"
            } else {
                "/youtubei/v1/backstage/delete_post"
            }
        val body = JSONObject().put("context", context("WEB", bootstrap.version))
        if (apiPath.contains("perform_comment_action")) {
            body.put("actions", JSONArray().put(action))
        } else {
            body.put("deletePostParams", action)
        }
        val response = post("$origin$apiPath?key=${bootstrap.key}", body, origin)
        val result = findNestedObjectValue(response, "actionResult")
        val status = result?.optString("status").orEmpty()
        if (status.isNotBlank() && status != "STATUS_SUCCEEDED") {
            error(feedback(result) ?: status)
        }
    }

    fun reactToCommunityPost(post: CommunityPost, like: Boolean): CommunityPost {
        require(signedIn()) { "Sign in again to react to community posts" }
        val (action, nextLiked, nextDisliked) = if (like) {
            if (post.isLiked) Triple(post.unlikeAction, false, false)
            else Triple(post.likeAction, true, false)
        } else {
            if (post.isDisliked) Triple(post.undislikeAction, false, false)
            else Triple(post.dislikeAction, false, true)
        }
        val token = action?.takeIf(String::isNotBlank)
            ?: error("Reaction is not available for this post")
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val response = post(
            "$origin/youtubei/v1/comment/perform_comment_action?key=${bootstrap.key}",
            JSONObject()
                .put("context", context("WEB", bootstrap.version))
                .put("actions", JSONArray().put(token)),
            origin,
        )
        val result = findNestedObjectValue(response, "actionResult")
        val status = result?.optString("status").orEmpty()
        if (status.isNotBlank() && status != "STATUS_SUCCEEDED") {
            error(feedback(result) ?: status)
        }
        val numericCount = Regex("^(\\d+)\\b").find(post.likes.trim())?.groupValues?.getOrNull(1)?.toIntOrNull()
        val updatedLikes = if (numericCount != null) {
            val delta = when {
                nextLiked && !post.isLiked -> 1
                !nextLiked && post.isLiked -> -1
                else -> 0
            }
            englishCountLabel((numericCount + delta).coerceAtLeast(0).toString(), "likes", "0")
        } else {
            post.likes
        }
        return post.copy(
            isLiked = nextLiked,
            isDisliked = nextDisliked,
            likes = updatedLikes,
        )
    }

    fun channelPage(channelUrl: String, tab: String = "home"): NativeChannelPage {
        val base = channelUrl.substringBefore('?').trimEnd('/')
            .removeSuffix("/videos").removeSuffix("/shorts").removeSuffix("/streams").removeSuffix("/live").removeSuffix("/featured")
            .removeSuffix("/playlists").removeSuffix("/releases").removeSuffix("/podcasts").removeSuffix("/posts").removeSuffix("/community")
            .removeSuffix("/channels").removeSuffix("/store")
        val pageUrl = when {
            tab == "home" -> "$base?hl=en&gl=US"
            tab == "shorts" -> "$base/shorts?hl=en&gl=US"
            tab == "live" || tab == "streams" -> "$base/streams?hl=en&gl=US"
            tab == "playlists" -> "$base/playlists?hl=en&gl=US"
            tab == "releases" -> "$base/releases?hl=en&gl=US"
            tab == "podcasts" -> "$base/podcasts?hl=en&gl=US"
            tab == "shows" -> "$base/shows?hl=en&gl=US"
            tab == "store" -> "$base/store?hl=en&gl=US"
            tab == "channels" -> "$base/channels?hl=en&gl=US"
            tab.startsWith("/") -> "https://www.youtube.com$tab?hl=en&gl=US"
            else -> "$base/videos?hl=en&gl=US"
        }
        val root = initialData(get(pageUrl, userAgent = WEB_PLAYER_UA))
        val metadata = findObject(root, "channelMetadataRenderer")?.optJSONObject("channelMetadataRenderer")
        val header = findObject(root, "pageHeaderRenderer")?.optJSONObject("pageHeaderRenderer")
            ?: findObject(root, "c4TabbedHeaderRenderer")?.optJSONObject("c4TabbedHeaderRenderer")
        val id = metadata?.optString("externalId").orEmpty()
            .ifBlank { findString(root, "channelId").orEmpty() }
        val name = metadata?.optString("title").orEmpty()
            .ifBlank { text(header?.opt("title")) ?: "YouTube channel" }
        val avatar = metadata?.optJSONObject("avatar")?.let(::findLargestAvatar).orEmpty()
            .ifBlank { header?.let(::findLargestAvatar).orEmpty() }
        val banner = findObject(root, "banner")?.let(::findLargestAvatar).orEmpty()
            .ifBlank { findObject(root, "bannerImage")?.let(::findLargestAvatar).orEmpty() }
        val description = metadata?.optString("description").orEmpty()
        val subNode = findObject(header ?: root, "subscriberCountText")?.opt("subscriberCountText")
        val subscribersRaw = (text(subNode)?.takeUnless { it.trimStart().startsWith("{") }
            ?: findObject(header ?: root, "contentMetadataViewModel")
                ?.optJSONObject("contentMetadataViewModel")
                ?.optJSONArray("metadataRows")?.let { rows ->
                    (0 until rows.length()).asSequence().flatMap { rowIndex ->
                        rows.optJSONObject(rowIndex)?.optJSONArray("metadataParts")?.let { parts ->
                            (0 until parts.length()).asSequence().mapNotNull { partIndex ->
                                parts.optJSONObject(partIndex)?.opt("text")?.let(::text)
                            }
                        } ?: emptySequence()
                    }.firstOrNull {
                        it.contains("subscriber", ignoreCase = true) || it.contains("inscrit", ignoreCase = true)
                    }
                }).orEmpty()
        val subscribers = subscribersRaw.takeIf(String::isNotBlank)?.let { englishCountLabel(it, "subscribers", "") }.orEmpty()
        val upcomingItems = when (tab) {
            "home", "shorts" -> emptyList()
            "live", "streams" -> runCatching {
                parseItems(initialData(get("$base?hl=en&gl=US", userAgent = WEB_PLAYER_UA))).filter { it.upcoming }
            }.getOrDefault(emptyList())
            else -> {
                val list = mutableListOf<FeedItem>()
                runCatching {
                    parseItems(initialData(get("$base/streams?hl=en&gl=US", userAgent = WEB_PLAYER_UA))).filter { it.upcoming }
                }.getOrNull()?.let { list.addAll(it) }
                runCatching {
                    parseItems(initialData(get("$base?hl=en&gl=US", userAgent = WEB_PLAYER_UA))).filter { it.upcoming }
                }.getOrNull()?.let { list.addAll(it) }
                list.distinctBy { it.id }
            }
        }
        val verified = hasVerifiedBadge(header)
        val homeSections = if (tab == "home") {
            val sections = mutableListOf<ChannelHomeSection>()
            fun enrichSectionItems(rawItems: List<FeedItem>): List<FeedItem> = rawItems.map { item ->
                val resolvedName = if (item.channel) item.subtitle else name.ifBlank { item.subtitle.takeUnless { it == "Unknown channel" }.orEmpty() }
                if (!item.channel && !item.playlist && item.id.length == 11 && resolvedName.isNotBlank()) {
                    seedVideoDetails(item.id, item.title, resolvedName, base, avatar, isUpcoming = item.upcoming)
                }
                item.copy(
                    subtitle = resolvedName,
                    channelThumbnail = item.channelThumbnail.ifBlank { avatar },
                    channelVerified = item.channelVerified || verified,
                    channelUrl = if (item.channel) item.url else item.channelUrl.ifBlank { base },
                )
            }
            fun extractSections(node: Any?) {
                when (node) {
                    is JSONObject -> {
                        val player = node.optJSONObject("channelVideoPlayerRenderer")
                        if (player != null) {
                            val items = enrichSectionItems(parseItems(JSONObject().put("channelVideoPlayerRenderer", player)))
                            if (items.isNotEmpty()) sections += ChannelHomeSection("Featured", items)
                        }
                        val featured = node.optJSONObject("channelFeaturedContentRenderer")
                        if (featured != null) {
                            val secTitle = text(featured.opt("title")).orEmpty().ifBlank { "Featured" }
                            val items = enrichSectionItems(parseItems(featured))
                            if (items.isNotEmpty()) sections += ChannelHomeSection(secTitle, items)
                        }
                        val shelf = node.optJSONObject("shelfRenderer")
                            ?: node.optJSONObject("richShelfRenderer")
                            ?: node.optJSONObject("reelShelfRenderer")
                        if (shelf != null) {
                            val secTitle = (text(shelf.opt("title"))
                                ?: deepText(shelf.opt("header"), "title")).orEmpty().ifBlank { "Featured" }
                            val items = enrichSectionItems(parseItems(shelf))
                            if (items.isNotEmpty()) sections += ChannelHomeSection(secTitle, items)
                            return
                        }
                        val standaloneChannel = node.optJSONObject("gridChannelRenderer")
                            ?: node.optJSONObject("channelRenderer")
                        if (standaloneChannel != null) {
                            val key = if (node.has("gridChannelRenderer")) "gridChannelRenderer" else "channelRenderer"
                            val items = enrichSectionItems(parseItems(JSONObject().put(key, standaloneChannel)))
                            if (items.isNotEmpty()) {
                                val existing = sections.indexOfFirst { it.title == "Featured Channels" }
                                if (existing >= 0) {
                                    sections[existing] = sections[existing].copy(items = (sections[existing].items + items).distinctBy { it.id })
                                } else {
                                    sections += ChannelHomeSection("Featured Channels", items)
                                }
                            }
                            return
                        }
                        node.keys().forEach { key ->
                            if (key != "channelVideoPlayerRenderer" && key != "channelFeaturedContentRenderer") {
                                extractSections(node.opt(key))
                            }
                        }
                    }
                    is JSONArray -> for (i in 0 until node.length()) extractSections(node.opt(i))
                }
            }
            val tabSectionList = findObject(root, "sectionListRenderer")
            extractSections(tabSectionList ?: root)
            sections
        } else emptyList()
        val parsedTabs = mutableListOf<Pair<String, String>>()
        val seenTabKeys = linkedSetOf<String>()
        val rawTabs = root.optJSONObject("contents")
            ?.optJSONObject("twoColumnBrowseResultsRenderer")
            ?.optJSONArray("tabs")
            ?: root.optJSONObject("contents")
                ?.optJSONObject("singleColumnBrowseResultsRenderer")
                ?.optJSONArray("tabs")
        if (rawTabs != null) {
            for (tIdx in 0 until rawTabs.length()) {
                val tr = rawTabs.optJSONObject(tIdx)?.optJSONObject("tabRenderer") ?: continue
                val tabUrl = tr.optJSONObject("endpoint")?.optJSONObject("commandMetadata")
                    ?.optJSONObject("webCommandMetadata")?.optString("url").orEmpty()
                val rawTitle = tr.optString("title").trim()
                val (key, enLabel) = when {
                    tabUrl.endsWith("/featured") || rawTitle.equals("Home", true) || rawTitle.equals("Início", true) -> "home" to "Home"
                    tabUrl.endsWith("/videos") || rawTitle.equals("Videos", true) || rawTitle.equals("Vídeos", true) -> "videos" to "Videos"
                    tabUrl.endsWith("/shorts") || rawTitle.equals("Shorts", true) -> "shorts" to "Shorts"
                    tabUrl.endsWith("/streams") || tabUrl.endsWith("/live") || rawTitle.equals("Live", true) || rawTitle.equals("Ao vivo", true) -> "live" to "Live"
                    tabUrl.endsWith("/releases") || rawTitle.equals("Releases", true) || rawTitle.equals("Lançamentos", true) -> "releases" to "Releases"
                    tabUrl.endsWith("/playlists") || rawTitle.equals("Playlists", true) -> "playlists" to "Playlists"
                    tabUrl.endsWith("/podcasts") || rawTitle.equals("Podcasts", true) -> "podcasts" to "Podcasts"
                    tabUrl.endsWith("/shows") || rawTitle.equals("Shows", true) || rawTitle.equals("Programas", true) -> "shows" to "Shows"
                    tabUrl.endsWith("/store") || rawTitle.equals("Store", true) || rawTitle.equals("Loja", true) -> "store" to "Store"
                    tabUrl.endsWith("/channels") || rawTitle.equals("Channels", true) || rawTitle.equals("Canais", true) -> "channels" to "Channels"
                    tabUrl.endsWith("/posts") || tabUrl.endsWith("/community") || rawTitle.equals("Posts", true) || rawTitle.equals("Community", true) || rawTitle.equals("Postagens", true) || rawTitle.equals("Comunidade", true) -> "posts" to "Posts"
                    tabUrl.endsWith("/search") || rawTitle.equals("Search", true) || rawTitle.equals("Pesquisar", true) || tabUrl.endsWith("/about") -> continue
                    tabUrl.isNotBlank() && rawTitle.isNotBlank() -> tabUrl to rawTitle
                    else -> continue
                }
                if (key == "home" && tab == "home" && homeSections.isEmpty()) continue
                if (seenTabKeys.add(key)) parsedTabs += (key to enLabel)
            }
        }
        val allowCollectionItems = tab in setOf("home", "playlists", "releases", "podcasts", "shows", "store", "channels") || tab.startsWith("/")
        val parsed = parseItems(root).filter { (allowCollectionItems || (!it.channel && !it.playlist)) && it.communityPost == null && (tab != "shorts" || it.short) }
        val allItems = (upcomingItems + parsed).filter { (allowCollectionItems || (!it.channel && !it.playlist)) && it.communityPost == null && (tab != "shorts" || it.short) }
        val items = allItems.map { item ->
            val resolvedName = name.ifBlank { item.subtitle.takeUnless { it == "Unknown channel" }.orEmpty() }
            if (!item.channel && !item.playlist && item.id.length == 11 && resolvedName.isNotBlank()) {
                seedVideoDetails(item.id, item.title, resolvedName, base, avatar, isUpcoming = item.upcoming)
            }
            item.copy(
                subtitle = resolvedName,
                channelThumbnail = item.channelThumbnail.ifBlank { avatar },
                channelVerified = item.channelVerified || verified,
                channelUrl = if (item.channel) item.url else base,
                short = if (tab == "shorts") true else item.short,
                url = if (tab == "shorts") "https://www.youtube.com/shorts/${item.id}" else item.url,
            )
        }.distinctBy { it.id }
        return NativeChannelPage(id, name, avatar, banner, description, subscribers, items, findChannelTabContinuation(root), verified = verified, homeSections = homeSections, availableTabs = parsedTabs)
    }

    fun creatorVideos(
        channelId: String,
        channelName: String = "",
        channelAvatar: String = "",
        shorts: Boolean = false,
    ): List<FeedItem> {
        if (!signedIn() || !channelId.startsWith("UC")) return emptyList()
        val origin = "https://studio.youtube.com"
        val studioVersion = "1.20261215.04.00"
        val clientInfo = JSONObject()
            .put("clientName", 62)
            .put("clientVersion", studioVersion)
            .put("hl", "en")
            .put("gl", "US")
        val delegation = JSONObject()
            .put("externalChannelId", channelId)
            .put("roleType", JSONObject().put("channelRoleType", "CREATOR_CHANNEL_ROLE_TYPE_OWNER"))
        val contentTypeFilter = JSONObject().put("contentTypeIs", JSONObject().put("value", "CREATOR_CONTENT_TYPE_SHORTS"))
        val innerAnd = JSONObject().put(
            "and",
            JSONObject().put(
                "operands",
                JSONArray()
                    .put(JSONObject().put("videoOriginIs", JSONObject().put("value", "VIDEO_ORIGIN_UPLOAD")))
                    .put(if (shorts) contentTypeFilter else JSONObject().put("not", JSONObject().put("operand", contentTypeFilter))),
            ),
        )
        val filter = JSONObject().put(
            "and",
            JSONObject().put(
                "operands",
                JSONArray()
                    .put(JSONObject().put("channelIdIs", JSONObject().put("value", channelId)))
                    .put(innerAnd),
            ),
        )
        val mask = JSONObject()
            .put("videoId", true)
            .put("title", true)
            .put("privacy", true)
            .put("draftStatus", true)
            .put("status", true)
            .put("scheduledPublishingDetails", JSONObject().put("all", true))
            .put("allRestrictions", JSONObject().put("all", true))
            .put("thumbnailDetails", JSONObject().put("all", true))
            .put("lengthSeconds", true)
            .put("timeCreatedSeconds", true)
            .put("timePublishedSeconds", true)
            .put("publicMetrics", JSONObject().put("all", true))
            .put("metrics", JSONObject().put("all", true))
        val body = JSONObject()
            .put("context", JSONObject().put("client", clientInfo).put("user", JSONObject().put("delegationContext", delegation)))
            .put("filter", filter)
            .put("order", "VIDEO_ORDER_DISPLAY_TIME_DESC")
            .put("pageSize", 30)
            .put("mask", mask)
        val request = Request.Builder()
            .url("$origin/youtubei/v1/creator/list_creator_videos?alt=json")
            .header("Content-Type", "application/json")
            .apply {
                authenticatedHeaders(origin).forEach { (k, v) -> header(k, v) }
                header("User-Agent", WEB_PLAYER_UA)
                header("X-Youtube-Client-Name", "62")
                header("X-Youtube-Client-Version", studioVersion)
            }
            .post(body.toString().toRequestBody(jsonType))
            .build()
        return runCatching {
            client.newCall(request).execute().use { res ->
                val raw = res.body?.string().orEmpty()
                if (!res.isSuccessful) {
                    AppLog.event("studio list_creator_videos HTTP ${res.code} body=${raw.take(250)}")
                    return@use emptyList()
                }
                val json = JSONObject(raw)
                val arr = json.optJSONArray("videos") ?: return@use emptyList()
                (0 until arr.length()).mapNotNull { idx ->
                    val v = arr.optJSONObject(idx) ?: return@mapNotNull null
                    val vid = v.optString("videoId").takeIf { it.length == 11 } ?: return@mapNotNull null
                    val title = v.optString("title").ifBlank { "Untitled video" }
                    val privacy = v.optString("privacy")
                    val draft = v.optString("draftStatus")
                    val hasSchedule = v.optJSONObject("scheduledPublishingDetails")?.let { it.length() > 0 } == true
                    val restrictions = v.optJSONObject("allRestrictions")?.optJSONArray("restrictions")
                    val isBlocked = restrictions != null && (0 until restrictions.length()).any { rIdx ->
                        val eff = restrictions.optJSONObject(rIdx)?.optString("visibilityEffect").orEmpty()
                        eff.contains("BLOCK", true) || eff.contains("RESTRICTED", true) && !eff.contains("NOT_RESTRICTED", true)
                    }
                    val statusLabel = when {
                        isBlocked -> "Blocked"
                        draft.isNotBlank() && draft != "DRAFT_STATUS_NONE" -> "Draft"
                        hasSchedule -> "Scheduled"
                        privacy == "VIDEO_PRIVACY_PRIVATE" -> "Private"
                        privacy == "VIDEO_PRIVACY_UNLISTED" -> "Unlisted"
                        else -> ""
                    }
                    val thumbs = v.optJSONObject("thumbnailDetails")?.optJSONArray("thumbnails")
                    val thumbUrl = thumbs?.let { t ->
                        (0 until t.length()).mapNotNull(t::optJSONObject)
                            .maxByOrNull { it.optLong("width", 1L) * it.optLong("height", 1L) }
                            ?.optString("url").orEmpty()
                    }.orEmpty().ifBlank { "https://i.ytimg.com/vi/$vid/hqdefault.jpg" }
                    val pubMetrics = v.optJSONObject("publicMetrics")
                    val privMetrics = v.optJSONObject("metrics")
                    val views = sequenceOf(
                        pubMetrics?.optString("externalViewCount"),
                        pubMetrics?.optString("viewCount"),
                        privMetrics?.optString("viewCount"),
                        privMetrics?.optString("externalViewCount"),
                    ).mapNotNull { it?.trim()?.toLongOrNull() }.firstOrNull() ?: -1L
                    val viewText = when {
                        views < 0L -> ""
                        views == 1L -> "1 view"
                        views >= 1_000_000_000L -> String.format(java.util.Locale.US, "%.1fB views", views / 1_000_000_000.0).replace(".0B", "B")
                        views >= 1_000_000L -> String.format(java.util.Locale.US, "%.1fM views", views / 1_000_000.0).replace(".0M", "M")
                        views >= 1_000L -> String.format(java.util.Locale.US, "%.1fK views", views / 1_000.0).replace(".0K", "K")
                        else -> "$views views"
                    }
                    val tsSec = v.optString("timePublishedSeconds").toLongOrNull()
                        ?: v.optString("timeCreatedSeconds").toLongOrNull()
                        ?: 0L
                    val published = if (tsSec > 0L) {
                        val days = java.time.temporal.ChronoUnit.DAYS.between(
                            java.time.Instant.ofEpochSecond(tsSec).atZone(java.time.ZoneOffset.UTC).toLocalDate(),
                            java.time.LocalDate.now(),
                        ).coerceAtLeast(0L)
                        when {
                            days == 0L -> "today"
                            days < 7L -> "$days day${if (days == 1L) "" else "s"} ago"
                            days < 30L -> "${(days / 7L).coerceAtLeast(1L)} week${if (days / 7L == 1L) "" else "s"} ago"
                            days < 365L -> "${(days / 30L).coerceAtLeast(1L)} month${if (days / 30L == 1L) "" else "s"} ago"
                            else -> "${(days / 365L).coerceAtLeast(1L)} year${if (days / 365L == 1L) "" else "s"} ago"
                        }
                    } else ""
                    FeedItem(
                        id = vid,
                        title = title,
                        subtitle = channelName,
                        thumbnail = thumbUrl,
                        thumbnailWidth = if (shorts) 9 else 16,
                        thumbnailHeight = if (shorts) 16 else 9,
                        channelThumbnail = channelAvatar,
                        url = if (shorts) "https://www.youtube.com/shorts/$vid" else "https://www.youtube.com/watch?v=$vid",
                        channelUrl = "https://www.youtube.com/channel/$channelId",
                        short = shorts,
                        published = published,
                        viewCountText = viewText,
                        unavailable = isBlocked,
                        statusLabel = statusLabel,
                    )
                }
            }
        }.onFailure { AppLog.failure("studio list_creator_videos", it) }.getOrDefault(emptyList())
    }

    fun channelPageMore(
        channelUrl: String,
        tab: String,
        continuation: String,
        channelName: String,
        channelAvatar: String,
        channelVerified: Boolean = false,
    ): Pair<List<FeedItem>, String?> {
        val base = channelUrl.substringBefore('?').trimEnd('/')
            .removeSuffix("/videos").removeSuffix("/shorts").removeSuffix("/streams").removeSuffix("/live")
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val response = post(
            "$origin/youtubei/v1/browse?key=${bootstrap.key}",
            JSONObject()
                .put("context", context("WEB", bootstrap.version))
                .put("continuation", continuation),
            origin,
        )
        val allowCollectionItems = tab in setOf("home", "playlists", "releases", "podcasts", "shows", "store", "channels") || tab.startsWith("/")
        val items = parseItems(response)
            .filter { (allowCollectionItems || (!it.channel && !it.playlist)) && it.communityPost == null && (tab != "shorts" || it.short) }
            .map { item ->
                val resolvedName = channelName.ifBlank { item.subtitle.takeUnless { it == "Unknown channel" }.orEmpty() }
                if (item.id.length == 11 && resolvedName.isNotBlank()) {
                    seedVideoDetails(item.id, item.title, resolvedName, base, channelAvatar, isUpcoming = item.upcoming)
                }
                item.copy(
                    subtitle = resolvedName,
                    channelThumbnail = item.channelThumbnail.ifBlank { channelAvatar },
                    channelVerified = item.channelVerified || channelVerified,
                    channelUrl = base,
                    short = tab == "shorts",
                    url = if (tab == "shorts") "https://www.youtube.com/shorts/${item.id}" else item.url,
                )
            }
            .distinctBy { it.id }
        val next = findChannelTabContinuation(response)?.takeIf { it != continuation }
        AppLog.event("channelPageMore tab=$tab items=${items.size} next=${next != null}")
        return items to next
    }

    fun communityPostComments(postId: String): List<CommunityComment> = communityPostThread(postId).comments

    fun communityPostThread(postId: String): CommunityPostThread {
        val postUrl = "https://www.youtube.com/post/$postId"
        val authenticatedData = if (signedIn()) {
            runCatching { initialData(get(postUrl, WEB_PLAYER_UA)) }.getOrNull()
        } else {
            null
        }
        var createCommentParams = authenticatedData?.let { findString(it, "createCommentParams") }
        // Public and signed-in post pages issue different continuation tokens. Reusing the
        // signed-in token without account headers still requests the entity-less response.
        val publicHtml = getPublicHtml("$postUrl?hl=en")
        var data = initialData(publicHtml)
        val publicKey = Regex("\"INNERTUBE_API_KEY\":\"([^\"]+)").find(publicHtml)?.groupValues?.get(1)
            ?: error("Unable to discover YouTube's public API key")
        val publicVersion = Regex("\"INNERTUBE_CLIENT_VERSION\":\"([^\"]+)").find(publicHtml)?.groupValues?.get(1)
            ?: error("Unable to discover YouTube's public client version")
        val comments = linkedMapOf<String, CommunityComment>()
        val signedCommentActions = mutableMapOf<String, VideoComment>()
        fun collectParsed(value: JSONObject) {
            // A Community BROWSE response already carries complete comments in entity
            // mutations. Parse those directly: authenticated responses do not always keep the
            // commentViewModel -> entityKey association used by watch-page comment rendering.
            var directItems = 0
            var entityCandidates = 0
            var firstEntityShape: String? = null
            fun scalar(node: Any?, key: String): String? = when (node) {
                is JSONObject -> {
                    (node.opt(key) as? String)?.takeIf(String::isNotBlank)
                        ?: node.keys().asSequence().mapNotNull { scalar(node.opt(it), key) }.firstOrNull()
                }
                is JSONArray -> (0 until node.length()).asSequence().mapNotNull { scalar(node.opt(it), key) }.firstOrNull()
                is String -> node.trim().takeIf { it.startsWith("{") || it.startsWith("[") }?.let { raw ->
                    runCatching {
                        if (raw.startsWith("{")) scalar(JSONObject(raw), key) else scalar(JSONArray(raw), key)
                    }.getOrNull()
                }
                else -> null
            }
            fun addEntity(entity: JSONObject) {
                entityCandidates++
                val properties = entity.opt("properties")
                val author = entity.opt("author")
                val toolbar = entity.opt("toolbar")
                val id = scalar(properties, "commentId").orEmpty()
                val body = scalar(properties, "content").orEmpty()
                if (firstEntityShape == null) firstEntityShape = "entityKeys=${entity.keys().asSequence().joinToString(",")} properties=${properties?.javaClass?.simpleName} author=${author?.javaClass?.simpleName} toolbar=${toolbar?.javaClass?.simpleName} id=${id.length} body=${body.length}"
                if (id.isBlank() || body.isBlank()) return
                val authorChannelId = scalar(author, "channelId") ?: scalar(author, "browseId")
                val ownByEntity = (author as? JSONObject)?.optBoolean("isCurrentUser", false) == true ||
                    (!authorChannelId.isNullOrBlank() && authorChannelId == signedInCommentChannelId)
                if (directItems == 0) {
                    AppLog.event("community comment first signedCh=$signedInCommentChannelId authorCh=$authorChannelId own=$ownByEntity")
                }
                comments[id] = CommunityComment(
                    id = id,
                    author = scalar(author, "displayName")
                        ?: scalar(properties, "authorButtonA11y")
                        ?: "YouTube user",
                    text = body,
                    published = scalar(properties, "publishedTime").orEmpty(),
                    likes = scalar(toolbar, "likeCountNotliked")
                        ?: scalar(toolbar, "likeCountA11y").orEmpty(),
                    avatar = highResolutionAvatarUrl(scalar(author, "avatarThumbnailUrl").orEmpty()),
                    isOwn = ownByEntity,
                )
                directItems++
            }
            fun visit(node: Any?) {
                when (node) {
                    is JSONObject -> {
                        when (val rawEntity = node.opt("commentEntityPayload")) {
                            is JSONObject -> addEntity(rawEntity)
                            is String -> runCatching { JSONObject(rawEntity) }.getOrNull()?.let(::addEntity)
                        }
                        node.keys().forEach { visit(node.opt(it)) }
                    }
                    is JSONArray -> for (index in 0 until node.length()) visit(node.opt(index))
                }
            }
            visit(value)
            val parsed = parseVideoCommentPage(value)
            parsed.items.forEach { comment ->
                val actions = signedCommentActions[comment.id]
                val rendered = CommunityComment(
                    comment.id, comment.author, comment.text, comment.published, comment.likes,
                    highResolutionAvatarUrl(comment.avatar), maxOf(comment.replyCount, actions?.replyCount ?: 0),
                    comment.repliesContinuation ?: actions?.repliesContinuation,
                    comment.createReplyParams ?: actions?.createReplyParams,
                    (actions?.isOwn == true) || comment.isOwn,
                    actions?.updateParams ?: comment.updateParams,
                    actions?.updateIsReply ?: comment.updateIsReply,
                    actions?.updateApiUrl ?: comment.updateApiUrl,
                    actions?.deleteParams ?: comment.deleteParams,
                    comment.reportParams,
                    comment.reportFlowType,
                    comment.creatorHeart,
                    comment.creatorHeartAvatar,
                    comment.heartAction ?: actions?.heartAction,
                    comment.unheartAction ?: actions?.unheartAction,
                    actions?.moderateRemoveAction ?: comment.moderateRemoveAction,
                    actions?.hideUserAction ?: comment.hideUserAction,
                )
                val entity = comments[comment.id]
                comments[comment.id] = if (entity == null) rendered else entity.copy(
                    replyCount = rendered.replyCount,
                    repliesContinuation = rendered.repliesContinuation,
                    createReplyParams = rendered.createReplyParams,
                    isOwn = rendered.isOwn,
                    updateParams = rendered.updateParams,
                    creatorHeart = rendered.creatorHeart || entity.creatorHeart,
                    creatorHeartAvatar = rendered.creatorHeartAvatar.ifBlank { entity.creatorHeartAvatar },
                    heartAction = rendered.heartAction ?: entity.heartAction,
                    unheartAction = rendered.unheartAction ?: entity.unheartAction,
                    updateIsReply = rendered.updateIsReply,
                    updateApiUrl = rendered.updateApiUrl,
                    deleteParams = rendered.deleteParams,
                    reportParams = rendered.reportParams ?: entity.reportParams,
                    reportFlowType = rendered.reportFlowType.ifBlank { entity.reportFlowType },
                    moderateRemoveAction = rendered.moderateRemoveAction ?: entity.moderateRemoveAction,
                    hideUserAction = rendered.hideUserAction ?: entity.hideUserAction,
                )
            }
            createCommentParams = createCommentParams ?: parsed.createCommentParams
            AppLog.event("community comment payloads candidates=$entityCandidates direct=$directItems rendered=${parsed.items.size} total=${comments.size} shape=${firstEntityShape ?: "none"}")
        }
        // Community post pages use the same comments-section bootstrap and current entity
        // renderers as watch pages. Using arbitrary page continuations can select a post/feed
        // continuation instead, yielding empty comments or author-less placeholder entities.
        val initialPublicContinuation = findPostCommentsContinuation(data)?.token
        val initialSignedContinuation = authenticatedData?.let { findPostCommentsContinuation(it)?.token } ?: initialPublicContinuation
        var continuation = initialPublicContinuation
        if (YouTubeRepository.signedIn()) {
            initialSignedContinuation?.let { signedToken ->
                val signedBootstrap = bootstrap("https://www.youtube.com", "WEB")
                ensureSignedInCommentChannelId(signedBootstrap.origin, signedBootstrap)
                val desktopContext = context("WEB", signedBootstrap.version).apply {
                    optJSONObject("client")?.apply {
                        put("platform", "DESKTOP")
                        put("userAgent", WEB_PLAYER_UA)
                        put("originalUrl", postUrl)
                    }
                }
                val signedPage = runCatching {
                    post("https://www.youtube.com/youtubei/v1/browse?key=${signedBootstrap.key}",
                        JSONObject().put("context", desktopContext).put("continuation", signedToken), signedBootstrap.origin, userAgent = WEB_PLAYER_UA)
                }.getOrNull()
                if (signedPage != null) {
                    createCommentParams = createCommentParams ?: findString(signedPage, "createCommentParams")
                    var signedItems = parseVideoCommentPage(signedPage).items
                    if (signedItems.none { it.updateParams != null || it.deleteParams != null } && authenticatedData != null) {
                        val htmlItems = parseVideoCommentPage(authenticatedData).items
                        if (htmlItems.any { it.updateParams != null || it.deleteParams != null }) {
                            signedItems = htmlItems
                        }
                    }
                    if (signedItems.none { it.updateParams != null || it.deleteParams != null }) {
                        val androidContext = JSONObject().put(
                            "client",
                            JSONObject()
                                .put("clientName", "ANDROID")
                                .put("clientVersion", "19.44.38")
                                .put("androidSdkVersion", 34)
                                .put("hl", "en")
                                .put("gl", "US"),
                        )
                        val androidPage = runCatching {
                            post(
                                "https://www.youtube.com/youtubei/v1/browse?key=${signedBootstrap.key}",
                                JSONObject().put("context", androidContext).put("continuation", signedToken),
                                signedBootstrap.origin,
                            )
                        }.getOrNull()
                        if (androidPage != null) {
                            val androidItems = parseVideoCommentPage(androidPage).items
                            AppLog.event("community android signed items=${androidItems.size} own=${androidItems.count { it.isOwn }} edit=${androidItems.count { it.updateParams != null }} del=${androidItems.count { it.deleteParams != null }}")
                            if (androidItems.any { it.updateParams != null || it.deleteParams != null || it.isOwn }) {
                                signedItems = androidItems
                            }
                        }
                    }
                    val soleReplyParams = findString(signedPage, "createReplyParams").takeIf { signedItems.size == 1 }
                    signedItems.forEach { signedCommentActions[it.id] = if (it.createReplyParams == null) it.copy(createReplyParams = soleReplyParams) else it }
                    AppLog.event("community signed comment actions items=${signedCommentActions.size} replyable=${signedCommentActions.values.count { it.createReplyParams != null }} own=${signedCommentActions.values.count { it.isOwn }} editable=${signedCommentActions.values.count { it.updateParams != null }} deletable=${signedCommentActions.values.count { it.deleteParams != null }}")
                }
            }
        }
        val seen = mutableSetOf<String>()
        repeat(4) { page ->
            val token = continuation ?: return@repeat
            if (!seen.add(token)) return@repeat
            // Community post continuations are CONTINUATION_REQUEST_TYPE_BROWSE. Unlike
            // watch-page comments, sending this token to /next returns no usable thread.
            AppLog.event("community comments post=$postId page=$page endpoint=/youtubei/v1/browse")
            // Signed-in BROWSE currently returns commentViewModels without their backing
            // commentEntityPayload mutations. Read this public thread without account headers;
            // writes still use the authenticated createCommentParams path below.
            val publicContext = JSONObject().put("client", JSONObject()
                .put("clientName", "WEB").put("clientVersion", publicVersion)
                .put("hl", "en").put("gl", "US"))
            data = postPublicCommunity("https://www.youtube.com/youtubei/v1/browse?key=$publicKey",
                JSONObject().put("context", publicContext).put("continuation", token), publicVersion, postUrl)
            createCommentParams = createCommentParams ?: findString(data, "createCommentParams")
            collectParsed(data)
            continuation = parseVideoCommentPage(data).continuation
        }
        // Authenticated BROWSE can observe a just-created comment before the public thread
        // cache does. Keep those signed-only rows so optimistic UI entries can be reconciled
        // immediately with their real ids and mutation commands.
        signedCommentActions.values.forEach { signed ->
            if (signed.id !in comments && signed.text.isNotBlank()) comments[signed.id] = CommunityComment(
                signed.id, signed.author, signed.text, signed.published, signed.likes,
                highResolutionAvatarUrl(signed.avatar), signed.replyCount, signed.repliesContinuation,
                signed.createReplyParams, signed.isOwn, signed.updateParams, signed.updateIsReply,
                signed.updateApiUrl, signed.deleteParams,
            )
        }
        AppLog.event("community comments post=$postId items=${comments.size}")
        return CommunityPostThread(comments.values.toList(), createCommentParams)
    }

    fun postCommunityComment(params: String, text: String): CommunityComment {
        val comment = postCommentWithParams(params, text)
        val identity = if (comment.author == "You" || comment.avatar.isBlank()) runCatching { signedInChannelInfo() }.getOrNull() else null
        return CommunityComment(
            comment.id,
            identity?.name ?: comment.author,
            comment.text,
            comment.published,
            comment.likes,
            highResolutionAvatarUrl(identity?.thumbnail ?: comment.avatar),
            comment.replyCount,
            comment.repliesContinuation,
            comment.createReplyParams,
            true,
            comment.updateParams,
            comment.updateIsReply,
            comment.updateApiUrl,
            comment.deleteParams,
        )
    }

    fun communityRepliesPage(continuation: String): CommunityReplyPage {
        val publicHtml = getPublicHtml("https://www.youtube.com/?hl=en")
        val key = Regex("\"INNERTUBE_API_KEY\":\"([^\"]+)").find(publicHtml)?.groupValues?.get(1)
            ?: error("Unable to discover YouTube's public API key")
        val version = Regex("\"INNERTUBE_CLIENT_VERSION\":\"([^\"]+)").find(publicHtml)?.groupValues?.get(1)
            ?: error("Unable to discover YouTube's public client version")
        val publicContext = JSONObject().put("client", JSONObject()
            .put("clientName", "WEB").put("clientVersion", version)
            .put("hl", "en").put("gl", "US"))
        val response = postPublicCommunity(
            "https://www.youtube.com/youtubei/v1/browse?key=$key",
            JSONObject().put("context", publicContext).put("continuation", continuation),
            version,
            "https://www.youtube.com/",
        )
        val publicPage = parseVideoCommentPage(response)
        val signedBootstrap = bootstrap("https://www.youtube.com", "WEB")
        ensureSignedInCommentChannelId(signedBootstrap.origin, signedBootstrap)
        val signedResponse = if (signedIn()) runCatching {
            val desktopContext = context("WEB", signedBootstrap.version).apply {
                optJSONObject("client")?.apply {
                    put("platform", "DESKTOP")
                    put("userAgent", WEB_PLAYER_UA)
                }
            }
            post(
                "https://www.youtube.com/youtubei/v1/browse?key=${signedBootstrap.key}",
                JSONObject().put("context", desktopContext).put("continuation", continuation),
                signedBootstrap.origin,
                userAgent = WEB_PLAYER_UA,
            )
        }.getOrNull() else null
        val signedPage = signedResponse?.let(::parseVideoCommentPage)
        val signedItems = signedPage?.items.orEmpty().associateBy { it.id }
        val createReplyParams = signedResponse?.let { findString(it, "createReplyParams") }
        val publicIds = publicPage.items.mapTo(mutableSetOf()) { it.id }
        val sourceItems = if (publicPage.items.isNotEmpty()) {
            publicPage.items + signedPage?.items.orEmpty().filterNot { it.id in publicIds }
        } else signedPage?.items.orEmpty()
        val replies = sourceItems.map { comment ->
            val signed = signedItems[comment.id]
            CommunityComment(
                comment.id, comment.author, comment.text, comment.published, comment.likes,
                highResolutionAvatarUrl(comment.avatar), maxOf(comment.replyCount, signed?.replyCount ?: 0),
                comment.repliesContinuation ?: signed?.repliesContinuation,
                comment.createReplyParams ?: signed?.createReplyParams,
                (signed?.isOwn == true) || comment.isOwn,
                signed?.updateParams ?: comment.updateParams,
                signed?.updateIsReply ?: comment.updateIsReply,
                signed?.updateApiUrl ?: comment.updateApiUrl,
                signed?.deleteParams ?: comment.deleteParams,
                comment.reportParams,
                comment.reportFlowType,
                comment.creatorHeart,
                comment.creatorHeartAvatar,
                comment.heartAction ?: signed?.heartAction,
                comment.unheartAction ?: signed?.unheartAction,
                signed?.moderateRemoveAction ?: comment.moderateRemoveAction,
                signed?.hideUserAction ?: comment.hideUserAction,
            )
        }
        AppLog.event("community replies items=${replies.size} next=${publicPage.continuation != null || signedPage?.continuation != null} replyable=${createReplyParams != null} own=${replies.count { it.isOwn }} editable=${replies.count { it.updateParams != null }} deletable=${replies.count { it.deleteParams != null }}")
        return CommunityReplyPage(
            replies,
            publicPage.continuation ?: signedPage?.continuation,
            createReplyParams,
        )
    }

    fun postCommunityReply(params: String, text: String): CommunityComment {
        val reply = postCommentReply(params, text)
        val identity = if (reply.author == "You" || reply.avatar.isBlank()) runCatching { signedInChannelInfo() }.getOrNull() else null
        return CommunityComment(
            reply.id,
            identity?.name ?: reply.author,
            reply.text,
            reply.published,
            reply.likes,
            highResolutionAvatarUrl(identity?.thumbnail ?: reply.avatar),
            reply.replyCount,
            reply.repliesContinuation,
            reply.createReplyParams,
            true,
            reply.updateParams,
            reply.updateIsReply,
            reply.updateApiUrl,
            reply.deleteParams,
        )
    }

    fun updateCommunityComment(comment: CommunityComment, text: String): CommunityComment {
        val params = comment.updateParams ?: error("YouTube did not provide permission to edit this comment")
        val updated = updateComment(params, text, comment.updateIsReply, comment.updateApiUrl)
        return comment.copy(
            text = text.trim(),
            published = updated.published.ifBlank { comment.published },
            updateParams = updated.updateParams ?: comment.updateParams,
            updateIsReply = updated.updateIsReply || comment.updateIsReply,
            updateApiUrl = updated.updateApiUrl ?: comment.updateApiUrl,
            deleteParams = updated.deleteParams ?: comment.deleteParams,
        )
    }

    fun deleteCommunityComment(postId: String, comment: CommunityComment, allowModeration: Boolean = false) {
        deleteComment("", VideoComment(
            id = comment.id,
            author = comment.author,
            text = comment.text,
            published = comment.published,
            likes = comment.likes,
            avatar = comment.avatar,
            isOwn = comment.isOwn || allowModeration,
            deleteParams = comment.deleteParams ?: deleteCommentParams(postId, comment.id),
        ), allowModeration = allowModeration)
    }

    private fun signedInChannelInfo(): ChannelInfo {
        signedInChannelInfo?.let { return it }
        val page = channelPage(ownChannelUrl())
        return ChannelInfo(page.name, page.avatar).also { signedInChannelInfo = it }
    }

    fun loadArtwork(url: String): android.graphics.Bitmap? {
        val normalized = when {
            url.startsWith("//") -> "https:$url"
            url.startsWith("http://") || url.startsWith("https://") -> url
            else -> return null
        }
        val request = Request.Builder().url(normalized)
            .header("User-Agent", UA)
            .header("Referer", "https://music.youtube.com/")
            .build()
        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@use null
            response.body?.byteStream()?.use(android.graphics.BitmapFactory::decodeStream)
        }
    }

    private data class InternalContinuation(val token: String, val apiPath: String)

    private fun continuationRequest(value: JSONObject): InternalContinuation? {
        val endpoint = value.optJSONObject("continuationEndpoint") ?: value
        val token = endpoint.optJSONObject("continuationCommand")?.optString("token").orEmpty()
        if (token.isBlank()) return null
        val apiPath = endpoint.optJSONObject("commandMetadata")?.optJSONObject("webCommandMetadata")
            ?.optString("apiUrl").orEmpty().takeIf { it.startsWith("/youtubei/") }
            ?: "/youtubei/v1/browse"
        return InternalContinuation(token, apiPath)
    }

    private fun findCommunityCommentsContinuation(value: Any?): InternalContinuation? = when (value) {
        is JSONObject -> {
            if (value.optString("targetId") == "comments-section" ||
                value.optString("sectionIdentifier") == "comment-item-section") {
                findObject(value, "continuationEndpoint")?.let(::continuationRequest)
            } else {
                value.optJSONObject("continuationEndpoint")?.let(::continuationRequest)
                    ?.takeIf { it.apiPath.contains("/next") }
                    ?: value.keys().asSequence().mapNotNull { findCommunityCommentsContinuation(value.opt(it)) }.firstOrNull()
            }
        }
        is JSONArray -> (0 until value.length()).asSequence().mapNotNull { findCommunityCommentsContinuation(value.opt(it)) }.firstOrNull()
        else -> null
    }

    /**
     * Community post detail pages currently expose their initial comments continuation in an
     * itemSectionRenderer without the comments-section targetId used by watch pages. Select the
     * BROWSE endpoint from that section instead of applying the watch-page-only target check.
     */
    private fun findPostCommentsContinuation(value: Any?): InternalContinuation? = when (value) {
        is JSONObject -> {
            val section = value.optJSONObject("itemSectionRenderer")
            val items = section?.optJSONArray("contents")
            var match: InternalContinuation? = null
            if (items != null) for (index in 0 until items.length()) {
                val renderer = items.optJSONObject(index)?.optJSONObject("continuationItemRenderer") ?: continue
                val request = renderer.optJSONObject("continuationEndpoint")?.let(::continuationRequest)
                if (request?.apiPath?.contains("/browse") == true) {
                    match = request
                    break
                }
            }
            match ?: value.keys().asSequence().mapNotNull { findPostCommentsContinuation(value.opt(it)) }.firstOrNull()
        }
        is JSONArray -> (0 until value.length()).asSequence().mapNotNull { findPostCommentsContinuation(value.opt(it)) }.firstOrNull()
        else -> null
    }

    private fun findTopLevelCommentsContinuation(value: Any?): InternalContinuation? {
        if (value is JSONObject) {
            val command = value.optJSONObject("reloadContinuationItemsCommand")
                ?: value.optJSONObject("appendContinuationItemsAction")
            val items = command?.optJSONArray("continuationItems")
            if (items != null) {
                for (index in items.length() - 1 downTo 0) {
                    items.optJSONObject(index)?.optJSONObject("continuationItemRenderer")
                        ?.optJSONObject("continuationEndpoint")?.let(::continuationRequest)?.let { return it }
                }
            }
            value.keys().forEach { findTopLevelCommentsContinuation(value.opt(it))?.let { return it } }
        } else if (value is JSONArray) {
            for (index in 0 until value.length()) findTopLevelCommentsContinuation(value.opt(index))?.let { return it }
        }
        return null
    }
    fun musicLibraryPlaylists(): List<FeedItem> {
        val origin = "https://music.youtube.com"
        val bootstrap = bootstrap(origin, "WEB_REMIX")
        val likedPlaylists = runCatching {
            val response = post(
                "$origin/youtubei/v1/browse?key=${bootstrap.key}",
                JSONObject()
                    .put("context", context("WEB_REMIX", bootstrap.version))
                    .put("browseId", "FEmusic_liked_playlists"),
                origin,
            )
            parseItems(response).filter { it.playlist && !it.id.equals("SE", ignoreCase = true) }
        }.onFailure { AppLog.failure("music liked playlists", it) }.getOrDefault(emptyList())
        val landingPlaylists = runCatching {
            val response = post(
                "$origin/youtubei/v1/browse?key=${bootstrap.key}",
                JSONObject()
                    .put("context", context("WEB_REMIX", bootstrap.version))
                    .put("browseId", "FEmusic_library_landing"),
                origin,
            )
            parseItems(response).filter { it.playlist && !it.id.equals("SE", ignoreCase = true) }
        }.onFailure { AppLog.failure("music landing playlists", it) }.getOrDefault(emptyList())
        return (likedPlaylists + landingPlaylists).distinctBy { it.id }
    }

    fun music(): List<FeedItem> {
        val home = musicHome().sections.flatMap { it.items }
        val playlists = if (signedIn()) runCatching {
            musicLibraryPlaylists()
        }.onFailure { AppLog.failure("music library playlists", it) }.getOrDefault(emptyList()) else emptyList()
        activeMusicQuery = null
        return (playlists + home).distinctBy { "${it.playlist}:${it.id}" }
    }

    fun musicHome(category: MusicCategory? = null): MusicHomePage {
        AppLog.event("music home category=${category?.title ?: "All"} started")
        val origin = "https://music.youtube.com"
        val bootstrap = bootstrap(origin, "WEB_REMIX")
        val request = JSONObject().put("context", context("WEB_REMIX", bootstrap.version))
            .put("browseId", category?.browseId?.ifBlank { "FEmusic_home" } ?: "FEmusic_home")
        category?.params?.takeIf(String::isNotBlank)?.let { request.put("params", it) }
        val response = post("$origin/youtubei/v1/browse?key=${bootstrap.key}", request, origin)
        musicHomeToken = findNextContinuationToken(response, null)
        activeMusicQuery = null
        val categories = parseMusicCategories(response)
        val homeSections = parseMusicHomeSections(response).mapNotNull { section ->
            audioOnlyMusicItems(section.items).takeIf { it.isNotEmpty() }?.let { section.copy(items = it) }
        }.ifEmpty {
            audioOnlyMusicItems(parseItems(response)).takeIf { it.isNotEmpty() }
                ?.let { listOf(MusicHomeSection("For you", items = it)) }.orEmpty()
        }
        val historyItems = if (category == null && signedIn()) runCatching {
            val historyResponse = post("$origin/youtubei/v1/browse?key=${bootstrap.key}", JSONObject()
                .put("context", context("WEB_REMIX", bootstrap.version))
                .put("browseId", "FEmusic_history"), origin)
            parseItems(historyResponse)
                .filter { !it.playlist && !it.channel && !it.musicVideo && it.id.length == 11 }
                .distinctBy { it.id }
                .take(30)
        }.onFailure { AppLog.failure("music native history", it) }.getOrDefault(emptyList()) else emptyList()
        val userPlaylists = if (category == null && signedIn()) runCatching {
            musicLibraryPlaylists()
        }.onFailure { AppLog.failure("music library playlists", it) }.getOrDefault(emptyList()) else emptyList()
        val baseSections = mutableListOf<MusicHomeSection>()
        val listenAgainStrapline = homeSections.firstOrNull { it.title.contains("listen again", true) }?.strapline.orEmpty()
        if (historyItems.isNotEmpty()) {
            baseSections += MusicHomeSection("Listen Again", strapline = listenAgainStrapline, items = historyItems, horizontal = true)
        }
        if (userPlaylists.isNotEmpty()) {
            baseSections += MusicHomeSection("Playlists", strapline = "Your playlists", items = userPlaylists, horizontal = true)
        }
        val remainingSections = homeSections.filterNot {
            it.title.contains("continue", true) || it.title.contains("listen again", true) || it.title.equals("playlists", ignoreCase = true)
        }
        val sections = if (baseSections.isNotEmpty()) baseSections + remainingSections else homeSections
        musicHomeRadioSeed = sections.asReversed().asSequence().flatMap { it.items.asReversed().asSequence() }
            .firstOrNull { !it.playlist && !it.channel && it.id.length == 11 }?.id
        musicHomeRadioMode = false
        val allCategories = (listOf(MusicCategory("All", "FEmusic_home")) + categories).distinctBy { it.title }
        AppLog.event("music home categories=${allCategories.size} sections=${sections.size} items=${sections.sumOf { it.items.size }} nativeHistory=${historyItems.size}")
        return MusicHomePage(allCategories, sections, musicHomeToken != null || musicHomeRadioSeed != null)
    }

    fun musicHomeContinuation(): MusicHomePage {
        val origin = "https://music.youtube.com"
        val bootstrap = bootstrap(origin, "WEB_REMIX")
        val token = musicHomeToken
        val endpoint: String
        val body = JSONObject().put("context", context("WEB_REMIX", bootstrap.version))
        if (token != null) {
            endpoint = if (musicHomeRadioMode) "next" else "browse"
            body.put("continuation", token)
        } else {
            val seed = musicHomeRadioSeed ?: return MusicHomePage(emptyList(), emptyList())
            musicHomeRadioMode = true
            endpoint = "next"
            body.put("videoId", seed)
                .put("playlistId", "RDAMVM$seed")
                .put("enablePersistentPlaylistPanel", true)
                .put("isAudioOnly", true)
        }
        val response = post("$origin/youtubei/v1/$endpoint?key=${bootstrap.key}", body, origin)
        musicHomeToken = if (musicHomeRadioMode) findRadioContinuationToken(response, token)
            else findNextContinuationToken(response, token)
        var sections = parseMusicHomeSections(response).mapNotNull { section ->
            audioOnlyMusicItems(section.items).takeIf { it.isNotEmpty() }?.let { section.copy(items = it) }
        }
        if (sections.isEmpty()) {
            val seed = musicHomeRadioSeed
            val items = parseItems(response).filter { !it.playlist && !it.channel && !it.musicVideo && it.id.length == 11 && it.id != seed }
                .distinctBy { it.id }
            if (items.isNotEmpty()) sections = listOf(MusicHomeSection("More for you", items = items, horizontal = false))
        }
        sections.asReversed().asSequence().flatMap { it.items.asReversed().asSequence() }
            .firstOrNull { !it.playlist && !it.channel && it.id.length == 11 }?.id?.let { musicHomeRadioSeed = it }
        val hasMore = musicHomeToken != null || musicHomeRadioSeed != null
        AppLog.event("music home continuation endpoint=$endpoint radio=$musicHomeRadioMode sections=${sections.size} items=${sections.sumOf { it.items.size }} hasMore=$hasMore")
        return MusicHomePage(emptyList(), sections, hasMore)
    }

    private fun parseMusicCategories(root: Any): List<MusicCategory> {
        val result = linkedMapOf<String, MusicCategory>()
        fun visit(value: Any?) {
            when (value) {
                is JSONObject -> {
                    val categoryButton = value.optJSONObject("musicNavigationButtonRenderer")
                    val categoryChip = value.optJSONObject("chipCloudChipRenderer")
                    (categoryButton ?: categoryChip)?.let { button ->
                        val title = text(button.opt("buttonText")).orEmpty()
                            .ifBlank { text(button.opt("text")).orEmpty() }.trim()
                        val endpoint = button.optJSONObject("clickCommand")?.optJSONObject("browseEndpoint")
                            ?: button.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")
                        val browseId = endpoint?.optString("browseId").orEmpty()
                        if (title.isNotBlank() && browseId.isNotBlank()) result[title] = MusicCategory(title, browseId, endpoint?.optString("params").orEmpty())
                    }
                    value.keys().forEach { visit(value.opt(it)) }
                }
                is JSONArray -> for (index in 0 until value.length()) visit(value.opt(index))
            }
        }
        visit(root)
        return result.values.toList()
    }

    private fun parseMusicHomeSections(root: Any): List<MusicHomeSection> {
        val result = mutableListOf<MusicHomeSection>()
        fun add(renderer: JSONObject, horizontal: Boolean) {
            val header = renderer.optJSONObject("header")
            val basic = header?.optJSONObject("musicCarouselShelfBasicHeaderRenderer")
                ?: header?.optJSONObject("musicShelfHeaderRenderer")
            val title = text(basic?.opt("title")) ?: text(renderer.opt("title")).orEmpty().trim()
            val strapline = text(basic?.opt("strapline")).orEmpty().trim()
            val browseId = basic?.optJSONObject("title")?.optJSONArray("runs")?.optJSONObject(0)
                ?.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")?.optString("browseId")
                ?: renderer.optJSONObject("title")?.optJSONArray("runs")?.optJSONObject(0)
                ?.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")?.optString("browseId")
                ?: renderer.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")?.optString("browseId")
            val contents = renderer.optJSONArray("contents") ?: renderer.optJSONArray("items") ?: JSONArray()
            val items = audioOnlyMusicItems(parseItems(contents)).distinctBy { "${it.playlist}:${it.channel}:${it.id}" }
            if (items.isNotEmpty()) result += MusicHomeSection(
                title.ifBlank { strapline.ifBlank { "For you" } },
                if (title.isBlank()) "" else strapline,
                items,
                horizontal,
                findContinuationToken(renderer),
                browseId = browseId,
            )
        }
        fun visit(value: Any?) {
            when (value) {
                is JSONObject -> {
                    val carousel = value.optJSONObject("musicCarouselShelfRenderer")
                        ?: value.optJSONObject("musicImmersiveCarouselShelfRenderer")
                        ?: value.optJSONObject("gridRenderer")
                    val shelf = value.optJSONObject("musicShelfRenderer")
                    when {
                        carousel != null -> add(carousel, true)
                        shelf != null -> add(shelf, false)
                        else -> value.keys().forEach { visit(value.opt(it)) }
                    }
                }
                is JSONArray -> for (index in 0 until value.length()) visit(value.opt(index))
            }
        }
        visit(root)
        return result.distinctBy { section -> section.title to section.items.joinToString { it.id } }
    }

    private fun parseMusicSearchSections(root: Any): List<MusicHomeSection> {
        val result = mutableListOf<MusicHomeSection>()
        val seenItems = mutableSetOf<String>()
        fun add(renderer: JSONObject, fallbackTitle: String, horizontal: Boolean, selfRenderer: String? = null) {
            val title = text(renderer.opt("title")).orEmpty().trim().ifBlank { fallbackTitle }
            val contents = renderer.optJSONArray("contents") ?: renderer.optJSONArray("items")
            // Search list rows can depend on metadata stored on their parent shelf.
            // Parse the complete renderer first; use the bare contents only as a fallback.
            val wrapped = selfRenderer?.let { JSONObject().put(it, renderer) } ?: renderer
            val complete = parseItems(wrapped)
            val parsed = complete.ifEmpty { contents?.let(::parseItems).orEmpty() }
            val items = audioOnlyMusicItems(parsed)
                .filterNot { it.musicVideo }
                .distinctBy { "${it.playlist}:${it.channel}:${it.id}" }
                .filter { seenItems.add("${it.playlist}:${it.channel}:${it.id}") }
            if (items.isEmpty()) return
            AppLog.event("music search renderer=$fallbackTitle title=$title raw=${parsed.size} kept=${items.size} contents=${contents?.length() ?: 0}")
            val browse = findObject(renderer.opt("bottomEndpoint"), "browseEndpoint")?.optJSONObject("browseEndpoint")
                ?: findObject(renderer.opt("moreContentButton"), "browseEndpoint")?.optJSONObject("browseEndpoint")
            val search = findObject(renderer.opt("bottomEndpoint"), "searchEndpoint")?.optJSONObject("searchEndpoint")
                ?: findObject(renderer.opt("moreContentButton"), "searchEndpoint")?.optJSONObject("searchEndpoint")
            result += MusicHomeSection(
                title = title,
                items = items,
                horizontal = horizontal,
                continuation = findNextContinuationToken(renderer, null),
                browseId = browse?.optString("browseId")?.takeIf(String::isNotBlank),
                endpointParams = browse?.optString("params").orEmpty().ifBlank { search?.optString("params").orEmpty() },
                endpointQuery = search?.optString("query").orEmpty(),
            )
        }
        fun visit(value: Any?) {
            when (value) {
                is JSONObject -> when {
                    value.has("musicCardShelfRenderer") -> add(value.getJSONObject("musicCardShelfRenderer"), "Top result", true, "musicCardShelfRenderer")
                    value.has("musicShelfRenderer") -> add(value.getJSONObject("musicShelfRenderer"), "Results", false)
                    value.has("musicCarouselShelfRenderer") -> add(value.getJSONObject("musicCarouselShelfRenderer"), "Results", true)
                    value.has("musicImmersiveCarouselShelfRenderer") -> add(value.getJSONObject("musicImmersiveCarouselShelfRenderer"), "Results", true)
                    value.has("gridRenderer") -> add(value.getJSONObject("gridRenderer"), "Results", true)
                    value.has("itemSectionRenderer") -> add(value.getJSONObject("itemSectionRenderer"), "Results", false)
                    else -> value.keys().forEach { visit(value.opt(it)) }
                }
                is JSONArray -> for (index in 0 until value.length()) visit(value.opt(index))
            }
        }
        visit(root)
        return result
    }

    fun musicUpNextQueue(videoId: String): List<FeedItem> {
        val origin = "https://music.youtube.com"
        val bootstrap = bootstrap(origin, "WEB_REMIX")
        val response = post("$origin/youtubei/v1/next?key=${bootstrap.key}", JSONObject()
            .put("context", context("WEB_REMIX", bootstrap.version))
            .put("videoId", videoId)
            .put("playlistId", "RDAMVM$videoId")
            .put("enablePersistentPlaylistPanel", true)
            .put("isAudioOnly", true), origin)
        val candidates = parseItems(response).filter {
            it.id.length == 11 && it.id != videoId && !it.channel && !it.playlist && !it.musicVideo
        }
        AppLog.event("music up next response video=$videoId candidates=${candidates.size} ids=${candidates.take(4).joinToString { it.id }}")
        return candidates.distinctBy { it.id }
    }

    fun musicUpNext(videoId: String): FeedItem? = musicUpNextQueue(videoId).firstOrNull()

    fun musicSectionContinuation(token: String): MusicHomeSection {
        val origin = "https://music.youtube.com"
        val bootstrap = bootstrap(origin, "WEB_REMIX")
        val response = post("$origin/youtubei/v1/browse?key=${bootstrap.key}", JSONObject()
            .put("context", context("WEB_REMIX", bootstrap.version))
            .put("continuation", token), origin)
        val parsed = parseMusicHomeSections(response)
        val items = audioOnlyMusicItems(parsed.flatMap { it.items }.ifEmpty { parseItems(response) })
            .distinctBy { "${it.playlist}:${it.channel}:${it.id}" }
        val next = findNextContinuationToken(response, token)
        AppLog.event("music shelf continuation items=${items.size} hasMore=${next != null}")
        return MusicHomeSection("", items = items, horizontal = true, continuation = next)
    }

    fun musicPlaylistPage(playlistId: String, seedVideoId: String? = null): PlaylistPage {
        val origin = "https://music.youtube.com"
        val bootstrap = bootstrap(origin, "WEB_REMIX")
        val normalizedId = playlistId.removePrefix("VL")
        if (normalizedId.startsWith("RD")) {
            val resolvedSeed = seedVideoId?.takeIf { it.length == 11 }
                ?: if (normalizedId.startsWith("RDAMVM") && normalizedId.length >= 17) normalizedId.removePrefix("RDAMVM").take(11)
                else if (normalizedId.length == 13) normalizedId.removePrefix("RD")
                else null
            val body = JSONObject()
                .put("context", context("WEB_REMIX", bootstrap.version))
                .put("playlistId", normalizedId)
                .put("isAudioOnly", true)
            if (!resolvedSeed.isNullOrBlank()) {
                body.put("videoId", resolvedSeed)
            }
            val response = runCatching {
                post("$origin/youtubei/v1/next?key=${bootstrap.key}", body, origin)
            }.getOrNull()
            val panel = response?.optJSONObject("contents")?.optJSONObject("twoColumnWatchNextResults")
                ?.optJSONObject("playlist")?.optJSONObject("playlist")
                ?: response?.optJSONObject("contents")?.optJSONObject("singleColumnMusicWatchNextResultsRenderer")
                    ?.optJSONObject("tabbedRenderer")?.optJSONObject("watchNextTabbedResultsRenderer")
            val target = panel ?: response
            val items = if (target != null) parsePlaylistVideos(target).filterNot { it.playlist || it.channel } else emptyList()
            if (items.isNotEmpty()) {
                val ordered = if (!resolvedSeed.isNullOrBlank()) {
                    val sIdx = items.indexOfFirst { it.id == resolvedSeed }
                    if (sIdx > 0) listOf(items[sIdx]) + items.filterIndexed { i, _ -> i != sIdx }
                    else items
                } else items
                return PlaylistPage(ordered.distinctBy { it.id }, editable = false, deletable = false)
            }
        }
        val browseId = if (normalizedId.startsWith("MPRE") || normalizedId.startsWith("VL")) normalizedId else "VL$normalizedId"
        var page = post("$origin/youtubei/v1/browse?key=${bootstrap.key}", JSONObject()
            .put("context", context("WEB_REMIX", bootstrap.version))
            .put("browseId", browseId), origin)
        val initialPage = page
        fun shelf(response: JSONObject): JSONObject? =
            findObject(response, "musicPlaylistShelfRenderer")?.optJSONObject("musicPlaylistShelfRenderer")
                ?: findObject(response, "musicPlaylistShelfContinuation")?.optJSONObject("musicPlaylistShelfContinuation")
                ?: findObject(response, "musicShelfRenderer")?.optJSONObject("musicShelfRenderer")
        val headerObj = findObject(initialPage, "musicResponsiveHeaderRenderer")?.optJSONObject("musicResponsiveHeaderRenderer")
            ?: findObject(initialPage, "musicDetailHeaderRenderer")?.optJSONObject("musicDetailHeaderRenderer")
            ?: findObject(initialPage, "musicEditablePlaylistDetailHeaderRenderer")
                ?.optJSONObject("musicEditablePlaylistDetailHeaderRenderer")
                ?.optJSONObject("header")
                ?.let { it.optJSONObject("musicDetailHeaderRenderer") ?: it.optJSONObject("musicResponsiveHeaderRenderer") }
        val headerTitle = text(headerObj?.opt("title")).orEmpty()
        val headerSubtitle = (text(headerObj?.opt("subtitle")) ?: text(headerObj?.opt("straplineTextOne"))).orEmpty()
        val headerThumb = findThumbnail(headerObj?.opt("thumbnail"))?.let(::highResolutionPlaylistArtwork).orEmpty()
        fun tracks(response: JSONObject): List<FeedItem> {
            return shelf(response)?.let(::parsePlaylistVideos).orEmpty().map { track ->
                track.copy(
                    thumbnail = if (headerThumb.isNotBlank() && (track.thumbnail.isBlank() || track.thumbnail.contains("i.ytimg.com/vi/"))) headerThumb else track.thumbnail,
                    subtitle = track.subtitle.ifBlank { headerSubtitle },
                )
            }
        }
        val output = tracks(page)
        val continuation = shelf(page)?.let { findNextContinuationToken(it, null) }
            ?: findNextContinuationToken(page, null)
        val items = output.filterNot { it.musicVideo }.distinctBy { item -> item.setVideoId.ifBlank { item.id } }
        val editable = findBoolean(initialPage, "isEditable") == true ||
            findObject(initialPage, "musicEditablePlaylistDetailHeaderRenderer") != null
        val deletable = editable && normalizedId.startsWith("PL")
        return PlaylistPage(
            items = items,
            editable = editable,
            deletable = deletable,
            title = headerTitle,
            subtitle = headerSubtitle,
            thumbnail = headerThumb,
            continuation = continuation,
        )
    }

    fun musicPlaylistContinuation(token: String): PlaylistPage {
        val origin = "https://music.youtube.com"
        val bootstrap = bootstrap(origin, "WEB_REMIX")
        val response = post("$origin/youtubei/v1/browse?key=${bootstrap.key}", JSONObject()
            .put("context", context("WEB_REMIX", bootstrap.version))
            .put("continuation", token), origin)
        val shelf = findObject(response, "musicPlaylistShelfContinuation")?.optJSONObject("musicPlaylistShelfContinuation")
            ?: findObject(response, "musicPlaylistShelfRenderer")?.optJSONObject("musicPlaylistShelfRenderer")
        val items = shelf?.let(::parsePlaylistVideos).orEmpty()
            .filterNot { it.musicVideo }
            .distinctBy { it.id }
        val next = shelf?.let { findNextContinuationToken(it, token) }
        AppLog.event("music playlist continuation items=${items.size} hasMore=${next != null}")
        return PlaylistPage(items, editable = false, deletable = false, continuation = next)
    }

    fun musicPlaylistVideos(playlistId: String, seedVideoId: String? = null): List<FeedItem> =
        musicPlaylistPage(playlistId, seedVideoId).items

    fun musicArtistPage(browseId: String): MusicArtistPage {
        val origin = "https://music.youtube.com"
        val bootstrap = bootstrap(origin, "WEB_REMIX")
        val cleanId = browseId.substringAfterLast("/").substringAfterLast("=")
        val response = post(
            "$origin/youtubei/v1/browse?key=${bootstrap.key}",
            JSONObject()
                .put("context", context("WEB_REMIX", bootstrap.version))
                .put("browseId", cleanId),
            origin,
        )
        val headerObj = response.optJSONObject("header")
        val immersiveHeader = headerObj?.optJSONObject("musicImmersiveHeaderRenderer")
            ?: headerObj?.optJSONObject("musicVisualHeaderRenderer")
            ?: headerObj?.optJSONObject("musicHeaderRenderer")
            ?: findObject(response, "musicImmersiveHeaderRenderer")?.optJSONObject("musicImmersiveHeaderRenderer")
            ?: findObject(response, "musicVisualHeaderRenderer")?.optJSONObject("musicVisualHeaderRenderer")

        val name = text(immersiveHeader?.opt("title"))?.trim().orEmpty().ifBlank { "Artist" }
        val description = text(immersiveHeader?.opt("description")).orEmpty().trim()

        val subButton = immersiveHeader?.optJSONObject("subscriptionButton")?.optJSONObject("subscribeButtonRenderer")
            ?: findObject(response, "subscribeButtonRenderer")?.optJSONObject("subscribeButtonRenderer")
        val channelId = subButton?.optString("channelId").orEmpty().ifBlank { cleanId }
        val subscribers = text(subButton?.opt("longSubscriberCountText"))
            ?: text(subButton?.opt("subscriberCountText"))
            ?: text(subButton?.opt("shortSubscriberCountText"))
            ?: text(immersiveHeader?.opt("monthlyListenerCount"))
            ?: ""
        val subscribed = if (subButton != null && subButton.has("subscribed")) subButton.optBoolean("subscribed", false) else null

        val thumbs = immersiveHeader?.optJSONObject("thumbnail")?.optJSONObject("musicThumbnailRenderer")
            ?.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
            ?: immersiveHeader?.optJSONObject("foregroundThumbnail")?.optJSONObject("musicThumbnailRenderer")
            ?.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
            ?: findObject(response, "musicThumbnailRenderer")?.optJSONObject("musicThumbnailRenderer")
            ?.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
        val candidates = thumbs?.let { list ->
            (0 until list.length()).mapNotNull(list::optJSONObject)
        }.orEmpty()
        val banner = candidates.maxByOrNull { it.optLong("width") * it.optLong("height") }?.optString("url").orEmpty()
        val avatar = candidates.minByOrNull { kotlin.math.abs(it.optInt("width", 100) - 500) }?.optString("url")
            ?.ifBlank { banner } ?: banner

        val sections = parseMusicHomeSections(response)
        AppLog.event("music artist page loaded id=$cleanId name=$name sections=${sections.size} subs=$subscribers channelId=$channelId")
        return MusicArtistPage(
            id = cleanId,
            name = name,
            avatar = avatar,
            banner = banner,
            description = description,
            subscribers = subscribers,
            channelId = channelId,
            subscribed = subscribed,
            sections = sections,
        )
    }

    fun searchArtistBrowseId(query: String): String? {
        val clean = query.trim()
        if (clean.isBlank()) return null
        val origin = "https://music.youtube.com"
        val bootstrap = bootstrap(origin, "WEB_REMIX")
        val response = post(
            "$origin/youtubei/v1/search?key=${bootstrap.key}",
            JSONObject()
                .put("context", context("WEB_REMIX", bootstrap.version))
                .put("query", clean),
            origin,
        )
        val items = parseItems(response)
        return items.firstOrNull { it.channel }?.id
    }

    fun searchSuggestions(query: String, music: Boolean = false): List<String> {
        val clean = query.trim()
        if (clean.isBlank()) return emptyList()
        if (music && signedIn()) return musicSearchSuggestions(clean).map { it.text }.distinct().take(12)
        if (signedIn()) {
            authenticatedYouTubeSuggestions(clean).takeIf { it.isNotEmpty() }?.let { return it.take(12) }
        }
        val url = "https://suggestqueries.google.com/complete/search?client=firefox&ds=yt&q=${URLEncoder.encode(clean, "UTF-8")}"
        val request = Request.Builder().url(url).header("User-Agent", UA).build()
        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return emptyList()
            val root = JSONArray(response.body?.string().orEmpty())
            val values = root.optJSONArray(1) ?: return emptyList()
            (0 until values.length()).mapNotNull { index ->
                when (val value = values.opt(index)) {
                    is String -> value.trim().takeIf(String::isNotBlank)
                    is JSONArray -> value.optString(0).trim().takeIf(String::isNotBlank)
                    else -> null
                }
            }.distinct().take(12)
        }
    }

    fun accountSearchHistory(music: Boolean): List<AccountSearchEntry> {
        if (!signedIn()) return emptyList()
        if (music) return musicSearchSuggestions("").filter { it.feedbackToken != null }.distinctBy { it.text.lowercase() }

        val fromHistoryPage = runCatching {
            val root = initialData(get("https://www.youtube.com/feed/history/search_history?hl=en"))
            val entries = linkedMapOf<String, AccountSearchEntry>()
            fun collect(value: Any?) {
                when (value) {
                    is JSONObject -> {
                        val renderer = value.optJSONObject("searchHistoryQueryRenderer")
                            ?: value.optJSONObject("historySuggestionRenderer")
                        if (renderer != null) {
                            val query = renderer.optJSONObject("navigationEndpoint")
                                ?.optJSONObject("searchEndpoint")?.optString("query").orEmpty()
                                .ifBlank { text(renderer.opt("query")) ?: text(renderer.opt("suggestion")).orEmpty() }
                                .trim()
                            if (query.isNotBlank()) entries.putIfAbsent(query.lowercase(), AccountSearchEntry(query, findString(renderer, "feedbackToken")))
                        }
                        value.keys().forEach { collect(value.opt(it)) }
                    }
                    is JSONArray -> for (index in 0 until value.length()) collect(value.opt(index))
                }
            }
            collect(root)
            entries.values.toList()
        }.getOrDefault(emptyList())
        if (fromHistoryPage.isNotEmpty()) return fromHistoryPage

        googleActivitySearchHistory().takeIf { it.isNotEmpty() }?.let { return it }
        return emptyList()
    }

    private fun googleActivitySearchHistory(): List<AccountSearchEntry> {
        val latch = CountDownLatch(1)
        val result = AtomicReference<List<AccountSearchEntry>>(emptyList())
        Handler(Looper.getMainLooper()).post {
            val webView = WebView(MaterialYtApp.instance)
            var finished = false
            fun complete(entries: List<AccountSearchEntry>) {
                if (finished) return
                finished = true
                result.set(entries)
                runCatching { webView.stopLoading(); webView.destroy() }
                latch.countDown()
            }
            val timeout = Runnable { complete(emptyList()) }
            Handler(Looper.getMainLooper()).postDelayed(timeout, 15_000)
            webView.settings.javaScriptEnabled = true
            webView.settings.domStorageEnabled = true
            webView.settings.userAgentString = UA
            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) {
                    Handler(Looper.getMainLooper()).postDelayed({
                        if (finished) return@postDelayed
                        val script = """
                            (() => {
                              const out = [];
                              const add = value => { value = (value || '').trim(); if (value && !out.includes(value)) out.push(value); };
                              for (const anchor of document.querySelectorAll('a[href]')) {
                                let href = anchor.href || '';
                                try { href = decodeURIComponent(href); } catch (_) {}
                                const match = href.match(/[?&]search_query=([^&#]+)/);
                                if (match) { try { add(decodeURIComponent(match[1].replace(/\+/g, ' '))); } catch (_) { add(match[1]); } }
                              }
                              for (const line of (document.body?.innerText || '').split(/\n+/)) {
                                const match = line.trim().match(/^Searched for\s+(.+)$/i);
                                if (match) add(match[1]);
                              }
                              return JSON.stringify(out.slice(0, 30));
                            })()
                        """.trimIndent()
                        view.evaluateJavascript(script) { encoded ->
                            val entries = runCatching {
                                val jsonText = org.json.JSONTokener(encoded).nextValue() as? String ?: "[]"
                                val array = JSONArray(jsonText)
                                (0 until array.length()).mapNotNull { index ->
                                    array.optString(index).trim().takeIf(String::isNotBlank)?.let { AccountSearchEntry(it) }
                                }.distinctBy { it.text.lowercase() }
                            }.getOrDefault(emptyList())
                            AppLog.event("Google Activity search history url=${url.substringBefore('?')} items=${entries.size}")
                            complete(entries)
                        }
                    }, 2_500)
                }
            }
            webView.loadUrl("https://myactivity.google.com/product/youtube?restrict=search&hl=en")
        }
        latch.await(16, TimeUnit.SECONDS)
        return result.get()
    }

    fun removeSearchHistoryEntry(entry: AccountSearchEntry, music: Boolean = true): Boolean {
        val token = entry.feedbackToken
        if (!token.isNullOrBlank()) {
            val origin = if (music) "https://music.youtube.com" else "https://www.youtube.com"
            val clientName = if (music) "WEB_REMIX" else "WEB"
            val bootstrap = bootstrap(origin, clientName)
            val response = post("$origin/youtubei/v1/feedback?key=${bootstrap.key}", JSONObject()
                .put("context", context(clientName, bootstrap.version))
                .put("feedbackTokens", JSONArray().put(token)), origin)
            return response.optJSONArray("feedbackResponses")?.optJSONObject(0)?.optBoolean("isProcessed", true) != false
        }
        return deleteFromGoogleActivitySearchHistory(entry.text)
    }

    fun clearAccountSearchHistory(music: Boolean = false, entries: List<AccountSearchEntry> = emptyList()): Boolean {
        require(signedIn()) { "Sign in again to clear search history" }
        val tokens = entries.mapNotNull { it.feedbackToken?.takeIf(String::isNotBlank) }.distinct()
        var clearedAny = false
        if (tokens.isNotEmpty()) {
            val origin = if (music) "https://music.youtube.com" else "https://www.youtube.com"
            val clientName = if (music) "WEB_REMIX" else "WEB"
            val bootstrap = bootstrap(origin, clientName)
            val response = post("$origin/youtubei/v1/feedback?key=${bootstrap.key}", JSONObject()
                .put("context", context(clientName, bootstrap.version))
                .put("feedbackTokens", JSONArray(tokens)), origin)
            if (response.optJSONArray("feedbackResponses")?.optJSONObject(0)?.optBoolean("isProcessed", true) != false) {
                clearedAny = true
            }
        }
        runCatching {
            val origin = "https://www.youtube.com"
            val bootstrap = bootstrap(origin, "WEB")
            post("$origin/youtubei/v1/history/clear_search_history?key=${bootstrap.key}", JSONObject()
                .put("context", context("WEB", bootstrap.version)), origin)
            clearedAny = true
        }
        if (music) {
            runCatching {
                val origin = "https://music.youtube.com"
                val bootstrap = bootstrap(origin, "WEB_REMIX")
                post("$origin/youtubei/v1/history/clear_search_history?key=${bootstrap.key}", JSONObject()
                    .put("context", context("WEB_REMIX", bootstrap.version)), origin)
                clearedAny = true
            }
        } else if (tokens.isEmpty()) {
            if (clearGoogleActivitySearchHistory()) clearedAny = true
        }
        return clearedAny
    }

    private fun deleteFromGoogleActivitySearchHistory(queryText: String): Boolean {
        val latch = CountDownLatch(1)
        val ok = java.util.concurrent.atomic.AtomicBoolean(false)
        val escaped = JSONObject.quote(queryText.trim())
        Handler(Looper.getMainLooper()).post {
            val webView = WebView(MaterialYtApp.instance)
            var finished = false
            fun complete(value: Boolean) {
                if (finished) return
                finished = true
                ok.set(value)
                runCatching { webView.stopLoading(); webView.destroy() }
                latch.countDown()
            }
            Handler(Looper.getMainLooper()).postDelayed({ complete(false) }, 14_000)
            webView.settings.javaScriptEnabled = true
            webView.settings.domStorageEnabled = true
            webView.settings.userAgentString = UA
            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) {
                    Handler(Looper.getMainLooper()).postDelayed({
                        if (finished) return@postDelayed
                        val script = """
                            (() => {
                              const target = $escaped.toLowerCase();
                              const anchors = [...document.querySelectorAll('a[href]')];
                              for (const a of anchors) {
                                let href = a.href || '';
                                try { href = decodeURIComponent(href); } catch (_) {}
                                const m = href.match(/[?&]search_query=([^&#]+)/);
                                const q = m ? decodeURIComponent(m[1].replace(/\+/g, ' ')).trim().toLowerCase() : (a.innerText || '').trim().toLowerCase();
                                if (q === target) {
                                  let el = a.parentElement;
                                  for (let i = 0; i < 6 && el; i++) {
                                    const distinctQueries = new Set(
                                      [...el.querySelectorAll('a[href*="search_query="]')].map(x => x.href)
                                    );
                                    if (distinctQueries.size > 1) break;
                                    const btn = [...el.querySelectorAll('button, [role="button"]')].find(b => {
                                      const lbl = (b.getAttribute('aria-label') || '').trim();
                                      return /delete.*item|remove|excluir/i.test(lbl) || (/^delete$/i.test(lbl) && i <= 4);
                                    });
                                    if (btn) {
                                      const lbl = (btn.getAttribute('aria-label') || btn.innerText || '').trim();
                                      btn.click();
                                      return JSON.stringify({ ok: true, label: lbl, depth: i });
                                    }
                                    el = el.parentElement;
                                  }
                                }
                              }
                              return JSON.stringify({ ok: false, label: '', depth: -1 });
                            })()
                        """.trimIndent()
                        view.evaluateJavascript(script) { encoded ->
                            val parsed = runCatching {
                                val jsonText = org.json.JSONTokener(encoded).nextValue() as? String ?: "{}"
                                JSONObject(jsonText)
                            }.getOrNull()
                            val clicked = parsed?.optBoolean("ok") == true
                            val label = parsed?.optString("label").orEmpty()
                            val depth = parsed?.optInt("depth", -1) ?: -1
                            AppLog.event("Google Activity delete query=${queryText.trim()} clicked=$clicked depth=$depth label=$label")
                            if (clicked) Handler(Looper.getMainLooper()).postDelayed({ complete(true) }, 2_500)
                            else complete(false)
                        }
                    }, 2_200)
                }
            }
            webView.loadUrl("https://myactivity.google.com/product/youtube?restrict=search&hl=en")
        }
        latch.await(15, TimeUnit.SECONDS)
        return ok.get()
    }

    private fun clearGoogleActivitySearchHistory(): Boolean {
        val latch = CountDownLatch(1)
        val ok = java.util.concurrent.atomic.AtomicBoolean(false)
        Handler(Looper.getMainLooper()).post {
            val webView = WebView(MaterialYtApp.instance)
            var finished = false
            fun complete(value: Boolean) {
                if (finished) return
                finished = true
                ok.set(value)
                runCatching { webView.stopLoading(); webView.destroy() }
                latch.countDown()
            }
            Handler(Looper.getMainLooper()).postDelayed({ complete(false) }, 16_000)
            webView.settings.javaScriptEnabled = true
            webView.settings.domStorageEnabled = true
            webView.settings.userAgentString = UA
            webView.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView, url: String) {
                    Handler(Looper.getMainLooper()).postDelayed({
                        if (finished) return@postDelayed
                        val openDeleteMenu = """
                            (() => {
                              const btns = [...document.querySelectorAll('button, [role="button"]')];
                              const del = btns.find(b => /^(delete|excluir)$/i.test((b.innerText || b.getAttribute('aria-label') || '').trim()));
                              if (del) { del.click(); return true; }
                              return false;
                            })()
                        """.trimIndent()
                        view.evaluateJavascript(openDeleteMenu) { opened ->
                            if (opened != "true") { complete(false); return@evaluateJavascript }
                            Handler(Looper.getMainLooper()).postDelayed({
                                if (finished) return@postDelayed
                                val pickAllTime = """
                                    (() => {
                                      const items = [...document.querySelectorAll('[role="menuitem"], button, li')];
                                      const allTime = items.find(el => /all\s*time|todo\s*o\s*per/i.test((el.innerText || '').trim()));
                                      if (allTime) { allTime.click(); return true; }
                                      return false;
                                    })()
                                """.trimIndent()
                                view.evaluateJavascript(pickAllTime) { picked ->
                                    if (picked != "true") { complete(false); return@evaluateJavascript }
                                    Handler(Looper.getMainLooper()).postDelayed({
                                        if (finished) return@postDelayed
                                        val confirmDelete = """
                                            (() => {
                                              const btns = [...document.querySelectorAll('button, [role="button"]')];
                                              const confirm = btns.reverse().find(b => /^(delete|excluir|ok)$/i.test((b.innerText || '').trim()));
                                              if (confirm) { confirm.click(); return true; }
                                              return false;
                                            })()
                                        """.trimIndent()
                                        view.evaluateJavascript(confirmDelete) { confirmed ->
                                            Handler(Looper.getMainLooper()).postDelayed({ complete(confirmed == "true") }, 1_500)
                                        }
                                    }, 1_000)
                                }
                            }, 800)
                        }
                    }, 2_200)
                }
            }
            webView.loadUrl("https://myactivity.google.com/product/youtube?restrict=search&hl=en")
        }
        latch.await(17, TimeUnit.SECONDS)
        return ok.get()
    }

    private fun musicSearchSuggestions(query: String): List<AccountSearchEntry> {
        val origin = "https://music.youtube.com"
        val bootstrap = bootstrap(origin, "WEB_REMIX")
        val response = post("$origin/youtubei/v1/music/get_search_suggestions?key=${bootstrap.key}", JSONObject()
            .put("context", context("WEB_REMIX", bootstrap.version)).put("input", query), origin)
        val output = mutableListOf<AccountSearchEntry>()
        fun collect(value: Any?) {
            when (value) {
                is JSONObject -> {
                    val renderer = value.optJSONObject("historySuggestionRenderer")
                        ?: value.optJSONObject("searchSuggestionRenderer")?.takeIf { query.isNotBlank() }
                    if (renderer != null) {
                        val text = renderer.optJSONObject("navigationEndpoint")?.optJSONObject("searchEndpoint")
                            ?.optString("query").orEmpty().ifBlank { text(renderer.opt("suggestion")).orEmpty() }.trim()
                        if (text.isNotBlank()) output += AccountSearchEntry(text, renderer.optJSONObject("serviceEndpoint")
                            ?.optJSONObject("feedbackEndpoint")?.optString("feedbackToken")?.takeIf(String::isNotBlank))
                    }
                    value.keys().forEach { collect(value.opt(it)) }
                }
                is JSONArray -> for (index in 0 until value.length()) collect(value.opt(index))
            }
        }
        collect(response)
        return output.distinctBy { it.text.lowercase() }
    }

    private fun authenticatedYouTubeSuggestions(query: String): List<String> {
        val origin = "https://www.youtube.com"
        // Regular YouTube serves signed-in history suggestions from its native
        // suggestions service. Unlike YT Music, it has no equivalent public
        // /youtubei/v1/get_search_suggestions endpoint.
        val url = buildString {
            append("https://suggestqueries-clients6.youtube.com/complete/search")
            append("?client=youtube&gs_ri=youtube&gs_id=0&cp=0&ds=yt")
            append("&sugexp=").append(URLEncoder.encode(YOUTUBE_SUGGEST_EXPERIMENTS, "UTF-8"))
            append("&hl=en&gl=US&q=").append(URLEncoder.encode(query, "UTF-8"))
        }
        val request = Request.Builder().url(url).header("User-Agent", UA).apply {
            cookies(origin).takeIf(String::isNotBlank)?.let { header("Cookie", it) }
            header("Accept-Language", "en-US,en;q=0.9")
            header("Origin", origin)
            header("Referer", "$origin/")
        }.build()
        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return emptyList()
            val raw = response.body?.string().orEmpty().trim()
            val start = raw.indexOf('[')
            val end = raw.lastIndexOf(']')
            if (start < 0 || end <= start) return emptyList()
            val root = JSONArray(raw.substring(start, end + 1))
            val values = root.optJSONArray(1) ?: return emptyList()
            (0 until values.length()).mapNotNull { index ->
                val value = values.opt(index)
                when (value) {
                    is String -> value
                    is JSONArray -> value.optString(0)
                    else -> null
                }?.trim()?.takeIf(String::isNotBlank)
            }.distinct().take(20).also {
                AppLog.event("account search suggestions queryBlank=${query.isBlank()} service=youtube items=${it.size}")
            }
        }
    }

    fun musicSearch(query: String): List<FeedItem> = musicRequest("search", JSONObject().put("query", query))
        .also { activeMusicQuery = query }

    fun musicSearchPage(query: String): MusicHomePage {
        val defaultItems = musicSearch(query)
        val top = lastMusicSearchSections.firstOrNull()?.items.orEmpty().ifEmpty { defaultItems.take(3) }
        val filters = listOf(
            Triple("Songs", "EgWKAQIIAWoMEA4QChADEAQQCRAF", false),
            Triple("Albums", "EgWKAQIYAWoMEA4QChADEAQQCRAF", false),
            Triple("Artists", "EgWKAQIgAWoMEA4QChADEAQQCRAF", false),
            Triple("Playlists", "Eg-KAQwIABAAGAAgACgBMABqChAEEAMQCRAFEAo%3D", true),
            Triple("Profiles", "EgWKAQJYAWoMEA4QChADEAQQCRAF", false),
            Triple("Podcasts", "EgWKAQJQAWoMEA4QChADEAQQCRAF", false),
            Triple("Episodes", "EgWKAQJIAWoMEA4QChADEAQQCRAF", false),
        )
        val executor = java.util.concurrent.Executors.newFixedThreadPool(4)
        val filtered = try {
            filters.map { (title, params, horizontal) ->
                executor.submit<MusicHomeSection?> {
                    runCatching { filteredMusicSearch(query, title, params, horizontal, preview = true) }
                        .onFailure { AppLog.failure("music filtered search $title", it) }
                        .getOrNull()
                }
            }.mapNotNull { it.get() }
        } finally {
            executor.shutdown()
        }
        val seen = mutableSetOf<String>()
        val sections = buildList {
            val uniqueTop = top.filter { seen.add("${it.playlist}:${it.channel}:${it.id}") }
            if (uniqueTop.isNotEmpty()) add(MusicHomeSection("Top result", items = uniqueTop, horizontal = true))
            filtered.forEach { section ->
                val unique = section.items.filter { seen.add("${it.playlist}:${it.channel}:${it.id}") }
                if (unique.isNotEmpty()) add(section.copy(items = unique))
            }
        }
        lastMusicSearchSections = sections
        musicSearchToken = null
        AppLog.event("music filtered search sections=${sections.joinToString { "${it.title}:${it.items.size}" }}")
        return MusicHomePage(emptyList(), sections, hasMore = false)
    }

    private fun filteredMusicSearch(
        query: String,
        title: String,
        params: String,
        horizontal: Boolean,
        preview: Boolean,
    ): MusicHomeSection {
        val origin = "https://music.youtube.com"
        val bootstrap = bootstrap(origin, "WEB_REMIX")
        var response = post("$origin/youtubei/v1/search?key=${bootstrap.key}", JSONObject()
            .put("context", context("WEB_REMIX", bootstrap.version))
            .put("query", query)
            .put("params", params), origin)
        val collected = audioOnlyMusicItems(parseItems(response))
            .filterNot { it.musicVideo }
            .toMutableList()
        var token = findNextContinuationToken(response, null)
        if (!preview) {
            val seenTokens = mutableSetOf<String>()
            while (token != null && seenTokens.size < 10 && seenTokens.add(token)) {
                response = post("$origin/youtubei/v1/search?key=${bootstrap.key}", JSONObject()
                    .put("context", context("WEB_REMIX", bootstrap.version))
                    .put("continuation", token), origin)
                collected += audioOnlyMusicItems(parseItems(response)).filterNot { it.musicVideo }
                token = findNextContinuationToken(response, token)
            }
        }
        val items = collected.distinctBy { "${it.playlist}:${it.channel}:${it.id}" }
            .let { if (preview) it.take(5) else it }
        return MusicHomeSection(
            title = title,
            items = items,
            horizontal = horizontal,
            // Search continuations must go back through /search, while home shelf
            // continuations use /browse. The See All request above consumes them
            // through the correct endpoint, so do not hand this token to the home UI.
            continuation = null,
            endpointParams = params,
            endpointQuery = query,
        )
    }

    fun musicSearchSection(section: MusicHomeSection): MusicHomeSection {
        if (section.endpointQuery.isNotBlank() && section.endpointParams.isNotBlank()) {
            return filteredMusicSearch(
                section.endpointQuery,
                section.title,
                section.endpointParams,
                section.horizontal,
                preview = false,
            )
        }
        val origin = "https://music.youtube.com"
        val bootstrap = bootstrap(origin, "WEB_REMIX")
        val body = JSONObject().put("context", context("WEB_REMIX", bootstrap.version))
        val endpoint = if (!section.browseId.isNullOrBlank()) {
            body.put("browseId", section.browseId)
            "browse"
        } else {
            body.put("query", section.endpointQuery)
            "search"
        }
        section.endpointParams.takeIf(String::isNotBlank)?.let { body.put("params", it) }
        val response = post("$origin/youtubei/v1/$endpoint?key=${bootstrap.key}", body, origin)
        val items = audioOnlyMusicItems(parseItems(response))
            .filterNot { it.musicVideo }
            .distinctBy { "${it.playlist}:${it.channel}:${it.id}" }
        return section.copy(items = items, continuation = findNextContinuationToken(response, null))
    }

    fun musicContinuation(query: String): List<FeedItem> {
        val searching = query.isNotBlank()
        if (searching && activeMusicQuery != query) return emptyList()
        val token = if (searching) musicSearchToken else musicHomeToken ?: return emptyList()
        if (token.isNullOrBlank()) return emptyList()
        val endpoint = if (searching) "search" else "browse"
        val origin = "https://music.youtube.com"
        val bootstrap = bootstrap(origin, "WEB_REMIX")
        return runCatching {
            val response = post("$origin/youtubei/v1/$endpoint?key=${bootstrap.key}", JSONObject()
                .put("context", context("WEB_REMIX", bootstrap.version)).put("continuation", token), origin)
            val next = findContinuationToken(response).takeIf { it != token }
            if (searching) musicSearchToken = next else musicHomeToken = next
            audioOnlyMusicItems(parseItems(response)).distinctBy { it.id }
        }.onFailure { AppLog.failure("music continuation", it) }.getOrDefault(emptyList())
    }

    private fun musicRequest(endpoint: String, fields: JSONObject): List<FeedItem> {
        AppLog.event("music endpoint=$endpoint started")
        val origin = "https://music.youtube.com"
        val bootstrap = bootstrap(origin, "WEB_REMIX")
        val body = fields.put("context", context("WEB_REMIX", bootstrap.version))
        val response = post("$origin/youtubei/v1/$endpoint?key=${bootstrap.key}", body, origin)
        val token = findContinuationToken(response)
        if (endpoint == "search") musicSearchToken = token else musicHomeToken = token
        val items = if (endpoint == "search") {
            val sections = parseMusicSearchSections(response)
            val searchableSections = sections.filterNot { section ->
                section.title.trim().equals("Videos", ignoreCase = true) ||
                    section.title.contains("music videos", ignoreCase = true)
            }.mapNotNull { section ->
                audioOnlyMusicItems(section.items).takeIf { it.isNotEmpty() }?.let { section.copy(items = it) }
            }
            lastMusicSearchSections = searchableSections
            searchableSections.flatMap { it.items }
                .distinctBy { "${it.playlist}:${it.channel}:${it.id}" }
                .ifEmpty { audioOnlyMusicItems(parseItems(response)) }
                .also { parsed ->
                    AppLog.event("music search sections=${sections.joinToString { "${it.title}:${it.items.size}" }} items=${parsed.size}")
                }
        } else audioOnlyMusicItems(parseItems(response))
        return items.also { AppLog.event("music endpoint=$endpoint items=${it.size}") }
    }

    private fun feed(name: String, url: String): List<FeedItem> {
        AppLog.event("feed=$name started")
        val generation = beginFeedLoad(name)
        return try {
            val started = SystemClock.elapsedRealtime()
            val browseId = when (name) { "home" -> "FEwhat_to_watch"; "history" -> "FEhistory"; "playlists" -> "FEplaylist_aggregation"; else -> null }
            val bootstrap = bootstrap("https://www.youtube.com", "WEB", generation)
            val data = if (browseId != null) {
                val browseResult = runCatching {
                    post(
                        "https://www.youtube.com/youtubei/v1/browse?key=${bootstrap.key}",
                        JSONObject().put("context", context("WEB", bootstrap.version)).put("browseId", browseId),
                        bootstrap.origin,
                        generation,
                    )
                }
                if (browseResult.isFailure && name == "history") {
                    AppLog.failure("feed=history browse", browseResult.exceptionOrNull()!!)
                    JSONObject()
                } else {
                    browseResult.getOrThrow()
                }
            } else initialData(get(url))
            var mode = if (browseId == null) "html" else "browse"
            val parseStarted = SystemClock.elapsedRealtime()
            var uniqueItems = parseItems(data).distinctBy { it.id }
            if (name == "history" && uniqueItems.isEmpty()) {
                if (findObject(data, "signInEndpoint") != null) {
                    error("Your YouTube session expired. Open Account and select Refresh sign-in.")
                }
                AppLog.event("feed=history browse returned no items; trying authenticated HTML")
                val historyHtml = get(url)
                AppLog.event(
                    "feed=history html length=${historyHtml.length} " +
                        "var=${historyHtml.contains("var ytInitialData")} " +
                        "windowSingle=${historyHtml.contains("window['ytInitialData']")} " +
                        "windowDouble=${historyHtml.contains("window[\"ytInitialData\"]")} " +
                        "jsonParse=${historyHtml.contains("ytInitialData'] = JSON.parse") || historyHtml.contains("ytInitialData\"] = JSON.parse")}"
                )
                uniqueItems = runCatching { parseItems(initialData(historyHtml)).distinctBy { it.id } }
                    .onFailure { AppLog.failure("feed=history html fallback", it) }
                    .getOrDefault(emptyList())
                if (uniqueItems.isEmpty() && (historyHtml.contains("signInEndpoint") || historyHtml.contains("Sign in"))) {
                    error("Your YouTube session expired. Open Account and select Refresh sign-in.")
                }
                mode = if (uniqueItems.isEmpty()) "empty" else "html-fallback"
            }
            AppLog.event("feed=$name success mode=$mode items=${uniqueItems.size} parseMs=${SystemClock.elapsedRealtime() - parseStarted} totalMs=${SystemClock.elapsedRealtime() - started}")
            uniqueItems
        } catch (error: Throwable) {
            AppLog.failure("feed=$name", error)
            throw error
        }
    }

    fun playerStreams(videoId: String, music: Boolean = false): List<PlayableStream> {
        runCatching { bootstrap("https://www.youtube.com/watch?v=$videoId", "WEB") }
            .onFailure { AppLog.failure("player account bootstrap video=$videoId", it) }
        val response = webPoPlayer(videoId)
        val clientUsed = "WEB_POT"
        val finalStatus = response.optJSONObject("playabilityStatus")?.optString("status").orEmpty()
        val firstError = response.optJSONObject("playabilityStatus")?.optString("reason")
            .takeUnless { it.isNullOrBlank() } ?: finalStatus
        AppLog.event("player client=$clientUsed status=$finalStatus video=$videoId")
        cachePlayerLiveDetails(videoId, response)

        val cpn = response.optString("_materialytCpn").takeIf { it.isNotBlank() } ?: java.util.UUID.randomUUID().toString().replace("-", "").take(16)
        cachePlaybackTracking(videoId, response.optJSONObject("playbackTracking"), cpn, music)

        if (finalStatus != "OK") {
            error(firstError)
        }
        val detailsObj = response.optJSONObject("videoDetails")
        val isLive = detailsObj?.optBoolean("isLive") == true && detailsObj?.optBoolean("isPostLiveDvr") != true
        val concurrentViewers = response.optJSONObject("microformat")
            ?.optJSONObject("playerMicroformatRenderer")
            ?.optJSONObject("liveBroadcastDetails")
            ?.optString("concurrentViewers")?.toLongOrNull() ?: -1L
        if (detailsObj != null) {
            val title = detailsObj.optString("title")
            val author = detailsObj.optString("author")
            val length = detailsObj.optString("lengthSeconds").toLongOrNull() ?: 0L
            val views = detailsObj.optString("viewCount").toLongOrNull() ?: 0L
            val channelId = detailsObj.optString("channelId")
            synchronized(videoDetailsCache) {
                val liveState = videoDetailsCache[videoId]
                videoDetailsCache[videoId] = (liveState ?: VideoDetails(title, author)).copy(
                    title = title.ifBlank { liveState?.title.orEmpty() },
                    author = author.ifBlank { liveState?.author.orEmpty() },
                    authorUrl = if (channelId.isNotBlank()) "https://www.youtube.com/channel/$channelId" else liveState?.authorUrl.orEmpty(),
                    viewCount = views,
                    durationSeconds = length,
                    isLive = isLive,
                    isUpcoming = liveState?.isUpcoming == true,
                    scheduledStartTimeMs = liveState?.scheduledStartTimeMs ?: 0L,
                    concurrentViewers = concurrentViewers,
                )
            }
        }
        val data = response.optJSONObject("streamingData")
        if (data == null) {
            error("YouTube returned no playable streams")
        }
        val playerJsLazy by lazy {
            runCatching { playerJavaScript(videoId) }
                .onFailure { AppLog.failure("player JavaScript client=$clientUsed video=$videoId", it) }
                .getOrNull()
        }

        val formats = mutableListOf<JSONObject>()
        val adaptiveArray = data.optJSONArray("adaptiveFormats")
        if (adaptiveArray != null && adaptiveArray.length() > 0) {
            for (i in 0 until adaptiveArray.length()) adaptiveArray.optJSONObject(i)?.let(formats::add)
        } else {
            data.optJSONArray("formats")?.let { array -> for (i in 0 until array.length()) array.optJSONObject(i)?.let(formats::add) }
        }
        val streams = formats.mapNotNull { item ->
            val rawUrl = item.optString("url").takeIf { it.startsWith("http") } ?: run {
                val cipher = item.optString("signatureCipher").split('&').mapNotNull { part -> part.split('=', limit = 2).takeIf { it.size == 2 }?.let { java.net.URLDecoder.decode(it[0], "UTF-8") to java.net.URLDecoder.decode(it[1], "UTF-8") } }.toMap()
                val baseUrl = cipher["url"] ?: return@run null
                val signature = cipher["s"]?.takeIf { it.isNotBlank() }?.let { sig ->
                    runCatching {
                        playerJsLazy?.let { js -> EjsChallengeSolver.solveSignature(js, sig) }
                    }.getOrNull()
                }
                if (signature == null) baseUrl else {
                    val separator = if ('?' in baseUrl) '&' else '?'
                    "$baseUrl$separator${cipher["sp"] ?: "signature"}=${java.net.URLEncoder.encode(signature, "UTF-8")}"
                }
            } ?: return@mapNotNull null
            val urlWithCpn = if (cpn.isBlank() || "cpn=" in rawUrl) rawUrl else "$rawUrl&cpn=$cpn"
            var streamUrl = runCatching {
                solveNChallenge(videoId, urlWithCpn, playerJsLazy, false)
            }.getOrElse {
                AppLog.failure("player n parameter video=$videoId", it)
                rawUrl
            }
            response.optString("_materialytStreamingPot").takeIf { it.isNotBlank() && "pot=" !in streamUrl }?.let {
                streamUrl += "${if ('?' in streamUrl) '&' else '?'}pot=${java.net.URLEncoder.encode(it, "UTF-8")}"
            }
            val mime = item.optString("mimeType")
            val codec = Regex("codecs=\"([^\"]+)").find(mime)?.groupValues?.get(1).orEmpty()
            val audio = mime.startsWith("audio/")
            val audioTrack = item.optJSONObject("audioTrack")
            val trackName = audioTrack?.optString("displayName").orEmpty().ifBlank { audioTrack?.optString("id").orEmpty() }
            val originalAudio = isOriginalAudioTrack(audioTrack, trackName, item.optString("xtags"))
            PlayableStream(streamUrl, codec, item.optInt("height"), item.optInt("fps"), item.optInt("bitrate"), audio, !audio && !item.has("audioQuality"), originalAudio, trackName, audioTrack?.optString("id").orEmpty())
        }
        AppLog.event("player streams=${streams.size} formats=${formats.size} video=$videoId")
        if (streams.isEmpty()) {
            error("YouTube returned only protected stream URLs")
        }
        return streams
    }

    /** Fetches a native WEB SABR session. Direct URLs are intentionally not required here. */
    private val sabrPlaybackCache = mutableMapOf<String, Pair<Long, SabrPlaybackInfo>>()

    fun sabrPlaybackInfo(videoId: String, music: Boolean = false): SabrPlaybackInfo {
        val cacheKey = "${if (music) "m" else "v"}:$videoId"
        val now = System.currentTimeMillis()
        synchronized(sabrPlaybackCache) {
            val cached = sabrPlaybackCache[cacheKey]
            if (cached != null && now - cached.first < 240_000L) return cached.second
        }
        val response = webPoPlayer(videoId)
        cachePlayerLiveDetails(videoId, response)
        val status = response.optJSONObject("playabilityStatus")?.optString("status").orEmpty()
        val reason = response.optJSONObject("playabilityStatus")?.optString("reason").orEmpty()
        check(status == "OK") { reason.ifBlank { "YouTube WEB SABR player returned $status" } }
        val videoDetails = response.optJSONObject("videoDetails")
        val liveDetails = response.optJSONObject("microformat")
            ?.optJSONObject("playerMicroformatRenderer")
            ?.optJSONObject("liveBroadcastDetails")
        val isLive = (liveDetails?.optBoolean("isLiveNow") == true) ||
            (videoDetails?.optBoolean("isLive") == true && videoDetails?.optBoolean("isPostLiveDvr") != true)
        AppLog.event("SABR player selected WEB video=$videoId isLive=$isLive")
        PlaybackLoadStatus.showInitial(videoId, "Validating stream configuration…")
        val streaming = response.optJSONObject("streamingData")
            ?: error("YouTube SABR player returned no streamingData")
        val unresolvedUrl = streaming.optString("serverAbrStreamingUrl")
            .takeIf(String::isNotBlank) ?: error("YouTube SABR player returned no streaming URL")
        val ustreamerConfig = findString(response, "videoPlaybackUstreamerConfig")
            ?.takeIf(String::isNotBlank) ?: error("YouTube SABR player returned no streaming configuration")
        val poToken = response.optString("_materialytStreamingPot")
            .takeIf(String::isNotBlank) ?: error("BotGuard returned no SABR streaming PoToken")
        val playerPoToken = response.optString("_materialytPlayerPot")
            .takeIf(String::isNotBlank) ?: error("BotGuard returned no SABR player PoToken")
        val cpn = response.optString("_materialytCpn")
            .takeIf(String::isNotBlank) ?: error("YouTube SABR player returned no playback nonce")
        PlaybackLoadStatus.showInitial(videoId, "Preparing history tracking…")
        cachePlaybackTracking(videoId, response.optJSONObject("playbackTracking"), cpn, music)
        if (!response.optBoolean("_materialytNResolved")) {
            PlaybackLoadStatus.showInitial(videoId, "Solving media URL…")
        }
        val solvedUrl = if (response.optBoolean("_materialytNResolved")) unresolvedUrl
            else solveNChallenge(videoId, unresolvedUrl, playerJavaScript(videoId), false)
        // The SABR proof has one source of truth: StreamerContext.poToken. Keep YouTube's signed
        // endpoint intact, but strip playback parameters that older MaterialYT versions injected.
        // Current WEB SABR clients add only the per-request rn parameter at request time.
        val serverUrl = solvedUrl.toHttpUrlOrNull()?.newBuilder()
            ?.removeAllQueryParameters("pot")
            ?.removeAllQueryParameters("alr")
            ?.removeAllQueryParameters("cpn")
            ?.build()?.toString() ?: solvedUrl
        AppLog.event("SABR endpoint video=$videoId isLive=$isLive serverUrl=$serverUrl")
        PlaybackLoadStatus.showInitial(videoId, "Reading available formats…")
        val formats = mutableListOf<SabrFormat>()
        AppLog.event("SABR adaptive raw count=${streaming.optJSONArray("adaptiveFormats")?.length()}")
        streaming.optJSONArray("adaptiveFormats")?.let { array ->
            for (index in 0 until array.length()) {
                val item = array.optJSONObject(index) ?: continue
                val itag = item.optInt("itag")
                if (itag <= 0) continue
                val mime = item.optString("mimeType")
                val codec = Regex("codecs=\"([^\"]+)").find(mime)?.groupValues?.get(1).orEmpty()
                val audio = mime.startsWith("audio/")
                val audioTrack = item.optJSONObject("audioTrack")
                val trackName = audioTrack?.optString("displayName").orEmpty()
                    .ifBlank { audioTrack?.optString("id").orEmpty() }
                val xtags = item.optString("xtags")
                val rawContentLength = item.optString("contentLength").toLongOrNull() ?: 0L
                // Active broadcasts have no finite length. The live session never uses this value
                // as a completion boundary; it only keeps the growing DataSource addressable.
                val contentLength = if (isLive) 4L * 1024 * 1024 * 1024 else if (rawContentLength > 0L) rawContentLength else 0L
                if (contentLength <= 0L) continue
                formats += SabrFormat(
                    itag = itag,
                    mimeType = mime.substringBefore(';'),
                    codec = codec,
                    width = item.optInt("width"),
                    height = item.optInt("height"),
                    fps = item.optInt("fps"),
                    bitrate = item.optInt("bitrate"),
                    audioChannels = item.optInt("audioChannels"),
                    contentLength = contentLength,
                    lastModified = item.optString("lastModified").toLongOrNull() ?: 0L,
                    xtags = xtags,
                    audio = audio,
                    originalAudio = isOriginalAudioTrack(audioTrack, trackName, xtags),
                    audioTrackName = trackName,
                    audioTrackId = audioTrack?.optString("id").orEmpty(),
                    targetDurationMs = (item.optDouble("targetDurationSec", 0.0) * 1_000.0).toLong()
                )
            }
        }
        if (formats.none { it.audio } || formats.none { !it.audio }) {
            error("YouTube SABR response did not expose separate audio and video formats")
        }
        val reportedDurationMs = videoDetails?.optString("lengthSeconds")
            ?.toLongOrNull()?.times(1_000L) ?: 0L
        val adaptiveFormats = streaming.optJSONArray("adaptiveFormats")
        var formatDurationMs = 0L
        if (adaptiveFormats != null) {
            for (index in 0 until adaptiveFormats.length()) {
                formatDurationMs = maxOf(
                    formatDurationMs,
                    adaptiveFormats.optJSONObject(index)?.optString("approxDurationMs")?.toLongOrNull() ?: 0L,
                )
            }
        }
        val completedBroadcastDurationMs = if (!isLive) {
            val start = liveDetails?.optString("startTimestamp")
                ?.let { runCatching { Instant.parse(it).toEpochMilli() }.getOrNull() }
            val end = liveDetails?.optString("endTimestamp")
                ?.let { runCatching { Instant.parse(it).toEpochMilli() }.getOrNull() }
            if (start != null && end != null && end > start) end - start else 0L
        } else 0L
        // An ended live can temporarily omit lengthSeconds. Zero duration is reserved for an
        // actually live session because the SABR pipeline uses it to select its endless mode.
        val durationMs = if (isLive) 0L else maxOf(reportedDurationMs, formatDurationMs, completedBroadcastDurationMs)
        response.optJSONObject("videoDetails")?.let { details ->
            val channelId = details.optString("channelId")
            val microformat = response.optJSONObject("microformat")?.optJSONObject("playerMicroformatRenderer")
            val concurrentViewers = microformat?.optJSONObject("liveBroadcastDetails")
                ?.optString("concurrentViewers")?.toLongOrNull() ?: -1L
            synchronized(videoDetailsCache) {
                val liveState = videoDetailsCache[videoId]
                val sabrTitle = details.optString("title").ifBlank { liveState?.title.orEmpty() }.ifBlank { "Video" }
                val sabrAuthor = details.optString("author").ifBlank { liveState?.author.orEmpty() }
                videoDetailsCache[videoId] = (liveState ?: VideoDetails(sabrTitle, sabrAuthor)).copy(
                    title = sabrTitle,
                    author = sabrAuthor,
                    authorUrl = channelId.takeIf(String::isNotBlank)
                        ?.let { "https://www.youtube.com/channel/$it" }
                        ?: liveState?.authorUrl.orEmpty(),
                    viewCount = details.optString("viewCount").toLongOrNull() ?: 0L,
                    durationSeconds = durationMs / 1_000L,
                    publishedDate = microformat?.optString("publishDate").orEmpty()
                        .ifBlank { microformat?.optString("uploadDate").orEmpty() }
                        .ifBlank { liveState?.publishedDate.orEmpty() },
                    description = details.optString("shortDescription").ifBlank { liveState?.description.orEmpty() },
                    isLive = isLive,
                    isUpcoming = liveState?.isUpcoming == true,
                    scheduledStartTimeMs = liveState?.scheduledStartTimeMs ?: 0L,
                    concurrentViewers = concurrentViewers,
                )
            }
        }
        AppLog.event("SABR session ready video=$videoId formats=${formats.size}")
        return SabrPlaybackInfo(videoId, serverUrl, ustreamerConfig, playerPoToken, poToken,
            response.optString("_materialytClientVersion")
                .ifBlank { bootstrap("https://www.youtube.com", "WEB").version },
            WEB_PLAYER_UA,
            1,
            "Windows",
            "10.0",
            null,
            null,
            response.optString("_materialytAtrUrl"),
            response.optString("_materialytPoTokenVisitorData"),
            response.optString("_materialytPoTokenStreamingBinding"),
            response.optJSONObject("heartbeatParams")?.optString("heartbeatToken").orEmpty(),
            response.optJSONObject("heartbeatParams")?.optString("heartbeatServerData").orEmpty(),
            response.optJSONObject("heartbeatParams")?.optString("intervalMilliseconds")
                ?.toLongOrNull()?.takeIf { it > 0L } ?: 10_000L,
            durationMs, formats).also { info ->
            synchronized(sabrPlaybackCache) {
                if (sabrPlaybackCache.size > 32) sabrPlaybackCache.remove(sabrPlaybackCache.keys.first())
                sabrPlaybackCache[cacheKey] = System.currentTimeMillis() to info
            }
        }
    }

    /** Fetches VOD DASH/HLS streams using the VISIONOS Innertube client (no n-challenge or PoToken). */
    fun visionOsVodPlayback(videoId: String): VisionOsVodPlayback {
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val clientVersion = "1.02"
        val clientObj = JSONObject()
            .put("clientName", "VISIONOS")
            .put("clientVersion", clientVersion)
            .put("deviceMake", "Apple")
            .put("deviceModel", "RealityDevice17,1")
            .put("userAgent", VISIONOS_UA)
            .put("osName", "visionOS")
            .put("osVersion", "26.5")
            .put("hl", "en")
            .put("gl", "US")
        val visitor = visitorData[origin].orEmpty()
        if (visitor.isNotBlank()) clientObj.put("visitorData", visitor)
        val bodyJson = JSONObject()
            .put("context", JSONObject().put("client", clientObj))
            .put("videoId", videoId)
            .toString()
        val accountCookies = cookies(origin)
        val auth = if (accountCookies.isNotBlank()) authorization(origin) else null
        fun execute(withAuth: Boolean): Pair<Int, String> {
            val request = Request.Builder()
                .url("$origin/youtubei/v1/player?key=${bootstrap.key}&prettyPrint=false")
                .header("Content-Type", "application/json")
                .header("User-Agent", VISIONOS_UA)
                .header("X-YouTube-Client-Name", "101")
                .header("X-YouTube-Client-Version", clientVersion)
                .apply {
                    if (visitor.isNotBlank()) header("X-Goog-Visitor-Id", visitor)
                    if (withAuth && accountCookies.isNotBlank()) {
                        header("Cookie", accountCookies)
                        auth?.let { header("Authorization", it) }
                        header("Origin", origin)
                        header("X-Origin", origin)
                        header("X-Goog-AuthUser", "0")
                        header("X-Youtube-Bootstrap-Logged-In", "true")
                    }
                }
                .post(bodyJson.toRequestBody("application/json".toMediaType()))
                .build()
            return client.newCall(request).execute().use { res -> res.code to res.body?.string().orEmpty() }
        }
        var (code, raw) = execute(withAuth = true)
        if (code == 400 && accountCookies.isNotBlank()) {
            AppLog.event("VISIONOS player HTTP 400 with auth, retrying unauthenticated video=$videoId")
            val retry = execute(withAuth = false)
            code = retry.first
            raw = retry.second
        }
        if (code !in 200..299) error("VISIONOS player HTTP $code: ${raw.take(200)}")
        val response = JSONObject(raw)
        val status = response.optJSONObject("playabilityStatus")?.optString("status").orEmpty()
        val reason = response.optJSONObject("playabilityStatus")?.optString("reason").orEmpty()
        AppLog.event("VISIONOS player video=$videoId status=$status reason=${reason.take(120)}")
        if (status != "OK") error(reason.ifBlank { "VISIONOS player returned $status" })
        cachePlayerLiveDetails(videoId, response)
        val cpn = java.util.UUID.randomUUID().toString().replace("-", "").take(16)
        cachePlaybackTracking(videoId, response.optJSONObject("playbackTracking"), cpn, false)
        val details = response.optJSONObject("videoDetails")
        val isLive = details?.optBoolean("isLive") == true && details?.optBoolean("isPostLiveDvr") != true
        val streaming = response.optJSONObject("streamingData") ?: error("VISIONOS returned no streamingData")
        val hlsManifestUrl = streaming.optString("hlsManifestUrl")
        var dashManifestUrl = streaming.optString("dashManifestUrl")
        if (isLive && dashManifestUrl.isBlank()) {
            dashManifestUrl = fetchLiveDashManifest(videoId, origin, bootstrap.key, visitor)
        }
        val adaptive = streaming.optJSONArray("adaptiveFormats")
        val formats = mutableListOf<VisionOsFormat>()
        var durationMs = (details?.optString("lengthSeconds")?.toLongOrNull() ?: 0L) * 1_000L
        if (adaptive != null) {
            for (i in 0 until adaptive.length()) {
                val obj = adaptive.optJSONObject(i) ?: continue
                val directUrl = obj.optString("url").takeIf(String::isNotBlank) ?: continue
                val rawMime = obj.optString("mimeType")
                val mime = rawMime.substringBefore(';').trim()
                val codec = Regex("""codecs="([^"]+)"""").find(rawMime)?.groupValues?.get(1).orEmpty()
                if (durationMs <= 0L) durationMs = obj.optString("approxDurationMs").toLongOrNull() ?: 0L
                val isAudio = mime.startsWith("audio/")
                val audioTrack = obj.optJSONObject("audioTrack")
                val initRange = obj.optJSONObject("initRange")
                val indexRange = obj.optJSONObject("indexRange")
                formats += VisionOsFormat(
                    itag = obj.optInt("itag"),
                    url = directUrl,
                    mimeType = mime,
                    codec = codec,
                    width = obj.optInt("width"),
                    height = obj.optInt("height"),
                    fps = obj.optInt("fps"),
                    bitrate = obj.optInt("bitrate"),
                    audioChannels = obj.optInt("audioChannels", 2),
                    audioSampleRate = obj.optString("audioSampleRate").toIntOrNull() ?: 44100,
                    audio = isAudio,
                    originalAudio = audioTrack?.optBoolean("audioIsDefault") == true ||
                        audioTrack?.optString("displayName")?.contains("original", true) == true,
                    audioTrackName = audioTrack?.optString("displayName").orEmpty(),
                    audioTrackId = audioTrack?.optString("id").orEmpty(),
                    initStart = initRange?.optString("start")?.toLongOrNull() ?: 0L,
                    initEnd = initRange?.optString("end")?.toLongOrNull() ?: 0L,
                    indexStart = indexRange?.optString("start")?.toLongOrNull() ?: 0L,
                    indexEnd = indexRange?.optString("end")?.toLongOrNull() ?: 0L,
                )
            }
        }
        AppLog.event("VISIONOS VOD ready video=$videoId isLive=$isLive hls=${hlsManifestUrl.isNotBlank()} dash=${dashManifestUrl.isNotBlank()} dashFormats=${formats.size}")
        return VisionOsVodPlayback(videoId, hlsManifestUrl, durationMs, isLive, formats, dashManifestUrl)
    }

    private fun fetchLiveDashManifest(videoId: String, origin: String, apiKey: String, visitor: String): String {
        val vrVersion = "1.65.10"
        val vrUa = "com.google.android.apps.youtube.vr.oculus/$vrVersion (Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip"
        val vrClient = JSONObject()
            .put("clientName", "ANDROID_VR")
            .put("clientVersion", vrVersion)
            .put("deviceMake", "Oculus")
            .put("deviceModel", "Quest 3")
            .put("userAgent", vrUa)
            .put("osName", "Android")
            .put("osVersion", "12L")
            .put("androidSdkVersion", 32)
            .put("hl", "en")
            .put("gl", "US")
        if (visitor.isNotBlank()) vrClient.put("visitorData", visitor)
        val bodyJson = JSONObject()
            .put("context", JSONObject().put("client", vrClient))
            .put("videoId", videoId)
            .toString()
        val req = Request.Builder()
            .url("$origin/youtubei/v1/player?key=$apiKey&prettyPrint=false")
            .header("Content-Type", "application/json")
            .header("User-Agent", vrUa)
            .header("X-YouTube-Client-Name", "28")
            .header("X-YouTube-Client-Version", vrVersion)
            .apply { if (visitor.isNotBlank()) header("X-Goog-Visitor-Id", visitor) }
            .post(bodyJson.toRequestBody("application/json".toMediaType()))
            .build()
        return runCatching {
            client.newCall(req).execute().use { res ->
                val raw = res.body?.string().orEmpty()
                if (!res.isSuccessful) {
                    AppLog.event("ANDROID_VR live dash HTTP ${res.code} video=$videoId")
                    return@use ""
                }
                val json = JSONObject(raw)
                val status = json.optJSONObject("playabilityStatus")?.optString("status").orEmpty()
                val dash = json.optJSONObject("streamingData")?.optString("dashManifestUrl").orEmpty()
                AppLog.event("ANDROID_VR live dash video=$videoId status=$status dash=${dash.isNotBlank()}")
                dash
            }
        }.onFailure { AppLog.failure("ANDROID_VR live dash video=$videoId", it) }.getOrDefault("")
    }

    fun buildDashMpd(durationMs: Long, video: VisionOsFormat?, audio: VisionOsFormat?): String {
        fun esc(s: String) = s
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
        val durSec = "%.3f".format(java.util.Locale.US, (durationMs.coerceAtLeast(1_000L)) / 1000.0)
        return buildString {
            append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n")
            append("<MPD xmlns=\"urn:mpeg:dash:schema:mpd:2011\" type=\"static\" mediaPresentationDuration=\"PT${durSec}S\" minBufferTime=\"PT1.5S\" profiles=\"urn:mpeg:dash:profile:isoff-on-demand:2011\">\n")
            append("  <Period>\n")
            if (video != null) {
                append("    <AdaptationSet mimeType=\"${esc(video.mimeType)}\" subsegmentAlignment=\"true\">\n")
                append("      <Representation id=\"${video.itag}\" codecs=\"${esc(video.codec)}\" bandwidth=\"${video.bitrate.coerceAtLeast(1)}\" width=\"${video.width}\" height=\"${video.height}\" frameRate=\"${video.fps.coerceAtLeast(1)}\">\n")
                append("        <BaseURL>${esc(video.url)}</BaseURL>\n")
                append("        <SegmentBase indexRange=\"${video.indexStart}-${video.indexEnd}\">\n")
                append("          <Initialization range=\"${video.initStart}-${video.initEnd}\"/>\n")
                append("        </SegmentBase>\n")
                append("      </Representation>\n")
                append("    </AdaptationSet>\n")
            }
            if (audio != null) {
                append("    <AdaptationSet mimeType=\"${esc(audio.mimeType)}\" subsegmentAlignment=\"true\">\n")
                append("      <Representation id=\"${audio.itag}\" codecs=\"${esc(audio.codec)}\" bandwidth=\"${audio.bitrate.coerceAtLeast(1)}\" audioSamplingRate=\"${audio.audioSampleRate}\">\n")
                append("        <BaseURL>${esc(audio.url)}</BaseURL>\n")
                append("        <SegmentBase indexRange=\"${audio.indexStart}-${audio.indexEnd}\">\n")
                append("          <Initialization range=\"${audio.initStart}-${audio.initEnd}\"/>\n")
                append("        </SegmentBase>\n")
                append("      </Representation>\n")
                append("    </AdaptationSet>\n")
            }
            append("  </Period>\n")
            append("</MPD>")
        }
    }

    /** Keeps a WEB live/premiere SABR broadcast session alive, matching the browser heartbeat flow. */
    fun checkSabrLiveHeartbeat(
        info: SabrPlaybackInfo,
        heartbeatServerData: String?,
    ): String? {
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val body = JSONObject()
            .put("context", context("WEB", info.clientVersion.ifBlank { bootstrap.version }))
            .put("heartbeatRequestParams", JSONObject().put(
                "heartbeatChecks",
                org.json.JSONArray().put("HEARTBEAT_CHECK_TYPE_LIVE_STREAM_STATUS"),
            ))
            .put("videoId", info.videoId)
        info.heartbeatToken.takeIf(String::isNotBlank)?.let { body.put("heartbeatToken", it) }
        heartbeatServerData?.takeIf(String::isNotBlank)?.let { body.put("heartbeatServerData", it) }
        val response = postAuthenticatedClient(
            "$origin/youtubei/v1/player/heartbeat?key=${bootstrap.key}&prettyPrint=false",
            body,
            origin,
            info.clientId.toString(),
            info.clientVersion.ifBlank { bootstrap.version },
            info.userAgent,
        )
        val status = response.optJSONObject("playabilityStatus")?.optString("status").orEmpty()
        AppLog.event("SABR live heartbeat video=${info.videoId} status=${status.ifBlank { "unknown" }}")
        return response.optString("heartbeatServerData").takeIf(String::isNotBlank)
    }

    fun liveChatContinuation(videoId: String): String? {
        return runCatching {
            val origin = "https://www.youtube.com"
            val bootstrap = bootstrap(origin, "WEB")
            val data = post(
                "$origin/youtubei/v1/next?key=${bootstrap.key}&prettyPrint=false",
                JSONObject().put("context", context("WEB", bootstrap.version)).put("videoId", videoId),
                origin
            )
            val sendParams = findObject(data, "sendLiveChatMessageEndpoint")
                ?.optJSONObject("sendLiveChatMessageEndpoint")
                ?.optString("params")?.takeIf(String::isNotBlank)
            sendParams?.let { liveChatSendParamsCache[videoId] = it }
            val renderer = findObject(data, "liveChatRenderer")?.optJSONObject("liveChatRenderer")
            liveChatAccessCache[videoId] = classifyLiveChatAccess(data, renderer != null, sendParams != null)
            liveChatContinuationFrom(renderer?.optJSONArray("continuations"))
        }.getOrNull()
    }

    fun liveChatAccess(videoId: String): LiveChatAccess =
        liveChatAccessCache[videoId] ?: LiveChatAccess(
            status = if (signedIn()) null else "Sign in to chat",
            canSend = false,
        )

    fun liveChatMessages(videoId: String, continuationToken: String): LiveChatPage {
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val data = post(
            "$origin/youtubei/v1/live_chat/get_live_chat?key=${bootstrap.key}&prettyPrint=false",
            JSONObject().put("context", context("WEB", bootstrap.version)).put("continuation", continuationToken),
            origin
        )
        val sendParams = findObject(data, "sendLiveChatMessageEndpoint")
            ?.optJSONObject("sendLiveChatMessageEndpoint")
            ?.optString("params")?.takeIf(String::isNotBlank)
        sendParams?.let { liveChatSendParamsCache[videoId] = it }
        val lcc = data.optJSONObject("continuationContents")?.optJSONObject("liveChatContinuation")
        val classifiedAccess = classifyLiveChatAccess(data, lcc != null, sendParams != null || liveChatSendParamsCache.containsKey(videoId))
        val previousAccess = liveChatAccessCache[videoId]
        val access = if (
            classifiedAccess.status == "You cannot send messages in this chat" &&
            previousAccess?.status != null
        ) previousAccess else classifiedAccess
        liveChatAccessCache[videoId] = access
        val actions = lcc?.optJSONArray("actions") ?: JSONArray()
        val messages = mutableListOf<LiveChatMessage>()
        for (i in 0 until actions.length()) {
            val a = actions.optJSONObject(i) ?: continue
            val item = a.optJSONObject("addChatItemAction")?.optJSONObject("item") ?: continue
            val r = item.optJSONObject("liveChatTextMessageRenderer")
                ?: item.optJSONObject("liveChatPaidMessageRenderer")
                ?: continue
            val id = r.optString("id").ifBlank { UUID.randomUUID().toString() }
            val author = r.optJSONObject("authorName")?.optString("simpleText").orEmpty()
            val thumbnails = r.optJSONObject("authorPhoto")?.optJSONArray("thumbnails")
            val avatar = thumbnails?.let { it.optJSONObject(it.length() - 1)?.optString("url") }.orEmpty()
            val runs = r.optJSONObject("message")?.optJSONArray("runs") ?: JSONArray()
            val msgBuilder = StringBuilder()
            for (j in 0 until runs.length()) {
                val runObj = runs.optJSONObject(j) ?: continue
                msgBuilder.append(runObj.optString("text"))
            }
            val msg = msgBuilder.toString()
            val timestampUsec = r.optString("timestampUsec").toLongOrNull() ?: 0L
            val superChat = r.optJSONObject("purchaseAmountText")?.optString("simpleText")
            val badges = r.optJSONArray("authorBadges") ?: JSONArray()
            var isMod = false
            var isOwner = false
            var isSponsor = false
            for (b in 0 until badges.length()) {
                val badge = badges.optJSONObject(b)?.optJSONObject("liveChatAuthorBadgeRenderer") ?: continue
                val tooltip = badge.optString("tooltip").lowercase()
                val iconType = badge.optJSONObject("customThumbnail")?.optString("url").orEmpty()
                if (tooltip.contains("moderator")) isMod = true
                if (tooltip.contains("owner")) isOwner = true
                if (tooltip.contains("member") || tooltip.contains("sponsor") || iconType.isNotBlank()) isSponsor = true
            }
            messages += LiveChatMessage(
                id = id,
                authorName = author,
                authorAvatar = avatar,
                message = msg,
                timestampUsec = timestampUsec,
                isModerator = isMod,
                isOwner = isOwner,
                isSponsor = isSponsor,
                superChatAmount = superChat,
            )
        }
        val conts = lcc?.optJSONArray("continuations")
        var nextCont: String? = null
        var timeoutMs = 3000L
        if (conts != null) {
            nextCont = liveChatContinuationFrom(conts)
            for (index in 0 until conts.length()) {
                val cObj = conts.optJSONObject(index) ?: continue
                val inner = cObj.optJSONObject("invalidationContinuationData")
                    ?: cObj.optJSONObject("timedContinuationData")
                    ?: continue
                val to = inner.optLong("timeoutMs")
                if (to > 0L) { timeoutMs = to.coerceIn(1000L, 8000L); break }
            }
        }
        return LiveChatPage(messages, nextCont, timeoutMs, access.status, access.canSend)
    }

    private fun classifyLiveChatAccess(data: JSONObject, hasChat: Boolean, hasSendEndpoint: Boolean): LiveChatAccess {
        if (hasSendEndpoint) return LiveChatAccess(canSend = true)
        val raw = data.toString().lowercase(java.util.Locale.ROOT)
        val status = when {
            !signedIn() || "signinendpoint" in raw || "sign in to chat" in raw -> "Sign in to chat"
            "subscribers-only" in raw || "subscriber-only" in raw ||
                "subscribe to this channel" in raw || "inscreva-se" in raw -> "You need to subscribe to chat"
            "members-only" in raw || "member-only" in raw ||
                "join this channel" in raw || "membros" in raw -> "Members-only chat"
            "chat is disabled" in raw || "live chat is disabled" in raw ||
                "chat desativado" in raw -> "Chat is disabled"
            !hasChat -> "Chat is unavailable"
            else -> "You cannot send messages in this chat"
        }
        return LiveChatAccess(status = status, canSend = false)
    }

    fun sendLiveChatMessage(videoId: String, text: String): Boolean {
        if (!signedIn() || text.isBlank()) return false
        return runCatching {
            val origin = "https://www.youtube.com"
            val bootstrap = bootstrap(origin, "WEB")
            val params = liveChatSendParamsCache[videoId] ?: run {
                // One recovery fetch only. Normal sends reuse the endpoint collected while opening
                // chat, avoiding a multi-megabyte /next request that can starve live playback.
                liveChatContinuation(videoId)
                liveChatSendParamsCache[videoId]
            } ?: return false
            val body = JSONObject()
                .put("context", context("WEB", bootstrap.version))
                .put("params", params)
                .put("clientMessageId", UUID.randomUUID().toString())
                .put("richMessage", JSONObject().put("textSegments", JSONArray().put(JSONObject().put("text", text))))
            val response = post("$origin/youtubei/v1/live_chat/send_message?key=${bootstrap.key}", body, origin)
            response.optJSONObject("error") == null
        }.getOrDefault(false)
    }

    private fun liveChatContinuationFrom(continuations: JSONArray?): String? {
        if (continuations == null) return null
        // Invalidation/timed continuations advance the live edge. Reload is only a fallback and may
        // point at the initial chat page again.
        for (key in listOf("invalidationContinuationData", "timedContinuationData", "reloadContinuationData")) {
            for (index in 0 until continuations.length()) {
                continuations.optJSONObject(index)?.optJSONObject(key)
                    ?.optString("continuation")?.takeIf(String::isNotBlank)?.let { return it }
            }
        }
        return null
    }

    private fun playerJavaScript(videoId: String): String {
        synchronized(playerJavaScriptCache) { playerJavaScriptCache.values.lastOrNull() }?.let { return it }
        // The cipher must come from the same desktop WEB identity that issued the SABR URL.
        val watchHtml = get("https://www.youtube.com/watch?v=$videoId", WEB_PLAYER_UA)
        val encodedPlayerUrl = Regex("\\\"(?:jsUrl|PLAYER_JS_URL)\\\":\\\"([^\\\"]+)").find(watchHtml)?.groupValues?.get(1)
            ?: error("YouTube did not expose its player JavaScript URL")
        val playerPath = JSONObject("{\"value\":\"$encodedPlayerUrl\"}").getString("value")
        val playerUrl = if (playerPath.startsWith("http")) playerPath else "https://www.youtube.com$playerPath"
        return synchronized(playerJavaScriptCache) { playerJavaScriptCache[playerUrl] }
            ?: get(playerUrl, WEB_PLAYER_UA).also { synchronized(playerJavaScriptCache) { playerJavaScriptCache[playerUrl] = it } }
    }

    private fun solveNChallenge(videoId: String, streamingUrl: String, playerJs: String? = null, clientSpecific: Boolean = false): String {
        val parsed = streamingUrl.toHttpUrlOrNull() ?: return streamingUrl
        val challenge = parsed.queryParameter("n") ?: return streamingUrl
        val cacheKey = "${if (clientSpecific) playerJs?.hashCode() ?: "client" else "web"}:$challenge"
        synchronized(nChallengeCache) { nChallengeCache[cacheKey] }?.let { solved ->
            return parsed.newBuilder().setQueryParameter("n", solved).build().toString()
        }
        val js = playerJs ?: playerJavaScript(videoId)
        val solved = EjsChallengeSolver.solveN(js, challenge)
        check(solved.isNotBlank() && solved != challenge) { "EJS returned an unchanged n challenge" }
        AppLog.event("EJS n solved video=$videoId in=$challenge out=$solved")
        synchronized(nChallengeCache) { nChallengeCache[cacheKey] = solved }
        return parsed.newBuilder().setQueryParameter("n", solved).build().toString()
    }

    fun reportPlayback(videoId: String, fromMs: Long, toMs: Long, paused: Boolean = false, ended: Boolean = false) {
        if (!signedIn() || toMs < 0L) return
        val tracking = synchronized(playbackTracking) { playbackTracking[videoId] }
        if (tracking == null) {
            AppLog.event("playback tracking skipped video=$videoId reason=no_session")
            return
        }
        val first = synchronized(tracking) { if (!tracking.started) { tracking.started = true; true } else false }
        val source = tracking.watchtimeUrl.toHttpUrlOrNull() ?: return
        val required = listOf("ei", "vm", "of")
        if (required.any { source.queryParameter(it).isNullOrBlank() }) {
            AppLog.event("playback tracking skipped video=$videoId reason=missing_${required.filter { source.queryParameter(it).isNullOrBlank() }.joinToString("_")}")
            return
        }
        val effectiveFromMs = synchronized(tracking) {
            val candidate = if (fromMs < toMs && fromMs >= 0L) {
                fromMs
            } else if (tracking.lastReportedMs in 0 until toMs) {
                tracking.lastReportedMs
            } else {
                (toMs - 1_000L).coerceAtLeast(0L)
            }
            tracking.lastReportedMs = toMs
            candidate
        }
        val fromSec = "%.3f".format(java.util.Locale.US, effectiveFromMs / 1000.0)
        val toSec = "%.3f".format(java.util.Locale.US, toMs / 1000.0)
        val elapsedSec = "%.1f".format(java.util.Locale.US, (System.currentTimeMillis() - tracking.startedAtMs).coerceAtLeast(0L) / 1000.0)
        val lactMs = ((System.currentTimeMillis() % 3000L) + 120L).toString()
        val videoLen = source.queryParameter("len")
            ?: synchronized(videoDetailsCache) { videoDetailsCache[videoId]?.durationSeconds?.takeIf { it > 0L }?.toString() }
        fun statsUrl(playback: Boolean): okhttp3.HttpUrl {
            val rawBase = if (playback) tracking.playbackUrl else tracking.watchtimeUrl
            val base = (if (tracking.music) rawBase.replace("https://s.youtube.com/", "https://music.youtube.com/") else rawBase).toHttpUrlOrNull()
                ?: error("Invalid YouTube tracking URL")
            return base.newBuilder()
                .setQueryParameter("ns", "yt")
                .setQueryParameter("ver", "2")
                .setQueryParameter("docid", source.queryParameter("docid") ?: videoId)
                .setQueryParameter("cpn", tracking.cpn)
                .setQueryParameter("lact", lactMs)
                .apply {
                    if (source.queryParameter("el").isNullOrBlank()) setQueryParameter("el", "detailpage")
                    if (!videoLen.isNullOrBlank()) setQueryParameter("len", videoLen)
                    if (tracking.music) {
                        setQueryParameter("c", "WEB_REMIX")
                        setQueryParameter("cver", bootstrap("https://music.youtube.com", "WEB_REMIX").version)
                        setQueryParameter("cplayer", "UNIPLAYER")
                        setQueryParameter("cplatform", "DESKTOP")
                    }
                }
                .apply {
                    if (playback) {
                        setQueryParameter("cmt", toSec)
                        setQueryParameter("rtn", "0")
                        setQueryParameter("rt", "0")
                        setQueryParameter("fs", "0")
                        setQueryParameter("state", if (paused) "paused" else "playing")
                    }
                    else {
                        setQueryParameter("st", fromSec)
                        setQueryParameter("et", toSec)
                        setQueryParameter("cmt", toSec)
                        setQueryParameter("rt", elapsedSec)
                        setQueryParameter("state", if (paused) "paused" else "playing")
                        if (ended || paused) setQueryParameter("final", "1") else removeAllQueryParameters("final")
                    }
                }.build()
        }
        fun send(url: okhttp3.HttpUrl) {
            val origin = if (tracking.music) "https://music.youtube.com" else "https://www.youtube.com"
            val ua = if (tracking.music) UA else WEB_PLAYER_UA
            val request = Request.Builder().url(url).apply {
                authenticatedHeaders(origin).forEach { (key, value) -> header(key, value) }
                header("User-Agent", ua)
                header("Referer", "$origin/watch?v=$videoId")
            }.build()
            client.newCall(request).execute().use { response ->
                AppLog.event("playback tracking video=$videoId kind=${if (url.encodedPath.contains("watchtime")) "watchtime" else "playback"} state=${if (ended) "ended" else if (paused) "paused" else "playing"} cmt=$toSec len=$videoLen rt=$elapsedSec lact=$lactMs HTTP ${response.code}")
            }
        }
        if (first) send(statsUrl(true))
        send(statsUrl(false))
    }

    fun preparePlaybackTracking(videoId: String, music: Boolean = false) {
        if (!signedIn()) return
        if (synchronized(playbackTracking) { playbackTracking[videoId]?.music == music }) return
        val cpn = UUID.randomUUID().toString().replace("-", "").take(16)
        val tracking = authenticatedPlayerTracking(videoId, cpn) ?: return
        if (cachePlaybackTracking(videoId, tracking, cpn, music)) {
            AppLog.event("tracking prepared for ${if (music) "YouTube Music" else "standard YouTube"} history video=$videoId")
        }
    }

    private fun cachePlaybackTracking(videoId: String, tracking: JSONObject?, cpn: String, music: Boolean = false): Boolean {
        val playback = tracking?.optJSONObject("videostatsPlaybackUrl")?.optString("baseUrl").orEmpty()
        val watchtime = tracking?.optJSONObject("videostatsWatchtimeUrl")?.optString("baseUrl").orEmpty()
        if (playback.isBlank() || watchtime.isBlank()) {
            AppLog.event("playback tracking unavailable video=$videoId")
            return false
        }
        synchronized(playbackTracking) {
            playbackTracking[videoId] = PlaybackTracking(playback, watchtime, cpn, music)
        }
        AppLog.event("playback tracking cached video=$videoId source=player_response")
        return true
    }

    private fun webPoPlayer(
        videoId: String,
        reloadToken: String? = null,
        cpnOverride: String? = null,
        adPlayback: Boolean = false,
        forceFreshPoToken: Boolean = false,
    ): JSONObject {
        val clientName = "WEB"
        val clientId = "1"
        val origin = "https://www.youtube.com"
        val showInitialProgress = reloadToken == null && !adPlayback &&
            !PlaybackLoadStatus.hasPlaybackStarted(videoId)
        if (showInitialProgress) PlaybackLoadStatus.show(videoId, "Preparing WEB session…")
        val bootstrap = bootstrap(origin, clientName, forceRefresh = forceFreshPoToken)
        if (showInitialProgress) PlaybackLoadStatus.show(videoId, "Preparing playback proof…")
        val requestedVisitor = standaloneWebVisitorData()
        val authenticated = cookies(origin).let { "SAPISID=" in it || "__Secure-3PAPISID=" in it }
        val sessionBinding = when {
            authenticated -> bootstrap.dataSyncId.takeIf(String::isNotBlank)
                ?: error("Signed-in WEB SABR session did not expose DATASYNC_ID")
            else -> requestedVisitor
        }
        val streamingBinding = if (bootstrap.gvsBindToVideoId) videoId else sessionBinding
        AppLog.event(
            "WEB PoToken binding player=${if (authenticated) "datasync" else "visitor"} gvs=${when {
                bootstrap.gvsBindToVideoId -> "video"
                authenticated -> "datasync"
                else -> "visitor"
            }}"
        )
        var token = if (reloadToken == null && !adPlayback && !forceFreshPoToken) {
            // YouTube WEB starts with a lightweight cold proof while BotGuard and
            // GenerateIT prepare the definitive minter in parallel. UMP status 2 then triggers the
            // normal refresh callback, which replaces only StreamerContext.poToken.
            WebPoTokenProvider.getOrColdStart(
                videoId,
                requestedVisitor,
                streamingBinding,
                origin,
                WEB_PLAYER_UA,
                playerContentBinding = sessionBinding,
            )
        } else {
            WebPoTokenProvider.get(
                videoId,
                requestedVisitor,
                streamingBinding,
                origin,
                WEB_PLAYER_UA,
                forceFreshChallenge = forceFreshPoToken,
                playerContentBinding = sessionBinding,
            )
        }
        if (showInitialProgress) PlaybackLoadStatus.show(videoId, "Loading player JavaScript…")
        val cpn = cpnOverride?.takeIf(String::isNotBlank)
            ?: UUID.randomUUID().toString().replace("-", "").take(16)
        val playerJs = playerJavaScript(videoId)
        if (showInitialProgress) PlaybackLoadStatus.show(videoId, "Reading player configuration…")
        val signatureTimestamp = Regex("signatureTimestamp['\":\\s]+(\\d{4,12})")
            .find(playerJs)?.groupValues?.get(1)?.toIntOrNull()
            ?: error("YouTube Music player did not expose signatureTimestamp")
        val body = JSONObject()
            .put("context", JSONObject()
                .put("client", JSONObject()
                    .put("clientName", clientName)
                    .put("clientVersion", bootstrap.version)
                    .put("clientScreen", "WATCH")
                    .put("platform", "DESKTOP")
                    .put("hl", "en")
                    .put("gl", "US")
                    .put("utcOffsetMinutes", 0)
                    .put("visitorData", token.visitorData))
                .put("request", JSONObject()
                    .put("internalExperimentFlags", JSONArray())
                    .put("useSsl", true))
                .put("user", JSONObject().put("lockedSafetyMode", false)))
            .put("videoId", videoId)
            .apply { if (reloadToken == null) put("cpn", cpn) }
            .put("playbackContext", JSONObject()
                .apply { if (adPlayback || reloadToken != null) put("adPlaybackContext", JSONObject().put("pyv", true)) }
                .put("contentPlaybackContext", JSONObject().put("signatureTimestamp", signatureTimestamp))
                .apply {
                    reloadToken?.let { token ->
                        put("reloadPlaybackContext", JSONObject().put("reloadPlaybackParams", JSONObject().put("token", token)))
                    }
                })
            .put("contentCheckOk", true)
            .put("racyCheckOk", true)
            // A reload is still a WEB /player request and must carry the player-bound
            // integrity token. Omitting it makes restricted videos return the generic
            // "This content isn't available" playability response.
            .put("serviceIntegrityDimensions", JSONObject().put("poToken", token.playerRequestPoToken))
        val request = Request.Builder()
            .url("$origin/youtubei/v1/player?prettyPrint=false&key=${bootstrap.key}")
            .header("User-Agent", WEB_PLAYER_UA)
            .header("Content-Type", "application/json")
            .header("X-Youtube-Client-Name", clientId)
            .header("X-Youtube-Client-Version", bootstrap.version)
            .header("X-Goog-Visitor-Id", token.visitorData)
            .apply {
                val accountCookies = cookies(origin)
                if (accountCookies.isNotBlank()) header("Cookie", accountCookies)
                authorization(origin)?.let { header("Authorization", it) }
                header("Origin", origin)
                header("X-Origin", origin)
                header("X-Goog-AuthUser", "0")
                header("X-Youtube-Bootstrap-Logged-In", accountCookies.isNotBlank().toString())
            }
            .post(body.toString().toRequestBody(jsonType)).build()
        if (showInitialProgress) PlaybackLoadStatus.show(videoId, "Requesting playback data…")
        val response = client.newCall(request).execute().use {
            val raw = it.body?.string().orEmpty()
            if (!it.isSuccessful) error("YouTube SABR player returned HTTP ${it.code}")
            JSONObject(raw)
        }
        response.optJSONObject("playbackTracking")?.optJSONObject("atrUrl")
            ?.optString("baseUrl")?.takeIf(String::isNotBlank)?.let { atrUrl ->
                response.put("_materialytAtrUrl", atrUrl)
            }
        if (reloadToken == null && !adPlayback && !forceFreshPoToken) {
            WebPoTokenProvider.getIfReady(
                videoId,
                requestedVisitor,
                streamingBinding,
                origin,
                WEB_PLAYER_UA,
                playerContentBinding = sessionBinding,
            )?.let { definitive ->
                token = definitive
                AppLog.event("WEB PoToken definitive proof installed before first SABR request video=$videoId")
            }
        }
        if (response.optJSONObject("videoDetails")?.optBoolean("isLive") == true) {
            // Keep the GVS proof produced by the SAME BotGuard runtime that supplied the /player
            // proof and was accepted by playback attestation above. Rebuilding BotGuard here made
            // the endpoint, player response and GVS proof belong to different integrity sessions;
            // live then started at protection=2, served only a tiny grace window and escalated to 3.
            AppLog.event("WEB live GVS PoToken retained from attested player session video=$videoId")
        }
        val streaming = response.optJSONObject("streamingData")
        val sabrUrl = streaming?.optString("serverAbrStreamingUrl").orEmpty()
        if (sabrUrl.isNotBlank()) {
            if (showInitialProgress) PlaybackLoadStatus.show(videoId, "Solving media URL…")
            streaming?.put("serverAbrStreamingUrl", solveNChallenge(videoId, sabrUrl, playerJs, false))
            response.put("_materialytNResolved", true)
        }
        return response.put("_materialytCpn", cpn)
            .put("_materialytPlayerPot", token.playerRequestPoToken)
            .put("_materialytStreamingPot", token.streamingDataPoToken)
            .put("_materialytPoTokenVisitorData", token.visitorData)
            .put("_materialytPoTokenStreamingBinding", streamingBinding)
            .put("_materialytClientVersion", bootstrap.version)
            .put("_materialytClientName", clientName)
    }

    /** Refreshes only the token carried by the active SABR streamer context. */
    fun refreshWebSabrPoToken(info: SabrPlaybackInfo): String {
        check(info.clientId == 1) { "SABR PoToken refresh is only supported by the WEB playback client" }
        val visitor = info.poTokenVisitorData.takeIf(String::isNotBlank)
            ?: error("WEB SABR session has no PoToken visitor binding")
        val binding = info.poTokenStreamingBinding.takeIf(String::isNotBlank)
            ?: error("WEB SABR session has no streaming PoToken binding")
        val refreshed = WebPoTokenProvider.get(
            info.videoId,
            visitor,
            binding,
            "https://www.youtube.com",
            WEB_PLAYER_UA,
            // Stream protection asks the already-attested minter for a new proof. Recreating the
            // BotGuard runtime here changes the visitor/minter epoch underneath the active SABR
            // session and leaves it permanently pending.
            forceFreshChallenge = false,
        )
            .streamingDataPoToken
        AppLog.event("SABR WEB streaming PoToken minted from active attested runtime video=${info.videoId}")
        return refreshed
    }

    data class RefreshedSabrEndpoint(
        val url: String,
        val ustreamerConfig: String,
        val streamingPoToken: String = "",
    )

    /** Recreates a WEB SABR endpoint after the server enters its content-ad context flow or stalls on protection. */
    fun refreshWebSabrAdPlayback(info: SabrPlaybackInfo, forceFreshCpn: Boolean = true): RefreshedSabrEndpoint {
        check(info.clientId == 1) { "Ad playback refresh is only supported by the WEB playback client" }
        val originalCpn = if (forceFreshCpn) null else info.serverAbrStreamingUrl.toHttpUrlOrNull()?.queryParameter("cpn")
        var response = if (forceFreshCpn) {
            webPoPlayer(info.videoId, forceFreshPoToken = true)
        } else {
            var res = webPoPlayer(info.videoId, cpnOverride = originalCpn, adPlayback = true, forceFreshPoToken = false)
            if (res.optJSONObject("playabilityStatus")?.optString("status") != "OK") {
                res = webPoPlayer(info.videoId, forceFreshPoToken = true)
            }
            res
        }
        val status = response.optJSONObject("playabilityStatus")?.optString("status").orEmpty()
        val reason = response.optJSONObject("playabilityStatus")?.optString("reason").orEmpty()
        check(status == "OK") { reason.ifBlank { "WEB ad playback refresh returned $status" } }
        val streaming = response.optJSONObject("streamingData")
            ?: error("WEB ad playback refresh returned no streamingData")
        val rawUrl = streaming.optString("serverAbrStreamingUrl").takeIf(String::isNotBlank)
            ?: error("WEB ad playback refresh returned no endpoint")
        val solved = if (response.optBoolean("_materialytNResolved")) rawUrl
            else solveNChallenge(info.videoId, rawUrl, playerJavaScript(info.videoId), false)
        val url = solved.toHttpUrlOrNull()?.newBuilder()
            ?.removeAllQueryParameters("pot")
            ?.removeAllQueryParameters("alr")
            ?.removeAllQueryParameters("cpn")
            ?.build()?.toString() ?: solved
        val config = findString(response, "videoPlaybackUstreamerConfig")
            ?.takeIf(String::isNotBlank) ?: info.videoPlaybackUstreamerConfig
        val streamingPot = response.optString("_materialytStreamingPot")
        AppLog.event("SABR WEB ad playback refresh ready video=${info.videoId} hasPot=${streamingPot.isNotBlank()}")
        return RefreshedSabrEndpoint(url, config, streamingPot)
    }

    /** Applies a WEB SABR RELOAD_PLAYER_RESPONSE token and returns its prepared replacement endpoint. */
    fun reloadSabrPlayback(info: SabrPlaybackInfo, reloadToken: String): Pair<String, String> {
        check(info.clientId == 1) { "SABR reload is only supported by the WEB playback client" }
        AppLog.event("SABR reload video=${info.videoId} client=WEB")
        val originalCpn = info.serverAbrStreamingUrl.toHttpUrlOrNull()?.queryParameter("cpn")
        val response = webPoPlayer(info.videoId, reloadToken = reloadToken, cpnOverride = originalCpn)
        val status = response.optJSONObject("playabilityStatus")?.optString("status").orEmpty()
        val reason = response.optJSONObject("playabilityStatus")?.optString("reason").orEmpty()
        AppLog.event("SABR reload response video=${info.videoId} client=WEB status=$status reason=${reason.take(240)}")
        if (status != "OK") error(reason.ifBlank { "SABR player reload returned $status" })
        val streaming = response.optJSONObject("streamingData") ?: error("SABR player reload returned no streamingData")
        val rawUrl = streaming.optString("serverAbrStreamingUrl").takeIf(String::isNotBlank)
            ?: error("SABR player reload returned no endpoint")
        val solved = if (response.optBoolean("_materialytNResolved")) rawUrl
            else solveNChallenge(info.videoId, rawUrl, playerJavaScript(info.videoId), false)
        val url = solved.toHttpUrlOrNull()?.newBuilder()
            ?.removeAllQueryParameters("pot")
            ?.removeAllQueryParameters("alr")
            ?.removeAllQueryParameters("cpn")
            ?.build()?.toString() ?: solved
        AppLog.event(
            "SABR player reload ready video=${info.videoId} client=WEB " +
                "config=${info.videoPlaybackUstreamerConfig.length}"
        )
        return url to info.videoPlaybackUstreamerConfig
    }

    /** Gets the visitor id used by the standalone WEB player. */
    fun standaloneWebVisitorData(): String {
        val origin = "https://www.youtube.com"
        val clientName = "WEB"
        val clientId = "1"
        val bootstrap = bootstrap(origin, clientName)
        // bootstrap() loads the actual signed-in page (including Cookie) and captures the
        // visitor identity paired with that account session. Prefer it over /visitor_id,
        // which otherwise creates a separate guest identity and invalidates the WEB PoToken.
        visitorData[origin]?.takeIf(String::isNotBlank)?.let { value ->
            synchronized(this) { standaloneWebVisitors[origin] = System.currentTimeMillis() to value }
            return value
        }
        synchronized(this) {
            standaloneWebVisitors[origin]?.takeIf { System.currentTimeMillis() - it.first < 30 * 60_000L }
                ?.second?.let { return it }
        }
        val body = JSONObject().put("context", JSONObject()
            .put("client", JSONObject()
                    .put("clientName", clientName)
                .put("clientVersion", bootstrap.version)
                .put("clientScreen", "WATCH")
                .put("platform", "DESKTOP")
                .put("hl", "en").put("gl", "US").put("utcOffsetMinutes", 0))
            .put("request", JSONObject().put("internalExperimentFlags", JSONArray()).put("useSsl", true))
            .put("user", JSONObject().put("lockedSafetyMode", false)))
        val request = Request.Builder()
            .url("$origin/youtubei/v1/visitor_id?prettyPrint=false&key=${bootstrap.key}")
            .header("User-Agent", WEB_PLAYER_UA)
            .header("Content-Type", "application/json")
            .header("X-Youtube-Client-Name", clientId)
            .header("X-Youtube-Client-Version", bootstrap.version)
            .apply {
                cookies(origin).takeIf(String::isNotBlank)?.let { header("Cookie", it) }
                authorization(origin)?.let { header("Authorization", it) }
                header("Origin", origin)
                header("X-Origin", origin)
                header("X-Goog-AuthUser", "0")
            }
            .post(body.toString().toRequestBody(jsonType)).build()
        val value = client.newCall(request).execute().use {
            val raw = it.body?.string().orEmpty()
            if (!it.isSuccessful) error("YouTube visitor_id returned HTTP ${it.code}")
            JSONObject(raw).optJSONObject("responseContext")?.optString("visitorData").orEmpty()
        }
        check(value.isNotBlank()) { "YouTube visitor_id returned no visitorData" }
        synchronized(this) { standaloneWebVisitors[origin] = System.currentTimeMillis() to value }
        AppLog.event("$clientName standalone visitor ready length=${value.length}")
        return value
    }

    private fun authenticatedPlayerTracking(videoId: String, cpn: String): JSONObject? {
        // Playback and its authenticated tracking are standardized on WEB.
        val origin = "https://www.youtube.com"
        val clientName = "WEB"
        val bootstrap = bootstrap(origin, clientName)
        val response = post("$origin/youtubei/v1/player?key=${bootstrap.key}&prettyPrint=false",
            JSONObject().put("context", context(clientName, bootstrap.version))
                .put("videoId", videoId).put("cpn", cpn)
                .put("contentCheckOk", true).put("racyCheckOk", true), origin)
        val tracking = response.optJSONObject("playbackTracking")
        AppLog.event("tracking_fetch ${clientName}_PLAYER video=$videoId status=${response.optJSONObject("playabilityStatus")?.optString("status")} tracking_found=${tracking != null}")
        return tracking
    }

    fun refreshVideoDetails(videoId: String, forcePlayerRefresh: Boolean = false): VideoDetails {
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val response = post("$origin/youtubei/v1/next?key=${bootstrap.key}",
            JSONObject().put("context", context("WEB", bootstrap.version)).put("videoId", videoId), origin)
        val primary = findObject(response, "videoPrimaryInfoRenderer")?.optJSONObject("videoPrimaryInfoRenderer")
        val secondary = findObject(response, "videoSecondaryInfoRenderer")?.optJSONObject("videoSecondaryInfoRenderer")
        // NEXT is localized. A native player response keeps the uploader's primary title,
        // description and channel name in videoDetails even when the UI language differs.
        val responseDetails = response.optJSONObject("videoDetails")
        val isCachedUpcoming = synchronized(videoDetailsCache) { videoDetailsCache[videoId]?.isUpcoming == true }
        val canonical = canonicalVideoMetadata(videoId, forceRefresh = forcePlayerRefresh || isCachedUpcoming)
        val current = videoDetails(videoId) ?: VideoDetails("Video", "")
        // player.videoDetails contains the primary metadata. The matching microformat/NEXT
        // text may be translated for the account locale, so never let it replace these fields.
        val responseTitle = canonical?.title?.trim().orEmpty()
            .ifBlank { responseDetails?.optString("title")?.trim().orEmpty() }
        val responseAuthor = canonical?.author?.trim().orEmpty()
            .ifBlank { responseDetails?.optString("author")?.trim().orEmpty() }
            .takeUnless(::isChannelMetadataLabel).orEmpty()
        val responseChannelId = responseDetails?.optString("channelId").orEmpty()
        val likeText = findLikeText(primary).orEmpty()
        val rawDateText = text(primary?.opt("dateText")).orEmpty()
        // Prefer the locale-independent player microformat date. NEXT dateText is localized
        // and relative (for example "Started streaming 20 minutes ago"), which otherwise
        // flashes before being replaced by the fixed calendar date.
        val published = canonical?.publishedDate?.takeIf(String::isNotBlank)
            ?: current.publishedDate.takeIf { Regex("\\d{4}-\\d{2}-\\d{2}").containsMatchIn(it) }
            ?: rawDateText.ifBlank { current.publishedDate }
        val attributedDescription = secondary?.optJSONObject("attributedDescription")
        val description = attributedDescription?.optString("content").orEmpty()
            .ifBlank { text(secondary?.opt("description")).orEmpty() }
            .ifBlank { current.description }
        val originalDescription = responseDetails?.optString("shortDescription").orEmpty()
        val descriptionLinks = attributedDescription?.let(::attributedDescriptionLinks).orEmpty()
            .ifEmpty { current.descriptionLinks }
        return current.copy(
            title = responseTitle.ifBlank { current.title },
            author = responseAuthor.ifBlank { current.author },
            authorUrl = responseChannelId.takeIf(String::isNotBlank)?.let { "$origin/channel/$it" }.orEmpty().ifBlank { current.authorUrl },
            authorAvatar = secondary?.let(::findLargestAvatar).orEmpty().ifBlank { current.authorAvatar },
            likeText = likeText,
            publishedDate = published,
            description = originalDescription.ifBlank { description },
            descriptionLinks = descriptionLinks,
        ).also {
            synchronized(videoDetailsCache) { videoDetailsCache[videoId] = it }
        }
    }

    fun videoInteractions(videoId: String): VideoInteractionState {
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val response = post(
            "$origin/youtubei/v1/next?key=${bootstrap.key}",
            JSONObject().put("context", context("WEB", bootstrap.version)).put("videoId", videoId),
            origin,
        )
        val primary = findObject(response, "videoPrimaryInfoRenderer")?.optJSONObject("videoPrimaryInfoRenderer")
        val owner = findObject(response, "videoOwnerRenderer")?.optJSONObject("videoOwnerRenderer")
        val subscribeRenderer = findObject(owner, "subscribeButtonRenderer")?.optJSONObject("subscribeButtonRenderer")
        val channelId = response.optJSONObject("videoDetails")?.optString("channelId").orEmpty()
            .ifBlank { owner?.let { findString(it, "browseId") }.orEmpty() }
            .ifBlank { subscribeRenderer?.optString("channelId").orEmpty() }
            .ifBlank { findString(response, "channelId").orEmpty() }
            .takeIf { it.startsWith("UC") }.orEmpty()
        val nextSubscription = subscriptionState(response, owner, channelId)
        val subscription = if (nextSubscription.first != null || channelId.isBlank()) nextSubscription else {
            runCatching { channelSubscriptionState(channelId) to "channel_browse" }
                .onFailure { AppLog.failure("video subscription fallback channel=$channelId", it) }
                .getOrDefault(null to "missing")
        }
        val subscribed = subscription.first ?: false
        AppLog.event("video interactions subscription video=$videoId channel=$channelId source=${subscription.second} subscribed=$subscribed")
        val likeStatus = findString(primary, "likeStatus").orEmpty()
        val toggleState = findString(primary, "toggleButtonStateId").orEmpty()
        val rating = when (likeStatus.uppercase()) {
            "LIKE" -> VideoRating.LIKE
            "DISLIKE" -> VideoRating.DISLIKE
            else -> when {
                toggleState.contains("STATE_ID_TYPE_LIKED", true) -> VideoRating.LIKE
                toggleState.contains("STATE_ID_TYPE_DISLIKED", true) -> VideoRating.DISLIKE
                else -> findToggledRating(primary)
            }
        }
        val related = parseItems(response)
            .filter { !it.channel && !it.playlist && it.id != videoId }
            .distinctBy { it.id }
        val relatedContinuation = findRelatedContinuationToken(response)
        // Never scan the entire /next response for this value: related-video renderers also
        // contain Like accessibility labels and can replace the current video's count.
        val likeText = findLikeText(primary).orEmpty().ifBlank { videoDetails(videoId)?.likeText.orEmpty() }
        val subscriberTextRaw = (text(owner?.opt("subscriberCountText"))
            ?: text(subscribeRenderer?.opt("longSubscriberCountText"))
            ?: text(subscribeRenderer?.opt("subscriberCountText"))
            ?: text(subscribeRenderer?.opt("shortSubscriberCountText"))).orEmpty()
        val subscriberText = subscriberTextRaw.takeIf(String::isNotBlank)?.let { englishCountLabel(it, "subscribers", "") }.orEmpty()
        val videoReport = extractReportAction(primary) ?: extractReportAction(response)
        return VideoInteractionState(rating, subscribed, channelId, likeText, related, relatedContinuation, subscriberText, videoReport?.first, videoReport?.second.orEmpty())
    }

    fun relatedVideosPage(continuation: String): RelatedVideoPage {
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val response = post(
            "$origin/youtubei/v1/next?key=${bootstrap.key}",
            JSONObject().put("context", context("WEB", bootstrap.version)).put("continuation", continuation),
            origin,
        )
        return RelatedVideoPage(
            parseItems(response).filter { !it.channel && !it.playlist }.distinctBy { it.id },
            findRelatedContinuationToken(response) ?: findContinuationToken(response),
        )
    }

    private fun findRelatedContinuationToken(response: JSONObject): String? {
        val contents = response.optJSONObject("contents")
        val desktop = contents?.optJSONObject("twoColumnWatchNextResults")
            ?.optJSONObject("secondaryResults")?.optJSONObject("secondaryResults")
            ?.optJSONArray("results")
        if (desktop != null) return findContinuationToken(desktop)
        val continuationItems = response.optJSONArray("onResponseReceivedEndpoints")
        if (continuationItems != null) {
            for (index in continuationItems.length() - 1 downTo 0) {
                val endpoint = continuationItems.optJSONObject(index) ?: continue
                val items = endpoint.optJSONObject("appendContinuationItemsAction")?.optJSONArray("continuationItems")
                    ?: endpoint.optJSONObject("reloadContinuationItemsCommand")?.optJSONArray("continuationItems")
                if (items != null) return findContinuationToken(items)
            }
        }
        return null
    }

    fun rateVideo(videoId: String, rating: VideoRating) {
        require(signedIn()) { "Sign in to rate videos" }
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val endpoint = when (rating) {
            VideoRating.LIKE -> "like"
            VideoRating.DISLIKE -> "dislike"
            VideoRating.NONE -> "removelike"
        }
        post(
            "$origin/youtubei/v1/like/$endpoint?key=${bootstrap.key}",
            JSONObject().put("context", context("WEB", bootstrap.version))
                .put("target", JSONObject().put("videoId", videoId)),
            origin,
        )
        AppLog.event("rating updated video=$videoId rating=$rating")
    }

    fun rateMusicTrack(videoId: String, liked: Boolean) {
        require(signedIn()) { "Sign in to update Liked Music" }
        val origin = "https://music.youtube.com"
        val bootstrap = bootstrap(origin, "WEB_REMIX")
        val endpoint = if (liked) "like" else "removelike"
        post(
            "$origin/youtubei/v1/like/$endpoint?key=${bootstrap.key}",
            JSONObject()
                .put("context", context("WEB_REMIX", bootstrap.version))
                .put("target", JSONObject().put("videoId", videoId)),
            origin,
        )
        AppLog.event("music rating updated video=$videoId liked=$liked")
    }

    fun setSubscription(channelId: String, subscribed: Boolean) {
        require(signedIn()) { "Sign in to subscribe" }
        require(channelId.isNotBlank()) { "Channel is still loading" }
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val endpoint = if (subscribed) "subscribe" else "unsubscribe"
        post(
            "$origin/youtubei/v1/subscription/$endpoint?key=${bootstrap.key}",
            JSONObject().put("context", context("WEB", bootstrap.version))
                .put("channelIds", JSONArray().put(channelId)),
            origin,
        )
        AppLog.event("subscription updated channel=$channelId subscribed=$subscribed")
    }

    fun channelSubscriptionState(channelId: String): Boolean {
        require(channelId.isNotBlank()) { "Channel is still loading" }
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val response = post(
            "$origin/youtubei/v1/browse?key=${bootstrap.key}",
            JSONObject().put("context", context("WEB", bootstrap.version)).put("browseId", channelId),
            origin,
        )
        val subscription = subscriptionState(response, response, channelId)
        AppLog.event("channel subscription channel=$channelId source=${subscription.second} subscribed=${subscription.first}")
        return subscription.first ?: error("YouTube did not expose this channel's subscription state")
    }

    fun isSignedInChannel(channelId: String): Boolean {
        if (!signedIn() || channelId.isBlank()) return false
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        ensureSignedInCommentChannelId(origin, bootstrap)
        return signedInCommentChannelId == channelId
    }

    /**
     * Resolve the subscription state without reading an unrelated channel from a feed or
     * recommendation. Modern YouTube responses include both button states in the view model;
     * only the entity whose key matches stateEntityStoreKey represents the active state.
     */
    private fun subscriptionState(response: JSONObject, scope: Any?, expectedChannelId: String): Pair<Boolean?, String> {
        val legacy = findObject(scope, "subscribeButtonRenderer")?.optJSONObject("subscribeButtonRenderer")
        val legacyChannelId = legacy?.optString("channelId").orEmpty()
            .ifBlank { legacy?.let { findString(it, "channelIds") }.orEmpty() }
        if (legacy?.has("subscribed") == true &&
            (expectedChannelId.isBlank() || legacyChannelId.isBlank() || legacyChannelId == expectedChannelId)
        ) return legacy.optBoolean("subscribed") to "legacy_renderer"

        val view = findObject(scope, "subscribeButtonViewModel")?.optJSONObject("subscribeButtonViewModel")
        val viewChannelId = view?.let(::findChannelId).orEmpty()
        if (view != null && (expectedChannelId.isBlank() || viewChannelId.isBlank() || viewChannelId == expectedChannelId)) {
            val key = view.optString("stateEntityStoreKey").ifBlank {
                view.optJSONObject("subscribeButtonContent")?.optJSONObject("subscribeState")?.optString("key").orEmpty()
            }
            val entity = findSubscriptionStateEntity(response, key)
            if (entity?.has("subscribed") == true) return entity.optBoolean("subscribed") to "state_entity"
        }

        val namedState = findString(scope, "subscriptionState").orEmpty()
        if (namedState.isNotBlank()) return (
            namedState.contains("SUBSCRIBED", true) && !namedState.contains("UNSUBSCRIBED", true)
        ) to "named_state"
        // Modern subscribe view models carry commands for BOTH possible states. Merely finding a
        // subscribe/unsubscribe endpoint does not identify the active state; callers must use the
        // channel browse response when neither the renderer nor its keyed state entity resolves it.
        return null to "missing"
    }

    private fun findSubscriptionStateEntity(value: Any?, key: String): JSONObject? = when (value) {
        is JSONObject -> {
            val entity = value.optJSONObject("subscriptionStateEntity")
            if (entity != null && key.isNotBlank() && entity.optString("key") == key) entity
            else value.keys().asSequence().mapNotNull { findSubscriptionStateEntity(value.opt(it), key) }.firstOrNull()
        }
        is JSONArray -> (0 until value.length()).asSequence()
            .mapNotNull { findSubscriptionStateEntity(value.opt(it), key) }.firstOrNull()
        else -> null
    }

    private fun findChannelId(value: Any?): String? = when (value) {
        is String -> value.takeIf { it.startsWith("UC") }
        is JSONObject -> value.optString("channelId").takeIf { it.startsWith("UC") }
            ?: value.optJSONArray("channelIds")?.let { ids ->
                (0 until ids.length()).asSequence().mapNotNull { findChannelId(ids.opt(it)) }.firstOrNull()
            }
            ?: value.keys().asSequence().mapNotNull { findChannelId(value.opt(it)) }.firstOrNull()
        is JSONArray -> (0 until value.length()).asSequence().mapNotNull { findChannelId(value.opt(it)) }.firstOrNull()
        else -> null
    }

    private fun findToggledRating(value: Any?): VideoRating = when (value) {
        is JSONObject -> {
            val icon = value.optJSONObject("defaultIcon")?.optString("iconType")
                .orEmpty().ifBlank { value.optJSONObject("icon")?.optString("iconType").orEmpty() }
            if (value.optBoolean("isToggled", false) && icon == "LIKE") VideoRating.LIKE
            else if (value.optBoolean("isToggled", false) && icon == "DISLIKE") VideoRating.DISLIKE
            else value.keys().asSequence().map { findToggledRating(value.opt(it)) }.firstOrNull { it != VideoRating.NONE } ?: VideoRating.NONE
        }
        is JSONArray -> (0 until value.length()).asSequence().map { findToggledRating(value.opt(it)) }.firstOrNull { it != VideoRating.NONE } ?: VideoRating.NONE
        else -> VideoRating.NONE
    }

    private fun findBoolean(value: Any?, key: String): Boolean? = when (value) {
        is JSONObject -> if (value.has(key) && value.opt(key) is Boolean) value.optBoolean(key)
            else value.keys().asSequence().mapNotNull { findBoolean(value.opt(it), key) }.firstOrNull()
        is JSONArray -> (0 until value.length()).asSequence().mapNotNull { findBoolean(value.opt(it), key) }.firstOrNull()
        else -> null
    }

    private fun containsString(value: Any?, needle: String): Boolean = when (value) {
        is String -> value.contains(needle, true)
        is JSONObject -> value.keys().asSequence().any { key -> key.contains(needle, true) || containsString(value.opt(key), needle) }
        is JSONArray -> (0 until value.length()).any { containsString(value.opt(it), needle) }
        else -> false
    }

    private fun attributedDescriptionLinks(description: JSONObject): List<DescriptionLinkTarget> {
        val content = description.optString("content")
        val runs = description.optJSONArray("commandRuns") ?: return emptyList()
        return (0 until runs.length()).mapNotNull { index ->
            val run = runs.optJSONObject(index) ?: return@mapNotNull null
            val start = run.optInt("startIndex", -1)
            val length = run.optInt("length", -1)
            if (start < 0 || length <= 0 || start + length > content.length) return@mapNotNull null
            val command = run.optJSONObject("onTap")?.optJSONObject("innertubeCommand")
                ?: run.optJSONObject("navigationEndpoint")
                ?: return@mapNotNull null
            val seekSeconds = command.optJSONObject("watchEndpoint")?.optLong("startTimeSeconds", -1L) ?: -1L
            val urlEndpoint = command.optJSONObject("urlEndpoint")
            val webUrl = urlEndpoint?.optString("url").orEmpty().ifBlank {
                command.optJSONObject("commandMetadata")?.optJSONObject("webCommandMetadata")?.optString("url").orEmpty()
            }
            val browse = command.optJSONObject("browseEndpoint")
            val browseUrl = browse?.optString("canonicalBaseUrl").orEmpty().ifBlank {
                browse?.optString("browseId")?.takeIf { it.startsWith("UC") }
                    ?.let { "/channel/$it" }.orEmpty()
            }
            val target = when {
                seekSeconds >= 0L -> "seek:$seekSeconds"
                webUrl.isNotBlank() -> if (webUrl.startsWith("/")) "https://www.youtube.com$webUrl" else webUrl
                browseUrl.isNotBlank() -> if (browseUrl.startsWith("/")) "https://www.youtube.com$browseUrl" else browseUrl
                else -> return@mapNotNull null
            }
            DescriptionLinkTarget(start, start + length, target)
        }
    }

    private fun findLikeText(value: Any?): String? = when (value) {
        is JSONObject -> {
            value.optJSONObject("factoidRenderer")?.let { factoid ->
                val label = text(factoid.opt("label")).orEmpty()
                if (label.contains("like", true)) {
                    text(factoid.opt("value"))?.takeIf(String::isNotBlank)?.let { return it }
                }
            }
            listOf("likeCount", "likeCountText", "likeCountNotliked", "likeCountNotLiked")
                .asSequence().mapNotNull { key ->
                    value.optString(key).takeIf(String::isNotBlank)
                        ?: text(value.opt(key))?.takeIf(String::isNotBlank)
                }.firstOrNull()
                ?: value.optString("accessibilityText").takeIf { label ->
                    label.contains("like", true) && label.any(Char::isDigit)
                }?.let { label ->
                    Regex("[0-9][0-9,.]*(?:[KMB])?", RegexOption.IGNORE_CASE).find(label)?.value
                }
                ?: value.keys().asSequence().mapNotNull { findLikeText(value.opt(it)) }.firstOrNull()
        }
        is JSONArray -> (0 until value.length()).asSequence().mapNotNull { findLikeText(value.opt(it)) }.firstOrNull()
        else -> null
    }


    fun lyrics(videoId: String): List<LyricLine> {
        val origin = "https://music.youtube.com"
        val bootstrap = bootstrap(origin, "WEB_REMIX")
        val next = post("$origin/youtubei/v1/next?key=${bootstrap.key}", JSONObject().put("context", context("WEB_REMIX", bootstrap.version)).put("videoId", videoId), origin)
        val browseId = findLyricsBrowseId(next) ?: error("Lyrics are not available for this track")
        val mobileContext = JSONObject().put("client", JSONObject().put("clientName", "ANDROID_MUSIC")
            .put("clientVersion", "7.01.05").put("androidSdkVersion", 35).put("hl", "en").put("gl", "US"))
        val response = postPublic("$origin/youtubei/v1/browse?prettyPrint=false", JSONObject().put("context", mobileContext).put("browseId", browseId), "26", "7.01.05")
        val timed = findArray(response, "timedLyricsData")
        if (timed != null) {
            val lines = (0 until timed.length()).mapNotNull { index ->
                val raw = timed.optJSONObject(index) ?: return@mapNotNull null
                val text = raw.optString("lyricLine").takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val range = raw.optJSONObject("cueRange") ?: return@mapNotNull LyricLine(text, -1, -1)
                LyricLine(text, range.optString("startTimeMilliseconds").toLongOrNull() ?: -1,
                    range.optString("endTimeMilliseconds").toLongOrNull() ?: -1)
            }
            if (lines.isNotEmpty()) return lines
        }
        val plain = findLongestText(response).takeIf { it.length > 20 }
            ?: error("Lyrics are not available for this track")
        return plain.lines().filter { it.isNotBlank() }.map { LyricLine(it, -1, -1) }
    }

    fun channelInfo(videoId: String): ChannelInfo {
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap("$origin/watch?v=$videoId", "WEB")
        val response = post("$origin/youtubei/v1/next?key=${bootstrap.key}",
            JSONObject().put("context", context("WEB", bootstrap.version)).put("videoId", videoId), origin)
        val owner = findObject(response, "videoOwnerRenderer")?.optJSONObject("videoOwnerRenderer")
        val ownerName = owner?.let { text(it.opt("title")) }?.trim().orEmpty()
        val metadataName = videoDetails(videoId)?.author?.trim().orEmpty()
        val responseName = findString(response.optJSONObject("videoDetails"), "author")?.trim().orEmpty()
        val channelId = response.optJSONObject("videoDetails")?.optString("channelId").orEmpty()
            .ifBlank { owner?.let { findString(it, "browseId") }.orEmpty() }
            .takeIf { it.startsWith("UC") }.orEmpty()
        // Some NEXT layouts put the handle and subscriber label in the owner title, for
        // example "@creator • 1.2M Subscribers". That is channel metadata, not its name.
        // The player author is the channel's primary name. NEXT and channel browse can localize
        // channel names, so they are fallbacks only.
        val directName = metadataName.takeIf(String::isNotBlank)?.takeUnless(::isChannelMetadataLabel)
            ?: responseName.takeIf(String::isNotBlank)?.takeUnless(::isChannelMetadataLabel)
            ?: ownerName.takeIf(String::isNotBlank)?.takeUnless(::isChannelMetadataLabel)
        val ownerAvatar = owner?.let(::findLargestAvatar).orEmpty()
        val ownerVerified = owner?.let(::hasVerifiedBadge) == true
        val channelMetadata = if (channelId.isNotBlank() && (directName == null || ownerAvatar.isBlank() || !ownerVerified)) runCatching {
            val channelResponse = post(
                "$origin/youtubei/v1/browse?key=${bootstrap.key}",
                JSONObject().put("context", context("WEB", bootstrap.version)).put("browseId", channelId),
                origin,
            )
            val metadata = findObject(channelResponse, "channelMetadataRenderer")
                ?.optJSONObject("channelMetadataRenderer")
            val pageHeader = findObject(channelResponse, "pageHeaderRenderer")
                ?.optJSONObject("pageHeaderRenderer")
            Triple(
                metadata?.optString("title")?.trim()?.takeIf(String::isNotBlank)
                    ?: pageHeader?.let { text(it.opt("pageTitle")) }?.trim()?.takeIf(String::isNotBlank),
                findChannelThumbnail(pageHeader)?.let(::highResolutionAvatarUrl).orEmpty()
                    .ifBlank { findChannelThumbnail(metadata)?.let(::highResolutionAvatarUrl).orEmpty() },
                hasVerifiedBadge(pageHeader) || hasVerifiedBadge(metadata),
            )
        }.getOrNull() else null
        val name = directName ?: channelMetadata?.first
            ?: error("Channel data is unavailable")
        return ChannelInfo(
            name,
            ownerAvatar.ifBlank { channelMetadata?.second.orEmpty() },
            ownerVerified || channelMetadata?.third == true,
            channelId,
        )
    }

    private fun isChannelMetadataLabel(value: String): Boolean {
        val normalized = value.lowercase()
        return (value.startsWith("@") && '•' in value) ||
            " subscriber" in normalized || " subscribers" in normalized
    }

    private fun findLargestAvatar(value: Any?): String? {
        var bestUrl: String? = null
        var bestPixels = -1L
        fun visit(node: Any?) {
            when (node) {
                is JSONObject -> {
                    val url = node.optString("url")
                    if (isYouTubeImageUrl(url)) {
                        val declaredWidth = node.optLong("width").coerceAtLeast(0L)
                        val declaredHeight = node.optLong("height").coerceAtLeast(0L)
                        val urlSize = Regex("=s(\\d+)").find(url)?.groupValues?.getOrNull(1)?.toLongOrNull() ?: 0L
                        val pixels = maxOf(declaredWidth * declaredHeight, urlSize * urlSize)
                        if (pixels > bestPixels) {
                            bestPixels = pixels
                            bestUrl = normalizeImageUrl(url)
                        }
                    }
                    node.keys().forEach { visit(node.opt(it)) }
                }
                is JSONArray -> for (index in 0 until node.length()) visit(node.opt(index))
            }
        }
        visit(value)
        return bestUrl?.let(::highResolutionAvatarUrl)
    }

    private fun hasVerifiedBadge(value: Any?): Boolean = when (value) {
        is JSONObject -> {
            val style = value.optString("style")
            val iconType = value.optJSONObject("icon")?.optString("iconType").orEmpty()
            val imageName = value.optString("imageName")
            val badgeType = value.optString("badgeStyle").ifBlank { value.optString("badgeType") }
            style.contains("VERIFIED", ignoreCase = true) ||
                badgeType.contains("VERIFIED", ignoreCase = true) ||
                iconType.contains("VERIFIED", ignoreCase = true) ||
                iconType == "CHECK_CIRCLE_THICK" ||
                imageName in setOf("CHECK_CIRCLE_FILLED", "CHECK_CIRCLE_THICK", "AUDIO_BADGE") ||
                value.keys().asSequence().any { hasVerifiedBadge(value.opt(it)) }
        }
        is JSONArray -> (0 until value.length()).any { hasVerifiedBadge(value.opt(it)) }
        else -> false
    }

    private fun highResolutionAvatarUrl(url: String): String = normalizeImageUrl(url)
        .replace(Regex("=s\\d+(?=-|$)"), "=s512")
        .replace(Regex("=w\\d+-h\\d+(?=-|$)"), "=w512-h512")

    private fun findLargestPostImage(value: Any?): String? {
        var best: JSONObject? = null
        var bestPixels = -1L
        fun visit(node: Any?) {
            when (node) {
                is JSONObject -> {
                    val url = node.optString("url")
                    if (isYouTubeImageUrl(url)) {
                        val width = node.optLong("width").coerceAtLeast(1L)
                        val height = node.optLong("height").coerceAtLeast(1L)
                        if (width * height > bestPixels) { bestPixels = width * height; best = node }
                    }
                    node.keys().forEach { visit(node.opt(it)) }
                }
                is JSONArray -> for (index in 0 until node.length()) visit(node.opt(index))
            }
        }
        visit(value)
        val candidate = best ?: return null
        return highResolutionArtworkUrl(candidate.optString("url"), candidate.optInt("width"), candidate.optInt("height"))
    }

    fun authenticatedHeaders(origin: String): Map<String, String> = buildMap {
        val cookie = cookies(origin)
        if (cookie.isNotBlank()) put("Cookie", cookie)
        authorization(origin)?.let { put("Authorization", it) }
        put("Origin", origin)
        put("X-Origin", origin)
        put("X-Goog-AuthUser", sessionIndices[origin] ?: "0")
        delegatedSessionIds[origin]?.takeIf { it.isNotBlank() }?.let { put("X-Goog-PageId", it) }
        put("X-Youtube-Bootstrap-Logged-In", signedIn().toString())
        put("User-Agent", UA)
    }

    fun mediaHeaders(streamUrl: String? = null): Map<String, String> = buildMap {
        val httpUrl = streamUrl?.toHttpUrlOrNull()
        val queryClient = httpUrl?.queryParameter("c")?.uppercase()
        val pathClient = when {
            streamUrl?.contains("/c/WEB") == true -> "WEB"
            streamUrl?.contains("/c/IOS") == true -> "IOS"
            streamUrl?.contains("/c/ANDROID") == true -> "ANDROID"
            else -> null
        }
        val client = queryClient ?: pathClient ?: "WEB"
        put("User-Agent", when (client) {
            "IOS" -> "com.google.ios.youtube/21.03.2 (iPhone16,2; U; CPU iOS 18_7_2 like Mac OS X)"
            "ANDROID" -> "com.google.android.youtube/19.44.38 (Linux; U; Android 14; pt_BR; SM-S921B; Build/UP1A.231005.007; Cronet/131.0.6778.39)"
            else -> WEB_PLAYER_UA
        })
        put("Origin", "https://www.youtube.com")
        put("Referer", "https://www.youtube.com/")
        val cookie = cookies("https://www.youtube.com")
        if (cookie.isNotBlank()) put("Cookie", cookie)
    }

    fun postComment(videoId: String, text: String) {
        val watchUrl = "https://www.youtube.com/watch?v=$videoId"
        val watchHtml = get(watchUrl)
        val bootstrap = bootstrap(watchUrl, "WEB")
        val nextBody = JSONObject().put("context", context("WEB", bootstrap.version)).put("videoId", videoId)
        val next = post("https://www.youtube.com/youtubei/v1/next?key=${bootstrap.key}", nextBody, bootstrap.origin)
        val params = findString(next, "createCommentParams")
            ?: runCatching { findString(initialData(watchHtml), "createCommentParams") }.getOrNull()
            ?: error("Comments are disabled or this account cannot comment on this video")
        val body = JSONObject().put("context", context("WEB", bootstrap.version)).put("createCommentParams", params).put("commentText", text)
        post("https://www.youtube.com/youtubei/v1/comment/create_comment?key=${bootstrap.key}", body, bootstrap.origin)
    }

    /** Load the first authenticated comments page while retaining YouTube's write commands. */
    fun videoComments(videoId: String): VideoCommentPage {
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        ensureSignedInCommentChannelId(origin, bootstrap)
        val first = post("$origin/youtubei/v1/next?key=${bootstrap.key}",
            JSONObject().put("context", context("WEB", bootstrap.version)).put("videoId", videoId), origin)
        val createParams = findString(first, "createCommentParams")
        val token = findCommentsSectionToken(first)
            ?: return VideoCommentPage(emptyList(), createCommentParams = createParams)
        val page = videoCommentsPage(token)
        return page.copy(createCommentParams = page.createCommentParams ?: createParams)
    }

    /** Load another top-level comments page or another replies page. */
    fun videoCommentsPage(continuation: String): VideoCommentPage {
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        ensureSignedInCommentChannelId(origin, bootstrap)
        val response = post("$origin/youtubei/v1/next?key=${bootstrap.key}",
            JSONObject().put("context", context("WEB", bootstrap.version)).put("continuation", continuation), origin)
        return parseVideoCommentPage(response)
    }

    private fun ensureSignedInCommentChannelId(origin: String, bootstrap: Bootstrap) {
        if (!signedIn() || signedInCommentChannelId != null) return
        val accountMenu = runCatching {
            post("$origin/youtubei/v1/account/account_menu?key=${bootstrap.key}",
                JSONObject().put("context", context("WEB", bootstrap.version)), origin)
        }.getOrNull()
        signedInCommentChannelId = accountMenu?.let(::findOwnChannelId)
            ?: accountMenu?.let(::findFirstChannelId)
    }

    fun postCommentWithParams(params: String, text: String): VideoComment {
        require(signedIn()) { "Sign in again to post comments" }
        val clean = text.trim()
        require(clean.isNotEmpty()) { "Comment cannot be empty" }
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val response = post("$origin/youtubei/v1/comment/create_comment?key=${bootstrap.key}",
            JSONObject().put("context", context("WEB", bootstrap.version))
                .put("createCommentParams", params).put("commentText", clean), origin)
        return createdComment(response, clean)
    }

    fun postCommentReply(params: String, text: String): VideoComment {
        require(signedIn()) { "Sign in again to post replies" }
        val clean = text.trim()
        require(clean.isNotEmpty()) { "Reply cannot be empty" }
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val response = post("$origin/youtubei/v1/comment/create_comment_reply?key=${bootstrap.key}",
            JSONObject().put("context", context("WEB", bootstrap.version))
                .put("createReplyParams", params).put("commentText", clean), origin)
        return createdComment(response, clean)
    }

    fun updateComment(params: String, text: String, isReply: Boolean = false, apiUrl: String? = null): VideoComment {
        require(signedIn()) { "Sign in again to edit comments" }
        val clean = text.trim()
        require(clean.isNotEmpty()) { "Comment cannot be empty" }
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val suppliedEndpoint = apiUrl?.substringAfter("/youtubei/v1/comment/")?.substringBefore('?')
            ?.takeIf(String::isNotBlank)
            ?: if (isReply) "update_comment_reply" else "update_comment"
        val candidates = if (isReply) listOf(
            suppliedEndpoint to "updateCommentParams",
            "update_comment" to "updateCommentParams",
        ).distinct() else listOf(suppliedEndpoint to "updateCommentParams")
        var lastFailure: Throwable? = null
        var response: JSONObject? = null
        for ((endpoint, paramsKey) in candidates) {
            AppLog.event("comment edit request endpoint=$endpoint paramsKey=$paramsKey paramsLength=${params.length} apiUrlPresent=${!apiUrl.isNullOrBlank()}")
            val attempt = runCatching {
                post("$origin/youtubei/v1/comment/$endpoint?key=${bootstrap.key}",
                    JSONObject().put("context", context("WEB", bootstrap.version))
                        .put(paramsKey, params).put("commentText", clean), origin)
            }
            if (attempt.isSuccess) {
                response = attempt.getOrThrow()
                break
            }
            lastFailure = attempt.exceptionOrNull()
            if (lastFailure?.message != "YouTube returned HTTP 400") throw (lastFailure ?: IllegalStateException("Reply edit failed"))
        }
        val editResponse = response ?: throw (lastFailure ?: IllegalStateException("YouTube rejected the reply edit"))
        return createdComment(editResponse, clean)
    }

    fun userMentionSuggestions(query: String): List<MentionSuggestion> {
        if (!signedIn()) return emptyList()
        val clean = query.trim().removePrefix("@")
        val origin = "https://www.youtube.com"
        val bootstrap = runCatching { bootstrap(origin, "WEB") }.getOrNull() ?: return emptyList()
        val body = JSONObject()
            .put("context", context("WEB", bootstrap.version))
            .apply { if (clean.isNotEmpty()) put("input", clean) }
        val response = runCatching {
            post("$origin/youtubei/v1/get_user_mention_suggestions?key=${bootstrap.key}&prettyPrint=false", body, origin)
        }.onFailure { AppLog.failure("user mention suggestions", it) }.getOrNull() ?: return emptyList()
        val arr = response.optJSONArray("suggestions") ?: return emptyList()
        val out = ArrayList<MentionSuggestion>(arr.length())
        for (i in 0 until arr.length()) {
            val renderer = arr.optJSONObject(i)?.optJSONObject("userMentionSuggestionRenderer") ?: continue
            val channelId = renderer.optString("channelId").orEmpty()
            val rawHandle = text(renderer.opt("handle")).orEmpty().ifBlank { renderer.optString("handle").orEmpty() }
            val handle = rawHandle.trim().removePrefix("@")
            val displayName = text(renderer.opt("displayName")).orEmpty()
                .ifBlank { renderer.optString("displayName").orEmpty() }
                .ifBlank { handle }
            if (handle.isBlank() && displayName.isBlank()) continue
            val avatar = findThumbnail(renderer.opt("avatar") ?: renderer.opt("thumbnail")).orEmpty()
            val isVerified = renderer.optBoolean("isVerified", false)
            val details = text(renderer.opt("details")).orEmpty()
            out.add(
                MentionSuggestion(
                    channelId = channelId,
                    handle = handle.ifBlank { displayName.replace(" ", "") },
                    displayName = displayName,
                    avatarUrl = highResolutionAvatarUrl(avatar),
                    isVerified = isVerified,
                    details = details,
                )
            )
        }
        return out
    }

    fun toggleCreatorHeart(heart: Boolean, heartAction: String?, unheartAction: String?): Boolean {
        require(signedIn()) { "Sign in again to heart comments" }
        val action = (if (heart) heartAction else unheartAction)?.takeIf(String::isNotBlank)
            ?: error("Creator heart is not available for this comment")
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val response = post(
            "$origin/youtubei/v1/comment/perform_comment_action?key=${bootstrap.key}",
            JSONObject()
                .put("context", context("WEB", bootstrap.version))
                .put("actions", JSONArray().put(action)),
            origin,
        )
        val result = response.optJSONArray("actionResults")?.optJSONObject(0)
            ?: findNestedObjectValue(response, "actionResult")
        val status = result?.optString("status").orEmpty()
        AppLog.event("creatorHeart heart=$heart actionPrefix=${action.take(12)} status=${status.ifBlank { "empty" }}")
        if (status.isNotBlank() && status != "STATUS_SUCCEEDED") {
            error(feedback(result) ?: status)
        }
        return heart
    }

    fun performCommentModerationAction(action: String) {
        require(signedIn()) { "Sign in again to moderate comments" }
        val trimmed = action.trim()
        require(trimmed.isNotBlank()) { "Moderation action is not available for this comment" }
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val response = post(
            "$origin/youtubei/v1/comment/perform_comment_action?key=${bootstrap.key}",
            JSONObject()
                .put("context", context("WEB", bootstrap.version))
                .put("actions", JSONArray().put(trimmed)),
            origin,
        )
        val result = response.optJSONArray("actionResults")?.optJSONObject(0)
            ?: findNestedObjectValue(response, "actionResult")
        val status = result?.optString("status").orEmpty()
        if (status.isNotBlank() && status != "STATUS_SUCCEEDED") {
            error(feedback(result) ?: status)
        }
    }

    fun deleteComment(videoId: String, comment: VideoComment, allowModeration: Boolean = false) {
        require(signedIn()) { "Sign in again to delete comments" }
        require(comment.isOwn || allowModeration) { "You can only delete your own comments" }
        val origin = "https://www.youtube.com"
        val bootstrap = bootstrap(origin, "WEB")
        val action = comment.deleteParams ?: deleteCommentParams(videoId, comment.id)
        val response = post("$origin/youtubei/v1/comment/perform_comment_action?key=${bootstrap.key}",
            JSONObject().put("context", context("WEB", bootstrap.version))
                .put("actions", JSONArray().put(action)), origin)
        val remove = findNestedObjectValue(response, "removeCommentAction")
        val result = remove?.optJSONObject("actionResult") ?: findNestedObjectValue(response, "actionResult")
        val status = result?.optString("status").orEmpty()
        if (status != "STATUS_SUCCEEDED") error(feedback(result) ?: status.ifBlank { "YouTube did not confirm deletion" })
        remove?.optString("commentId")?.takeIf(String::isNotBlank)?.let {
            check(it == comment.id) { "YouTube confirmed a different comment" }
        }
        sessionOwnedCommentIds.remove(comment.id)
    }

    private fun createdComment(response: JSONObject, fallbackText: String): VideoComment {
        val result = findNestedObjectValue(response, "actionResult")
        val status = result?.optString("status").orEmpty()
        if (status.isNotBlank() && status != "STATUS_SUCCEEDED") error(feedback(result) ?: status)
        val renderer = findObjectWithString(response, "commentRenderer", "commentId")
        val parsed = renderer?.let { parseVideoComment(JSONObject().put("commentRenderer", it), emptyMap()) }
        if (parsed != null) {
            sessionOwnedCommentIds += parsed.id
            parsed.author.commentAuthorKey()?.let(sessionOwnedCommentAuthors::add)
            return parsed.copy(
                isOwn = true,
                updateParams = findString(response, "updateCommentParams"),
                deleteParams = findString(response, "deleteCommentParams"),
            )
        }
        // A successful write may omit its renderer. Showing the submitted text avoids
        // inviting a duplicate retry; mutation actions stay hidden until a real id arrives.
        if (status == "STATUS_SUCCEEDED") return VideoComment(
            id = "local-${UUID.randomUUID()}", author = "You", text = fallbackText,
            published = "Just now", likes = "", isOwn = false,
        )
        error("YouTube did not return the posted comment")
    }

    private fun feedback(result: JSONObject?): String? =
        text(result?.opt("feedbackText"))?.takeIf(String::isNotBlank)

    private fun findNestedObjectValue(value: Any?, key: String): JSONObject? = when (value) {
        is JSONObject -> value.optJSONObject(key)
            ?: value.keys().asSequence().mapNotNull { findNestedObjectValue(value.opt(it), key) }.firstOrNull()
        is JSONArray -> (0 until value.length()).asSequence().mapNotNull { findNestedObjectValue(value.opt(it), key) }.firstOrNull()
        else -> null
    }

    private fun findObjectWithString(value: Any?, key: String, required: String): JSONObject? = when (value) {
        is JSONObject -> value.optJSONObject(key)?.takeIf { it.optString(required).isNotBlank() }
            ?: value.keys().asSequence().mapNotNull { findObjectWithString(value.opt(it), key, required) }.firstOrNull()
        is JSONArray -> (0 until value.length()).asSequence().mapNotNull { findObjectWithString(value.opt(it), key, required) }.firstOrNull()
        else -> null
    }

    private fun deleteCommentParams(videoId: String, commentId: String): String {
        val proto = ByteArrayOutputStream()
        fun varint(value: Long) { var current = value; while (current and -128L != 0L) { proto.write(((current and 127L) or 128L).toInt()); current = current ushr 7 }; proto.write(current.toInt()) }
        fun number(field: Int, value: Long) { varint((field shl 3).toLong()); varint(value) }
        fun string(field: Int, value: String) { val bytes = value.toByteArray(Charsets.UTF_8); varint(((field shl 3) or 2).toLong()); varint(bytes.size.toLong()); proto.write(bytes) }
        number(1, 6); number(2, 2); string(3, commentId); string(5, videoId)
        return URLEncoder.encode(android.util.Base64.encodeToString(proto.toByteArray(), android.util.Base64.NO_WRAP), "UTF-8")
    }

    private fun findCommentsSectionToken(value: Any?): String? = when (value) {
        is JSONObject -> {
            val section = value.optJSONObject("itemSectionRenderer")
            if (section?.optString("targetId") == "comments-section") {
                findContinuationToken(section)
            } else value.keys().asSequence().mapNotNull { findCommentsSectionToken(value.opt(it)) }.firstOrNull()
        }
        is JSONArray -> (0 until value.length()).asSequence().mapNotNull { findCommentsSectionToken(value.opt(it)) }.firstOrNull()
        else -> null
    }

    private fun parseVideoCommentPage(response: JSONObject): VideoCommentPage {
        val endpoints = response.optJSONArray("onResponseReceivedEndpoints")
        var contents: JSONArray? = null
        if (endpoints != null) for (index in endpoints.length() - 1 downTo 0) {
            val endpoint = endpoints.optJSONObject(index) ?: continue
            contents = endpoint.optJSONObject("reloadContinuationItemsCommand")?.optJSONArray("continuationItems")
                ?: endpoint.optJSONObject("appendContinuationItemsAction")?.optJSONArray("continuationItems")
            if (contents != null) break
        }
        contents ?: return VideoCommentPage(emptyList())

        val mutations = mutableMapOf<String, JSONObject>()
        val mutationArray = response.optJSONObject("frameworkUpdates")?.optJSONObject("entityBatchUpdate")?.optJSONArray("mutations")
        if (mutationArray != null) for (index in 0 until mutationArray.length()) {
            mutationArray.optJSONObject(index)?.let { mutation ->
                mutation.optString("entityKey").takeIf(String::isNotBlank)?.let { mutations[it] = mutation.optJSONObject("payload") ?: JSONObject() }
            }
        }

        val comments = ArrayList<VideoComment>()
        var next: String? = null
        for (index in 0 until contents.length()) {
            val item = contents.optJSONObject(index) ?: continue
            item.optJSONObject("continuationItemRenderer")?.let { next = findContinuationToken(it) ?: next }
            parseVideoComment(item, mutations)?.let(comments::add)
        }
        return VideoCommentPage(comments.distinctBy { it.id }, next, findString(response, "createCommentParams"))
    }

    private fun parseVideoComment(item: JSONObject, mutations: Map<String, JSONObject>): VideoComment? {
        val thread = item.optJSONObject("commentThreadRenderer")
        val root = thread ?: item
        val replies = thread?.optJSONObject("replies")?.optJSONObject("commentRepliesRenderer")
        val legacy = root.optJSONObject("comment")?.optJSONObject("commentRenderer")
            ?: root.optJSONObject("commentRenderer")
        if (legacy != null) {
            val id = legacy.optString("commentId")
            if (id.isBlank()) return null
            val authorName = text(legacy.opt("authorText")).orEmpty().ifBlank { "YouTube user" }
            val authorChannelId = findString(legacy.opt("authorEndpoint"), "browseId")
                ?.takeIf { it.startsWith("UC") }
                ?: findString(legacy, "authorExternalChannelId").orEmpty()
            val updateReplyParams = findString(root, "updateReplyParams") ?: findString(legacy, "updateReplyParams")
                ?: findMenuCommand(root, "Edit", "updateReplyParams")
            val updateApiUrl = findMenuCommand(root, "Edit", "apiUrl")
            val updateParams = findString(root, "updateCommentParams") ?: findString(legacy, "updateCommentParams")
                ?: findMenuCommand(root, "Edit", "updateCommentParams") ?: updateReplyParams
            val ownDeleteParams = findString(root, "deleteCommentParams") ?: findString(legacy, "deleteCommentParams")
            val menuDeleteAction = findMenuCommandByIcon(root, setOf("DELETE"), "action")
                ?: findMenuCommand(root, "Delete", "action")
            val hideUserAction = findMenuCommandByIcon(root, setOf("PERSON_CIRCLE_SLASH"), "action")
                ?: findMenuCommand(root, "HideUser", "action")
            val isLikelyOwn = id in sessionOwnedCommentIds || updateParams != null || ownDeleteParams != null ||
                (authorChannelId.isNotBlank() && authorChannelId == signedInCommentChannelId)
            val isModeratorOnOther = !isLikelyOwn && (hideUserAction != null || (menuDeleteAction != null && updateParams == null))
            val deleteParams = if (isModeratorOnOther) ownDeleteParams else (ownDeleteParams ?: menuDeleteAction)
            val moderateRemoveAction = if (isModeratorOnOther) menuDeleteAction else null
            val ownsActions = updateParams != null || deleteParams != null
            val authorKey = authorName.commentAuthorKey()
            if (ownsActions) authorKey?.let(sessionOwnedCommentAuthors::add)
            val isOwn = id in sessionOwnedCommentIds || ownsActions ||
                (authorChannelId.isNotBlank() && authorChannelId == signedInCommentChannelId) ||
                (!isModeratorOnOther && authorKey != null && authorKey in sessionOwnedCommentAuthors)
            if (isOwn && updateParams == null) {
                AppLog.event("owned comment edit action missing renderer=legacy keys=${jsonKeySummary(root, legacy)}")
            }
            val heartRenderer = findObject(legacy.opt("actionButtons"), "creatorHeartRenderer")?.optJSONObject("creatorHeartRenderer")
            val creatorHeart = heartRenderer?.optBoolean("isHearted", false) == true
            val creatorHeartAvatar = findThumbnail(heartRenderer?.opt("creatorThumbnail")).orEmpty()
            val heartAction = findString(heartRenderer?.opt("heartEndpoint"), "action")
            val unheartAction = findString(heartRenderer?.opt("unheartEndpoint"), "action")
            return VideoComment(
                id = id,
                author = authorName,
                text = text(legacy.opt("contentText")).orEmpty(),
                published = text(legacy.opt("publishedTimeText")).orEmpty(),
                likes = text(legacy.opt("voteCount")).orEmpty(),
                avatar = findThumbnail(legacy.opt("authorThumbnail")).orEmpty(),
                replyCount = legacy.optInt("replyCount", 0),
                repliesContinuation = replies?.let(::findContinuationToken),
                createReplyParams = findString(root, "createReplyParams") ?: findString(legacy, "createReplyParams"),
                isOwn = isOwn,
                authorChannelId = authorChannelId,
                updateParams = updateParams,
                updateIsReply = updateReplyParams != null,
                updateApiUrl = updateApiUrl,
                deleteParams = deleteParams,
                reportParams = extractReportAction(legacy.opt("actionMenu") ?: root)?.first,
                reportFlowType = extractReportAction(legacy.opt("actionMenu") ?: root)?.second.orEmpty(),
                creatorHeart = creatorHeart,
                creatorHeartAvatar = creatorHeartAvatar,
                heartAction = heartAction,
                unheartAction = unheartAction,
                moderateRemoveAction = moderateRemoveAction,
                hideUserAction = if (isModeratorOnOther) hideUserAction else null,
            )
        }

        val wrapper = root.optJSONObject("commentViewModel") ?: return null
        val view = wrapper.optJSONObject("commentViewModel") ?: wrapper
        val commentPayload = mutations[view.optString("commentKey")]?.optJSONObject("commentEntityPayload")
        val properties = commentPayload?.optJSONObject("properties")
        val author = commentPayload?.optJSONObject("author")
        val toolbar = commentPayload?.optJSONObject("toolbar")
        val toolbarSurface = mutations[view.optString("toolbarSurfaceKey")]
            ?.optJSONObject("engagementToolbarSurfaceEntityPayload")
        val toolbarState = mutations[view.optString("toolbarStateKey")]
            ?.optJSONObject("engagementToolbarStateEntityPayload")
        val creatorHeart = toolbarState?.optString("heartState") == "TOOLBAR_HEART_STATE_HEARTED"
        val creatorHeartAvatar = highResolutionAvatarUrl(toolbar?.optString("creatorThumbnailUrl").orEmpty())
        val heartAction = findObject(toolbarSurface ?: root, "heartCommand")?.optJSONObject("heartCommand")?.let { findString(it, "action") }
        val unheartAction = findObject(toolbarSurface ?: root, "unheartCommand")?.optJSONObject("unheartCommand")?.let { findString(it, "action") }
        val commentSurface = mutations[view.optString("commentSurfaceKey")]
            ?.optJSONObject("commentSurfaceEntityPayload")
        val sharedPayload = mutations[view.optString("sharedKey")]
        val id = properties?.optString("commentId").orEmpty().ifBlank { view.optString("commentId") }
        if (id.isBlank()) return null
        val authorName = author?.optString("displayName").orEmpty().ifBlank { "YouTube user" }
        val authorChannelId = author?.optString("channelId").orEmpty()
            .ifBlank { findString(author, "browseId").orEmpty() }
        val replyCountText = toolbar?.optString("replyCount").orEmpty()
        val updateReplyParams = findString(root, "updateReplyParams")
            ?: findString(commentPayload, "updateReplyParams")
            ?: findString(toolbarSurface, "updateReplyParams")
            ?: findString(commentSurface, "updateReplyParams")
            ?: findString(sharedPayload, "updateReplyParams")
            ?: findMenuCommand(toolbarSurface, "Edit", "updateReplyParams")
            ?: findMenuCommand(root, "Edit", "updateReplyParams")
        val updateApiUrl = findMenuCommand(toolbarSurface, "Edit", "apiUrl") ?: findMenuCommand(root, "Edit", "apiUrl")
        val updateParams = findString(root, "updateCommentParams")
            ?: findString(commentPayload, "updateCommentParams")
            ?: findString(toolbarSurface, "updateCommentParams")
            ?: findString(commentSurface, "updateCommentParams")
            ?: findString(sharedPayload, "updateCommentParams")
            ?: findMenuCommand(toolbarSurface, "Edit", "updateCommentParams")
            ?: findMenuCommand(root, "Edit", "updateCommentParams")
            ?: updateReplyParams
        val ownDeleteParams = findString(root, "deleteCommentParams")
            ?: findString(commentPayload, "deleteCommentParams")
            ?: findString(toolbarSurface, "deleteCommentParams")
            ?: findString(commentSurface, "deleteCommentParams")
            ?: findString(sharedPayload, "deleteCommentParams")
        val menuDeleteAction = findMenuCommandByIcon(toolbarSurface, setOf("DELETE"), "action")
            ?: findMenuCommandByIcon(commentSurface, setOf("DELETE"), "action")
            ?: findMenuCommandByIcon(sharedPayload, setOf("DELETE"), "action")
            ?: findMenuCommandByIcon(root, setOf("DELETE"), "action")
            ?: findMenuCommand(toolbarSurface, "Delete", "action")
            ?: findMenuCommand(commentSurface, "Delete", "action")
            ?: findMenuCommand(sharedPayload, "Delete", "action")
            ?: findMenuCommand(root, "Delete", "action")
        val hideUserAction = findMenuCommandByIcon(toolbarSurface, setOf("PERSON_CIRCLE_SLASH"), "action")
            ?: findMenuCommandByIcon(commentSurface, setOf("PERSON_CIRCLE_SLASH"), "action")
            ?: findMenuCommandByIcon(sharedPayload, setOf("PERSON_CIRCLE_SLASH"), "action")
            ?: findMenuCommandByIcon(root, setOf("PERSON_CIRCLE_SLASH"), "action")
            ?: findMenuCommand(toolbarSurface, "HideUser", "action")
            ?: findMenuCommand(commentSurface, "HideUser", "action")
            ?: findMenuCommand(sharedPayload, "HideUser", "action")
            ?: findMenuCommand(root, "HideUser", "action")
        val isLikelyOwn = author?.optBoolean("isCurrentUser", false) == true ||
            id in sessionOwnedCommentIds || updateParams != null || ownDeleteParams != null ||
            (authorChannelId.isNotBlank() && authorChannelId == signedInCommentChannelId)
        val isModeratorOnOther = !isLikelyOwn && (hideUserAction != null || (menuDeleteAction != null && updateParams == null))
        val deleteParams = if (isModeratorOnOther) ownDeleteParams else (ownDeleteParams ?: menuDeleteAction)
        val moderateRemoveAction = if (isModeratorOnOther) menuDeleteAction else null
        val ownsActions = updateParams != null || deleteParams != null
        val authorKey = authorName.commentAuthorKey()
        if (ownsActions) authorKey?.let(sessionOwnedCommentAuthors::add)
        val isOwn = author?.optBoolean("isCurrentUser", false) == true ||
            id in sessionOwnedCommentIds || ownsActions ||
            (authorChannelId.isNotBlank() && authorChannelId == signedInCommentChannelId) ||
            (!isModeratorOnOther && authorKey != null && authorKey in sessionOwnedCommentAuthors)
        if (isOwn && updateParams == null) {
            AppLog.event("owned comment edit action missing renderer=modern keys=${jsonKeySummary(root, commentPayload, toolbarSurface, commentSurface, sharedPayload)}")
        }
        return VideoComment(
            id = id,
            author = authorName,
            text = text(properties?.opt("content")).orEmpty(),
            published = properties?.optString("publishedTime").orEmpty(),
            likes = toolbar?.optString("likeCountNotliked").orEmpty(),
            avatar = findThumbnail(commentPayload?.opt("avatar")).orEmpty().ifBlank { author?.optString("avatarThumbnailUrl").orEmpty() },
            replyCount = replyCountText.filter(Char::isDigit).toIntOrNull() ?: 0,
            repliesContinuation = replies?.let(::findContinuationToken),
            createReplyParams = findString(toolbarSurface, "createReplyParams")
                ?: findString(root, "createReplyParams")
                ?: findString(commentPayload, "createReplyParams"),
            isOwn = isOwn,
            authorChannelId = authorChannelId,
            updateParams = updateParams,
            updateIsReply = updateReplyParams != null,
            updateApiUrl = updateApiUrl,
            deleteParams = deleteParams,
            reportParams = extractReportAction(toolbarSurface ?: commentSurface ?: sharedPayload ?: root)?.first,
            reportFlowType = extractReportAction(toolbarSurface ?: commentSurface ?: sharedPayload ?: root)?.second.orEmpty(),
            creatorHeart = creatorHeart,
            creatorHeartAvatar = creatorHeartAvatar,
            heartAction = heartAction,
            unheartAction = unheartAction,
            moderateRemoveAction = moderateRemoveAction,
            hideUserAction = if (isModeratorOnOther) hideUserAction else null,
        )
    }

    private fun String.commentAuthorKey(): String? = trim().lowercase()
        .removePrefix("@").takeIf { it.isNotBlank() && it != "youtube user" && it != "you" }

    private fun jsonKeySummary(vararg values: Any?): String {
        val keys = linkedSetOf<String>()
        fun visit(value: Any?, depth: Int) {
            if (depth > 20 || keys.size >= 400) return
            when (value) {
                is JSONObject -> value.keys().forEach { key -> keys += key; visit(value.opt(key), depth + 1) }
                is JSONArray -> for (index in 0 until minOf(value.length(), 8)) visit(value.opt(index), depth + 1)
            }
        }
        values.forEach { visit(it, 0) }
        return keys.joinToString(",")
    }

    private fun findMenuCommandByIcon(value: Any?, iconTypes: Set<String>, commandKey: String): String? = when (value) {
        is JSONObject -> {
            val renderer = value.optJSONObject("menuServiceItemRenderer")
                ?: value.optJSONObject("menuNavigationItemRenderer")
            val iconType = renderer?.optJSONObject("icon")?.optString("iconType").orEmpty()
            if (renderer != null && iconType in iconTypes) {
                findString(renderer, commandKey)
            } else value.keys().asSequence().mapNotNull { findMenuCommandByIcon(value.opt(it), iconTypes, commandKey) }.firstOrNull()
        }
        is JSONArray -> (0 until value.length()).asSequence().mapNotNull { findMenuCommandByIcon(value.opt(it), iconTypes, commandKey) }.firstOrNull()
        else -> null
    }

    private fun findMenuCommand(value: Any?, label: String, commandKey: String): String? = when (value) {
        is JSONObject -> {
            val renderer = value.optJSONObject("menuServiceItemRenderer")
                ?: value.optJSONObject("menuNavigationItemRenderer")
            val itemLabel = renderer?.optString("label").orEmpty()
                .ifBlank { text(renderer?.opt("text")).orEmpty() }
            val normalizedLabel = itemLabel.trim().lowercase()
            val expectedLabels = when (label.lowercase()) {
                "edit" -> setOf("edit", "editar")
                "delete" -> setOf("delete", "remove", "excluir", "remover")
                "hideuser" -> setOf("hide user from channel", "hide user", "ocultar do canal", "ocultar usuário", "ocultar usuario")
                else -> setOf(label.lowercase())
            }
            if (renderer != null && normalizedLabel in expectedLabels) {
                findString(renderer, commandKey)
            } else value.keys().asSequence().mapNotNull { findMenuCommand(value.opt(it), label, commandKey) }.firstOrNull()
        }
        is JSONArray -> (0 until value.length()).asSequence().mapNotNull { findMenuCommand(value.opt(it), label, commandKey) }.firstOrNull()
        else -> null
    }

    private fun browse(origin: String, browseId: String, clientName: String): List<FeedItem> {
        val bootstrap = bootstrap(origin, clientName)
        val body = JSONObject().put("context", context(clientName, bootstrap.version)).put("browseId", browseId)
        return parseItems(post("$origin/youtubei/v1/browse?key=${bootstrap.key}", body, origin))
    }

    private data class Bootstrap(
        val key: String,
        val version: String,
        val origin: String,
        val dataSyncId: String = "",
        val gvsBindToVideoId: Boolean = false,
    )

    private fun beginFeedLoad(name: String): Long {
        val generation = feedGeneration.incrementAndGet()
        activeFeedCall.getAndSet(null)?.cancel()
        AppLog.event("feed=$name generation=$generation")
        return generation
    }

    private fun bootstrap(origin: String, clientName: String, requestGeneration: Long? = null, forceRefresh: Boolean = false): Bootstrap {
        val baseOrigin = if (origin.contains("music.youtube.com")) "https://music.youtube.com" else "https://www.youtube.com"
        if (!forceRefresh) {
            synchronized(bootstrapCache) {
                bootstrapCache["$baseOrigin:$clientName"]?.takeIf { System.currentTimeMillis() - it.first < 30 * 60_000L }?.second?.let { return it }
            }
        }
        val fetchUa = if (clientName == "WEB") WEB_PLAYER_UA else UA
        val html = get(baseOrigin, userAgent = fetchUa, requestGeneration = requestGeneration)
        val key = Regex("\"INNERTUBE_API_KEY\":\"([^\"]+)").find(html)?.groupValues?.get(1)
            ?: error("Unable to discover YouTube's internal API key")
        val version = Regex("\"INNERTUBE_CLIENT_VERSION\":\"([^\"]+)").find(html)?.groupValues?.get(1)
            ?: if (clientName == "WEB_REMIX") "1.20260901.01.00" else "2.20260901.00.00"
        clientVersions[baseOrigin] = version
        Regex("\"VISITOR_DATA\":\"([^\"]+)").find(html)?.groupValues?.get(1)?.let { visitorData[baseOrigin] = it }
        val dataSyncId = Regex("\"DATASYNC_ID\":\"([^\"]+)").find(html)?.groupValues?.get(1).orEmpty()
            .substringBefore("||").trim()
        val delegatedId = Regex("\"DELEGATED_SESSION_ID\":\"([^\"]+)").find(html)?.groupValues?.get(1).orEmpty().trim()
        if (delegatedId.isNotBlank()) delegatedSessionIds[baseOrigin] = delegatedId
        else delegatedSessionIds.remove(baseOrigin)
        Regex("\"SESSION_INDEX\":\"?(\\d+)\"?").find(html)?.groupValues?.get(1)?.takeIf { it.isNotBlank() }?.let {
            sessionIndices[baseOrigin] = it
        }
        AppLog.event("bootstrap origin=$baseOrigin delegated=${delegatedSessionIds[baseOrigin]?.isNotBlank() == true} sessionIdx=${sessionIndices[baseOrigin] ?: "0"}")
        val gvsBindToVideoId = html.contains("html5_generate_content_po_token=true") ||
            html.contains("html5_generate_content_po_token%3Dtrue") ||
            html.contains("html5_generate_content_po_token\\u003dtrue")
        return Bootstrap(key, version, baseOrigin, dataSyncId, gvsBindToVideoId).also {
            synchronized(bootstrapCache) { bootstrapCache["$baseOrigin:$clientName"] = System.currentTimeMillis() to it }
        }
    }

    private fun context(name: String, version: String): JSONObject {
        val origin = if (name == "WEB_REMIX") "https://music.youtube.com" else "https://www.youtube.com"
        return JSONObject().put("client", JSONObject().put("clientName", name).put("clientVersion", version)
            .put("hl", "en").put("gl", "US").apply { visitorData[origin]?.let { put("visitorData", it) } })
    }

    private fun get(url: String, userAgent: String = UA, requestGeneration: Long? = null): String {
        val origin = if (url.contains("music.youtube.com")) "https://music.youtube.com" else "https://www.youtube.com"
        val request = Request.Builder().url(url).header("User-Agent", userAgent).header("Accept-Language", "en-US,en;q=0.9").apply {
            cookies(origin).takeIf { it.isNotBlank() }?.let { header("Cookie", it) }
        }.build()
        val call = client.newCall(request)
        if (requestGeneration != null) {
            if (requestGeneration != feedGeneration.get()) throw CancellationException("Superseded feed bootstrap")
            activeFeedCall.getAndSet(call)?.cancel()
        }
        return try {
            call.execute().use {
                if (!it.isSuccessful) error("YouTube returned HTTP ${it.code}")
                val raw = it.body?.string().orEmpty()
                if (requestGeneration != null && requestGeneration != feedGeneration.get()) {
                    throw CancellationException("Superseded feed bootstrap")
                }
                raw
            }
        } finally {
            if (requestGeneration != null) activeFeedCall.compareAndSet(call, null)
        }
    }

    private fun englishCountLabel(value: String, label: String, fallback: String): String {
        val count = value.trim().ifBlank { fallback }
            .replace(Regex("(?i)\\s*(mil)\\b"), "K")
            .replace(Regex("(?i)\\s*(mi|milh(?:ão|ões))\\b"), "M")
            .replace(Regex("(?i)\\s*(bi|bilh(?:ão|ões))\\b"), "B")
            .replace(',', '.')
            .replace(Regex("(?i)\\s*(?:de\\s+)?(?:likes?|curtidas?|comments?|comentários?|subscribers?|inscritos?)\\s*$"), "")
            .trim().ifBlank { fallback }
        return "$count ${if (count == "1") label.removeSuffix("s") else label}"
    }

    private fun englishRelativeTime(value: String): String {
        val trimmed = value.trim()
        if (trimmed.isBlank()) return ""
        val prefixStripped = trimmed.replace(Regex("(?i)^(?:streamed(?:\\s+live)?|premiered|uploaded|published)\\s+"), "").trim()
        val normalized = prefixStripped.lowercase()
            .removePrefix("há ").removeSuffix(" atrás").trim()
        val ptMatch = Regex("(\\d+)\\s+(segundo|segundos|minuto|minutos|hora|horas|dia|dias|semana|semanas|mês|meses|ano|anos)").matchEntire(normalized)
        if (ptMatch != null) {
            val amount = ptMatch.groupValues[1]
            val unit = when (ptMatch.groupValues[2]) {
                "segundo", "segundos" -> "second"
                "minuto", "minutos" -> "minute"
                "hora", "horas" -> "hour"
                "dia", "dias" -> "day"
                "semana", "semanas" -> "week"
                "mês", "meses" -> "month"
                else -> "year"
            }
            return "$amount $unit${if (amount == "1") "" else "s"} ago"
        }
        if (Regex("(?i)\\b\\d+\\s+(?:second|minute|hour|day|week|month|year)s?\\s+ago\\b").containsMatchIn(prefixStripped)) {
            return prefixStripped
        }
        // Convert absolute date (e.g. "2024-12-10" or "Dec 10, 2024") to relative time
        val parsedDate = runCatching {
            val iso = Regex("\\d{4}-\\d{2}-\\d{2}").find(prefixStripped)?.value
            if (iso != null) java.time.LocalDate.parse(iso)
            else listOf("MMM d, yyyy", "MMMM d, yyyy", "d MMM yyyy").firstNotNullOfOrNull { pattern ->
                runCatching {
                    java.time.LocalDate.parse(prefixStripped, java.time.format.DateTimeFormatter.ofPattern(pattern, java.util.Locale.US))
                }.getOrNull()
            }
        }.getOrNull()
        if (parsedDate != null) {
            val days = java.time.temporal.ChronoUnit.DAYS.between(parsedDate, java.time.LocalDate.now()).coerceAtLeast(0L)
            return when {
                days == 0L -> "today"
                days < 7L -> "$days day${if (days == 1L) "" else "s"} ago"
                days < 30L -> {
                    val weeks = (days / 7L).coerceAtLeast(1L)
                    "$weeks week${if (weeks == 1L) "" else "s"} ago"
                }
                days < 365L -> {
                    val months = (days / 30L).coerceAtLeast(1L)
                    "$months month${if (months == 1L) "" else "s"} ago"
                }
                else -> {
                    val years = (days / 365L).coerceAtLeast(1L)
                    "$years year${if (years == 1L) "" else "s"} ago"
                }
            }
        }
        return trimmed
    }

    private fun post(url: String, body: JSONObject, origin: String, requestGeneration: Long? = null, userAgent: String = UA): JSONObject {
        val request = Request.Builder().url(url).header("Content-Type", "application/json").apply {
            authenticatedHeaders(origin).forEach { (key, value) -> header(key, value) }
            header("User-Agent", userAgent)
            header("Accept-Language", "en-US,en;q=0.9")
            header("X-Youtube-Client-Name", if (origin.contains("music.")) "67" else "1")
            clientVersions[origin]?.let { header("X-Youtube-Client-Version", it) }
            visitorData[origin]?.let { header("X-Goog-Visitor-Id", it) }
        }.post(body.toString().toRequestBody(jsonType)).build()
        val call = client.newCall(request)
        if (requestGeneration != null) {
            if (requestGeneration != feedGeneration.get()) throw CancellationException("Superseded feed request")
            activeFeedCall.getAndSet(call)?.cancel()
        }
        val started = SystemClock.elapsedRealtime()
        return call.execute().use {
            val headersMs = SystemClock.elapsedRealtime() - started
            val raw = it.body?.string().orEmpty()
            val bodyMs = SystemClock.elapsedRealtime() - started
            if (!it.isSuccessful) {
                if (it.code in 500..599) {
                    synchronized(bootstrapCache) { bootstrapCache.clear() }
                    visitorData.remove(origin)
                    clientVersions.remove(origin)
                }
                AppLog.event("authenticated POST host=${request.url.host} HTTP ${it.code} body=${raw.take(400)}")
                error("YouTube returned HTTP ${it.code}")
            }
            val parsed = JSONObject(raw)
            if (requestGeneration != null) {
                AppLog.event("feed HTTP host=${request.url.host} headersMs=$headersMs bodyMs=$bodyMs bytes=${raw.length}")
                activeFeedCall.compareAndSet(call, null)
                if (requestGeneration != feedGeneration.get()) throw CancellationException("Superseded feed response")
            }
            parsed
        }
    }

    private fun postAuthenticatedClient(url: String, body: JSONObject, origin: String, clientId: String, version: String, userAgent: String): JSONObject {
        val request = Request.Builder().url(url).header("Content-Type", "application/json").apply {
            authenticatedHeaders(origin).forEach { (key, value) -> header(key, value) }
            header("User-Agent", userAgent)
            header("X-Youtube-Client-Name", clientId)
            header("X-Youtube-Client-Version", version)
            visitorData[origin]?.let { header("X-Goog-Visitor-Id", it) }
        }.post(body.toString().toRequestBody(jsonType)).build()
        return client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                AppLog.event("authenticated client=$clientId HTTP ${response.code} body=${raw.take(400)}")
                error("YouTube returned HTTP ${response.code}")
            }
            JSONObject(raw)
        }
    }

    private fun postPublic(url: String, body: JSONObject, clientName: String, version: String): JSONObject {
        val request = Request.Builder().url(url).header("User-Agent", UA).header("Content-Type", "application/json")
            .header("X-Youtube-Client-Name", clientName).header("X-Youtube-Client-Version", version)
            .post(body.toString().toRequestBody(jsonType)).build()
        return client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) { AppLog.event("player public HTTP ${response.code} body=${raw.take(400)}"); error("YouTube player returned HTTP ${response.code}") }
            JSONObject(raw)
        }
    }

    private fun postPublicCommunity(url: String, body: JSONObject, version: String, referer: String): JSONObject {
        val request = Request.Builder().url(url)
            .header("User-Agent", WEB_PLAYER_UA)
            .header("Content-Type", "application/json")
            .header("Accept-Language", "en-US,en;q=0.9")
            .header("Origin", "https://www.youtube.com")
            .header("Referer", referer)
            .header("X-Youtube-Client-Name", "1")
            .header("X-Youtube-Client-Version", version)
            .post(body.toString().toRequestBody(jsonType)).build()
        return client.newCall(request).execute().use { response ->
            val raw = response.body?.string().orEmpty()
            if (!response.isSuccessful) error("YouTube returned HTTP ${response.code}")
            JSONObject(raw)
        }
    }

    private fun getPublicHtml(url: String): String {
        val request = Request.Builder().url(url).header("User-Agent", WEB_PLAYER_UA)
            .header("Accept-Language", "en-US,en;q=0.9").build()
        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("YouTube returned HTTP ${response.code}")
            response.body?.string().orEmpty()
        }
    }

    fun cookies(url: String): String {
        val raw = CookieManager.getInstance().getCookie(url).orEmpty()
        if (raw.isBlank() || !raw.contains("PREF=")) return raw
        return raw.split(";").joinToString("; ") { part ->
            val trimmed = part.trim()
            if (trimmed.startsWith("PREF=")) {
                var pref = trimmed.removePrefix("PREF=")
                pref = if (Regex("(^|&)hl=[^&]*").containsMatchIn(pref)) {
                    pref.replace(Regex("(^|&)hl=[^&]*"), "$1hl=en")
                } else {
                    if (pref.isEmpty()) "hl=en" else "$pref&hl=en"
                }
                pref = if (Regex("(^|&)gl=[^&]*").containsMatchIn(pref)) {
                    pref.replace(Regex("(^|&)gl=[^&]*"), "$1gl=US")
                } else {
                    "$pref&gl=US"
                }
                "PREF=$pref"
            } else trimmed
        }
    }

    fun authorization(origin: String): String? {
        val all = cookies(origin).split(';').mapNotNull { p -> p.trim().split('=', limit = 2).takeIf { it.size == 2 }?.let { it[0] to it[1] } }.toMap()
        val time = System.currentTimeMillis() / 1000
        fun token(label: String, value: String): String {
            val digest = MessageDigest.getInstance("SHA-1").digest("$time $value $origin".toByteArray()).joinToString("") { "%02x".format(it) }
            return "$label ${time}_$digest"
        }
        val primary = all["SAPISID"] ?: all["__Secure-3PAPISID"]
        return listOfNotNull(
            primary?.let { token("SAPISIDHASH", it) },
            all["__Secure-1PAPISID"]?.let { token("SAPISID1PHASH", it) },
            all["__Secure-3PAPISID"]?.let { token("SAPISID3PHASH", it) }
        ).takeIf { it.isNotEmpty() }?.joinToString(" ")
    }

    private fun parseItems(root: Any): List<FeedItem> {
        val output = linkedMapOf<String, FeedItem>()
        walkFeedRenderers(root) { renderer ->
            val rendererType = renderer.optString("_materialytRendererType")
            val shelfKey = renderer.optString("_materialytShelfKey")
            if (rendererType == "backstagePostRenderer" || rendererType == "postRenderer") {
                val post = parseCommunityPosts(JSONObject().put(rendererType, renderer)).firstOrNull()
                    ?: return@walkFeedRenderers
                val authorName = text(renderer.opt("authorText"))
                    ?: findLinkedChannelName(renderer)
                    ?: ""
                val authorChannelId = findString(renderer.opt("authorEndpoint"), "browseId")
                    ?.takeIf { it.startsWith("UC") }.orEmpty()
                val authorChannelUrl = if (authorChannelId.isNotBlank()) "https://www.youtube.com/channel/$authorChannelId" else ""
                val key = "post_${post.id}"
                output.putIfAbsent(
                    key,
                    FeedItem(
                        id = key,
                        title = post.text,
                        subtitle = authorName,
                        thumbnail = post.image,
                        thumbnailWidth = 16,
                        thumbnailHeight = 9,
                        channelThumbnail = post.avatar,
                        url = "https://www.youtube.com/post/${post.id}",
                        channelUrl = authorChannelUrl,
                        published = post.published,
                        communityPost = post,
                    ),
                )
                return@walkFeedRenderers
            }
            if (rendererType == "verticalProductCardRenderer") {
                val productTitle = renderer.optString("title").ifBlank { text(renderer.opt("title")).orEmpty() }
                if (productTitle.isBlank()) return@walkFeedRenderers
                val price = renderer.optString("price").ifBlank { text(renderer.opt("price")).orEmpty() }
                val merchant = renderer.optString("fromMerchantText").ifBlank { renderer.optString("merchantName") }
                val productUrl = findString(renderer.opt("navigationEndpoint"), "url")
                    ?: findString(renderer, "url")
                    ?: ""
                val thumbs = renderer.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
                val productThumb = thumbs?.let { arr ->
                    (0 until arr.length()).mapNotNull(arr::optJSONObject)
                        .maxByOrNull { it.optLong("width", 1L) * it.optLong("height", 1L) }
                        ?.optString("url").orEmpty()
                }.orEmpty()
                val key = "store_${productTitle.hashCode()}_${productUrl.hashCode()}"
                output.putIfAbsent(
                    key,
                    FeedItem(
                        id = key,
                        title = productTitle,
                        subtitle = merchant,
                        thumbnail = productThumb,
                        thumbnailWidth = 1,
                        thumbnailHeight = 1,
                        channelThumbnail = "",
                        url = productUrl,
                        statusLabel = price,
                    ),
                )
                return@walkFeedRenderers
            }
            val officialCard = rendererType == "officialCardViewModel"
            val lockupPlaylistId = if (rendererType == "lockupViewModel") {
                renderer.optString("contentId").removePrefix("VL").takeIf { contentId ->
                    contentId.isNotBlank() && contentId.length != 11 && (
                        renderer.optString("contentType").contains("PLAYLIST", true) ||
                            renderer.optString("contentType").contains("PODCAST", true) ||
                            contentId.startsWith("PL") ||
                            findString(renderer, "browseId")?.startsWith("VL") == true ||
                            findString(renderer, "playlistId") != null ||
                            findString(renderer, "listId") != null
                    )
                }
            } else null
            val lockupChannelId = if (rendererType == "lockupViewModel") {
                val contentId = renderer.optString("contentId")
                val contentType = renderer.optString("contentType")
                val browseId = findString(renderer, "browseId").orEmpty()
                when {
                    contentType.contains("VIDEO", true) || contentType.contains("SHORT", true) -> null
                    contentId.startsWith("UC") && contentId.length >= 20 -> contentId
                    browseId.startsWith("UC") && contentType.contains("CHANNEL", true) -> browseId
                    else -> null
                }
            } else null
            val musicNavBrowseEndpoint = renderer.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")
                ?: renderer.optJSONObject("title")?.optJSONArray("runs")?.optJSONObject(0)?.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")
            val musicPageType = musicNavBrowseEndpoint?.optJSONObject("browseEndpointContextSupportedConfigs")
                ?.optJSONObject("browseEndpointContextMusicConfig")?.optString("pageType").orEmpty()
            val musicNavBrowseId = musicNavBrowseEndpoint?.optString("browseId").orEmpty()
            val isMusicPlaylistOrAlbum = rendererType.startsWith("music") &&
                (musicPageType in setOf("MUSIC_PAGE_TYPE_PLAYLIST", "MUSIC_PAGE_TYPE_ALBUM") ||
                 musicNavBrowseId.startsWith("VL") || musicNavBrowseId.startsWith("PL") || musicNavBrowseId.startsWith("MPRE") ||
                 musicNavBrowseId in setOf("LM", "SS", "SE"))
            val musicPlaylistId = if (isMusicPlaylistOrAlbum) {
                musicNavBrowseId.takeIf(String::isNotBlank)
                    ?: findString(renderer, "browseId")?.takeIf { it.startsWith("VL") || it.startsWith("PL") || it.startsWith("MPRE") || it in setOf("LM", "SS", "SE") }
                    ?: renderer.optJSONObject("navigationEndpoint")?.optJSONObject("watchPlaylistEndpoint")?.optString("playlistId")
            } else if (rendererType.startsWith("music")) {
                findString(renderer, "browseId")?.takeIf { it.startsWith("VL") }
            } else null
            val isRadio = rendererType in setOf("radioRenderer", "compactRadioRenderer", "gridRadioRenderer")
            val playlistRenderer = rendererType in setOf("playlistRenderer", "gridPlaylistRenderer", "gridShowRenderer") || isRadio || lockupPlaylistId != null || musicPlaylistId != null
            val isMusicArtistOrChannel = rendererType.startsWith("music") && musicNavBrowseId.startsWith("UC") &&
                (musicPageType in setOf("MUSIC_PAGE_TYPE_ARTIST", "MUSIC_PAGE_TYPE_USER_CHANNEL") ||
                 rendererType == "musicCardShelfRenderer" ||
                 (renderer.optString("videoId").isBlank() && !playlistRenderer))
            val hasDirectVideoId = renderer.optString("videoId").length == 11 ||
                (rendererType == "lockupViewModel" && renderer.optString("contentId").length == 11 &&
                    !renderer.optString("contentType").contains("CHANNEL", true) &&
                    !renderer.optString("contentType").contains("PLAYLIST", true))
            val channelRenderer = !hasDirectVideoId && (rendererType.contains("channel", true) || isMusicArtistOrChannel || lockupChannelId != null || officialCard)
            val lockupVideoId = if (rendererType == "lockupViewModel" && lockupPlaylistId == null) {
                renderer.optString("contentId").takeIf { it.length == 11 }
            } else null
            val videoId = if (playlistRenderer || channelRenderer) "" else renderer.optString("videoId")
                .ifBlank { lockupVideoId.orEmpty() }
                .ifBlank { findString(renderer, "videoId").orEmpty() }
            val channelId = if (channelRenderer) {
                lockupChannelId.orEmpty()
                    .ifBlank { musicNavBrowseId.takeIf { it.startsWith("UC") }.orEmpty() }
                    .ifBlank { renderer.optString("channelId") }
                    .ifBlank { findString(renderer, "browseId")?.takeIf { it.startsWith("UC") }.orEmpty() }
            } else ""
            val musicArtistBrowseId = if (rendererType.startsWith("music") || renderer.has("flexColumns")) findMusicArtistBrowseId(renderer) else null
            val authorChannelId = if (!channelRenderer) {
                musicArtistBrowseId
                    ?: findString(renderer, "browseId")?.takeIf { it.startsWith("UC") }.orEmpty()
            } else ""
            val playlistId = if (playlistRenderer) renderer.optString("playlistId")
                .ifBlank { renderer.optJSONObject("navigationEndpoint")?.optJSONObject("watchEndpoint")?.optString("playlistId").orEmpty() }
                .ifBlank { findString(renderer, "playlistId").orEmpty() }
                .ifBlank { lockupPlaylistId.orEmpty() }
                .ifBlank { musicPlaylistId.orEmpty() }
                .ifBlank { findString(renderer, "browseId")?.takeIf { it.startsWith("VL") || it.startsWith("PL") || it.startsWith("MPRE") }?.removePrefix("VL").orEmpty() } else ""
            val isChannel = channelRenderer && channelId.startsWith("UC")
            val isPlaylist = playlistRenderer && playlistId.isNotBlank()
            val id = when { isChannel -> channelId; isPlaylist -> playlistId.removePrefix("VL"); else -> videoId }
            if (!isChannel && !isPlaylist && id.length != 11) return@walkFeedRenderers
            val rendererLooksShort = rendererType == "reelItemRenderer" || rendererType == "shortsLockupViewModel" ||
                renderer.optString("contentType") == "LOCKUP_CONTENT_TYPE_SHORT" ||
                findObject(renderer, "reelWatchEndpoint") != null ||
                findStringNearKey(renderer, "url", "/shorts/") != null
            val columns = flexColumnTexts(renderer)
            val officialCardTitle = if (officialCard) {
                findObject(renderer, "dynamicTextViewModel")?.optJSONObject("dynamicTextViewModel")
                    ?.opt("text")?.let(::text)
            } else null
            val shortOverlayTitle = if (rendererType == "shortsLockupViewModel") {
                text(renderer.optJSONObject("overlayMetadata")?.optJSONObject("primaryText"))
                    ?: deepText(renderer.opt("overlayMetadata"), "primaryText")
            } else null
            val rawTitle = sequenceOf(
                officialCardTitle,
                shortOverlayTitle,
                text(renderer.opt("title")),
                text(renderer.opt("headline")),
                columns.firstOrNull(),
                deepText(renderer, "primaryText"),
                deepText(renderer, "title"),
                deepText(renderer, "headline"),
                deepText(renderer, "accessibilityText")?.let { acc ->
                    if (rendererLooksShort) acc.replace(Regex(",\\s*[\\d.,]+\\s*(?:K|M|B|mil|mi)?\\s*(?:views|visualizações).*$", RegexOption.IGNORE_CASE), "").trim()
                    else acc
                },
            ).filterNotNull().firstOrNull { it.isNotBlank() && !isRendererActionLabel(it) }
                ?: if (rendererLooksShort) "Short" else return@walkFeedRenderers
            // Autoplay containers can expose their UI heading ("Up Next") as `title`
            // while keeping the actual video's title in `videoTitle`. Never let that
            // heading poison the metadata cache of the video that is about to open.
            val title = if (rawTitle.trim().equals("Up Next", ignoreCase = true)) {
                sequenceOf(
                    text(renderer.opt("videoTitle")),
                    deepText(renderer, "videoTitle"),
                    text(renderer.opt("headline")),
                    deepText(renderer, "headline"),
                    columns.firstOrNull(),
                ).filterNotNull().firstOrNull {
                    it.isNotBlank() && !it.trim().equals("Up Next", ignoreCase = true)
                } ?: rawTitle
            } else rawTitle
            val channelSubtitle = if (officialCard) {
                findObject(renderer, "contentMetadataViewModel")?.optJSONObject("contentMetadataViewModel")
                    ?.optJSONArray("metadataRows")?.let { rows ->
                        (0 until rows.length()).flatMap { rowIndex ->
                            rows.optJSONObject(rowIndex)?.optJSONArray("metadataParts")?.let { parts ->
                                (0 until parts.length()).mapNotNull { partIndex ->
                                    parts.optJSONObject(partIndex)?.opt("text")?.let(::text)
                                }
                            }.orEmpty()
                        }.joinToString(" • ").takeIf(String::isNotBlank)
                    }
            } else if (isChannel) {
                val subs = text(renderer.opt("subscriberCountText"))
                val vids = text(renderer.opt("videoCountText"))
                listOfNotNull(subs, vids).joinToString(" • ").ifBlank { null }
            } else null
            val musicRenderer = rendererType.startsWith("music") || renderer.has("flexColumns")
            val musicArtist = if (musicRenderer) findMusicArtist(renderer, title) else null
            // A byline may render as "@handle • 1.2M subscribers" when all runs are joined.
            // The run carrying the UC browse endpoint is the actual channel name.
            val linkedChannelName = findLinkedChannelName(renderer)
            val shortByline = text(renderer.opt("shortBylineText"))
            val ownerText = text(renderer.opt("ownerText"))
            val longByline = text(renderer.opt("longBylineText"))
            val rendererSubtitle = text(renderer.opt("subtitle"))
            val fullMusicArtist = if (musicRenderer) {
                (listOf(musicArtist, linkedChannelName, shortByline, ownerText, longByline, rendererSubtitle) + columns.drop(1))
                    .asSequence()
                    .mapNotNull { normalizedMusicArtist(it, title) }
                    .firstOrNull()
            } else null
            val rawSubtitle = channelSubtitle ?: fullMusicArtist ?: linkedChannelName ?: shortByline ?: ownerText ?: longByline ?: rendererSubtitle
                ?: columns.drop(1).firstOrNull()
                ?: deepText(renderer, "shortBylineText") ?: deepText(renderer, "ownerText") ?: deepText(renderer, "longBylineText") ?: deepText(renderer, "subtitle")
                ?: inferChannelName(renderer, title)?.takeIf { '<' !in it && '>' !in it } ?: ""
            var subtitle = (if (musicRenderer) {
                normalizedMusicArtist(rawSubtitle, title).orEmpty().ifBlank { rawSubtitle }
            } else rawSubtitle).replace(Regex("(\\d+),(\\d+)"), "$1.$2")
            if (!isChannel && !isPlaylist && isChannelMetadataLabel(subtitle) && authorChannelId.isNotBlank()) {
                subtitle = resolveChannelName(authorChannelId, id).orEmpty().ifBlank { subtitle }
            }
            // walkFeedRenderers already rejects ad subtrees before yielding a renderer. Repeating
            // the recursive ad scan here doubled the work for every history entry.
            if (isAdString(title) || isAdString(subtitle)) return@walkFeedRenderers
            val officialCardThumbnails = if (officialCard) {
                renderer.optJSONObject("header")?.optJSONObject("pageHeaderViewModel")
                    ?.optJSONObject("image")?.optJSONObject("contentPreviewImageViewModel")
                    ?.optJSONObject("image")?.optJSONArray("sources")
            } else null
            val lockupThumbnails = if (rendererType == "lockupViewModel") {
                renderer.optJSONObject("contentImage")?.optJSONObject("thumbnailViewModel")
                    ?.optJSONObject("image")?.optJSONArray("sources")
                    ?: renderer.optJSONObject("contentImage")?.optJSONObject("collectionThumbnailViewModel")
                        ?.optJSONObject("primaryThumbnail")?.let { primaryThumb ->
                            primaryThumb.optJSONObject("thumbnailViewModel")?.optJSONObject("image")?.optJSONArray("sources")
                                ?: primaryThumb.optJSONObject("image")?.optJSONArray("sources")
                        }
            } else null
            val thumbnails = officialCardThumbnails
                ?: lockupThumbnails
                ?: renderer.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
                ?: renderer.optJSONArray("thumbnails")?.optJSONObject(0)?.optJSONArray("thumbnails")
                ?: renderer.optJSONObject("thumbnailRenderer")?.optJSONObject("showCustomThumbnailRenderer")?.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
                ?: renderer.optJSONObject("thumbnailRenderer")?.optJSONObject("musicThumbnailRenderer")?.optJSONObject("thumbnail")?.optJSONArray("thumbnails")
            val selectedThumb = thumbnails?.let { candidates ->
                (0 until candidates.length()).mapNotNull(candidates::optJSONObject).maxByOrNull { candidate ->
                    candidate.optLong("width").coerceAtLeast(1L) * candidate.optLong("height").coerceAtLeast(1L)
                }
            }
            val providedThumbnail = selectedThumb?.optString("url").orEmpty()
                .ifBlank { if (officialCard) "" else findThumbnail(renderer).orEmpty() }
                .let { if (it.startsWith("//")) "https:$it" else it }
            val isMusicItem = renderer.has("flexColumns") || renderer.has("thumbnailRenderer") || renderer.has("subtitle")
            val thumbWidth = if (isMusicItem || isChannel) selectedThumb?.optInt("width")?.takeIf { it > 0 } ?: 1 else 16
            val thumbHeight = if (isMusicItem || isChannel) selectedThumb?.optInt("height")?.takeIf { it > 0 } ?: 1 else 9
            val rawThumbnail = providedThumbnail.ifBlank { "https://i.ytimg.com/vi/$id/hqdefault.jpg" }
            val thumbnail = if (isMusicItem || isPlaylist || isChannel) {
                (if (isPlaylist) highResolutionPlaylistArtwork(rawThumbnail)
                else highResolutionArtworkUrl(rawThumbnail, thumbWidth, thumbHeight))
                    .replace(Regex("/(?:default|mqdefault|sddefault)\\.(?:jpg|webp)(?=\\?|$)"), "/hqdefault.jpg")
            } else rawThumbnail
            val channelThumbnail = if (officialCard) thumbnail else {
                findChannelThumbnail(renderer)?.let { highResolutionArtworkUrl(it, 1, 1) }
                    .orEmpty().ifBlank { if (isChannel) thumbnail else "" }
            }
            val channelVerified = hasVerifiedBadge(renderer) ||
                (officialCard && findStringNearKey(renderer, "imageName", "AUDIO_BADGE") != null)
            val isShort = rendererLooksShort
            val thumbSeedVideoId = Regex("/vi(?:_webp)?/([a-zA-Z0-9_-]{11})/").find(providedThumbnail)?.groupValues?.get(1)
                ?.takeIf { candidateId -> candidateId != id && candidateId != playlistId && !candidateId.startsWith("RD") }
            val playlistSeedVideoId = if (playlistRenderer) {
                renderer.optString("videoId")
                    .ifBlank { renderer.optJSONObject("navigationEndpoint")?.optJSONObject("watchEndpoint")?.optString("videoId").orEmpty() }
                    .ifBlank {
                        val tap = renderer.optJSONObject("rendererContext")?.optJSONObject("commandContext")?.optJSONObject("onTap")?.optJSONObject("innertubeCommand")
                        tap?.optJSONObject("watchEndpoint")?.optString("videoId").orEmpty()
                    }
                    .ifBlank { findString(renderer, "videoId").orEmpty() }
                    .takeIf { it.length == 11 && !it.startsWith("RD") }
                    ?: thumbSeedVideoId
                    ?: if (id.startsWith("RDAMVM") && id.length >= 17) id.removePrefix("RDAMVM").take(11)
                    else if (id.startsWith("RD") && id.length == 13) id.removePrefix("RD")
                    else null
            } else null
            val url = when {
                isChannel -> "https://www.youtube.com/channel/$id"
                isPlaylist -> if (!playlistSeedVideoId.isNullOrBlank()) "https://www.youtube.com/watch?v=$playlistSeedVideoId&list=$id" else "https://www.youtube.com/playlist?list=$id"
                isShort -> "https://www.youtube.com/shorts/$id"
                else -> "https://www.youtube.com/watch?v=$id"
            }
            val resume = scanResumeMetadata(renderer)
            val exactResumeMs = resume.resumePlaybackPositionMs?.toLong()
                ?: resume.startTimeSeconds?.times(1_000.0)?.toLong()
            val resumePercent = (resume.percentDurationWatched ?: resume.startPercent ?: 0.0).coerceIn(0.0, 100.0)
            val durationText = text(renderer.opt("lengthText"))
                ?: resume.durationText
                ?: synchronized(videoDetailsCache) { videoDetailsCache[id]?.durationSeconds?.takeIf { it > 0L }?.let { "${it / 60}:${"%02d".format(it % 60)}" } }
            val durationMs = parseDurationMs(durationText.orEmpty())
                .takeIf { it > 0L }
                ?: synchronized(videoDetailsCache) { videoDetailsCache[id]?.durationSeconds?.times(1_000L) }
                ?: 0L
            val rawResumePositionMs = exactResumeMs?.takeIf { it > 0L }
                ?: if (resumePercent > 0.0 && durationMs > 0L) (durationMs * resumePercent / 100.0).toLong() else 0L
            val resumePositionMs = if (
                resumePercent >= 99.5 ||
                (durationMs > 0L && rawResumePositionMs >= durationMs - 1_500L)
            ) 0L else rawResumePositionMs
            val musicVideoType = findString(renderer, "musicVideoType").orEmpty()
            val resolvedChannelUrl = when {
                isChannel -> "https://music.youtube.com/channel/$id"
                !musicArtistBrowseId.isNullOrBlank() -> "https://music.youtube.com/channel/$musicArtistBrowseId"
                authorChannelId.startsWith("UC") -> "https://www.youtube.com/channel/$authorChannelId"
                else -> ""
            }
            val upcomingEventData = renderer.optJSONObject("upcomingEventData")
            val isUpcomingRenderer = upcomingEventData != null ||
                renderer.optJSONArray("thumbnailOverlays")?.let { overlays ->
                    (0 until overlays.length()).any {
                        val overlay = overlays.optJSONObject(it)
                        val timeStatus = overlay?.optJSONObject("thumbnailOverlayTimeStatusRenderer")
                        timeStatus?.optString("style")?.equals("UPCOMING", ignoreCase = true) == true ||
                            timeStatus?.optJSONObject("text")?.let(::text)?.contains("Upcoming", ignoreCase = true) == true ||
                            timeStatus?.optJSONObject("text")?.let(::text)?.contains("Premiere", ignoreCase = true) == true
                    }
                } == true ||
                renderer.optJSONObject("contentImage")?.optJSONObject("thumbnailViewModel")?.optJSONArray("overlays")?.let { overlays ->
                    (0 until overlays.length()).any { oIdx ->
                        overlays.optJSONObject(oIdx)?.optJSONObject("thumbnailBottomOverlayViewModel")
                            ?.optJSONArray("badges")?.let { badges ->
                                (0 until badges.length()).any { bIdx ->
                                    val badge = badges.optJSONObject(bIdx)?.optJSONObject("thumbnailBadgeViewModel")
                                    val badgeText = badge?.optString("text").orEmpty()
                                    badgeText.equals("Upcoming", ignoreCase = true) || badgeText.contains("Premiere", ignoreCase = true)
                                }
                            } == true
                    }
                } == true
            val metadataRowText = renderer.optJSONObject("metadata")?.optJSONObject("lockupMetadataViewModel")
                ?.optJSONObject("metadata")?.optJSONObject("contentMetadataViewModel")
                ?.optJSONArray("metadataRows")?.let { rows ->
                    (0 until rows.length()).asSequence().mapNotNull { rIdx ->
                        rows.optJSONObject(rIdx)?.optJSONArray("metadataParts")?.let { parts ->
                            (0 until parts.length()).asSequence().mapNotNull { pIdx ->
                                val partText = text(parts.optJSONObject(pIdx)?.optJSONObject("text"))
                                partText?.takeIf { it.contains("Premiere", ignoreCase = true) || it.contains("Scheduled", ignoreCase = true) }
                            }.firstOrNull()
                        }
                    }.firstOrNull()
                }
            val upcomingEventText = text(upcomingEventData?.opt("upcomingEventText"))
                ?: deepText(upcomingEventData, "text")
                ?: metadataRowText.orEmpty()
            val isUpcoming = isUpcomingRenderer || metadataRowText != null ||
                synchronized(videoDetailsCache) { videoDetailsCache[id]?.isUpcoming == true }
            val lockupPublishedText = renderer.optJSONObject("metadata")?.optJSONObject("lockupMetadataViewModel")
                ?.optJSONObject("metadata")?.optJSONObject("contentMetadataViewModel")
                ?.optJSONArray("metadataRows")?.let { rows ->
                    (0 until rows.length()).asSequence().mapNotNull { rIdx ->
                        rows.optJSONObject(rIdx)?.optJSONArray("metadataParts")?.let { parts ->
                            (0 until parts.length()).asSequence().mapNotNull { pIdx ->
                                val part = parts.optJSONObject(pIdx) ?: return@mapNotNull null
                                val a11y = part.optString("accessibilityLabel").trim()
                                val partText = text(part.optJSONObject("text")).orEmpty().trim()
                                when {
                                    a11y.contains("ago", ignoreCase = true) ||
                                        a11y.contains("streamed", ignoreCase = true) ||
                                        a11y.contains("premiered", ignoreCase = true) -> a11y
                                    partText.contains("ago", ignoreCase = true) ||
                                        partText.contains("streamed", ignoreCase = true) ||
                                        partText.contains("premiered", ignoreCase = true) -> partText
                                    else -> null
                                }
                            }.firstOrNull()
                        }
                    }.firstOrNull()
                }
            val lockupViewCountText = renderer.optJSONObject("metadata")?.optJSONObject("lockupMetadataViewModel")
                ?.optJSONObject("metadata")?.optJSONObject("contentMetadataViewModel")
                ?.optJSONArray("metadataRows")?.let { rows ->
                    (0 until rows.length()).asSequence().mapNotNull { rIdx ->
                        rows.optJSONObject(rIdx)?.optJSONArray("metadataParts")?.let { parts ->
                            (0 until parts.length()).asSequence().mapNotNull { pIdx ->
                                val part = parts.optJSONObject(pIdx) ?: return@mapNotNull null
                                val partText = text(part.optJSONObject("text")).orEmpty().trim()
                                val a11y = part.optString("accessibilityLabel").trim()
                                val iconName = part.optJSONObject("leadingIcon")?.optString("name").orEmpty()
                                val hasViewWord = partText.contains("view", true) || partText.contains("watching", true) ||
                                    partText.contains("visualizaç", true) || partText.contains("assistindo", true)
                                val a11yView = a11y.contains("view", true) || a11y.contains("watching", true) ||
                                    a11y.contains("visualizaç", true) || a11y.contains("assistindo", true)
                                when {
                                    hasViewWord -> partText
                                    a11yView || iconName == "PLAY_ARROW_OUTLINED" ->
                                        if (partText.isNotBlank()) "$partText views" else a11y.takeIf(String::isNotBlank)
                                    else -> null
                                }
                            }.firstOrNull()
                        }
                    }.firstOrNull()
                }
            val rawViewCountText = (text(renderer.opt("shortViewCountText"))
                ?: text(renderer.opt("viewCountText"))
                ?: lockupViewCountText
                ?: deepText(renderer, "shortViewCountText")
                ?: deepText(renderer, "viewCountText")).orEmpty().trim()
            val viewCountText = rawViewCountText
                .replace(Regex("(?i)\\bvisualiza[cç][oõ]es\\b"), "views")
                .replace(Regex("(?i)\\bvisualiza[cç][aã]o\\b"), "view")
                .replace(Regex("(?i)\\bassistindo(?:\\s+agora)?\\b"), "watching")
                .trim()
            val rawPublished = (text(renderer.opt("publishedTimeText"))
                ?: deepText(renderer, "publishedTimeText")
                ?: lockupPublishedText).orEmpty().trim()
            val published = englishRelativeTime(rawPublished)
            val menuItems = renderer.optJSONObject("menu")?.optJSONObject("menuRenderer")?.optJSONArray("items")
            var notInterestedToken: String? = null
            var dontRecommendToken: String? = null
            var hideToken: String? = null
            var libraryFeedbackToken: String? = null
            var isInLibrary = false
            var isLikedMusic = false
            var musicAlbumBrowseId: String? = null
            var itemMusicArtistBrowseId: String? = null
            var itemReport: Pair<String, String>? = null
            if (menuItems != null) {
                for (mIdx in 0 until menuItems.length()) {
                    val menuEntry = menuItems.optJSONObject(mIdx) ?: continue
                    val svc = menuEntry.optJSONObject("menuServiceItemRenderer")
                    val nav = menuEntry.optJSONObject("menuNavigationItemRenderer")
                    val toggle = menuEntry.optJSONObject("toggleMenuServiceItemRenderer")
                    if (toggle != null) {
                        val isToggled = toggle.optBoolean("isToggled", false)
                        val icon = (if (isToggled) toggle.optJSONObject("toggledIcon") else toggle.optJSONObject("defaultIcon"))
                            ?.optString("iconType").orEmpty()
                        val ep = if (isToggled) toggle.optJSONObject("toggledServiceEndpoint") else toggle.optJSONObject("defaultServiceEndpoint")
                        if (icon == "BOOKMARK_BORDER" || icon == "BOOKMARK") {
                            isInLibrary = isToggled || icon == "BOOKMARK"
                            libraryFeedbackToken = ep?.optJSONObject("feedbackEndpoint")?.optString("feedbackToken")?.takeIf(String::isNotBlank)
                        } else if (icon == "FAVORITE" || icon == "UNFAVORITE") {
                            isLikedMusic = isToggled || icon == "UNFAVORITE"
                        }
                    }
                    if (nav != null) {
                        val be = nav.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")
                        val bid = be?.optString("browseId").orEmpty()
                        val pageType = be?.optJSONObject("browseEndpointContextSupportedConfigs")
                            ?.optJSONObject("browseEndpointContextMusicConfig")?.optString("pageType").orEmpty()
                        if (pageType == "MUSIC_PAGE_TYPE_ALBUM" && bid.isNotBlank() && musicAlbumBrowseId == null) {
                            musicAlbumBrowseId = bid
                        } else if (pageType == "MUSIC_PAGE_TYPE_ARTIST" && bid.isNotBlank() && itemMusicArtistBrowseId == null) {
                            itemMusicArtistBrowseId = bid
                        }
                    }
                    val entryText = (text(svc?.opt("text")) ?: text(nav?.opt("text"))).orEmpty()
                    val icon = (svc?.optJSONObject("icon") ?: nav?.optJSONObject("icon"))?.optString("iconType").orEmpty()
                    val fbToken = svc?.optJSONObject("serviceEndpoint")?.optJSONObject("feedbackEndpoint")?.optString("feedbackToken")?.takeIf(String::isNotBlank)
                        ?: findString(svc ?: nav, "feedbackToken")?.takeIf(String::isNotBlank)
                    if (fbToken != null) {
                        when {
                            icon == "NOT_INTERESTED" || entryText.contains("Not interested", true) || entryText.contains("Não tenho interesse", true) ->
                                if (notInterestedToken == null) notInterestedToken = fbToken
                            icon == "REMOVE" || icon == "DO_NOT_DISTURB_ON" || icon == "BLOCK" || entryText.contains("Don't recommend", true) || entryText.contains("Não recomendar", true) || entryText.contains("Hide artist", true) || entryText.contains("Ocultar recomendações", true) ->
                                if (dontRecommendToken == null) dontRecommendToken = fbToken
                            icon == "VISIBILITY_OFF" || entryText.contains("Hide", true) || entryText.contains("Ocultar", true) ->
                                if (hideToken == null) hideToken = fbToken
                        }
                    }
                    if (itemReport == null) itemReport = extractReportAction(menuEntry)
                }
            }
            if (itemReport == null) itemReport = extractReportAction(renderer.opt("menu") ?: renderer)
            val isUnavailable = renderer.optBoolean("isPlayable", true) == false ||
                title.equals("[Private video]", ignoreCase = true) ||
                title.equals("[Deleted video]", ignoreCase = true) ||
                title.equals("[Unavailable video]", ignoreCase = true) ||
                title.equals("Private video", ignoreCase = true) ||
                title.equals("Deleted video", ignoreCase = true)
            fun hasMembersOnlyBadge(node: Any?): Boolean = when (node) {
                is JSONObject -> {
                    val style = node.optString("style")
                    val badgeStyle = node.optString("badgeStyle")
                    val label = node.optString("label")
                    val badgeText = node.optString("badgeText")
                    val textContent = node.optJSONObject("text")?.optString("content").orEmpty()
                    if (style == "BADGE_STYLE_TYPE_MEMBERS_ONLY" ||
                        badgeStyle == "BADGE_STYLE_TYPE_MEMBERS_ONLY" ||
                        label.contains("Members only", true) || label.contains("Members-only", true) ||
                        badgeText.contains("Members only", true) || badgeText.contains("Members-only", true) ||
                        textContent.contains("Members only", true) || textContent.contains("Members-only", true)
                    ) true
                    else {
                        val keys = node.keys()
                        var found = false
                        while (keys.hasNext() && !found) {
                            val k = keys.next()
                            if (k != "menu" && k != "navigationEndpoint" && k != "onTap") {
                                found = hasMembersOnlyBadge(node.opt(k))
                            }
                        }
                        found
                    }
                }
                is JSONArray -> {
                    var found = false
                    for (i in 0 until node.length()) {
                        if (hasMembersOnlyBadge(node.opt(i))) { found = true; break }
                    }
                    found
                }
                else -> false
            }
            val isMembersOnly = hasMembersOnlyBadge(renderer)
            val statusLabel = when {
                title.contains("Private video", true) -> "Private"
                title.contains("Deleted video", true) -> "Deleted"
                isUnavailable -> "Unavailable"
                isMembersOnly -> "Members-only"
                else -> ""
            }
            val item = FeedItem(id, title, subtitle, thumbnail, thumbWidth, thumbHeight, channelThumbnail, url, isPlaylist, isChannel,
                channelUrl = resolvedChannelUrl,
                resumePositionMs = resumePositionMs,
                short = isShort,
                musicVideo = musicVideoType.isNotBlank() && musicVideoType != "MUSIC_VIDEO_TYPE_ATV",
                upcoming = isUpcoming,
                feedbackToken = findString(renderer, "feedbackToken").orEmpty(),
                upcomingText = upcomingEventText,
                channelVerified = channelVerified,
                shelfKey = shelfKey,
                published = published,
                viewCountText = viewCountText,
                unavailable = isUnavailable,
                statusLabel = statusLabel,
                notInterestedToken = notInterestedToken,
                dontRecommendToken = dontRecommendToken,
                hideToken = hideToken,
                reportParams = itemReport?.first,
                reportFlowType = itemReport?.second.orEmpty(),
                libraryFeedbackToken = libraryFeedbackToken,
                isInLibrary = isInLibrary,
                isLikedMusic = isLikedMusic,
                musicAlbumBrowseId = musicAlbumBrowseId,
                musicArtistBrowseId = itemMusicArtistBrowseId ?: musicArtistBrowseId,
                isMusicItem = musicRenderer || isMusicItem)
            if (!isPlaylist && !isChannel) synchronized(videoDetailsCache) {
                val current = videoDetailsCache[id] ?: VideoDetails(title, subtitle)
                videoDetailsCache[id] = current.copy(
                    title = title.ifBlank { current.title },
                    author = subtitle.ifBlank { current.author },
                    authorUrl = resolvedChannelUrl.ifBlank { current.authorUrl },
                    authorAvatar = channelThumbnail.ifBlank { current.authorAvatar },
                    authorVerified = channelVerified || current.authorVerified,
                    isUpcoming = if (isUpcoming) true else current.isUpcoming,
                )
            }
            val existing = output[id]
            if (existing == null) output[id] = item
            else if (resumePositionMs > existing.resumePositionMs) output[id] = existing.copy(resumePositionMs = resumePositionMs)
        }
        return output.values.toList()
    }

    private fun parseDurationMs(value: String): Long {
        val parts = value.trim().split(':').mapNotNull(String::toLongOrNull)
        if (parts.isEmpty() || parts.size > 3) return 0L
        return parts.fold(0L) { total, part -> total * 60L + part } * 1_000L
    }

    private data class ResumeMetadata(
        var resumePlaybackPositionMs: Double? = null,
        var startTimeSeconds: Double? = null,
        var percentDurationWatched: Double? = null,
        var startPercent: Double? = null,
        var durationText: String? = null,
    )

    /** Collect all history-progress fields in one tree pass instead of recursively rescanning it. */
    private fun scanResumeMetadata(root: Any?): ResumeMetadata {
        val result = ResumeMetadata()
        fun number(value: Any?): Double? = when (value) {
            is Number -> value.toDouble()
            is String -> value.toDoubleOrNull()
            else -> null
        }
        fun walk(value: Any?) {
            when (value) {
                is JSONObject -> value.keys().forEach { key ->
                    val child = value.opt(key)
                    when (key) {
                        "resumePlaybackPositionMs" -> if (result.resumePlaybackPositionMs == null) result.resumePlaybackPositionMs = number(child)
                        "startTimeSeconds" -> if (result.startTimeSeconds == null) result.startTimeSeconds = number(child)
                        "percentDurationWatched" -> if (result.percentDurationWatched == null) result.percentDurationWatched = number(child)
                        "startPercent" -> if (result.startPercent == null) result.startPercent = number(child)
                        "lengthText" -> if (result.durationText == null) result.durationText = text(child)
                        "thumbnailOverlayTimeStatusRenderer" -> if (result.durationText == null) result.durationText = text(child)
                        "thumbnailBadgeViewModel" -> if (result.durationText == null && child is JSONObject) {
                            val badge = child.optString("text").ifBlank { child.optString("badgeText") }.ifBlank { text(child).orEmpty() }.trim()
                            if (badge.matches(Regex("\\d{1,3}:\\d{2}(:\\d{2})?"))) {
                                result.durationText = badge
                            }
                        }
                    }
                    walk(child)
                }
                is JSONArray -> for (index in 0 until value.length()) walk(value.opt(index))
            }
        }
        walk(root)
        return result
    }

    private fun findNumber(value: Any?, key: String): Double? = when (value) {
        is JSONObject -> {
            value.opt(key).let { direct ->
                when (direct) {
                    is Number -> direct.toDouble()
                    is String -> direct.toDoubleOrNull()
                    else -> null
                }
            } ?: value.keys().asSequence().mapNotNull { findNumber(value.opt(it), key) }.firstOrNull()
        }
        is JSONArray -> (0 until value.length()).asSequence().mapNotNull { findNumber(value.opt(it), key) }.firstOrNull()
        else -> null
    }

    private fun findDurationText(value: Any?): String? = when (value) {
        is String -> value.trim().takeIf { it.matches(Regex("\\d{1,3}:\\d{2}(?::\\d{2})?")) }
        is JSONObject -> value.keys().asSequence().mapNotNull { findDurationText(value.opt(it)) }.firstOrNull()
        is JSONArray -> (0 until value.length()).asSequence().mapNotNull { findDurationText(value.opt(it)) }.firstOrNull()
        else -> null
    }

    private fun findSectionItems(value: Any?, label: String): List<FeedItem> {
        when (value) {
            is JSONObject -> {
                if (text(value.opt("title"))?.equals(label, true) == true || text(value.opt("headline"))?.equals(label, true) == true) {
                    parseItems(value).takeIf { it.isNotEmpty() }?.let { return it }
                }
                value.keys().forEach { key -> findSectionItems(value.opt(key), label).takeIf { it.isNotEmpty() }?.let { return it } }
            }
            is JSONArray -> for (index in 0 until value.length()) findSectionItems(value.opt(index), label).takeIf { it.isNotEmpty() }?.let { return it }
        }
        return emptyList()
    }

    private fun findOwnChannelId(value: Any?): String? {
        when (value) {
            is JSONObject -> {
                val labels = listOfNotNull(text(value.opt("title")), text(value.opt("text")), text(value.opt("label")))
                if (labels.any { it.equals("Your channel", true) || it.equals("View your channel", true) }) {
                    findFirstChannelId(value)?.let { return it }
                }
                value.keys().forEach { key -> findOwnChannelId(value.opt(key))?.let { return it } }
            }
            is JSONArray -> for (index in 0 until value.length()) findOwnChannelId(value.opt(index))?.let { return it }
        }
        return null
    }

    private fun findFirstChannelId(value: Any?): String? {
        when (value) {
            is JSONObject -> {
                value.optString("channelId").takeIf { it.startsWith("UC") }?.let { return it }
                value.optString("browseId").takeIf { it.startsWith("UC") }?.let { return it }
                value.keys().forEach { key -> findFirstChannelId(value.opt(key))?.let { return it } }
            }
            is JSONArray -> for (index in 0 until value.length()) findFirstChannelId(value.opt(index))?.let { return it }
        }
        return null
    }

    private fun containsShortRenderer(value: Any?): Boolean = when (value) {
        is JSONObject -> value.has("reelItemRenderer") || value.has("shortsLockupViewModel") ||
            value.keys().asSequence().any { containsShortRenderer(value.opt(it)) }
        is JSONArray -> (0 until value.length()).any { containsShortRenderer(value.opt(it)) }
        else -> false
    }

    /** YouTube can inject editorial news shelves into the WEB Home response even when the
     * signed-in native Home feed does not show them. Keep ordinary news recommendations, but do
     * not flatten those explicitly labelled editorial shelves into the personal feed. */
    private fun isEditorialNewsShelf(value: Any?): Boolean {
        val node = value as? JSONObject ?: return false
        val nestedShelf = node.optJSONObject("content")?.optJSONObject("richShelfRenderer")
            ?: node.optJSONObject("content")?.optJSONObject("shelfRenderer")
        val labels = listOf(
            text(node.opt("title")),
            text(node.opt("headline")),
            text(node.opt("header")),
            text(node.optJSONObject("richShelfRenderer")?.opt("title")),
            text(node.optJSONObject("shelfRenderer")?.opt("title")),
            text(nestedShelf?.opt("title")),
            text(nestedShelf?.opt("headline")),
        ).mapNotNull { it?.trim()?.lowercase(java.util.Locale.ROOT) }
        return labels.any { label ->
            label == "news" || label == "notícias" || label == "noticias" ||
                label.contains("breaking news") || label.contains("latest news") ||
                label.contains("top news") || label.contains("últimas notícias") ||
                label.contains("ultimas noticias")
        }
    }

    private fun walkFeedRenderers(
        value: Any?,
        blockedByAd: Boolean = false,
        shortsShelfKey: String? = null,
        shelfCounter: IntArray = intArrayOf(0),
        shelfPrefix: String = Integer.toHexString(System.identityHashCode(value)),
        consumer: (JSONObject) -> Unit,
    ) {
        when (value) {
            is JSONObject -> {
                val keys = value.keys().asSequence().toList()
                val blocked = blockedByAd || keys.any { key ->
                    key.contains("adSlot", true) || key.contains("promoted", true) ||
                        key.contains("displayAd", true) || key.contains("carouselAd", true) ||
                        key.contains("adPlacement", true) || key.contains("playerAd", true) ||
                        key.contains("inFeedAd", true) || key.contains("adLayout", true) ||
                        key.contains("aboutThisAd", true) || key.contains("adBadge", true) ||
                        key.contains("advertiser", true)
                } || containsAdMarker(value.opt("adSlotRenderer")) ||
                     containsAdMarker(value.opt("inFeedAdLayoutRenderer")) ||
                     containsAdMarker(value.opt("adPlacementRenderer"))
                val consumedKeys = HashSet<String>()
                if (!blocked) {
                    val supported = setOf(
                        "videoRenderer", "gridVideoRenderer", "compactVideoRenderer", "playlistVideoRenderer", "playlistRenderer", "gridPlaylistRenderer", "gridShowRenderer", "verticalProductCardRenderer", "channelRenderer", "gridChannelRenderer",
                        "radioRenderer", "compactRadioRenderer", "gridRadioRenderer",
                        "videoWithContextRenderer", "videoCardRenderer", "channelVideoPlayerRenderer", "reelItemRenderer", "shortsLockupViewModel", "musicTwoRowItemRenderer", "musicResponsiveListItemRenderer", "musicCardShelfRenderer", "playlistPanelVideoRenderer", "lockupViewModel", "officialCardViewModel", "backstagePostRenderer", "postRenderer"
                    )
                    keys.forEach { key ->
                        val candidate = value.optJSONObject(key) ?: return@forEach
                        val directVideo = candidate.optString("videoId").length == 11
                        val videoContainer = (key.endsWith("Renderer") || key.endsWith("ViewModel")) && directVideo
                        if (key in supported || videoContainer) {
                            consumedKeys += key
                            candidate.put("_materialytRendererType", key)
                            shortsShelfKey?.let { candidate.put("_materialytShelfKey", it) }
                            // Ad containers are already propagated through `blocked`, and the
                            // parsed title/subtitle are checked before an item is emitted. A deep
                            // scan of every full renderer here was the remaining dominant cost on
                            // Android 7 history responses.
                            consumer(candidate)
                        }
                    }
                }
                // A recognized renderer is one complete feed item. Its metadata subtree contains
                // many nested endpoints/text objects but never another independent feed result.
                // Walking it again made history parsing effectively quadratic on old devices.
                keys.filterNot(consumedKeys::contains).forEach { key ->
                    val child = value.opt(key)
                    if ((key.contains("shelf", ignoreCase = true) || key.contains("section", ignoreCase = true)) &&
                        isEditorialNewsShelf(child)) return@forEach
                    val startsShortsShelf = key.contains("shelf", ignoreCase = true) && containsShortRenderer(child)
                    val childShelfKey = if (startsShortsShelf) "$shelfPrefix-${shelfCounter[0]++}" else shortsShelfKey
                    walkFeedRenderers(child, blocked, childShelfKey, shelfCounter, shelfPrefix, consumer)
                }
            }
            is JSONArray -> for (index in 0 until value.length()) walkFeedRenderers(value.opt(index), blockedByAd, shortsShelfKey, shelfCounter, shelfPrefix, consumer)
        }
    }

    private fun isAdString(text: String): Boolean {
        val trimmed = text.trim()
        if (trimmed.equals("ad", ignoreCase = true)) return true
        val lower = trimmed.lowercase(java.util.Locale.ROOT)
        return lower == "sponsored" || lower == "patrocinado" || lower == "patrocinada" ||
            lower == "anúncio" || lower == "anuncio" || lower == "publicidade" ||
            lower == "promoted" ||
            lower.startsWith("sponsored") || lower.startsWith("patrocinad") ||
            lower.startsWith("anúncio") || lower.startsWith("anuncio") ||
            lower.startsWith("publicidade")
    }

    private fun containsAdMarker(value: Any?): Boolean = when (value) {
        is JSONObject -> value.keys().asSequence().any { key ->
            key.contains("adBadge", true) || key.contains("promoted", true) ||
                key.contains("advertiser", true) || key.contains("adSlot", true) ||
                key.contains("inFeedAd", true) || key.contains("adPlacement", true) ||
                key.contains("adLayout", true) || key.contains("aboutThisAd", true) ||
                key.contains("adContext", true) || key.contains("adTag", true) ||
                key.contains("displayAd", true) ||
                key.contains("carouselAd", true) || key.contains("playerAd", true) ||
                containsAdMarker(value.opt(key))
        }
        is JSONArray -> (0 until value.length()).any { containsAdMarker(value.opt(it)) }
        is String -> isAdString(value)
        else -> false
    }

    private fun deepText(value: Any?, key: String): String? = when (value) {
        is JSONObject -> text(value.opt(key)) ?: value.keys().asSequence().mapNotNull { deepText(value.opt(it), key) }.firstOrNull()
        is JSONArray -> (0 until value.length()).asSequence().mapNotNull { deepText(value.opt(it), key) }.firstOrNull()
        else -> null
    }

    private fun flexColumnTexts(renderer: JSONObject): List<String> {
        val columns = renderer.optJSONArray("flexColumns") ?: return emptyList()
        return (0 until columns.length()).mapNotNull { index ->
            deepText(columns.opt(index), "text")?.takeIf { it.isNotBlank() }
        }
    }

    private fun normalizedMusicArtist(value: String?, title: String): String? {
        val parts = value?.split(" • ")?.map(String::trim)?.filter(String::isNotBlank).orEmpty()
        if (parts.isEmpty()) return null
        val leadingType = parts.first().lowercase() in setOf("song", "video", "episode", "album", "playlist")
        return (if (leadingType) parts.drop(1) else parts).asSequence()
            .map { it.replace(Regex("\\s+-\\s+Topic$", RegexOption.IGNORE_CASE), "").trim() }
            .firstOrNull { candidate ->
                candidate.isNotBlank() && candidate != title &&
                    !candidate.matches(Regex("\\d{1,2}:\\d{2}(:\\d{2})?")) &&
                    !candidate.matches(Regex("\\d{4}(-\\d{2}-\\d{2}.*)?")) &&
                    !candidate.matches(Regex("(?i)(jan(?:uary)?|feb(?:ruary)?|mar(?:ch)?|apr(?:il)?|may|jun(?:e)?|jul(?:y)?|aug(?:ust)?|sep(?:tember)?|oct(?:ober)?|nov(?:ember)?|dec(?:ember)?)\\s+\\d{1,2},?\\s+\\d{4}")) &&
                    !candidate.matches(Regex("(?i)\\d+\\s+(second|minute|hour|day|week|month|year)s?\\s+ago")) &&
                    !candidate.contains(Regex("(?i)\\b(views?|plays?|released|published)\\b"))
            }
    }

    private fun findMusicArtist(value: Any?, title: String): String? {
        when (value) {
            is JSONObject -> {
                value.optJSONArray("runs")?.let { runs ->
                    val allRuns = (0 until runs.length()).mapNotNull { runs.optJSONObject(it) }
                    fun isArtistRun(run: JSONObject): Boolean {
                        val browse = run.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")
                        val browseId = browse?.optString("browseId").orEmpty()
                        val pageType = browse?.optJSONObject("browseEndpointContextSupportedConfigs")
                            ?.optJSONObject("browseEndpointContextMusicConfig")?.optString("pageType").orEmpty()
                        return browseId.startsWith("UC") || pageType == "MUSIC_PAGE_TYPE_ARTIST"
                    }
                    val artistIndexes = allRuns.indices.filter { isArtistRun(allRuns[it]) }
                    if (artistIndexes.isNotEmpty()) {
                        val firstIdx = artistIndexes.first()
                        val bulletStop = (firstIdx..artistIndexes.last()).firstOrNull {
                            allRuns[it].optString("text").contains("•")
                        }
                        val lastIdx = if (bulletStop != null) (bulletStop - 1).coerceAtLeast(firstIdx) else artistIndexes.last()
                        allRuns.subList(firstIdx, lastIdx + 1)
                            .joinToString("") { (it.opt("text") as? String).orEmpty() }
                            .trim().takeIf { it.isNotBlank() && it != title && !it.startsWith("Go to ", true) }
                            ?.let { return it }
                    }
                }
                value.keys().forEach { findMusicArtist(value.opt(it), title)?.let { return it } }
            }
            is JSONArray -> for (index in 0 until value.length()) findMusicArtist(value.opt(index), title)?.let { return it }
        }
        return null
    }

    private fun findLinkedChannelName(value: Any?): String? {
        when (value) {
            is JSONObject -> {
                value.optJSONArray("runs")?.let { runs ->
                    for (index in 0 until runs.length()) {
                        val run = runs.optJSONObject(index) ?: continue
                        val browseId = run.optJSONObject("navigationEndpoint")
                            ?.optJSONObject("browseEndpoint")?.optString("browseId").orEmpty()
                        val name = run.optString("text").trim()
                        if (browseId.startsWith("UC") && name.isNotBlank() && !isChannelMetadataLabel(name)) return name
                    }
                }
                value.keys().forEach { key -> findLinkedChannelName(value.opt(key))?.let { return it } }
            }
            is JSONArray -> for (index in 0 until value.length()) {
                findLinkedChannelName(value.opt(index))?.let { return it }
            }
        }
        return null
    }

    private fun findMusicArtistBrowseId(value: Any?): String? {
        when (value) {
            is JSONObject -> {
                value.optJSONArray("runs")?.let { runs ->
                    for (index in 0 until runs.length()) {
                        val run = runs.optJSONObject(index) ?: continue
                        val browse = run.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")
                        val browseId = browse?.optString("browseId").orEmpty()
                        val pageType = browse?.optJSONObject("browseEndpointContextSupportedConfigs")
                            ?.optJSONObject("browseEndpointContextMusicConfig")?.optString("pageType").orEmpty()
                        if (browseId.startsWith("UC") || pageType == "MUSIC_PAGE_TYPE_ARTIST") return browseId
                    }
                }
                val directNav = value.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")
                val directId = directNav?.optString("browseId").orEmpty()
                val directType = directNav?.optJSONObject("browseEndpointContextSupportedConfigs")
                    ?.optJSONObject("browseEndpointContextMusicConfig")?.optString("pageType").orEmpty()
                if (directId.startsWith("UC") && (directType == "MUSIC_PAGE_TYPE_ARTIST" || directType == "MUSIC_PAGE_TYPE_USER_CHANNEL")) return directId
                val keys = value.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    if (key != "trackingParams" && key != "thumbnail" && key != "thumbnails") {
                        findMusicArtistBrowseId(value.opt(key))?.let { return it }
                    }
                }
            }
            is JSONArray -> for (index in 0 until value.length()) {
                findMusicArtistBrowseId(value.opt(index))?.let { return it }
            }
        }
        return null
    }

    private fun resolveChannelName(channelId: String, videoId: String): String? {
        synchronized(channelNameCache) { channelNameCache[channelId]?.let { return it } }
        val origin = "https://www.youtube.com"
        return runCatching {
            // videoDetails.author is the uploader's primary name. Channel browse titles honor
            // hl and may therefore return an English/localized alias instead.
            val primaryName = canonicalVideoMetadata(videoId)?.author?.trim()
                ?.takeIf { it.isNotBlank() && !isChannelMetadataLabel(it) }
            val name = primaryName ?: run {
                val bootstrap = bootstrap(origin, "WEB")
                val response = post(
                    "$origin/youtubei/v1/browse?key=${bootstrap.key}",
                    JSONObject().put("context", context("WEB", bootstrap.version)).put("browseId", channelId),
                    origin,
                )
                val metadata = findObject(response, "channelMetadataRenderer")?.optJSONObject("channelMetadataRenderer")
                metadata?.optString("title")?.trim().orEmpty()
                    .ifBlank { findObject(response, "pageHeaderRenderer")?.optJSONObject("pageHeaderRenderer")?.let { text(it.opt("pageTitle")) }.orEmpty().trim() }
                    .takeIf { it.isNotBlank() && !isChannelMetadataLabel(it) }
            }
            name?.also { synchronized(channelNameCache) { channelNameCache[channelId] = it } }
        }.onFailure { AppLog.failure("primary channel name video=$videoId channel=$channelId", it) }.getOrNull()
    }

    private fun inferChannelName(renderer: JSONObject, title: String): String? {
        val found = mutableListOf<String>()
        fun collect(value: Any?) {
            when (value) {
                is JSONObject -> {
                    text(value)?.takeIf { it.isNotBlank() }?.let(found::add)
                    value.keys().forEach { collect(value.opt(it)) }
                }
                is JSONArray -> for (index in 0 until value.length()) collect(value.opt(index))
            }
        }
        collect(renderer.opt("metadata"))
        collect(renderer.opt("byline"))
        return found.firstOrNull { candidate ->
            candidate != title && !candidate.contains("view", true) && !candidate.matches(Regex("\\d{1,2}:\\d{2}(:\\d{2})?")) &&
                !candidate.equals("New", true) && !candidate.equals("Mix", true)
        }
    }

    private fun isYouTubeImageUrl(url: String): Boolean =
        url.contains("ytimg.com") || url.contains("ggpht.com") || url.contains("googleusercontent.com")

    private fun normalizeImageUrl(url: String): String = if (url.startsWith("//")) "https:$url" else url

    private fun highResolutionArtworkUrl(url: String, declaredWidth: Int, declaredHeight: Int): String {
        val normalized = normalizeImageUrl(url)
        if (!normalized.contains("ggpht.com") && !normalized.contains("googleusercontent.com")) return normalized
        // YouTube avatar URLs support =s0, which requests the original image instead of
        // upscaling the first (often 32- or 48-pixel) renderer candidate.
        if (normalized.contains("yt3.ggpht.com") || normalized.contains("yt3.googleusercontent.com")) {
            val rawBase = normalized.substringBefore('?')
            val query = normalized.substringAfter('?', "")
            val base = rawBase.substringBefore('=')
            return "$base=s0" + if (query.isBlank()) "" else "?$query"
        }
        val dimensions = Regex("=w(\\d+)-h(\\d+)").find(normalized)
        val sourceWidth = declaredWidth.takeIf { it > 1 } ?: dimensions?.groupValues?.getOrNull(1)?.toIntOrNull() ?: 1
        val sourceHeight = declaredHeight.takeIf { it > 1 } ?: dimensions?.groupValues?.getOrNull(2)?.toIntOrNull() ?: 1
        val scale = 1200f / maxOf(sourceWidth, sourceHeight).coerceAtLeast(1)
        val targetWidth = (sourceWidth * scale).roundToInt().coerceAtLeast(1)
        val targetHeight = (sourceHeight * scale).roundToInt().coerceAtLeast(1)
        return when {
            dimensions != null -> normalized.replaceRange(dimensions.range, "=w$targetWidth-h$targetHeight")
            Regex("=s\\d+(?=[-?]|$)").containsMatchIn(normalized) -> normalized.replace(Regex("=s\\d+(?=[-?]|$)"), "=s1200")
            else -> {
                val rawBase = normalized.substringBefore('?')
                val query = normalized.substringAfter('?', "")
                val modifier = rawBase.lastIndexOf('=').takeIf { it > rawBase.lastIndexOf('/') }
                if (modifier != null && rawBase.substring(modifier + 1).equals("rw", ignoreCase = true)) {
                    rawBase.substring(0, modifier) + "=s1200" + if (query.isBlank()) "" else "?$query"
                } else {
                    normalized
                }
            }
        }
    }

    fun highResolutionPlaylistArtwork(url: String): String {
        val upgraded = highResolutionArtworkUrl(url, 1, 1)
        val ytimgMatch = Regex("^(https?://i\\d*\\.ytimg\\.com/vi(?:_webp)?/[a-zA-Z0-9_-]{11}/)(?:default|mqdefault|hqdefault|sddefault|hq720)(?:_custom_\\d+)?\\.(?:jpg|webp)(?:\\?.*)?$").find(upgraded)
        if (ytimgMatch != null) {
            return "${ytimgMatch.groupValues[1].replace("/vi_webp/", "/vi/")}maxresdefault.jpg"
        }
        return upgraded.replace(
            Regex("/(?:default|mqdefault|hqdefault|sddefault|hq720)(?:_custom_\\d+)?\\.(?:jpg|webp)(?=\\?|$)"),
            "/maxresdefault.jpg",
        )
    }

    private fun findThumbnail(value: Any?): String? = when (value) {
        is JSONObject -> value.optString("url").takeIf(::isYouTubeImageUrl)?.let(::normalizeImageUrl)
            ?: value.keys().asSequence()
                .filterNot { it.contains("avatar", true) || it.contains("channelThumbnail", true) }
                .mapNotNull { findThumbnail(value.opt(it)) }.firstOrNull()
        is JSONArray -> (0 until value.length()).asSequence()
            .mapNotNull { entry ->
                val obj = value.optJSONObject(entry)
                val url = if (obj != null) obj.optString("url").takeIf(::isYouTubeImageUrl)?.let(::normalizeImageUrl) else findThumbnail(value.opt(entry))
                if (url != null) {
                    val area = obj?.let { it.optLong("width").coerceAtLeast(1L) * it.optLong("height").coerceAtLeast(1L) } ?: 1L
                    area to url
                } else null
            }
            .maxByOrNull { it.first }
            ?.second
        else -> null
    }

    private fun findChannelThumbnail(value: Any?): String? = when (value) {
        is JSONObject -> value.keys().asSequence()
            .filter { it.contains("avatar", true) || it.contains("channelThumbnail", true) }
            .mapNotNull { findLargestAvatar(value.opt(it)) }.firstOrNull()
            ?: value.keys().asSequence().mapNotNull { findChannelThumbnail(value.opt(it)) }.firstOrNull()
        is JSONArray -> (0 until value.length()).asSequence().mapNotNull { findChannelThumbnail(value.opt(it)) }.firstOrNull()
        else -> null
    }

    private fun initialData(html: String): JSONObject {
        val assignment = Regex("""(?:(?:var\s+)?ytInitialData|window\[\s*["']ytInitialData["']\s*])\s*=\s*""")
        assignment.findAll(html).forEach { match ->
            var start = match.range.last + 1
            while (start < html.length && html[start].isWhitespace()) start++
            if (html.regionMatches(start, "JSON.parse", 0, "JSON.parse".length)) {
                start = html.indexOf('(', start).takeIf { it >= 0 }?.plus(1) ?: return@forEach
                while (start < html.length && html[start].isWhitespace()) start++
            }
            if (start >= html.length) return@forEach
            val raw = when (html[start]) {
                '{' -> extractObject(html, start)
                '\'', '"' -> extractJsString(html, start)
                else -> null
            }
            raw?.let {
                runCatching { JSONObject(it) }.getOrNull()?.let { parsed ->
                    if (parsed.has("contents") || parsed.has("continuationContents")) return parsed
                    parsed.optJSONObject("response")?.let { response ->
                        if (response.has("contents") || response.has("continuationContents")) return response
                    }
                }
            }
        }
        error("YouTube did not include valid initial feed data")
    }

    private fun extractObject(html: String, start: Int): String? {
        var depth = 0
        var quoted = false
        var escaped = false
        for (index in start until html.length) {
            val char = html[index]
            if (quoted) {
                if (escaped) escaped = false else if (char == '\\') escaped = true else if (char == '"') quoted = false
            } else when (char) {
                '"' -> quoted = true
                '{' -> depth++
                '}' -> if (--depth == 0) return html.substring(start, index + 1)
            }
        }
        return null
    }

    private fun extractJsString(source: String, start: Int): String? {
        val quote = source[start]
        val raw = StringBuilder()
        var index = start + 1
        while (index < source.length) {
            val char = source[index]
            if (char == quote) break
            if (char == '\\' && index + 1 < source.length) {
                when (val escaped = source[++index]) {
                    'x' -> if (index + 2 < source.length) { raw.append(source.substring(index + 1, index + 3).toInt(16).toChar()); index += 2 }
                    'u' -> if (index + 4 < source.length) { raw.append(source.substring(index + 1, index + 5).toInt(16).toChar()); index += 4 }
                    'n' -> raw.append('\n')
                    'r' -> raw.append('\r')
                    't' -> raw.append('\t')
                    else -> raw.append(escaped)
                }
            } else raw.append(char)
            index++
        }
        return raw.toString()
    }

    private fun walk(value: Any?, renderer: (JSONObject) -> Unit) {
        when (value) {
            is JSONObject -> {
                if (value.has("videoId") || value.has("contentId") || value.has("navigationEndpoint")) renderer(value)
                value.keys().forEach { walk(value.opt(it), renderer) }
            }
            is JSONArray -> for (i in 0 until value.length()) walk(value.opt(i), renderer)
        }
    }

    private fun text(value: Any?): String? = when (value) {
        is String -> value
        is JSONObject -> value.optString("simpleText").takeIf { it.isNotBlank() } ?: value.optString("content").takeIf { it.isNotBlank() }
            ?: value.optJSONArray("runs")?.let { runs -> (0 until runs.length()).joinToString("") { runs.optJSONObject(it)?.optString("text").orEmpty() } }.takeIf { !it.isNullOrBlank() }
        else -> null
    }

    private fun findString(value: Any?, key: String): String? = when (value) {
        is JSONObject -> value.optString(key).takeIf { it.isNotBlank() } ?: value.keys().asSequence().mapNotNull { findString(value.opt(it), key) }.firstOrNull()
        is JSONArray -> (0 until value.length()).asSequence().mapNotNull { findString(value.opt(it), key) }.firstOrNull()
        else -> null
    }

    private fun findObject(value: Any?, key: String): JSONObject? = when (value) {
        is JSONObject -> if (value.has(key)) value else value.keys().asSequence().mapNotNull { findObject(value.opt(it), key) }.firstOrNull()
        is JSONArray -> (0 until value.length()).asSequence().mapNotNull { findObject(value.opt(it), key) }.firstOrNull()
        else -> null
    }

    private fun findArray(value: Any?, key: String): JSONArray? = when (value) {
        is JSONObject -> value.optJSONArray(key) ?: value.keys().asSequence().mapNotNull { findArray(value.opt(it), key) }.firstOrNull()
        is JSONArray -> (0 until value.length()).asSequence().mapNotNull { findArray(value.opt(it), key) }.firstOrNull()
        else -> null
    }

    private fun findContinuationToken(value: Any?): String? = when (value) {
        is JSONObject -> value.optJSONObject("continuationCommand")?.optString("token")?.takeIf { it.isNotBlank() }
            ?: value.optJSONObject("nextContinuationData")?.optString("continuation")?.takeIf { it.isNotBlank() }
            ?: value.optJSONObject("nextRadioContinuationData")?.optString("continuation")?.takeIf { it.isNotBlank() }
            ?: value.optJSONObject("reloadContinuationData")?.optString("continuation")?.takeIf { it.isNotBlank() }
            ?: value.keys().asSequence().mapNotNull { findContinuationToken(value.opt(it)) }.firstOrNull()
        is JSONArray -> (0 until value.length()).asSequence().mapNotNull { findContinuationToken(value.opt(it)) }.firstOrNull()
        else -> null
    }

    private fun findNextContinuationToken(value: Any?, previous: String?): String? {
        val pageTokens = linkedSetOf<String>()
        val fallbackTokens = linkedSetOf<String>()
        fun collect(node: Any?) {
            when (node) {
                is JSONObject -> {
                    node.optJSONObject("continuationItemRenderer")?.let(::findContinuationToken)
                        ?.takeIf(String::isNotBlank)?.let(pageTokens::add)
                    node.optJSONObject("continuationCommand")?.optString("token")?.takeIf(String::isNotBlank)?.let(fallbackTokens::add)
                    node.optJSONObject("nextContinuationData")?.optString("continuation")?.takeIf(String::isNotBlank)?.let(fallbackTokens::add)
                    node.optJSONObject("reloadContinuationData")?.optString("continuation")?.takeIf(String::isNotBlank)?.let(fallbackTokens::add)
                    node.keys().forEach { collect(node.opt(it)) }
                }
                is JSONArray -> for (index in 0 until node.length()) collect(node.opt(index))
            }
        }
        collect(value)
        return pageTokens.firstOrNull { it != previous } ?: fallbackTokens.firstOrNull { it != previous }
    }

    private fun findRadioContinuationToken(value: Any?, previous: String?): String? {
        fun find(node: Any?): String? = when (node) {
            is JSONObject -> node.optJSONObject("nextRadioContinuationData")
                ?.optString("continuation")?.takeIf { it.isNotBlank() && it != previous }
                ?: node.keys().asSequence().mapNotNull { find(node.opt(it)) }.firstOrNull()
            is JSONArray -> (0 until node.length()).asSequence().mapNotNull { find(node.opt(it)) }.firstOrNull()
            else -> null
        }
        return find(value)
    }

    private fun findStringNearKey(value: Any?, key: String, hint: String): String? = when (value) {
        is JSONObject -> {
            val candidate = value.optString(key)
            if (candidate.contains(hint, ignoreCase = true)) candidate
            else value.keys().asSequence().mapNotNull { findStringNearKey(value.opt(it), key, hint) }.firstOrNull()
        }
        is JSONArray -> (0 until value.length()).asSequence().mapNotNull { findStringNearKey(value.opt(it), key, hint) }.firstOrNull()
        else -> null
    }

    private fun findLyricsBrowseId(value: Any?): String? = when (value) {
        is JSONObject -> {
            val title = text(value.opt("title")).orEmpty()
            if (title.equals("lyrics", ignoreCase = true)) findString(value, "browseId")
            else value.keys().asSequence().mapNotNull { findLyricsBrowseId(value.opt(it)) }.firstOrNull()
        }
        is JSONArray -> (0 until value.length()).asSequence().mapNotNull { findLyricsBrowseId(value.opt(it)) }.firstOrNull()
        else -> null
    }

    private fun findLongestText(value: Any?): String {
        val found = mutableListOf<String>()
        fun collect(node: Any?) {
            when (node) {
                is JSONObject -> {
                    text(node.opt("description"))?.let(found::add)
                    text(node.opt("text"))?.let(found::add)
                    node.keys().forEach { collect(node.opt(it)) }
                }
                is JSONArray -> for (i in 0 until node.length()) collect(node.opt(i))
            }
        }
        collect(value)
        return found.maxByOrNull { it.length }.orEmpty()
    }
}
