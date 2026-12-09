import re
with open('app/src/main/java/com/x1colegal/materialyt/AutoMusicService.kt', 'r') as f:
    content = f.read()

replacement = """
                if (!isPlaying && id != null) {
                    val pos = player.currentPosition
                    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                        runCatching { YouTubeRepository.reportPlayback(id, maxOf(0, pos - 1000L), pos, paused = true) }
                    }
                }
"""

content = re.sub(
    r'                if \(\!isPlaying && id \!\= null\) \{\n                    kotlinx\.coroutines\.CoroutineScope\(kotlinx\.coroutines\.Dispatchers\.IO\)\.launch \{\n                        val pos = player\.currentPosition\n                        runCatching \{ YouTubeRepository\.reportPlayback\(id, maxOf\(0, pos - 1000L\), pos, paused = true\) \}\n                    \}\n                \}',
    replacement.strip(),
    content,
    flags=re.DOTALL
)

with open('app/src/main/java/com/x1colegal/materialyt/AutoMusicService.kt', 'w') as f:
    f.write(content)
