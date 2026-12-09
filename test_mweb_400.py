import urllib.request
import json
import uuid

video_id = "1EAg7X4u8R8"

client_context = {
    "clientName": "MWEB",
    "clientVersion": "2.20260901.00.00",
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
    "videoId": video_id,
    "cpn": uuid.uuid4().hex[:16],
    "contentCheckOk": True,
    "racyCheckOk": True
}

req = urllib.request.Request(
    "https://www.youtube.com/youtubei/v1/player",
    data=json.dumps(body).encode('utf-8'),
    headers={"Content-Type": "application/json", "User-Agent": "Mozilla/5.0 (Linux; Android 13) AppleWebKit/537.36 Chrome/124.0 Mobile Safari/537.36"}
)

try:
    with urllib.request.urlopen(req) as res:
        data = json.loads(res.read().decode('utf-8'))
        print("Status:", data.get("playabilityStatus", {}).get("status"))
except urllib.error.HTTPError as e:
    print("HTTP Error:", e.code, e.read().decode('utf-8'))
except Exception as e:
    print("Error:", e)
