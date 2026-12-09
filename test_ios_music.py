import urllib.request
import json
import uuid

video_id = "1EAg7X4u8R8"

client_context = {
    "clientName": "IOS_MUSIC",
    "clientVersion": "6.41.2",
    "hl": "en",
    "gl": "US",
    "deviceMake": "Apple",
    "deviceModel": "iPhone12,3",
    "osName": "iOS",
    "osVersion": "15.0.0",
    "platform": "MOBILE"
}

body = {
    "context": {"client": client_context},
    "videoId": video_id
}

req = urllib.request.Request(
    "https://www.youtube.com/youtubei/v1/player",
    data=json.dumps(body).encode('utf-8'),
    headers={"Content-Type": "application/json", "User-Agent": "com.google.ios.youtubemusic/6.41.2 (iPhone12,3; U; CPU iOS 15_0_0 like Mac OS X)"}
)

try:
    with urllib.request.urlopen(req) as res:
        data = json.loads(res.read().decode('utf-8'))
        status = data.get("playabilityStatus", {}).get("status")
        print("IOS_MUSIC status:", status)
except Exception as e:
    print("Error:", e)
