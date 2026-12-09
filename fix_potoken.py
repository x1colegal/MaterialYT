import re
with open('app/src/main/java/com/x1colegal/materialyt/PoTokenGenerator.kt', 'r') as f:
    content = f.read()

# Change URL back to embed
content = content.replace('"https://www.youtube.com/"', '"https://www.youtube.com/embed/DFzC6Wsb3ys"')

# Increase timeout to 12s
content = content.replace('1500', '12000')

with open('app/src/main/java/com/x1colegal/materialyt/PoTokenGenerator.kt', 'w') as f:
    f.write(content)

with open('app/src/main/java/com/x1colegal/materialyt/YouTubeRepository.kt', 'r') as f:
    repo = f.read()

# Restore NewPipe fallback as absolute last resort
fallback_replacement = """        // 2. Fallbacks if ANDROID fails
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
        }"""

repo = re.sub(
    r'        // 2\. Fallbacks if ANDROID fails.*?(?=        AppLog\.event)',
    fallback_replacement + '\n',
    repo,
    flags=re.DOTALL
)

# Put newPipeStreams fallback back at the end of playerStreams
newpipe_fallback = """
        if (streams.isEmpty()) {
            AppLog.event("player fallback to newPipeStreams video=$videoId")
            return newPipeStreams(videoId)
        }
        return streams
"""
repo = re.sub(
    r'        return streams\n    \}',
    newpipe_fallback + '    }',
    repo
)

with open('app/src/main/java/com/x1colegal/materialyt/YouTubeRepository.kt', 'w') as f:
    f.write(repo)
