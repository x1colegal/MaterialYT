import urllib.request
import json
import uuid

video_id = "1EAg7X4u8R8"

client_context = {
    "clientName": "ANDROID_TESTSUITE",
    "clientVersion": "1.9",
    "hl": "en",
    "gl": "US"
}

body = {
    "context": {"client": client_context},
    "videoId": video_id
}

req = urllib.request.Request(
    "https://www.youtube.com/youtubei/v1/player",
    data=json.dumps(body).encode('utf-8'),
    headers={"Content-Type": "application/json"}
)

try:
    with urllib.request.urlopen(req) as res:
        data = json.loads(res.read().decode('utf-8'))
        status = data.get("playabilityStatus", {}).get("status")
        print("ANDROID_TESTSUITE status:", status)
except Exception as e:
    print("Error:", e)
