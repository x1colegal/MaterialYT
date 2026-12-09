import re
with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'r') as f:
    content = f.read()

# 1. Pre-generate po_token
content = content.replace(
    '        WindowCompat.setDecorFitsSystemWindows(window, false)',
    '        WindowCompat.setDecorFitsSystemWindows(window, false)\n        Thread { runCatching { PoTokenGenerator.get() } }.start()'
)

# 2. Patch ShortPlayer (Lines 1235 to 1250 originally)
# Let's find: `val infoResult = runCatching { withContext(Dispatchers.IO) { StreamInfo.getInfo("https://www.youtube.com/watch?v=${item.id}") } }`
short_player_regex = r'    LaunchedEffect\(item\.id, codec, preferredAudioCodec, quality\) \{\n        val infoResult = runCatching \{ withContext\(Dispatchers\.IO\) \{ StreamInfo\.getInfo\("https://www\.youtube\.com/watch\?v=\$\{item\.id\}"\) \} \}\n.*?\.onFailure \{ if \(streams\.isEmpty\(\)\) error = it\.message \}\n        \}'
short_replacement = """    LaunchedEffect(item.id, codec, preferredAudioCodec, quality) {
        val extracted = runCatching { withContext(Dispatchers.IO) { YouTubeRepository.playerStreams(item.id) } }
        extracted.onSuccess { result ->
            audioTracks = result.filter { it.audio }.map { PlayerChoice(it.url, it.codec, 0, 0, it.bitrate, false, it.audioTrackName, it.audioTrackId, it.originalAudio) }
            audio = selectAudioStream(audioTracks, preferredAudioCodec)
            streams = result.filter { !it.audio && it.height > 0 }.map { PlayerChoice(it.url, it.codec, it.height, it.fps, it.bitrate, it.videoOnly) }
                .distinctBy { "${it.height}-${it.fps}-${it.codec}" }.sortedByDescending { it.height }
            selectVideoStream(streams, codec, quality)?.let { stream -> error = null; play(stream) }
        }.onFailure { error = it.message }
"""
content = re.sub(short_player_regex, short_replacement, content, flags=re.DOTALL)

# 3. Patch MusicPlayerLegacy
music_legacy_regex = r'        var audioStreams = runCatching \{ withContext\(Dispatchers\.IO\) \{ org\.schabi\.newpipe\.extractor\.stream\.StreamInfo\.getInfo\("https://www\.youtube\.com/watch\?v=\$\{track\.id\}"\) \} \}.*?\}\.orEmpty\(\)'
music_legacy_replacement = """        var audioStreams = emptyList<PlayableStream>()
        val extracted = runCatching { withContext(Dispatchers.IO) { YouTubeRepository.playerStreams(track.id, music = true) } }
        audioStreams = extracted.getOrNull()?.filter { it.audio }.orEmpty()"""
content = re.sub(music_legacy_regex, music_legacy_replacement, content, flags=re.DOTALL)

# 4. Patch VideoScreen
video_screen_regex = r'            if \(extracted\.isNotEmpty\(\)\) \{.*?\n        \}\n    \}'
video_screen_replacement = """            if (extracted.isNotEmpty()) {
                audioStreams = extracted.filter { it.audio }.map { PlayerChoice(it.url, it.codec, 0, 0, it.bitrate, false, it.audioTrackName, it.audioTrackId, it.originalAudio) }
                selectedAudio = selectAudioStream(audioStreams, audioCodec)
                availableStreams = extracted.filter { !it.audio && it.height > 0 }.map { PlayerChoice(it.url, it.codec, it.height, it.fps, it.bitrate, it.videoOnly) }.distinctBy { "${it.height}-${it.fps}-${it.codec}" }.sortedByDescending { it.height }
                val details = YouTubeRepository.videoDetails(videoId)
                if (details != null) {
                    val duration = details.durationSeconds
                    if (duration > 0 && duration < 80) isShortVideo = true
                }
                selectVideoStream(availableStreams, codec, quality)?.let { stream ->
                    selectedStream = stream
                    loaded = true
                    error = null
                }
            }
            if (!loaded) error = "No playable streams found"
        }.onFailure { e ->
            AppLog.failure("player repository streams video=$videoId", e)
            error = e.message ?: "Failed to load video streams"
        }
    }"""
content = re.sub(video_screen_regex, video_screen_replacement, content, flags=re.DOTALL)

with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'w') as f:
    f.write(content)
