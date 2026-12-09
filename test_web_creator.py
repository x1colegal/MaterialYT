import urllib.request
import json
import uuid

video_id = "hFTEUmi3oz4"
cpn = uuid.uuid4().hex[:16]

client_context = {
    "clientName": "WEB_CREATOR",
    "clientVersion": "1.20230508.01.00",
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
    headers={"Content-Type": "application/json", "User-Agent": "Mozilla/5.0"}
)

try:
    with urllib.request.urlopen(req) as res:
        data = json.loads(res.read().decode('utf-8'))
        status = data.get("playabilityStatus", {}).get("status")
        print("WEB_CREATOR status:", status)
except Exception as e:
    print("Error:", e)
