import re
with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'r') as f:
    content = f.read()

replacement = """
    LaunchedEffect(track.id) {
        var audioStreams = emptyList<PlayableStream>()
        val extracted = runCatching { withContext(Dispatchers.IO) { YouTubeRepository.playerStreams(track.id, music = true) } }
        audioStreams = extracted.getOrNull()?.filter { it.audio }.orEmpty()
        extracted.exceptionOrNull()?.let { if (audioStreams.isEmpty()) error = it.message }
"""

content = re.sub(
    r'    LaunchedEffect\(track\.id\) \{.*?extracted\.exceptionOrNull\(\)\?\.let \{ if \(audioStreams\.isEmpty\(\)\) error = it\.message \}',
    replacement.strip(),
    content,
    flags=re.DOTALL
)

with open('app/src/main/java/com/x1colegal/materialyt/MainActivity.kt', 'w') as f:
    f.write(content)
