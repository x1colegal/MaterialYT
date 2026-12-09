import urllib.request
import json
import uuid

video_id = "hFTEUmi3oz4"

client_context = {
    "clientName": "TVHTML5",
    "clientVersion": "7.20231207.01.00",
    "hl": "en",
    "gl": "US",
    "deviceMake": "LG",
    "deviceModel": "42LA660S-ZA",
    "osName": "WebOS",
    "osVersion": "4.0.0"
}

body = {
    "context": {"client": client_context},
    "videoId": video_id
}

req = urllib.request.Request(
    "https://www.youtube.com/youtubei/v1/player",
    data=json.dumps(body).encode('utf-8'),
    headers={"Content-Type": "application/json", "User-Agent": "Mozilla/5.0 (WebOS; SmartTV)"}
)

try:
    with urllib.request.urlopen(req) as res:
        data = json.loads(res.read().decode('utf-8'))
        status = data.get("playabilityStatus", {}).get("status")
        print("TVHTML5 status:", status)
except Exception as e:
    print("Error:", e)
