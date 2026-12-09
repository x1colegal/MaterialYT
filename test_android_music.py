import urllib.request
import json

video_id = "1EAg7X4u8R8"

client_context = {
    "clientName": "ANDROID_MUSIC",
    "clientVersion": "6.41.52",
    "hl": "en",
    "gl": "US",
    "deviceMake": "Google",
    "deviceModel": "Pixel 8 Pro",
    "osName": "Android",
    "osVersion": "14",
    "platform": "MOBILE"
}

body = {
    "context": {"client": client_context},
    "videoId": video_id
}

req = urllib.request.Request(
    "https://www.youtube.com/youtubei/v1/player",
    data=json.dumps(body).encode('utf-8'),
    headers={"Content-Type": "application/json", "User-Agent": "com.google.android.apps.youtube.music/6.41.52 (Linux; U; Android 14; Pixel 8 Pro)"}
)

try:
    with urllib.request.urlopen(req) as res:
        data = json.loads(res.read().decode('utf-8'))
        status = data.get("playabilityStatus", {}).get("status")
        print("ANDROID_MUSIC status:", status)
except Exception as e:
    print("Error:", e)
