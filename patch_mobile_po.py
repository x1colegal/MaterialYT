import re
with open('app/src/main/java/com/x1colegal/materialyt/YouTubeRepository.kt', 'r') as f:
    content = f.read()

replacement = """
    private fun mobilePlayer(videoId: String, name: String, version: String, id: String, model: String, os: String, osVersion: String): JSONObject {
        val poResult = runCatching { PoTokenGenerator.get() }.getOrNull()
        
        val ua = if (name == "ANDROID") "com.google.android.youtube/$version (Linux; U; Android $osVersion)" else "com.google.ios.youtube/$version (iPhone; U; CPU iOS 18_7_2 like Mac OS X)"
        val cpn = UUID.randomUUID().toString().replace("-", "").take(16)
        val clientContext = JSONObject()
            .put("clientName", name).put("clientVersion", version)
            .put("deviceModel", model).put("osName", os)
            .put("osVersion", osVersion).put("platform", "MOBILE")
            .put("clientScreen", "WATCH").put("hl", "en").put("gl", "US")
            .apply { 
                val accountOrigin = "https://www.youtube.com"
                val accountCookies = cookies(accountOrigin)
                val loggedIn = accountCookies.isNotBlank()
                if (!loggedIn) visitorData[accountOrigin]?.let { put("visitorData", it) }
                if (poResult != null) put("visitorData", poResult.visitorData)
            }
            
        val body = JSONObject().put("context", JSONObject().put("client", clientContext))
            .put("videoId", videoId).put("contentCheckOk", true).put("racyCheckOk", true)
            .put("cpn", cpn)
            
        if (poResult != null) {
            body.put("serviceIntegrityDimensions", JSONObject().put("poToken", poResult.poToken))
        }

        val key = bootstrap("https://www.youtube.com", "WEB").key
        val request = Request.Builder().url("https://www.youtube.com/youtubei/v1/player?prettyPrint=false&id=$videoId&key=$key")
"""

content = re.sub(
    r'    private fun mobilePlayer\(videoId: String, name: String, version: String, id: String, model: String, os: String, osVersion: String\): JSONObject \{.*?val request = Request\.Builder\(\)\.url\("https://www\.youtube\.com/youtubei/v1/player\?prettyPrint=false&id=\$videoId&key=\$key"\)',
    replacement.strip(),
    content,
    flags=re.DOTALL
)

with open('app/src/main/java/com/x1colegal/materialyt/YouTubeRepository.kt', 'w') as f:
    f.write(content)
