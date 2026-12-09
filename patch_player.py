import re
with open('app/src/main/java/com/x1colegal/materialyt/YouTubeRepository.kt', 'r') as f:
    content = f.read()

injection = """
        AppLog.event("po_token test starting...")
        val poResult = runCatching { PoTokenGenerator.get() }.onFailure { AppLog.failure("po_token crash", it) }.getOrNull()
        if (poResult != null) {
            AppLog.event("po_token result: visitor=${poResult.visitorData.take(5)} token=${poResult.poToken.take(5)}")
        }
"""

content = content.replace(
    'fun playerStreams(videoId: String, music: Boolean = false): List<PlayableStream> {',
    'fun playerStreams(videoId: String, music: Boolean = false): List<PlayableStream> {\n' + injection
)

with open('app/src/main/java/com/x1colegal/materialyt/YouTubeRepository.kt', 'w') as f:
    f.write(content)
