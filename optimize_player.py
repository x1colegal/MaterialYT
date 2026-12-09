import re
with open('app/src/main/java/com/x1colegal/materialyt/YouTubeRepository.kt', 'r') as f:
    content = f.read()

replacement = """
        runCatching { bootstrap("https://www.youtube.com/watch?v=$videoId", "WEB") }
            .onFailure { AppLog.failure("player account bootstrap video=$videoId", it) }
            
        // 1. Prioritize ANDROID client with PO_TOKEN
        var response = runCatching { androidPlayer(videoId) }.getOrDefault(JSONObject())
        var clientUsed = "ANDROID"
        var finalStatus = response.optJSONObject("playabilityStatus")?.optString("status").orEmpty()
        var firstError = response.optJSONObject("playabilityStatus")?.optString("reason").takeUnless { it.isNullOrBlank() } ?: finalStatus
        
        // 2. Fallbacks if ANDROID fails (e.g. po_token expires)
        if (finalStatus != "OK") {
            response = runCatching { mwebPlayer(videoId) }.getOrDefault(JSONObject())
            clientUsed = "MWEB"
            finalStatus = response.optJSONObject("playabilityStatus")?.optString("status").orEmpty()
        }
        if (finalStatus != "OK") {
            response = runCatching { visionOsPlayer(videoId) }.getOrDefault(JSONObject())
            clientUsed = "VISIONOS"
            finalStatus = response.optJSONObject("playabilityStatus")?.optString("status").orEmpty()
        }
        if (finalStatus != "OK") {
            response = runCatching { iosPlayer(videoId) }.getOrDefault(JSONObject())
            clientUsed = "IOS"
            finalStatus = response.optJSONObject("playabilityStatus")?.optString("status").orEmpty()
        }
        
        AppLog.event("player client=$clientUsed status=$finalStatus video=$videoId")
"""

content = re.sub(
    r'        runCatching \{ bootstrap\("https://www\.youtube\.com/watch\?v=\$videoId", "WEB"\) \}\n            \.onFailure \{ AppLog\.failure\("player account bootstrap video=\$videoId", it\) \}\n        var response = runCatching \{ mwebPlayer\(videoId\) \}\.getOrDefault\(JSONObject\(\)\).*?AppLog\.event\("player client=\$clientUsed status=\$finalStatus video=\$videoId"\)',
    replacement.strip(),
    content,
    flags=re.DOTALL
)

with open('app/src/main/java/com/x1colegal/materialyt/YouTubeRepository.kt', 'w') as f:
    f.write(content)
