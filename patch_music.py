import re
with open('app/src/main/java/com/x1colegal/materialyt/AutoMusicService.kt', 'r') as f:
    content = f.read()

replacement = """
            var audioStreams = emptyList<PlayerChoice>()
            val extracted = runCatching { withContext(Dispatchers.IO) { YouTubeRepository.playerStreams(track.id, music = true) } }
            extracted.onSuccess { result ->
                audioStreams = result.filter { it.audio }.map { PlayerChoice(it.url, it.codec, 0, 0, it.bitrate, false, it.audioTrackName, it.audioTrackId, it.originalAudio) }
            }.onFailure { error = it.message }
"""

content = re.sub(
    r'            val info = runCatching \{ withContext\(Dispatchers\.IO\) \{ StreamInfo\.getInfo\("https://www\.youtube\.com/watch\?v=\$\{track\.id\}"\) \} \}.*?\.getOrNull\(\)\?\.filter \{ it\.audio \}\.orEmpty\(\)\n            \}',
    replacement.strip(),
    content,
    flags=re.DOTALL
)

with open('app/src/main/java/com/x1colegal/materialyt/AutoMusicService.kt', 'w') as f:
    f.write(content)
