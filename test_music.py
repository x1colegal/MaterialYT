import urllib.request
import json
import uuid

video_id = "dQw4w9WgXcQ"
cpn = uuid.uuid4().hex[:16]

client_context = {
    "clientName": "ANDROID_MUSIC",
    "clientVersion": "7.09.52",
    "deviceModel": "Pixel 8 Pro",
    "osName": "Android",
    "osVersion": "14",
    "platform": "MOBILE",
    "hl": "en",
    "gl": "US",
}

body = {
    "context": {"client": client_context},
    "videoId": video_id,
    "cpn": cpn
}

req = urllib.request.Request(
    "https://www.youtube.com/youtubei/v1/player",
    data=json.dumps(body).encode('utf-8'),
    headers={"Content-Type": "application/json", "User-Agent": "com.google.android.apps.youtube.music/7.09.52 (Linux; U; Android 14; Pixel 8 Pro)"}
)

try:
    with urllib.request.urlopen(req) as res:
        data = json.loads(res.read().decode('utf-8'))
        status = data.get("playabilityStatus", {}).get("status")
        print("ANDROID_MUSIC status:", status)
        if status == "OK":
            print("StreamingData:", "yes" if "streamingData" in data else "no")
            formats = data.get("streamingData", {}).get("formats", [])
            print("Formats:", len(formats))
except Exception as e:
    print("Error:", e)
