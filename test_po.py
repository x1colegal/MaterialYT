import re
with open('app/src/main/java/com/x1colegal/materialyt/YouTubeRepository.kt', 'r') as f:
    content = f.read()

# I will inject a call to PoTokenGenerator.get() inside playerStreams right before mobilePlayer
injection = """
        AppLog.event("po_token test starting...")
        val poResult = runCatching { PoTokenGenerator.get(MainActivity.instance!!) }.onFailure { AppLog.failure("po_token error", it) }.getOrNull()
        AppLog.event("po_token result: visitor=${poResult?.visitorData?.take(5)} token=${poResult?.poToken?.take(5)}")
"""

# Wait, MainActivity.instance doesn't exist?
