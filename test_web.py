import urllib.request
import json
import uuid

video_id = "1EAg7X4u8R8"

client_context = {
    "clientName": "WEB",
    "clientVersion": "2.20240904.00.00",
    "hl": "en",
    "gl": "US",
    "deviceMake": "",
    "deviceModel": "",
    "osName": "Windows",
    "osVersion": "10.0",
    "platform": "DESKTOP"
}

body = {
    "context": {"client": client_context},
    "videoId": video_id
}

req = urllib.request.Request(
    "https://www.youtube.com/youtubei/v1/player",
    data=json.dumps(body).encode('utf-8'),
    headers={"Content-Type": "application/json", "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120.0.0.0 Safari/537.36"}
)

try:
    with urllib.request.urlopen(req) as res:
        data = json.loads(res.read().decode('utf-8'))
        status = data.get("playabilityStatus", {}).get("status")
        print("WEB status:", status)
except Exception as e:
    print("Error:", e)
