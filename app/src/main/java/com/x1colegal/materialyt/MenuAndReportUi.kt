package com.x1colegal.materialyt

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

fun shareContentUrl(context: Context, title: String, url: String) {
    if (url.isBlank()) return
    context.startActivity(
        Intent.createChooser(
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, title)
                putExtra(Intent.EXTRA_TEXT, url)
            },
            "Share",
        )
    )
}

@Composable
fun ReportContentDialog(
    params: String,
    flowType: String,
    contentId: String = "",
    onDismiss: () -> Unit,
    onReported: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var loading by remember(params, flowType) { mutableStateOf(true) }
    var submitting by remember(params, flowType) { mutableStateOf(false) }
    var form by remember(params, flowType) { mutableStateOf<ReportForm?>(null) }
    var selectedKey by remember(params, flowType) { mutableStateOf<String?>(null) }
    var details by remember(params, flowType) { mutableStateOf("") }
    var error by remember(params, flowType) { mutableStateOf<String?>(null) }

    LaunchedEffect(params, flowType, contentId) {
        loading = true
        error = null
        runCatching { withContext(Dispatchers.IO) { YouTubeRepository.fetchReportForm(params, flowType, contentId) } }
            .onSuccess { loaded ->
                form = loaded
                if (loaded.options.isEmpty()) error = "No report options available"
            }
            .onFailure { error = it.message ?: "Could not load report options" }
        loading = false
    }

    AlertDialog(
        onDismissRequest = { if (!submitting) onDismiss() },
        title = { Text(form?.title?.ifBlank { "Report" } ?: "Report") },
        text = {
            Column(Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                when {
                    loading -> Row(
                        Modifier.fillMaxWidth().padding(vertical = 16.dp),
                        horizontalArrangement = Arrangement.Center,
                    ) { CircularProgressIndicator(Modifier.size(28.dp)) }
                    error != null && form == null -> Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
                    else -> {
                        val loaded = form
                        loaded?.options?.forEach { option ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !submitting) {
                                        selectedKey = option.key
                                        error = null
                                    }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                RadioButton(
                                    selected = selectedKey == option.key,
                                    onClick = {
                                        if (!submitting) {
                                            selectedKey = option.key
                                            error = null
                                        }
                                    },
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(option.label, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        if (loaded?.flowType == "ABUSE_PANEL" && selectedKey != null) {
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = details,
                                onValueChange = { if (it.length <= 500) details = it },
                                label = { Text("Additional details (optional)") },
                                enabled = !submitting,
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        error?.let {
                            Spacer(Modifier.height(8.dp))
                            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, enabled = !submitting) { Text("Cancel") }
        },
        confirmButton = {
            val loaded = form
            val selectedOption = loaded?.options?.firstOrNull { it.key == selectedKey }
            Button(
                enabled = !loading && !submitting && loaded != null && selectedOption != null,
                onClick = {
                    val activeForm = loaded ?: return@Button
                    val option = selectedOption ?: return@Button
                    submitting = true
                    error = null
                    scope.launch {
                        runCatching {
                            withContext(Dispatchers.IO) {
                                YouTubeRepository.submitReport(activeForm, option, details.trim())
                            }
                        }.onSuccess {
                            android.widget.Toast.makeText(context, "Report submitted", android.widget.Toast.LENGTH_SHORT).show()
                            onReported?.invoke()
                            onDismiss()
                        }.onFailure {
                            error = it.message ?: "Could not submit report"
                        }
                        submitting = false
                    }
                },
            ) {
                if (submitting) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                else Text("Report")
            }
        },
    )
}

@Composable
fun FeedItemMenuButton(
    item: FeedItem,
    onRemoved: (() -> Unit)? = null,
    onSaveToPlaylist: ((String) -> Unit)? = null,
    onReport: ((String, String, String) -> Unit)? = null,
    onOpenAlbum: ((String) -> Unit)? = null,
    onOpenArtist: ((String) -> Unit)? = null,
    tint: Color? = null,
    compact: Boolean = false,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val signedIn = YouTubeRepository.signedIn()
    val isPlayableVideo = !item.playlist && !item.channel && item.communityPost == null && item.id.length == 11
    val isMusic = item.isMusicItem || item.musicVideo || item.url.contains("music.youtube.com")
    val hasWatchLater = signedIn && isPlayableVideo && !isMusic
    val hasSavePlaylist = signedIn && isPlayableVideo && onSaveToPlaylist != null
    val hasLikeMusic = signedIn && isPlayableVideo && isMusic
    val hasLibraryFeedback = signedIn && !item.libraryFeedbackToken.isNullOrBlank()
    val hasGoToAlbum = isPlayableVideo && !item.playlist && !item.channel && !item.musicAlbumBrowseId.isNullOrBlank() && onOpenAlbum != null
    val hasGoToArtist = !item.musicArtistBrowseId.isNullOrBlank() && onOpenArtist != null
    val hasNotInterested = signedIn && !item.notInterestedToken.isNullOrBlank()
    val hasDontRecommend = signedIn && !item.dontRecommendToken.isNullOrBlank()
    val hasHide = signedIn && !item.hideToken.isNullOrBlank()
    val hasReport = signedIn && !item.reportParams.isNullOrBlank() && onReport != null
    val hasShare = item.url.isNotBlank()
    if (!hasWatchLater && !hasSavePlaylist && !hasLikeMusic && !hasLibraryFeedback && !hasGoToAlbum && !hasGoToArtist && !hasNotInterested && !hasDontRecommend && !hasHide && !hasReport && !hasShare) return

    var expanded by remember(item.id) { mutableStateOf(false) }
    var busy by remember(item.id) { mutableStateOf(false) }
    var inLibrary by remember(item.id, item.isInLibrary) { mutableStateOf(item.isInLibrary) }
    var likedMusic by remember(item.id, item.isLikedMusic) { mutableStateOf(item.isLikedMusic) }

    fun sendFeedbackAction(token: String, successMsg: String, removeAfter: Boolean, toggleLibrary: Boolean = false) {
        expanded = false
        busy = true
        val origin = if (isMusic) "https://music.youtube.com" else "https://www.youtube.com"
        val clientName = if (isMusic) "WEB_REMIX" else "WEB"
        scope.launch {
            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.sendFeedback(token, origin, clientName) } }
                .onSuccess {
                    if (toggleLibrary) inLibrary = !inLibrary
                    android.widget.Toast.makeText(context, successMsg, android.widget.Toast.LENGTH_SHORT).show()
                    if (removeAfter) onRemoved?.invoke()
                }
                .onFailure {
                    android.widget.Toast.makeText(context, it.message ?: "Action failed", android.widget.Toast.LENGTH_SHORT).show()
                }
            busy = false
        }
    }

    Box {
        IconButton(
            onClick = { expanded = true },
            enabled = !busy,
            modifier = Modifier.size(if (compact) 28.dp else 36.dp),
        ) {
            if (busy) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
            else Icon(
                Icons.Default.MoreVert,
                "More options",
                modifier = Modifier.size(if (compact) 18.dp else 20.dp),
                tint = tint ?: LocalContentColor.current,
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (hasWatchLater) {
                DropdownMenuItem(
                    text = { Text("Save to Watch later") },
                    leadingIcon = { Icon(Icons.Default.WatchLater, null) },
                    onClick = {
                        expanded = false
                        busy = true
                        scope.launch {
                            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.addVideoToPlaylist("WL", item.id) } }
                                .onSuccess {
                                    android.widget.Toast.makeText(context, "Saved to Watch later", android.widget.Toast.LENGTH_SHORT).show()
                                }
                                .onFailure {
                                    android.widget.Toast.makeText(context, it.message ?: "Could not save to Watch later", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            busy = false
                        }
                    },
                )
            }
            if (hasLibraryFeedback) {
                DropdownMenuItem(
                    text = { Text(if (inLibrary) "Remove from library" else "Save to library") },
                    leadingIcon = { Icon(if (inLibrary) Icons.Default.Bookmark else Icons.Default.BookmarkBorder, null) },
                    onClick = {
                        sendFeedbackAction(
                            item.libraryFeedbackToken!!,
                            if (inLibrary) "Removed from library" else "Saved to library",
                            removeAfter = false,
                            toggleLibrary = true,
                        )
                    },
                )
            }
            if (hasLikeMusic) {
                DropdownMenuItem(
                    text = { Text(if (likedMusic) "Remove from liked songs" else "Add to liked songs") },
                    leadingIcon = { Icon(if (likedMusic) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null) },
                    onClick = {
                        expanded = false
                        busy = true
                        val nextLiked = !likedMusic
                        scope.launch {
                            runCatching { withContext(Dispatchers.IO) { YouTubeRepository.rateMusicTrack(item.id, nextLiked) } }
                                .onSuccess {
                                    likedMusic = nextLiked
                                    android.widget.Toast.makeText(context, if (likedMusic) "Added to liked songs" else "Removed from liked songs", android.widget.Toast.LENGTH_SHORT).show()
                                }
                                .onFailure {
                                    android.widget.Toast.makeText(context, it.message ?: "Action failed", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            busy = false
                        }
                    },
                )
            }
            if (hasSavePlaylist) {
                DropdownMenuItem(
                    text = { Text("Save to playlist") },
                    leadingIcon = { Icon(Icons.Default.PlaylistAdd, null) },
                    onClick = {
                        expanded = false
                        onSaveToPlaylist?.invoke(item.id)
                    },
                )
            }
            if (hasGoToAlbum) {
                DropdownMenuItem(
                    text = { Text("Go to album") },
                    leadingIcon = { Icon(Icons.Default.Album, null) },
                    onClick = {
                        expanded = false
                        onOpenAlbum?.invoke(item.musicAlbumBrowseId!!)
                    },
                )
            }
            if (hasGoToArtist) {
                DropdownMenuItem(
                    text = { Text("Go to artist") },
                    leadingIcon = { Icon(Icons.Default.Person, null) },
                    onClick = {
                        expanded = false
                        onOpenArtist?.invoke(item.musicArtistBrowseId!!)
                    },
                )
            }
            if (hasShare) {
                DropdownMenuItem(
                    text = { Text("Share") },
                    leadingIcon = { Icon(Icons.Default.Share, null) },
                    onClick = {
                        expanded = false
                        shareContentUrl(context, item.title, item.url)
                    },
                )
            }
            if (hasNotInterested) {
                DropdownMenuItem(
                    text = { Text("Not interested") },
                    leadingIcon = { Icon(Icons.Default.ThumbDownOffAlt, null) },
                    onClick = { sendFeedbackAction(item.notInterestedToken!!, "Marked as not interested", removeAfter = true) },
                )
            }
            if (hasDontRecommend) {
                DropdownMenuItem(
                    text = { Text(if (isMusic) "Hide artist recommendations" else "Don't recommend channel") },
                    leadingIcon = { Icon(Icons.Default.Block, null) },
                    onClick = { sendFeedbackAction(item.dontRecommendToken!!, "Recommendations hidden", removeAfter = true) },
                )
            }
            if (hasHide) {
                DropdownMenuItem(
                    text = { Text("Hide") },
                    leadingIcon = { Icon(Icons.Default.VisibilityOff, null) },
                    onClick = { sendFeedbackAction(item.hideToken!!, "Video hidden", removeAfter = true) },
                )
            }
            if (hasReport) {
                DropdownMenuItem(
                    text = { Text("Report") },
                    leadingIcon = { Icon(Icons.Default.Flag, null) },
                    onClick = {
                        expanded = false
                        onReport?.invoke(item.reportParams!!, item.reportFlowType, item.id)
                    },
                )
            }
        }
    }
}

@Composable
fun NotificationMenuButton(
    notif: YouTubeNotification,
    onHide: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val actions = remember(notif) {
        if (notif.menuActions.isNotEmpty()) notif.menuActions
        else notif.hideAction?.let { listOf(NotificationMenuAction("Hide this notification", "VISIBILITY_OFF", recordInteractionsRequest = it)) }.orEmpty()
    }
    if (actions.isEmpty()) return
    var expanded by remember(notif.id) { mutableStateOf(false) }
    var busy by remember(notif.id) { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expanded = true }, enabled = !busy) {
            if (busy) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            else Icon(Icons.Default.MoreVert, "Notification options", tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            actions.forEach { action ->
                val icon = when (action.iconType) {
                    "VISIBILITY_OFF" -> Icons.Default.VisibilityOff
                    "NOTIFICATIONS_OFF" -> Icons.Default.NotificationsOff
                    else -> Icons.Default.Tune
                }
                DropdownMenuItem(
                    text = { Text(action.label) },
                    leadingIcon = { Icon(icon, null) },
                    onClick = {
                        expanded = false
                        busy = true
                        scope.launch {
                            runCatching {
                                withContext(Dispatchers.IO) {
                                    action.recordInteractionsRequest?.let { YouTubeRepository.recordNotificationInteraction(it) }
                                    action.serializedOptOut?.let { YouTubeRepository.optOutNotification(it) }
                                }
                            }.onSuccess {
                                if (action.recordInteractionsRequest != null && action.serializedOptOut == null) {
                                    onHide()
                                } else {
                                    android.widget.Toast.makeText(context, "Notification preference updated", android.widget.Toast.LENGTH_SHORT).show()
                                }
                            }.onFailure {
                                android.widget.Toast.makeText(context, it.message ?: "Action failed", android.widget.Toast.LENGTH_SHORT).show()
                            }
                            busy = false
                        }
                    },
                )
            }
        }
    }
}

