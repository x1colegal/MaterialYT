import re
with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'r') as f:
    content = f.read()

replacement = """
    LaunchedEffect(item.id, codec, preferredAudioCodec, quality) {
        val extracted = runCatching { withContext(Dispatchers.IO) { YouTubeRepository.playerStreams(item.id) } }
        extracted.onSuccess { result ->
            audioTracks = result.filter { it.audio }.map { PlayerChoice(it.url, it.codec, 0, 0, it.bitrate, false, it.audioTrackName, it.audioTrackId, it.originalAudio) }
            audio = selectAudioStream(audioTracks, preferredAudioCodec)
            streams = result.filter { !it.audio && it.height > 0 }.map { PlayerChoice(it.url, it.codec, it.height, it.fps, it.bitrate, it.videoOnly) }
                .distinctBy { "${it.height}-${it.fps}-${it.codec}" }.sortedByDescending { it.height }
            selectVideoStream(streams, codec, quality)?.let { stream -> error = null; play(stream) }
        }.onFailure { error = it.message }
    }
"""

content = re.sub(
    r'    LaunchedEffect\(item\.id, codec, preferredAudioCodec, quality\) \{.*?\}\.onFailure \{ if \(streams\.isEmpty\(\)\) error = it\.message \}\n        \}',
    replacement.strip(),
    content,
    flags=re.DOTALL
)

with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'w') as f:
    f.write(content)
