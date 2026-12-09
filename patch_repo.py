import re

with open('app/src/main/java/com/x1colegal/materialyt/YouTubeRepository.kt', 'r') as f:
    content = f.read()

# Add webHtmlPlayer function
web_html_player_code = """
    private fun webHtmlPlayer(videoId: String): JSONObject {
        val origin = "https://www.youtube.com"
        val html = runCatching { get("$origin/watch?v=$videoId") }.getOrNull() ?: return JSONObject()
        val match = Regex("ytInitialPlayerResponse\\\\s*=\\\\s*(\\\\{.+?\\\\});").find(html)?.groupValues?.get(1) ?: return JSONObject()
        val response = runCatching { JSONObject(match) }.getOrNull() ?: return JSONObject()
        return response
    }
"""

# Insert webHtmlPlayer after androidPlayer
content = content.replace("private fun androidPlayer(videoId: String): JSONObject {", web_html_player_code + "\n    private fun androidPlayer(videoId: String): JSONObject {")

# In playerStreams fallback chain, add webHtmlPlayer before iosPlayer
fallback_replacement = """        // 2. Fallbacks if ANDROID fails (e.g. po_token expires)
        if (finalStatus != "OK") {
            response = runCatching { webHtmlPlayer(videoId) }.getOrDefault(JSONObject())
            clientUsed = "WEB_HTML"
            finalStatus = response.optJSONObject("playabilityStatus")?.optString("status").orEmpty()
            if (finalStatus == "OK") {
                // WEB_HTML does not have cpn
                response.put("_materialytCpn", java.util.UUID.randomUUID().toString().replace("-", "").take(16))
            }
        }
        if (finalStatus != "OK") {
            response = runCatching { mwebPlayer(videoId) }.getOrDefault(JSONObject())
            clientUsed = "MWEB"
            finalStatus = response.optJSONObject("playabilityStatus")?.optString("status").orEmpty()
        }"""

content = content.replace(
    """        // 2. Fallbacks if ANDROID fails (e.g. po_token expires)
        if (finalStatus != "OK") {
            response = runCatching { mwebPlayer(videoId) }.getOrDefault(JSONObject())
            clientUsed = "MWEB"
            finalStatus = response.optJSONObject("playabilityStatus")?.optString("status").orEmpty()
        }""",
    fallback_replacement
)

with open('app/src/main/java/com/x1colegal/materialyt/YouTubeRepository.kt', 'w') as f:
    f.write(content)
