import re

with open('app/src/main/java/com/x1colegal/materialyt/YouTubeRepository.kt', 'r') as f:
    content = f.read()

content = content.replace(
    'var response = runCatching { androidPlayer(videoId) }.getOrDefault(JSONObject())',
    'var response = runCatching { androidPlayer(videoId) }.onFailure { AppLog.failure("androidPlayer failed", it) }.getOrDefault(JSONObject())'
)
content = content.replace(
    'response = runCatching { mwebPlayer(videoId) }.getOrDefault(JSONObject())',
    'response = runCatching { mwebPlayer(videoId) }.onFailure { AppLog.failure("mwebPlayer failed", it) }.getOrDefault(JSONObject())'
)
content = content.replace(
    'response = runCatching { visionOsPlayer(videoId) }.getOrDefault(JSONObject())',
    'response = runCatching { visionOsPlayer(videoId) }.onFailure { AppLog.failure("visionOsPlayer failed", it) }.getOrDefault(JSONObject())'
)
content = content.replace(
    'response = runCatching { iosPlayer(videoId) }.getOrDefault(JSONObject())',
    'response = runCatching { iosPlayer(videoId) }.onFailure { AppLog.failure("iosPlayer failed", it) }.getOrDefault(JSONObject())'
)

with open('app/src/main/java/com/x1colegal/materialyt/YouTubeRepository.kt', 'w') as f:
    f.write(content)
